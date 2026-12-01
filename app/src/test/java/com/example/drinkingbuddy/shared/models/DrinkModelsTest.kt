package com.example.drinkingbuddy.shared.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

/**
 * Unit tests for BAC calculations in [DrinkRegistrationSeriesModel].
 *
 * Key regression scenario: drinks A, B, C in a single session where B acts as a
 * "bridge" (i.e. without B the BAC would drop to 0 between A and C). After deleting
 * B, the session still keeps A and C together in one series.  The tests below confirm
 * that neither [estimateBac] nor [estimateBacAtTime] ever return a negative value in
 * this situation.
 */
class DrinkModelsTest {

    // ── helpers ──────────────────────────────────────────────────────────────

    private val t0: Instant = Instant.parse("2026-04-01T20:00:00Z")
    private fun hoursAfterT0(hours: Double): Instant =
        t0.plusSeconds((hours * 3600).toLong())

    /** 70 kg male — standard Widmark r = 0.68 */
    private val settings70kgMale = DrinkSettings(weight = 70, sex = Sex.MALE)

    /**
     * One standard beer (5 % ABV, 33 cl):
     *   alcohol = 33 × 10 × 0.05 × 0.789 ≈ 13.02 g
     *   peak BAC (70 kg male) ≈ 13.02 / (70 000 × 0.68) × 100 ≈ 0.0274 %
     *   metabolised to 0 after ≈ 0.0274 / 0.015 ≈ 1.83 h
     */
    private fun beer(time: Instant) = DrinkRegistrationModel(
        drink = DrinkModel("Beer", null, "#FFD700", 5.0f, 33.0f),
        time = time
    )

    /**
     * One strong shot (40 % ABV, 4 cl):
     *   alcohol ≈ 12.62 g → peak BAC ≈ 0.0265 % → gone after ≈ 1.77 h
     */
    private fun shot(time: Instant) = DrinkRegistrationModel(
        drink = DrinkModel("Shot", null, "#8B4513", 40.0f, 4.0f),
        time = time
    )

    // ── Basic sanity checks ───────────────────────────────────────────────────

    @Test
    fun `estimateBac returns 0 for empty series`() {
        val series = DrinkRegistrationSeriesModel()
        assertEquals(0.0, series.estimateBac(settings70kgMale), 1e-9)
    }

    @Test
    fun `estimateBacAtTime returns 0 before first drink`() {
        val drinkA = beer(t0)
        val series = DrinkRegistrationSeriesModel(listOf(drinkA))
        val bac = series.estimateBacAtTime(t0.minusSeconds(3600), settings70kgMale)
        assertEquals(0.0, bac, 1e-9)
    }

    @Test
    fun `estimateBacAtTime is positive immediately after first drink`() {
        val drinkA = beer(t0)
        val series = DrinkRegistrationSeriesModel(listOf(drinkA))
        val bac = series.estimateBacAtTime(t0, settings70kgMale)
        assertTrue("BAC right after a drink should be > 0, got $bac", bac > 0.0)
    }

    // ── Gap / bridge-drink deletion scenario ─────────────────────────────────

    /**
     * SCENARIO
     *   A at t + 0 h  (beer)
     *   B at t + 3 h  (beer) — bridge drink, BAC from A alone would have reached 0 by now
     *   C at t + 6 h  (beer)
     *
     * After removing B the series still spans 6 hours.  The BAC calculation must
     * remain ≥ 0 at every sampled point.
     */
    @Test
    fun `estimateBacAtTime never goes negative after bridge drink is removed`() {
        val drinkA = beer(hoursAfterT0(0.0))
        val drinkC = beer(hoursAfterT0(6.0))
        val seriesWithoutB = DrinkRegistrationSeriesModel(listOf(drinkA, drinkC))

        // Sample 200 points covering the full 8-hour window
        val samples = (0..200).map { i -> hoursAfterT0(i * 8.0 / 200) }
        samples.forEach { t ->
            val bac = seriesWithoutB.estimateBacAtTime(t, settings70kgMale)
            assertTrue(
                "BAC at t=${t} should be >= 0 but was $bac",
                bac >= 0.0
            )
        }
    }

    @Test
    fun `estimateBac (current-moment) never goes negative after bridge drink is removed`() {
        // Use drinks whose times are far in the past so metabolism has fully cleared them.
        val past = Instant.now().minusSeconds(20 * 3600)
        val drinkA = beer(past)
        val drinkC = beer(past.plusSeconds(6 * 3600))
        val series = DrinkRegistrationSeriesModel(listOf(drinkA, drinkC))

        val bac = series.estimateBac(settings70kgMale)
        assertTrue("estimateBac must never be negative, got $bac", bac >= 0.0)
        assertEquals("Fully metabolised session should give exactly 0.0", 0.0, bac, 1e-9)
    }

