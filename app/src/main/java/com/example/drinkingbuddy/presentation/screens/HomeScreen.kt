package com.example.drinkingbuddy.presentation.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.wear.compose.foundation.pager.HorizontalPager
import androidx.wear.compose.foundation.pager.rememberPagerState
import androidx.wear.compose.material3.HorizontalPageIndicator
import androidx.wear.compose.material3.Icon
import com.example.drinkingbuddy.presentation.screens.settings.SettingsScreen
import com.example.drinkingbuddy.shared.components.input.DisplayDrinkIcon
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    navController: NavController,
    context: Context,
    initialPage: Int = 1,
) {
    // Settings (page 1) is the default landing page — it has the app header
    // with neighbour indicators pointing at History (left) and Drinks (right).
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { 3 })
    val scope = rememberCoroutineScope()
    // Incremented each time a drink is logged so DrinkSeriesListScreen refreshes.
    var historyRefreshTrigger by remember { mutableIntStateOf(0) }

    // ── Banner icons — defined once here so they can be passed as neighbour
    //    hints to the adjacent pages without creating new lambda instances.
    val historyBanner: @Composable () -> Unit = {
        Icon(imageVector = Icons.Default.DateRange, contentDescription = "History")
    }
    val settingsBanner: @Composable () -> Unit = {
        Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings")
    }
    val drinksBanner: @Composable () -> Unit = {
        DisplayDrinkIcon("drink001", size = 24, tint = Color.White)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = 1,
        ) { page ->
            when (page) {
                // Page 0 — History
                0 -> DrinkSeriesListScreen(
                    leftNeighbourIcon   = null,
                    rightNeighbourIcon  = settingsBanner,
                    onLeftNeighbourTap  = null,
                    onRightNeighbourTap = { scope.launch { pagerState.animateScrollToPage(1) } },
                    onNavigateToStats   = { seriesId -> navController.navigate("series_stats/$seriesId") },
                    refreshTrigger      = historyRefreshTrigger,
                )
                // Page 1 — Settings (default landing page, has the app header)
                1 -> SettingsScreen(
                    leftNeighbourIcon   = historyBanner,
                    rightNeighbourIcon  = drinksBanner,
                    onLeftNeighbourTap  = { scope.launch { pagerState.animateScrollToPage(0) } },
                    onRightNeighbourTap = { scope.launch { pagerState.animateScrollToPage(2) } },
                )
                // Page 2 — Drinks (log + manage)
                2 -> DrinksScreen(
                    leftNeighbourIcon   = settingsBanner,
                    rightNeighbourIcon  = null,
                    onLeftNeighbourTap  = { scope.launch { pagerState.animateScrollToPage(1) } },
                    onRightNeighbourTap = null,
                    onLogDrink = { drink ->
                        Toast.makeText(context, "${drink.name} logged ✓", Toast.LENGTH_SHORT).show()
                        historyRefreshTrigger++
                        scope.launch { pagerState.animateScrollToPage(0) }
                    },
                    onEditDrink = { drink -> navController.navigate("drink_list/${drink.id}") },
                    onQuickAdd  = { navController.navigate("quick_add_drink") }
                )
            }
        }

        // Horizontal page indicator — 3 dots showing current position in the pager
        HorizontalPageIndicator(
            pagerState = pagerState,
            modifier   = Modifier.align(Alignment.BottomCenter)
        )
    }
}
