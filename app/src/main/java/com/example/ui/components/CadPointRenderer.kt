package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.PointDisplayMode

fun DrawScope.drawCadPointSymbol(
    center: Offset,
    radiusPx: Float,
    mode: PointDisplayMode,
    color: Color,
    strokeWidthPx: Float = 2f
) {
    val r = radiusPx.coerceAtLeast(2.5f)
    val stroke = Stroke(width = strokeWidthPx)

    when (mode) {
        PointDisplayMode.DOT -> {
            drawCircle(color = color, radius = (r * 0.38f).coerceAtLeast(2.2f), center = center)
        }
        PointDisplayMode.PLUS -> {
            drawPlus(center, r, color, strokeWidthPx)
        }
        PointDisplayMode.CROSS -> {
            drawCross(center, r * 0.85f, color, strokeWidthPx)
        }
        PointDisplayMode.TICK -> {
            drawLine(
                color = color,
                start = Offset(center.x, center.y - r),
                end = Offset(center.x, center.y),
                strokeWidth = strokeWidthPx
            )
            drawCircle(color = color, radius = 1.8f, center = center)
        }
        PointDisplayMode.CIRCLE_DOT -> {
            drawCircle(color = color, radius = r * 0.82f, center = center, style = stroke)
            drawCircle(color = color, radius = (r * 0.22f).coerceAtLeast(1.6f), center = center)
        }
        PointDisplayMode.CIRCLE_PLUS -> {
            drawCircle(color = color, radius = r * 0.72f, center = center, style = stroke)
            drawPlus(center, r * 1.05f, color, strokeWidthPx)
        }
        PointDisplayMode.CIRCLE_CROSS -> {
            drawCircle(color = color, radius = r * 0.72f, center = center, style = stroke)
            drawCross(center, r * 0.92f, color, strokeWidthPx)
        }
        PointDisplayMode.SQUARE_DOT -> {
            val half = r * 0.75f
            drawRect(
                color = color,
                topLeft = Offset(center.x - half, center.y - half),
                size = Size(half * 2f, half * 2f),
                style = stroke
            )
            drawCircle(color = color, radius = (r * 0.22f).coerceAtLeast(1.6f), center = center)
        }
        PointDisplayMode.SQUARE_PLUS -> {
            val half = r * 0.72f
            drawRect(
                color = color,
                topLeft = Offset(center.x - half, center.y - half),
                size = Size(half * 2f, half * 2f),
                style = stroke
            )
            drawPlus(center, r * 1.05f, color, strokeWidthPx)
        }
        PointDisplayMode.SQUARE_CROSS -> {
            val half = r * 0.72f
            drawRect(
                color = color,
                topLeft = Offset(center.x - half, center.y - half),
                size = Size(half * 2f, half * 2f),
                style = stroke
            )
            drawCross(center, r * 0.92f, color, strokeWidthPx)
        }
        PointDisplayMode.STATION_MARK -> {
            val half = r * 0.82f
            drawRect(
                color = color,
                topLeft = Offset(center.x - half, center.y - half),
                size = Size(half * 2f, half * 2f),
                style = stroke
            )
            drawCircle(color = color, radius = r * 0.56f, center = center, style = stroke)
            drawCross(center, r * 0.95f, color, strokeWidthPx)
        }
    }
}

private fun DrawScope.drawPlus(center: Offset, r: Float, color: Color, strokeWidth: Float) {
    drawLine(
        color = color,
        start = Offset(center.x - r, center.y),
        end = Offset(center.x + r, center.y),
        strokeWidth = strokeWidth
    )
    drawLine(
        color = color,
        start = Offset(center.x, center.y - r),
        end = Offset(center.x, center.y + r),
        strokeWidth = strokeWidth
    )
}

private fun DrawScope.drawCross(center: Offset, r: Float, color: Color, strokeWidth: Float) {
    drawLine(
        color = color,
        start = Offset(center.x - r, center.y - r),
        end = Offset(center.x + r, center.y + r),
        strokeWidth = strokeWidth
    )
    drawLine(
        color = color,
        start = Offset(center.x - r, center.y + r),
        end = Offset(center.x + r, center.y - r),
        strokeWidth = strokeWidth
    )
}