    // ── BAC drops to 0 in the gap between A and C ────────────────────────────

    /**
     * One beer (A) is metabolised in less than 2 hours for a 70 kg male.
     * Without B, at t + 2.5 h the BAC must be 0 (not some residual negative value
     * that was silently clamped — we verify the clamped result is truly 0).
     */
    @Test
    fun `BAC is 0 in the gap between A and C when B has been removed`() {
        val drinkA = beer(hoursAfterT0(0.0))
        val drinkC = beer(hoursAfterT0(6.0))
        val series = DrinkRegistrationSeriesModel(listOf(drinkA, drinkC))

        val bacInGap = series.estimateBacAtTime(hoursAfterT0(2.5), settings70kgMale)
        assertEquals(
            "BAC should be 0 well after A is metabolised and before C is drunk",
            0.0, bacInGap, 1e-9
        )
    }

    // ── BAC rises again after C is consumed ──────────────────────────────────

    /**
     * Immediately after C is drunk (0 seconds elapsed), C has had no time to
     * metabolise.  Its contribution must equal its raw BAC peak and A's contribution
     * must be exactly 0 (gone after ~1.83 h).
     *
     * This is the key regression for the "shared metabolism" bug: with the old
     * implementation, 6 h of metabolism was subtracted from A+C together, making
     * BAC(t=6h) = 0 even though C was just consumed.
     */
    @Test
    fun `BAC is positive immediately after C even with large gap`() {
        val drinkA = beer(hoursAfterT0(0.0))
        val drinkC = beer(hoursAfterT0(6.0))
        val series = DrinkRegistrationSeriesModel(listOf(drinkA, drinkC))

        val bacAtC = series.estimateBacAtTime(hoursAfterT0(6.0), settings70kgMale)

        // Expected: only C's raw BAC peak (A is fully metabolised)
        val expectedCPeak = DrinkModel("Beer", null, "#FFD700", 5.0f, 33.0f)
            .alcoholGrams() / (settings70kgMale.weight * 1000.0 * Sex.MALE.constant) * 100.0

        assertTrue(
            "BAC should be > 0 right at the moment C is drunk, got $bacAtC",
            bacAtC > 0.0
        )
        assertEquals(
            "BAC at the moment C is drunk should equal C's raw BAC peak (A fully metabolised)",
            expectedCPeak, bacAtC, 1e-9
        )
    }

    /**
     * Sanity-check the per-drink model: two beers drunk simultaneously give
     * exactly double the BAC of one beer (no elapsed time → no metabolism).
     */
    @Test
    fun `two beers at same time give double BAC of one beer`() {
        val series1 = DrinkRegistrationSeriesModel(listOf(beer(t0)))
        val series2 = DrinkRegistrationSeriesModel(listOf(beer(t0), beer(t0)))

        val bac1 = series1.estimateBacAtTime(t0, settings70kgMale)
        val bac2 = series2.estimateBacAtTime(t0, settings70kgMale)

        assertEquals("Two simultaneous beers should give double BAC", bac1 * 2, bac2, 1e-9)
    }

    // ── Full three-drink series compared to two-drink series ─────────────────

    /**
     * With three drinks A, B, C where B is at t+3h:
     * - At t+6h, A and B are both fully metabolised for a 70 kg male
     *   (each beer clears in ~1.83 h, so B clears by ~4.83 h).
     * - Therefore BAC(A+B+C) and BAC(A+C) are both equal to just C's residual at t+6h.
     *
     * To confirm B actually adds to the total, evaluate slightly earlier (t+4h)
     * when B still has some effect but A is long gone.
     */
    @Test
    fun `removing bridge drink B reduces BAC at time of C`() {
        val drinkA = beer(hoursAfterT0(0.0))
        val drinkB = beer(hoursAfterT0(3.0))
        val drinkC = beer(hoursAfterT0(6.0))

        val seriesABC = DrinkRegistrationSeriesModel(listOf(drinkA, drinkB, drinkC))
        val seriesAC  = DrinkRegistrationSeriesModel(listOf(drinkA, drinkC))

        // At t+6h both C's are equal; evaluate at t+4h where B (drunk at t+3h) still
        // contributes 0.0274% - 0.015*1 = 0.0124% while A is already 0.
        val evalTime = hoursAfterT0(4.0)
        val bacABC = seriesABC.estimateBacAtTime(evalTime, settings70kgMale)
        val bacAC  = seriesAC.estimateBacAtTime(evalTime, settings70kgMale)

        assertTrue(
            "BAC with A+B+C ($bacABC) should be strictly greater than BAC with A+C ($bacAC) " +
                    "when B is not yet fully metabolised",
            bacABC > bacAC
        )
    }

