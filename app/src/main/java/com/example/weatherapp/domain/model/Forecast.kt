package com.example.weatherapp.domain.model

import java.time.LocalDate
import java.time.LocalDateTime

data class Forecast(
    val locationName: String,
    val country: String,
    val current: CurrentWeather,
    val days: List<DayForecast>,
    val currentHourIndex: Int
)

data class CurrentWeather(
    val tempC: Double,
    val conditionText: String,
    val conditionIconUrl: String
)

data class DayForecast(
    val date: LocalDate,
    val conditionText: String,
    val conditionIconUrl: String,
    val avgTempC: Double,
    val hours: List<HourForecast>,
    val maxTempC: Double,
    val minTempC: Double,
    val rainChance: Int,
    val sunrise: String,
    val sunset: String,
)

data class HourForecast(
    val time: LocalDateTime,
    val tempC: Double,
    val windKph: Double,
    val conditionText: String,
    val conditionIconUrl: String
)
