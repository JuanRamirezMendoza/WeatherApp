package com.example.weatherapp.domain.repository

import com.example.weatherapp.domain.model.Location
import kotlinx.coroutines.flow.Flow

interface SearchHistoryRepository {
    val recentLocations: Flow<List<Location>>
    suspend fun add(location: Location)
}