package com.mimundo.app
import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mimundo.app.data.*
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import java.io.File
@RunWith(AndroidJUnit4::class)
class ExportManagerTest {
    private lateinit var db: AppDatabase
    private lateinit var manager: ExportManager
    private lateinit var context: Context
    private lateinit var file: File
    @Before fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        manager = ExportManager(db)
        file = File(context.cacheDir, "export_test.json").also { if (it.exists()) it.delete() }
    }
    @After fun tearDown() { db.close(); if (file.exists()) file.delete() }
    private fun uri() = Uri.fromFile(file)
    @Test fun exportar_escribe_estructura_completa() = runBlocking {
        val m = db.mundoDao().insert(Mundo(nombre="A", descripcion="D"))
        val p = db.personajeDao().insert(Personaje(mundoId=m, nombre="P", personalidad="x"))
        val h = db.historiaDao().insert(Historia(mundoId=m, personajeId=p, titulo="H", puntoPartida=""))
        db.mensajeDao().insert(Mensaje(historiaId=h, rol="user", contenido="hola"))
        val r = manager.exportar(context, uri())
        assertTrue("Export falló: " + r.exceptionOrNull()?.message, r.isSuccess)
        val txt = file.readText()
        assertTrue(txt.contains("\"version\": 2")); assertTrue(txt.contains("\"mundos\""))
        assertTrue(txt.contains("\"A\"")); assertTrue(txt.contains("\"hola\""))
    }
    @Test fun exportar_db_vacia_genera_archivo_valido() = runBlocking {
        assertTrue(manager.exportar(context, uri()).isSuccess)
        val txt = file.readText()
        assertTrue(txt.contains("\"mundos\": []")); assertTrue(txt.contains("\"personajes\": []"))
    }
    @Test fun importar_rechaza_version_futura() = runBlocking {
        file.writeText("""{"version":99,"mundos":[],"personajes":[],"historias":[],"mensajes":[]}""")
        val r = manager.importar(context, uri())
        assertTrue(r.isFailure); assertTrue(r.exceptionOrNull()?.message?.contains("no soportado") == true)
    }
    @Test fun importar_rechaza_json_invalido() = runBlocking {
        file.writeText("esto no es json")
        assertTrue(manager.importar(context, uri()).isFailure)
    }
    @Test fun exportar_importar_round_trip_preserva_todo() = runBlocking {
        val m = db.mundoDao().insert(Mundo(nombre="Reino", descripcion="Selva"))
        val p = db.personajeDao().insert(Personaje(mundoId=m, nombre="Kael", personalidad="Feroz"))
        val h = db.historiaDao().insert(Historia(mundoId=m, personajeId=p, titulo="Guerra", puntoPartida="Bosque"))
        db.mensajeDao().insert(Mensaje(historiaId=h, rol="user", contenido="Avanza"))
        db.mensajeDao().insert(Mensaje(historiaId=h, rol="assistant", contenido="Listo"))
        assertTrue(manager.exportar(context, uri()).isSuccess)
        db.mundoDao().delete(db.mundoDao().obtenerPorId(m)!!)
        val r = manager.importar(context, uri())
        assertTrue("Import falló: " + r.exceptionOrNull()?.message, r.isSuccess)
        assertEquals(1, r.getOrThrow().mundosImportados); assertEquals(1, r.getOrThrow().personajesImportados)
        assertEquals(1, r.getOrThrow().historiasImportadas); assertEquals(2, r.getOrThrow().mensajesImportados)
        assertFalse(r.getOrThrow().huboHuerfanos)
        assertEquals("Reino", db.mundoDao().obtenerPorId(m)?.nombre)
    }
    @Test fun importar_detecta_y_repara_huerfanos() = runBlocking {
        file.writeText("""
        {"version":2,"mundos":[{"id":1,"nombre":"M","descripcion":"","reglasMagiaTecnologia":"","facciones":"","ubicacionesClave":"","semillaConflicto":"","estadoActual":"","fechaCreacion":100}],
         "personajes":[{"id":1,"mundoId":1,"nombre":"P","personalidad":"","objetivoPrincipal":"","miedoSecreto":"","estiloHabla":"","relaciones":"","trasfondo":"","fechaCreacion":100},
         {"id":2,"mundoId":999,"nombre":"Huerfano","personalidad":"","objetivoPrincipal":"","miedoSecreto":"","estiloHabla":"","relaciones":"","trasfondo":"","fechaCreacion":100}],
         "historias":[{"id":1,"mundoId":1,"personajeId":999,"titulo":"H","puntoPartida":"","estadoMundo":"","fechaCreacion":100}],"mensajes":[]}
        """.trimIndent())
        val r = manager.importar(context, uri())
        assertTrue("Import falló: " + r.exceptionOrNull()?.message, r.isSuccess)
        assertTrue(r.getOrThrow().huboHuerfanos); assertEquals(1, r.getOrThrow().personajesImportados)
        assertEquals(1, r.getOrThrow().personajesHuerfanos); assertEquals(1, r.getOrThrow().historiasSinPersonaje)
        assertNull(db.historiaDao().obtenerPorId(1L)?.personajeId)
    }
}
