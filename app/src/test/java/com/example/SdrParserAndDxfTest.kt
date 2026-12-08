package com.example

import com.example.exporter.DxfExporter
import com.example.model.CadAciColor
import com.example.model.DxfExportConfig
import com.example.model.GridConfig
import com.example.model.PointDisplayMode
import com.example.model.PointStyleConfig
import com.example.model.TextStyleConfig
import com.example.parser.SdrParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SdrParserAndDxfTest {

    @Test
    fun parseFixedWidthSdr33AndSampleSdr() {
        val sample = SdrParser.buildSampleSdrContent()
        val result = SdrParser.parse(sample, "test_job.sdr")
        assertTrue(result is SdrParser.ParseResult.Success)
        val doc = (result as SdrParser.ParseResult.Success).document
        assertEquals(17, doc.points.size)
        val stn = doc.points.first { it.id == "STN1" }
        assertTrue(stn.isStation)
        assertEquals(3324500.0, stn.northing, 0.001)
        assertEquals(512100.0, stn.easting, 0.001)
        assertEquals(24.5, stn.elevation, 0.001)

        val p101 = doc.points.first { it.id == "101" }
        assertEquals("ROAD", p101.code)
        assertEquals(3324518.240, p101.northing, 0.001)
    }

    @Test
    fun parseDelimitedSdr() {
        val raw = """
            00NMSDR20 JOB1
            08KI,P1,1000.500,2000.250,15.125,TREE
            08TP P2 1010.000 2020.000 16.000 ROAD
        """.trimIndent()
        val result = SdrParser.parse(raw, "delim.sdr")
        assertTrue(result is SdrParser.ParseResult.Success)
        val doc = (result as SdrParser.ParseResult.Success).document
        assertEquals(2, doc.points.size)
        assertEquals("TREE", doc.points[0].code)
        assertEquals("ROAD", doc.points[1].code)
    }

    @Test
    fun exportDxfContainsPdModeLayersAndEntities() {
        val sample = SdrParser.buildSampleSdrContent()
        val doc = (SdrParser.parse(sample, "road.sdr") as SdrParser.ParseResult.Success).document
        val dxf = DxfExporter.generateDxf(
            document = doc,
            pointStyle = PointStyleConfig(
                mode = PointDisplayMode.CIRCLE_CROSS,
                sizeDp = 12f,
                aciColor = CadAciColor.CYAN
            ),
            textStyle = TextStyleConfig(
                showPointId = true,
                showElevation = true,
                showCode = true,
                aciColor = CadAciColor.YELLOW
            ),
            gridConfig = GridConfig(enabled = true, spacingMeters = 10.0),
            exportConfig = DxfExportConfig(
                pointSizeMeters = 0.75,
                textHeightMeters = 1.2,
                includeGrid = true,
                use3dPoints = true
            )
        )

        assertTrue(dxf.contains("AC1009"))
        assertTrue(dxf.contains("\$PDMODE\n70\n35\n"))
        assertTrue(dxf.contains("\$PDSIZE\n40\n0.7500\n"))
        assertTrue(dxf.contains("SDR_POINTS"))
        assertTrue(dxf.contains("SDR_TEXT_PT"))
        assertTrue(dxf.contains("SDR_GRID"))
        assertTrue(dxf.contains("POINT\n"))
        assertTrue(dxf.contains("TEXT\n"))
        assertTrue(dxf.contains("LINE\n"))
        assertTrue(dxf.trimEnd().endsWith("EOF"))
    }
}
