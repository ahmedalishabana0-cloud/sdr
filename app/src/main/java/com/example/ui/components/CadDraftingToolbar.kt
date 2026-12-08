package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.GridOff
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.LabelOff
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GridConfig
import com.example.model.PointStyleConfig
import com.example.model.TextStyleConfig
import com.example.ui.theme.CadBorder
import com.example.ui.theme.CadCyan
import com.example.ui.theme.CadPanelSurface
import com.example.ui.theme.CadSurfaceVariant
import com.example.ui.theme.CadTextPrimary
import com.example.ui.theme.CadTextSecondary
import com.example.ui.theme.CadWorkspaceBg
import com.example.ui.theme.JetBrainsMonoFamily

@Composable
fun CadDraftingToolbar(
    gridConfig: GridConfig,
    pointStyle: PointStyleConfig,
    textStyle: TextStyleConfig,
    onToggleGrid: () -> Unit,
    onOpenGridSettings: () -> Unit,
    onOpenPointStyle: () -> Unit,
    onOpenTextStyle: () -> Unit,
    onToggleAllLabels: () -> Unit,
    onZoomExtents: () -> Unit
) {
    val anyLabelsVisible = textStyle.showPointId || textStyle.showElevation || textStyle.showCode

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CadWorkspaceBg)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = CadBorder, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. GRID ON/OFF (AutoCAD F7 button)
            CadToolbarToggleButton(
                label = if (gridConfig.enabled) "GRID: ON" else "GRID: OFF",
                subLabel = "الشبكة",
                isActive = gridConfig.enabled,
                onClick = onToggleGrid,
                testTag = "grid_toggle_button",
                iconContent = {
                    Icon(
                        imageVector = if (gridConfig.enabled) Icons.Default.GridOn else Icons.Default.GridOff,
                        contentDescription = "تبديل الشبكة",
                        tint = if (gridConfig.enabled) CadCyan else CadTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )

            // 2. GRID SETTINGS (Spacing, Style, Subgrid, Axis Labels)
            CadToolbarToggleButton(
                label = gridConfig.spacingMeters?.let { "${it.toInt()}m" } ?: "Auto",
                subLabel = "إعدادات جريد",
                isActive = false,
                onClick = onOpenGridSettings,
                testTag = "grid_settings_button",
                iconContent = {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "إعدادات الشبكة",
                        tint = CadTextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )

            // 3. POINT STYLE (AutoCAD PTYPE / DDPTYPE)
            CadToolbarToggleButton(
                label = "PD:${pointStyle.mode.pdMode}",
                subLabel = "استايل النقط",
                isActive = true,
                accentColor = pointStyle.aciColor.color,
                onClick = onOpenPointStyle,
                testTag = "point_style_button",
                iconContent = {
                    Canvas(modifier = Modifier.size(18.dp)) {
                        drawCadPointSymbol(
                            center = center,
                            radiusPx = size.minDimension * 0.42f,
                            mode = pointStyle.mode,
                            color = pointStyle.aciColor.color,
                            strokeWidthPx = 2f
                        )
                    }
                }
            )

            // 4. TEXT STYLE (AutoCAD STYLE)
            CadToolbarToggleButton(
                label = "${textStyle.fontSizeSp.toInt()}pt",
                subLabel = "استايل الكتابة",
                isActive = anyLabelsVisible,
                accentColor = textStyle.aciColor.color,
                onClick = onOpenTextStyle,
                testTag = "text_style_button",
                iconContent = {
                    Text(
                        text = "Aa",
                        color = textStyle.aciColor.color,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            )

            // 5. LABELS QUICK ON/OFF
            CadToolbarToggleButton(
                label = if (anyLabelsVisible) "TXT: ON" else "TXT: OFF",
                subLabel = "إظهار النصوص",
                isActive = anyLabelsVisible,
                onClick = onToggleAllLabels,
                testTag = "labels_toggle_button",
                iconContent = {
                    Icon(
                        imageVector = if (anyLabelsVisible) Icons.Default.Label else Icons.Default.LabelOff,
                        contentDescription = "تبديل النصوص",
                        tint = if (anyLabelsVisible) CadCyan else CadTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )

            // 6. ZOOM EXTENTS
            CadToolbarToggleButton(
                label = "ZE",
                subLabel = "عرض الكل",
                isActive = false,
                onClick = onZoomExtents,
                testTag = "zoom_extents_toolbar_button",
                iconContent = {
                    Icon(
                        imageVector = Icons.Default.FitScreen,
                        contentDescription = "تكبير لكل النقاط",
                        tint = CadCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
        }
    }
}

@Composable
private fun CadToolbarToggleButton(
    label: String,
    subLabel: String,
    isActive: Boolean,
    accentColor: Color = CadCyan,
    onClick: () -> Unit,
    testTag: String,
    iconContent: @Composable () -> Unit
) {
    val bgColor = if (isActive) accentColor.copy(alpha = 0.13f) else CadPanelSurface
    val borderColor = if (isActive) accentColor.copy(alpha = 0.7f) else CadBorder

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(22.dp),
                contentAlignment = Alignment.Center
            ) {
                iconContent()
            }
            Spacer(Modifier.width(6.dp))
            Column {
                Text(
                    text = subLabel,
                    color = if (isActive) CadTextPrimary else CadTextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 13.sp
                )
                Text(
                    text = label,
                    color = if (isActive) accentColor else CadTextSecondary.copy(alpha = 0.75f),
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 9.5.sp,
                    lineHeight = 11.sp
                )
            }
        }
    }
}
