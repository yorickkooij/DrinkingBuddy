package com.example.drinkingbuddy.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.drinkingbuddy.shared.components.DrinkRegistrationSeriesSummary
import com.example.drinkingbuddy.shared.components.ScreenWrapper
import com.example.drinkingbuddy.shared.models.DrinkSession

@Composable
fun DrinkSeriesListScreen(
    onDrinkSeriesSelected: (DrinkSession) -> Unit,
    viewModel: DrinkSeriesListViewModel = hiltViewModel()
) {
    val allDrinkSessions by viewModel.allDrinkSessions.collectAsState()

    ScreenWrapper(title = "Drinking Events") {
        if (allDrinkSessions.isNotEmpty()) {
            items(allDrinkSessions.size) { index ->
                val session = allDrinkSessions[index]
                DrinkRegistrationSeriesSummary(session, onClick = { onDrinkSeriesSelected(it) })
            }
        }
    }
}