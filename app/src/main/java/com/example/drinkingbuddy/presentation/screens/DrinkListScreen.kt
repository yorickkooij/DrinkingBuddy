package com.example.drinkingbuddy.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.Text
import com.example.drinkingbuddy.shared.components.ComplexDrinkChip
import com.example.drinkingbuddy.shared.components.ScreenWrapper
import com.example.drinkingbuddy.shared.models.DrinkModel
import com.example.drinkingbuddy.R

@Composable
fun DrinkListScreen(
    onEdit: (DrinkModel) -> Unit,
    onAssign: (DrinkModel) -> Unit,
    viewModel: DrinkListViewModel = hiltViewModel()
) {
    val drinkSettings by viewModel.drinkSettings.collectAsState()

    // Refresh when returning from other screens (e.g. after editing a drink)
    LaunchedEffect(Unit) {
        viewModel.refreshSettings()
    }

    ScreenWrapper(title = "Drink List") {
        drinkSettings?.let { settings ->
            items(settings.drinks.size) { index ->
                val drink = settings.drinks[index]
                ComplexDrinkChip(
                    drink = drink,
                    editAction = { onEdit(drink) },
                    assignToTileSlot = { onAssign(drink) },
                    deleteAction = { viewModel.deleteDrink(drink) },
                    cancelDeleteAction = { viewModel.undoDelete(drink) }
                )
            }
        }

        item {
            Button(
                onClick = {
                    onEdit(
                        DrinkModel(
                            name = "New drink",
                            alcoholPercentage = 5f,
                            volumeCl = 33f,
                            icon = R.drawable.drink001,
                            iconColor = "#FFF"
                        )
                    )
                },
                label = { Text("Add Drink", textAlign = TextAlign.Center) }
            )
        }
    }
}