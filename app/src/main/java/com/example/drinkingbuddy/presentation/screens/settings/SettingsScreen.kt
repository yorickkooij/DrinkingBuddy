package com.example.drinkingbuddy.presentation.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import com.example.drinkingbuddy.shared.components.IndicatorZoneWidth
import com.example.drinkingbuddy.shared.components.NeighbourIndicators
import com.example.drinkingbuddy.shared.components.input.NumericInputChip
import com.example.drinkingbuddy.shared.components.input.SexSelectorChipRow

/** Fits on one screen, no scrolling: title, sex selector, then weight and pacing side by side. */
/** Gap between the sex selector and the Weight/Pacing buttons, centred on the screen's midline. */
private val MidlineGap = 6.dp

@Composable
fun SettingsScreen(
    rightNeighbourIcon: (@Composable () -> Unit)? = null,
    onRightNeighbourTap: (() -> Unit)? = null,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val currentSettings by viewModel.currentSettings.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadSettings()
    }

    // Rows stay inside the round display and clear of the edge indicator, kept symmetric.
    val sidePadding = maxOf((LocalConfiguration.current.screenWidthDp * 0.1f).dp, IndicatorZoneWidth)
    // Little side padding: centred labels like "Weight" need the width more than the rounded corners do.
    val buttonPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)

    ScreenScaffold {
        Box(Modifier.fillMaxSize()) {
            // Same height as the Drink List title (15% of the screen from the top).
            Text(
                "Settings",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = (LocalConfiguration.current.screenHeightDp * 0.15f).dp),
            )
            // Two equal halves: the selector sits on the screen's midline, the buttons hang below it,
            // so the gap between them is centred exactly on the middle of the screen.
            currentSettings?.let { settings ->
                Column(Modifier.fillMaxSize().padding(horizontal = sidePadding)) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(bottom = MidlineGap / 2),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        SexSelectorChipRow(
                            selectedSex = settings.sex,
                            onSexSelected = { sex -> viewModel.updateSettings { it.copy(sex = sex) } }
                        )
                    }
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(top = MidlineGap / 2),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        // IntrinsicSize.Min + fillMaxHeight: both buttons take the taller one's height.
                        Row(
                            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            NumericInputChip<Int>(
                                label = "Weight",
                                value = settings.weight,
                                convert = { it.toIntOrNull() },
                                secondaryLabel = "kg",
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                contentPadding = buttonPadding,
                                allowDecimal = false,
                                textAlign = TextAlign.Center,
                                onChange = { weight -> viewModel.updateSettings { it.copy(weight = weight ?: 0) } }
                            )
                            NumericInputChip<Int>(
                                label = "Pacing",
                                value = settings.alcoholConsumptionRate,
                                convert = { it.toIntOrNull() },
                                secondaryLabel = "min/unit",
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                contentPadding = buttonPadding,
                                allowDecimal = false,
                                textAlign = TextAlign.Center,
                                onChange = { rate -> viewModel.updateSettings { it.copy(alcoholConsumptionRate = rate ?: 0) } }
                            )
                        }
                    }
                }
            }
            NeighbourIndicators(
                leftIcon = null,
                rightIcon = rightNeighbourIcon,
                onRightTap = onRightNeighbourTap,
                modifier = Modifier.fillMaxWidth().align(Alignment.Center),
            )
        }
    }
}
