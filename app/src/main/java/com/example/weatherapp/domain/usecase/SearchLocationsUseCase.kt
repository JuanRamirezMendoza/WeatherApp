package com.example.weatherapp.domain.usecase

import com.example.weatherapp.core.DataResult
import com.example.weatherapp.domain.model.Location
import com.example.weatherapp.domain.repository.WeatherRepository
import javax.inject.Inject

class SearchLocationsUseCase @Inject constructor(
    private val repository: WeatherRepository
) {
    suspend operator fun invoke(query: String): DataResult<List<Location>> {
        val text = query.trim()
        if (text.length < MIN_QUERY_LENGTH) return DataResult.Success(emptyList())
        return repository.searchLocations(text)
    }

    companion object {
        const val MIN_QUERY_LENGTH = 2
    }
}