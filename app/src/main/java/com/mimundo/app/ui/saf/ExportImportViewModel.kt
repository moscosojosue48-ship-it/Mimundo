package com.mimundo.app.ui.saf
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mimundo.app.data.AppContainer
import com.mimundo.app.data.ImportReport
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
sealed class ExportImportUiState {
    data object Idle : ExportImportUiState()
    data object Exportando : ExportImportUiState()
    data object Importando : ExportImportUiState()
    data class ExportOk(val mensaje: String) : ExportImportUiState()
    data class ImportOk(val reporte: ImportReport) : ExportImportUiState()
    data class Error(val mensaje: String) : ExportImportUiState()
}
class ExportImportViewModel(app: Application) : AndroidViewModel(app) {
    private val manager = AppContainer(app).exportManager
    private val _ui = MutableStateFlow<ExportImportUiState>(ExportImportUiState.Idle)
    val ui: StateFlow<ExportImportUiState> = _ui.asStateFlow()
    fun exportar(uri: Uri) {
        if (_ui.value is ExportImportUiState.Exportando || _ui.value is ExportImportUiState.Importando) return
        _ui.value = ExportImportUiState.Exportando
        viewModelScope.launch {
            manager.exportar(getApplication(), uri)
                .onSuccess { _ui.value = ExportImportUiState.ExportOk("Datos exportados correctamente") }
                .onFailure { _ui.value = ExportImportUiState.Error("Error al exportar: " + (it.message ?: "desconocido")) }
        }
    }
    fun importar(uri: Uri) {
        if (_ui.value is ExportImportUiState.Exportando || _ui.value is ExportImportUiState.Importando) return
        _ui.value = ExportImportUiState.Importando
        viewModelScope.launch {
            manager.importar(getApplication(), uri)
                .onSuccess { _ui.value = ExportImportUiState.ImportOk(it) }
                .onFailure { _ui.value = ExportImportUiState.Error("Error al importar: " + (it.message ?: "desconocido")) }
        }
    }
    fun reset() { _ui.value = ExportImportUiState.Idle }
}
