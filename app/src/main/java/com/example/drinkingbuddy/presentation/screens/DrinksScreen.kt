package com.example.drinkingbuddy.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import com.example.drinkingbuddy.shared.components.ComplexDrinkChip
import com.example.drinkingbuddy.shared.components.HeaderToScreenCentreOffset
import com.example.drinkingbuddy.shared.components.PagerPage
import com.example.drinkingbuddy.shared.components.isSmallScreen
import com.example.drinkingbuddy.shared.components.input.DisplayDrinkIcon
import com.example.drinkingbuddy.shared.models.DrinkModel

/**
 * Combined drink management + logging screen.
 *
 * - Tap a drink chip  → log the drink immediately
 * - Long-press a chip → open the edit screen for that drink
 * - "New Drink" button → open edit screen with a blank drink
 * - "Quick Add" button → open the quick-add screen
 */
@Composable
fun DrinksScreen(
    leftNeighbourIcon: (@Composable () -> Unit)? = null,
    rightNeighbourIcon: (@Composable () -> Unit)? = null,
    onLeftNeighbourTap: (() -> Unit)? = null,
    onRightNeighbourTap: (() -> Unit)? = null,
    onLogDrink: (DrinkModel) -> Unit,
    onEditDrink: (DrinkModel) -> Unit,
    onQuickAdd: () -> Unit,
    onAssignToTile: (DrinkModel) -> Unit,
    viewModel: DrinkListViewModel = hiltViewModel()
) {
    val drinkSettings by viewModel.drinkSettings.collectAsState()
    val showHint by viewModel.showHint.collectAsState()

    LaunchedEffect(Unit) { viewModel.refreshSettings() }

    PagerPage(
        bannerIcon = { DisplayDrinkIcon("drink001", size = 24, tint = Color.White) },
        leftNeighbourIcon = leftNeighbourIcon,
        rightNeighbourIcon = rightNeighbourIcon,
        onLeftNeighbourTap = onLeftNeighbourTap,
        onRightNeighbourTap = onRightNeighbourTap,
        header = {
            // Title at the top (below the clock); Quick Add centred on the screen,
            // level with the edge indicators.
            Text(
                "Drink List",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = (LocalConfiguration.current.screenHeightDp * 0.15f).dp),
            )
            Column(
                modifier = Modifier.align(Alignment.Center).offset(y = HeaderToScreenCentreOffset),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onQuickAdd,
                    // No "+" on small screens: it pushes "Quick Add" off the button.
                    icon = if (isSmallScreen()) null else ({ Icon(Icons.Default.Add, contentDescription = null) }),
                    label = {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("Quick Add", maxLines = 1)
                        }
                    }
                )
            }
        },
    ) {

        // Drink list — tap to log, long-press to edit
        drinkSettings?.let { settings ->
            // How-to hint above the chips it explains; gone once a drink has been logged.
            if (showHint) {
                item {
                    Text(
                        text = "Tap to log, hold to edit, swipe for more",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            // Keyed by drink, so a chip's swipe/undo state stays with its drink when others move.
            items(settings.drinks.size, key = { settings.drinks[it].id }) { index ->
                val drink = settings.drinks[index]
                ComplexDrinkChip(
                    drink = drink,
                    logAction = {
                        viewModel.registerDrink(drink, onComplete = { onLogDrink(drink) })
                    },
                    editAction = { onEditDrink(drink) },
                    assignToTileSlot = { onAssignToTile(drink) },
                    deleteAction = { viewModel.deleteDrink(drink) },
                )
            }

            // "New Drink" at the bottom: dashed border, no fill
            item {
                val borderColor = MaterialTheme.colorScheme.outline
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehind {
                            val strokeWidth = 1.5.dp.toPx()
                            val dash = 6.dp.toPx()
                            val gap = 4.dp.toPx()
                            val r = size.height / 2f
                            drawRoundRect(
                                color = borderColor,
                                style = Stroke(
                                    width = strokeWidth,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, gap))
                                ),
                                cornerRadius = CornerRadius(r, r)
                            )
                        },
                    onClick = {
                        onEditDrink(
                            DrinkModel(
                                name = "New Drink",
                                alcoholPercentage = 5f,
                                volumeCl = 33f,
                                icon = "drink001",
                                iconColor = "#FFD700"
                            )
                        )
                    },
                    colors = ButtonDefaults.childButtonColors(),
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    label = { Text("New Drink") }
                )
            }
        }
    }
}

