package com.example.weatherapp.domain.model

sealed interface LocationQuery {
    data class ById(val id: Long) : LocationQuery
    data class ByCoordinates(
        val latitude: Double,
        val longitude: Double,
        val cityName: String? = null
    ) : LocationQuery
}