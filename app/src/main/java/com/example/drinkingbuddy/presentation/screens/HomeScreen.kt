package com.example.drinkingbuddy.presentation.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Text
import androidx.wear.tooling.preview.devices.WearDevices
import com.example.drinkingbuddy.shared.components.ScreenWrapper

/**
 * Home screen using a [ScreenWrapper] (TransformingLazyColumn) so the layout follows
 * the standard Wear OS navigation pattern:
 * - "Log Drink" is the first, full-width, high-emphasis primary button — immediately visible.
 * - Secondary actions (My Drinks, History, Settings) are tonal buttons the user scrolls to.
 */
@Composable
fun HomeScreen(
    onLogDrink: () -> Unit,
    onMyDrinks: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
) {
    ScreenWrapper(title = "Drinking Buddy") {
        item {
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onLogDrink,
                label = { Text("Log Drink") }
            )
        }
        item {
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onMyDrinks,
                colors = ButtonDefaults.filledTonalButtonColors(),
                label = { Text("My Drinks") }
            )
        }
        item {
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onHistory,
                colors = ButtonDefaults.filledTonalButtonColors(),
                label = { Text("History") }
            )
        }
        item {
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onSettings,
                colors = ButtonDefaults.filledTonalButtonColors(),
                label = { Text("Settings") }
            )
        }
    }
}

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun PreviewHomeScreen() {
    HomeScreen(
        onLogDrink = {},
        onMyDrinks = {},
        onHistory = {},
        onSettings = {}
    )
}

