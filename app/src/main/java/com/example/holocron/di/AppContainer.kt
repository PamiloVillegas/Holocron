package com.example.holocron.di

import com.example.holocron.data.remote.RetrofitClient
import com.example.holocron.data.repository.StarWarsRepository

class AppContainer {

    val repository: StarWarsRepository by lazy {
        StarWarsRepository(RetrofitClient.api)
    }
}