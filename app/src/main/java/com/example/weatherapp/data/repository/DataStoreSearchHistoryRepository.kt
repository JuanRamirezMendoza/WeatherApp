package com.example.weatherapp.data.repository


import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.weatherapp.domain.model.Location
import com.example.weatherapp.domain.repository.SearchHistoryRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private val Context.historyDataStore by preferencesDataStore(name = "search_history")
private val HISTORY_KEY = stringPreferencesKey("recent_locations")
private const val MAX_ITEMS = 3

@Serializable
private data class StoredLocation(val id: Long, val name: String, val country: String)

class DataStoreSearchHistoryRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : SearchHistoryRepository {

    override val recentLocations: Flow<List<Location>> = context.historyDataStore.data
        .map { it.readHistory() }
        .catch { error ->
            if (error is IOException) emit(emptyList()) else throw error
        }

    override suspend fun add(location: Location) {
        try {
            context.historyDataStore.edit { preferences ->
                val updated = (listOf(location) + preferences.readHistory())
                    .distinctBy { it.id }
                    .take(MAX_ITEMS)
                    .map { StoredLocation(it.id, it.name, it.country) }
                preferences[HISTORY_KEY] = Json.encodeToString(updated)
            }
        } catch (e: IOException) {
        }
    }

    private fun Preferences.readHistory(): List<Location> {
        val json = this[HISTORY_KEY] ?: return emptyList()
        return try {
            Json.decodeFromString<List<StoredLocation>>(json)
                .map { Location(it.id, it.name, it.country) }
        } catch (e: SerializationException) {
            emptyList()
        }
    }
}