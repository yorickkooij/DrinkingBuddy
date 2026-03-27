package com.example.drinkingbuddy.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.Text
import com.example.drinkingbuddy.shared.components.ComplexDrinkChip
import com.example.drinkingbuddy.shared.models.DrinkModel
import com.example.drinkingbuddy.R

@Composable
fun DrinkListScreen(
    onEdit: (DrinkModel) -> Unit,
    onAssign: (DrinkModel) -> Unit,
    viewModel: DrinkListViewModel = hiltViewModel()
) {
    val drinkSettings by viewModel.drinkSettings.collectAsState()

    drinkSettings?.let { settings ->
        settings.drinks.forEach { drink ->
            ComplexDrinkChip(
                drink = drink,
                editAction = { onEdit(drink) },
                assignToTileSlot = { onAssign(drink) },
                deleteAction = { viewModel.deleteDrink(drink) },
                cancelDeleteAction = { viewModel.undoDelete(drink) }
            )
        }
    }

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
        }
    ) { Text("Add Drink", textAlign = TextAlign.Center) }
}