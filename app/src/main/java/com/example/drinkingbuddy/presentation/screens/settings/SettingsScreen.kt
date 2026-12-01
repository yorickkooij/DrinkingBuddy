package com.example.drinkingbuddy.presentation.screens.settings

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import com.example.drinkingbuddy.shared.components.PagerPage
import com.example.drinkingbuddy.shared.components.input.NumericInputChip
import com.example.drinkingbuddy.shared.components.input.SexSelectorChipRow

@Composable
fun SettingsScreen(
    leftNeighbourIcon: (@Composable () -> Unit)? = null,
    rightNeighbourIcon: (@Composable () -> Unit)? = null,
    onLeftNeighbourTap: (() -> Unit)? = null,
    onRightNeighbourTap: (() -> Unit)? = null,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val currentSettings by viewModel.currentSettings.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadSettings()
    }

    PagerPage(
        bannerIcon = {
            Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings")
        },
        leftNeighbourIcon = leftNeighbourIcon,
        rightNeighbourIcon = rightNeighbourIcon,
        onLeftNeighbourTap = onLeftNeighbourTap,
        onRightNeighbourTap = onRightNeighbourTap,
        header = {
            Text(
                text = "Drinking\nBuddy",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
        },
    ) {
        currentSettings?.let { settings ->
            item {
                SexSelectorChipRow(
                    selectedSex = settings.sex,
                    onSexSelected = { sex -> viewModel.updateSettings { it.copy(sex = sex) } }
                )
            }
            item {
                NumericInputChip<Int>(
                    label = "Weight",
                    value = settings.weight,
                    convert = { it.toIntOrNull() },
                    display = { it?.toString() ?: "" },
                    secondaryLabel = "kg",
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                    allowDecimal = false,
                    onChange = { weight -> viewModel.updateSettings { it.copy(weight = weight ?: 0) } }
                )
            }
            item {
                NumericInputChip<Int>(
                    label = "Pacing",
                    value = settings.alcoholConsumptionRate,
                    convert = { it.toIntOrNull() },
                    display = { it?.toString() ?: "" },
                    secondaryLabel = "min / unit",
                    allowDecimal = false,
                    onChange = { rate -> viewModel.updateSettings { it.copy(alcoholConsumptionRate = rate ?: 0) } }
                )
            }
        }
    }
}
