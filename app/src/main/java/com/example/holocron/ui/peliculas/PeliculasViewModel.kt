
package com.example.holocron.ui.peliculas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.holocron.HolocronApp
import com.example.holocron.data.repository.StarWarsRepository
import com.example.holocron.ui.aMensajeUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PeliculasViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<PeliculasUiState>(PeliculasUiState.Loading)

    val uiState: StateFlow<PeliculasUiState> = _uiState.asStateFlow()

    init {
        cargarPeliculas()
    }
    private fun cargarPeliculas() {
        viewModelScope.launch {
            _uiState.value = PeliculasUiState.Loading

            _uiState.value = repository.obtenerPeliculas().fold(
                onSuccess = { peliculas ->
                    PeliculasUiState.Success(peliculas)
                },
                onFailure = { error ->
                    PeliculasUiState.Error(error.aMensajeUsuario())
                }
            )
        }
    }

    fun reintentar() {
        cargarPeliculas()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[
                    ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY
                ] as HolocronApp

                PeliculasViewModel(app.container.repository)
            }
        }
    }
}
