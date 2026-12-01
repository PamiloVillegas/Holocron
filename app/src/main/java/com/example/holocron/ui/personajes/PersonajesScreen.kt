package com.example.holocron.ui.personajes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.holocron.ui.components.EmptyView
import com.example.holocron.ui.components.ErrorView
import com.example.holocron.ui.components.LoadingView

@Composable
fun PersonajesScreen(
    onPersonajeClick: (Int) -> Unit,
    onVolver: () -> Unit
) {
    val viewModel: PersonajesViewModel =
        viewModel(factory = PersonajesViewModel.Factory)

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var textoBusqueda by rememberSaveable {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Button(onClick = onVolver) {
            Text("Volver")
        }

        Text("Personajes")

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = textoBusqueda,
                onValueChange = { textoBusqueda = it },
                label = { Text("Buscar personaje") },
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = androidx.compose.ui.graphics.Color(0xFF212121)
                ),
                modifier = Modifier.weight(1f)
            )

            Button(
                onClick = {
                    viewModel.buscar(textoBusqueda)
                }
            ) {
                Text("Buscar")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (val estado = state) {
            is PersonajesUiState.Loading -> {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingView()
                }
            }

            is PersonajesUiState.Error -> {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    ErrorView(
                        mensaje = estado.mensaje,
                        onReintentar = viewModel::reintentar
                    )
                }
            }

            is PersonajesUiState.Empty -> {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    EmptyView(
                        mensaje = "Ningún registro del Holocrón coincide con «${estado.consulta}»"
                    )
                }
            }

            is PersonajesUiState.Success -> {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    items(
                        items = estado.personajes,
                        key = { it.id }
                    ) { personaje ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onPersonajeClick(personaje.id)
                                }
                                .padding(vertical = 12.dp)
                        ) {
                            Text(text = personaje.nombre)
                            Text(text = "Género: ${personaje.genero}")
                        }

                        HorizontalDivider()
                    }

                    item {
                        Spacer(modifier = Modifier.height(12.dp))

                        if (estado.errorPaginacion != null) {
                            Text(estado.errorPaginacion)

                            Button(
                                onClick = viewModel::cargarMas
                            ) {
                                Text("Reintentar")
                            }
                        } else if (estado.cargandoMas) {
                            CircularProgressIndicator()
                        } else if (estado.hayMas) {
                            Button(
                                onClick = viewModel::cargarMas
                            ) {
                                Text("Cargar más")
                            }
                        }
                    }
                }
            }
        }
    }
}