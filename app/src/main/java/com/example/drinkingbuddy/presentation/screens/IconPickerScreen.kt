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
import com.example.drinkingbuddy.shared.components.ScreenWrapper
import com.example.drinkingbuddy.shared.components.input.DisplayDrinkIcon

/** Returns a list of (resourceEntryName, resourceId) pairs for all drawables matching the prefix. */
fun getAllIconsByPrefix(resourcePrefix: String): List<Pair<String, Int>> {
    return R.drawable::class.java.fields.filter { it.name.startsWith(resourcePrefix) }.mapNotNull {
        try {
            Pair(it.name, it.getInt(null))
        } catch(_: Exception) {
            null
        }
    }
}

@Composable
fun IconPickerScreen(
    resourcePrefix: String,
    selected: String?,
    onSelect: (String) -> Unit,
) {
    val iconRows = getAllIconsByPrefix(resourcePrefix).chunked(3)

    ScreenWrapper(title = "Drink Icon") {
        items(iconRows.size) { rowIndex ->
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                iconRows[rowIndex].map { (name, _) ->
                    val modifier =
                        if (name == selected) Modifier.border(2.dp, Color(1f, 1f, 1f, 1f), shape = CircleShape)
                        else Modifier
                    Button(
                        onClick = { onSelect(name) },
                        label = { DisplayDrinkIcon(name, 26) },
                        modifier = modifier
                    )
                }
            }
        }
    }
}