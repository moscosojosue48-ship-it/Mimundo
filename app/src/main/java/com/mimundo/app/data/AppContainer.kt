package com.mimundo.app.data
import android.content.Context
class AppContainer(context: Context) {
    val database: AppDatabase by lazy { AppDatabase.getDatabase(context.applicationContext) }
    val exportManager: ExportManager by lazy { ExportManager(database) }
}
