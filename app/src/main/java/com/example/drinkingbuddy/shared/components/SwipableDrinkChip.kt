package com.example.drinkingbuddy.shared.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import com.example.drinkingbuddy.R
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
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
import kotlin.math.abs
import kotlinx.coroutines.withTimeoutOrNull

@Suppress("UNUSED_PARAMETER") // cancelDeleteAction called inside undoPrimaryAction lambda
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
    cancelDeleteAction: (drink: DrinkModel) -> Unit = {}
) {
    val units       = drink.alcoholUnits().toBigDecimal().setScale(1, RoundingMode.HALF_UP)
    val volume      = drink.volumeCl.toBigDecimal().setScale(0, RoundingMode.HALF_UP)
    val revealState = rememberRevealState()

    // ── Gesture layer (log mode only) ──────────────────────────────────────
    //
    // PointerEventPass.Initial runs ROOT→LEAF, before Button's Main-pass click
    // handler and before SwipeToReveal's Main-pass drag detector.
    //
    // AwaitPointerEventScope is @RestrictsSuspension, so withTimeoutOrNull cannot
    // be called inside it.  We work around this with TWO separate scopes:
    //
    //   Phase 1 (awaitPointerEventScope): detect the DOWN at Initial pass.
    //   Phase 2 (withTimeoutOrNull wrapping awaitPointerEventScope):
    //           race between timeout (→ long press) and UP / horizontal drag.
    //   Phase 3 (awaitPointerEventScope): after long press, consume the UP at
    //           Initial pass so Button's Main-pass onClick never fires.
    val gestureModifier: Modifier = if (logAction != null) {
        Modifier.pointerInput(drink.id, logAction, editAction) {
            val slop = viewConfiguration.touchSlop
            val lpMs = viewConfiguration.longPressTimeoutMillis

            while (true) {
                // ① Wait for finger DOWN
                var startX = 0f
                var startY = 0f
                awaitPointerEventScope {
                    while (true) {
                        val ch = awaitPointerEvent(PointerEventPass.Initial)
                            .changes.firstOrNull { !it.previousPressed && it.pressed }
                        if (ch != null) { startX = ch.position.x; startY = ch.position.y; break }
                    }
                }

                // ② Race: long-press timeout vs UP / horizontal drag.
                //    withTimeoutOrNull lives here at PointerInputScope level — legal.
                val outcome: String? = withTimeoutOrNull(lpMs) {
                    awaitPointerEventScope {
                        var result = "unknown"
                        while (true) {
                            val ch = awaitPointerEvent(PointerEventPass.Initial)
                                .changes.firstOrNull() ?: break
                            val dx = abs(ch.position.x - startX)
                            val dy = abs(ch.position.y - startY)
                            // Any movement beyond touch-slop cancels the long-press window
                            // (the user started dragging — SwipeToReveal will handle it)
                            if (dx > slop || dy > slop) { result = "moved"; break }
                            if (!ch.pressed && ch.previousPressed) { result = "tap"; break }
                        }
                        result
                    }
                } // null = timeout fired = long press

                when (outcome) {
                    "tap"   -> logAction(drink)   // don't consume — Button shows its ripple
                    "moved" -> { /* user dragged — SwipeToReveal picks it up at Main pass */ }
                    else    -> {
                        // Long press fired: open the edit screen immediately —
                        // no need to wait for the finger to lift.
                        editAction(drink)
                        // Then consume all remaining events (move + UP) at
                        // Initial pass so Button's Main-pass onClick never fires.
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                event.changes.forEach { it.consume() }
                                if (event.changes.none { it.pressed }) break
                            }
                        }
                    }
                }
            }
        }
    } else Modifier

    Box(modifier = Modifier.fillMaxWidth().then(gestureModifier)) {
        SwipeToReveal(
            revealState          = revealState,
            onSwipePrimaryAction = { deleteAction(drink) },
            modifier = Modifier.fillMaxWidth().semantics {
                customActions = listOf(
                    CustomAccessibilityAction("Delete")             { deleteAction(drink);      true },
                    CustomAccessibilityAction("Edit")               { editAction(drink);        true },
                    CustomAccessibilityAction("Assign to Tile Slot") { assignToTileSlot(drink); true },
                )
            },
            primaryAction     = { Text("🗑") },
            undoPrimaryAction = {
                Box(
                    modifier         = Modifier.fillMaxSize().clickable { cancelDeleteAction(drink) },
                    contentAlignment = Alignment.Center,
                ) { Text("Undo") }
            },
            secondaryAction = {
                Box(
                    modifier         = Modifier.fillMaxSize().clickable { assignToTileSlot(drink) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(R.drawable.four_dots), contentDescription = "Assign to Tile Slot")
                }
            },
        ) {
            Button(
                modifier       = Modifier.fillMaxWidth(),
                // In log mode gestures are handled by the outer Box; onClick is a no-op.
                // In manage mode onClick = edit (original behaviour).
                onClick        = { if (logAction == null) editAction(drink) },
                label          = { Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) { Text(drink.name); Text("${volume}cl") } },
                secondaryLabel = { Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) { Text("$units Units"); Text("${drink.alcoholPercentage}%") } },
                icon           = { DisplayDrinkIcon(drink.icon, tint = parseIconColor(drink.iconColor) ?: Color.White) },
            )
        }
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