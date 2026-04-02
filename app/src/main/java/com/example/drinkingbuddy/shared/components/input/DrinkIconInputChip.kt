package com.example.drinkingbuddy.shared.components.input

import android.content.Context
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.VectorDrawable
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import androidx.navigation.NavController
import androidx.wear.compose.material3.Button
import com.example.drinkingbuddy.R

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
    onChange: (String) -> Unit = {}
) {
    var drinkIconState by remember { mutableStateOf(value ?: "drink001") }

    // Keep local state in sync with external value changes (e.g. after ViewModel reload)
    LaunchedEffect(value) {
        if (value != null) drinkIconState = value
    }

    // Observe the icon picker result via StateFlow
    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle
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
        label = { DisplayDrinkIcon(drinkIconState) }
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
    Image(
        painter = painterResource(safeIcon),
        contentDescription = null,
        modifier = Modifier.size(size.dp),
        colorFilter = tint?.let { ColorFilter.tint(it) }
    )
}

//@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
//@Composable
//fun DrinkIconInputChipPreview() {
//    PageWrapper {
//        DrinkIconInputChip()
//    }
//}