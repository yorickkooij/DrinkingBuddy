package com.example.drinkingbuddy.presentation.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.drinkingbuddy.shared.components.input.NumericInputChip
import com.example.drinkingbuddy.shared.components.input.SexSelectorChipRow

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val currentSettings by viewModel.currentSettings.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadSettings()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        currentSettings?.let { settings ->
            SexSelectorChipRow(selectedSex = settings.sex, onSexSelected = {
                viewModel.saveSettings(settings.copy(sex = it))
            })

            Spacer(modifier = Modifier.height(3.dp))

            NumericInputChip<Int>(
                label = "Weight",
                value = settings.weight,
                convert = { it.toIntOrNull() },
                display = { it?.toString() ?: "" },
                secondaryLabel = "kg",
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                allowDecimal = false,
                onChange = {
                    viewModel.saveSettings(settings.copy(weight = it ?: 0))
                })

            Spacer(modifier = Modifier.height(3.dp))

            NumericInputChip<Int>(
                label = "Drinking Rate",
                value = settings.alcoholConsumptionRate,
                convert = { it.toIntOrNull() },
                display = { it?.toString() ?: "" },
                secondaryLabel = "min/unit",
                allowDecimal = false,
                onChange = {
                    viewModel.saveSettings(settings.copy(alcoholConsumptionRate = it ?: 0))
                })
        }
    }
}
