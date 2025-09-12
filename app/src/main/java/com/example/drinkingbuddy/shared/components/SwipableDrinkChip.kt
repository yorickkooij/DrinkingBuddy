package com.example.drinkingbuddy.shared.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import com.example.drinkingbuddy.R
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.compose.foundation.ExperimentalWearFoundationApi
import androidx.wear.compose.foundation.RevealValue
import androidx.wear.compose.foundation.edgeSwipeToDismiss
import androidx.wear.compose.foundation.rememberRevealState
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.ExperimentalWearMaterialApi
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.SwipeToRevealChip
import androidx.wear.compose.material.SwipeToRevealDefaults
import androidx.wear.compose.material.SwipeToRevealPrimaryAction
import androidx.wear.compose.material.SwipeToRevealSecondaryAction
import androidx.wear.compose.material.SwipeToRevealUndoAction
import androidx.wear.compose.material.Text
import androidx.wear.tooling.preview.devices.WearDevices
import com.example.drinkingbuddy.shared.components.input.DisplayDrinkIcon
import com.example.drinkingbuddy.shared.models.DrinkModel
import kotlinx.coroutines.launch
import java.math.RoundingMode

@OptIn(ExperimentalWearFoundationApi::class, ExperimentalWearMaterialApi::class)
@Composable
fun DrinkChip(
    drink: DrinkModel,
    editAction: (drink: DrinkModel) -> Unit = {},
    assignToTileSlot: (drink: DrinkModel) -> Unit = {},
    deleteAction: (drink: DrinkModel) -> Unit = {},
    cancelDeleteAction: (drink: DrinkModel) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val revealState = rememberRevealState()
    val units = drink.alcoholUnits().toBigDecimal().setScale(1, RoundingMode.HALF_UP)
    val volume = drink.volumeCl.toBigDecimal().setScale(0, RoundingMode.HALF_UP)

    SwipeToRevealChip(
        revealState = revealState,
        modifier = Modifier.fillMaxWidth()
            .semantics {
                // Use custom actions to make the primary and secondary actions accessible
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
            SwipeToRevealPrimaryAction(
                revealState = revealState,
                icon = { Icon(SwipeToRevealDefaults.Delete, "Delete") },
                label = { Text("Delete") },
                onClick = { deleteAction(drink) }
            )
        },
        undoPrimaryAction = {
            SwipeToRevealUndoAction(
                revealState = revealState,
                label = { Text("Undo") },
                onClick = { cancelDeleteAction(drink) }
            )
        },

        secondaryAction = {
            SwipeToRevealSecondaryAction(
                revealState = revealState,
                onClick = { assignToTileSlot(drink) }
            ) {
                Icon(painterResource(R.drawable.four_dots), "Assign to Tile Slot")
            }
        },

        onFullSwipe = { scope.launch { revealState.animateTo(RevealValue.Revealing) } }
    ) {
        Chip(
            modifier = Modifier.fillMaxWidth(),
            onClick = { editAction(drink) },
            label = @Composable { Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text(drink.name)
                Text("${volume}cl")
            } },
            secondaryLabel = @Composable { Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text("$units Units")
                Text("${drink.alcoholPercentage}%")
            } },
            icon = { DisplayDrinkIcon(drink.icon) },
            colors = ChipDefaults.primaryChipColors()
        )
    }
}

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun PreviewDrinkChip() {
    val drink = DrinkModel("Beer", R.drawable.drink001, "#FFD700", 5.0f, 33.0f)
    PageWrapper {
        DrinkChip(
            drink = drink,
            editAction = { /* Handle edit action */ },
            assignToTileSlot = { /* Handle cancel edit action */ },
            deleteAction = { /* Handle delete action */ },
            cancelDeleteAction = { /* Handle cancel delete action */ }
        )
    }
}