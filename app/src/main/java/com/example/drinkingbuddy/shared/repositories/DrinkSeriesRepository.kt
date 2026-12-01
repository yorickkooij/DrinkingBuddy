package com.example.drinkingbuddy.shared.repositories

import android.content.ComponentName
import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.wear.tiles.TileService
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import com.example.drinkingbuddy.complication.BacComplicationService
import com.example.drinkingbuddy.shared.models.DrinkRegistrationSeriesModel
import com.example.drinkingbuddy.shared.models.DrinkSeriesState
import com.example.drinkingbuddy.tile.MainTileService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val seriesSerializer = DrinkRegistrationSeriesModel.serializer()
private val historySerializer = ListSerializer(seriesSerializer)

/** Decodes the stored active series and history; blank means first run. Top-level so tests can check old saved data still loads. */
internal fun decodeSeriesState(activeJson: String?, historyJson: String?) = DrinkSeriesState(
    active = activeJson?.takeIf { it.isNotBlank() }
        ?.let { Json.decodeFromString(seriesSerializer, it) } ?: DrinkRegistrationSeriesModel(),
    history = historyJson?.takeIf { it.isNotBlank() }
        ?.let { Json.decodeFromString(historySerializer, it) } ?: emptyList()
)

interface IDrinkSeriesRepository {
    suspend fun loadSeries(): DrinkRegistrationSeriesModel
    suspend fun loadHistory(): List<DrinkRegistrationSeriesModel>
    /** Reads, changes and writes the active series and history in one atomic DataStore edit. */
    suspend fun update(transform: (DrinkSeriesState) -> DrinkSeriesState): DrinkSeriesState
}

@Singleton
class DrinkSeriesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : IDrinkSeriesRepository {
    private val ACTIVE_SERIES_KEY = stringPreferencesKey("active_drink_series_key")
    private val HISTORY_KEY = stringPreferencesKey("drink_series_history_key")
    private fun read(prefs: Preferences) = decodeSeriesState(prefs[ACTIVE_SERIES_KEY], prefs[HISTORY_KEY])

    override suspend fun loadSeries(): DrinkRegistrationSeriesModel {
        val prefs = context.settingsDataStore.data.first()
        // First run: store the empty series so its id stays the same between loads.
        return if (prefs[ACTIVE_SERIES_KEY].isNullOrBlank()) update { it }.active else read(prefs).active
    }

    override suspend fun loadHistory() = read(context.settingsDataStore.data.first()).history

    override suspend fun update(transform: (DrinkSeriesState) -> DrinkSeriesState): DrinkSeriesState {
        val prefs = context.settingsDataStore.edit { p ->
            val state = transform(read(p))
            p[ACTIVE_SERIES_KEY] = Json.encodeToString(seriesSerializer, state.active)
            p[HISTORY_KEY] = Json.encodeToString(historySerializer, state.history)
        }
        TileService.getUpdater(context).requestUpdate(MainTileService::class.java)
        ComplicationDataSourceUpdateRequester
            .create(context, ComponentName(context, BacComplicationService::class.java))
            .requestUpdateAll()
        return read(prefs)
    }
}

class FakeDrinkSeriesRepository : IDrinkSeriesRepository {
    override suspend fun loadSeries() = DrinkRegistrationSeriesModel()
    override suspend fun loadHistory() = listOf(DrinkRegistrationSeriesModel())
    override suspend fun update(transform: (DrinkSeriesState) -> DrinkSeriesState) =
        transform(DrinkSeriesState(loadSeries(), loadHistory()))
}
