package com.example.motormania.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.motormania.model.Noticia
import com.example.motormania.repository.NoticiasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class NoticiasViewModel: ViewModel() {

    private val repository: NoticiasRepository = NoticiasRepository()
    private val _noticiasList = MutableStateFlow<List<Noticia>>(emptyList())
    val noticiasList: StateFlow<List<Noticia>> = _noticiasList

    init {
        fetchNoticias()
    }

    private fun fetchNoticias() {
        viewModelScope.launch {
            try {
                _noticiasList.value = repository.getNoticias()

            } catch (e: Exception) {
                println("Error al obtener datos: ${e.localizedMessage}")
            }
        }
    }
}