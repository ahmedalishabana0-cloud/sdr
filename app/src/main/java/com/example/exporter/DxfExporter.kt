package com.example.exporter

import com.example.model.DxfExportConfig
import com.example.model.GridConfig
import com.example.model.PointStyleConfig
import com.example.model.SurveyDocument
import com.example.model.TextStyleConfig
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

object DxfExporter {

    private const val LAYER_POINTS = "SDR_POINTS"
    private const val LAYER_STATIONS = "SDR_STATIONS"
    private const val LAYER_TEXT_PT = "SDR_TEXT_PT"
    private const val LAYER_TEXT_ELEV = "SDR_TEXT_ELEV"
    private const val LAYER_TEXT_CODE = "SDR_TEXT_CODE"
    private const val LAYER_GRID = "SDR_GRID"

    fun generateDxf(
        document: SurveyDocument,
        pointStyle: PointStyleConfig,
        textStyle: TextStyleConfig,
        gridConfig: GridConfig,
        exportConfig: DxfExportConfig
    ): String {
        val sb = StringBuilder(65536)

        val margin = (maxOf(document.eastingSpan, document.northingSpan) * 0.1).coerceAtLeast(2.0)
        val extMinE = document.minEasting - margin
        val extMinN = document.minNorthing - margin
        val extMaxE = document.maxEasting + margin
        val extMaxN = document.maxNorthing + margin

        // 1. HEADER SECTION (AC1009 / AutoCAD R12+ universally compatible)
        sb.group(0, "SECTION")
        sb.group(2, "HEADER")
        sb.group(9, "\$ACADVER")
        sb.group(1, "AC1009")
        sb.group(9, "\$INSUNITS")
        sb.group(70, 6) // Meters
        sb.group(9, "\$PDMODE")
        sb.group(70, pointStyle.mode.pdMode)
        sb.group(9, "\$PDSIZE")
        sb.group(40, fmt(exportConfig.pointSizeMeters))
        sb.group(9, "\$TEXTSIZE")
        sb.group(40, fmt(exportConfig.textHeightMeters))
        sb.group(9, "\$TEXTSTYLE")
        sb.group(7, textStyle.fontStyle.dxfStyleName)
        sb.group(9, "\$EXTMIN")
        sb.group(10, fmt(extMinE))
        sb.group(20, fmt(extMinN))
        sb.group(30, fmt(document.minElevation))
        sb.group(9, "\$EXTMAX")
        sb.group(10, fmt(extMaxE))
        sb.group(20, fmt(extMaxN))
        sb.group(30, fmt(document.maxElevation))
        sb.group(0, "ENDSEC")

        // 2. TABLES SECTION (LTYPE, LAYER, STYLE)
        sb.group(0, "SECTION")
        sb.group(2, "TABLES")

        // LTYPE table
        sb.group(0, "TABLE")
        sb.group(2, "LTYPE")
        sb.group(70, 1)
        sb.group(0, "LTYPE")
        sb.group(2, "CONTINUOUS")
        sb.group(70, 0)
        sb.group(3, "Solid line")
        sb.group(72, 65)
        sb.group(73, 0)
        sb.group(40, "0.0")
        sb.group(0, "ENDTAB")

        // LAYER table
        val ptAci = pointStyle.aciColor.aci
        val ptLabelAci = textStyle.aciColor.aci
        val elevLabelAci = if (textStyle.separateColors) textStyle.elevationAciColor.aci else ptLabelAci
        val codeLabelAci = if (textStyle.separateColors) textStyle.codeAciColor.aci else ptLabelAci

        sb.group(0, "TABLE")
        sb.group(2, "LAYER")
        sb.group(70, 7)
        sb.writeLayer("0", 7)
        sb.writeLayer(LAYER_POINTS, ptAci)
        sb.writeLayer(LAYER_STATIONS, if (pointStyle.highlightStations) 1 else ptAci)
        sb.writeLayer(LAYER_TEXT_PT, ptLabelAci)
        sb.writeLayer(LAYER_TEXT_ELEV, elevLabelAci)
        sb.writeLayer(LAYER_TEXT_CODE, codeLabelAci)
        sb.writeLayer(LAYER_GRID, 8)
        sb.group(0, "ENDTAB")

        // STYLE table
        sb.group(0, "TABLE")
        sb.group(2, "STYLE")
        sb.group(70, 4)
        sb.writeTextStyle("STANDARD", "txt", 0.0)
        sb.writeTextStyle("ROMANS", "romans", 0.0)
        sb.writeTextStyle("BOLDCAD", "arialbd", 0.0)
        sb.writeTextStyle("ITALICCAD", "romans", 15.0)
        sb.group(0, "ENDTAB")

        sb.group(0, "ENDSEC")

        // 3. ENTITIES SECTION
        sb.group(0, "SECTION")
        sb.group(2, "ENTITIES")

        // Optional coordinate grid lines
        if (exportConfig.includeGrid) {
            val spacing = gridConfig.spacingMeters ?: computeAutoGridSpacing(
                maxOf(document.eastingSpan, document.northingSpan)
            )
            val startE = floor(extMinE / spacing) * spacing
            val endE = ceil(extMaxE / spacing) * spacing
            val startN = floor(extMinN / spacing) * spacing
            val endN = ceil(extMaxN / spacing) * spacing

            var curE = startE
            var safety = 0
            while (curE <= endE + spacing * 0.001 && safety < 500) {
                sb.writeLine(LAYER_GRID, 8, curE, startN, curE, endN)
                curE += spacing
                safety++
            }
            var curN = startN
            safety = 0
            while (curN <= endN + spacing * 0.001 && safety < 500) {
                sb.writeLine(LAYER_GRID, 8, startE, curN, endE, curN)
                curN += spacing
                safety++
            }
        }

        val textH = exportConfig.textHeightMeters.coerceAtLeast(0.05)
        val lineStep = textH * 1.35
        val offsetX = textH * 0.75
        val offsetY = textH * 0.5
        val oblique = if (textStyle.fontStyle.isItalic) 15.0 else 0.0
        val elevPattern = "%.${textStyle.elevationDecimals}f"

        for (pt in document.points) {
            val zCoord = if (exportConfig.use3dPoints) pt.elevation else 0.0
            val pointLayer = if (pt.isStation) LAYER_STATIONS else LAYER_POINTS
            val pointColor = if (pt.isStation && pointStyle.highlightStations) 1 else ptAci

            // AutoCAD POINT entity
            sb.group(0, "POINT")
            sb.group(8, pointLayer)
            sb.group(62, pointColor)
            sb.group(10, fmt(pt.easting))
            sb.group(20, fmt(pt.northing))
            sb.group(30, fmt(zCoord))

            var lineIdx = 0
            val baseX = pt.easting + offsetX
            val baseY = pt.northing + offsetY

            if (textStyle.showPointId) {
                sb.writeText(
                    layer = LAYER_TEXT_PT,
                    aci = ptLabelAci,
                    styleName = textStyle.fontStyle.dxfStyleName,
                    x = baseX,
                    y = baseY - lineIdx * lineStep,
                    z = zCoord,
                    height = textH,
                    text = pt.id,
                    obliqueAngle = oblique
                )
                lineIdx++
            }

            if (textStyle.showElevation) {
                val elevText = String.format(Locale.US, elevPattern, pt.elevation)
                sb.writeText(
                    layer = LAYER_TEXT_ELEV,
                    aci = elevLabelAci,
                    styleName = textStyle.fontStyle.dxfStyleName,
                    x = baseX,
                    y = baseY - lineIdx * lineStep,
                    z = zCoord,
                    height = textH,
                    text = elevText,
                    obliqueAngle = oblique
                )
                lineIdx++
            }

            if (textStyle.showCode && pt.code.isNotBlank()) {
                sb.writeText(
                    layer = LAYER_TEXT_CODE,
                    aci = codeLabelAci,
                    styleName = textStyle.fontStyle.dxfStyleName,
                    x = baseX,
                    y = baseY - lineIdx * lineStep,
                    z = zCoord,
                    height = textH,
                    text = pt.code,
                    obliqueAngle = oblique
                )
            }
        }

        sb.group(0, "ENDSEC")
        sb.group(0, "EOF")

        return sb.toString()
    }

