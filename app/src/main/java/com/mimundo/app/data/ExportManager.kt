package com.mimundo.app.data
import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException

class ExportManager(private val db: AppDatabase, private val json: Json = defaultJson()) {
    companion object {
        const val VERSION_SOPORTADA = 2
        fun defaultJson() = Json { prettyPrint = true; encodeDefaults = true; ignoreUnknownKeys = true; isLenient = false }
    }
    suspend fun exportar(context: Context, uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val paquete = ExportPackage(VERSION_SOPORTADA, db.mundoDao().getAllSnapshot(),
                db.personajeDao().getAllSnapshot(), db.historiaDao().getAllSnapshot(), db.mensajeDao().getAllSnapshot())
            val texto = json.encodeToString(ExportPackage.serializer(), paquete)
            salida(context, uri).use { it.write(texto.toByteArray(Charsets.UTF_8)); it.flush() }
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }
    suspend fun importar(context: Context, uri: Uri): Result<ImportReport> = withContext(Dispatchers.IO) {
        try {
            val texto = entrada(context, uri).use { it.readBytes().toString(Charsets.UTF_8) }
            val paquete = try { json.decodeFromString(ExportPackage.serializer(), texto) }
            catch (e: SerializationException) {
                return@withContext Result.failure(IllegalArgumentException("JSON inválido o formato no reconocido: " + e.message, e))
            }
            if (paquete.version <= 0 || paquete.version > VERSION_SOPORTADA) {
                return@withContext Result.failure(IllegalArgumentException(
                    "Paquete versión " + paquete.version + " no soportado. Esta app acepta hasta versión " + VERSION_SOPORTADA + "."))
            }
            val mundoIds = paquete.mundos.map { it.id }.toSet()
            val personajesValidos = paquete.personajes.filter { it.mundoId in mundoIds }
            val personajeIdsValidos = personajesValidos.map { it.id }.toSet()
            val historiasBase = paquete.historias.filter { it.mundoId in mundoIds }
            val historiasValidas = historiasBase.map { it.copy(personajeId = it.personajeId?.takeIf { id -> id in personajeIdsValidos }) }
            val historiaIdsValidas = historiasValidas.map { it.id }.toSet()
            val mensajesValidos = paquete.mensajes.filter { it.historiaId in historiaIdsValidas }
            val reporte = ImportReport(
                paquete.mundos.size, personajesValidos.size, historiasValidas.size, mensajesValidos.size,
                paquete.personajes.size - personajesValidos.size, paquete.historias.size - historiasBase.size,
                historiasBase.count { it.personajeId != null && it.personajeId !in personajeIdsValidos },
                paquete.mensajes.size - mensajesValidos.size)
            db.withTransaction {
                paquete.mundos.forEach { db.mundoDao().insert(it) }
                personajesValidos.forEach { db.personajeDao().insert(it) }
                historiasValidas.forEach { db.historiaDao().insert(it) }
                mensajesValidos.forEach { db.mensajeDao().insert(it) }
            }
            Result.success(reporte)
        } catch (e: Exception) { Result.failure(e) }
    }
    // file:// se usa solo en tests con archivos del cache privado; SAF real entrega content://.
    private fun salida(context: Context, uri: Uri) =
        if (uri.scheme == "file") FileOutputStream(File(requireNotNull(uri.path)))
        else context.contentResolver.openOutputStream(uri, "wt") ?: throw IOException("No se pudo abrir el archivo para escritura")
    private fun entrada(context: Context, uri: Uri) =
        if (uri.scheme == "file") FileInputStream(File(requireNotNull(uri.path)))
        else context.contentResolver.openInputStream(uri) ?: throw IOException("No se pudo abrir el archivo para lectura")
}
data class ImportReport(
    val mundosImportados: Int, val personajesImportados: Int, val historiasImportadas: Int, val mensajesImportados: Int,
    val personajesHuerfanos: Int, val historiasSinMundo: Int, val historiasSinPersonaje: Int, val mensajesSinHistoria: Int
) {
    val huboHuerfanos get() = personajesHuerfanos + historiasSinMundo + historiasSinPersonaje + mensajesSinHistoria > 0
    fun resumenLegible() = buildString {
        append("Importado: " + mundosImportados + " mundos, " + personajesImportados + " personajes, " +
            historiasImportadas + " historias, " + mensajesImportados + " mensajes.")
        if (huboHuerfanos) {
            append("\n\n⚠ Referencias omitidas o reparadas:")
            if (personajesHuerfanos > 0) append("\n• " + personajesHuerfanos + " personajes sin mundo")
            if (historiasSinMundo > 0) append("\n• " + historiasSinMundo + " historias sin mundo")
            if (historiasSinPersonaje > 0) append("\n• " + historiasSinPersonaje + " historias sin personaje")
            if (mensajesSinHistoria > 0) append("\n• " + mensajesSinHistoria + " mensajes sin historia")
        }
    }
}
