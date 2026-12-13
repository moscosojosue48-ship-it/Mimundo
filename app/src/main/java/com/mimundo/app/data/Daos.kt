package com.mimundo.app.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MundoDao {
    @Query("SELECT * FROM mundos ORDER BY fechaCreacion DESC") fun getAll(): Flow<List<Mundo>>
    @Query("SELECT * FROM mundos WHERE id = :id") suspend fun obtenerPorId(id: Long): Mundo?
    @Query("SELECT * FROM mundos ORDER BY id ASC") suspend fun getAllSnapshot(): List<Mundo>
    @Insert suspend fun insert(mundo: Mundo): Long
    @Update suspend fun update(mundo: Mundo)
    @Delete suspend fun delete(mundo: Mundo)
}
@Dao
interface PersonajeDao {
    @Query("SELECT * FROM personajes WHERE mundoId = :mundoId") fun getByMundo(mundoId: Long): Flow<List<Personaje>>
    @Query("SELECT * FROM personajes WHERE id = :id") suspend fun obtenerPorId(id: Long): Personaje?
    @Query("SELECT * FROM personajes ORDER BY id ASC") suspend fun getAllSnapshot(): List<Personaje>
    @Insert suspend fun insert(personaje: Personaje): Long
    @Update suspend fun update(personaje: Personaje)
    @Delete suspend fun delete(personaje: Personaje)
}
@Dao
interface HistoriaDao {
    @Query("SELECT * FROM historias WHERE mundoId = :mundoId") fun getByMundo(mundoId: Long): Flow<List<Historia>>
    @Query("SELECT * FROM historias WHERE personajeId = :personajeId") fun getByPersonaje(personajeId: Long): Flow<List<Historia>>
    @Query("SELECT * FROM historias WHERE id = :id") suspend fun obtenerPorId(id: Long): Historia?
    @Query("SELECT * FROM historias ORDER BY id ASC") suspend fun getAllSnapshot(): List<Historia>
    @Insert suspend fun insert(historia: Historia): Long
    @Update suspend fun update(historia: Historia)
    @Delete suspend fun delete(historia: Historia)
}
@Dao
interface MensajeDao {
    @Query("SELECT * FROM mensajes WHERE historiaId = :historiaId ORDER BY timestamp ASC") fun getByHistoria(historiaId: Long): Flow<List<Mensaje>>
    @Query("SELECT * FROM mensajes WHERE historiaId = :historiaId ORDER BY timestamp ASC") suspend fun obtenerPorHistoria(historiaId: Long): List<Mensaje>
    @Query("SELECT * FROM mensajes ORDER BY id ASC") suspend fun getAllSnapshot(): List<Mensaje>
    @Insert suspend fun insert(mensaje: Mensaje): Long
    @Update suspend fun update(mensaje: Mensaje)
    @Delete suspend fun delete(mensaje: Mensaje)
}
