package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CadAmber
import com.example.ui.theme.CadBorder
import com.example.ui.theme.CadCanvasDark
import com.example.ui.theme.CadCyan
import com.example.ui.theme.CadGridMajor
import com.example.ui.theme.CadGridMinor
import com.example.ui.theme.CadPanelSurface
import com.example.ui.theme.CadTextPrimary
import com.example.ui.theme.CadTextSecondary
import com.example.ui.theme.JetBrainsMonoFamily

@Composable
fun EmptyWorkspaceStartTab(
    onOpenSdrClick: () -> Unit,
    onLoadSampleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CadCanvasDark),
        contentAlignment = Alignment.Center
    ) {
        // Subtle AutoCAD Start-Tab Blueprint Grid Backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minor = 24.dp.toPx()
            val major = minor * 4f
            var x = 0f
            while (x < size.width) {
                drawLine(CadGridMinor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += minor
            }
            var y = 0f
            while (y < size.height) {
                drawLine(CadGridMinor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += minor
            }
            x = 0f
            while (x < size.width) {
                drawLine(CadGridMajor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.4f)
                x += major
            }
            y = 0f
            while (y < size.height) {
                drawLine(CadGridMajor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.4f)
                y += major
            }
        }

        Surface(
            color = CadPanelSurface.copy(alpha = 0.94f),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CadBorder),
            shadowElevation = 8.dp,
            modifier = Modifier
                .padding(20.dp)
                .widthIn(max = 460.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // CAD Prism Target Emblem
                Surface(
                    color = CadCanvasDark,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CadCyan.copy(alpha = 0.5f)),
                    modifier = Modifier.size(64.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = CadCyan,
                            radius = 18.dp.toPx(),
                            center = center,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx())
                        )
                        drawLine(
                            color = CadTextPrimary,
                            start = Offset(center.x - 24.dp.toPx(), center.y),
                            end = Offset(center.x + 24.dp.toPx(), center.y),
                            strokeWidth = 1.6.dp.toPx()
                        )
                        drawLine(
                            color = CadTextPrimary,
                            start = Offset(center.x, center.y - 24.dp.toPx()),
                            end = Offset(center.x, center.y + 24.dp.toPx()),
                            strokeWidth = 1.6.dp.toPx()
                        )
                        drawCircle(color = CadAmber, radius = 3.5.dp.toPx(), center = center)
                    }
                }

                Text(
                    text = "مستعرض ملفات التوتال استيشن SDR",
                    style = MaterialTheme.typography.titleLarge,
                    color = CadTextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "استدعاء ملفات SDR الخارجة من أجهزة التوتال استيشن، عرض النقاط في تبويب هندسي مثل أوتوكاد مع شبكة Grid، التحكم الكامل في استايل النقط والكتابة، ثم التصدير بصيغة DXF.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CadTextSecondary,
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = onOpenSdrClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadCyan,
                        contentColor = CadCanvasDark
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("start_open_sdr_button")
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("استدعاء ملف SDR", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                OutlinedButton(
                    onClick = onLoadSampleClick,
                    border = BorderStroke(1.dp, CadBorder),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("start_sample_sdr_button")
                ) {
                    Icon(Icons.Default.Science, contentDescription = null, tint = CadAmber, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("فتح ملف SDR تجريبي للمعاينة", color = CadTextPrimary, fontSize = 13.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Sokkia SDR33 / SDR20  •  08KI / 08TP / 02TP  •  AutoCAD DXF",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        color = CadTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
