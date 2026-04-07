package com.example.drinkingbuddy.shared.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import com.example.drinkingbuddy.R
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.compose.foundation.ExperimentalWearFoundationApi
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.SwipeToReveal
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.rememberRevealState
import androidx.wear.tooling.preview.devices.WearDevices
import com.example.drinkingbuddy.shared.components.input.DisplayDrinkIcon
import com.example.drinkingbuddy.shared.components.input.parseIconColor
import com.example.drinkingbuddy.shared.models.DrinkModel
import java.math.RoundingMode

@OptIn(ExperimentalWearFoundationApi::class)
@Composable
fun ComplexDrinkChip(
    drink: DrinkModel,
    editAction: (drink: DrinkModel) -> Unit = {},
    assignToTileSlot: (drink: DrinkModel) -> Unit = {},
    deleteAction: (drink: DrinkModel) -> Unit = {},
    cancelDeleteAction: (drink: DrinkModel) -> Unit = {}
) {
    val revealState = rememberRevealState()
    val units = drink.alcoholUnits().toBigDecimal().setScale(1, RoundingMode.HALF_UP)
    val volume = drink.volumeCl.toBigDecimal().setScale(0, RoundingMode.HALF_UP)

    SwipeToReveal(
        revealState = revealState,
        onSwipePrimaryAction = { deleteAction(drink) },
        modifier = Modifier.fillMaxWidth()
            .semantics {
                customActions = listOf(
                        CustomAccessibilityAction("Delete") {
                            deleteAction(drink)
                            true
                        },
                        CustomAccessibilityAction("Edit") {
                            editAction(drink)
                            true
                        },
                        CustomAccessibilityAction("Assign to Tile Slot") {
                            assignToTileSlot(drink)
                            true
                        },
                )
            },

        primaryAction = {
            Text("🗑")
        },
        undoPrimaryAction = {
            Text("Undo")
        },
        secondaryAction = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { assignToTileSlot(drink) },
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Icon(painterResource(R.drawable.four_dots), contentDescription = "Assign to Tile Slot")
            }
        },
    ) {
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { editAction(drink) },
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
}

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun PreviewComplexDrinkChip() {
    val drink = DrinkModel("Beer", "drink001", "#FFD700", 5.0f, 33.0f)
    ScreenWrapper {
        item {
            ComplexDrinkChip(
            drink = drink,
            editAction = {},
            assignToTileSlot = {},
            deleteAction = {},
            cancelDeleteAction = {}
        )
        }
    }
}