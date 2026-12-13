package com.mimundo.app.ui.saf
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaExportImport(onVolver: () -> Unit, vm: ExportImportViewModel = viewModel()) {
    val context = LocalContext.current
    val ui by vm.ui.collectAsStateWithLifecycle()
    val crear = rememberLauncherCrearArchivo { uri ->
        if (uri != null) { persistirPermiso(context, uri, true); vm.exportar(uri) }
    }
    val abrir = rememberLauncherAbrirArchivo { uri ->
        if (uri != null) { persistirPermiso(context, uri, false); vm.importar(uri) }
    }
    Scaffold(topBar = {
        TopAppBar(title = { Text("Exportar / Importar") }, navigationIcon = {
            IconButton(onClick = onVolver) { Icon(Icons.Default.ArrowBack, contentDescription = "Volver") }
        })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Copia de seguridad", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Guarda tus mundos, personajes, historias y mensajes en un archivo JSON. Puedes restaurarlo en otro teléfono.")
            HorizontalDivider()
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null)
                        Spacer(Modifier.width(8.dp)); Text("Exportar datos", style = MaterialTheme.typography.titleMedium)
                    }
                    Text("Elige dónde guardar el archivo JSON.")
                    Button(onClick = { crear(nombreArchivoExport()) },
                        enabled = ui !is ExportImportUiState.Exportando && ui !is ExportImportUiState.Importando,
                        modifier = Modifier.fillMaxWidth()) {
                        if (ui is ExportImportUiState.Exportando) {
                            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp)); Text("Exportando...")
                        } else { Icon(Icons.Default.CloudUpload, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Exportar a JSON") }
                    }
                }
            }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CloudDownload, contentDescription = null)
                        Spacer(Modifier.width(8.dp)); Text("Importar datos", style = MaterialTheme.typography.titleMedium)
                    }
                    Text("Los datos se agregarán a los existentes. Si hay IDs duplicados, la operación completa se cancelará.")
                    OutlinedButton(onClick = abrir,
                        enabled = ui !is ExportImportUiState.Exportando && ui !is ExportImportUiState.Importando,
                        modifier = Modifier.fillMaxWidth()) {
                        if (ui is ExportImportUiState.Importando) {
                            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp)); Text("Importando...")
                        } else { Icon(Icons.Default.CloudDownload, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Importar desde JSON") }
                    }
                }
            }
            when (val state = ui) {
                is ExportImportUiState.ExportOk -> ResultCard("Exportación exitosa", state.mensaje, MaterialTheme.colorScheme.primaryContainer, vm::reset)
                is ExportImportUiState.ImportOk -> ResultCard(
                    if (state.reporte.huboHuerfanos) "Importación con advertencias" else "Importación exitosa",
                    state.reporte.resumenLegible(),
                    if (state.reporte.huboHuerfanos) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer,
                    vm::reset)
                is ExportImportUiState.Error -> ResultCard("Error", state.mensaje, MaterialTheme.colorScheme.errorContainer, vm::reset)
                else -> Unit
            }
            HorizontalDivider()
            Text("Nota de seguridad", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text("El archivo no incluye tu clave API ni la configuración del proveedor. Solo contiene mundos, personajes, historias y mensajes.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ResultCard(title: String, message: String, color: androidx.compose.ui.graphics.Color, close: () -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = color)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium); Text(message)
            TextButton(onClick = close, modifier = Modifier.align(Alignment.End)) { Text("Cerrar") }
        }
    }
}
