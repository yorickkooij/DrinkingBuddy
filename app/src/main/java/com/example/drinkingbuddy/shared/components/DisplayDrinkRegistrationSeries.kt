package com.example.drinkingbuddy.shared.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.compose.foundation.ExperimentalWearFoundationApi
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.ChildButton
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SwipeToReveal
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.rememberRevealState
import androidx.wear.compose.material3.RevealValue
import androidx.wear.tooling.preview.devices.WearDevices
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.drinkingbuddy.shared.models.DrinkModel
import com.example.drinkingbuddy.shared.models.DrinkRegistrationModel
import com.example.drinkingbuddy.shared.models.DrinkRegistrationSeriesModel
import com.example.drinkingbuddy.shared.models.DrinkSession
import java.math.RoundingMode
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.example.drinkingbuddy.R
import com.example.drinkingbuddy.shared.components.input.DisplayDrinkIcon
import com.example.drinkingbuddy.shared.components.input.parseIconColor
import com.example.drinkingbuddy.shared.models.DrinkSettings

@Composable
fun MonthHeaderChip(
    monthLabel: String,
    sessionCount: Int,
    isExpanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val arrow = if (isExpanded) "▼" else "▶"
    Button(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        label = { Text(monthLabel) },
        secondaryLabel = { Text("$sessionCount session${if (sessionCount != 1) "s" else ""}") },
        icon = { Text(arrow) },
    )
}

@Composable
fun DrinkRegistrationSeriesSummary(
    session: DrinkSession,
    isExpanded: Boolean = false,
    isActive: Boolean = false,
    onClick: (session: DrinkSession) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val series = session.series
    val drinkCount = series.drinks.size
    val dayFormatter = if (isActive)
        DateTimeFormatter.ofPattern("d MMMM (EEEE)", Locale.getDefault())
    else
        DateTimeFormatter.ofPattern("d (EEEE)", Locale.getDefault())
    val dayLabel = series.firstDrinkTime()
        ?.atZone(ZoneId.systemDefault())
        ?.format(dayFormatter) ?: "Unknown"
    val duration = series.totalDuration().toBigDecimal().setScale(1, RoundingMode.HALF_UP)
        .toString()
    val arrow = if (isExpanded) "▼" else "▶"

    val activeGreen = Color(0xFF2E7D32)
    val activeGreenOnContainer = Color(0xFFA5D6A7)
    val colors = if (isActive) ButtonDefaults.filledTonalButtonColors(
        containerColor = activeGreen,
        contentColor = activeGreenOnContainer
    ) else ButtonDefaults.filledTonalButtonColors()

    FilledTonalButton(
        modifier = modifier.fillMaxWidth(),
        onClick = { onClick(session) },
        colors = colors,
        label = { Text(dayLabel) },
        secondaryLabel = { Text(if (isActive) "$drinkCount drink${if (drinkCount != 1) "s" else ""} · Active"
            else "$drinkCount drink${if (drinkCount != 1) "s" else ""} · $duration hours") },
        icon = { Text(arrow) },
    )
}

@Composable
fun DrinkRegistrationChip(
    drinkRegistration: DrinkRegistrationModel,
    onClick: (drinkRegistration: DrinkRegistrationModel) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val drink = drinkRegistration.drink
    val units = drink.alcoholUnits().toBigDecimal().setScale(1, RoundingMode.HALF_UP)
    val time = drinkRegistration.time
        .atZone(java.time.ZoneId.systemDefault())
        .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
    ChildButton(
        modifier = modifier.fillMaxWidth(),
        onClick = { onClick(drinkRegistration) },
        label = { Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text(time)
            Text("$units u")
        } },
        secondaryLabel = { Text(drink.name) },
        icon = { DisplayDrinkIcon(drink.icon, tint = parseIconColor(drink.iconColor) ?: MaterialTheme.colorScheme.onSurface) },
    )
}

