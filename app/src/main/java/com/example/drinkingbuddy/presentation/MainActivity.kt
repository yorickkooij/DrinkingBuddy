package com.example.drinkingbuddy.presentation

import AssignTileSlotScreen
import android.app.Activity
import android.R.style.Theme_DeviceDefault
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.tooling.preview.devices.WearDevices
import com.example.drinkingbuddy.presentation.screens.ColorPickerScreen
import com.example.drinkingbuddy.presentation.screens.HomeScreen
import com.example.drinkingbuddy.presentation.screens.QuickAddDrinkScreen
import com.example.drinkingbuddy.presentation.screens.DrinkSeriesStatsScreen
import com.example.drinkingbuddy.presentation.screens.IconPickerScreen
import com.example.drinkingbuddy.presentation.screens.settings.DrinkConfigScreen
import com.example.drinkingbuddy.presentation.theme.DrinkingBuddyTheme
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setTheme(Theme_DeviceDefault)
        val route = intent.getStringExtra("route") ?: "main_screen"
        val page  = intent.getIntExtra("page", 1)
        setContent { WearApp(initialRoute = route, initialPage = page) }
    }
}

@Composable
fun WearApp(initialRoute: String = "main_screen", initialPage: Int = 1) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val onNavigateBack = {
        if (!navController.popBackStack()) {
            (context as? Activity)?.finish()
        }
    }

    BackHandler(onBack = onNavigateBack)

    DrinkingBuddyTheme {
        AppScaffold {
            NavHost(navController = navController, startDestination = initialRoute) {

                // ── Pager root (History / Settings / Drinks) ──────────────────────────
                composable("main_screen") {
                    HomeScreen(navController = navController, context = context, initialPage = initialPage)
                }

                // ── Deep navigation pushed on top of the pager ────────────────────────
                composable("drink_list/{drinkId}") { backStackEntry ->
                    val drinkId = backStackEntry.arguments?.getString("drinkId")!!
                    DrinkConfigScreen(navController, drinkId)
                }
                composable("drink_list/{drinkId}/assign") { backStackEntry ->
                    val drinkId = backStackEntry.arguments?.getString("drinkId")!!
                    AssignTileSlotScreen(drinkId = drinkId, onBack = onNavigateBack)
                }
                composable("series_stats/{seriesId}") { backStackEntry ->
                    val seriesId = backStackEntry.arguments?.getString("seriesId")!!
                    DrinkSeriesStatsScreen(seriesId = seriesId)
                }
                composable("quick_add_drink") {
                    QuickAddDrinkScreen(onAdd = {
                        Toast.makeText(context, "Drink added", Toast.LENGTH_SHORT).show()
                        onNavigateBack()
                    })
                }
                composable("icon_picker/{resourcePrefix}/{resourceName}") { backStackEntry ->
                    val resourcePrefix = backStackEntry.arguments?.getString("resourcePrefix") ?: "drink"
                    val resourceName = backStackEntry.arguments?.getString("resourceName")
                    IconPickerScreen(
                        resourcePrefix = resourcePrefix,
                        selected = resourceName,
                        onSelect = { selectedName ->
                            Log.d("Chose Icon:", selectedName)
                            navController.previousBackStackEntry?.savedStateHandle?.set("resourceName", selectedName)
                            onNavigateBack()
                        }
                    )
                }
                composable("color_picker/{hexColor}") { backStackEntry ->
                    val hexColor = "#" + (backStackEntry.arguments?.getString("hexColor") ?: "FFFFFF")
                    ColorPickerScreen(
                        selected = hexColor,
                        onSelect = { selectedHex ->
                            navController.previousBackStackEntry?.savedStateHandle?.set("selectedColor", selectedHex)
                            onNavigateBack()
                        }
                    )
                }
            }
        }
    }
}


@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun DefaultPreview() {
    WearApp()
}