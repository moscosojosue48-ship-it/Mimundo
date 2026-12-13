package com.mimundo.app.ui
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mimundo.app.MainViewModel
import com.mimundo.app.PantallaMundos
import com.mimundo.app.ui.saf.PantallaExportImport

object Rutas { const val MUNDOS = "mundos"; const val EXPORT_IMPORT = "export_import" }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(viewModel: MainViewModel, nav: NavHostController = rememberNavController()) {
    NavHost(navController = nav, startDestination = Rutas.MUNDOS) {
        composable(Rutas.MUNDOS) {
            Scaffold(topBar = {
                TopAppBar(title = { Text("Mis Mundos") }, actions = {
                    IconButton(onClick = { nav.navigate(Rutas.EXPORT_IMPORT) }) {
                        Icon(Icons.Default.Settings, contentDescription = "Exportar e importar")
                    }
                })
            }) { padding -> Box(Modifier.padding(padding)) { PantallaMundos(viewModel) } }
        }
        composable(Rutas.EXPORT_IMPORT) { PantallaExportImport(onVolver = { nav.popBackStack() }) }
    }
}
