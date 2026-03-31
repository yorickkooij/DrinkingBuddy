package com.example.drinkingbuddy.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.Stepper
import androidx.wear.compose.material3.Text
import com.example.drinkingbuddy.shared.components.ScreenWrapper
import com.example.drinkingbuddy.shared.models.DrinkModel

@Composable
fun QuickAddDrinkScreen(
    onAdd: (DrinkModel) -> Unit
) {
    val percentageSteps = listOf(3f, 5f, 6.5f, 8f, 10f, 12f, 15f, 20f, 25f, 30f, 40f, 50f, 60f, 70f, 80f, 85f)
    val volumeSteps = listOf(35, 50, 75, 100, 200, 250, 330, 500, 750, 1000)
    var percentageIndex by remember { mutableStateOf(1) } // default to 5%
    var volumeIndex by remember { mutableStateOf(6) } // default to 330ml

    ScreenWrapper(title = "Quick Add Drink") {
        item {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Alcohol Percentage")
                Stepper(
                    value = percentageIndex,
                    onValueChange = { percentageIndex = it },
                    valueProgression = 0 until percentageSteps.size,
                    increaseIcon = { Text("+") },
                    decreaseIcon = { Text("-") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "${percentageSteps[percentageIndex]}%")
                }
                Text(text = "Volume")
                Stepper(
                    value = volumeIndex,
                    onValueChange = { volumeIndex = it },
                    valueProgression = 0 until volumeSteps.size,
                    increaseIcon = { Text("+") },
                    decreaseIcon = { Text("-") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "${volumeSteps[volumeIndex]} ml")
                }
                Button(
                    onClick = {
                        val drink = DrinkModel(
                            name = "Custom",
                            icon = null,
                            iconColor = "#CCCCCC",
                            alcoholPercentage = percentageSteps[percentageIndex],
                            volumeCl = volumeSteps[volumeIndex] / 10f
                        )
                        onAdd(drink)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Add Drink") }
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
