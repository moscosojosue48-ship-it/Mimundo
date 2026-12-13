package com.mimundo.app

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mimundo.app.data.*
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomCascadeTest {

    private lateinit var db: AppDatabase

    @Before fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
    }

    @After fun tearDown() { db.close() }

    @Test
    fun borrar_mundo_cascada_a_personajes_historias_y_mensajes() = runBlocking {
        val mundoId = db.mundoDao().insert(Mundo(nombre = "M", descripcion = ""))
        val personajeId = db.personajeDao().insert(
            Personaje(mundoId = mundoId, nombre = "P", personalidad = "")
        )
        val historiaId = db.historiaDao().insert(
            Historia(mundoId = mundoId, personajeId = personajeId,
                     titulo = "H", puntoPartida = "")
        )
        db.mensajeDao().insert(
            Mensaje(historiaId = historiaId, rol = "user", contenido = "hola")
        )

        db.mundoDao().delete(db.mundoDao().obtenerPorId(mundoId)!!)

        assertNull(db.personajeDao().obtenerPorId(personajeId))
        assertNull(db.historiaDao().obtenerPorId(historiaId))
        assertEquals(0, db.mensajeDao().obtenerPorHistoria(historiaId).size)
    }

    @Test
    fun borrar_personaje_deja_historia_con_personajeId_null() = runBlocking {
        val mundoId = db.mundoDao().insert(Mundo(nombre = "M", descripcion = ""))
        val personajeId = db.personajeDao().insert(
            Personaje(mundoId = mundoId, nombre = "P", personalidad = "")
        )
        val historiaId = db.historiaDao().insert(
            Historia(mundoId = mundoId, personajeId = personajeId,
                     titulo = "H", puntoPartida = "")
        )
        db.mensajeDao().insert(
            Mensaje(historiaId = historiaId, rol = "user", contenido = "hola")
        )

        db.personajeDao().delete(db.personajeDao().obtenerPorId(personajeId)!!)

        val historia = db.historiaDao().obtenerPorId(historiaId)
        assertNotNull("La historia debe sobrevivir al borrado del personaje", historia)
        assertNull("personajeId debe quedar NULL", historia!!.personajeId)
        assertEquals("Los mensajes deben sobrevivir", 1,
            db.mensajeDao().obtenerPorHistoria(historiaId).size)
    }

    @Test
    fun borrar_historia_cascada_a_mensajes() = runBlocking {
        val mundoId = db.mundoDao().insert(Mundo(nombre = "M", descripcion = ""))
        val historiaId = db.historiaDao().insert(
            Historia(mundoId = mundoId, personajeId = null, titulo = "H", puntoPartida = "")
        )
        db.mensajeDao().insert(Mensaje(historiaId = historiaId, rol = "user", contenido = "x"))
        db.mensajeDao().insert(Mensaje(historiaId = historiaId, rol = "assistant", contenido = "y"))

        db.historiaDao().delete(db.historiaDao().obtenerPorId(historiaId)!!)

        assertEquals(0, db.mensajeDao().obtenerPorHistoria(historiaId).size)
    }
}
