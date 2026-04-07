package com.example.drinkingbuddy.presentation.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.drinkingbuddy.shared.components.ScreenWrapper
import com.example.drinkingbuddy.shared.components.input.DrinkColorInputChip
import com.example.drinkingbuddy.shared.components.input.DrinkIconInputChip
import com.example.drinkingbuddy.shared.components.input.NumericInputChip
import com.example.drinkingbuddy.shared.components.input.TextualInputChip
import com.example.drinkingbuddy.shared.models.DrinkModel

@Composable
fun DrinkConfigScreen(
    navController: NavController,
    drinkId: String,
    viewModel: DrinkConfigViewModel = hiltViewModel()
) {
    val currentSettings by viewModel.currentSettings.collectAsState()
    val drinkState by viewModel.drinkState.collectAsState()

    LaunchedEffect(drinkId) {
        viewModel.loadDrink(drinkId)
    }

    val saveDrink: (DrinkModel) -> Unit = { viewModel.saveDrink(it) }

    ScreenWrapper(title = "Edit Drink") {
        currentSettings?.let { settings ->
            // Row 1: name
            item {
                TextualInputChip<String>(
                    label = "Name",
                    showLabel = false,
                    value = drinkState?.name,
                    display = { it ?: "" },
                    convert = { it },
                    onChange = {
                        saveDrink((drinkState!!).copy(name = it ?: drinkState?.name ?: ""))
                    })
            }

            // Row 2: icon + colour (visual properties together)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    DrinkIconInputChip(
                        navController,
                        value = drinkState?.icon,
                        iconColor = drinkState?.iconColor,
                        onChange = {
                            saveDrink((drinkState!!).copy(icon = it))
                        })
                    DrinkColorInputChip(
                        navController,
                        value = drinkState?.iconColor,
                        onChange = {
                            saveDrink((drinkState!!).copy(iconColor = it))
                        })
                }
            }

            item {
                NumericInputChip<Float>(
                    label = "Volume",
                    value = drinkState?.volumeCl,
                    display = { it?.let { cl -> (cl * 10f).toInt().toString() } ?: "" },
                    convert = { it.toFloatOrNull()?.let { ml -> ml / 10f } },
                    secondaryLabel = "ml",
                    allowDecimal = false,
                    onChange = {
                        saveDrink((drinkState!!).copy(volumeCl = it ?: 0f))
                    })
            }

            item {
                NumericInputChip<Float>(
                    label = "Alcohol",
                    value = drinkState?.alcoholPercentage,
                    convert = { it.toFloatOrNull() },
                    display = { it?.toString() ?: "" },
                    secondaryLabel = "%",
                    allowDecimal = true,
                    onChange = {
                        saveDrink((drinkState!!).copy(alcoholPercentage = it ?: 0f))
                    })
            }
        }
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