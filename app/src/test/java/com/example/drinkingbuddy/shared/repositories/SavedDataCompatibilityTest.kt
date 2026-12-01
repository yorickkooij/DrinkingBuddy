package com.example.drinkingbuddy.shared.repositories

import com.example.drinkingbuddy.shared.models.Sex
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

/**
 * Data as it is stored on the watch today. If a model change makes these fail,
 * an app update would fail to load (and so lose) a user's settings or history.
 * Never edit these samples to make a test pass: fix the model or add a migration.
 */
class SavedDataCompatibilityTest {

    // Includes requireNonAlcoholicDrink, a field that was removed: old data must still load.
    private val savedSettings = """
        {"weight":82,"sex":"MALE","alcoholConsumptionRate":45,
         "drinks":[{"name":"Beer","icon":"drink001","iconColor":"#FFD700","alcoholPercentage":5.0,"volumeCl":33.0,"id":"Beer"},
                   {"name":"Own wine","icon":null,"iconColor":"#800080","alcoholPercentage":12.5,"volumeCl":15.0,"id":"7f3c1e2a-0000-4000-8000-000000000001"}],
         "requireNonAlcoholicDrink":false,
         "tileSlotDrinkIds":["Beer"]}
    """.trimIndent()

    private val beerJson =
        """{"name":"Beer","icon":"drink001","iconColor":"#FFD700","alcoholPercentage":5.0,"volumeCl":33.0,"id":"Beer"}"""

    private val savedActiveSeries =
        """{"drinks":[{"drink":$beerJson,"time":"2026-11-28T21:15:00Z","id":"reg-2"}],"id":"series-2"}"""

    private val savedHistory =
        """[{"drinks":[{"drink":$beerJson,"time":"2026-11-20T20:00:00Z","id":"reg-1"}],"id":"series-1"}]"""

    @Test
    fun `saved settings still load`() {
        val settings = decodeSettings(savedSettings)

        assertEquals(82, settings.weight)
        assertEquals(Sex.MALE, settings.sex)
        assertEquals(45, settings.alcoholConsumptionRate)
        assertEquals(listOf("Beer", "7f3c1e2a-0000-4000-8000-000000000001"), settings.drinks.map { it.id })
        assertEquals(null, settings.drinks[1].icon)
        assertEquals(listOf("Beer"), settings.tileSlotDrinkIds)
    }

    @Test
    fun `saved series and history still load`() {
        val state = decodeSeriesState(savedActiveSeries, savedHistory)

        assertEquals("series-2", state.active.id)
        assertEquals(Instant.parse("2026-11-28T21:15:00Z"), state.active.drinks.single().time)
        assertEquals("Beer", state.active.drinks.single().drink.name)
        assertEquals(listOf("series-1"), state.history.map { it.id })
    }

    @Test
    fun `first run without stored data gives defaults`() {
        assertEquals(60, decodeSettings(null).weight)
        val state = decodeSeriesState(null, "")
        assertEquals(0, state.active.drinks.size)
        assertEquals(0, state.history.size)
    }
}
