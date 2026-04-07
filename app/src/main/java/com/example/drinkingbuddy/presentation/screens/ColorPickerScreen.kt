package com.example.drinkingbuddy.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Button
import com.example.drinkingbuddy.shared.components.ScreenWrapper
import com.example.drinkingbuddy.shared.components.input.parseIconColor

/** Preset palette shown in the color picker, ordered roughly by drink type. */
val presetDrinkColors = listOf(
    "#FFD700", // Gold        — lager
    "#FFA500", // Amber       — ale
    "#FFEB99", // Pale yellow — light lager
    "#C41E3A", // Deep red    — red wine
    "#800080", // Purple      — wine / port
    "#FFB7C5", // Pink        — rosé
    "#FFFFFF", // White/clear — vodka, gin
    "#F5DEB3", // Wheat       — wheat beer
    "#8B4513", // Brown       — whiskey / bourbon
    "#4A2C0A", // Dark brown  — stout
    "#FF6347", // Tomato red  — cocktail
    "#FF4500", // Orange-red  — cocktail
    "#FF69B4", // Hot pink    — cocktail
    "#32CD32", // Lime green  — cocktail / mojito
    "#00CED1", // Teal        — cocktail
    "#87CEEB", // Sky blue    — sports drink
    "#808080", // Gray        — neutral
    "#CCCCCC", // Light gray  — neutral / non-alcoholic
)

/**
 * A color-swatch picker laid out identically to [IconPickerScreen].
 * Each swatch is a coloured circle; the currently selected one has a white border.
 * The selected hex and the result are both in uppercase with a leading '#'.
 */
@Composable
fun ColorPickerScreen(
    selected: String?,
    onSelect: (String) -> Unit,
) {
    val colorRows = presetDrinkColors.chunked(3)

    ScreenWrapper(title = "Drink Color") {
        items(colorRows.size) { rowIndex ->
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                colorRows[rowIndex].forEach { hex ->
                    val color = parseIconColor(hex) ?: Color.White
                    val isSelected = hex.equals(selected, ignoreCase = true)
                    Button(
                        onClick = { onSelect(hex) },
                        label = {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .background(color, CircleShape)
                                    .then(
                                        if (isSelected)
                                            Modifier.border(2.dp, Color.White, CircleShape)
                                        else Modifier
                                    )
                            )
                        }
                    )
                }
            }
        }
    }
}

