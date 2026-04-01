package com.example.drinkingbuddy.shared.repositories

import android.content.ComponentName
import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.wear.tiles.TileService
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import com.example.drinkingbuddy.complication.BacComplicationService
import com.example.drinkingbuddy.shared.models.DrinkRegistrationSeriesModel
import com.example.drinkingbuddy.tile.MainTileService
import kotlinx.coroutines.flow.first
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.text.isNullOrBlank

interface IDrinkSeriesRepository {
    suspend fun loadSeries(): DrinkRegistrationSeriesModel
    suspend fun saveSeries(series: DrinkRegistrationSeriesModel)
    suspend fun loadHistory(): List<DrinkRegistrationSeriesModel>
    suspend fun saveHistory(series: List<DrinkRegistrationSeriesModel>)
}

@Singleton
class DrinkSeriesRepository @Inject constructor (
    private val context: Context
): IDrinkSeriesRepository {
    private val ACTIVE_SERIES_KEY = stringPreferencesKey("active_drink_series_key")
    private val HISTORY_KEY = stringPreferencesKey("drink_series_history_key")

    @OptIn(InternalSerializationApi::class)
    override suspend fun saveSeries(series: DrinkRegistrationSeriesModel) {
        Log.d("DrinkSeriesRepository", "saving drinkseries with count:" + series.drinks.size)
        context.settingsDataStore.edit { data ->
            val jsonString = Json.encodeToString(
                DrinkRegistrationSeriesModel.serializer(),
                series)
            data[ACTIVE_SERIES_KEY] = jsonString
        }.also {
            TileService.getUpdater(context).requestUpdate(MainTileService::class.java)
            ComplicationDataSourceUpdateRequester
                .create(context, ComponentName(context, BacComplicationService::class.java))
                .requestUpdateAll()
        }
    }

    @OptIn(InternalSerializationApi::class)
    override suspend fun loadSeries(): DrinkRegistrationSeriesModel {
        Log.d("DrinkSeriesRepository", "loading drinkseries")
        val data = context.settingsDataStore.data.first()
        val jsonString = data[ACTIVE_SERIES_KEY]
        Log.d("DrinkSeriesRepository", "active series json: $jsonString")
        if (jsonString.isNullOrBlank()) {
            Log.d("DrinkSeriesRepository", "creating new drinkseries")
            val series = DrinkRegistrationSeriesModel()
            saveSeries(series)
            return series
        }
        return Json.decodeFromString(DrinkRegistrationSeriesModel.serializer(), jsonString)
    }

    @OptIn(InternalSerializationApi::class)
    override suspend fun loadHistory(): List<DrinkRegistrationSeriesModel> {
        val data = context.settingsDataStore.data.first()
        val jsonString = data[HISTORY_KEY]
        if (jsonString.isNullOrBlank()) return listOf()
        else {
            val listSerializer = ListSerializer(DrinkRegistrationSeriesModel.serializer())
            return Json.decodeFromString(listSerializer, jsonString)
        }
    }

    @OptIn(InternalSerializationApi::class)
    override suspend fun saveHistory(series: List<DrinkRegistrationSeriesModel>) {
        context.settingsDataStore.edit { data -> data[HISTORY_KEY] = Json.encodeToString(serializer(), series) }
    }
}

class FakeDrinkSeriesRepository : IDrinkSeriesRepository {
    override suspend fun loadSeries(): DrinkRegistrationSeriesModel {
        return DrinkRegistrationSeriesModel()
    }
    override suspend fun saveSeries(series: DrinkRegistrationSeriesModel) {
        // No-op for the fake implementation
    }
    override suspend fun loadHistory(): List<DrinkRegistrationSeriesModel> {
        return listOf(DrinkRegistrationSeriesModel())
    }
    override suspend fun saveHistory(series: List<DrinkRegistrationSeriesModel>) {
        // No-op for the fake implementation
    }
}