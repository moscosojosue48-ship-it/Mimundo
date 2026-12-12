package com.mimundo.app.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

object ExportManager {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

    suspend fun exportData(context: Context, uri: Uri, db: AppDatabase) {
        withContext(Dispatchers.IO) {
            val exportPackage = ExportPackage(
                mundos = emptyList(),
                personajes = emptyList(),
                historias = emptyList(),
                mensajes = emptyList()
            )
            
            val jsonString = json.encodeToString(ExportPackage.serializer(), exportPackage)
            
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                outputStream.write(jsonString.toByteArray())
            }
        }
    }
}