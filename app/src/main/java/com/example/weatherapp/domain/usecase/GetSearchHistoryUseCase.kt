package com.example.weatherapp.domain.usecase

import com.example.weatherapp.domain.model.Location
import com.example.weatherapp.domain.repository.SearchHistoryRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetSearchHistoryUseCase @Inject constructor(
    private val repository: SearchHistoryRepository
) {
    operator fun invoke(): Flow<List<Location>> = repository.recentLocations
}