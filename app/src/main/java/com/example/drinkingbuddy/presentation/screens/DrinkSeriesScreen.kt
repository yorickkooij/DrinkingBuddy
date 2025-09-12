package com.example.drinkingbuddy.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.drinkingbuddy.shared.components.DisplayDrinkRegistrationSeries

import com.example.drinkingbuddy.shared.models.DrinkRegistrationSeriesModel
import com.example.drinkingbuddy.shared.services.DrinkService

@Composable
fun DrinkSeriesScreen(
    drinkService: DrinkService,
    drinkSeriesID: String,
) {
    var drinkSeries by remember { mutableStateOf<DrinkRegistrationSeriesModel?>(null) }
    LaunchedEffect(Unit) {
        var allDrinkSeries = drinkService.getDrinkSeriesHistory()
        val activeDrinkSeries = drinkService.getActiveDrinkSeries()
        if (activeDrinkSeries.drinks.isNotEmpty()) {
            allDrinkSeries = allDrinkSeries.plus(activeDrinkSeries)
        }
        drinkSeries = allDrinkSeries.find { it.id == drinkSeriesID }
    }
    drinkSeries?.let { drinkSeries ->
        DisplayDrinkRegistrationSeries(drinkSeries)
    }
}