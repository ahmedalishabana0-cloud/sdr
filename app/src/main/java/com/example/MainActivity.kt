package com.example

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.WorkspaceViewMode
import com.example.ui.components.CadCanvasViewport
import com.example.ui.components.CadDraftingToolbar
import com.example.ui.components.CadTopAndTabsBar
import com.example.ui.components.DxfExportSheet
import com.example.ui.components.EmptyWorkspaceStartTab
import com.example.ui.components.GridSettingsSheet
import com.example.ui.components.PointStyleSheet
import com.example.ui.components.PointsTableView
import com.example.ui.components.TextStyleSheet
import com.example.ui.theme.CadBorder
import com.example.ui.theme.CadCanvasDark
import com.example.ui.theme.CadCyan
import com.example.ui.theme.CadPanelSurface
import com.example.ui.theme.CadRed
import com.example.ui.theme.CadTextPrimary
import com.example.ui.theme.SdrCadTheme
import com.example.ui.viewmodel.CadModalSheet
import com.example.ui.viewmodel.SdrViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.nio.charset.Charset

class MainActivity : ComponentActivity() {

    private val viewModel: SdrViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        handleIncomingIntent(intent)

        setContent {
            SdrCadTheme {
                SdrCadApp(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        val uri = intent?.data ?: return
        if (intent.action == Intent.ACTION_VIEW) {
            val fileName = resolveFileName(uri) ?: "imported.sdr"
            val text = readTextFromUri(uri)
            if (text != null) {
                viewModel.openSdrContent(fileName, text)
            } else {
                viewModel.notifyMessage("تعذر قراءة الملف المحدد.", isError = true)
            }
        }
    }

    private fun resolveFileName(uri: Uri): String? {
        return try {
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            } ?: uri.lastPathSegment?.substringAfterLast('/')
        } catch (_: Exception) {
            uri.lastPathSegment?.substringAfterLast('/')
        }
    }

    private fun readTextFromUri(uri: Uri): String? {
        return try {
            contentResolver.openInputStream(uri)?.use { stream ->
                val bytes = stream.readBytes()
                bytes.toString(Charset.forName("UTF-8"))
            }
        } catch (_: Exception) {
            null
        }
    }
}

@Composable
fun SdrCadApp(viewModel: SdrViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var pendingDxfContent by remember { mutableStateOf<String?>(null) }
    var pendingDxfName by remember { mutableStateOf<String>("survey.dxf") }

    // Open SDR document launcher (zero-permission SAF)
    val openSdrLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    val name = try {
                        context.contentResolver.query(
                            uri,
                            arrayOf(OpenableColumns.DISPLAY_NAME),
                            null,
                            null,
                            null
                        )?.use { c ->
                            if (c.moveToFirst()) {
                                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                                if (idx >= 0) c.getString(idx) else null
                            } else null
                        }
                    } catch (_: Exception) {
                        null
                    } ?: uri.lastPathSegment?.substringAfterLast('/') ?: "survey.sdr"

                    val text = try {
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            stream.readBytes().toString(Charsets.UTF_8)
                        }
                    } catch (_: Exception) {
                        null
                    }
                    name to text
                }
                val (name, content) = result
                if (content != null) {
                    viewModel.openSdrContent(name, content)
                } else {
                    viewModel.notifyMessage("تعذر قراءة ملف SDR المختار.", isError = true)
                }
            }
        }
    }

    // Save DXF document launcher (zero-permission SAF)
    val saveDxfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/dxf")
    ) { uri: Uri? ->
        val contentToWrite = pendingDxfContent
        if (uri != null && contentToWrite != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    try {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(contentToWrite.toByteArray(Charsets.UTF_8))
                            out.flush()
                        }
                        true
                    } catch (_: Exception) {
                        false
                    }
                }
                pendingDxfContent = null
                if (ok) {
                    viewModel.notifyMessage("تم حفظ الملف بنجاح بصيغة DXF ($pendingDxfName)")
                } else {
                    viewModel.notifyMessage("فشل حفظ ملف DXF.", isError = true)
                }
            }
        } else {
            pendingDxfContent = null
        }
    }

    // Status Snackbar observer
    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatus()
        }
    }

    val activeTab = uiState.activeTab

    // Back handling for Points Table -> Model Canvas or open sheets
    if (uiState.activeSheet != null) {
        BackHandler { viewModel.dismissSheet() }
    } else if (activeTab != null && activeTab.viewMode == WorkspaceViewMode.POINTS_TABLE) {
        BackHandler { viewModel.setViewMode(WorkspaceViewMode.MODEL_CANVAS) }
    }

    Scaffold(
        containerColor = CadCanvasDark,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = CadPanelSurface,
                    contentColor = if (uiState.isErrorStatus) CadRed else CadCyan,
                    actionColor = CadTextPrimary
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CadCanvasDark)
                .padding(innerPadding)
        ) {
            CadTopAndTabsBar(
                tabs = uiState.tabs,
                activeTabIndex = uiState.activeTabIndex,
                onOpenSdrClick = { openSdrLauncher.launch(arrayOf("*/*")) },
                onExportDxfClick = { viewModel.openSheet(CadModalSheet.DXF_EXPORT) },
                onSelectTab = viewModel::selectTab,
                onCloseTab = viewModel::closeTab,
                onSwitchViewMode = viewModel::setViewMode
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            ) {
                if (activeTab == null) {
                    EmptyWorkspaceStartTab(
                        onOpenSdrClick = { openSdrLauncher.launch(arrayOf("*/*")) },
                        onLoadSampleClick = { viewModel.loadSampleSdr() }
                    )
                } else {
                    when (activeTab.viewMode) {
                        WorkspaceViewMode.MODEL_CANVAS -> {
                            CadCanvasViewport(
                                document = activeTab.document,
                                gridConfig = uiState.gridConfig,
                                pointStyle = uiState.pointStyle,
                                textStyle = uiState.textStyle,
                                selectedPointId = activeTab.selectedPointId,
                                zoomExtentsVersion = activeTab.zoomExtentsVersion,
                                focusPointVersion = activeTab.focusPointVersion,
                                onSelectPoint = { ptId -> viewModel.selectPoint(ptId) }
                            )
                        }
                        WorkspaceViewMode.POINTS_TABLE -> {
                            PointsTableView(
                                document = activeTab.document,
                                selectedPointId = activeTab.selectedPointId,
                                decimals = uiState.textStyle.elevationDecimals,
                                onPointRowClick = { pt ->
                                    viewModel.selectPoint(pt.id, centerOnPoint = true)
                                }
                            )
                        }
                    }
                }
            }

            if (activeTab != null) {
                CadDraftingToolbar(
                    gridConfig = uiState.gridConfig,
                    pointStyle = uiState.pointStyle,
                    textStyle = uiState.textStyle,
                    onToggleGrid = viewModel::toggleGrid,
                    onOpenGridSettings = { viewModel.openSheet(CadModalSheet.GRID_SETTINGS) },
                    onOpenPointStyle = { viewModel.openSheet(CadModalSheet.POINT_STYLE) },
                    onOpenTextStyle = { viewModel.openSheet(CadModalSheet.TEXT_STYLE) },
                    onToggleAllLabels = viewModel::toggleAllLabels,
                    onZoomExtents = viewModel::triggerZoomExtents
                )
            }
        }
    }

    // Modal AutoCAD Configuration Sheets
    when (uiState.activeSheet) {
        CadModalSheet.POINT_STYLE -> {
            PointStyleSheet(
                pointStyle = uiState.pointStyle,
                onUpdate = viewModel::updatePointStyle,
                onDismiss = viewModel::dismissSheet
            )
        }
        CadModalSheet.TEXT_STYLE -> {
            TextStyleSheet(
                textStyle = uiState.textStyle,
                onUpdate = viewModel::updateTextStyle,
                onDismiss = viewModel::dismissSheet
            )
        }
        CadModalSheet.GRID_SETTINGS -> {
            GridSettingsSheet(
                gridConfig = uiState.gridConfig,
                onUpdate = viewModel::updateGridConfig,
                onDismiss = viewModel::dismissSheet
            )
        }
        CadModalSheet.DXF_EXPORT -> {
            val doc = activeTab?.document
            if (doc != null) {
                DxfExportSheet(
                    document = doc,
                    pointStyle = uiState.pointStyle,
                    textStyle = uiState.textStyle,
                    exportConfig = uiState.exportConfig,
                    onUpdateConfig = viewModel::updateExportConfig,
                    onConfirmExport = {
                        val generated = viewModel.buildDxfOutput()
                        viewModel.dismissSheet()
                        if (generated != null) {
                            pendingDxfName = generated.first
                            pendingDxfContent = generated.second
                            saveDxfLauncher.launch(generated.first)
                        }
                    },
                    onDismiss = viewModel::dismissSheet
                )
            }
        }
        null -> Unit
    }
}
