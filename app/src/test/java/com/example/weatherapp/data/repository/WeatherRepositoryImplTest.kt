package com.example.weatherapp.data.repository


import com.example.weatherapp.core.DataError
import com.example.weatherapp.core.DataResult
import com.example.weatherapp.data.forecastResponse
import com.example.weatherapp.data.remote.LocationDto
import com.example.weatherapp.data.remote.WeatherApi
import com.example.weatherapp.domain.model.Location
import com.example.weatherapp.domain.model.LocationQuery
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class WeatherRepositoryImplTest {

    // API falsa: no se hace ninguna petición real
    private val api = mockk<WeatherApi>()
    private val repository = WeatherRepositoryImpl(api)

    // --- Casos de éxito ---

    @Test
    fun `la busqueda devuelve las ubicaciones convertidas`() = runTest {
        coEvery { api.searchLocations("Buca") } returns
                listOf(LocationDto(1, "Bucaramanga", "Colombia"))

        val result = repository.searchLocations("Buca")

        val expected = DataResult.Success(listOf(Location(1, "Bucaramanga", "Colombia")))
        assertEquals(expected, result)
    }

    @Test
    fun `el pronostico por id pide 3 dias en espanol`() = runTest {
        coEvery { api.getForecast(any(), any(), any()) } returns forecastResponse()

        repository.getForecast(LocationQuery.ById(502428))

        coVerify { api.getForecast("id:502428", 3, "es") }
    }

    @Test
    fun `por coordenadas se usa el nombre de ciudad del dispositivo`() = runTest {
        coEvery { api.getForecast("7.13,-73.12", any(), any()) } returns forecastResponse()

        val result = repository.getForecast(
            LocationQuery.ByCoordinates(7.13, -73.12, cityName = "Bucaramanga")
        )

        assertEquals("Bucaramanga", (result as DataResult.Success).data.locationName)
    }

    @Test
    fun `sin nombre del dispositivo se usa el del API`() = runTest {
        coEvery { api.getForecast(any(), any(), any()) } returns forecastResponse()

        val result = repository.getForecast(LocationQuery.ByCoordinates(7.13, -73.12))

        assertEquals("Libertad", (result as DataResult.Success).data.locationName)
    }

    // --- Casos de error ---

    @Test
    fun `sin internet devuelve NoConnection`() = runTest {
        assertSearchError(IOException(), DataError.NoConnection)
    }

    @Test
    fun `un 401 devuelve Unauthorized`() = runTest {
        assertSearchError(httpError(401), DataError.Unauthorized)
    }

    @Test
    fun `un 403 devuelve Unauthorized`() = runTest {
        assertSearchError(httpError(403), DataError.Unauthorized)
    }

    @Test
    fun `un 500 devuelve Server`() = runTest {
        assertSearchError(httpError(500), DataError.Server)
    }

    @Test
    fun `un error inesperado devuelve Unknown`() = runTest {
        assertSearchError(IllegalStateException(), DataError.Unknown)
    }

    @Test
    fun `la cancelacion no se convierte en error`() = runTest {
        coEvery { api.searchLocations(any()) } throws CancellationException()

        var wasRethrown = false
        try {
            repository.searchLocations("Buca")
        } catch (e: CancellationException) {
            wasRethrown = true
        }

        assertTrue(wasRethrown)
    }

    // --- Funciones de ayuda ---

    private suspend fun assertSearchError(thrown: Exception, expected: DataError) {
        coEvery { api.searchLocations(any()) } throws thrown

        val result = repository.searchLocations("Buca")

        assertEquals(DataResult.Failure(expected), result)
    }

    private fun httpError(code: Int) =
        HttpException(Response.error<Any>(code, "".toResponseBody()))
}