package com.example.weatherapp.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import com.example.weatherapp.domain.model.LocationQuery
import com.example.weatherapp.domain.repository.LocationProvider
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds

class FusedLocationProvider @Inject constructor(
    private val client: FusedLocationProviderClient,
    @ApplicationContext private val context: Context
) : LocationProvider {

    @OptIn(ExperimentalCoroutinesApi::class)
    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): LocationQuery.ByCoordinates? =
        try {
            withTimeoutOrNull(TIMEOUT_MILLIS.milliseconds) {
                val cancellation = CancellationTokenSource()
                client.getCurrentLocation(
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                    cancellation.token
                ).await(cancellation)
            }?.let {
                LocationQuery.ByCoordinates(
                    latitude = it.latitude,
                    longitude = it.longitude,
                    cityName = findCityName(it.latitude, it.longitude)
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    @Suppress("DEPRECATION")
    private suspend fun findCityName(latitude: Double, longitude: Double): String? =
        withContext(Dispatchers.IO) {
            try {
                Geocoder(context, Locale.getDefault())
                    .getFromLocation(latitude, longitude, 1)
                    ?.firstOrNull()
                    ?.locality
            } catch (e: Exception) {
                null
            }
        }

    private companion object {
        const val TIMEOUT_MILLIS = 10_000L
    }
}