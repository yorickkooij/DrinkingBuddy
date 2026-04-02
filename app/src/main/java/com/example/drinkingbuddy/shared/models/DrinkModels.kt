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

    // estimate BAC
    fun estimateBac(settings: DrinkSettings): Double {
        val alcoholGrams = totalAlcoholGrams()
        val weightKg = settings.weight
        val sex = settings.sex ?: Sex.OTHER
        val hoursSinceDrinking = hoursSinceFirstDrink()

        val bacRaw = (alcoholGrams / (weightKg * 1000 * sex.constant)) * 100f
        val metabolism = BAC_METABOLISM_PER_HOUR * hoursSinceDrinking
        return (bacRaw - metabolism).coerceAtLeast(0.0)
    }

    fun estimatedSoberAt(settings: DrinkSettings): Instant {
        val currentBac = estimateBac(settings)
        if (currentBac <= 0.0) {
            return Instant.now()
        }

        // Round up to avoid optimistic estimates when rendering "time until sober".
        val minutesUntilSober = ceil((currentBac / BAC_METABOLISM_PER_HOUR) * 60.0).toLong()
        return Instant.now().plus(minutesUntilSober, ChronoUnit.MINUTES)
    }

    /**
     * Estimates BAC at an arbitrary point in time — intended for chart rendering.
     *
     * Each drink's contribution is calculated independently: its BAC peak minus the
     * metabolism elapsed since *that drink* was consumed.  The contributions are then
     * summed and the result is clamped to >= 0.
     *
     * This avoids the "shared metabolism" pitfall where a long gap between drinks
     * (e.g. A at t=0h, C at t=6h) would incorrectly apply 6 h of metabolism to C
     * even though C was just consumed.
     */
    fun estimateBacAtTime(time: Instant, settings: DrinkSettings): Double {
        val weightKg = settings.weight
        val sex = settings.sex ?: Sex.OTHER

        return drinks
            .filter { it.time <= time }
            .sumOf { drink ->
                val hoursElapsed = drink.time.until(time, ChronoUnit.MINUTES) / 60.0
                val bacRaw = (drink.alcoholGrams() / (weightKg * 1000 * sex.constant)) * 100.0
                (bacRaw - BAC_METABOLISM_PER_HOUR * hoursElapsed).coerceAtLeast(0.0)
            }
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
     * (no dependency on [Instant.now]). Each drink's contribution clears at
     * `drink.time + peakBAC(drink) / metabolism` hours; the overall sober time
     * is the latest of these.
     */
    fun historicalSoberAtInstant(settings: DrinkSettings): Instant? {
        if (drinks.isEmpty()) return null
        val weightKg = settings.weight
        val sex = settings.sex ?: Sex.OTHER
        return drinks.maxOfOrNull { drink ->
            val bacPeak = (drink.alcoholGrams() / (weightKg * 1000 * sex.constant)) * 100.0
            val hoursToMetabolise = bacPeak / BAC_METABOLISM_PER_HOUR
            val minutesToMetabolise = ceil(hoursToMetabolise * 60.0).toLong()
            drink.time.plus(minutesToMetabolise, ChronoUnit.MINUTES)
        }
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

