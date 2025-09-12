package com.example.drinkingbuddy.presentation

import AssignTileSlotScreen
import android.R.style.Theme_DeviceDefault
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.Text
import androidx.wear.tooling.preview.devices.WearDevices
import com.example.drinkingbuddy.presentation.screens.DrinkListScreen
import com.example.drinkingbuddy.presentation.screens.DrinkSeriesScreen
import com.example.drinkingbuddy.presentation.screens.DrinkSeriesListScreen
import com.example.drinkingbuddy.presentation.screens.IconPickerScreen
import com.example.drinkingbuddy.presentation.screens.settings.DrinkConfigScreen
import com.example.drinkingbuddy.presentation.screens.settings.SettingsScreen
import com.example.drinkingbuddy.shared.components.PageWrapper
import com.example.drinkingbuddy.shared.services.DrinkService
import com.example.drinkingbuddy.shared.services.FakeDrinkService
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity(): ComponentActivity() {
    @Inject lateinit var drinkService: DrinkService
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setTheme(Theme_DeviceDefault)
        setContent { WearApp(drinkService) }
    }
}

@Composable
fun WearApp(drinkService: DrinkService) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "main_screen") {
        composable("main_screen") {
            PageWrapper(title = "Drinking Buddy") {
                PageLinkButton(icon = "⚙", label = "Settings",
                    secondaryLabel = "Set your preferences here", navController = navController,
                    page = "settings")
                PageLinkButton(icon = "\uD83D\uDCCB", label = "Manage Drinks",
                    secondaryLabel = "View and edit drink presets", navController = navController,
                    page = "drink_list")
                PageLinkButton(icon = "🍺", label = "Drinking History",
                    secondaryLabel = "View previous drinking sessions", navController = navController,
                    page = "series_list")
            }
        }
        composable("settings") {
            PageWrapper(title = "Settings", onBack = { navController.popBackStack() }) {
                SettingsScreen(drinkService.settingsRepository)
            }
        }
        composable("drink_list") {
            PageWrapper(title = "Drink List", onBack = { navController.popBackStack() }) {
                DrinkListScreen(
                    drinkService.settingsRepository,
                    onEdit = { drink -> navController.navigate("drink_list/${drink.id}") },
                    onAssign = { drink -> navController.navigate("drink_list/${drink.id}/assign") },)
            }
        }
        composable("drink_list/{drinkId}") { backStackEntry ->
            val drinkId = backStackEntry.arguments?.getString("drinkId")!!
            PageWrapper(title = "Edit Drink", onBack = { navController.popBackStack() }) {
                DrinkConfigScreen(navController, drinkService.settingsRepository, drinkId)
            }
        }
        composable("drink_list/{drinkId}/assign") { backStackEntry ->
            val drinkId = backStackEntry.arguments?.getString("drinkId")!!
            AssignTileSlotScreen(
                drinkId = drinkId,
                drinkService = drinkService,
                onBack = { navController.popBackStack() } // Navigate back to drink list
            )
        }
        composable("series_list") {
            PageWrapper(title = "Drinking Events", onBack = { navController.popBackStack() }) {
                DrinkSeriesListScreen(
                    drinkService = drinkService,
                    onDrinkSeriesSelected = { seriesId ->
                        navController.navigate("series_details/${seriesId.id}")
                    }
                )
            }
        }
        composable("series_details/{seriesId}") { backStackEntry ->
            val seriesId = backStackEntry.arguments?.getString("seriesId")!!
            PageWrapper(title = "Drinking Event", onBack = { navController.popBackStack() }) {
                DrinkSeriesScreen(
                    drinkService = drinkService,
                    drinkSeriesID = seriesId,
                )
            }
        }
        composable("icon_picker/{resourcePrefix}/{resourceId}") { backStackEntry ->
            val resourcePrefix = backStackEntry.arguments?.getString("resourcePrefix") ?: "drink"
            val resourceId: Int? = backStackEntry.arguments?.getString("resourceId")?.toIntOrNull()
            PageWrapper(title = "Drink Icon", onBack = { navController.popBackStack() }) {
                IconPickerScreen(
                    resourcePrefix = resourcePrefix,
                    selected = resourceId,
                    onSelect = { selectedResourceId ->
                        // Navigate back with the selected resource ID
                        Log.d("Chose Icon:", selectedResourceId.toString())
                        navController.previousBackStackEntry?.savedStateHandle?.set("resourceId", selectedResourceId)
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

@Composable
fun PageLinkButton(
    icon: String,
    label: String,
    secondaryLabel: String,
    navController: NavController,
    page: String
) {
    Chip(
        icon = { Text(icon) },
        label = { Text(label) },
        secondaryLabel = { Text(secondaryLabel) },
        onClick = { navController.navigate(page) },
        modifier = Modifier
            .fillMaxSize()
    )
}

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun DefaultPreview() {
    WearApp(FakeDrinkService(LocalContext.current))
}