package com.example.drinkingbuddy.shared.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.Text
import androidx.wear.tooling.preview.devices.WearDevices
import com.example.drinkingbuddy.shared.components.input.DisplayDrinkIcon
import com.example.drinkingbuddy.shared.components.input.parseIconColor
import com.example.drinkingbuddy.shared.models.DrinkModel
import java.math.RoundingMode

@Composable
fun SimpleDrinkChip(
    drink: DrinkModel,
    onClick: (drink: DrinkModel) -> Unit = {}
) {
    val units = drink.alcoholUnits().toBigDecimal().setScale(1, RoundingMode.HALF_UP)
    val volume = drink.volumeCl.toBigDecimal().setScale(0, RoundingMode.HALF_UP)
    Button(
        modifier = Modifier.fillMaxWidth(),
        onClick = { onClick(drink) },
        label = { Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text(drink.name)
                Text("${volume}cl")
            } },
            secondaryLabel = { Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text("$units Units")
                Text("${drink.alcoholPercentage}%")
            } },
            icon = { DisplayDrinkIcon(drink.icon, tint = parseIconColor(drink.iconColor) ?: Color.White) },
        )
    }

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun PreviewSimpleDrinkChip() {
    val drink = DrinkModel("Beer", "drink001", "#FFD700", 5.0f, 33.0f)
    ScreenWrapper {
        item { SimpleDrinkChip(drink = drink) }
    }
}