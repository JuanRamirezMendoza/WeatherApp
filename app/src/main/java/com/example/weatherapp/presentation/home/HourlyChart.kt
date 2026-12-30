package com.example.weatherapp.presentation.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.weatherapp.domain.model.HourForecast
import com.example.weatherapp.ui.theme.AppBackground
import com.example.weatherapp.ui.theme.appCardColors
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Composable
fun HourlyChart(
    hours: List<HourForecast>,
    initialIndex: Int,
    modifier: Modifier = Modifier
) {
    if (hours.isEmpty()) return

    val minWind = hours.minOf { it.windKph }
    val maxWind = hours.maxOf { it.windKph }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)

    Card(modifier = modifier.fillMaxWidth(), colors = appCardColors()) {
        LazyRow(
            state = listState,
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            items(hours.size) { index ->
                HourColumn(
                    hour = hours[index],
                    previousWind = hours.getOrNull(index - 1)?.windKph,
                    nextWind = hours.getOrNull(index + 1)?.windKph,
                    minWind = minWind,
                    maxWind = maxWind
                )
            }
        }
    }
}

@Composable
private fun HourColumn(
    hour: HourForecast,
    previousWind: Double?,
    nextWind: Double?,
    minWind: Double,
    maxWind: Double
) {
    Column(
        modifier = Modifier.width(72.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "${hour.tempC.roundToInt()}°",
            style = MaterialTheme.typography.titleMedium
        )
        AsyncImage(
            model = hour.conditionIconUrl,
            contentDescription = hour.conditionText,
            modifier = Modifier.size(40.dp)
        )
        Text(
            "${hour.windKph.roundToInt()} km/h",
            style = MaterialTheme.typography.bodySmall
        )
        WindLine(hour.windKph, previousWind, nextWind, minWind, maxWind)
        Text(
            hour.time.format(timeFormatter),
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun WindLine(
    wind: Double,
    previousWind: Double?,
    nextWind: Double?,
    minWind: Double,
    maxWind: Double
) {
    val color = AppBackground

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        val margin = 8.dp.toPx()
        val range = maxWind - minWind

        fun yFor(value: Double): Float {
            val fraction = if (range == 0.0) 0.5f else ((value - minWind) / range).toFloat()
            return size.height - margin - fraction * (size.height - 2 * margin)
        }

        val point = Offset(size.width / 2, yFor(wind))
        val stroke = 2.dp.toPx()

        previousWind?.let {
            drawLine(color, Offset(0f, yFor((it + wind) / 2)), point, stroke)
        }
        nextWind?.let {
            drawLine(color, point, Offset(size.width, yFor((wind + it) / 2)), stroke)
        }
        drawCircle(color, radius = 4.dp.toPx(), center = point)
    }
}
