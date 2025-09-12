package com.example.drinkingbuddy.shared.repositories

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.wear.tiles.TileService
import com.example.drinkingbuddy.shared.models.DrinkModel
import com.example.drinkingbuddy.shared.models.DrinkSettings
import com.example.drinkingbuddy.shared.models.Sex
import com.example.drinkingbuddy.shared.models.defaultDrinkList
import com.example.drinkingbuddy.tile.MainTileService
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.text.isNullOrBlank

interface IDrinkSettingsRepository {
    suspend fun loadSettings(): DrinkSettings
    suspend fun saveSettings(settings: DrinkSettings)
    suspend fun loadDrinkById(drinkId: String): DrinkModel?
    suspend fun saveDrink(drink: DrinkModel)
    suspend fun deleteDrink(drinkId: String)
}

@Singleton
class DrinkSettingsRepository @Inject constructor (
    private val context: Context
): IDrinkSettingsRepository {
    private val DATASTORE_KEY = stringPreferencesKey("settings_key")

    override suspend fun saveSettings(settings: DrinkSettings) {
        context.settingsDataStore.edit { preferences ->
            val jsonString = Json.encodeToString(DrinkSettings.serializer(), settings)
            preferences[DATASTORE_KEY] = jsonString
        }
        TileService.getUpdater(context).requestUpdate(MainTileService::class.java)
    }
    override suspend fun loadSettings(): DrinkSettings {
        val json: String? = context.settingsDataStore.data.first()[DATASTORE_KEY]
        if (json.isNullOrBlank()) {
            val settings = DrinkSettings()
            saveSettings(settings)
            return settings
        } else {
            return Json.decodeFromString(DrinkSettings.serializer(), json)
        }
    }
    override suspend fun loadDrinkById(drinkId: String): DrinkModel? {
        val settings = loadSettings()
        return settings.drinks.find { it.id == drinkId }
    }
    override suspend fun saveDrink(drink: DrinkModel) {
        val settings = loadSettings()
        if (settings.drinks.any { it.id == drink.id }) {
            settings.drinks = settings.drinks.map { if (it.id == drink.id) drink else it }
        } else {
            settings.drinks = settings.drinks + drink
        }
        saveSettings(settings)
    }
    override suspend fun deleteDrink(drinkId: String) {
        val settings = loadSettings()
        settings.drinks = settings.drinks.filter { it.id != drinkId }
        saveSettings(settings)
    }
}

class FakeDrinkSettingsRepository : IDrinkSettingsRepository {
    override suspend fun loadSettings(): DrinkSettings {
        return FakeDrinkSettings()
    }
    override suspend fun saveSettings(settings: DrinkSettings) {
        // No-op for the fake implementation
    }
    override suspend fun loadDrinkById(drinkId: String): DrinkModel? {
        return defaultDrinkList.find { it.id == drinkId }
    }
    override suspend fun saveDrink(drink: DrinkModel) {
        // No-op for the fake implementation
    }
    override suspend fun deleteDrink(drinkId: String) {
        // No-op for the fake implementation
    }

    fun FakeDrinkSettings(): DrinkSettings {
        val drinkList = defaultDrinkList
        return DrinkSettings(
            weight = 70,
            sex = Sex.MALE,
            alcoholConsumptionRate = 45,
            drinks = drinkList,
            requireNonAlcoholicDrink = false,
            tileSlotDrinkIds = drinkList.take(4).map { it.id }
        )
    }
}

