package com.example.drinkingbuddy.shared.services

import android.content.Context
import android.util.Log
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.drinkingbuddy.background.PacingNotificationWorker
import com.example.drinkingbuddy.shared.models.DrinkModel
import com.example.drinkingbuddy.shared.models.DrinkRegistrationModel
import com.example.drinkingbuddy.shared.models.DrinkRegistrationSeriesModel
import com.example.drinkingbuddy.shared.models.DrinkSession
import com.example.drinkingbuddy.shared.repositories.FakeDrinkSeriesRepository
import com.example.drinkingbuddy.shared.repositories.FakeDrinkSettingsRepository
import com.example.drinkingbuddy.shared.repositories.IDrinkSeriesRepository
import com.example.drinkingbuddy.shared.repositories.IDrinkSettingsRepository
import java.math.RoundingMode
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
open class DrinkService @Inject constructor(
    val settingsRepository: IDrinkSettingsRepository,
    val drinkSeriesRepository: IDrinkSeriesRepository,
    val workManager: WorkManager
) {
    // Get the latest active DrinkRegistrationSeriesModel
    suspend fun getActiveDrinkSeries(): DrinkRegistrationSeriesModel {
        return drinkSeriesRepository.loadSeries()
    }

    // Get the active series bundled with settings — no need to pass settings to BAC calls
    suspend fun getActiveDrinkSession(): DrinkSession {
        return DrinkSession(
            series = drinkSeriesRepository.loadSeries(),
            settings = settingsRepository.loadSettings()
        )
    }

    // Get all series (history + active) as DrinkSessions, most recent first
    suspend fun getAllDrinkSessions(): List<DrinkSession> {
        val settings = settingsRepository.loadSettings()
        val history = drinkSeriesRepository.loadHistory()
        val active = drinkSeriesRepository.loadSeries()
        val all = if (active.drinks.isNotEmpty()) history + active else history
        return all.reversed().map { DrinkSession(it, settings) }
    }

    // Save the updated DrinkRegistrationSeriesModel
    suspend fun saveDrinkSeries(drinkSeries: DrinkRegistrationSeriesModel) {
        drinkSeriesRepository.saveSeries(drinkSeries)
    }

    suspend fun getDrinkSeriesHistory(): List<DrinkRegistrationSeriesModel> {
        return drinkSeriesRepository.loadHistory()
    }

    suspend fun saveDrinkSeriesToHistory(drinkSeries: DrinkRegistrationSeriesModel) {
        drinkSeriesRepository.saveHistory(getDrinkSeriesHistory() + drinkSeries)
    }

    suspend fun getDrinkById(drinkId: String): DrinkModel? {
        val settings = settingsRepository.loadSettings()
        return settings.drinks.find { it.id == drinkId }
    }

    suspend fun getTileSlotDrinks(): List<DrinkModel> {
        val settings = settingsRepository.loadSettings()
        val drinkIds = settings.tileSlotDrinkIds
        return settings.drinks.filter { drink ->
            drinkIds.contains(drink.id)
        }
    }
    suspend fun saveTileSlotDrinks(drinkIds: List<String>) {
        val settings = settingsRepository.loadSettings()
        settings.tileSlotDrinkIds = drinkIds
        settingsRepository.saveSettings(settings)
    }

    // Delete an entire series (active or historical)
    suspend fun deleteSeries(seriesId: String) {
        val activeSeries = drinkSeriesRepository.loadSeries()
        if (activeSeries.id == seriesId) {
            drinkSeriesRepository.saveSeries(DrinkRegistrationSeriesModel())
        } else {
            val history = drinkSeriesRepository.loadHistory()
            drinkSeriesRepository.saveHistory(history.filter { it.id != seriesId })
        }
    }

    // Delete a single drink registration from a series (active or historical)
    suspend fun deleteDrinkRegistration(seriesId: String, registrationId: String) {
        val activeSeries = drinkSeriesRepository.loadSeries()
        if (activeSeries.id == seriesId) {
            val updated = activeSeries.copy(drinks = activeSeries.drinks.filter { it.id != registrationId })
            drinkSeriesRepository.saveSeries(updated)
        } else {
            val history = drinkSeriesRepository.loadHistory()
            val updatedHistory = history.map { series ->
                if (series.id == seriesId)
                    series.copy(drinks = series.drinks.filter { it.id != registrationId })
                else series
            }
            drinkSeriesRepository.saveHistory(updatedHistory)
        }
    }

    // Register a new drink in the active series by DrinkModel directly (e.g. quick-add)
    suspend fun registerDrinkModel(drink: DrinkModel) {
        Log.d("DrinkService", "Logging drink model: ${drink.name}")
        val settings = settingsRepository.loadSettings()
        val currentSeries = getCurrentSeries()
        val drinks = currentSeries.drinks + DrinkRegistrationModel(drink)
        saveDrinkSeries(currentSeries.copy(drinks = drinks))
        Log.d("DrinkService", "Logged drink model")

        if (settings.alcoholConsumptionRate > 0) {
            val noDrinkMinutes = settings.alcoholConsumptionRate * drink.alcoholUnits()
                .toBigDecimal().setScale(2, RoundingMode.HALF_UP).toLong()

            val request = OneTimeWorkRequestBuilder<PacingNotificationWorker>()
                .setInitialDelay(noDrinkMinutes, TimeUnit.MINUTES)
                .build()

            workManager.enqueueUniqueWork(
                "pacing_notification",
                androidx.work.ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }

    // Register a new drink in the active series
    suspend fun registerDrink(drinkId: String) {
        Log.d("DrinkService", "Logging drink: $drinkId")
        // Load the drink from the repository
        val settings = settingsRepository.loadSettings()
        val drink = settings.drinks.find { it.id == drinkId }
            // ?: throw IllegalArgumentException("Drink could not be identified")
        Log.d("DrinkService", "Found drink $drink")
        val currentSeries = this.getCurrentSeries()
        val drinks = currentSeries.drinks + DrinkRegistrationModel(drink ?: throw IllegalArgumentException("Drink could not be identified"))
        Log.d("DrinkService", "Logging drawable-drinks $drinks")
        saveDrinkSeries(currentSeries.copy(drinks))
        Log.d("DrinkService", "Logged drawable-drinks")

        if (settings.alcoholConsumptionRate > 0) {
            val noDrinkMinutes = settings.alcoholConsumptionRate * drink.alcoholUnits()
                .toBigDecimal().setScale(2, RoundingMode.HALF_UP).toLong()

            val request = OneTimeWorkRequestBuilder<PacingNotificationWorker>()
                .setInitialDelay(noDrinkMinutes, TimeUnit.MINUTES)
                .build()

            // Use a unique work name to ensure only one pacing notification is scheduled
            workManager.enqueueUniqueWork(
                "pacing_notification",
                androidx.work.ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }

    private suspend fun getCurrentSeries(): DrinkRegistrationSeriesModel {
        var currentSeries = getActiveDrinkSeries()
        val settings = settingsRepository.loadSettings()
        Log.d("DrinkService", "Current series: $currentSeries")

        // Check if it's time for a new series
        val bac = currentSeries.estimateBac(settings);
        if (bac == 0.0 && currentSeries.drinks.isNotEmpty()) {
            Log.d("DrinkService", "Creating new series. Old series drawable-drinks: ${currentSeries.drinks}")
            // Save the current series to history
            saveDrinkSeriesToHistory(currentSeries)
            // Create a new series
            currentSeries = DrinkRegistrationSeriesModel()
            saveDrinkSeries(currentSeries)
        }
        return currentSeries;
    }
}

class FakeDrinkService: DrinkService {
    constructor(context: Context) : super(
        settingsRepository = FakeDrinkSettingsRepository(),
        drinkSeriesRepository = FakeDrinkSeriesRepository(),
        workManager = WorkManager.getInstance(context))
}
