package com.mimundo.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Mundo::class, Personaje::class, Historia::class, Mensaje::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mundoDao(): MundoDao
    abstract fun personajeDao(): PersonajeDao
    abstract fun historiaDao(): HistoriaDao
    abstract fun mensajeDao(): MensajeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mimundo_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // ---------------------------------------------------------------
                // FASE 1 — Detección de huérfanos ANTES de tocar nada
                // ---------------------------------------------------------------
                val hayPersonajesHuerfanos = contar(db,
                    "SELECT COUNT(*) FROM personajes WHERE mundoId NOT IN (SELECT id FROM mundos)")
                val hayHistoriasMundoHuerfano = contar(db,
                    "SELECT COUNT(*) FROM historias WHERE mundoId NOT IN (SELECT id FROM mundos)")
                val hayMensajesHuerfanos = contar(db,
                    "SELECT COUNT(*) FROM mensajes WHERE historiaId NOT IN (SELECT id FROM historias)")

                // ---------------------------------------------------------------
                // FASE 2 — Crear entidades de recuperación si hay huérfanos
                // (no se descarta ningún registro; se reasigna)
                // ---------------------------------------------------------------
                var mundoRecuperacionId: Long = -1L
                if (hayPersonajesHuerfanos || hayHistoriasMundoHuerfano || hayMensajesHuerfanos) {

                    db.query("SELECT id FROM mundos WHERE nombre = '[Recuperados]' LIMIT 1")
                        .use { c -> if (c.moveToFirst()) mundoRecuperacionId = c.getLong(0) }

                    if (mundoRecuperacionId == -1L) {
                        db.execSQL(
                            """
                            INSERT INTO mundos
                              (nombre, descripcion, reglasMagiaTecnologia, facciones,
                               ubicacionesClave, semillaConflicto, estadoActual, fechaCreacion)
                            VALUES ('[Recuperados]',
                                    'Creado durante la migración v1→v2 para preservar datos huérfanos',
                                    '', '', '', '', '', ${System.currentTimeMillis()})
                            """.trimIndent()
                        )
                        db.query("SELECT last_insert_rowid()")
                            .use { c -> if (c.moveToFirst()) mundoRecuperacionId = c.getLong(0) }
                    }
                }

                // ---------------------------------------------------------------
                // FASE 3 — Recrear PERSONAJES con FK a mundos + índice
                // ---------------------------------------------------------------
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `personajes_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `mundoId` INTEGER NOT NULL,
                        `nombre` TEXT NOT NULL,
                        `personalidad` TEXT NOT NULL,
                        `objetivoPrincipal` TEXT NOT NULL,
                        `miedoSecreto` TEXT NOT NULL,
                        `estiloHabla` TEXT NOT NULL,
                        `relaciones` TEXT NOT NULL,
                        `trasfondo` TEXT NOT NULL,
                        `fechaCreacion` INTEGER NOT NULL,
                        FOREIGN KEY(`mundoId`) REFERENCES `mundos`(`id`) ON DELETE CASCADE
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO `personajes_new`
                      (`id`, `mundoId`, `nombre`, `personalidad`, `objetivoPrincipal`,
                       `miedoSecreto`, `estiloHabla`, `relaciones`, `trasfondo`, `fechaCreacion`)
                    SELECT `id`,
                           CASE WHEN `mundoId` IN (SELECT `id` FROM `mundos`)
                                THEN `mundoId` ELSE $mundoRecuperacionId END,
                           `nombre`, `personalidad`, `objetivoPrincipal`,
                           `miedoSecreto`, `estiloHabla`, `relaciones`, `trasfondo`, `fechaCreacion`
                    FROM `personajes`
                """.trimIndent())
                db.execSQL("DROP TABLE `personajes`")
                db.execSQL("ALTER TABLE `personajes_new` RENAME TO `personajes`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_personajes_mundoId` ON `personajes` (`mundoId`)")

                // ---------------------------------------------------------------
                // FASE 4 — Recrear HISTORIAS con FK a mundos (CASCADE) y a personajes (SET NULL)
                // personajeId pasa a NULLABLE, por eso la nueva tabla no lo marca NOT NULL
                // ---------------------------------------------------------------
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `historias_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `mundoId` INTEGER NOT NULL,
                        `personajeId` INTEGER,
                        `titulo` TEXT NOT NULL,
                        `puntoPartida` TEXT NOT NULL,
                        `estadoMundo` TEXT NOT NULL,
                        `fechaCreacion` INTEGER NOT NULL,
                        FOREIGN KEY(`mundoId`) REFERENCES `mundos`(`id`) ON DELETE CASCADE,
                        FOREIGN KEY(`personajeId`) REFERENCES `personajes`(`id`) ON DELETE SET NULL
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO `historias_new`
                      (`id`, `mundoId`, `personajeId`, `titulo`, `puntoPartida`,
                       `estadoMundo`, `fechaCreacion`)
                    SELECT `id`,
                           CASE WHEN `mundoId` IN (SELECT `id` FROM `mundos`)
                                THEN `mundoId` ELSE $mundoRecuperacionId END,
                           CASE WHEN `personajeId` IN (SELECT `id` FROM `personajes`)
                                THEN `personajeId` ELSE NULL END,
                           `titulo`, `puntoPartida`, `estadoMundo`, `fechaCreacion`
                    FROM `historias`
                """.trimIndent())

                // Si hay mensajes huérfanos, creamos una Historia de recuperación ANTES
                // de dropear la tabla vieja, para que esos mensajes no se pierdan.
                var historiaRecuperacionId: Long = -1L
                if (hayMensajesHuerfanos && mundoRecuperacionId != -1L) {
                    db.query(
                        "SELECT id FROM historias_new WHERE titulo = '[Mensajes recuperados]' LIMIT 1"
                    ).use { c -> if (c.moveToFirst()) historiaRecuperacionId = c.getLong(0) }

                    if (historiaRecuperacionId == -1L) {
                        db.execSQL(
                            """
                            INSERT INTO `historias_new`
                              (`mundoId`, `personajeId`, `titulo`, `puntoPartida`,
                               `estadoMundo`, `fechaCreacion`)
                            VALUES ($mundoRecuperacionId, NULL, '[Mensajes recuperados]',
                                    '', '', ${System.currentTimeMillis()})
                            """.trimIndent()
                        )
                        db.query("SELECT last_insert_rowid()")
                            .use { c -> if (c.moveToFirst()) historiaRecuperacionId = c.getLong(0) }
                    }
                }

                db.execSQL("DROP TABLE `historias`")
                db.execSQL("ALTER TABLE `historias_new` RENAME TO `historias`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_historias_mundoId` ON `historias` (`mundoId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_historias_personajeId` ON `historias` (`personajeId`)")

                // ---------------------------------------------------------------
                // FASE 5 — Recrear MENSAJES con FK a historias + índice
                // ---------------------------------------------------------------
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `mensajes_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `historiaId` INTEGER NOT NULL,
                        `rol` TEXT NOT NULL,
                        `contenido` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL,
                        FOREIGN KEY(`historiaId`) REFERENCES `historias`(`id`) ON DELETE CASCADE
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO `mensajes_new`
                      (`id`, `historiaId`, `rol`, `contenido`, `timestamp`)
                    SELECT `id`,
                           CASE WHEN `historiaId` IN (SELECT `id` FROM `historias`)
                                THEN `historiaId` ELSE $historiaRecuperacionId END,
                           `rol`, `contenido`, `timestamp`
                    FROM `mensajes`
                """.trimIndent())
                db.execSQL("DROP TABLE `mensajes`")
                db.execSQL("ALTER TABLE `mensajes_new` RENAME TO `mensajes`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_mensajes_historiaId` ON `mensajes` (`historiaId`)")
            }

            private fun contar(db: SupportSQLiteDatabase, sql: String): Boolean {
                db.query(sql).use { c ->
                    return c.moveToFirst() && c.getLong(0) > 0L
                }
            }
        }
    }
}
