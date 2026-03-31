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
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.Text
import androidx.wear.tooling.preview.devices.WearDevices
import com.example.drinkingbuddy.presentation.screens.DrinkListScreen
import com.example.drinkingbuddy.presentation.screens.QuickAddDrinkScreen
import com.example.drinkingbuddy.presentation.screens.DrinkRegisterScreen
import com.example.drinkingbuddy.presentation.screens.DrinkSeriesScreen
import com.example.drinkingbuddy.presentation.screens.DrinkSeriesListScreen
import com.example.drinkingbuddy.presentation.screens.IconPickerScreen
import com.example.drinkingbuddy.presentation.screens.settings.DrinkConfigScreen
import com.example.drinkingbuddy.presentation.screens.settings.SettingsScreen
import com.example.drinkingbuddy.presentation.theme.DrinkingBuddyTheme
import com.example.drinkingbuddy.shared.components.ScreenWrapper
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
                    ScreenWrapper(title = "Drinking Buddy") {
                        item {
                            PageLinkButton(icon = "⚙", label = "Settings",
                                secondaryLabel = "Set your preferences here", navController = navController,
                                page = "settings")
                        }
                        item {
                            PageLinkButton(icon = "\uD83D\uDCCB", label = "Manage Drinks",
                                secondaryLabel = "View and edit drink presets", navController = navController,
                                page = "drink_list")
                        }
                        item {
                            PageLinkButton(icon = "\uD83D\uDCC8", label = "Drinking History",
                                secondaryLabel = "View previous drinking sessions", navController = navController,
                                page = "series_list")
                        }
                        item {
                            PageLinkButton(icon = "\uD83C\uDF7A", label = "Register Drink",
                                secondaryLabel = "Quickly log a drink", navController = navController,
                                page = "register_drink")
                        }
                    }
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
                        onDrinkSeriesSelected = { session ->
                            navController.navigate("series_list/${session.series.id}")
                        }
                    )
                }
                composable("series_list/{seriesId}") { backStackEntry ->
                    val seriesId = backStackEntry.arguments?.getString("seriesId")!!
                    DrinkSeriesScreen(drinkSeriesID = seriesId)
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
                composable("icon_picker/{resourcePrefix}/{resourceId}") { backStackEntry ->
                    val resourcePrefix = backStackEntry.arguments?.getString("resourcePrefix") ?: "drink"
                    val resourceId: Int? = backStackEntry.arguments?.getString("resourceId")?.toIntOrNull()
                    IconPickerScreen(
                        resourcePrefix = resourcePrefix,
                        selected = resourceId,
                        onSelect = { selectedResourceId ->
                            Log.d("Chose Icon:", selectedResourceId.toString())
                            navController.previousBackStackEntry?.savedStateHandle?.set("resourceId", selectedResourceId)
                            onNavigateBack()
                        }
                    )
                }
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
    Button(
        icon = { Text(icon) },
        label = { Text(label) },
        secondaryLabel = { Text(secondaryLabel) },
        onClick = { navController.navigate(page) },
        modifier = Modifier.fillMaxSize()
    )
}

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun DefaultPreview() {
    WearApp()
}