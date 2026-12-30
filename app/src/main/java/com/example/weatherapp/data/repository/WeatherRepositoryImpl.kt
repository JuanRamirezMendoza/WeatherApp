package com.example.weatherapp.data.repository

import com.example.weatherapp.core.DataError
import com.example.weatherapp.core.DataResult
import com.example.weatherapp.data.remote.WeatherApi
import com.example.weatherapp.data.toDomain
import com.example.weatherapp.domain.model.Forecast
import com.example.weatherapp.domain.model.Location
import com.example.weatherapp.domain.model.LocationQuery
import com.example.weatherapp.domain.repository.WeatherRepository
import java.io.IOException
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import retrofit2.HttpException

class WeatherRepositoryImpl @Inject constructor(
    private val api: WeatherApi
) : WeatherRepository {

    override suspend fun searchLocations(query: String): DataResult<List<Location>> =
        safeCall { api.searchLocations(query).map { it.toDomain() } }

    override suspend fun getForecast(location: LocationQuery): DataResult<Forecast> =
        safeCall {
            val forecast = api.getForecast(
                query = location.toApiQuery(),
                days = FORECAST_DAYS,
                language = LANGUAGE
            ).toDomain()
            val cityName = (location as? LocationQuery.ByCoordinates)?.cityName
            if (cityName != null) forecast.copy(locationName = cityName) else forecast
        }

    private fun LocationQuery.toApiQuery() = when (this) {
        is LocationQuery.ById -> "id:$id"
        is LocationQuery.ByCoordinates -> "$latitude,$longitude"
    }

    private inline fun <T> safeCall(block: () -> T): DataResult<T> =
        try {
            DataResult.Success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            DataResult.Failure(DataError.NoConnection)
        } catch (e: HttpException) {
            DataResult.Failure(e.toDataError())
        } catch (e: Exception) {
            DataResult.Failure(DataError.Unknown)
        }

    private fun HttpException.toDataError() = when (code()) {
        401, 403 -> DataError.Unauthorized
        in 500..599 -> DataError.Server
        else -> DataError.Unknown
    }

    private companion object {
        const val FORECAST_DAYS = 3
        const val LANGUAGE = "es"
    }
}
