package com.example.model

import androidx.compose.ui.graphics.Color
import java.util.UUID

data class SurveyPoint(
    val id: String,
    val northing: Double,
    val easting: Double,
    val elevation: Double,
    val code: String = "",
    val recordType: String = "08KI",
    val isStation: Boolean = false
)

data class SurveyDocument(
    val id: String = UUID.randomUUID().toString(),
    val fileName: String,
    val jobName: String,
    val points: List<SurveyPoint>,
    val rawLineCount: Int,
    val headerNotes: List<String> = emptyList(),
    val minEasting: Double,
    val maxEasting: Double,
    val minNorthing: Double,
    val maxNorthing: Double,
    val minElevation: Double,
    val maxElevation: Double
) {
    val eastingSpan: Double get() = (maxEasting - minEasting).coerceAtLeast(1.0)
    val northingSpan: Double get() = (maxNorthing - minNorthing).coerceAtLeast(1.0)
    val centerEasting: Double get() = (minEasting + maxEasting) / 2.0
    val centerNorthing: Double get() = (minNorthing + maxNorthing) / 2.0
}

enum class CadAciColor(
    val aci: Int,
    val labelAr: String,
    val labelEn: String,
    val color: Color
) {
    RED(1, "أحمر (1)", "Red", Color(0xFFFF3B30)),
    YELLOW(2, "أصفر (2)", "Yellow", Color(0xFFFFE600)),
    GREEN(3, "أخضر (3)", "Green", Color(0xFF00E676)),
    CYAN(4, "سماوي (4)", "Cyan", Color(0xFF00E5FF)),
    BLUE(5, "أزرق (5)", "Blue", Color(0xFF3D8BFF)),
    MAGENTA(6, "أرجواني (6)", "Magenta", Color(0xFFFF40FF)),
    WHITE(7, "أبيض (7)", "White", Color(0xFFF5F7FA)),
    GRAY(8, "رمادي (8)", "Gray", Color(0xFF9AA5B4)),
    ORANGE(30, "برتقالي (30)", "Orange", Color(0xFFFF9500)),
    LIME(94, "ليموني (94)", "Lime", Color(0xFFB2FF59))
}

enum class PointDisplayMode(
    val pdMode: Int,
    val labelAr: String,
    val shortCode: String
) {
    DOT(0, "نقطة", "."),
    PLUS(2, "زائد", "+"),
    CROSS(3, "إكس", "×"),
    TICK(4, "شرطة", "|"),
    CIRCLE_DOT(32, "دائرة", "○"),
    CIRCLE_PLUS(34, "دائرة + زائد", "⊕"),
    CIRCLE_CROSS(35, "دائرة + إكس", "⊗"),
    SQUARE_DOT(64, "مربع", "□"),
    SQUARE_PLUS(66, "مربع + زائد", "⊞"),
    SQUARE_CROSS(67, "مربع + إكس", "⊠"),
    STATION_MARK(99, "محطة مساحية", "◈")
}

data class PointStyleConfig(
    val mode: PointDisplayMode = PointDisplayMode.CIRCLE_CROSS,
    val sizeDp: Float = 10f,
    val aciColor: CadAciColor = CadAciColor.CYAN,
    val highlightStations: Boolean = true
)

enum class CadTextFontStyle(
    val dxfStyleName: String,
    val labelAr: String,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val isMonospace: Boolean = false
) {
    STANDARD("STANDARD", "قياسي Standard", isMonospace = false),
    ROMANS("ROMANS", "هندسي Romans", isMonospace = true),
    BOLD("BOLDCAD", "عريض Bold", isBold = true),
    ITALIC("ITALICCAD", "مائل Italic", isItalic = true)
}

enum class LabelOffsetPosition(val labelAr: String) {
    TOP_RIGHT("أعلى يمين"),
    BOTTOM_RIGHT("أسفل يمين"),
    TOP_LEFT("أعلى يسار"),
    CENTER_RIGHT("يمين النقطة")
}

data class TextStyleConfig(
    val showPointId: Boolean = true,
    val showElevation: Boolean = true,
    val showCode: Boolean = true,
    val fontSizeSp: Float = 11f,
    val aciColor: CadAciColor = CadAciColor.YELLOW,
    val separateColors: Boolean = false,
    val elevationAciColor: CadAciColor = CadAciColor.GREEN,
    val codeAciColor: CadAciColor = CadAciColor.WHITE,
    val fontStyle: CadTextFontStyle = CadTextFontStyle.ROMANS,
    val offsetPosition: LabelOffsetPosition = LabelOffsetPosition.TOP_RIGHT,
    val elevationDecimals: Int = 3
)

enum class GridDisplayStyle(val labelAr: String) {
    LINES("خطوط"),
    DOTS("نقاط"),
    CROSSES("علامات +")
}

data class GridConfig(
    val enabled: Boolean = true,
    val spacingMeters: Double? = null, // null = Auto
    val style: GridDisplayStyle = GridDisplayStyle.LINES,
    val showSubGrid: Boolean = true,
    val showAxisLabels: Boolean = true,
    val showOriginCrosshair: Boolean = true
)

data class DxfExportConfig(
    val pointSizeMeters: Double = 0.5,
    val textHeightMeters: Double = 0.8,
    val includeGrid: Boolean = false,
    val use3dPoints: Boolean = true
)

enum class WorkspaceViewMode {
    MODEL_CANVAS,
    POINTS_TABLE
}
