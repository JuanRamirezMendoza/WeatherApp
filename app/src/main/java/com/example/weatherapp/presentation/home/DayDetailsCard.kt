package com.example.weatherapp.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.weatherapp.R
import com.example.weatherapp.domain.model.DayForecast
import com.example.weatherapp.ui.theme.appCardColors
import kotlin.math.roundToInt

@Composable
fun DayDetailsCard(day: DayForecast, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth(), colors = appCardColors()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row {
                Detail(stringResource(R.string.sunrise), day.sunrise, Modifier.weight(1f))
                Detail(stringResource(R.string.sunset), day.sunset, Modifier.weight(1f))
            }
            Row {
                Detail(
                    label = stringResource(R.string.rain_chance),
                    value = "${day.rainChance}%",
                    modifier = Modifier.weight(1f)
                )
                Detail(
                    label = stringResource(R.string.max_min),
                    value = "${day.maxTempC.roundToInt()}° / ${day.minTempC.roundToInt()}°",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun Detail(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}