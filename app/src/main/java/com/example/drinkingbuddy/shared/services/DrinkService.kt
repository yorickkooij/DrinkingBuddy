package com.example.drinkingbuddy.shared.services

import android.content.Context
import android.util.Log
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.drinkingbuddy.background.PacingNotificationWorker
import com.example.drinkingbuddy.shared.models.DrinkModel
import com.example.drinkingbuddy.shared.models.DrinkRegistrationModel
import com.example.drinkingbuddy.shared.models.DrinkRegistrationSeriesModel
import com.example.drinkingbuddy.shared.models.DrinkSession
import com.example.drinkingbuddy.shared.models.DrinkSettings
import com.example.drinkingbuddy.shared.repositories.FakeDrinkSeriesRepository
import com.example.drinkingbuddy.shared.repositories.FakeDrinkSettingsRepository
import com.example.drinkingbuddy.shared.repositories.IDrinkSeriesRepository
import com.example.drinkingbuddy.shared.repositories.IDrinkSettingsRepository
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

    suspend fun getDrinkById(drinkId: String): DrinkModel? {
        val settings = settingsRepository.loadSettings()
        return settings.drinks.find { it.id == drinkId }
    }

    suspend fun getTileSlotDrinks(): List<DrinkModel> {
        val settings = settingsRepository.loadSettings()
        // Keep tile order; drop ids of deleted drinks.
        return settings.tileSlotDrinkIds.mapNotNull { id -> settings.drinks.find { it.id == id } }
    }
    suspend fun saveTileSlotDrinks(drinkIds: List<String>) {
        settingsRepository.updateSettings { it.copy(tileSlotDrinkIds = drinkIds) }
    }

    // Delete an entire series (active or historical)
    suspend fun deleteSeries(seriesId: String) {
        drinkSeriesRepository.update { s ->
            if (s.active.id == seriesId) s.copy(active = DrinkRegistrationSeriesModel())
            else s.copy(history = s.history.filter { it.id != seriesId })
        }
    }

    // Delete a single drink registration from a series (active or historical)
    suspend fun deleteDrinkRegistration(seriesId: String, registrationId: String) {
        fun DrinkRegistrationSeriesModel.withoutRegistration() =
            if (id == seriesId) copy(drinks = drinks.filter { it.id != registrationId }) else this
        drinkSeriesRepository.update { s ->
            s.copy(active = s.active.withoutRegistration(), history = s.history.map { it.withoutRegistration() })
        }
    }

    // Register a configured drink (e.g. from the tile) in the active series
    suspend fun registerDrink(drinkId: String) {
        val drink = settingsRepository.loadSettings().drinks.find { it.id == drinkId }
            ?: throw IllegalArgumentException("Drink could not be identified")
        registerDrinkModel(drink)
    }

    // Register a drink in the active series; starts a new series when sober again
    suspend fun registerDrinkModel(drink: DrinkModel) {
        Log.d("DrinkService", "Logging drink: ${drink.name}")
        val settings = settingsRepository.loadSettings()
        val registration = DrinkRegistrationModel(drink)
        drinkSeriesRepository.update { it.withDrink(registration, settings) }
        schedulePacingNotification(settings, drink)
    }

    private fun schedulePacingNotification(settings: DrinkSettings, drink: DrinkModel) {
        val minutes = settings.pacingMinutes(drink)
        // A non-alcoholic drink must not replace (and so cancel) the timer of the last alcoholic one.
        if (minutes <= 0) return
        val request = OneTimeWorkRequestBuilder<PacingNotificationWorker>()
            .setInitialDelay(minutes, TimeUnit.MINUTES)
            .build()
        // Unique name: only one pacing notification is ever scheduled.
        workManager.enqueueUniqueWork("pacing_notification", ExistingWorkPolicy.REPLACE, request)
    }
}

class FakeDrinkService: DrinkService {
    constructor(context: Context) : super(
        settingsRepository = FakeDrinkSettingsRepository(),
        drinkSeriesRepository = FakeDrinkSeriesRepository(),
        workManager = WorkManager.getInstance(context))
}
