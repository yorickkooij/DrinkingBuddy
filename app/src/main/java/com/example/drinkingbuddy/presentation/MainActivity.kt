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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import androidx.wear.tooling.preview.devices.WearDevices
import com.example.drinkingbuddy.presentation.screens.DrinkListScreen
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
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp)
                    ) {
                        Text(
                            text = "Drinking Buddy",
                            style = MaterialTheme.typography.titleSmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter)
                                .padding(top = 24.dp)
                        )
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Button(
                                    modifier = Modifier.weight(1f),
                                    onClick = { navController.navigate("register_drink") },
                                    label = { Text("Register Drink") },
                                    // icon = { Text("🍺") }
                                )
                                Button(
                                    modifier = Modifier.weight(1f),
                                    onClick = { navController.navigate("drink_list") },
                                    label = { Text("Manage Drinks") },
                                    // icon = { Text("📋") }
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Button(
                                    modifier = Modifier.weight(1f),
                                    onClick = { navController.navigate("series_list") },
                                    label = { Text("History") },
                                    // icon = { Text("📈") }
                                )
                                Button(
                                    modifier = Modifier.weight(1f),
                                    onClick = { navController.navigate("settings") },
                                    label = { Text("Settings") },
                                    // icon = { Text("⚙") }
                                )
                            }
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


@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun DefaultPreview() {
    WearApp()
}