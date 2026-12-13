package com.mimundo.app

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mimundo.app.data.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomCrudTest {

    private lateinit var db: AppDatabase

    @Before fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
    }

    @After fun tearDown() { db.close() }

    @Test
    fun insertar_y_leer_cada_entidad() = runBlocking {
        val mundoId = db.mundoDao().insert(
            Mundo(nombre = "Reino", descripcion = "Un reino lejano")
        )
        val personajeId = db.personajeDao().insert(
            Personaje(
                mundoId = mundoId, nombre = "Kael", personalidad = "Valiente",
                objetivoPrincipal = "Vengar a su hermano"
            )
        )
        val historiaId = db.historiaDao().insert(
            Historia(
                mundoId = mundoId, personajeId = personajeId,
                titulo = "El exilio", puntoPartida = "Bosque oscuro"
            )
        )
        db.mensajeDao().insert(
            Mensaje(historiaId = historiaId, rol = "user", contenido = "Camino al norte")
        )

        // Consulta
        val mundo = db.mundoDao().obtenerPorId(mundoId)
        assertEquals("Reino", mundo?.nombre)

        val personaje = db.personajeDao().obtenerPorId(personajeId)
        assertEquals("Kael", personaje?.nombre)
        assertEquals("Vengar a su hermano", personaje?.objetivoPrincipal)

        val historia = db.historiaDao().obtenerPorId(historiaId)
        assertEquals("El exilio", historia?.titulo)
        assertEquals(personajeId, historia?.personajeId)

        val mensajes = db.mensajeDao().obtenerPorHistoria(historiaId)
        assertEquals(1, mensajes.size)
        assertEquals("Camino al norte", mensajes.first().contenido)
    }

    @Test
    fun flow_de_mundos_emite_al_insertar() = runBlocking {
        val emision = db.mundoDao().getAll().first()
        assertTrue(emision.isEmpty())

        db.mundoDao().insert(Mundo(nombre = "A", descripcion = ""))
        db.mundoDao().insert(Mundo(nombre = "B", descripcion = ""))

        val tras = db.mundoDao().getAll().first()
        assertEquals(2, tras.size)
    }
}
