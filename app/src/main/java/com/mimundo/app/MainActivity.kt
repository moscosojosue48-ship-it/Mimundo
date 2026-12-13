package com.mimundo.app
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mimundo.app.ui.AppNavigation

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) { AppNavigation(viewModel = viewModel) }
            }
        }
    }
}

@Composable
fun PantallaMundos(viewModel: MainViewModel) {
    val mundos by viewModel.mundos.collectAsState()
    var mostrarDialogo by remember { mutableStateOf(false) }
    var nombreNuevo by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Button(onClick = { mostrarDialogo = true }) { Text("Crear Nuevo Mundo") }
        Spacer(Modifier.height(16.dp))
        LazyColumn { items(mundos) { mundo ->
            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text(mundo.nombre, Modifier.padding(16.dp))
            }
        } }
    }
    if (mostrarDialogo) AlertDialog(
        onDismissRequest = { mostrarDialogo = false },
        title = { Text("Nuevo Mundo") },
        text = { OutlinedTextField(value = nombreNuevo, onValueChange = { nombreNuevo = it }, label = { Text("Nombre del mundo") }) },
        confirmButton = { TextButton(onClick = {
            if (nombreNuevo.isNotBlank()) { viewModel.crearMundo(nombreNuevo); nombreNuevo = ""; mostrarDialogo = false }
        }) { Text("Crear") } },
        dismissButton = { TextButton(onClick = { mostrarDialogo = false }) { Text("Cancelar") } }
    )
}
