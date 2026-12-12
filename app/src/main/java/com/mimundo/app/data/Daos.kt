package com.mimundo.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MundoDao {
    @Query("SELECT * FROM mundos ORDER BY fechaCreacion DESC")
    fun getAll(): Flow<List<Mundo>>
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
    @Insert
    suspend fun insert(mensaje: Mensaje): Long
}