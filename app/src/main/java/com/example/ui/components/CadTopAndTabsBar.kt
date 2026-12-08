package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WorkspaceViewMode
import com.example.ui.theme.CadAmber
import com.example.ui.theme.CadBorder
import com.example.ui.theme.CadCanvasDark
import com.example.ui.theme.CadCyan
import com.example.ui.theme.CadPanelSurface
import com.example.ui.theme.CadSurfaceVariant
import com.example.ui.theme.CadTextPrimary
import com.example.ui.theme.CadTextSecondary
import com.example.ui.theme.CadWorkspaceBg
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.CadTabState

@Composable
fun CadTopAndTabsBar(
    tabs: List<CadTabState>,
    activeTabIndex: Int,
    onOpenSdrClick: () -> Unit,
    onExportDxfClick: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onCloseTab: (Int) -> Unit,
    onSwitchViewMode: (WorkspaceViewMode) -> Unit
) {
    val activeTab = tabs.getOrNull(activeTabIndex)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CadWorkspaceBg)
            .statusBarsPadding()
    ) {
        // Top AutoCAD Ribbon / Action Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = CadCyan.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CadCyan.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "SDR",
                        color = CadCyan,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = activeTab?.document?.jobName ?: "عارض Total Station",
                        style = MaterialTheme.typography.titleSmall,
                        color = CadTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (activeTab != null) {
                            "${activeTab.document.points.size} نقطة • ${activeTab.document.fileName}"
                        } else {
                            "استيراد SDR • عرض أوتوكاد • تصدير DXF"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = CadTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onOpenSdrClick,
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CadBorder),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 10.dp,
                        vertical = 6.dp
                    ),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("open_sdr_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = "فتح ملف SDR",
                        tint = CadCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("فتح SDR", color = CadTextPrimary, fontSize = 12.sp)
                }

                if (activeTab != null) {
                    Button(
                        onClick = onExportDxfClick,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CadCyan,
                            contentColor = CadCanvasDark
                        ),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        ),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("export_dxf_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = "حفظ DXF",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text("DXF", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // AutoCAD File Tabs Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF10141B))
                .padding(top = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                if (tabs.isEmpty()) {
                    CadFileTabChip(
                        title = "Start",
                        isActive = true,
                        closable = false,
                        onClick = {},
                        onClose = {}
                    )
                } else {
                    tabs.forEachIndexed { index, tab ->
                        CadFileTabChip(
                            title = tab.document.fileName,
                            isActive = index == activeTabIndex,
                            closable = true,
                            onClick = { onSelectTab(index) },
                            onClose = { onCloseTab(index) }
                        )
                    }
                    // "+" Add new drawing tab button like AutoCAD
                    IconButton(
                        onClick = onOpenSdrClick,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("add_tab_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "فتح تبويب SDR جديد",
                            tint = CadTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // AutoCAD Model vs Data Table switcher on the right of the tab strip
            if (activeTab != null) {
                Row(
                    modifier = Modifier
                        .padding(end = 8.dp, bottom = 4.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(CadPanelSurface)
                        .border(1.dp, CadBorder, RoundedCornerShape(6.dp))
                ) {
                    val isCanvas = activeTab.viewMode == WorkspaceViewMode.MODEL_CANVAS
                    ViewSwitchChip(
                        label = "Model",
                        icon = Icons.Default.GridView,
                        selected = isCanvas,
                        onClick = { onSwitchViewMode(WorkspaceViewMode.MODEL_CANVAS) },
                        testTag = "view_mode_model"
                    )
                    ViewSwitchChip(
                        label = "الجدول",
                        icon = Icons.Default.TableChart,
                        selected = !isCanvas,
                        onClick = { onSwitchViewMode(WorkspaceViewMode.POINTS_TABLE) },
                        testTag = "view_mode_table"
                    )
                }
            }
        }
        HorizontalDivider(color = CadBorder, thickness = 1.dp)
    }
}

@Composable
private fun CadFileTabChip(
    title: String,
    isActive: Boolean,
    closable: Boolean,
    onClick: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
            .background(if (isActive) CadCanvasDark else CadSurfaceVariant.copy(alpha = 0.65f))
            .clickable(onClick = onClick)
            .testTag("cad_file_tab_$title")
    ) {
        // Active CAD top accent stripe
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(if (isActive) CadCyan else Color.Transparent)
        )
        Row(
            modifier = Modifier.padding(
                start = 12.dp,
                end = if (closable) 6.dp else 12.dp,
                top = 7.dp,
                bottom = 7.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = if (isActive) CadTextPrimary else CadTextSecondary,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 12.sp,
                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (closable) {
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "إغلاق التبويب $title",
                    tint = if (isActive) CadTextSecondary else CadTextSecondary.copy(alpha = 0.6f),
                    modifier = Modifier
                        .size(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .clickable(onClick = onClose)
                )
            }
        }
    }
}

@Composable
private fun ViewSwitchChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .background(if (selected) CadCyan.copy(alpha = 0.2f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) CadCyan else CadTextSecondary,
            modifier = Modifier.size(14.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            color = if (selected) CadCyan else CadTextSecondary,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
