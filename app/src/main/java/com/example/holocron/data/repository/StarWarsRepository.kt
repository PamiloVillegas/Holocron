package com.example.holocron.data.repository

import android.util.Log
import com.example.holocron.data.remote.StarWarsApiService
import com.example.holocron.data.mapper.toPaginaPersonajes
import com.example.holocron.data.model.PaginaPersonajes
import kotlinx.coroutines.CancellationException
import com.example.holocron.data.mapper.idDesdeUrl
import com.example.holocron.data.mapper.toDetalle
import com.example.holocron.data.model.DetallePersonaje
import com.example.holocron.data.remote.dto.PersonajeDto
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import com.example.holocron.data.mapper.toPersonaje
import com.example.holocron.data.model.Personaje
import com.example.holocron.data.mapper.toPelicula
import com.example.holocron.data.model.Pelicula

class StarWarsRepository(
    private val api: StarWarsApiService
) {

    private suspend fun <T> safeCall(
        block: suspend () -> T
    ): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(
                "Holocron",
                "Fallo de red: ${e::class.simpleName}",
                e
            )
            Result.failure(e)
        }

    suspend fun obtenerPersonajes(
        pagina: Int
    ): Result<PaginaPersonajes> = safeCall {
        Log.d("Holocron", "GET people/?page=$pagina")
        api.getPersonajes(pagina).toPaginaPersonajes()
    }

    suspend fun obtenerDetalle(
        id: Int
    ): Result<DetallePersonaje> = safeCall {
        val inicio = System.currentTimeMillis()

        val dto = api.getPersonaje(id)

        coroutineScope {
            val planeta = async {
                api.getPlaneta(dto.homeworld.idDesdeUrl())
            }

            val peliculas = dto.films.map { url ->
                async {
                    api.getPelicula(url.idDesdeUrl())
                }
            }

            val detalle = dto.toDetalle(
                planeta = planeta.await().name,
                peliculas = peliculas.awaitAll().map { it.title }
            )

            Log.d(
                "Holocron",
                "Detalle $id en ${System.currentTimeMillis() - inicio} ms"
            )

            detalle
        }
    }
    suspend fun buscarPersonajes(
        texto: String
    ): Result<List<Personaje>> = safeCall {
        Log.d("Holocron", "GET people/?search=$texto")
        api.buscarPersonajes(texto).results.map { it.toPersonaje() }
    }
    suspend fun obtenerPeliculas(): Result<List<Pelicula>> = safeCall {
        Log.d("Holocron", "GET films/")

        api.getPeliculas()
            .results
            .map { it.toPelicula() }
            .sortedBy { it.episodio }
    }
}
