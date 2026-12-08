package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.exporter.DxfExporter
import com.example.model.GridConfig
import com.example.model.GridDisplayStyle
import com.example.model.LabelOffsetPosition
import com.example.model.PointDisplayMode
import com.example.model.PointStyleConfig
import com.example.model.SurveyDocument
import com.example.model.SurveyPoint
import com.example.model.TextStyleConfig
import com.example.ui.theme.CadAmber
import com.example.ui.theme.CadAxisEasting
import com.example.ui.theme.CadAxisNorthing
import com.example.ui.theme.CadBorder
import com.example.ui.theme.CadCanvasDark
import com.example.ui.theme.CadCyan
import com.example.ui.theme.CadGridMajor
import com.example.ui.theme.CadGridMinor
import com.example.ui.theme.CadPanelSurface
import com.example.ui.theme.CadTextPrimary
import com.example.ui.theme.CadTextSecondary
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun CadCanvasViewport(
    document: SurveyDocument,
    gridConfig: GridConfig,
    pointStyle: PointStyleConfig,
    textStyle: TextStyleConfig,
    selectedPointId: String?,
    zoomExtentsVersion: Int,
    focusPointVersion: Int,
    onSelectPoint: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    var viewCenterE by remember(document.id) { mutableDoubleStateOf(document.centerEasting) }
    var viewCenterN by remember(document.id) { mutableDoubleStateOf(document.centerNorthing) }
    var pxPerMeter by remember(document.id) { mutableDoubleStateOf(10.0) }
    var initialized by remember(document.id) { mutableStateOf(false) }

    fun fitExtents() {
        if (canvasSize.width <= 0 || canvasSize.height <= 0) return
        val usableW = (canvasSize.width * 0.78).coerceAtLeast(100.0)
        val usableH = (canvasSize.height * 0.72).coerceAtLeast(100.0)
        val scaleX = usableW / document.eastingSpan
        val scaleY = usableH / document.northingSpan
        pxPerMeter = minOf(scaleX, scaleY).coerceIn(0.02, 5000.0)
        viewCenterE = document.centerEasting
        viewCenterN = document.centerNorthing
    }

    LaunchedEffect(document.id, canvasSize, zoomExtentsVersion) {
        if (canvasSize.width > 0 && canvasSize.height > 0) {
            if (!initialized || zoomExtentsVersion > 1) {
                fitExtents()
                initialized = true
            }
        }
    }

    LaunchedEffect(focusPointVersion) {
        if (focusPointVersion > 0 && selectedPointId != null) {
            val pt = document.points.firstOrNull { it.id == selectedPointId }
            if (pt != null) {
                viewCenterE = pt.easting
                viewCenterN = pt.northing
                if (pxPerMeter < 8.0) {
                    pxPerMeter = 12.0
                }
            }
        }
    }

    // Native Paint objects reused cleanly across frames
    val labelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.LEFT
        }
    }
    val gridTextPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(175, 130, 155, 185)
            typeface = Typeface.MONOSPACE
            textSize = with(density) { 9.5.sp.toPx() }
        }
    }

    val activeSpacing = remember(
        gridConfig.spacingMeters,
        canvasSize,
        pxPerMeter
    ) {
        if (gridConfig.spacingMeters != null) {
            gridConfig.spacingMeters
        } else {
            val visWidthMeters = if (canvasSize.width > 0) canvasSize.width / pxPerMeter else document.eastingSpan
            DxfExporter.computeAutoGridSpacing(visWidthMeters)
        }
    }

    val selectedPoint = remember(document.points, selectedPointId) {
        selectedPointId?.let { id -> document.points.firstOrNull { it.id == id } }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CadCanvasDark)
            .onSizeChanged { canvasSize = it }
    ) {
        val hitRadiusPx = with(density) { 28.dp.toPx() }
        val pointRadiusPx = with(density) { (pointStyle.sizeDp / 2f).dp.toPx() }
        val strokeWidthPx = with(density) { 1.6.dp.toPx() }
        val textPx = with(density) { textStyle.fontSizeSp.sp.toPx() }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("cad_model_canvas")
                .pointerInput(document.id) {
                    detectTransformGestures { centroid, pan, zoom, _ ->
                        val halfW = size.width / 2.0
                        val halfH = size.height / 2.0

                        // World coordinate under gesture centroid before zoom
                        val worldAtCentroidE = viewCenterE + (centroid.x - halfW) / pxPerMeter
                        val worldAtCentroidN = viewCenterN - (centroid.y - halfH) / pxPerMeter

                        val newScale = (pxPerMeter * zoom).coerceIn(0.005, 10000.0)
                        pxPerMeter = newScale

                        // Keep world point under centroid stationary, then apply pan
                        val updatedCenterE = worldAtCentroidE - (centroid.x - halfW) / newScale
                        val updatedCenterN = worldAtCentroidN + (centroid.y - halfH) / newScale

                        viewCenterE = updatedCenterE - pan.x / newScale
                        viewCenterN = updatedCenterN + pan.y / newScale
                    }
                }
                .pointerInput(document.id, document.points) {
                    detectTapGestures(
                        onDoubleTap = { fitExtents() },
                        onTap = { tapOffset ->
                            val halfW = size.width / 2.0
                            val halfH = size.height / 2.0
                            var bestId: String? = null
                            var bestDist = hitRadiusPx
                            for (pt in document.points) {
                                val sx = (halfW + (pt.easting - viewCenterE) * pxPerMeter).toFloat()
                                val sy = (halfH - (pt.northing - viewCenterN) * pxPerMeter).toFloat()
                                val d = hypot(sx - tapOffset.x, sy - tapOffset.y)
                                if (d < bestDist) {
                                    bestDist = d
                                    bestId = pt.id
                                }
                            }
                            onSelectPoint(bestId)
                        }
                    )
                }
        ) {
            val halfW = size.width / 2.0
            val halfH = size.height / 2.0
            val visMinE = viewCenterE - halfW / pxPerMeter
            val visMaxE = viewCenterE + halfW / pxPerMeter
            val visMinN = viewCenterN - halfH / pxPerMeter
            val visMaxN = viewCenterN + halfH / pxPerMeter

            // 1. Draw AutoCAD Coordinate Grid
            if (gridConfig.enabled) {
                drawCadGrid(
                    visMinE = visMinE,
                    visMaxE = visMaxE,
                    visMinN = visMinN,
                    visMaxN = visMaxN,
                    viewCenterE = viewCenterE,
                    viewCenterN = viewCenterN,
                    pxPerMeter = pxPerMeter,
                    spacing = activeSpacing,
                    gridConfig = gridConfig,
                    gridTextPaint = gridTextPaint
                )
            }

            // 2. Configure Label Paint
            val typefaceStyle = when {
                textStyle.fontStyle.isBold && textStyle.fontStyle.isItalic -> Typeface.BOLD_ITALIC
                textStyle.fontStyle.isBold -> Typeface.BOLD
                textStyle.fontStyle.isItalic -> Typeface.ITALIC
                else -> Typeface.NORMAL
            }
            val baseTypeface = if (textStyle.fontStyle.isMonospace) Typeface.MONOSPACE else Typeface.SANS_SERIF
            labelPaint.typeface = Typeface.create(baseTypeface, typefaceStyle)
            labelPaint.textSize = textPx
            labelPaint.textAlign = if (textStyle.offsetPosition == LabelOffsetPosition.TOP_LEFT) {
                Paint.Align.RIGHT
            } else {
                Paint.Align.LEFT
            }

            val ptColor = pointStyle.aciColor.color
            val idColorInt = textStyle.aciColor.color.toArgb()
            val elevColorInt = (if (textStyle.separateColors) textStyle.elevationAciColor.color else textStyle.aciColor.color).toArgb()
            val codeColorInt = (if (textStyle.separateColors) textStyle.codeAciColor.color else textStyle.aciColor.color).toArgb()
            val elevPattern = "%.${textStyle.elevationDecimals}f"

            val lineHeightPx = textPx * 1.18f
            val anyLabel = textStyle.showPointId || textStyle.showElevation || textStyle.showCode

            // 3. Render Survey Points & AutoCAD Text Labels
            for (pt in document.points) {
                val sx = (halfW + (pt.easting - viewCenterE) * pxPerMeter).toFloat()
                val sy = (halfH - (pt.northing - viewCenterN) * pxPerMeter).toFloat()

                // Frustum cull with generous padding for labels
                if (sx < -220f || sx > size.width + 220f || sy < -160f || sy > size.height + 160f) {
                    continue
                }

                val center = Offset(sx, sy)
                val isSelected = pt.id == selectedPointId

                if (isSelected) {
                    drawCircle(
                        color = CadCyan.copy(alpha = 0.22f),
                        radius = pointRadiusPx + 14f,
                        center = center
                    )
                    drawCircle(
                        color = CadCyan,
                        radius = pointRadiusPx + 10f,
                        center = center,
                        style = Stroke(
                            width = 2.4f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                        )
                    )
                }

                val symbolMode = if (pt.isStation && pointStyle.highlightStations) {
                    PointDisplayMode.STATION_MARK
                } else {
                    pointStyle.mode
                }
                val symbolColor = if (pt.isStation && pointStyle.highlightStations) {
                    CadAmber
                } else {
                    ptColor
                }

                drawCadPointSymbol(
                    center = center,
                    radiusPx = if (pt.isStation && pointStyle.highlightStations) pointRadiusPx * 1.2f else pointRadiusPx,
                    mode = symbolMode,
                    color = symbolColor,
                    strokeWidthPx = strokeWidthPx
                )

                if (anyLabel) {
                    val gap = pointRadiusPx + 6f
                    val tx = when (textStyle.offsetPosition) {
                        LabelOffsetPosition.TOP_LEFT -> sx - gap
                        else -> sx + gap
                    }
                    var ty = when (textStyle.offsetPosition) {
                        LabelOffsetPosition.TOP_RIGHT, LabelOffsetPosition.TOP_LEFT -> sy - gap * 0.45f
                        LabelOffsetPosition.BOTTOM_RIGHT -> sy + gap + textPx * 0.75f
                        LabelOffsetPosition.CENTER_RIGHT -> sy + textPx * 0.35f
                    }

                    drawIntoCanvas { canvas ->
                        val nc = canvas.nativeCanvas
                        if (textStyle.showPointId) {
                            labelPaint.color = idColorInt
                            nc.drawText(pt.id, tx, ty, labelPaint)
                            ty += lineHeightPx
                        }
                        if (textStyle.showElevation) {
                            labelPaint.color = elevColorInt
                            val elevStr = String.format(Locale.US, elevPattern, pt.elevation)
                            nc.drawText(elevStr, tx, ty, labelPaint)
                            ty += lineHeightPx
                        }
                        if (textStyle.showCode && pt.code.isNotBlank()) {
                            labelPaint.color = codeColorInt
                            nc.drawText(pt.code, tx, ty, labelPaint)
                        }
                    }
                }
            }

            // 4. AutoCAD Viewport Center Crosshair
            if (gridConfig.showOriginCrosshair) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val arm = 22f
                val boxHalf = 5f
                drawLine(
                    color = CadCyan.copy(alpha = 0.55f),
                    start = Offset(cx - arm, cy),
                    end = Offset(cx + arm, cy),
                    strokeWidth = 1.5f
                )
                drawLine(
                    color = CadCyan.copy(alpha = 0.55f),
                    start = Offset(cx, cy - arm),
                    end = Offset(cx, cy + arm),
                    strokeWidth = 1.5f
                )
                drawRect(
                    color = CadCyan.copy(alpha = 0.6f),
                    topLeft = Offset(cx - boxHalf, cy - boxHalf),
                    size = androidx.compose.ui.geometry.Size(boxHalf * 2, boxHalf * 2),
                    style = Stroke(width = 1.4f)
                )
            }
        }

        // Top HUD: Live Coordinate Readout + UCS Axis Badge (Always LTR for numerical precision)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Live CAD Center Coordinates Pill
                Surface(
                    color = CadPanelSurface.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CadBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "E:",
                            color = CadAxisEasting,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = String.format(Locale.US, "%.2f", viewCenterE),
                            color = CadTextPrimary,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "N:",
                            color = CadAxisNorthing,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = String.format(Locale.US, "%.2f", viewCenterN),
                            color = CadTextPrimary,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp
                        )
                        if (gridConfig.enabled) {
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "G:${formatGridStep(activeSpacing)}m",
                                color = CadCyan,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // Point Count & PDMODE Pill
                Surface(
                    color = CadPanelSurface.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CadBorder)
                ) {
                    Text(
                        text = "${document.points.size} PTS | PD:${pointStyle.mode.pdMode}",
                        color = CadTextSecondary,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Right-side CAD Zoom Controls (+, -, Zoom Extents)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CadFloatingIconButton(
                onClick = { pxPerMeter = (pxPerMeter * 1.4).coerceAtMost(10000.0) },
                contentDescription = "تكبير",
                testTag = "zoom_in_button"
            ) {
                Icon(Icons.Default.Add, contentDescription = "تكبير", tint = CadTextPrimary)
            }
            CadFloatingIconButton(
                onClick = { pxPerMeter = (pxPerMeter / 1.4).coerceAtLeast(0.005) },
                contentDescription = "تصغير",
                testTag = "zoom_out_button"
            ) {
                Icon(Icons.Default.Remove, contentDescription = "تصغير", tint = CadTextPrimary)
            }
            CadFloatingIconButton(
                onClick = { fitExtents() },
                contentDescription = "عرض الكل",
                testTag = "zoom_extents_floating_button"
            ) {
                Icon(Icons.Default.FitScreen, contentDescription = "عرض الكل", tint = CadCyan)
            }
        }

        // Bottom-Left Mini AutoCAD UCS Icon (N / E)
        Canvas(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 14.dp, bottom = if (selectedPoint != null) 96.dp else 14.dp)
                .size(40.dp)
        ) {
            val origin = Offset(8f, size.height - 8f)
            // Northing (Y) arrow green
            drawLine(
                color = CadAxisNorthing,
                start = origin,
                end = Offset(origin.x, 4f),
                strokeWidth = 2.5f
            )
            // Easting (X) arrow red
            drawLine(
                color = CadAxisEasting,
                start = origin,
                end = Offset(size.width - 4f, origin.y),
                strokeWidth = 2.5f
            )
            drawCircle(color = CadTextPrimary, radius = 2.5f, center = origin)
        }

        // Selected Point CAD Properties Bar
        if (selectedPoint != null) {
            SelectedPointHud(
                point = selectedPoint,
                decimals = textStyle.elevationDecimals,
                onDismiss = { onSelectPoint(null) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun CadFloatingIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    testTag: String,
    content: @Composable () -> Unit
) {
    Surface(
        color = CadPanelSurface.copy(alpha = 0.9f),
        shape = CircleShape,
        border = androidx.compose.foundation.BorderStroke(1.dp, CadBorder),
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .testTag(testTag)
    ) {
        IconButton(onClick = onClick) {
            content()
        }
    }
}

@Composable
private fun SelectedPointHud(
    point: SurveyPoint,
    decimals: Int,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CadPanelSurface.copy(alpha = 0.96f),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, CadCyan.copy(alpha = 0.65f)),
        shadowElevation = 6.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (point.isStation) CadAmber else CadCyan)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "نقطة: ${point.id}",
                        style = MaterialTheme.typography.titleSmall,
                        color = CadTextPrimary
                    )
                    if (point.code.isNotBlank()) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "[${point.code}]",
                            style = MaterialTheme.typography.labelMedium,
                            color = CadAmber
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = point.recordType,
                        style = MaterialTheme.typography.labelSmall,
                        color = CadTextSecondary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "إغلاق تفاصيل النقطة",
                        tint = CadTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CoordBadge("E (X)", String.format(Locale.US, "%.3f", point.easting), CadAxisEasting)
                    CoordBadge("N (Y)", String.format(Locale.US, "%.3f", point.northing), CadAxisNorthing)
                    CoordBadge("Z (Elev)", String.format(Locale.US, "%.${decimals}f", point.elevation), CadCyan)
                }
            }
        }
    }
}

