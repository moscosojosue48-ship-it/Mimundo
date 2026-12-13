package com.mimundo.app

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mimundo.app.data.*
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomIntegrityTest {

    private lateinit var db: AppDatabase

    @Before fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
    }

    @After fun tearDown() { db.close() }

    @Test(expected = SQLiteConstraintException::class)
    fun personaje_con_mundo_inexistente_falla() {
        runBlocking {
            db.personajeDao().insert(
                Personaje(mundoId = 9999, nombre = "X", personalidad = "")
            )
        }
    }

    @Test(expected = SQLiteConstraintException::class)
    fun historia_con_mundo_inexistente_falla() {
        runBlocking {
            db.historiaDao().insert(
                Historia(mundoId = 9999, personajeId = null, titulo = "X", puntoPartida = "")
            )
        }
    }

    @Test(expected = SQLiteConstraintException::class)
    fun mensaje_con_historia_inexistente_falla() {
        runBlocking {
            db.mensajeDao().insert(
                Mensaje(historiaId = 9999, rol = "user", contenido = "X")
            )
        }
    }

    @Test
    fun historia_con_personaje_inexistente_falla_por_fk() {
        runBlocking {
            val mundoId = db.mundoDao().insert(Mundo(nombre = "M", descripcion = ""))
            try {
                db.historiaDao().insert(
                    Historia(mundoId = mundoId, personajeId = 9999, titulo = "X", puntoPartida = "")
                )
                fail("Se esperaba SQLiteConstraintException")
            } catch (_: SQLiteConstraintException) { /* correcto */ }
        }
    }
}
