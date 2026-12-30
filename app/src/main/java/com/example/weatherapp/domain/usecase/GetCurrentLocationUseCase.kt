package com.example.weatherapp.domain.usecase

import com.example.weatherapp.domain.model.LocationQuery
import com.example.weatherapp.domain.repository.LocationProvider
import javax.inject.Inject

class GetCurrentLocationUseCase @Inject constructor(
    private val provider: LocationProvider
) {
    suspend operator fun invoke(): LocationQuery.ByCoordinates? =
        provider.getCurrentLocation()
}