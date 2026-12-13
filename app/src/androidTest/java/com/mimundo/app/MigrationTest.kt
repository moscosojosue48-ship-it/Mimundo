package com.mimundo.app

import android.content.Context
import android.database.sqlite.SQLiteDatabase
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
class MigrationTest {

    private val dbName = "mimundo_migration_test.db"
    private lateinit var context: Context
    private var db: AppDatabase? = null

    @Before fun setup() {
        context = ApplicationProvider.getApplicationContext()
        context.deleteDatabase(dbName)
    }

    @After fun tearDown() {
        db?.close()
        context.deleteDatabase(dbName)
    }

    private fun crearBaseV1() {
        val path = context.getDatabasePath(dbName)
        path.parentFile?.mkdirs()
        val v1 = SQLiteDatabase.openOrCreateDatabase(path, null)
        v1.execSQL("""
            CREATE TABLE `mundos` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `nombre` TEXT NOT NULL,
                `descripcion` TEXT NOT NULL,
                `reglasMagiaTecnologia` TEXT NOT NULL,
                `facciones` TEXT NOT NULL,
                `ubicacionesClave` TEXT NOT NULL,
                `semillaConflicto` TEXT NOT NULL,
                `estadoActual` TEXT NOT NULL,
                `fechaCreacion` INTEGER NOT NULL
            )
        """.trimIndent())
        v1.execSQL("""
            CREATE TABLE `personajes` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `mundoId` INTEGER NOT NULL,
                `nombre` TEXT NOT NULL,
                `personalidad` TEXT NOT NULL,
                `objetivoPrincipal` TEXT NOT NULL,
                `miedoSecreto` TEXT NOT NULL,
                `estiloHabla` TEXT NOT NULL,
                `relaciones` TEXT NOT NULL,
                `trasfondo` TEXT NOT NULL,
                `fechaCreacion` INTEGER NOT NULL
            )
        """.trimIndent())
        v1.execSQL("""
            CREATE TABLE `historias` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `mundoId` INTEGER NOT NULL,
                `personajeId` INTEGER NOT NULL,
                `titulo` TEXT NOT NULL,
                `puntoPartida` TEXT NOT NULL,
                `estadoMundo` TEXT NOT NULL,
                `fechaCreacion` INTEGER NOT NULL
            )
        """.trimIndent())
        v1.execSQL("""
            CREATE TABLE `mensajes` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `historiaId` INTEGER NOT NULL,
                `rol` TEXT NOT NULL,
                `contenido` TEXT NOT NULL,
                `timestamp` INTEGER NOT NULL
            )
        """.trimIndent())
        v1.execSQL("INSERT INTO mundos VALUES (1,'M','D','','','','','',100)")
        v1.execSQL("INSERT INTO personajes VALUES (1,1,'P','per','obj','miedo','estilo','rel','tras',100)")
        v1.execSQL("INSERT INTO historias VALUES (1,1,1,'H','inicio','',100)")
        v1.execSQL("INSERT INTO mensajes VALUES (1,1,'user','hola',100)")
        v1.version = 1
        v1.close()
    }

    @Test
    fun migracion_1_a_2_preserva_datos_validos() = runBlocking {
        crearBaseV1()
        db = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .build()

        val mundo = db!!.mundoDao().obtenerPorId(1L)
        assertNotNull(mundo); assertEquals("M", mundo!!.nombre)

        val personaje = db!!.personajeDao().obtenerPorId(1L)
        assertNotNull(personaje); assertEquals(1L, personaje!!.mundoId)

        val historia = db!!.historiaDao().obtenerPorId(1L)
        assertNotNull(historia)
        assertEquals(1L, historia!!.mundoId)
        assertEquals(1L, historia.personajeId)

        val mensajes = db!!.mensajeDao().obtenerPorHistoria(1L)
        assertEquals(1, mensajes.size)
        assertEquals("hola", mensajes.first().contenido)
    }

    @Test
    fun migracion_1_a_2_recupera_huerfanos_sin_perder_registros() = runBlocking {
        crearBaseV1()
        // Insertar huérfanos en v1 antes de migrar
        val path = context.getDatabasePath(dbName)
        val v1 = SQLiteDatabase.openDatabase(path.path, null, SQLiteDatabase.OPEN_READWRITE)
        v1.execSQL("INSERT INTO personajes VALUES (2, 9999, 'Huerfano', '', '', '', '', '', '', 200)")
        v1.execSQL("INSERT INTO historias VALUES (2, 1, 9999, 'H huerfana', '', '', 200)")
        v1.execSQL("INSERT INTO mensajes VALUES (2, 9999, 'user', 'msg huerfano', 200)")
        v1.close()

        db = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .build()

        // El personaje huérfano debe existir, reasignado a un mundo real
        val p2 = db!!.personajeDao().obtenerPorId(2L)
        assertNotNull("El personaje huérfano no debe perderse", p2)
        assertTrue(p2!!.mundoId > 0)

        // La historia huérfana debe existir, con personajeId = NULL
        val h2 = db!!.historiaDao().obtenerPorId(2L)
        assertNotNull("La historia con personaje huérfano no debe perderse", h2)
        assertNull(h2!!.personajeId)

        // El mensaje huérfano debe existir en [Mensajes recuperados].
        // Consultamos la tabla completa porque el ID de esa historia se genera durante la migración.
        val cursor = db!!.openHelper.readableDatabase.query(
            "SELECT COUNT(*) FROM mensajes WHERE contenido = 'msg huerfano'"
        )
        cursor.use {
            assertTrue("No se pudo consultar el conteo de mensajes", it.moveToFirst())
            assertEquals("El mensaje huérfano no debe perderse", 1L, it.getLong(0))
        }
    }
}
