package com.example.drinkingbuddy.presentation.screens.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class AssignSlotTest {

    @Test
    fun `new drink on a taken slot replaces it`() {
        assertEquals(listOf("vodka", "wine"), assignSlot(listOf("beer", "wine"), "vodka", 0))
    }

    @Test
    fun `drink already on the tile swaps with the picked slot`() {
        assertEquals(listOf("wine", "beer"), assignSlot(listOf("beer", "wine"), "beer", 1))
    }

    @Test
    fun `empty slot appends a new drink`() {
        assertEquals(listOf("beer", "wine", "vodka"), assignSlot(listOf("beer", "wine"), "vodka", 2))
    }

    @Test
    fun `empty slot moves a drink already on the tile to the end`() {
        // This case used to crash with IndexOutOfBoundsException.
        assertEquals(listOf("wine", "beer"), assignSlot(listOf("beer", "wine"), "beer", 2))
    }
}
