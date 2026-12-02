package com.example.drinkingbuddy.presentation.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.wear.compose.foundation.pager.HorizontalPager
import androidx.wear.compose.foundation.pager.rememberPagerState
import androidx.wear.compose.material3.HorizontalPageIndicator
import androidx.wear.compose.material3.ConfirmationDialogDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SuccessConfirmationDialog
import androidx.wear.compose.material3.confirmationDialogCurvedText
import com.example.drinkingbuddy.presentation.screens.settings.SettingsScreen
import com.example.drinkingbuddy.shared.components.input.DisplayDrinkIcon
import kotlinx.coroutines.launch

const val PAGE_SETTINGS = 0
const val PAGE_DRINKS = 1
const val PAGE_HISTORY = 2

@Composable
fun HomeScreen(
    navController: NavController,
    initialPage: Int = PAGE_DRINKS,
) {
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { 3 })
    val scope = rememberCoroutineScope()
    // Incremented each time a drink is logged so DrinkSeriesListScreen refreshes.
    var historyRefreshTrigger by remember { mutableIntStateOf(0) }
    var loggedDrinkName by remember { mutableStateOf("") }
    var showLogged by remember { mutableStateOf(false) }

    // ── Banner icons — defined once here so they can be passed as neighbour
    //    hints to the adjacent pages without creating new lambda instances.
    val historyBanner: @Composable () -> Unit = {
        Icon(imageVector = Icons.Default.DateRange, contentDescription = "History")
    }
    val settingsBanner: @Composable () -> Unit = {
        Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings")
    }
    val drinksBanner: @Composable () -> Unit = {
        DisplayDrinkIcon("drink001", size = 24, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = 1,
        ) { page ->
            when (page) {
                PAGE_SETTINGS -> SettingsScreen(
                    rightNeighbourIcon  = drinksBanner,
                    onRightNeighbourTap = { scope.launch { pagerState.animateScrollToPage(PAGE_DRINKS) } },
                )
                PAGE_DRINKS -> DrinksScreen(
                    leftNeighbourIcon   = settingsBanner,
                    rightNeighbourIcon  = historyBanner,
                    onLeftNeighbourTap  = { scope.launch { pagerState.animateScrollToPage(PAGE_SETTINGS) } },
                    onRightNeighbourTap = { scope.launch { pagerState.animateScrollToPage(PAGE_HISTORY) } },
                    onLogDrink = { drink ->
                        loggedDrinkName = drink.name
                        showLogged = true
                        historyRefreshTrigger++
                        scope.launch { pagerState.animateScrollToPage(PAGE_HISTORY) }
                    },
                    onEditDrink = { drink -> navController.navigate("drink_list/${drink.id}") },
                    onQuickAdd  = { navController.navigate("quick_add_drink") },
                    onAssignToTile = { drink -> navController.navigate("drink_list/${drink.id}/assign") },
                )
                PAGE_HISTORY -> DrinkSeriesListScreen(
                    leftNeighbourIcon   = drinksBanner,
                    rightNeighbourIcon  = null,
                    onLeftNeighbourTap  = { scope.launch { pagerState.animateScrollToPage(PAGE_DRINKS) } },
                    onNavigateToStats   = { seriesId -> navController.navigate("series_stats/$seriesId") },
                    refreshTrigger      = historyRefreshTrigger,
                )
            }
        }

        // Horizontal page indicator — 3 dots showing current position in the pager
        HorizontalPageIndicator(
            pagerState = pagerState,
            modifier   = Modifier.align(Alignment.BottomCenter)
        )
    }

    val confirmStyle = ConfirmationDialogDefaults.curvedTextStyle
    SuccessConfirmationDialog(
        visible = showLogged,
        onDismissRequest = { showLogged = false },
        curvedText = { confirmationDialogCurvedText("$loggedDrinkName logged", confirmStyle) },
        durationMillis = 2000, // default is 4 s; a quick tick is enough here
    )
}
