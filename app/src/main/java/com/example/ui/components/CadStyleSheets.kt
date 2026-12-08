package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CadAciColor
import com.example.model.CadTextFontStyle
import com.example.model.DxfExportConfig
import com.example.model.GridConfig
import com.example.model.GridDisplayStyle
import com.example.model.LabelOffsetPosition
import com.example.model.PointDisplayMode
import com.example.model.PointStyleConfig
import com.example.model.SurveyDocument
import com.example.model.TextStyleConfig
import com.example.ui.theme.CadBorder
import com.example.ui.theme.CadCanvasDark
import com.example.ui.theme.CadCyan
import com.example.ui.theme.CadPanelSurface
import com.example.ui.theme.CadSurfaceVariant
import com.example.ui.theme.CadTextPrimary
import com.example.ui.theme.CadTextSecondary
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PointStyleSheet(
    pointStyle: PointStyleConfig,
    onUpdate: (PointStyleConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CadPanelSurface,
        contentColor = CadTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "استايل النقط (AutoCAD PTYPE)",
                        style = MaterialTheme.typography.titleMedium,
                        color = CadTextPrimary
                    )
                    Text(
                        text = "التحكم بشكل النقطة وحجمها ولونها في العرض وملف DXF",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CadTextSecondary
                    )
                }
                // Live Point Preview Box
                Surface(
                    color = CadCanvasDark,
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CadBorder),
                    modifier = Modifier.size(54.dp)
                ) {
                    Canvas(modifier = Modifier.size(54.dp)) {
                        drawCadPointSymbol(
                            center = center,
                            radiusPx = (pointStyle.sizeDp / 2f).dp.toPx(),
                            mode = pointStyle.mode,
                            color = pointStyle.aciColor.color,
                            strokeWidthPx = 2.dp.toPx()
                        )
                    }
                }
            }

            HorizontalDivider(color = CadBorder)

            Text(
                text = "شكل النقطة (PDMODE)",
                style = MaterialTheme.typography.labelLarge,
                color = CadCyan
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PointDisplayMode.entries.forEach { mode ->
                    val selected = mode == pointStyle.mode
                    Surface(
                        color = if (selected) CadCyan.copy(alpha = 0.16f) else CadSurfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) CadCyan else CadBorder
                        ),
                        modifier = Modifier
                            .width(96.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onUpdate(pointStyle.copy(mode = mode)) }
                            .testTag("pdmode_${mode.pdMode}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Canvas(modifier = Modifier.size(28.dp)) {
                                drawCadPointSymbol(
                                    center = center,
                                    radiusPx = 10.dp.toPx(),
                                    mode = mode,
                                    color = if (selected) pointStyle.aciColor.color else CadTextPrimary,
                                    strokeWidthPx = 1.8.dp.toPx()
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = mode.labelAr,
                                fontSize = 10.sp,
                                color = if (selected) CadTextPrimary else CadTextSecondary,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                            Text(
                                text = "PD ${mode.pdMode}",
                                fontSize = 9.sp,
                                fontFamily = JetBrainsMonoFamily,
                                color = if (selected) CadCyan else CadTextSecondary.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            // Point Size Slider
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "حجم النقطة (Point Size)",
                        style = MaterialTheme.typography.labelLarge,
                        color = CadCyan
                    )
                    Text(
                        text = "${pointStyle.sizeDp.roundToInt()} dp",
                        fontFamily = JetBrainsMonoFamily,
                        color = CadTextPrimary,
                        fontSize = 12.sp
                    )
                }
                Slider(
                    value = pointStyle.sizeDp,
                    onValueChange = { onUpdate(pointStyle.copy(sizeDp = it)) },
                    valueRange = 4f..26f,
                    colors = SliderDefaults.colors(
                        thumbColor = CadCyan,
                        activeTrackColor = CadCyan,
                        inactiveTrackColor = CadSurfaceVariant
                    ),
                    modifier = Modifier.testTag("point_size_slider")
                )
            }

            // AutoCAD ACI Color Picker
            Text(
                text = "لون النقطة (AutoCAD ACI Color)",
                style = MaterialTheme.typography.labelLarge,
                color = CadCyan
            )
            AciColorPaletteRow(
                selected = pointStyle.aciColor,
                onSelect = { onUpdate(pointStyle.copy(aciColor = it)) },
                tagPrefix = "point_color"
            )

            // Station Highlight Switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadSurfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "تمييز نقاط المحطات (02TP Stations)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CadTextPrimary
                    )
                    Text(
                        text = "إظهار المحطة برمز خاص ولون مميز",
                        style = MaterialTheme.typography.labelMedium,
                        color = CadTextSecondary
                    )
                }
                Switch(
                    checked = pointStyle.highlightStations,
                    onCheckedChange = { onUpdate(pointStyle.copy(highlightStations = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = CadCanvasDark, checkedTrackColor = CadCyan)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TextStyleSheet(
    textStyle: TextStyleConfig,
    onUpdate: (TextStyleConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CadPanelSurface,
        contentColor = CadTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "استايل الكتابة والنصوص (AutoCAD STYLE)",
                style = MaterialTheme.typography.titleMedium,
                color = CadTextPrimary
            )

            // Live Text Preview Box
            Surface(
                color = CadCanvasDark,
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CadBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                val previewFamily = if (textStyle.fontStyle.isMonospace) JetBrainsMonoFamily else FontFamily.SansSerif
                val previewWeight = if (textStyle.fontStyle.isBold) FontWeight.Bold else FontWeight.Normal
                val previewItalic = if (textStyle.fontStyle.isItalic) FontStyle.Italic else FontStyle.Normal
                val elevText = String.format(Locale.US, "%.${textStyle.elevationDecimals}f", 24.515)
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Canvas(modifier = Modifier.size(20.dp)) {
                        drawCadPointSymbol(center, 7.dp.toPx(), PointDisplayMode.CIRCLE_CROSS, CadCyan, 2f)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        if (textStyle.showPointId) {
                            Text(
                                text = "101",
                                color = textStyle.aciColor.color,
                                fontSize = textStyle.fontSizeSp.sp,
                                fontFamily = previewFamily,
                                fontWeight = previewWeight,
                                fontStyle = previewItalic
                            )
                        }
                        if (textStyle.showElevation) {
                            Text(
                                text = elevText,
                                color = if (textStyle.separateColors) textStyle.elevationAciColor.color else textStyle.aciColor.color,
                                fontSize = textStyle.fontSizeSp.sp,
                                fontFamily = previewFamily,
                                fontWeight = previewWeight,
                                fontStyle = previewItalic
                            )
                        }
                        if (textStyle.showCode) {
                            Text(
                                text = "ROAD",
                                color = if (textStyle.separateColors) textStyle.codeAciColor.color else textStyle.aciColor.color,
                                fontSize = textStyle.fontSizeSp.sp,
                                fontFamily = previewFamily,
                                fontWeight = previewWeight,
                                fontStyle = previewItalic
                            )
                        }
                        if (!textStyle.showPointId && !textStyle.showElevation && !textStyle.showCode) {
                            Text("كل النصوص مخفية", color = CadTextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Visible Elements
            Text("عناصر الكتابة الظاهرة", style = MaterialTheme.typography.labelLarge, color = CadCyan)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CadFilterChip(
                    selected = textStyle.showPointId,
                    label = "رقم النقطة (Pt)",
                    onClick = { onUpdate(textStyle.copy(showPointId = !textStyle.showPointId)) },
                    testTag = "toggle_show_pt_id"
                )
                CadFilterChip(
                    selected = textStyle.showElevation,
                    label = "المنسوب (Z)",
                    onClick = { onUpdate(textStyle.copy(showElevation = !textStyle.showElevation)) },
                    testTag = "toggle_show_elev"
                )
                CadFilterChip(
                    selected = textStyle.showCode,
                    label = "الكود (Code)",
                    onClick = { onUpdate(textStyle.copy(showCode = !textStyle.showCode)) },
                    testTag = "toggle_show_code"
                )
            }

            // Font Style
            Text("نوع الخط (CAD Font Style)", style = MaterialTheme.typography.labelLarge, color = CadCyan)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CadTextFontStyle.entries.forEach { style ->
                    CadFilterChip(
                        selected = textStyle.fontStyle == style,
                        label = style.labelAr,
                        onClick = { onUpdate(textStyle.copy(fontStyle = style)) },
                        testTag = "font_style_${style.name}"
                    )
                }
            }

            // Font Size Slider
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("حجم الكتابة (Text Size)", style = MaterialTheme.typography.labelLarge, color = CadCyan)
                    Text(
                        text = "${textStyle.fontSizeSp.roundToInt()} sp",
                        fontFamily = JetBrainsMonoFamily,
                        color = CadTextPrimary,
                        fontSize = 12.sp
                    )
                }
                Slider(
                    value = textStyle.fontSizeSp,
                    onValueChange = { onUpdate(textStyle.copy(fontSizeSp = it)) },
                    valueRange = 7f..22f,
                    colors = SliderDefaults.colors(
                        thumbColor = CadCyan,
                        activeTrackColor = CadCyan,
                        inactiveTrackColor = CadSurfaceVariant
                    ),
                    modifier = Modifier.testTag("text_size_slider")
                )
            }

            // Position & Decimals
            Text("موقع النص بالنسبة للنقطة", style = MaterialTheme.typography.labelLarge, color = CadCyan)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LabelOffsetPosition.entries.forEach { pos ->
                    CadFilterChip(
                        selected = textStyle.offsetPosition == pos,
                        label = pos.labelAr,
                        onClick = { onUpdate(textStyle.copy(offsetPosition = pos)) },
                        testTag = "label_pos_${pos.name}"
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("تقريب المنسوب (Z Decimals)", style = MaterialTheme.typography.labelLarge, color = CadCyan)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(2, 3).forEach { dec ->
                        CadFilterChip(
                            selected = textStyle.elevationDecimals == dec,
                            label = if (dec == 2) "0.00" else "0.000",
                            onClick = { onUpdate(textStyle.copy(elevationDecimals = dec)) },
                            testTag = "decimals_$dec"
                        )
                    }
                }
            }

            // Colors
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("ألوان منفصلة لكل عنصر", style = MaterialTheme.typography.bodyMedium, color = CadTextPrimary)
                Switch(
                    checked = textStyle.separateColors,
                    onCheckedChange = { onUpdate(textStyle.copy(separateColors = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = CadCanvasDark, checkedTrackColor = CadCyan)
                )
            }

            if (!textStyle.separateColors) {
                Text("لون الكتابة (ACI Color)", style = MaterialTheme.typography.labelLarge, color = CadCyan)
                AciColorPaletteRow(
                    selected = textStyle.aciColor,
                    onSelect = { onUpdate(textStyle.copy(aciColor = it)) },
                    tagPrefix = "text_color"
                )
            } else {
                Text("لون رقم النقطة (Pt)", style = MaterialTheme.typography.labelMedium, color = CadTextSecondary)
                AciColorPaletteRow(
                    selected = textStyle.aciColor,
                    onSelect = { onUpdate(textStyle.copy(aciColor = it)) },
                    tagPrefix = "text_pt_color"
                )
                Text("لون المنسوب (Z)", style = MaterialTheme.typography.labelMedium, color = CadTextSecondary)
                AciColorPaletteRow(
                    selected = textStyle.elevationAciColor,
                    onSelect = { onUpdate(textStyle.copy(elevationAciColor = it)) },
                    tagPrefix = "text_elev_color"
                )
                Text("لون الكود (Code)", style = MaterialTheme.typography.labelMedium, color = CadTextSecondary)
                AciColorPaletteRow(
                    selected = textStyle.codeAciColor,
                    onSelect = { onUpdate(textStyle.copy(codeAciColor = it)) },
                    tagPrefix = "text_code_color"
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GridSettingsSheet(
    gridConfig: GridConfig,
    onUpdate: (GridConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CadPanelSurface,
        contentColor = CadTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "إعدادات الشبكة (AutoCAD GRID)",
                style = MaterialTheme.typography.titleMedium,
                color = CadTextPrimary
            )

            CadSwitchRow(
                title = "تفعيل الشبكة (Grid ON/OFF)",
                checked = gridConfig.enabled,
                onCheckedChange = { onUpdate(gridConfig.copy(enabled = it)) }
            )

            Text("شكل الشبكة", style = MaterialTheme.typography.labelLarge, color = CadCyan)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GridDisplayStyle.entries.forEach { style ->
                    CadFilterChip(
                        selected = gridConfig.style == style,
                        label = style.labelAr,
                        onClick = { onUpdate(gridConfig.copy(style = style)) },
                        testTag = "grid_style_${style.name}"
                    )
                }
            }

            Text("المسافة بين خطوط الشبكة (متر)", style = MaterialTheme.typography.labelLarge, color = CadCyan)
            val spacings: List<Double?> = listOf(null, 1.0, 2.0, 5.0, 10.0, 25.0, 50.0, 100.0)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                spacings.forEach { sp ->
                    val label = if (sp == null) "تلقائي Auto" else "${sp.toInt()}m"
                    CadFilterChip(
                        selected = gridConfig.spacingMeters == sp,
                        label = label,
                        onClick = { onUpdate(gridConfig.copy(spacingMeters = sp, enabled = true)) },
                        testTag = "grid_spacing_${sp?.toInt() ?: "auto"}"
                    )
                }
            }

            CadSwitchRow(
                title = "إظهار الشبكة الفرعية (Sub-Grid)",
                checked = gridConfig.showSubGrid,
                onCheckedChange = { onUpdate(gridConfig.copy(showSubGrid = it)) }
            )
            CadSwitchRow(
                title = "إظهار إحداثيات المحاور على الشبكة",
                checked = gridConfig.showAxisLabels,
                onCheckedChange = { onUpdate(gridConfig.copy(showAxisLabels = it)) }
            )
            CadSwitchRow(
                title = "إظهار مؤشر تقاطع المنتصف (Crosshair)",
                checked = gridConfig.showOriginCrosshair,
                onCheckedChange = { onUpdate(gridConfig.copy(showOriginCrosshair = it)) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DxfExportSheet(
    document: SurveyDocument,
    pointStyle: PointStyleConfig,
    textStyle: TextStyleConfig,
    exportConfig: DxfExportConfig,
    onUpdateConfig: (DxfExportConfig) -> Unit,
    onConfirmExport: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CadPanelSurface,
        contentColor = CadTextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "حفظ الملف بصيغة AutoCAD DXF",
                style = MaterialTheme.typography.titleMedium,
                color = CadTextPrimary
            )

            Surface(
                color = CadCanvasDark,
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CadBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "الملف: ${document.fileName.substringBeforeLast('.')}.dxf",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        color = CadCyan
                    )
                    Text(
                        text = "النقاط: ${document.points.size} | PDMODE: ${pointStyle.mode.pdMode} | ACI: ${pointStyle.aciColor.aci}",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        color = CadTextSecondary
                    )
                    Text(
                        text = "الطبقات: SDR_POINTS, SDR_TEXT_PT, SDR_TEXT_ELEV, SDR_TEXT_CODE",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        color = CadTextSecondary
                    )
                }
            }

            // DXF Point Size in Drawing Units (meters)
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("حجم النقطة في DXF (\$PDSIZE)", style = MaterialTheme.typography.labelLarge, color = CadCyan)
                    Text(
                        text = "${String.format(Locale.US, "%.2f", exportConfig.pointSizeMeters)} m",
                        fontFamily = JetBrainsMonoFamily,
                        color = CadTextPrimary,
                        fontSize = 12.sp
                    )
                }
                Slider(
                    value = exportConfig.pointSizeMeters.toFloat(),
                    onValueChange = { onUpdateConfig(exportConfig.copy(pointSizeMeters = it.toDouble())) },
                    valueRange = 0.1f..3.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = CadCyan,
                        activeTrackColor = CadCyan,
                        inactiveTrackColor = CadSurfaceVariant
                    )
                )
            }

            // DXF Text Height in Drawing Units (meters)
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("ارتفاع الكتابة في DXF (Text Height)", style = MaterialTheme.typography.labelLarge, color = CadCyan)
                    Text(
                        text = "${String.format(Locale.US, "%.2f", exportConfig.textHeightMeters)} m",
                        fontFamily = JetBrainsMonoFamily,
                        color = CadTextPrimary,
                        fontSize = 12.sp
                    )
                }
                Slider(
                    value = exportConfig.textHeightMeters.toFloat(),
                    onValueChange = { onUpdateConfig(exportConfig.copy(textHeightMeters = it.toDouble())) },
                    valueRange = 0.1f..5.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = CadCyan,
                        activeTrackColor = CadCyan,
                        inactiveTrackColor = CadSurfaceVariant
                    )
                )
            }

            CadSwitchRow(
                title = "حفظ الإحداثيات ثلاثية الأبعاد 3D (Z Elevation)",
                checked = exportConfig.use3dPoints,
                onCheckedChange = { onUpdateConfig(exportConfig.copy(use3dPoints = it)) }
            )
            CadSwitchRow(
                title = "تضمين خطوط الشبكة (SDR_GRID) داخل DXF",
                checked = exportConfig.includeGrid,
                onCheckedChange = { onUpdateConfig(exportConfig.copy(includeGrid = it)) }
            )

            Button(
                onClick = onConfirmExport,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CadCyan,
                    contentColor = CadCanvasDark
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("confirm_export_dxf_button")
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("اختيار مكان الحفظ (.dxf)", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AciColorPaletteRow(
    selected: CadAciColor,
    onSelect: (CadAciColor) -> Unit,
    tagPrefix: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CadAciColor.entries.forEach { aci ->
            val isSelected = aci == selected
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSelect(aci) }
                    .padding(4.dp)
                    .testTag("${tagPrefix}_${aci.aci}")
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(aci.color)
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) CadCyan else CadBorder,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = aci.labelAr,
                            tint = if (aci == CadAciColor.WHITE || aci == CadAciColor.YELLOW || aci == CadAciColor.LIME || aci == CadAciColor.CYAN) {
                                Color.Black
                            } else {
                                Color.White
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${aci.aci}",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    color = if (isSelected) CadCyan else CadTextSecondary
                )
            }
        }
    }
}

@Composable
private fun CadFilterChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, fontSize = 12.sp) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = CadCyan.copy(alpha = 0.2f),
            selectedLabelColor = CadCyan,
            containerColor = CadSurfaceVariant,
            labelColor = CadTextSecondary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = CadBorder,
            selectedBorderColor = CadCyan
        ),
        modifier = Modifier.testTag(testTag)
    )
}

@Composable
private fun CadSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CadSurfaceVariant)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, color = CadTextPrimary)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = CadCanvasDark, checkedTrackColor = CadCyan)
        )
    }
}
