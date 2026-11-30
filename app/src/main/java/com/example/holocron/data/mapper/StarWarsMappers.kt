package com.example.holocron.data.mapper

import com.example.holocron.data.model.Personaje
import com.example.holocron.data.remote.dto.PersonajeDto
import com.example.holocron.data.model.PaginaPersonajes
import com.example.holocron.data.remote.dto.PageDto
import com.example.holocron.data.model.DetallePersonaje
import com.example.holocron.data.model.Pelicula
import com.example.holocron.data.remote.dto.PeliculaDto

fun String.idDesdeUrl(): Int =
    trimEnd('/').substringAfterLast('/').toInt()

fun String.aDoubleONull(): Double? =
    replace(",", "").toDoubleOrNull()

fun PersonajeDto.toPersonaje(): Personaje =
    Personaje(
        id = url.idDesdeUrl(),
        nombre = name,
        genero = gender
    )

fun PageDto<PersonajeDto>.toPaginaPersonajes(): PaginaPersonajes =
    PaginaPersonajes(
        personajes = results.map { it.toPersonaje() },
        hayMas = next != null
    )

fun PersonajeDto.toDetalle(
    planeta: String,
    peliculas: List<String>
): DetallePersonaje =
    DetallePersonaje(
        id = url.idDesdeUrl(),
        nombre = name,
        alturaCm = height.toIntOrNull(),
        masaKg = mass.aDoubleONull(),
        anioNacimiento = birthYear,
        genero = gender,
        planetaNatal = planeta,
        peliculas = peliculas
    )

fun PeliculaDto.toPelicula(): Pelicula =
    Pelicula(
        id = url.idDesdeUrl(),
        episodio = episodeId,
        titulo = title,
        director = director,
        fechaEstreno = releaseDate
    )