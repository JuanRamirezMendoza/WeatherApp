package com.example.weatherapp.domain.usecase

import com.example.weatherapp.domain.model.Location
import com.example.weatherapp.domain.repository.SearchHistoryRepository
import jakarta.inject.Inject

class SaveSearchUseCase @Inject constructor(
    private val repository: SearchHistoryRepository
) {
    suspend operator fun invoke(location: Location) = repository.add(location)
}
