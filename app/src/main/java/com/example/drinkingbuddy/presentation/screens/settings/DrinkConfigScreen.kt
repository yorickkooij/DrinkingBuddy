package com.example.drinkingbuddy.presentation.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.wear.compose.material3.MaterialTheme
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

            // Row 2: icon + colour grouped visually
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surfaceContainerHigh,
                            RoundedCornerShape(28.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    NumericInputChip<Float>(
                        modifier = Modifier.weight(1f),
                        label = "Volume",
                        value = drinkState?.volumeCl,
                        display = { it?.let { cl -> (cl * 10f).toInt().toString() } ?: "" },
                        convert = { it.toFloatOrNull()?.let { ml -> ml / 10f } },
                        secondaryLabel = "ml",
                        textAlign = TextAlign.Center,
                        allowDecimal = false,
                        onChange = {
                            saveDrink((drinkState!!).copy(volumeCl = it ?: 0f))
                        })
                    NumericInputChip<Float>(
                        modifier = Modifier.weight(1f),
                        label = "Alcohol",
                        value = drinkState?.alcoholPercentage,
                        convert = { it.toFloatOrNull() },
                        display = { it?.toString() ?: "" },
                        secondaryLabel = "%",
                        textAlign = TextAlign.Center,
                        allowDecimal = true,
                        onChange = {
                            saveDrink((drinkState!!).copy(alcoholPercentage = it ?: 0f))
                        })
                }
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