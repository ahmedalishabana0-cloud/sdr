package com.example.parser

import com.example.model.SurveyDocument
import com.example.model.SurveyPoint
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object SdrParser {

    sealed class ParseResult {
        data class Success(val document: SurveyDocument) : ParseResult()
        data class Error(val messageAr: String) : ParseResult()
    }

    fun parse(content: String, fileName: String): ParseResult {
        val normalized = content.replace("\r\n", "\n").replace("\r", "\n")
        val rawLines = normalized.split("\n")
        if (rawLines.all { it.isBlank() }) {
            return ParseResult.Error("الملف فارغ ولا يحتوي على بيانات مساحية.")
        }

        var jobName = fileName.substringBeforeLast('.')
        val headerNotes = mutableListOf<String>()
        val coordPoints = mutableListOf<SurveyPoint>()
        val stationMap = mutableMapOf<String, SurveyPoint>()
        val polarObservations = mutableListOf<PolarObservation>()

        var currentStationId: String? = null
        var currentBacksightAzimuthRad = 0.0

        for (rawLine in rawLines) {
            val line = rawLine.trimEnd()
            if (line.length < 4) continue

            val recType = line.substring(0, 2)
            val deriv = line.substring(2, 4)
            val tag = recType + deriv

            when (recType) {
                "00" -> {
                    // Job Header: 00NM<jobName>
                    val payload = line.drop(4).trim()
                    if (payload.isNotEmpty()) {
                        val extractedJob = payload.take(16).trim()
                        if (extractedJob.isNotEmpty()) {
                            jobName = extractedJob
                        }
                        headerNotes.add(payload)
                    }
                }
                "01", "10", "13" -> {
                    val note = line.drop(4).trim()
                    if (note.isNotEmpty()) headerNotes.add("$tag: $note")
                }
                "02" -> {
                    // Station Setup: 02TP
                    parseCoordinateLine(line, tag, isStation = true)?.let { stn ->
                        stationMap[stn.id] = stn
                        currentStationId = stn.id
                    }
                }
                "07" -> {
                    // Backsight bearing / azimuth: 07TP <Stn> <BS> <Azimuth>
                    parseBacksightAzimuth(line)?.let { azDeg ->
                        currentBacksightAzimuthRad = azDeg * PI / 180.0
                    }
                }
                "08" -> {
                    // Coordinate record: 08KI, 08TP, 08MP, 08CO, etc.
                    parseCoordinateLine(line, tag, isStation = false)?.let { pt ->
                        coordPoints.add(pt)
                    }
                }
                "09" -> {
                    // Raw Total Station Polar record: 09F1 / 09F2 / 09MC
                    parsePolarLine(line, currentStationId, currentBacksightAzimuthRad)?.let { obs ->
                        polarObservations.add(obs)
                    }
                }
            }
        }

        // Merge stations + coordinate records cleanly without duplicating station IDs
        val merged = mutableListOf<SurveyPoint>()
        val coordById = coordPoints.associateBy { it.id }

        for ((stnId, stnPoint) in stationMap) {
            val matchingCoord = coordById[stnId]
            if (matchingCoord != null) {
                merged.add(matchingCoord.copy(isStation = true))
            } else {
                merged.add(stnPoint)
            }
        }
        for (pt in coordPoints) {
            if (!stationMap.containsKey(pt.id)) {
                merged.add(pt)
            }
        }

        // Fallback: if no 08 coordinate records exist, compute coordinates from 02TP + 09F1/09MC
        if (coordPoints.isEmpty() && polarObservations.isNotEmpty() && stationMap.isNotEmpty()) {
            for (obs in polarObservations) {
                val stn = obs.stationId?.let { stationMap[it] } ?: stationMap.values.first()
                val hzRad = obs.horizontalAngleDeg * PI / 180.0
                val vzRad = obs.zenithAngleDeg * PI / 180.0
                val horizDist = obs.slopeDistance * sin(vzRad)
                val deltaN = horizDist * cos(hzRad)
                val deltaE = horizDist * sin(hzRad)
                val deltaZ = obs.slopeDistance * cos(vzRad) + obs.instrumentHeight - obs.targetHeight

                merged.add(
                    SurveyPoint(
                        id = obs.targetId,
                        northing = stn.northing + deltaN,
                        easting = stn.easting + deltaE,
                        elevation = stn.elevation + deltaZ,
                        code = obs.code,
                        recordType = "09F1",
                        isStation = false
                    )
                )
            }
        }

        if (merged.isEmpty()) {
            return ParseResult.Error(
                "لم يتم العثور على إحداثيات صالحة (سجلات 08KI / 08TP / 02TP) داخل ملف SDR."
            )
        }

        val minE = merged.minOf { it.easting }
        val maxE = merged.maxOf { it.easting }
        val minN = merged.minOf { it.northing }
        val maxN = merged.maxOf { it.northing }
        val minZ = merged.minOf { it.elevation }
        val maxZ = merged.maxOf { it.elevation }

        return ParseResult.Success(
            SurveyDocument(
                fileName = fileName,
                jobName = jobName,
                points = merged,
                rawLineCount = rawLines.count { it.isNotBlank() },
                headerNotes = headerNotes.take(10),
                minEasting = minE,
                maxEasting = maxE,
                minNorthing = minN,
                maxNorthing = maxN,
                minElevation = minZ,
                maxElevation = maxZ
            )
        )
    }

    private fun parseCoordinateLine(
        line: String,
        tag: String,
        isStation: Boolean
    ): SurveyPoint? {
        val body = line.drop(4)
        if (body.isBlank()) return null

        // 1. Check explicit comma or tab delimited format first
        val trimmedDelimiterBody = body.trimStart(',', '\t', ' ')
        if (trimmedDelimiterBody.contains(',') || trimmedDelimiterBody.contains('\t')) {
            val sep = if (trimmedDelimiterBody.contains(',')) ',' else '\t'
            val parts = trimmedDelimiterBody.split(sep).map { it.trim() }
            if (parts.size >= 3) {
                val ptId = parts[0]
                val n = parts[1].toDoubleOrNull()
                val e = parts[2].toDoubleOrNull()
                if (ptId.isNotEmpty() && n != null && e != null) {
                    val z = parts.getOrNull(3)?.toDoubleOrNull() ?: 0.0
                    val code = if (isStation) {
                        parts.getOrNull(5)?.ifBlank { null }
                            ?: parts.getOrNull(4)?.takeIf { it.toDoubleOrNull() == null }
                            ?: "STN"
                    } else {
                        parts.drop(4).joinToString(" ").trim()
                    }
                    return SurveyPoint(
                        id = ptId,
                        northing = n,
                        easting = e,
                        elevation = z,
                        code = code,
                        recordType = tag,
                        isStation = isStation
                    )
                }
            }
        }

        // 2. Try standard Sokkia SDR33 16-character fixed-width columns:
        //    [4..19] Point ID (16), [20..35] Northing (16), [36..51] Easting (16),
        //    [52..67] Elevation (16), [68..83] Desc or HI (16), [84..] Desc
        if (line.length >= 52) {
            val ptId = line.substring(4, 20).trim()
            val nStr = line.substring(20, 36).trim()
            val eStr = line.substring(36, 52).trim()
            val n = nStr.toDoubleOrNull()
            val e = eStr.toDoubleOrNull()
            if (ptId.isNotEmpty() && n != null && e != null) {
                val zStr = if (line.length >= 68) line.substring(52, 68).trim() else line.drop(52).trim()
                val z = zStr.toDoubleOrNull() ?: 0.0
                val code = if (line.length > 68) {
                    if (isStation) {
                        val field5 = if (line.length >= 84) line.substring(68, 84).trim() else line.drop(68).trim()
                        val field6 = if (line.length > 84) line.drop(84).trim() else ""
                        when {
                            field6.isNotEmpty() -> field6
                            field5.isNotEmpty() && field5.toDoubleOrNull() == null -> field5
                            else -> "STN"
                        }
                    } else {
                        line.drop(68).trim()
                    }
                } else {
                    if (isStation) "STN" else ""
                }
                return SurveyPoint(
                    id = ptId,
                    northing = n,
                    easting = e,
                    elevation = z,
                    code = code,
                    recordType = tag,
                    isStation = isStation
                )
            }
        }

        // 3. Fallback: whitespace-separated SDR20 / free-format SDR
        val tokens = body.trim().split(Regex("\\s+"))
        if (tokens.size >= 3) {
            val ptId = tokens[0]
            val n = tokens[1].toDoubleOrNull()
            val e = tokens[2].toDoubleOrNull()
            if (ptId.isNotEmpty() && n != null && e != null) {
                val z = tokens.getOrNull(3)?.toDoubleOrNull() ?: 0.0
                val codeStartIdx = if (tokens.getOrNull(3)?.toDoubleOrNull() != null) 4 else 3
                val remaining = tokens.drop(codeStartIdx)
                val code = if (isStation) {
                    remaining.dropWhile { it.toDoubleOrNull() != null }.joinToString(" ").ifBlank { "STN" }
                } else {
                    remaining.joinToString(" ")
                }
                return SurveyPoint(
                    id = ptId,
                    northing = n,
                    easting = e,
                    elevation = z,
                    code = code,
                    recordType = tag,
                    isStation = isStation
                )
            }
        }

        return null
    }

    private fun parseBacksightAzimuth(line: String): Double? {
        if (line.length >= 68) {
            val azStr = line.substring(52, 68).trim()
            azStr.toDoubleOrNull()?.let { return it }
        }
        val tokens = line.drop(4).trim().split(Regex("[,\\s]+"))
        return tokens.lastOrNull { it.toDoubleOrNull() != null }?.toDoubleOrNull()
    }

    private data class PolarObservation(
        val stationId: String?,
        val targetId: String,
        val slopeDistance: Double,
        val zenithAngleDeg: Double,
        val horizontalAngleDeg: Double,
        val instrumentHeight: Double,
        val targetHeight: Double,
        val code: String
    )

    private fun parsePolarLine(
        line: String,
        currentStationId: String?,
        fallbackAzimuthRad: Double
    ): PolarObservation? {
        if (line.length < 68) return null
        val stn = line.substring(4, 20).trim().ifBlank { currentStationId }
        val tgt = line.substring(20, 36).trim()
        val sd = line.substring(36, 52).trim().toDoubleOrNull() ?: return null
        val va = if (line.length >= 68) line.substring(52, 68).trim().toDoubleOrNull() ?: 90.0 else 90.0
        val ha = if (line.length >= 84) line.substring(68, 84).trim().toDoubleOrNull()
            ?: (fallbackAzimuthRad * 180.0 / PI) else (fallbackAzimuthRad * 180.0 / PI)
        val desc = if (line.length > 84) line.drop(84).trim() else ""
        if (tgt.isEmpty()) return null
        return PolarObservation(
            stationId = stn,
            targetId = tgt,
            slopeDistance = sd,
            zenithAngleDeg = va,
            horizontalAngleDeg = ha,
            instrumentHeight = 0.0,
            targetHeight = 0.0,
            code = desc
        )
    }

    /**
     * Generates a realistic Sokkia SDR33 survey sample string when the user explicitly chooses
     * to test the viewer with sample survey data.
     */
    fun buildSampleSdrContent(): String = buildString {
        appendLine("00NMSDR33 V04-04.01       07-Dec-26 10:30 111111")
        appendLine("01NMTS-SOKKIA-CX105     SERIAL-448291   M   DEG")
        appendLine(formatSdrLine("02TP", "STN1", 3324500.000, 512100.000, 24.500, "1.520           MAIN STATION"))
        appendLine(formatSdrLine("08KI", "BM1", 3324528.450, 512084.210, 24.815, "BM"))
        appendLine(formatSdrLine("08TP", "101", 3324518.240, 512116.820, 24.340, "ROAD"))
        appendLine(formatSdrLine("08TP", "102", 3324531.610, 512123.140, 24.355, "ROAD"))
        appendLine(formatSdrLine("08TP", "103", 3324545.880, 512129.450, 24.380, "ROAD"))
        appendLine(formatSdrLine("08TP", "104", 3324558.120, 512134.910, 24.410, "CURB"))
        appendLine(formatSdrLine("08TP", "105", 3324548.920, 512148.330, 24.620, "BLDG"))
        appendLine(formatSdrLine("08TP", "106", 3324536.410, 512154.770, 24.635, "BLDG"))
        appendLine(formatSdrLine("08TP", "107", 3324524.190, 512145.600, 24.610, "BLDG"))
        appendLine(formatSdrLine("08TP", "108", 3324512.050, 512138.900, 24.595, "BLDG"))
        appendLine(formatSdrLine("08TP", "109", 3324495.320, 512128.400, 24.210, "MH"))
        appendLine(formatSdrLine("08TP", "110", 3324486.740, 512114.250, 24.190, "LIGHT"))
        appendLine(formatSdrLine("08TP", "111", 3324505.890, 512089.140, 24.480, "TREE"))
        appendLine(formatSdrLine("08TP", "112", 3324519.650, 512095.800, 24.510, "FENCE"))
        appendLine(formatSdrLine("08TP", "113", 3324539.400, 512104.350, 24.530, "FENCE"))
        appendLine(formatSdrLine("08TP", "114", 3324554.110, 512112.900, 24.495, "GATE"))
        appendLine(formatSdrLine("08KI", "STN2", 3324542.000, 512118.500, 24.710, "TRAVERSE"))
    }

    private fun formatSdrLine(
        tag: String,
        ptId: String,
        n: Double,
        e: Double,
        z: Double,
        desc: String
    ): String {
        val fId = ptId.padEnd(16).take(16)
        val fN = String.format(java.util.Locale.US, "%.3f", n).padEnd(16).take(16)
        val fE = String.format(java.util.Locale.US, "%.3f", e).padEnd(16).take(16)
        val fZ = String.format(java.util.Locale.US, "%.3f", z).padEnd(16).take(16)
        return "$tag$fId$fN$fE$fZ$desc"
    }
}
