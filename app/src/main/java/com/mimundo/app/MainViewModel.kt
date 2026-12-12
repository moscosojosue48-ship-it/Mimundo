package com.mimundo.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mimundo.app.data.AppDatabase
import com.mimundo.app.data.Mundo
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val mundoDao = db.mundoDao()

    val mundos: StateFlow<List<Mundo>> = mundoDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun crearMundo(nombre: String) {
        viewModelScope.launch {
            mundoDao.insert(Mundo(nombre = nombre, descripcion = "Un nuevo mundo"))
        }
    }
}
