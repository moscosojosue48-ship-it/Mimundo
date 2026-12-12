package com.mimundo.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "mundos")
@Serializable
data class Mundo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val descripcion: String,
    val reglasMagiaTecnologia: String = "",
    val facciones: String = "",
    val ubicacionesClave: String = "",
    val semillaConflicto: String = "",
    val estadoActual: String = "",
    val fechaCreacion: Long = System.currentTimeMillis()
)

@Entity(tableName = "personajes")
@Serializable
data class Personaje(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mundoId: Long,
    val nombre: String,
    val personalidad: String,
    val objetivoPrincipal: String = "",
    val miedoSecrerto: String = "",
    val estiloHabla: String = "",
    val relaciones: String = "",
    val trasfondo: String = "",
    val fechaCreacion: Long = System.currentTimeMillis()
)

@Entity(tableName = "historias")
@Serializable
data class Historia(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mundoId: Long,
    val personajeId: Long,
    val titulo: String,
    val puntoPartida: String,
    val estadoMundo: String = "",
    val fechaCreacion: Long = System.currentTimeMillis()
)

@Entity(tableName = "mensajes")
@Serializable
data class Mensaje(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val historiaId: Long,
    val rol: String,
    val contenido: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
data class ExportPackage(
    val version: Int = 1,
    val mundos: List<Mundo> = emptyList(),
    val personajes: List<Personaje> = emptyList(),
    val historias: List<Historia> = emptyList(),
    val mensajes: List<Mensaje> = emptyList()
)