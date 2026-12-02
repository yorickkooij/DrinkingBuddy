package com.example.drinkingbuddy.shared.components.input

import android.content.Context
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.VectorDrawable
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavBackStackEntry
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import androidx.navigation.NavController
import androidx.wear.compose.material3.Button
import com.example.drinkingbuddy.R

/**
 * Parses a hex color string (e.g. "#FFD700") into a Compose [Color].
 * Returns null if the string is blank or cannot be parsed, so callers can
 * choose their own fallback (usually [Color.White]).
 */
fun parseIconColor(hex: String?): Color? {
    if (hex.isNullOrBlank()) return null
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        null
    }
}

/** Resolves a drawable resource entry name (e.g. "drink001") to its runtime Int ID. */
fun resolveDrawableId(context: Context, name: String?): Int {
    if (name.isNullOrBlank()) return R.drawable.filenotfound
    val resId = context.resources.getIdentifier(name, "drawable", context.packageName)
    return if (resId != 0) resId else R.drawable.filenotfound
}

@Composable
fun DrinkIconInputChip(
    navController: NavController,
    value: String?,
    iconColor: String? = null,
    onChange: (String) -> Unit = {}
) {
    var drinkIconState by remember { mutableStateOf(value ?: "drink001") }

    // Keep local state in sync with external value changes (e.g. after ViewModel reload)
    LaunchedEffect(value) {
        if (value != null) drinkIconState = value
    }

    // Observe the icon picker result via StateFlow
    // The entry this chip lives on, not navController.currentBackStackEntry: the swipe-to-dismiss
    // host keeps this screen composed under the picker, where "current" is the picker itself.
    val savedStateHandle = (LocalViewModelStoreOwner.current as? NavBackStackEntry)?.savedStateHandle
    val iconResult by savedStateHandle
        ?.getStateFlow<String?>("resourceName", null)
        ?.collectAsState()
        ?: remember { mutableStateOf<String?>(null) }

    LaunchedEffect(iconResult) {
        iconResult?.let { name ->
            Log.d("DrinkIconInputChip", "Icon picker returned: $name")
            drinkIconState = name
            onChange(name)
            savedStateHandle?.remove<String>("resourceName")
        }
    }

    Button(
        onClick = { navController.navigate("icon_picker/drink/${drinkIconState}") },
        label = {
            DisplayDrinkIcon(
                drinkIconState,
                tint = parseIconColor(iconColor) ?: Color.White
            )
        }
    )
}

@Composable
fun DisplayDrinkIcon(
    icon: String?,
    size: Int = 24,
    tint: Color? = null
) {
    val context = LocalContext.current
    val safeIcon = remember(icon) {
        val resId = resolveDrawableId(context, icon)
        try {
            val drawable = ResourcesCompat.getDrawable(context.resources, resId, context.theme)
            if (drawable is BitmapDrawable || drawable is VectorDrawable) resId
            else R.drawable.filenotfound
        } catch (_: Exception) {
            R.drawable.filenotfound
        }
    }
    Box(modifier = Modifier.size(size.dp)) {
        // 1px black outline: draw the icon at four cardinal pixel offsets in black
        for ((dx, dy) in listOf(
            Pair(-1, 0), Pair(1, 0), Pair(0, -1), Pair(0, 1)
        )) {
            Image(
                painter = painterResource(safeIcon),
                contentDescription = null,
                modifier = Modifier
                    .size(size.dp)
                    .offset { IntOffset(dx, dy) },
                colorFilter = ColorFilter.tint(Color.Black)
            )
        }
        // Coloured icon drawn on top
        Image(
            painter = painterResource(safeIcon),
            contentDescription = null,
            modifier = Modifier.size(size.dp),
            colorFilter = tint?.let { ColorFilter.tint(it) }
        )
    }
}

//@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
//@Composable
//fun DrinkIconInputChipPreview() {
//    PageWrapper {
//        DrinkIconInputChip()
//    }
//}

/**
 * A compact button that shows the current drink colour as a filled circle and
 * navigates to the colour picker when tapped.  The selected colour is returned
 * via [NavController.previousBackStackEntry] savedStateHandle under the key
 * "selectedColor", mirroring the pattern used by [DrinkIconInputChip].
 */
@Composable
fun DrinkColorInputChip(
    navController: NavController,
    value: String?,
    onChange: (String) -> Unit = {}
) {
    var colorState by remember { mutableStateOf(value ?: "#FFFFFF") }

    LaunchedEffect(value) {
        if (value != null) colorState = value
    }

    // The entry this chip lives on, not navController.currentBackStackEntry: the swipe-to-dismiss
    // host keeps this screen composed under the picker, where "current" is the picker itself.
    val savedStateHandle = (LocalViewModelStoreOwner.current as? NavBackStackEntry)?.savedStateHandle
    val colorResult by savedStateHandle
        ?.getStateFlow<String?>("selectedColor", null)
        ?.collectAsState()
        ?: remember { mutableStateOf<String?>(null) }

    LaunchedEffect(colorResult) {
        colorResult?.let { hex ->
            colorState = hex
            onChange(hex)
            savedStateHandle?.remove<String>("selectedColor")
        }
    }

    // Strip '#' from the route argument — MainActivity re-adds it on the way back
    Button(
        onClick = { navController.navigate("color_picker/${colorState.trimStart('#')}") },
        label = {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(parseIconColor(colorState) ?: Color.White, CircleShape)
            )
        }
    )
}
