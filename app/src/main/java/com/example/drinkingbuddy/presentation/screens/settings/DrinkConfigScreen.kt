package com.example.drinkingbuddy.presentation.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.*
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.drinkingbuddy.shared.components.input.DrinkIconInputChip
import com.example.drinkingbuddy.shared.components.input.TextualInputChip
import com.example.drinkingbuddy.shared.models.DrinkModel
import com.example.drinkingbuddy.shared.models.DrinkSettings
import com.example.drinkingbuddy.shared.repositories.IDrinkSettingsRepository
import com.example.drinkingbuddy.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DrinkConfigScreen(
    navController: NavController,
    settings: IDrinkSettingsRepository,
    drinkId: String
) {
    var currentSettings by remember { mutableStateOf<DrinkSettings?>(null) }
    var drinkState by remember { mutableStateOf<DrinkModel?>(null) }

    val saveDrink = { drink: DrinkModel ->
        currentSettings?.let {
            val updatedDrinks = it.drinks.map { d -> if (d.id !== drink.id) d else drink }
            currentSettings = it.copy(drinks = updatedDrinks)
            CoroutineScope(Dispatchers.Main).launch {
                settings.saveSettings(currentSettings!!)
            }
        }
    }

    LaunchedEffect(Unit) {
        delay(200)
        currentSettings = settings.loadSettings()
        drinkState = currentSettings?.drinks?.find { drink -> drink.id == drinkId }
            ?: DrinkModel("New Drink", R.drawable.drink001, "#FFD700", 5.0f, 33.0f)
    }

    currentSettings?.let { settings ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TextualInputChip<String>(
                label = "Name",
                showLabel = false,
                value = drinkState?.name,
                display = { it?.toString() ?: "" },
                convert = { it },
                onChange = {
                    drinkState = drinkState?.copy(name = it ?: drinkState?.name ?: "")
                    saveDrink(drinkState!!)
                })
            DrinkIconInputChip(
                navController,
                value = drinkState?.icon,
                onChange = {
                    drinkState = drinkState?.copy(icon = it)
                    saveDrink(drinkState!!)
                })
        }

        TextualInputChip<Float>(
            label = "Volume (cl)",
            value = drinkState?.volumeCl,
            convert = { it.toFloatOrNull() },
            display = { it?.toString() ?: "" },
            onChange = {
                drinkState = drinkState?.copy(volumeCl = it ?: 0f)
                saveDrink(drinkState!!)
            })

        TextualInputChip<Float>(
            label = "Alcohol (%)",
            value = drinkState?.alcoholPercentage,
            convert = { it.toFloatOrNull() },
            display = { it?.toString() ?: "" },
            onChange = {
                drinkState = drinkState?.copy(alcoholPercentage = it ?: 0f)
                saveDrink(drinkState!!)
            })
    }
}

//@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
//@Composable
//fun PreviewDrinkConfigScreen() {
//    val drinkRepo = FakeDrinkSettingsRepository()
//    var currentSettings by remember { mutableStateOf<DrinkSettings?>(null) }
//    LaunchedEffect(Unit) {
//        currentSettings = drinkRepo.loadSettings()
//    }
//    currentSettings?.let {
//        var drinkState = it.drinks.first()
//        PageWrapper(title = "Drink Config", onBack = {}) {
//            DrinkConfigScreen(FakeDrinkSettingsRepository(), drinkState.id)
//        }
//    }
//}