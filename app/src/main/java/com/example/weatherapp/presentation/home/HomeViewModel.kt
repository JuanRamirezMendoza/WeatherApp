package com.example.weatherapp.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.core.DataResult
import com.example.weatherapp.domain.model.Location
import com.example.weatherapp.domain.model.LocationQuery
import com.example.weatherapp.domain.usecase.GetCurrentLocationUseCase
import com.example.weatherapp.domain.usecase.GetForecastUseCase
import com.example.weatherapp.domain.usecase.GetSearchHistoryUseCase
import com.example.weatherapp.domain.usecase.SaveSearchUseCase
import com.example.weatherapp.domain.usecase.SearchLocationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val searchLocations: SearchLocationsUseCase,
    private val getForecast: GetForecastUseCase,
    private val getCurrentLocation: GetCurrentLocationUseCase,
    getSearchHistory: GetSearchHistoryUseCase,
    private val saveSearch: SaveSearchUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state = _state.asStateFlow()

    private var searchJob: Job? = null
    private var forecastJob: Job? = null
    private var locationJob: Job? = null
    private var lastForecastQuery: LocationQuery? = null

    init {
        viewModelScope.launch {
            getSearchHistory().collect { history ->
                _state.update { it.copy(recentLocations = history) }
            }
        }
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.QueryChanged -> onQueryChanged(intent.query)
            is HomeIntent.LocationSelected -> onLocationSelected(intent.location)
            HomeIntent.RetrySearch -> search(_state.value.query, debounceMillis = 0)
            HomeIntent.RetryForecast -> lastForecastQuery?.let(::loadForecast)
            is HomeIntent.LocationPermissionResult -> onPermissionResult(intent.granted)
            HomeIntent.RetryLocation -> loadCurrentLocation()
            HomeIntent.UseMyLocation -> {
                onQueryChanged("") // cierra la búsqueda
                loadCurrentLocation()
            }
            is HomeIntent.DaySelected ->
                _state.update { it.copy(selectedDayIndex = intent.index) }
        }
    }

    private fun onQueryChanged(query: String) {
        if (query == _state.value.query) return
        _state.update { it.copy(query = query) }
        search(query, debounceMillis = SEARCH_DEBOUNCE_MILLIS)
    }

    private fun search(query: String, debounceMillis: Long) {
        // Cancela la búsqueda anterior para no mostrar respuestas viejas
        searchJob?.cancel()
        val isLongEnough = query.trim().length >= SearchLocationsUseCase.MIN_QUERY_LENGTH

        _state.update {
            it.copy(
                searchResults = emptyList(),
                isSearching = isLongEnough,
                hasNoResults = false,
                searchError = null
            )
        }
        if (!isLongEnough) return

        searchJob = viewModelScope.launch {
            delay(debounceMillis) // debounce: espera a que el usuario deje de escribir
            when (val result = searchLocations(query)) {
                is DataResult.Success -> _state.update {
                    it.copy(
                        searchResults = result.data,
                        hasNoResults = result.data.isEmpty(),
                        isSearching = false
                    )
                }
                is DataResult.Failure -> _state.update {
                    it.copy(searchError = result.error, isSearching = false)
                }
            }
        }
    }

    private fun onLocationSelected(location: Location) {
        onQueryChanged("")
        locationJob?.cancel()
        loadForecast(LocationQuery.ById(location.id))
        viewModelScope.launch { saveSearch(location) }
    }

    private fun onPermissionResult(granted: Boolean) {
        if (lastForecastQuery != null || locationJob?.isActive == true) return

        if (granted) {
            loadCurrentLocation()
        } else {
            _state.update { it.copy(locationIssue = LocationIssue.PermissionDenied) }
        }
    }

    private fun loadCurrentLocation() {
        locationJob?.cancel()
        forecastJob?.cancel()
        _state.update {
            it.copy(
                forecast = null,
                forecastError = null,
                isLoadingForecast = true,
                locationIssue = null
            )
        }

        locationJob = viewModelScope.launch {
            val location = getCurrentLocation()
            if (location != null) {
                loadForecast(location)
            } else {
                _state.update {
                    it.copy(isLoadingForecast = false, locationIssue = LocationIssue.Unavailable)
                }
            }
        }
    }

    private fun loadForecast(query: LocationQuery) {
        lastForecastQuery = query
        forecastJob?.cancel()
        _state.update {
            it.copy(
                forecast = null,
                selectedDayIndex = 0,
                isLoadingForecast = true,
                forecastError = null,
                locationIssue = null
            )
        }

        forecastJob = viewModelScope.launch {
            when (val result = getForecast(query)) {
                is DataResult.Success -> _state.update {
                    it.copy(forecast = result.data, isLoadingForecast = false)
                }
                is DataResult.Failure -> _state.update {
                    it.copy(forecastError = result.error, isLoadingForecast = false)
                }
            }
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MILLIS = 400L
    }
}