package com.example.drinkingbuddy.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.drinkingbuddy.shared.components.DisplayDrinkRegistrationSeries

@Composable
fun DrinkSeriesScreen(
    drinkSeriesID: String,
    viewModel: DrinkSeriesScreenViewModel = hiltViewModel()
) {
    LaunchedEffect(drinkSeriesID) {
        viewModel.loadDrinkSeries(drinkSeriesID)
    }
    val drinkSession by viewModel.drinkSession.collectAsState()
    drinkSession?.let {
        DisplayDrinkRegistrationSeries(it)
    }
}