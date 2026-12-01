
package com.example.holocron.ui.detalle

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

class DetalleViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<DetalleUiState>(DetalleUiState.Loading)

    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    private var ultimoId: Int? = null


    fun cargar(id: Int) {
        val estadoActual = _uiState.value

        if (ultimoId == id &&
            (estadoActual is DetalleUiState.Loading ||
                    estadoActual is DetalleUiState.Success)
        ) {
            return
        }

        ultimoId = id

        viewModelScope.launch {
            _uiState.value = DetalleUiState.Loading

            _uiState.value = repository.obtenerDetalle(id).fold(
                onSuccess = { detalle ->
                    DetalleUiState.Success(detalle)
                },
                onFailure = { error ->
                    DetalleUiState.Error(error.aMensajeUsuario())
                }
            )
        }
    }

    fun reintentar() {
        ultimoId?.let { id ->
            ultimoId = null
            cargar(id)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[
                    ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY
                ] as HolocronApp

                DetalleViewModel(app.container.repository)
            }
        }
    }
}
