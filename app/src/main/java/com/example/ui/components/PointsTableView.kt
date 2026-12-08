package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SurveyDocument
import com.example.model.SurveyPoint
import com.example.ui.theme.CadAmber
import com.example.ui.theme.CadBorder
import com.example.ui.theme.CadCanvasDark
import com.example.ui.theme.CadCyan
import com.example.ui.theme.CadPanelSurface
import com.example.ui.theme.CadSurfaceVariant
import com.example.ui.theme.CadTextPrimary
import com.example.ui.theme.CadTextSecondary
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Locale

@Composable
fun PointsTableView(
    document: SurveyDocument,
    selectedPointId: String?,
    decimals: Int,
    onPointRowClick: (SurveyPoint) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    val filteredPoints = remember(document.points, query) {
        val q = query.trim()
        if (q.isEmpty()) document.points
        else document.points.filter {
            it.id.contains(q, ignoreCase = true) || it.code.contains(q, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CadCanvasDark)
            .padding(10.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("بحث برقم النقطة أو الكود...", color = CadTextSecondary, fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CadCyan) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CadCyan,
                unfocusedBorderColor = CadBorder,
                focusedTextColor = CadTextPrimary,
                unfocusedTextColor = CadTextPrimary,
                focusedContainerColor = CadPanelSurface,
                unfocusedContainerColor = CadPanelSurface
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("points_table_search")
        )

        Spacer(Modifier.height(8.dp))

        // Table Header (LTR for CAD numeric columns)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Surface(
                color = CadSurfaceVariant,
                shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pt", Modifier.weight(1.1f), fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = CadCyan, fontSize = 11.sp)
                    Text("Easting (X)", Modifier.weight(1.6f), fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = CadCyan, fontSize = 11.sp)
                    Text("Northing (Y)", Modifier.weight(1.6f), fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = CadCyan, fontSize = 11.sp)
                    Text("Elev (Z)", Modifier.weight(1.1f), fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = CadCyan, fontSize = 11.sp)
                    Text("Code", Modifier.weight(1.0f), fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = CadCyan, fontSize = 11.sp)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CadPanelSurface, RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                    .testTag("points_lazy_table")
            ) {
                items(filteredPoints, key = { "${it.recordType}_${it.id}_${it.easting}_${it.northing}" }) { pt ->
                    val isSelected = pt.id == selectedPointId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isSelected) CadCyan.copy(alpha = 0.14f) else CadPanelSurface)
                            .clickable { onPointRowClick(pt) }
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (pt.isStation) "${pt.id}*" else pt.id,
                            modifier = Modifier.weight(1.1f),
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = if (pt.isStation) CadAmber else CadTextPrimary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = String.format(Locale.US, "%.3f", pt.easting),
                            modifier = Modifier.weight(1.6f),
                            fontFamily = JetBrainsMonoFamily,
                            color = CadTextPrimary,
                            fontSize = 11.sp
                        )
                        Text(
                            text = String.format(Locale.US, "%.3f", pt.northing),
                            modifier = Modifier.weight(1.6f),
                            fontFamily = JetBrainsMonoFamily,
                            color = CadTextPrimary,
                            fontSize = 11.sp
                        )
                        Text(
                            text = String.format(Locale.US, "%.${decimals}f", pt.elevation),
                            modifier = Modifier.weight(1.1f),
                            fontFamily = JetBrainsMonoFamily,
                            color = CadCyan,
                            fontSize = 11.sp
                        )
                        Text(
                            text = pt.code.ifBlank { "-" },
                            modifier = Modifier.weight(1.0f),
                            fontFamily = JetBrainsMonoFamily,
                            color = CadTextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    HorizontalDivider(color = CadBorder.copy(alpha = 0.5f), thickness = 0.6.dp)
                }
            }
        }
    }
}
