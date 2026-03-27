package com.example.drinkingbuddy.presentation.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.Text
import com.example.drinkingbuddy.shared.components.SimpleDrinkChip
import com.example.drinkingbuddy.shared.models.DrinkModel
import androidx.compose.ui.Modifier

@Composable
fun DrinkRegisterScreen(
    onRegister: (DrinkModel) -> Unit = {},
    viewModel: DrinkListViewModel = hiltViewModel(),
    navController: NavController? = null
) {
    val drinkSettings by viewModel.drinkSettings.collectAsState()

    Column {
        if (navController != null) {
            Chip(
                onClick = { navController.navigate("add_drink") },
                label = { Text("Add Custom Drink") },
                modifier = Modifier.fillMaxWidth()
            )
        }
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
}