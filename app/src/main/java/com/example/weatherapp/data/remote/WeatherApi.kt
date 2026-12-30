package com.example.weatherapp.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

// La API key la agrega un interceptor en NetworkModule
interface WeatherApi {
    @GET("search.json")
    suspend fun searchLocations(
        @Query("q") query: String
    ): List<LocationDto>

    @GET("forecast.json")
    suspend fun getForecast(
        @Query("q") query: String,
        @Query("days") days: Int,
        @Query("lang") language: String
    ): ForecastResponseDto
}

