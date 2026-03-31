package com.example.drinkingbuddy.presentation.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.drinkingbuddy.shared.components.ScreenWrapper
import com.example.drinkingbuddy.shared.components.input.SexSelectorChipRow
import com.example.drinkingbuddy.shared.components.input.TextualInputChip

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val currentSettings by viewModel.currentSettings.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadSettings()
    }

    ScreenWrapper(title = "Settings") {
        currentSettings?.let { settings ->
            item {
                SexSelectorChipRow(selectedSex = settings.sex, onSexSelected = {
                    viewModel.saveSettings(settings.copy(sex = it))
                })
            }

            item {
                TextualInputChip<Int>(
                    label = "Weight (kg)",
                    value = settings.weight,
                    convert = { it.toIntOrNull() }, display = { it?.toString() ?: "" },
                    onChange = {
                        viewModel.saveSettings(settings.copy(weight = it ?: 0))
                    })
            }

            item {
                TextualInputChip<Int>(
                    label = "Drinking Rate (min/unit)",
                    value = settings.alcoholConsumptionRate,
                    convert = { it.toIntOrNull() }, display = { it?.toString() ?: "" },
                    onChange = {
                        viewModel.saveSettings(settings.copy(alcoholConsumptionRate = it ?: 0))
                    })
            }
        }
    }
}
