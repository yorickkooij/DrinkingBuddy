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
fun SimpleDrinkChip(
    drink: DrinkModel,
    onClick: (drink: DrinkModel) -> Unit = {}
) {
    val units = drink.alcoholUnits().toBigDecimal().setScale(1, RoundingMode.HALF_UP)
    val volume = drink.volumeCl.toBigDecimal().setScale(0, RoundingMode.HALF_UP)
    Chip(
        modifier = Modifier.fillMaxWidth(),
        onClick = { onClick(drink) },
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

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun PreviewSimpleDrinkChip() {
    val drink = DrinkModel("Beer", R.drawable.drink001, "#FFD700", 5.0f, 33.0f)
    PageWrapper {
        SimpleDrinkChip(drink = drink)
    }
}