package com.example.holocron

import android.app.Application
import com.example.holocron.di.AppContainer

class HolocronApp : Application() {

    val container = AppContainer()
}