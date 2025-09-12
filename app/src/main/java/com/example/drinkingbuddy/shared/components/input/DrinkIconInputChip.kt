package com.example.drinkingbuddy.shared.components.input

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import androidx.wear.compose.material.Chip
import com.example.drinkingbuddy.R


@Composable
fun DrinkIconInputChip(
    navController: NavController,
    value: Int?,
    onChange: (Int) -> Unit = {}
) {
    val drinkIconState = remember { mutableIntStateOf(value ?: R.drawable.drink001) }

    // Resume when the icon picker returns a result
    val currentBackStackEntry = navController.currentBackStackEntry
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(currentBackStackEntry) {
        val savedStateHandle = currentBackStackEntry?.savedStateHandle
        val liveData = savedStateHandle?.getLiveData<Int>("resourceId")

        liveData?.observe(lifecycleOwner) { resId ->
            if (resId != null){
                drinkIconState.intValue = resId
                onChange(resId)
                savedStateHandle.remove<Int>("resourceId")
                Log.d("Applied icon: ", resId.toString())
            }
        }
    }

    Chip(
        onClick = { navController.navigate("icon_picker/drink/${drinkIconState.intValue}") },
        label = { DisplayDrinkIcon(drinkIconState.intValue) }
    )
}

@Composable
fun DisplayDrinkIcon(
    icon: Int?,
    size: Int = 24
) {
    Image(
        painter = painterResource(icon ?: R.drawable.drink001),
        contentDescription = null,
        modifier = Modifier.size(size.dp)
    )
}

//@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
//@Composable
//fun DrinkIconInputChipPreview() {
//    PageWrapper {
//        DrinkIconInputChip()
//    }
//}