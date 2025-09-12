package com.example.drinkingbuddy.presentation.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.tooling.preview.devices.WearDevices
import com.example.drinkingbuddy.shared.components.PageWrapper
import com.example.drinkingbuddy.shared.components.input.SexSelectorChipRow
import com.example.drinkingbuddy.shared.components.input.TextualInputChip
import com.example.drinkingbuddy.shared.models.DrinkSettings
import com.example.drinkingbuddy.shared.repositories.FakeDrinkSettingsRepository
import com.example.drinkingbuddy.shared.repositories.IDrinkSettingsRepository
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    drinkSettingsRepository: IDrinkSettingsRepository
) {
    var currentSettings by remember { mutableStateOf<DrinkSettings?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        currentSettings = drinkSettingsRepository.loadSettings()
    }

    currentSettings?.let { settings ->
        SexSelectorChipRow(selectedSex = settings.sex, onSexSelected = {
            currentSettings = settings.copy(sex = it)
            scope.launch { drinkSettingsRepository.saveSettings(currentSettings!!) }

        })

        TextualInputChip<Int>(
            label = "Weight (kg)",
            value = settings.weight,
            convert = { it.toIntOrNull() }, display = { it?.toString() ?: "" },
            onChange = {
                currentSettings = settings.copy(weight = it ?: 0)
                scope.launch { drinkSettingsRepository.saveSettings(currentSettings!!) }
            })

        TextualInputChip<Int>(
            label = "Drinking Rate (min/unit)",
            value = settings.alcoholConsumptionRate,
            convert = { it.toIntOrNull() }, display = { it?.toString() ?: "" },
            onChange = {
                currentSettings = settings.copy(
                    alcoholConsumptionRate = if (it != null && it > 0) it else 0)
                scope.launch { drinkSettingsRepository.saveSettings(currentSettings!!) }
            })
    }
}

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun DefaultPreview() {
    PageWrapper(title = "Settings", onBack = { }) {
        SettingsScreen(FakeDrinkSettingsRepository())
    }
}