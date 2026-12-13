package com.mimundo.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MundoDao {
    @Query("SELECT * FROM mundos ORDER BY fechaCreacion DESC")
    fun getAll(): Flow<List<Mundo>>

    // NUEVO: necesario para tests de integridad y para el flujo de detalle
    @Query("SELECT * FROM mundos WHERE id = :id")
    suspend fun obtenerPorId(id: Long): Mundo?

    @Insert
    suspend fun insert(mundo: Mundo): Long

    @Update
    suspend fun update(mundo: Mundo)

    @Delete
    suspend fun delete(mundo: Mundo)
}

@Dao
interface PersonajeDao {
    @Query("SELECT * FROM personajes WHERE mundoId = :mundoId")
    fun getByMundo(mundoId: Long): Flow<List<Personaje>>

    // NUEVO: necesario para tests y para verificar CASCADE
    @Query("SELECT * FROM personajes WHERE id = :id")
    suspend fun obtenerPorId(id: Long): Personaje?

    @Insert
    suspend fun insert(personaje: Personaje): Long

    @Update
    suspend fun update(personaje: Personaje)

    @Delete
    suspend fun delete(personaje: Personaje)
}

@Dao
interface HistoriaDao {
    @Query("SELECT * FROM historias WHERE mundoId = :mundoId")
    fun getByMundo(mundoId: Long): Flow<List<Historia>>

    // NUEVO: consulta de la nueva relación Historia↔Personaje
    @Query("SELECT * FROM historias WHERE personajeId = :personajeId")
    fun getByPersonaje(personajeId: Long): Flow<List<Historia>>

    // NUEVO: necesario para tests y para verificar SET_NULL
    @Query("SELECT * FROM historias WHERE id = :id")
    suspend fun obtenerPorId(id: Long): Historia?

    @Insert
    suspend fun insert(historia: Historia): Long

    @Update
    suspend fun update(historia: Historia)

    @Delete
    suspend fun delete(historia: Historia)
}

@Dao
interface MensajeDao {
    @Query("SELECT * FROM mensajes WHERE historiaId = :historiaId ORDER BY timestamp ASC")
    fun getByHistoria(historiaId: Long): Flow<List<Mensaje>>

    // NUEVO: versión suspend para tests y para el motor de rolplay (Módulo 4)
    @Query("SELECT * FROM mensajes WHERE historiaId = :historiaId ORDER BY timestamp ASC")
    suspend fun obtenerPorHistoria(historiaId: Long): List<Mensaje>

    @Insert
    suspend fun insert(mensaje: Mensaje): Long

    // NUEVO: completo el CRUD, estaba incompleto
    @Update
    suspend fun update(mensaje: Mensaje)

    @Delete
    suspend fun delete(mensaje: Mensaje)
}
