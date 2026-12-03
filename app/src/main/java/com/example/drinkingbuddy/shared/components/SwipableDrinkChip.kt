package com.example.drinkingbuddy.shared.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import com.example.drinkingbuddy.R
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.compose.foundation.ExperimentalWearFoundationApi
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.wear.compose.material3.LocalContentColor
import androidx.wear.compose.material3.LocalTextStyle
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.RevealValue
import androidx.wear.compose.material3.SwipeToReveal
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.rememberRevealState
import androidx.wear.tooling.preview.devices.WearDevices
import com.example.drinkingbuddy.shared.components.input.DisplayDrinkIcon
import com.example.drinkingbuddy.shared.components.input.parseIconColor
import com.example.drinkingbuddy.shared.models.DrinkModel
import java.math.RoundingMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalWearFoundationApi::class)
@Composable
fun ComplexDrinkChip(
    drink: DrinkModel,
    /**
     * When non-null the chip operates in **log mode**:
     *   - tap        → [logAction]  (register the drink)
     *   - long-press → [editAction] (open the edit screen)
     *   - swipe      → delete
     *   - 2nd action → assign to tile slot
     *
     * When null the chip operates in **manage mode**:
     *   - tap  → [editAction]
     *   - swipe / 2nd action work the same way
     */
    logAction: ((DrinkModel) -> Unit)? = null,
    editAction: (drink: DrinkModel) -> Unit = {},
    assignToTileSlot: (drink: DrinkModel) -> Unit = {},
    deleteAction: (drink: DrinkModel) -> Unit = {},
) {
    val units       = drink.alcoholUnits().toBigDecimal().setScale(1, RoundingMode.HALF_UP)
    val volume      = drink.volumeCl.toBigDecimal().setScale(0, RoundingMode.HALF_UP)
    val revealState = rememberRevealState()
    val coroutineScope = rememberCoroutineScope()
    var deleteJob by remember { mutableStateOf<Job?>(null) }
    // Delete after 2 s, so the chip (and its Undo button) stays on screen long enough to undo.
    val startDelete: () -> Unit = {
        deleteJob?.cancel()
        deleteJob = coroutineScope.launch {
            delay(2000)
            deleteAction(drink)
        }
    }

    SwipeToReveal(
        revealState          = revealState,
        onSwipePrimaryAction = startDelete,
        modifier = Modifier.fillMaxWidth().semantics {
            customActions = listOf(
                CustomAccessibilityAction("Delete")              { deleteAction(drink);     true },
                CustomAccessibilityAction("Edit")                { editAction(drink);       true },
                CustomAccessibilityAction("Assign to Tile Slot") { assignToTileSlot(drink); true },
            )
        },
        // The library's action buttons own their taps, so they never reach the chip below.
        primaryAction = {
            PrimaryActionButton(
                onClick = startDelete,
                icon    = { Icon(Icons.Default.Delete, contentDescription = "Delete") },
                text    = { Text("Delete") },
            )
        },
        undoPrimaryAction = {
            UndoActionButton(
                onClick = {
                    deleteJob?.cancel()
                    deleteJob = null
                    coroutineScope.launch { revealState.animateTo(RevealValue.Covered) }
                },
                text = { Text("Undo") },
            )
        },
        secondaryAction = {
            SecondaryActionButton(
                onClick = { assignToTileSlot(drink) },
                icon    = { Icon(painterResource(R.drawable.four_dots), contentDescription = "Assign to Tile Slot") },
            )
        },
    ) {
        Button(
            modifier         = Modifier.fillMaxWidth(),
            onClick          = { if (logAction != null) logAction(drink) else editAction(drink) },
            onLongClick      = if (logAction != null) ({ editAction(drink) }) else null,
            onLongClickLabel = if (logAction != null) "Edit" else null,
            // The name gives way (shrinks a bit, then ellipsis); the values on the right never wrap.
            label            = { ChipRow(drink.name, "${volume}cl", shrinkLeft = true) },
            secondaryLabel   = { ChipRow("$units Units", "${drink.alcoholPercentage}%") },
            icon             = { DisplayDrinkIcon(drink.icon, tint = parseIconColor(drink.iconColor) ?: Color.White) },
            // Small screens: icon ~1 character further left, for more text room.
            contentPadding   = if (isSmallScreen()) SmallScreenChipPadding else ButtonDefaults.ContentPadding,
        )
    }
}

private val SmallScreenChipPadding = PaddingValues(start = 8.dp, end = 14.dp, top = 6.dp, bottom = 6.dp)

/** Smallest size a drink name may shrink to before it is cut off with "…". */
private val MinNameFontSize = 12.sp

@Composable
private fun ChipRow(left: String, right: String, shrinkLeft: Boolean = false) {
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(4.dp)) {
        if (shrinkLeft) {
            val style = LocalTextStyle.current
            val color = LocalContentColor.current
            BasicText(
                left,
                Modifier.weight(1f),
                style = style,
                color = { color },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis, // only once even the minimum size doesn't fit
                autoSize = TextAutoSize.StepBased(minFontSize = MinNameFontSize, maxFontSize = style.fontSize, stepSize = 0.5.sp),
            )
        } else {
            Text(left, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(right, maxLines = 1, softWrap = false)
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
        )
        }
    }
}