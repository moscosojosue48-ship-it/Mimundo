package com.mimundo.app.ui.saf
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.documentfile.provider.DocumentFile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
@Composable fun rememberLauncherCarpeta(onPick: (Uri?) -> Unit) =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { onPick(it) }
@Composable fun rememberLauncherCrearArchivo(onCreate: (Uri?) -> Unit): (String) -> Unit {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { onCreate(it) }
    return remember(launcher) { { nombre: String -> launcher.launch(nombre) } }
}
@Composable fun rememberLauncherAbrirArchivo(onOpen: (Uri?) -> Unit): () -> Unit {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { onOpen(it) }
    return remember(launcher) { { launcher.launch(arrayOf("application/json", "text/json", "*/*")) } }
}
fun nombreArchivoExport(): String {
    val fecha = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(Date())
    return "mimundo_" + fecha + ".json"
}
fun persistirPermiso(context: Context, uri: Uri, escritura: Boolean = true) {
    val flags = if (escritura) Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        else Intent.FLAG_GRANT_READ_URI_PERMISSION
    try { context.contentResolver.takePersistableUriPermission(uri, flags) }
    catch (_: SecurityException) { /* Proveedor sin permisos persistentes. */ }
}
fun uriAccesible(context: Context, uri: Uri): Boolean = try {
    DocumentFile.fromSingleUri(context, uri)?.canRead() == true || DocumentFile.fromTreeUri(context, uri)?.canRead() == true
} catch (_: Exception) { false }
