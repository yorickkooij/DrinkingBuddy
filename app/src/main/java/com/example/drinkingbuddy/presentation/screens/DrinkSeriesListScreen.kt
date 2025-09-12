package com.example.drinkingbuddy.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import com.example.drinkingbuddy.shared.components.DisplayDrinkRegistrationSeriesList
import com.example.drinkingbuddy.shared.models.DrinkRegistrationSeriesModel
import com.example.drinkingbuddy.shared.services.DrinkService

@Composable
fun DrinkSeriesListScreen(
    drinkService: DrinkService,
    onDrinkSeriesSelected: (DrinkRegistrationSeriesModel) -> Unit,
) {
    var allDrinkSeries by remember { mutableStateOf<List<DrinkRegistrationSeriesModel>?>(null) }
    LaunchedEffect(Unit) {
        allDrinkSeries = drinkService.getDrinkSeriesHistory()
        val activeDrinkSeries = drinkService.getActiveDrinkSeries()
        if (activeDrinkSeries.drinks.isNotEmpty()) {
            allDrinkSeries = allDrinkSeries?.plus(activeDrinkSeries)
        }
    }
    allDrinkSeries?.let { allDrinkSeries ->
        DisplayDrinkRegistrationSeriesList(allDrinkSeries.reversed(), onClick = { onDrinkSeriesSelected(it) })
    }
}