@OptIn(ExperimentalWearFoundationApi::class)
@Composable
fun SwipableSeriesSummary(
    session: DrinkSession,
    isExpanded: Boolean = false,
    isActive: Boolean = false,
    onClick: (session: DrinkSession) -> Unit = {},
    onDeleteAction: (session: DrinkSession) -> Unit = {},
    onChartAction: (session: DrinkSession) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val revealState = rememberRevealState()
    val coroutineScope = rememberCoroutineScope()
    var deleteJob by remember { mutableStateOf<Job?>(null) }
    // Delete after 2 s so Undo can still cancel it; used by both full swipe and the button.
    val startDelete: () -> Unit = {
        deleteJob?.cancel()
        deleteJob = coroutineScope.launch {
            delay(2000)
            onDeleteAction(session)
        }
    }

    SwipeToReveal(
        revealState = revealState,
        onSwipePrimaryAction = startDelete,
        modifier = modifier.fillMaxWidth()
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction("Delete") {
                        onDeleteAction(session)
                        true
                    },
                    CustomAccessibilityAction("View Chart") {
                        onChartAction(session)
                        true
                    },
                )
            },
        // The library's action buttons own their taps, so they never reach the chip below.
        primaryAction = {
            PrimaryActionButton(
                onClick = startDelete,
                icon = { Icon(Icons.Default.Delete, contentDescription = "Delete") },
                text = { Text("Delete") },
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
                onClick = { onChartAction(session) },
                icon = { Icon(painter = painterResource(R.drawable.chart), contentDescription = "View Chart") },
            )
        },
    ) {
        DrinkRegistrationSeriesSummary(
            session = session,
            isExpanded = isExpanded,
            isActive = isActive,
            onClick = onClick,
        )
    }
}

@OptIn(ExperimentalWearFoundationApi::class)
@Composable
fun SwipableDrinkRegistrationChip(
    drinkRegistration: DrinkRegistrationModel,
    onDeleteAction: (drinkRegistration: DrinkRegistrationModel) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val revealState = rememberRevealState()
    val coroutineScope = rememberCoroutineScope()
    var deleteJob by remember { mutableStateOf<Job?>(null) }
    // Delete after 2 s so Undo can still cancel it; used by both full swipe and the button.
    val startDelete: () -> Unit = {
        deleteJob?.cancel()
        deleteJob = coroutineScope.launch {
            delay(2000)
            onDeleteAction(drinkRegistration)
        }
    }

    SwipeToReveal(
        revealState = revealState,
        onSwipePrimaryAction = startDelete,
        modifier = modifier.fillMaxWidth()
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction("Delete") {
                        onDeleteAction(drinkRegistration)
                        true
                    },
                )
            },
        // The library's action buttons own their taps, so they never reach the chip below.
        primaryAction = {
            PrimaryActionButton(
                onClick = startDelete,
                icon = { Icon(Icons.Default.Delete, contentDescription = "Delete") },
                text = { Text("Delete") },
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
    ) {
        DrinkRegistrationChip(
            drinkRegistration = drinkRegistration,
        )
    }
}

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun PreviewDisplayDrinkRegistrationSeries() {
    val drink = DrinkRegistrationModel(
        drink = DrinkModel("Beer", "drink001", "#FFD700", 5.0f, 33.0f),
        time = Instant.now().minusSeconds((3600 * 1.5).toLong())
    )
    val drink2 = DrinkRegistrationModel(
        drink = DrinkModel("Wine", "drink033", "#800080", 12.0f, 15.0f),
        time = Instant.now()
    )
    val series = DrinkRegistrationSeriesModel(listOf(drink, drink2))
    val session = DrinkSession(series, DrinkSettings())
    ScreenWrapper {
        item { MonthHeaderChip("April 2026", 1, true, {}) }
        item { DrinkRegistrationSeriesSummary(session, true) }
        item { DrinkRegistrationChip(drink) }
        item { DrinkRegistrationChip(drink2) }
    }

}