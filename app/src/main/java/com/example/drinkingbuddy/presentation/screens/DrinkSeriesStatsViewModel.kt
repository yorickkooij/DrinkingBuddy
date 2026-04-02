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

data class DrinkSeriesStats(
    val dateLabel: String,
    val drinkCount: Int,
    val totalAlcoholGrams: Double,
    val peakBac: Double,
    val hoursUntilSober: Double,
    val chartPoints: List<BacChartPoint>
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

            // Sample every 2 minutes for smooth chart
            val step = 2L
            val chartPoints = mutableListOf<BacChartPoint>()
            var minute = 0L
            while (minute <= totalMinutes + step) {
                val time = firstTime.plus(minute, ChronoUnit.MINUTES)
                val bac = series.estimateBacAtTime(time, settings)
                chartPoints.add(BacChartPoint(minute.toDouble(), bac))
                if (bac == 0.0 && minute > 0) break // stop once sober
                minute += step
            }

            _stats.value = DrinkSeriesStats(
                dateLabel = dateLabel,
                drinkCount = series.drinks.size,
                totalAlcoholGrams = series.totalAlcoholGrams(),
                peakBac = series.peakBac(settings),
                hoursUntilSober = soberHours,
                chartPoints = chartPoints
            )
        }
    }
}

