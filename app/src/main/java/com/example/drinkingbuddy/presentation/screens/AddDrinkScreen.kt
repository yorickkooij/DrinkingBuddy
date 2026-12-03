package com.example.drinkingbuddy.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.Text
import com.example.drinkingbuddy.shared.components.ScreenWrapper
import com.example.drinkingbuddy.shared.components.isSmallScreen
import com.example.drinkingbuddy.shared.components.input.NumericInputChip
import com.example.drinkingbuddy.shared.models.DrinkModel

@Composable
fun QuickAddDrinkScreen(
    onAdd: () -> Unit = {},
    viewModel: QuickAddViewModel = hiltViewModel()
) {
    var percentage by remember { mutableFloatStateOf(5f) }
    var volumeMl by remember { mutableIntStateOf(330) }

    ScreenWrapper(title = "Quick Add") {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                NumericInputChip<Float>(
                    modifier = Modifier.weight(1f),
                    label = "Alcohol",
                    value = percentage,
                    convert = { it.toFloatOrNull() },
                    display = { it?.toString() ?: "" },
                    secondaryLabel = "%",
                    textAlign = TextAlign.Center,
                    allowDecimal = true,
                    onChange = { percentage = it ?: percentage }
                )
                NumericInputChip<Int>(
                    modifier = Modifier.weight(1f),
                    label = "Volume",
                    value = volumeMl,
                    convert = { it.toIntOrNull() },
                    display = { it?.toString() ?: "" },
                    secondaryLabel = "ml",
                    textAlign = TextAlign.Center,
                    allowDecimal = false,
                    onChange = { volumeMl = it ?: volumeMl }
                )
            }
        }
        item {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Button(
                        onClick = {
                            viewModel.registerDrink(
                                DrinkModel(
                                    name = "Custom Drink",
                                    icon = null,
                                    iconColor = "#CCCCCC",
                                    alcoholPercentage = percentage,
                                    volumeCl = volumeMl / 10f
                                ),
                                onSuccess = onAdd
                            )
                        },
                    modifier = Modifier.fillMaxWidth(0.7f), // room for the icon without wrapping the label
                    // No "+" on small screens: it doesn't fit next to the label.
                    icon = if (isSmallScreen()) null else ({ Icon(Icons.Default.Add, contentDescription = null) }),
                    label = { Text("Add Drink", maxLines = 1) }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewAddDrinkScreen() {
    QuickAddDrinkScreen(onAdd = {})
}
