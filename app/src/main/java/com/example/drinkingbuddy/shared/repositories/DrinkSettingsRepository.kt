package com.example.drinkingbuddy.shared.repositories

import android.content.ComponentName
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.wear.tiles.TileService
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import com.example.drinkingbuddy.complication.BacComplicationService
import com.example.drinkingbuddy.shared.models.DrinkModel
import com.example.drinkingbuddy.shared.models.DrinkSettings
import com.example.drinkingbuddy.shared.models.Sex
import com.example.drinkingbuddy.shared.models.defaultDrinkList
import com.example.drinkingbuddy.tile.MainTileService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

// ignoreUnknownKeys: settings saved before a field was removed must still load.
private val lenientJson = Json { ignoreUnknownKeys = true }

/** Decodes stored settings; blank means first run. Top-level so tests can check old saved data still loads. */
internal fun decodeSettings(json: String?): DrinkSettings =
    if (json.isNullOrBlank()) DrinkSettings() else lenientJson.decodeFromString(DrinkSettings.serializer(), json)

interface IDrinkSettingsRepository {
    suspend fun loadSettings(): DrinkSettings
    /** Reads, changes and writes the settings in one atomic DataStore edit; returns the new settings. */
    suspend fun updateSettings(transform: (DrinkSettings) -> DrinkSettings): DrinkSettings
    suspend fun saveDrink(drink: DrinkModel)
    suspend fun deleteDrink(drinkId: String)
}

@Singleton
class DrinkSettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : IDrinkSettingsRepository {
    private val DATASTORE_KEY = stringPreferencesKey("settings_key")

    override suspend fun loadSettings() = decodeSettings(context.settingsDataStore.data.first()[DATASTORE_KEY])

    override suspend fun updateSettings(transform: (DrinkSettings) -> DrinkSettings): DrinkSettings {
        val prefs = context.settingsDataStore.edit { p ->
            p[DATASTORE_KEY] = Json.encodeToString(DrinkSettings.serializer(), transform(decodeSettings(p[DATASTORE_KEY])))
        }
        TileService.getUpdater(context).requestUpdate(MainTileService::class.java)
        // Weight and sex change the BAC estimate, so the complication must refresh too.
        ComplicationDataSourceUpdateRequester
            .create(context, ComponentName(context, BacComplicationService::class.java))
            .requestUpdateAll()
        return decodeSettings(prefs[DATASTORE_KEY])
    }

    override suspend fun saveDrink(drink: DrinkModel) {
        updateSettings { s ->
            val drinks = if (s.drinks.any { it.id == drink.id }) s.drinks.map { if (it.id == drink.id) drink else it }
                         else s.drinks + drink
            s.copy(drinks = drinks)
        }
    }

    override suspend fun deleteDrink(drinkId: String) {
        updateSettings { s -> s.copy(drinks = s.drinks.filter { it.id != drinkId }) }
    }
}

class FakeDrinkSettingsRepository : IDrinkSettingsRepository {
    override suspend fun loadSettings() = FakeDrinkSettings()
    override suspend fun updateSettings(transform: (DrinkSettings) -> DrinkSettings) = transform(FakeDrinkSettings())
    override suspend fun saveDrink(drink: DrinkModel) {}
    override suspend fun deleteDrink(drinkId: String) {}

    fun FakeDrinkSettings(): DrinkSettings {
        val drinkList = defaultDrinkList
        return DrinkSettings(
            weight = 70,
            sex = Sex.MALE,
            alcoholConsumptionRate = 45,
            drinks = drinkList,
            tileSlotDrinkIds = drinkList.take(4).map { it.id }
        )
    }
}
