package com.example.drinkingbuddy.presentation.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drinkingbuddy.shared.services.DrinkService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/** Whole minutes on the x-axis: Vico rejects x values with more than 4 decimals (hours would be 0.0833…). */
data class BacChartPoint(val minutesSinceStart: Long, val bac: Double)

/** [bac]: BAC right after this drink, the peak it caused (drinks absorb instantly in the model). */
data class DrinkEvent(val time: Instant, val drinkName: String, val icon: String?, val bac: Double)

data class DrinkSeriesStats(
    val dateLabel: String,
    val drinkCount: Int,
    val totalAlcoholGrams: Double,
    val peakBac: Double,
    val soberAt: Instant?,
    val nowBac: Double, // where the curve is at the moment the screen opened
    val chartStart: Instant, // x = 0 on the chart: the first drink, rounded down to 5 minutes
    val chartPoints: List<BacChartPoint>,
    val drinkEvents: List<DrinkEvent>,
)

/** Chart sample interval; the screen's axis spacing counts in these steps. */
const val CHART_STEP_MINUTES = 5L

@HiltViewModel
class DrinkSeriesStatsViewModel @Inject constructor(
    private val drinkService: DrinkService
) : ViewModel() {
    private val _stats = MutableStateFlow<DrinkSeriesStats?>(null)
    val stats: StateFlow<DrinkSeriesStats?> = _stats

    /** True when the series does not exist (e.g. deleted), so the screen does not load forever. */
    private val _notFound = MutableStateFlow(false)
    val notFound: StateFlow<Boolean> = _notFound

    fun loadStats(seriesId: String) {
        viewModelScope.launch {
            val session = drinkService.getAllDrinkSessions().find { it.series.id == seriesId }
            val firstTime = session?.series?.firstDrinkTime()
            if (session == null || firstTime == null) {
                _notFound.value = true
                return@launch
            }
            val series = session.series
            val settings = session.settings

            val firstZoned = firstTime.atZone(ZoneId.systemDefault())
            val dateLabel = firstZoned.format(java.time.format.DateTimeFormatter.ofPattern("d MMMM yyyy"))
            // Start on a 5-minute clock boundary so samples (and axis labels) land on round times.
            val chartStart = firstZoned.truncatedTo(ChronoUnit.MINUTES)
                .minusMinutes(firstZoned.minute % CHART_STEP_MINUTES).toInstant()

            // Chart until sober, also into the future while the session is still going (the screen marks "now").
            val soberAt = series.historicalSoberAtInstant(settings)
            val chartEnd = soberAt ?: firstTime

            val chartPoints = mutableListOf<BacChartPoint>()
            var minute = 0L
            while (true) {
                val time = chartStart.plus(minute, ChronoUnit.MINUTES)
                chartPoints.add(BacChartPoint(minute, series.estimateBacAtTime(time, settings)))
                if (!time.isBefore(chartEnd)) break // one point at/after the end so the curve reaches 0
                minute += CHART_STEP_MINUTES
            }

            _stats.value = DrinkSeriesStats(
                dateLabel = dateLabel,
                drinkCount = series.drinks.size,
                totalAlcoholGrams = series.totalAlcoholGrams(),
                peakBac = series.peakBac(settings),
                soberAt = soberAt,
                nowBac = series.estimateBacAtTime(Instant.now(), settings),
                chartStart = chartStart,
                chartPoints = chartPoints,
                drinkEvents = series.drinks.sortedBy { it.time }.map { DrinkEvent(it.time, it.drink.name, it.drink.icon, series.estimateBacAtTime(it.time, settings)) },
            )
        }
    }
}
