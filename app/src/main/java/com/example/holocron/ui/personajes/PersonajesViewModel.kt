
package com.example.holocron.ui.personajes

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

class PersonajesViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<PersonajesUiState>(PersonajesUiState.Loading)

    val uiState: StateFlow<PersonajesUiState> = _uiState.asStateFlow()

    private var paginaActual = 1
    private var ultimaConsulta = ""

    init {
        cargarPrimeraPagina()
    }

    private fun cargarPrimeraPagina() {
        viewModelScope.launch {
            _uiState.value = PersonajesUiState.Loading
            paginaActual = 1

            _uiState.value = repository.obtenerPersonajes(paginaActual).fold(
                onSuccess = {
                    PersonajesUiState.Success(
                        personajes = it.personajes,
                        hayMas = it.hayMas
                    )
                },
                onFailure = {
                    PersonajesUiState.Error(it.aMensajeUsuario())
                }
            )
        }
    }

    fun cargarMas() {
        val estadoActual = _uiState.value

        // Solo permite cargar más si hay una lista disponible
        // y no existe otra petición en curso.
        if (estadoActual !is PersonajesUiState.Success ||
            !estadoActual.hayMas ||
            estadoActual.cargandoMas
        ) {
            return
        }

        viewModelScope.launch {
            _uiState.value = estadoActual.copy(
                cargandoMas = true,
                errorPaginacion = null
            )

            val siguientePagina = paginaActual + 1

            repository.obtenerPersonajes(siguientePagina).fold(
                onSuccess = { resultado ->
                    paginaActual = siguientePagina

                    _uiState.value = estadoActual.copy(
                        personajes = estadoActual.personajes + resultado.personajes,
                        hayMas = resultado.hayMas,
                        cargandoMas = false,
                        errorPaginacion = null
                    )
                },
                onFailure = { error ->
                    _uiState.value = estadoActual.copy(
                        cargandoMas = false,
                        errorPaginacion = error.aMensajeUsuario()
                    )
                }
            )
        }
    }

    fun buscar(texto: String) {
        ultimaConsulta = texto.trim()

        if (ultimaConsulta.isBlank()) {
            cargarPrimeraPagina()
            return
        }

        viewModelScope.launch {
            _uiState.value = PersonajesUiState.Loading

            _uiState.value = repository.buscarPersonajes(ultimaConsulta).fold(
                onSuccess = { personajes ->
                    if (personajes.isEmpty()) {
                        PersonajesUiState.Empty(ultimaConsulta)
                    } else {
                        PersonajesUiState.Success(
                            personajes = personajes,
                            hayMas = false
                        )
                    }
                },
                onFailure = { error ->
                    PersonajesUiState.Error(error.aMensajeUsuario())
                }
            )
        }
    }

    fun reintentar() {
        if (ultimaConsulta.isBlank()) {
            cargarPrimeraPagina()
        } else {
            buscar(ultimaConsulta)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[
                    ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY
                ] as HolocronApp

                PersonajesViewModel(app.container.repository)
            }
        }
    }
}
