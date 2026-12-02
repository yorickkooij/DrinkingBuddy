package com.example.drinkingbuddy.presentation

import AssignTileSlotScreen
import android.R.style.Theme_DeviceDefault
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.ConfirmationDialogDefaults
import androidx.wear.compose.material3.SuccessConfirmationDialog
import androidx.wear.compose.material3.confirmationDialogCurvedText
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import androidx.wear.tooling.preview.devices.WearDevices
import com.example.drinkingbuddy.presentation.screens.ColorPickerScreen
import com.example.drinkingbuddy.presentation.screens.HomeScreen
import com.example.drinkingbuddy.presentation.screens.PAGE_DRINKS
import com.example.drinkingbuddy.presentation.screens.PAGE_SETTINGS
import com.example.drinkingbuddy.presentation.screens.QuickAddDrinkScreen
import com.example.drinkingbuddy.presentation.screens.DrinkSeriesStatsScreen
import com.example.drinkingbuddy.presentation.screens.IconPickerScreen
import com.example.drinkingbuddy.presentation.screens.settings.DrinkConfigScreen
import com.example.drinkingbuddy.presentation.theme.DrinkingBuddyTheme
import com.example.drinkingbuddy.shared.repositories.IDrinkSettingsRepository
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var settingsRepo: IDrinkSettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        setTheme(Theme_DeviceDefault)
        var ready = false
        splash.setKeepOnScreenCondition { !ready }
        lifecycleScope.launch {
            // The very first launch opens on Settings; after that, on the Drinks page.
            val firstLaunch = !settingsRepo.loadSettings().onboarded
            if (firstLaunch) settingsRepo.updateSettings { it.copy(onboarded = true) }
            setContent { WearApp(initialPage = if (firstLaunch) PAGE_SETTINGS else PAGE_DRINKS) }
            ready = true
        }
    }
}

@Composable
fun WearApp(initialPage: Int = PAGE_DRINKS) {
    val navController = rememberSwipeDismissableNavController()
    val onNavigateBack: () -> Unit = { navController.popBackStack() }

    DrinkingBuddyTheme {
        AppScaffold {
            SwipeDismissableNavHost(navController = navController, startDestination = "main_screen") {

                // ── Pager root (Settings / Drinks / History) ──────────────────────────
                composable("main_screen") {
                    HomeScreen(navController = navController, initialPage = initialPage)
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
                    var added by remember { mutableStateOf(false) }
                    QuickAddDrinkScreen(onAdd = { added = true })
                    val confirmStyle = ConfirmationDialogDefaults.curvedTextStyle
                    SuccessConfirmationDialog(
                        visible = added,
                        onDismissRequest = { if (added) { added = false; onNavigateBack() } }, // once: a second pop would empty the stack
                        curvedText = { confirmationDialogCurvedText("Drink added", confirmStyle) },
                        durationMillis = 2000, // default is 4 s; a quick tick is enough here
                    )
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