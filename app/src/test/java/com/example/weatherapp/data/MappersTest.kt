package com.example.weatherapp.data

import com.example.weatherapp.data.forecastResponse
import com.example.weatherapp.data.remote.LocationDto
import com.example.weatherapp.domain.model.Location
import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherMappersTest {

    @Test
    fun `LocationDto se convierte en Location`() {
        val dto = LocationDto(id = 502428, name = "Bucaramanga", country = "Colombia")

        val result = dto.toDomain()

        val expected = Location(id = 502428, name = "Bucaramanga", country = "Colombia")
        assertEquals(expected, result)
    }

    @Test
    fun `el pronostico conserva ciudad, pais y temperaturas`() {
        val result = forecastResponse().toDomain()

        assertEquals("Libertad", result.locationName)
        assertEquals("Colombia", result.country)
        // El tercer valor es el margen permitido al comparar decimales
        assertEquals(21.1, result.current.tempC, 0.0)
        assertEquals(23.4, result.days.first().avgTempC, 0.0)
    }

    @Test
    fun `los iconos quedan con https`() {
        val result = forecastResponse().toDomain()
        val expected = "https://cdn.weatherapi.com/icon.png"

        assertEquals(expected, result.current.conditionIconUrl)
        assertEquals(expected, result.days.first().conditionIconUrl)
        assertEquals(expected, result.days.first().hours.first().conditionIconUrl)
    }

    @Test
    fun `las fechas en texto se convierten a fechas`() {
        val day = forecastResponse().toDomain().days.first()

        assertEquals(LocalDate.of(2026, 12, 29), day.date)
        assertEquals(LocalDateTime.of(2026, 12, 29, 0, 0), day.hours.first().time)
    }

    @Test
    fun `la hora actual es la ultima que ya comenzo`() {
        val result = forecastResponse(localTimeEpoch = 2500).toDomain()

        assertEquals(1, result.currentHourIndex)
    }

    @Test
    fun `si ninguna hora ha comenzado el indice es cero`() {
        val result = forecastResponse(localTimeEpoch = 500).toDomain()

        assertEquals(0, result.currentHourIndex)
    }
}