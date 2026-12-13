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
class ExportImportIntegrationTest {
    private lateinit var db: AppDatabase
    private lateinit var manager: ExportManager
    private lateinit var context: Context
    private lateinit var file: File
    @Before fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        manager = ExportManager(db)
        file = File(context.cacheDir, "export_integration_" + System.currentTimeMillis() + ".json")
    }
    @After fun tearDown() { db.close(); if (file.exists()) file.delete() }
    private fun uri() = Uri.fromFile(file)
    @Test fun export_no_contiene_claves_sensibles() = runBlocking {
        db.mundoDao().insert(Mundo(nombre="Test", descripcion="desc"))
        assertTrue(manager.exportar(context, uri()).isSuccess)
        val txt = file.readText().lowercase()
        assertFalse(txt.contains("apikey")); assertFalse(txt.contains("password"))
        assertFalse(txt.contains("token")); assertFalse(txt.contains("secret"))
    }
    @Test fun importar_dos_veces_falla_por_pk_duplicada() = runBlocking {
        val id = db.mundoDao().insert(Mundo(nombre="M", descripcion=""))
        assertTrue(manager.exportar(context, uri()).isSuccess)
        db.mundoDao().delete(db.mundoDao().obtenerPorId(id)!!)
        assertTrue(manager.importar(context, uri()).isSuccess)
        assertTrue(manager.importar(context, uri()).isFailure)
    }
    @Test fun importar_paquete_vacio_es_noop() = runBlocking {
        file.writeText("""{"version":2,"mundos":[],"personajes":[],"historias":[],"mensajes":[]}""")
        val r = manager.importar(context, uri())
        assertTrue(r.isSuccess); assertEquals(0, r.getOrThrow().mundosImportados)
        assertFalse(r.getOrThrow().huboHuerfanos)
    }
    @Test fun import_falla_deja_db_intacta() = runBlocking {
        val original = db.mundoDao().insert(Mundo(nombre="Original", descripcion=""))
        val count = db.mundoDao().getAllSnapshot().size
        file.writeText("""
        {"version":2,"mundos":[
          {"id":999,"nombre":"Temporal","descripcion":"","reglasMagiaTecnologia":"","facciones":"","ubicacionesClave":"","semillaConflicto":"","estadoActual":"","fechaCreacion":100},
          {"id":$original,"nombre":"Duplicado","descripcion":"","reglasMagiaTecnologia":"","facciones":"","ubicacionesClave":"","semillaConflicto":"","estadoActual":"","fechaCreacion":100}
        ],"personajes":[],"historias":[],"mensajes":[]}
        """.trimIndent())
        val r = manager.importar(context, uri())
        assertTrue(r.isFailure); assertEquals(count, db.mundoDao().getAllSnapshot().size)
        assertEquals("Original", db.mundoDao().obtenerPorId(original)?.nombre)
        assertNull(db.mundoDao().obtenerPorId(999L))
    }
}
