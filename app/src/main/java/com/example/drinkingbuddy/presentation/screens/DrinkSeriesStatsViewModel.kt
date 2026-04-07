package com.example.drinkingbuddy.presentation.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drinkingbuddy.shared.models.DrinkSession
import com.example.drinkingbuddy.shared.services.DrinkService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.temporal.ChronoUnit
import javax.inject.Inject

data class BacChartPoint(val minutesSinceStart: Double, val bac: Double)

data class DrinkEvent(val hoursSinceStart: Double, val drinkName: String, val icon: String?, val bacAtEvent: Double = 0.0)

data class DrinkSeriesStats(
    val dateLabel: String,
    val drinkCount: Int,
    val totalAlcoholGrams: Double,
    val peakBac: Double,
    val hoursUntilSober: Double,
    val chartPoints: List<BacChartPoint>,
    val drinkEvents: List<DrinkEvent>,
    val firstDrinkMinuteOfDay: Int  // minutes since midnight of the first drink
)

@HiltViewModel
class DrinkSeriesStatsViewModel @Inject constructor(
    private val drinkService: DrinkService
) : ViewModel() {
    private val _session = MutableStateFlow<DrinkSession?>(null)
    val session: StateFlow<DrinkSession?> = _session

    private val _stats = MutableStateFlow<DrinkSeriesStats?>(null)
    val stats: StateFlow<DrinkSeriesStats?> = _stats

    fun loadStats(seriesId: String) {
        viewModelScope.launch {
            val session = drinkService.getAllDrinkSessions()
                .find { it.series.id == seriesId } ?: return@launch
            _session.value = session

            val series = session.series
            val settings = session.settings

            val firstTime = series.firstDrinkTime() ?: return@launch
            val dateLabel = firstTime
                .atZone(java.time.ZoneId.systemDefault())
                .format(java.time.format.DateTimeFormatter.ofPattern("d MMMM yyyy"))

            val soberHours = series.historicalDurationUntilSober(settings)
            val totalMinutes = (soberHours * 60).toLong()

            // Cap chart at current time if series is still active (not yet sober)
            val now = java.time.Instant.now()
            val minutesSinceStart = firstTime.until(now, ChronoUnit.MINUTES)
            val chartEndMinute = minOf(totalMinutes, minutesSinceStart)

            // Sample every 5 minutes for smooth chart, using hours as x-axis
            val step = 5L
            val chartPoints = mutableListOf<BacChartPoint>()
            var minute = 0L
            while (minute <= chartEndMinute + step) {
                val time = firstTime.plus(minute, ChronoUnit.MINUTES)
                if (time.isAfter(now)) break // don't chart into the future
                val bac = series.estimateBacAtTime(time, settings)
                chartPoints.add(BacChartPoint(minute / 60.0, bac))
                if (bac == 0.0 && minute > 0) break // stop once sober
                minute += step
            }

            // Drink events for chart markers
            val drinkEvents = series.drinks.map { reg ->
                val hoursSinceStart = firstTime.until(reg.time, ChronoUnit.MINUTES) / 60.0
                val bacAtEvent = series.estimateBacAtTime(reg.time, settings)
                DrinkEvent(hoursSinceStart, reg.drink.name, reg.drink.icon, bacAtEvent)
            }

            val firstZoned = firstTime.atZone(java.time.ZoneId.systemDefault())
            val firstDrinkMinuteOfDay = firstZoned.hour * 60 + firstZoned.minute

            _stats.value = DrinkSeriesStats(
                dateLabel = dateLabel,
                drinkCount = series.drinks.size,
                totalAlcoholGrams = series.totalAlcoholGrams(),
                peakBac = series.peakBac(settings),
                hoursUntilSober = soberHours,
                chartPoints = chartPoints,
                drinkEvents = drinkEvents,
                firstDrinkMinuteOfDay = firstDrinkMinuteOfDay
            )
        }
    }
}

