package com.example.holocron.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onPersonajesClick: () -> Unit,
    onPeliculasClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Holocrón Galáctico")

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onPersonajesClick) {
            Text("Personajes")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onPeliculasClick) {
            Text("Películas")
        }
    }
}