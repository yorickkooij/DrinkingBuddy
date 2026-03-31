package com.example.drinkingbuddy.presentation.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.Text
import com.example.drinkingbuddy.shared.components.SimpleDrinkChip
import com.example.drinkingbuddy.shared.components.ScreenWrapper
import com.example.drinkingbuddy.shared.models.DrinkModel
import androidx.compose.ui.Modifier

@Composable
fun DrinkRegisterScreen(
    onRegister: (DrinkModel) -> Unit = {},
    navController: NavController? = null,
    viewModel: DrinkListViewModel = hiltViewModel(),
) {
    val drinkSettings by viewModel.drinkSettings.collectAsState()

    // Refresh when returning from other screens
    LaunchedEffect(Unit) {
        viewModel.refreshSettings()
    }

    ScreenWrapper(title = "Register Drink") {
        item {
            Button(
                onClick = { navController?.navigate("quick_add_drink") },
                label = { Text("Add Custom Drink") },
                modifier = Modifier.fillMaxWidth()
            )
        }
        drinkSettings?.let { settings ->
            items(settings.drinks.size) { index ->
                val drink = settings.drinks[index]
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