package com.example.drinkingbuddy.shared.components.input

import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.VectorDrawable
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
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


@Composable
fun DrinkIconInputChip(
    navController: NavController,
    value: Int?,
    onChange: (Int) -> Unit = {}
) {
    val drinkIconState = remember { mutableIntStateOf(value ?: R.drawable.drink001) }

    // Keep local state in sync with external value changes (e.g. after ViewModel reload)
    LaunchedEffect(value) {
        if (value != null) drinkIconState.intValue = value
    }

    // Observe the icon picker result via StateFlow (more reliable than LiveData in Compose)
    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle
    val iconResult by savedStateHandle
        ?.getStateFlow<Int?>("resourceId", null)
        ?.collectAsState()
        ?: remember { mutableIntStateOf(0) as androidx.compose.runtime.State<Int?> }

    LaunchedEffect(iconResult) {
        iconResult?.let { resId ->
            Log.d("DrinkIconInputChip", "Icon picker returned: $resId")
            drinkIconState.intValue = resId
            onChange(resId)
            savedStateHandle?.remove<Int>("resourceId")
        }
    }

    Button(
        onClick = { navController.navigate("icon_picker/drink/${drinkIconState.intValue}") },
        label = { DisplayDrinkIcon(drinkIconState.intValue) }
    )
}

@Composable
fun DisplayDrinkIcon(
    icon: Int?,
    size: Int = 24,
    tint: Color? = null
) {
    val context = LocalContext.current
    val safeIcon = remember(icon) {
        val resId = icon ?: R.drawable.filenotfound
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