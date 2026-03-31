package com.example.drinkingbuddy.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import com.example.drinkingbuddy.shared.components.DrinkRegistrationChip
import com.example.drinkingbuddy.shared.components.DrinkRegistrationSeriesSummary
import com.example.drinkingbuddy.shared.components.ScreenWrapper

@Composable
fun DrinkSeriesScreen(
    drinkSeriesID: String,
    viewModel: DrinkSeriesScreenViewModel = hiltViewModel()
) {
    LaunchedEffect(drinkSeriesID) {
        viewModel.loadDrinkSeries(drinkSeriesID)
    }
    val drinkSession by viewModel.drinkSession.collectAsState()

    ScreenWrapper(title = "Drinking Event") {
        drinkSession?.let { session ->
            item { DrinkRegistrationSeriesSummary(session) }
            item { ListHeader { Text("Drinks") } }
            items(session.series.drinks.size) { index ->
                DrinkRegistrationChip(session.series.drinks[index])
            }
        }
    }
}