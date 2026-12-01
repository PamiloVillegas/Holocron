package com.example.holocron.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.holocron.ui.home.HomeScreen
import com.example.holocron.ui.personajes.PersonajesScreen
import com.example.holocron.ui.detalle.DetalleScreen
import com.example.holocron.ui.peliculas.PeliculasScreen

@Composable
fun HolocronNavHost() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {

        composable("home") {
            HomeScreen(
                onPersonajesClick = {
                    navController.navigate("personajes")
                },
                onPeliculasClick = {
                    navController.navigate("peliculas")
                }
            )
        }

        composable("personajes") {
            PersonajesScreen(
                onPersonajeClick = { id ->
                    navController.navigate("detalle/$id")
                },
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "detalle/{id}",
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val id = backStackEntry.arguments?.getInt("id") ?: return@composable

            DetalleScreen(
                id = id,
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable("peliculas") {
            PeliculasScreen(
                onVolver = {
                    navController.popBackStack()
                }
            )
        }
    }
}