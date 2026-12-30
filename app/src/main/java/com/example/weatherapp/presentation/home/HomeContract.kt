package com.example.weatherapp.presentation.home

import com.example.weatherapp.core.DataError
import com.example.weatherapp.domain.model.Forecast
import com.example.weatherapp.domain.model.Location

data class HomeUiState(
    val query: String = "",
    val searchResults: List<Location> = emptyList(),
    val recentLocations: List<Location> = emptyList(),
    val isSearching: Boolean = false,
    val hasNoResults: Boolean = false,
    val searchError: DataError? = null,
    val forecast: Forecast? = null,
    val selectedDayIndex: Int = 0,
    val isLoadingForecast: Boolean = false,
    val forecastError: DataError? = null,
    val locationIssue: LocationIssue? = null
)

enum class LocationIssue { PermissionDenied, Unavailable }

sealed interface HomeIntent {
    data class QueryChanged(val query: String) : HomeIntent
    data class LocationSelected(val location: Location) : HomeIntent
    data object RetrySearch : HomeIntent
    data object RetryForecast : HomeIntent
    data class LocationPermissionResult(val granted: Boolean) : HomeIntent
    data object RetryLocation : HomeIntent
    data object UseMyLocation : HomeIntent
    data class DaySelected(val index: Int) : HomeIntent
}