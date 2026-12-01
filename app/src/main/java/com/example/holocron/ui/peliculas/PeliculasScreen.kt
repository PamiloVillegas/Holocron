package com.example.holocron.ui.peliculas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.holocron.ui.components.ErrorView
import com.example.holocron.ui.components.LoadingView

@Composable
fun PeliculasScreen(
    onVolver: () -> Unit
) {
    val viewModel: PeliculasViewModel =
        viewModel(factory = PeliculasViewModel.Factory)

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Button(onClick = onVolver) {
            Text("Volver")
        }

        Text("Películas")

        Spacer(modifier = Modifier.height(16.dp))

        when (val estado = state) {
            is PeliculasUiState.Loading -> {
                LoadingView()
            }

            is PeliculasUiState.Error -> {
                ErrorView(
                    mensaje = estado.mensaje,
                    onReintentar = viewModel::reintentar
                )
            }

            is PeliculasUiState.Success -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = estado.peliculas,
                        key = { it.id }
                    ) { pelicula ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    "Episodio ${pelicula.episodio} — ${pelicula.titulo}"
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text("Director: ${pelicula.director}")

                                Text(
                                    "Fecha de estreno: ${pelicula.fechaEstreno}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}