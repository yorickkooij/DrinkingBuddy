package com.example.drinkingbuddy.shared.models

import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID
import kotlin.math.ceil
import kotlin.math.max

private const val BAC_METABOLISM_PER_HOUR = 0.015

@Serializable
data class DrinkModel(
    val name: String,
    val icon: String?,           // Resource entry name (e.g. "drink001"), resolved at runtime
    val iconColor: String,       // You can also use ColorInt or hex string
    val alcoholPercentage: Float,
    val volumeCl: Float,
    val id: String = UUID.randomUUID().toString()
) {
    fun alcoholGrams() = volumeCl * 10 * (alcoholPercentage / 100) * 0.789
    fun alcoholUnits() = alcoholGrams() / 10
}

@Serializable
data class DrinkRegistrationModel(
    val drink: DrinkModel,
    @Serializable(with = InstantSerializer::class)
    val time: Instant = Instant.now(),
    val id: String = UUID.randomUUID().toString()
) {
    // get total alcohol consumed
    fun alcoholGrams() = drink.alcoholGrams()
}

@Serializable
data class DrinkRegistrationSeriesModel(
    val drinks: List<DrinkRegistrationModel> = emptyList(),
    val id: String = UUID.randomUUID().toString()
) {
    constructor(firstDrink : DrinkModel) : this(listOf(DrinkRegistrationModel(firstDrink)))
    // get timestamp of first and last drink
    fun firstDrinkTime() = drinks.minOfOrNull { it.time }
    fun lastDrinkTime() = drinks.maxOfOrNull { it.time }
    // get amount of time since first drink as Instant
    fun hoursSinceFirstDrink() = (firstDrinkTime()?.until(Instant.now(), ChronoUnit.MINUTES) ?: 0) / 60.0

    fun totalDuration() = (firstDrinkTime()?.until(lastDrinkTime(), ChronoUnit.MINUTES) ?: 0) / 60.0

    // Total time from first drink until estimated sober, in hours
    fun totalDurationUntilSober(settings: DrinkSettings): Double {
        val start = firstDrinkTime() ?: return 0.0
        val soberAt = estimatedSoberAt(settings)
        return start.until(soberAt, ChronoUnit.MINUTES) / 60.0
    }

    // get total alcohol consumed
    fun totalAlcoholGrams() = drinks.sumOf { it.alcoholGrams() }

    //get total units consumed
    fun totalAlcoholUnits() = drinks.sumOf { it.drink.alcoholUnits() }

//    // get total alcohol consumed at time t, so with a filter
//    fun totalAlcoholGramsAtTime(time: Instant) =
//        drawable-drinks.filter { it.time <= time }.sumOf { it.alcoholGrams() }

    fun estimateBac(settings: DrinkSettings) = estimateBacAtTime(Instant.now(), settings)

    fun estimatedSoberAt(settings: DrinkSettings): Instant {
        val currentBac = estimateBac(settings)
        if (currentBac <= 0.0) {
            return Instant.now()
        }

        // Round up to avoid optimistic estimates when rendering "time until sober".
        val minutesUntilSober = ceil((currentBac / BAC_METABOLISM_PER_HOUR) * 60.0).toLong()
        return Instant.now().plus(minutesUntilSober, ChronoUnit.MINUTES)
    }

    private fun bacPeak(drink: DrinkRegistrationModel, settings: DrinkSettings) =
        drink.alcoholGrams() / (settings.weight * 1000 * settings.sex.constant) * 100.0

    private fun hoursBetween(from: Instant, to: Instant) = from.until(to, ChronoUnit.MINUTES) / 60.0

    /**
     * Estimates BAC at [time]. Walks the drinks in time order: each drink adds its full
     * BAC peak at once, and the body clears BAC_METABOLISM_PER_HOUR in total (not per drink),
     * never going below 0. A long gap clears earlier drinks without touching later ones.
     */
    fun estimateBacAtTime(time: Instant, settings: DrinkSettings): Double {
        var bac = 0.0
        var last: Instant? = null
        for (drink in drinks.filter { it.time <= time }.sortedBy { it.time }) {
            if (last != null) bac = (bac - BAC_METABOLISM_PER_HOUR * hoursBetween(last, drink.time)).coerceAtLeast(0.0)
            bac += bacPeak(drink, settings)
            last = drink.time
        }
        if (last == null) return 0.0
        return (bac - BAC_METABOLISM_PER_HOUR * hoursBetween(last, time)).coerceAtLeast(0.0)
    }

    /**
     * Peak BAC across the session. The maximum occurs at a drink registration time
     * (instant-absorption model: each drink adds its full BAC peak immediately).
     */
    fun peakBac(settings: DrinkSettings): Double {
        if (drinks.isEmpty()) return 0.0
        return drinks.maxOf { estimateBacAtTime(it.time, settings) }
    }

    /**
     * The instant at which BAC returns to 0, computed purely from drink times
     * (no dependency on [Instant.now]): the BAC right after the last drink, cleared at
     * the metabolism rate.
     */
    fun historicalSoberAtInstant(settings: DrinkSettings): Instant? {
        val last = lastDrinkTime() ?: return null
        val minutesToMetabolise = ceil(estimateBacAtTime(last, settings) / BAC_METABOLISM_PER_HOUR * 60.0).toLong()
        return last.plus(minutesToMetabolise, ChronoUnit.MINUTES)
    }

    /**
     * Hours from first drink until fully sober, computed from drink times only.
     */
    fun historicalDurationUntilSober(settings: DrinkSettings): Double {
        val start = firstDrinkTime() ?: return 0.0
        val soberAt = historicalSoberAtInstant(settings) ?: return 0.0
        return max(0.0, start.until(soberAt, ChronoUnit.MINUTES) / 60.0)
    }
}

/** The active series plus all finished ones: what the series repository reads and writes in one step. */
data class DrinkSeriesState(
    val active: DrinkRegistrationSeriesModel,
    val history: List<DrinkRegistrationSeriesModel>
) {
    /** Adds [registration] to the active series. Once sober again, the active series moves to history first. */
    fun withDrink(registration: DrinkRegistrationModel, settings: DrinkSettings): DrinkSeriesState =
        if (active.drinks.isNotEmpty() && active.estimateBac(settings) == 0.0)
            DrinkSeriesState(DrinkRegistrationSeriesModel(listOf(registration)), history + active)
        else copy(active = active.copy(drinks = active.drinks + registration))
}

/**
 * Pairs a [DrinkRegistrationSeriesModel] with its [DrinkSettings] so BAC-related
 * calls don't require passing settings each time.
 */
class DrinkSession(
    val series: DrinkRegistrationSeriesModel,
    val settings: DrinkSettings
) {
    fun estimateBac() = series.estimateBac(settings)
    fun estimatedSoberAt() = series.estimatedSoberAt(settings)
    fun totalDurationUntilSober() = series.totalDurationUntilSober(settings)
}

