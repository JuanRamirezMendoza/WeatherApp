package com.example.weatherapp.domain.repository

import com.example.weatherapp.core.DataResult
import com.example.weatherapp.domain.model.Forecast
import com.example.weatherapp.domain.model.Location
import com.example.weatherapp.domain.model.LocationQuery

interface WeatherRepository {
    suspend fun searchLocations(query: String): DataResult<List<Location>>
    suspend fun getForecast(locationId: LocationQuery): DataResult<Forecast>
}