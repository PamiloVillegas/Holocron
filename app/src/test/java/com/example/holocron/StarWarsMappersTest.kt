package com.example.holocron

import com.example.holocron.data.mapper.aDoubleONull
import com.example.holocron.data.mapper.idDesdeUrl
import org.junit.Assert
import org.junit.Test

class StarWarsMappersTest {

    @Test
    fun extraerIdPersonaje() {
        Assert.assertEquals(
            1,
            "https://swapi.dev/api/people/1/".idDesdeUrl()
        )
    }

    @Test
    fun extraerIdPlaneta() {
        Assert.assertEquals(
            10,
            "https://swapi.dev/api/planets/10/".idDesdeUrl()
        )
    }

    @Test
    fun convertirMasaConSeparadorMiles() {
        Assert.assertEquals(
            1358.0,
            "1,358".aDoubleONull()!!,
            0.0
        )
    }

    @Test
    fun convertirValorDesconocido() {
        Assert.assertNull("unknown".aDoubleONull())
    }
}