@Composable
private fun CoordBadge(label: String, value: String, accent: Color) {
    Column {
        Text(
            text = label,
            fontSize = 10.sp,
            fontFamily = JetBrainsMonoFamily,
            color = accent,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontFamily = JetBrainsMonoFamily,
            color = CadTextPrimary
        )
    }
}

private fun DrawScope.drawCadGrid(
    visMinE: Double,
    visMaxE: Double,
    visMinN: Double,
    visMaxN: Double,
    viewCenterE: Double,
    viewCenterN: Double,
    pxPerMeter: Double,
    spacing: Double,
    gridConfig: GridConfig,
    gridTextPaint: Paint
) {
    val halfW = size.width / 2.0
    val halfH = size.height / 2.0

    val startE = floor(visMinE / spacing) * spacing
    val endE = ceil(visMaxE / spacing) * spacing
    val startN = floor(visMinN / spacing) * spacing
    val endN = ceil(visMaxN / spacing) * spacing

    // Sub-grid (5 subdivisions) when LINES mode is active and spacing on screen is wide enough
    if (gridConfig.showSubGrid && gridConfig.style == GridDisplayStyle.LINES) {
        val subSpacing = spacing / 5.0
        val subPx = subSpacing * pxPerMeter
        if (subPx >= 10.0) {
            var se = floor(visMinE / subSpacing) * subSpacing
            var guard = 0
            while (se <= endE && guard < 240) {
                val sx = (halfW + (se - viewCenterE) * pxPerMeter).toFloat()
                drawLine(
                    color = CadGridMinor,
                    start = Offset(sx, 0f),
                    end = Offset(sx, size.height),
                    strokeWidth = 1f
                )
                se += subSpacing
                guard++
            }
            var sn = floor(visMinN / subSpacing) * subSpacing
            guard = 0
            while (sn <= endN && guard < 240) {
                val sy = (halfH - (sn - viewCenterN) * pxPerMeter).toFloat()
                drawLine(
                    color = CadGridMinor,
                    start = Offset(0f, sy),
                    end = Offset(size.width, sy),
                    strokeWidth = 1f
                )
                sn += subSpacing
                guard++
            }
        }
    }

    // Major grid
    when (gridConfig.style) {
        GridDisplayStyle.LINES -> {
            var e = startE
            var guard = 0
            while (e <= endE && guard < 120) {
                val sx = (halfW + (e - viewCenterE) * pxPerMeter).toFloat()
                drawLine(
                    color = CadGridMajor,
                    start = Offset(sx, 0f),
                    end = Offset(sx, size.height),
                    strokeWidth = 1.4f
                )
                e += spacing
                guard++
            }
            var n = startN
            guard = 0
            while (n <= endN && guard < 120) {
                val sy = (halfH - (n - viewCenterN) * pxPerMeter).toFloat()
                drawLine(
                    color = CadGridMajor,
                    start = Offset(0f, sy),
                    end = Offset(size.width, sy),
                    strokeWidth = 1.4f
                )
                n += spacing
                guard++
            }
        }
        GridDisplayStyle.DOTS, GridDisplayStyle.CROSSES -> {
            var e = startE
            var guardE = 0
            while (e <= endE && guardE < 60) {
                val sx = (halfW + (e - viewCenterE) * pxPerMeter).toFloat()
                var n = startN
                var guardN = 0
                while (n <= endN && guardN < 60) {
                    val sy = (halfH - (n - viewCenterN) * pxPerMeter).toFloat()
                    if (gridConfig.style == GridDisplayStyle.DOTS) {
                        drawCircle(
                            color = CadTextSecondary.copy(alpha = 0.55f),
                            radius = 2f,
                            center = Offset(sx, sy)
                        )
                    } else {
                        drawLine(
                            color = CadTextSecondary.copy(alpha = 0.45f),
                            start = Offset(sx - 5f, sy),
                            end = Offset(sx + 5f, sy),
                            strokeWidth = 1.2f
                        )
                        drawLine(
                            color = CadTextSecondary.copy(alpha = 0.45f),
                            start = Offset(sx, sy - 5f),
                            end = Offset(sx, sy + 5f),
                            strokeWidth = 1.2f
                        )
                    }
                    n += spacing
                    guardN++
                }
                e += spacing
                guardE++
            }
        }
    }

    // Edge Coordinate Labels
    if (gridConfig.showAxisLabels) {
        drawIntoCanvas { canvas ->
            val nc = canvas.nativeCanvas
            gridTextPaint.textAlign = Paint.Align.CENTER
            var e = startE
            var guard = 0
            while (e <= endE && guard < 60) {
                val sx = (halfW + (e - viewCenterE) * pxPerMeter).toFloat()
                if (sx in 60f..(size.width - 60f)) {
                    nc.drawText(formatGridCoord(e), sx, size.height - 10f, gridTextPaint)
                }
                e += spacing
                guard++
            }
            gridTextPaint.textAlign = Paint.Align.LEFT
            var n = startN
            guard = 0
            while (n <= endN && guard < 60) {
                val sy = (halfH - (n - viewCenterN) * pxPerMeter).toFloat()
                if (sy in 65f..(size.height - 45f)) {
                    nc.drawText(formatGridCoord(n), 8f, sy - 4f, gridTextPaint)
                }
                n += spacing
                guard++
            }
        }
    }
}

private fun formatGridCoord(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.roundToInt().toString()
    } else {
        String.format(Locale.US, "%.1f", value)
    }
}

private fun formatGridStep(step: Double): String {
    return if (step >= 1.0 && step % 1.0 == 0.0) {
        step.roundToInt().toString()
    } else {
        String.format(Locale.US, "%.1f", step)
    }
}
