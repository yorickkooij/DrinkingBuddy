package com.example.drinkingbuddy.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextAlign
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.Text
import com.example.drinkingbuddy.shared.components.DrinkChip
import com.example.drinkingbuddy.shared.models.DrinkModel
import com.example.drinkingbuddy.shared.models.DrinkSettings
import com.example.drinkingbuddy.shared.repositories.IDrinkSettingsRepository
import com.example.drinkingbuddy.R
import kotlinx.coroutines.launch

@Composable
fun DrinkListScreen(
    settings: IDrinkSettingsRepository,
    onEdit: (DrinkModel) -> Unit,
    onAssign: (DrinkModel) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var drinkSettings by remember { mutableStateOf<DrinkSettings?>(null) }
    var oldList by remember { mutableStateOf<List<DrinkModel>>(emptyList()) }
    LaunchedEffect(Unit) {
        drinkSettings = settings.loadSettings()
    }

    drinkSettings?.let { drinkSettings ->
        drinkSettings.drinks.forEach {
            drink -> DrinkChip(
                drink = drink,
                editAction = { onEdit(drink) },
                assignToTileSlot = { onAssign(drink) },
                deleteAction = {
                    oldList = drinkSettings.drinks
                    scope.launch { settings.deleteDrink(drink.id) } },
                cancelDeleteAction = { scope.launch {
                    settings.saveSettings(drinkSettings.copy(drinks = oldList + drink))
                } }
            )
        }
    }

    Button(
        onClick = {
            onEdit(DrinkModel(name = "New drink", alcoholPercentage = 5f, volumeCl = 33f, icon = R.drawable.drink001, iconColor = "#FFF"))
        }
    ) { Text("Add Drink", textAlign = TextAlign.Center) }
}