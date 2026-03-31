package com.example.drinkingbuddy.presentation.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Button
import com.example.drinkingbuddy.R
import com.example.drinkingbuddy.shared.components.input.DisplayDrinkIcon

fun getAllIconsByPrefix(resourcePrefix: String): List<Int> {
    return R.drawable::class.java.fields.filter { it.name.startsWith(resourcePrefix) }.mapNotNull {
        try {
            it.getInt(null)
        } catch(_: Exception) {
            null
        }
    }
}

@Composable
fun IconPickerScreen(
    resourcePrefix: String,
    selected: Int?,
    onSelect: (Int) -> Unit,
) {
    getAllIconsByPrefix(resourcePrefix).chunked(3).map {
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            it.map {
                val modifier =
                    if (it == selected) Modifier.border(2.dp, Color(1f,1f,1f,1f), shape = CircleShape)
                    else Modifier
                Button(
                    onClick = { onSelect(it) },
                    label = { DisplayDrinkIcon(it, 26) },
                    modifier = modifier
                )
            }
        }
    }
}