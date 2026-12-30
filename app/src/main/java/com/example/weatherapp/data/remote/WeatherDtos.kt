package com.example.weatherapp.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LocationDto(
    val id: Long,
    val name: String,
    val country: String
)

@Serializable
data class ForecastResponseDto(
    val location: ForecastLocationDto,
    val current: CurrentDto,
    val forecast: ForecastDto
)

@Serializable
data class ForecastLocationDto(
    val name: String,
    val country: String,
    @SerialName("localtime_epoch") val localTimeEpoch: Long
)

@Serializable
data class CurrentDto(
    @SerialName("temp_c") val tempC: Double,
    val condition: ConditionDto
)

@Serializable
data class ForecastDto(
    @SerialName("forecastday") val forecastDays: List<ForecastDayDto>
)

@Serializable
data class ForecastDayDto(
    val date: String,
    val day: DayDto,
    val hour: List<HourDto>,
    val astro: AstroDto,
)

@Serializable
data class AstroDto(val sunrise: String, val sunset: String)

@Serializable
data class HourDto(
    @SerialName("time_epoch") val timeEpoch: Long,
    val time: String,
    @SerialName("temp_c") val tempC: Double,
    @SerialName("wind_kph") val windKph: Double,
    val condition: ConditionDto
)

@Serializable
data class DayDto(
    @SerialName("avgtemp_c") val avgTempC: Double,
    @SerialName("maxtemp_c") val maxTempC: Double,
    @SerialName("mintemp_c") val minTempC: Double,
    @SerialName("daily_chance_of_rain") val rainChance: Int,
    val condition: ConditionDto
)

@Serializable
data class ConditionDto(
    val text: String,
    val icon: String
)
