package com.example.weatherapp.domain.repository

import com.example.weatherapp.domain.model.LocationQuery

interface LocationProvider {
    /** Devuelve null si no se puede obtener la ubicación */
    suspend fun getCurrentLocation(): LocationQuery.ByCoordinates?
}
