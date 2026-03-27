package com.example.drinkingbuddy.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.drinkingbuddy.shared.components.SimpleDrinkChip
import com.example.drinkingbuddy.shared.models.DrinkModel

@Composable
fun DrinkRegisterScreen(
    onRegister: (DrinkModel) -> Unit = {},
    viewModel: DrinkListViewModel = hiltViewModel()
) {
    val drinkSettings by viewModel.drinkSettings.collectAsState()

    drinkSettings?.let { settings ->
        settings.drinks.forEach { drink ->
            SimpleDrinkChip(
                drink = drink,
                onClick = {
                    viewModel.registerDrink(drink)
                    onRegister(drink)
                }
            )
        }
    }
}