package com.example.weatherapp.presentation.home

import com.example.weatherapp.core.DataError
import com.example.weatherapp.core.DataResult
import com.example.weatherapp.domain.model.CurrentWeather
import com.example.weatherapp.domain.model.Forecast
import com.example.weatherapp.domain.model.Location
import com.example.weatherapp.domain.model.LocationQuery
import com.example.weatherapp.domain.repository.LocationProvider
import com.example.weatherapp.domain.repository.SearchHistoryRepository
import com.example.weatherapp.domain.repository.WeatherRepository
import com.example.weatherapp.domain.usecase.GetCurrentLocationUseCase
import com.example.weatherapp.domain.usecase.GetForecastUseCase
import com.example.weatherapp.domain.usecase.GetSearchHistoryUseCase
import com.example.weatherapp.domain.usecase.SaveSearchUseCase
import com.example.weatherapp.domain.usecase.SearchLocationsUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val repository = mockk<WeatherRepository>()
    private val locationProvider = mockk<LocationProvider>()
    private val history = FakeSearchHistory()

    private val bucaramanga = Location(502428, "Bucaramanga", "Colombia")
    private val coordinates = LocationQuery.ByCoordinates(7.13, -73.12)
    private val forecast = Forecast(
        locationName = "Bucaramanga",
        country = "Colombia",
        current = CurrentWeather(21.0, "Neblina", "https://icon.png"),
        days = emptyList(),
        currentHourIndex = 0
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // Los casos de uso son reales; solo se simulan el API y el GPS
    private fun createViewModel() = HomeViewModel(
        SearchLocationsUseCase(repository),
        GetForecastUseCase(repository),
        GetCurrentLocationUseCase(locationProvider),
        GetSearchHistoryUseCase(history),
        SaveSearchUseCase(history)
    )

    private fun test(block: suspend TestScope.() -> Unit) = runTest(dispatcher, testBody = block)

    // --- Búsqueda ---

    @Test
    fun `con una sola letra no se llama al API`() = test {
        val viewModel = createViewModel()

        viewModel.onIntent(HomeIntent.QueryChanged("B"))
        advanceUntilIdle()

        coVerify(exactly = 0) { repository.searchLocations(any()) }
    }

    @Test
    fun `la busqueda espera 400 ms`() = test {
        coEvery { repository.searchLocations(any()) } returns DataResult.Success(listOf(bucaramanga))
        val viewModel = createViewModel()

        viewModel.onIntent(HomeIntent.QueryChanged("Buca"))
        advanceTimeBy(399)
        runCurrent()
        coVerify(exactly = 0) { repository.searchLocations(any()) }

        advanceTimeBy(1)
        runCurrent()
        coVerify(exactly = 1) { repository.searchLocations("Buca") }
        assertEquals(listOf(bucaramanga), viewModel.state.value.searchResults)
    }

    @Test
    fun `al escribir rapido solo se busca el ultimo texto`() = test {
        coEvery { repository.searchLocations(any()) } returns DataResult.Success(listOf(bucaramanga))
        val viewModel = createViewModel()

        viewModel.onIntent(HomeIntent.QueryChanged("Bu"))
        advanceTimeBy(100)
        viewModel.onIntent(HomeIntent.QueryChanged("Buc"))
        advanceTimeBy(100)
        viewModel.onIntent(HomeIntent.QueryChanged("Buca"))
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.searchLocations(any()) }
        coVerify { repository.searchLocations("Buca") }
    }

    @Test
    fun `una respuesta vieja no reemplaza a la nueva`() = test {
        coEvery { repository.searchLocations("Buc") } coAnswers {
            delay(1_000) // respuesta lenta
            DataResult.Success(emptyList())
        }
        coEvery { repository.searchLocations("Buca") } returns
                DataResult.Success(listOf(bucaramanga))
        val viewModel = createViewModel()

        viewModel.onIntent(HomeIntent.QueryChanged("Buc"))
        advanceTimeBy(500) // la primera petición ya salió
        viewModel.onIntent(HomeIntent.QueryChanged("Buca"))
        advanceUntilIdle()

        assertEquals(listOf(bucaramanga), viewModel.state.value.searchResults)
    }

    @Test
    fun `sin resultados se marca hasNoResults`() = test {
        coEvery { repository.searchLocations(any()) } returns DataResult.Success(emptyList())
        val viewModel = createViewModel()

        viewModel.onIntent(HomeIntent.QueryChanged("xyz"))
        advanceUntilIdle()

        assertTrue(viewModel.state.value.hasNoResults)
    }

    @Test
    fun `tras un error se puede reintentar la busqueda`() = test {
        coEvery { repository.searchLocations(any()) } returnsMany listOf(
            DataResult.Failure(DataError.NoConnection),
            DataResult.Success(listOf(bucaramanga))
        )
        val viewModel = createViewModel()

        viewModel.onIntent(HomeIntent.QueryChanged("Buca"))
        advanceUntilIdle()
        assertEquals(DataError.NoConnection, viewModel.state.value.searchError)

        viewModel.onIntent(HomeIntent.RetrySearch)
        advanceUntilIdle()
        assertEquals(null, viewModel.state.value.searchError)
        assertEquals(listOf(bucaramanga), viewModel.state.value.searchResults)
    }

    // --- Pronóstico ---

    @Test
    fun `al elegir una ubicacion se cierra la busqueda y se carga el clima`() = test {
        coEvery { repository.getForecast(LocationQuery.ById(502428)) } returns
                DataResult.Success(forecast)
        val viewModel = createViewModel()

        viewModel.onIntent(HomeIntent.LocationSelected(bucaramanga))
        advanceUntilIdle()

        assertEquals("", viewModel.state.value.query)
        assertEquals(forecast, viewModel.state.value.forecast)
    }

    @Test
    fun `tras un error se puede reintentar el pronostico`() = test {
        coEvery { repository.getForecast(any()) } returnsMany listOf(
            DataResult.Failure(DataError.Server),
            DataResult.Success(forecast)
        )
        val viewModel = createViewModel()

        viewModel.onIntent(HomeIntent.LocationSelected(bucaramanga))
        advanceUntilIdle()
        assertEquals(DataError.Server, viewModel.state.value.forecastError)

        viewModel.onIntent(HomeIntent.RetryForecast)
        advanceUntilIdle()
        assertEquals(forecast, viewModel.state.value.forecast)
    }

    // --- Historial ---

    @Test
    fun `al elegir una ubicacion queda en el historial`() = test {
        coEvery { repository.getForecast(any()) } returns DataResult.Success(forecast)
        val viewModel = createViewModel()

        viewModel.onIntent(HomeIntent.LocationSelected(bucaramanga))
        advanceUntilIdle()

        assertEquals(listOf(bucaramanga), viewModel.state.value.recentLocations)
    }

    // --- GPS ---

    @Test
    fun `con permiso se carga el clima de la ubicacion actual`() = test {
        coEvery { locationProvider.getCurrentLocation() } returns coordinates
        coEvery { repository.getForecast(coordinates) } returns DataResult.Success(forecast)
        val viewModel = createViewModel()

        viewModel.onIntent(HomeIntent.LocationPermissionResult(granted = true))
        advanceUntilIdle()

        assertEquals(forecast, viewModel.state.value.forecast)
    }

    @Test
    fun `sin permiso se informa en el estado`() = test {
        val viewModel = createViewModel()

        viewModel.onIntent(HomeIntent.LocationPermissionResult(granted = false))

        assertEquals(LocationIssue.PermissionDenied, viewModel.state.value.locationIssue)
    }

    @Test
    fun `si no hay ubicacion se informa en el estado`() = test {
        coEvery { locationProvider.getCurrentLocation() } returns null
        val viewModel = createViewModel()

        viewModel.onIntent(HomeIntent.LocationPermissionResult(granted = true))
        advanceUntilIdle()

        assertEquals(LocationIssue.Unavailable, viewModel.state.value.locationIssue)
    }

    @Test
    fun `la eleccion del usuario gana sobre el GPS`() = test {
        coEvery { locationProvider.getCurrentLocation() } coAnswers {
            delay(5_000) // GPS lento
            coordinates
        }
        coEvery { repository.getForecast(any()) } returns DataResult.Success(forecast)
        val viewModel = createViewModel()

        viewModel.onIntent(HomeIntent.LocationPermissionResult(granted = true))
        runCurrent()
        viewModel.onIntent(HomeIntent.LocationSelected(bucaramanga))
        advanceUntilIdle()

        coVerify(exactly = 0) { repository.getForecast(coordinates) }
    }

    // --- Días y botón "Mi ubicación" ---

    @Test
    fun `al tocar un dia se guarda la seleccion`() = test {
        val viewModel = createViewModel()

        viewModel.onIntent(HomeIntent.DaySelected(2))

        assertEquals(2, viewModel.state.value.selectedDayIndex)
    }

    @Test
    fun `mi ubicacion reemplaza la ciudad elegida`() = test {
        val elsewhere = forecast.copy(locationName = "Bogotá")
        coEvery { repository.getForecast(LocationQuery.ById(502428)) } returns
                DataResult.Success(elsewhere)
        coEvery { locationProvider.getCurrentLocation() } returns coordinates
        coEvery { repository.getForecast(coordinates) } returns DataResult.Success(forecast)
        val viewModel = createViewModel()

        viewModel.onIntent(HomeIntent.LocationSelected(bucaramanga))
        advanceUntilIdle()
        viewModel.onIntent(HomeIntent.UseMyLocation)
        advanceUntilIdle()

        assertEquals(forecast, viewModel.state.value.forecast)
    }
}

// Fake: una implementación sencilla en memoria
private class FakeSearchHistory : SearchHistoryRepository {
    override val recentLocations = MutableStateFlow(emptyList<Location>())

    override suspend fun add(location: Location) {
        recentLocations.value = listOf(location) + recentLocations.value
    }
}