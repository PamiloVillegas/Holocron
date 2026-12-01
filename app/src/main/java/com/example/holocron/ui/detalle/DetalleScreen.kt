package com.example.holocron.ui.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.holocron.ui.components.ErrorView
import com.example.holocron.ui.components.LoadingView

@Composable
fun DetalleScreen(
    id: Int,
    onVolver: () -> Unit
) {
    val viewModel: DetalleViewModel =
        viewModel(factory = DetalleViewModel.Factory)

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(id) {
        viewModel.cargar(id)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Button(onClick = onVolver) {
            Text("Volver")
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (val estado = state) {
            is DetalleUiState.Loading -> {
                LoadingView()
            }

            is DetalleUiState.Error -> {
                ErrorView(
                    mensaje = estado.mensaje,
                    onReintentar = viewModel::reintentar
                )
            }

            is DetalleUiState.Success -> {
                val detalle = estado.detalle

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Nombre: ${detalle.nombre}")

                    Text(
                        "Altura: ${detalle.alturaCm?.let { "$it cm" } ?: "Desconocido"}"
                    )

                    Text(
                        "Peso: ${detalle.masaKg?.let { "$it kg" } ?: "Desconocido"}"
                    )

                    Text("Año de nacimiento: ${detalle.anioNacimiento}")
                    Text("Género: ${detalle.genero}")
                    Text("Planeta natal: ${detalle.planetaNatal}")

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Películas:")

                    detalle.peliculas.forEach { pelicula ->
                        Text("• $pelicula")
                    }
                }
            }
        }
    }
}