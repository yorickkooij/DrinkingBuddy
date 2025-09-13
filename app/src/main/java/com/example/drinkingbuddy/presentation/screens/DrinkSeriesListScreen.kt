package com.example.drinkingbuddy.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.drinkingbuddy.shared.components.DisplayDrinkRegistrationSeriesList
import com.example.drinkingbuddy.shared.models.DrinkRegistrationSeriesModel

@Composable
fun DrinkSeriesListScreen(
    onDrinkSeriesSelected: (DrinkRegistrationSeriesModel) -> Unit,
    viewModel: DrinkSeriesListViewModel = hiltViewModel()
) {
    val allDrinkSeries by viewModel.allDrinkSeries.collectAsState()
    if (allDrinkSeries.isNotEmpty()) {
        DisplayDrinkRegistrationSeriesList(allDrinkSeries, onClick = { onDrinkSeriesSelected(it) })
    }
}