package com.example.weatherapp.data

import com.example.weatherapp.data.remote.AstroDto
import com.example.weatherapp.data.remote.ConditionDto
import com.example.weatherapp.data.remote.CurrentDto
import com.example.weatherapp.data.remote.DayDto
import com.example.weatherapp.data.remote.ForecastDayDto
import com.example.weatherapp.data.remote.ForecastDto
import com.example.weatherapp.data.remote.ForecastLocationDto
import com.example.weatherapp.data.remote.ForecastResponseDto
import com.example.weatherapp.data.remote.HourDto

// Fake data to test

private val condition = ConditionDto(
    text = "Neblina",
    icon = "//cdn.weatherapi.com/icon.png"
)

private fun hour(epoch: Long, time: String) = HourDto(
    timeEpoch = epoch,
    time = time,
    tempC = 20.0,
    windKph = 4.0,
    condition = condition
)

fun forecastResponse(localTimeEpoch: Long = 2500) = ForecastResponseDto(
    location = ForecastLocationDto(
        name = "Libertad",
        country = "Colombia",
        localTimeEpoch = localTimeEpoch
    ),
    current = CurrentDto(tempC = 21.1, condition = condition),
    forecast = ForecastDto(
        forecastDays = listOf(
            ForecastDayDto(
                date = "2026-12-29",
                day = DayDto(
                    avgTempC = 23.4,
                    maxTempC = 27.5,
                    minTempC = 20.2,
                    rainChance = 59,
                    condition = condition
                ),
                astro = AstroDto("06:02 AM", "05:45 PM"),
                hour = listOf(
                    hour(1000, "2026-12-29 00:00"),
                    hour(2000, "2026-12-29 01:00"),
                    hour(3000, "2026-12-29 02:00")
                )
            )
        )
    )
)