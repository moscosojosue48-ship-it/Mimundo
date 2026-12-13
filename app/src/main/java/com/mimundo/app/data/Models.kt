package com.mimundo.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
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

@Entity(
    tableName = "personajes",
    foreignKeys = [
        ForeignKey(
            entity = Mundo::class,
            parentColumns = ["id"],
            childColumns = ["mundoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("mundoId")]
)
@Serializable
data class Personaje(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mundoId: Long,
    val nombre: String,
    val personalidad: String,
    val objetivoPrincipal: String = "",
    val miedoSecreto: String = "",
    val estiloHabla: String = "",
    val relaciones: String = "",
    val trasfondo: String = "",
    val fechaCreacion: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "historias",
    foreignKeys = [
        ForeignKey(
            entity = Mundo::class,
            parentColumns = ["id"],
            childColumns = ["mundoId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Personaje::class,
            parentColumns = ["id"],
            childColumns = ["personajeId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("mundoId"), Index("personajeId")]
)
@Serializable
data class Historia(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mundoId: Long,
    val personajeId: Long?,   // ← cambio: Long → Long? para permitir SET_NULL
    val titulo: String,
    val puntoPartida: String,
    val estadoMundo: String = "",
    val fechaCreacion: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "mensajes",
    foreignKeys = [
        ForeignKey(
            entity = Historia::class,
            parentColumns = ["id"],
            childColumns = ["historiaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("historiaId")]
)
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