    // ── Metabolism is shared, not per drink ──────────────────────────────────

    private fun peakOf(reg: DrinkRegistrationModel) =
        reg.alcoholGrams() / (settings70kgMale.weight * 1000.0 * Sex.MALE.constant) * 100.0

    @Test
    fun `body clears 0_015 per hour in total, not per drink`() {
        val shots = List(4) { shot(t0) }
        val series = DrinkRegistrationSeriesModel(shots)

        val bac = series.estimateBacAtTime(hoursAfterT0(1.0), settings70kgMale)

        assertEquals(4 * peakOf(shots[0]) - 0.015, bac, 1e-9)
    }

    @Test
    fun `sober time accounts for stacked drinks`() {
        val shots = List(4) { shot(t0) }
        val series = DrinkRegistrationSeriesModel(shots)

        // 4 shots ≈ 0.106 % → ≈ 7.1 h, not the ≈ 1.8 h of a single shot
        val expectedHours = 4 * peakOf(shots[0]) / 0.015
        assertEquals(expectedHours, series.historicalDurationUntilSober(settings70kgMale), 1.0 / 60)
        assertEquals(4 * peakOf(shots[0]), series.peakBac(settings70kgMale), 1e-9)
    }

    @Test
    fun `current BAC and chart use the same model`() {
        val start = Instant.now().minusSeconds(3600)
        val series = DrinkRegistrationSeriesModel(listOf(beer(start), beer(start.plusSeconds(1800))))
        val now = Instant.now()
        assertEquals(series.estimateBacAtTime(now, settings70kgMale), series.estimateBac(settings70kgMale), 1e-3) // ≤ 1 min apart
    }

    // ── Adding a drink: append vs. start a new series ────────────────────────

    @Test
    fun `withDrink appends while still drinking`() {
        val active = DrinkRegistrationSeriesModel(listOf(beer(Instant.now().minusSeconds(600))))
        val next = DrinkSeriesState(active, emptyList()).withDrink(beer(Instant.now()), settings70kgMale)

        assertEquals(active.id, next.active.id)
        assertEquals(2, next.active.drinks.size)
        assertTrue(next.history.isEmpty())
    }

    @Test
    fun `withDrink moves a finished series to history once and starts a new one`() {
        val finished = DrinkRegistrationSeriesModel(listOf(beer(Instant.now().minusSeconds(10 * 3600))))
        val newDrink = beer(Instant.now())
        val next = DrinkSeriesState(finished, emptyList()).withDrink(newDrink, settings70kgMale)

        assertEquals(listOf(finished), next.history)
        assertEquals(listOf(newDrink), next.active.drinks)
        assertTrue(next.active.id != finished.id)
    }

    // ── Pacing ───────────────────────────────────────────────────────────────

    @Test
    fun `pacing minutes use fractional units and are 0 for non-alcoholic drinks`() {
        val settings = DrinkSettings(alcoholConsumptionRate = 60)
        val beer = DrinkModel("Beer", null, "#FFD700", 5.0f, 33.0f)   // ≈ 1.30 units
        val smallBeer = DrinkModel("Small", null, "#FFD700", 4.0f, 25.0f) // ≈ 0.79 units
        val water = DrinkModel("Water", null, "#FFFFFF", 0.0f, 33.0f)

        assertEquals(78L, settings.pacingMinutes(beer))
        assertEquals(47L, settings.pacingMinutes(smallBeer))
        assertEquals(0L, settings.pacingMinutes(water))
    }

    // ── Shot scenario: gap is guaranteed (< 2 h to metabolise a shot) ────────

    @Test
    fun `shot scenario - BAC never negative after removing bridge drink`() {
        // Shot takes ~1.77 h to metabolise; gap is 4 h → guaranteed zero in the gap
        val drinkA = shot(hoursAfterT0(0.0))
        val drinkC = shot(hoursAfterT0(4.0))
        val series = DrinkRegistrationSeriesModel(listOf(drinkA, drinkC))

        // Verify gap is 0
        val bacInGap = series.estimateBacAtTime(hoursAfterT0(2.0), settings70kgMale)
        assertEquals(0.0, bacInGap, 1e-9)

        // Verify no negative value appears anywhere in the 5-hour window
        (0..100).forEach { i ->
            val t = hoursAfterT0(i * 5.0 / 100)
            val bac = series.estimateBacAtTime(t, settings70kgMale)
            assertTrue("BAC must be >= 0 at every sample, got $bac at index $i", bac >= 0.0)
        }
    }
}

