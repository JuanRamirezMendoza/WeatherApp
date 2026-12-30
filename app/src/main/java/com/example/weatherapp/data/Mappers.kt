package com.example.weatherapp.data

import com.example.weatherapp.data.remote.CurrentDto
import com.example.weatherapp.data.remote.ForecastDayDto
import com.example.weatherapp.data.remote.ForecastResponseDto
import com.example.weatherapp.data.remote.HourDto
import com.example.weatherapp.data.remote.LocationDto
import com.example.weatherapp.domain.model.CurrentWeather
import com.example.weatherapp.domain.model.DayForecast
import com.example.weatherapp.domain.model.Forecast
import com.example.weatherapp.domain.model.HourForecast
import com.example.weatherapp.domain.model.Location
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val hourFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

fun LocationDto.toDomain() = Location(
    id = id,
    name = name,
    country = country
)

fun ForecastResponseDto.toDomain() = Forecast(
    locationName = location.name,
    country = location.country,
    current = current.toDomain(),
    days = forecast.forecastDays.map { it.toDomain() },
    currentHourIndex = currentHourIndex()
)

private fun ForecastResponseDto.currentHourIndex(): Int {
    val todayHours = forecast.forecastDays.firstOrNull()?.hour.orEmpty()
    return todayHours
        .indexOfLast { it.timeEpoch <= location.localTimeEpoch }
        .coerceAtLeast(0)
}

private fun CurrentDto.toDomain() = CurrentWeather(
    tempC = tempC,
    conditionText = condition.text,
    conditionIconUrl = "https:${condition.icon}"
)

private fun ForecastDayDto.toDomain() = DayForecast(
    date = LocalDate.parse(date),
    conditionText = day.condition.text,
    conditionIconUrl = "https:${day.condition.icon}",
    avgTempC = day.avgTempC,
    hours = hour.map { it.toDomain() },
    maxTempC = day.maxTempC,
    minTempC = day.minTempC,
    rainChance = day.rainChance,
    sunrise = astro.sunrise,
    sunset = astro.sunset,
)

private fun HourDto.toDomain() = HourForecast(
    time = LocalDateTime.parse(time, hourFormatter),
    tempC = tempC,
    windKph = windKph,
    conditionText = condition.text,
    conditionIconUrl = "https:${condition.icon}"
)
