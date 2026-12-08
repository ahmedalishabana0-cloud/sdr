package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.exporter.DxfExporter
import com.example.model.DxfExportConfig
import com.example.model.GridConfig
import com.example.model.PointStyleConfig
import com.example.model.SurveyDocument
import com.example.model.SurveyPoint
import com.example.model.TextStyleConfig
import com.example.model.WorkspaceViewMode
import com.example.parser.SdrParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class CadModalSheet {
    POINT_STYLE,
    TEXT_STYLE,
    GRID_SETTINGS,
    DXF_EXPORT
}

data class CadTabState(
    val document: SurveyDocument,
    val viewMode: WorkspaceViewMode = WorkspaceViewMode.MODEL_CANVAS,
    val selectedPointId: String? = null,
    val zoomExtentsVersion: Int = 1,
    val focusPointVersion: Int = 0
)

data class SdrUiState(
    val tabs: List<CadTabState> = emptyList(),
    val activeTabIndex: Int = -1,
    val gridConfig: GridConfig = GridConfig(),
    val pointStyle: PointStyleConfig = PointStyleConfig(),
    val textStyle: TextStyleConfig = TextStyleConfig(),
    val exportConfig: DxfExportConfig = DxfExportConfig(),
    val activeSheet: CadModalSheet? = null,
    val statusMessage: String? = null,
    val isErrorStatus: Boolean = false
) {
    val activeTab: CadTabState?
        get() = tabs.getOrNull(activeTabIndex)

    val selectedPoint: SurveyPoint?
        get() {
            val tab = activeTab ?: return null
            val selId = tab.selectedPointId ?: return null
            return tab.document.points.firstOrNull { it.id == selId }
        }
}

class SdrViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SdrUiState())
    val uiState: StateFlow<SdrUiState> = _uiState.asStateFlow()

    fun openSdrContent(fileName: String, content: String) {
        when (val result = SdrParser.parse(content, fileName)) {
            is SdrParser.ParseResult.Success -> {
                val doc = result.document
                _uiState.update { state ->
                    val newTabs = state.tabs + CadTabState(document = doc)
                    state.copy(
                        tabs = newTabs,
                        activeTabIndex = newTabs.lastIndex,
                        statusMessage = "تم استدعاء ${doc.fileName} (${doc.points.size} نقطة)",
                        isErrorStatus = false
                    )
                }
            }
            is SdrParser.ParseResult.Error -> {
                _uiState.update {
                    it.copy(
                        statusMessage = result.messageAr,
                        isErrorStatus = true
                    )
                }
            }
        }
    }

    fun loadSampleSdr() {
        openSdrContent("Survey_Sample.sdr", SdrParser.buildSampleSdrContent())
    }

    fun selectTab(index: Int) {
        _uiState.update { state ->
            if (index in state.tabs.indices) {
                state.copy(activeTabIndex = index)
            } else state
        }
    }

    fun closeTab(index: Int) {
        _uiState.update { state ->
            if (index !in state.tabs.indices) return@update state
            val updated = state.tabs.toMutableList().apply { removeAt(index) }
            val nextActive = when {
                updated.isEmpty() -> -1
                state.activeTabIndex >= updated.size -> updated.lastIndex
                state.activeTabIndex > index -> state.activeTabIndex - 1
                else -> state.activeTabIndex
            }
            state.copy(tabs = updated, activeTabIndex = nextActive)
        }
    }

    fun setViewMode(mode: WorkspaceViewMode) {
        updateActiveTab { it.copy(viewMode = mode) }
    }

    fun selectPoint(pointId: String?, centerOnPoint: Boolean = false) {
        updateActiveTab { tab ->
            tab.copy(
                selectedPointId = pointId,
                viewMode = if (centerOnPoint) WorkspaceViewMode.MODEL_CANVAS else tab.viewMode,
                focusPointVersion = if (centerOnPoint && pointId != null) tab.focusPointVersion + 1 else tab.focusPointVersion
            )
        }
    }

    fun triggerZoomExtents() {
        updateActiveTab { it.copy(zoomExtentsVersion = it.zoomExtentsVersion + 1) }
    }

    fun toggleGrid() {
        _uiState.update {
            it.copy(gridConfig = it.gridConfig.copy(enabled = !it.gridConfig.enabled))
        }
    }

    fun toggleGridLabels() {
        _uiState.update {
            it.copy(gridConfig = it.gridConfig.copy(showAxisLabels = !it.gridConfig.showAxisLabels))
        }
    }

    fun toggleAllLabels() {
        _uiState.update { state ->
            val anyVisible = state.textStyle.showPointId || state.textStyle.showElevation || state.textStyle.showCode
            val next = !anyVisible
            state.copy(
                textStyle = state.textStyle.copy(
                    showPointId = next,
                    showElevation = next,
                    showCode = next
                )
            )
        }
    }

    fun updateGridConfig(config: GridConfig) {
        _uiState.update { it.copy(gridConfig = config) }
    }

    fun updatePointStyle(style: PointStyleConfig) {
        _uiState.update { it.copy(pointStyle = style) }
    }

    fun updateTextStyle(style: TextStyleConfig) {
        _uiState.update { it.copy(textStyle = style) }
    }

    fun updateExportConfig(config: DxfExportConfig) {
        _uiState.update { it.copy(exportConfig = config) }
    }

    fun openSheet(sheet: CadModalSheet) {
        _uiState.update { it.copy(activeSheet = sheet) }
    }

    fun dismissSheet() {
        _uiState.update { it.copy(activeSheet = null) }
    }

    fun buildDxfOutput(): Pair<String, String>? {
        val state = _uiState.value
        val doc = state.activeTab?.document ?: return null
        val baseName = doc.fileName.substringBeforeLast('.').ifBlank { doc.jobName.ifBlank { "survey" } }
        val suggestedName = "$baseName.dxf"
        val dxfContent = DxfExporter.generateDxf(
            document = doc,
            pointStyle = state.pointStyle,
            textStyle = state.textStyle,
            gridConfig = state.gridConfig,
            exportConfig = state.exportConfig
        )
        return suggestedName to dxfContent
    }

    fun notifyMessage(message: String, isError: Boolean = false) {
        _uiState.update { it.copy(statusMessage = message, isErrorStatus = isError) }
    }

    fun clearStatus() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private fun updateActiveTab(transform: (CadTabState) -> CadTabState) {
        _uiState.update { state ->
            val idx = state.activeTabIndex
            if (idx !in state.tabs.indices) return@update state
            val mutable = state.tabs.toMutableList()
            mutable[idx] = transform(mutable[idx])
            state.copy(tabs = mutable)
        }
    }
}
