package com.example.weatherapp.presentation.home

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.weatherapp.R
import com.example.weatherapp.core.DataError
import com.example.weatherapp.domain.model.DayForecast
import com.example.weatherapp.domain.model.Forecast
import com.example.weatherapp.ui.theme.SelectedBorder
import com.example.weatherapp.ui.theme.appButtonColors
import com.example.weatherapp.ui.theme.appCardColors
import java.time.format.DateTimeFormatter
import java.util.Locale

private val TWO_PANE_MIN_WIDTH = 600.dp
private val dayFormatter = DateTimeFormatter.ofPattern("EEE d", Locale.forLanguageTag("es"))

@Composable
fun ForecastContent(
    forecast: Forecast,
    selectedDayIndex: Int,
    onDaySelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier) {
        if (maxWidth >= TWO_PANE_MIN_WIDTH) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                CurrentWeatherCard(forecast, modifier = Modifier.weight(2f))
                ForecastDetails(
                    forecast = forecast,
                    selectedDayIndex = selectedDayIndex,
                    onDaySelected = onDaySelected,
                    modifier = Modifier.weight(3f)
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                CurrentWeatherCard(forecast)
                ForecastDetails(forecast, selectedDayIndex, onDaySelected)
            }
        }
    }
}

@Composable
private fun ForecastDetails(
    forecast: Forecast,
    selectedDayIndex: Int,
    onDaySelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            forecast.days.forEachIndexed { index, day ->
                DayCard(
                    day = day,
                    isSelected = index == selectedDayIndex,
                    onClick = { onDaySelected(index) },
                    title = if (index == 0) stringResource(R.string.today) else day.date.format(
                        dayFormatter
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }

        forecast.days.getOrNull(selectedDayIndex)?.let { day ->
            // key: al cambiar de día, la lista vuelve a su posición inicial
            key(selectedDayIndex) {
                HourlyChart(
                    hours = day.hours,
                    // Hoy empieza en la hora actual; los otros días, a las 00:00
                    initialIndex = if (selectedDayIndex == 0) forecast.currentHourIndex else 0
                )
            }
        }
    }
}

@Composable
private fun CurrentWeatherCard(forecast: Forecast, modifier: Modifier = Modifier) {
    val current = forecast.current

    Card(modifier = modifier.fillMaxWidth(), colors = appCardColors()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val cityStyle = MaterialTheme.typography.headlineSmall
            Text(forecast.locationName, style = cityStyle)
            Text(
                forecast.country,
                style = cityStyle.copy(fontSize = (cityStyle.fontSize.value - 4).sp)
            )
            AsyncImage(
                model = current.conditionIconUrl,
                contentDescription = null,
                modifier = Modifier.size(96.dp)
            )
            Text(
                "${current.tempC}°C",
                style = MaterialTheme.typography.displayMedium
            )
            Text(current.conditionText, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun DayCard(
    day: DayForecast,
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.semantics { selected = isSelected },
        colors = appCardColors(),
        border = if (isSelected) BorderStroke(3.dp, SelectedBorder) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            AsyncImage(
                model = day.conditionIconUrl,
                contentDescription = null,
                modifier = Modifier.size(48.dp)
            )
            Text(
                "${day.avgTempC}°C",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                day.conditionText,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ErrorMessage(error: DataError, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Message(stringResource(error.toMessageRes()))
        Button(
            onClick = onRetry,
            colors = appButtonColors()
        ) { Text(stringResource(R.string.try_again)) }
    }
}

@StringRes
private fun DataError.toMessageRes() = when (this) {
    DataError.NoConnection -> R.string.no_internet_conection
    DataError.Unauthorized -> R.string.check_API_KEY
    DataError.Server -> R.string.service_down
    DataError.Unknown -> R.string.unexpected_error
}