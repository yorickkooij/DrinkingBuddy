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
import com.example.drinkingbuddy.presentation.screens.DrinkListScreen
import com.example.drinkingbuddy.presentation.screens.HomeScreen
import com.example.drinkingbuddy.presentation.screens.QuickAddDrinkScreen
import com.example.drinkingbuddy.presentation.screens.DrinkRegisterScreen
import com.example.drinkingbuddy.presentation.screens.DrinkSeriesListScreen
import com.example.drinkingbuddy.presentation.screens.DrinkSeriesStatsScreen
import com.example.drinkingbuddy.presentation.screens.IconPickerScreen
import com.example.drinkingbuddy.presentation.screens.settings.DrinkConfigScreen
import com.example.drinkingbuddy.presentation.screens.settings.SettingsScreen
import com.example.drinkingbuddy.presentation.theme.DrinkingBuddyTheme
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity(): ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setTheme(Theme_DeviceDefault)
        val route = intent.getStringExtra("route") ?: "main_screen"
        setContent { WearApp(initialRoute = route) }
    }
}

@Composable
fun WearApp(initialRoute: String = "main_screen") {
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
                composable("main_screen") {
                    HomeScreen(
                        onLogDrink = { navController.navigate("register_drink") },
                        onMyDrinks = { navController.navigate("drink_list") },
                        onHistory = { navController.navigate("series_list") },
                        onSettings = { navController.navigate("settings") }
                    )
                }
                composable("settings") {
                    SettingsScreen()
                }
                composable("drink_list") {
                    DrinkListScreen(
                        onEdit = { drink -> navController.navigate("drink_list/${drink.id}") },
                        onAssign = { drink -> navController.navigate("drink_list/${drink.id}/assign") },
                    )
                }
                composable("drink_list/{drinkId}") { backStackEntry ->
                    val drinkId = backStackEntry.arguments?.getString("drinkId")!!
                    DrinkConfigScreen(navController, drinkId)
                }
                composable("drink_list/{drinkId}/assign") { backStackEntry ->
                    val drinkId = backStackEntry.arguments?.getString("drinkId")!!
                    AssignTileSlotScreen(
                        drinkId = drinkId,
                        onBack = onNavigateBack
                    )
                }
                composable("series_list") {
                    DrinkSeriesListScreen(
                        onNavigateToStats = { seriesId ->
                            navController.navigate("series_stats/$seriesId")
                        }
                    )
                }
                composable("series_stats/{seriesId}") { backStackEntry ->
                    val seriesId = backStackEntry.arguments?.getString("seriesId")!!
                    DrinkSeriesStatsScreen(seriesId = seriesId)
                }
                composable("register_drink") {
                    DrinkRegisterScreen(onRegister = {
                        Toast.makeText(context, "Drink registered", Toast.LENGTH_SHORT).show()
                        onNavigateBack()
                    }, navController)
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
                    // '#' is stripped from the path argument; re-add it here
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