    fun computeAutoGridSpacing(spanMeters: Double): Double {
        if (spanMeters <= 0.0) return 10.0
        val raw = spanMeters / 8.0
        val power = 10.0.pow(floor(log10(raw)))
        val norm = raw / power
        val step = when {
            norm < 1.5 -> 1.0
            norm < 3.5 -> 2.0
            norm < 7.5 -> 5.0
            else -> 10.0
        }
        return (step * power).coerceAtLeast(0.5)
    }

    private fun StringBuilder.group(code: Int, value: Any) {
        append(code).append('\n').append(value).append('\n')
    }

    private fun StringBuilder.writeLayer(name: String, aciColor: Int) {
        group(0, "LAYER")
        group(2, name)
        group(70, 0)
        group(62, aciColor)
        group(6, "CONTINUOUS")
    }

    private fun StringBuilder.writeTextStyle(name: String, fontFile: String, obliqueAngle: Double) {
        group(0, "STYLE")
        group(2, name)
        group(70, 0)
        group(40, "0.0")
        group(41, "1.0")
        group(50, fmt(obliqueAngle))
        group(71, 0)
        group(42, "0.2")
        group(3, fontFile)
        group(4, "")
    }

    private fun StringBuilder.writeLine(
        layer: String,
        aci: Int,
        x1: Double,
        y1: Double,
        x2: Double,
        y2: Double
    ) {
        group(0, "LINE")
        group(8, layer)
        group(62, aci)
        group(10, fmt(x1))
        group(20, fmt(y1))
        group(30, "0.0000")
        group(11, fmt(x2))
        group(21, fmt(y2))
        group(31, "0.0000")
    }

    private fun StringBuilder.writeText(
        layer: String,
        aci: Int,
        styleName: String,
        x: Double,
        y: Double,
        z: Double,
        height: Double,
        text: String,
        obliqueAngle: Double
    ) {
        group(0, "TEXT")
        group(8, layer)
        group(62, aci)
        group(7, styleName)
        group(10, fmt(x))
        group(20, fmt(y))
        group(30, fmt(z))
        group(40, fmt(height))
        group(1, text)
        group(50, "0.0")
        if (obliqueAngle != 0.0) {
            group(51, fmt(obliqueAngle))
        }
    }

    private fun fmt(value: Double): String = String.format(Locale.US, "%.4f", value)
}
