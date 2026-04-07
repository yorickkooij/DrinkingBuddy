package com.example.drinkingbuddy.shared.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import com.example.drinkingbuddy.shared.components.input.DisplayDrinkIcon
import com.example.drinkingbuddy.shared.components.input.parseIconColor
import com.example.drinkingbuddy.shared.models.DrinkModel

@Composable fun DrinkButton(
    drink: DrinkModel?,
    isSelected: Boolean = false,
    onClick: () -> Unit = {},
    size: Int = 48,
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .background(
                color = if (isSelected) Color.Gray else Color.DarkGray,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (drink?.icon != null) {
            DisplayDrinkIcon(drink.icon, tint = parseIconColor(drink.iconColor) ?: Color.White)
        } else {
            Text(
                text = "+",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium
            )
        }

    }
}