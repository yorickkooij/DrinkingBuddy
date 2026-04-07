package com.example.drinkingbuddy.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import com.example.drinkingbuddy.shared.components.ComplexDrinkChip
import com.example.drinkingbuddy.shared.components.PagerPage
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
    viewModel: DrinkListViewModel = hiltViewModel()
) {
    val drinkSettings by viewModel.drinkSettings.collectAsState()

    LaunchedEffect(Unit) { viewModel.refreshSettings() }

    PagerPage(
        bannerIcon = { DisplayDrinkIcon("drink001", size = 24, tint = Color.White) },
        leftNeighbourIcon = leftNeighbourIcon,
        rightNeighbourIcon = rightNeighbourIcon,
        onLeftNeighbourTap = onLeftNeighbourTap,
        onRightNeighbourTap = onRightNeighbourTap,
        header = {
            // Parent Box is already centred — Column fills remaining width.
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onQuickAdd,
                    label = {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("Quick Add")
                        }
                    }
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Tap a drink to log it\nLong-press to edit",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        },
    ) {

        // Drink list — tap to log, long-press to edit
        drinkSettings?.let { settings ->
            items(settings.drinks.size) { index ->
                val drink = settings.drinks[index]
                ComplexDrinkChip(
                    drink = drink,
                    logAction = {
                        viewModel.registerDrink(drink)
                        onLogDrink(drink)
                    },
                    editAction = { onEditDrink(drink) },
                    deleteAction = { viewModel.deleteDrink(drink) },
                    cancelDeleteAction = { viewModel.undoDelete(drink) },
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
                    label = { Text("+ New Drink") }
                )
            }
        }
    }
}

