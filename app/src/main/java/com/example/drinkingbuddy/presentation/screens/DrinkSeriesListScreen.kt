package com.example.drinkingbuddy.presentation.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.drinkingbuddy.shared.components.GroupPosition
import com.example.drinkingbuddy.shared.components.MonthHeaderChip
import com.example.drinkingbuddy.shared.components.ScreenWrapper
import com.example.drinkingbuddy.shared.components.SwipableDrinkRegistrationChip
import com.example.drinkingbuddy.shared.components.SwipableSeriesSummary
import com.example.drinkingbuddy.shared.components.groupConnector

@Composable
fun DrinkSeriesListScreen(
    onNavigateToStats: (seriesId: String) -> Unit = {},
    viewModel: DrinkSeriesListViewModel = hiltViewModel()
) {
    val groupedByMonth by viewModel.groupedByMonth.collectAsState()
    val activeSession by viewModel.activeSession.collectAsState()

    ScreenWrapper(title = "Drinking Events", itemSpacing = 0.dp) {

        if (activeSession == null && groupedByMonth.isEmpty()) {
            item {
                Text(
                    text = "No drinking events yet.\nYour history will appear here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 16.dp, start = 16.dp, end = 16.dp)
                )
            }
        }

        // Active session pinned above all month groups
        activeSession?.let { session ->
            val seriesId = session.series.id
            val isExpanded = viewModel.expandedSessions[seriesId] ?: false
            val drinkCount = session.series.drinks.size

            item(key = "active_session") {
                val mod = Modifier.padding(top = 4.dp).then(
                    if (isExpanded && drinkCount > 0) Modifier.groupConnector(GroupPosition.TOP) else Modifier
                )
                SwipableSeriesSummary(
                    session = session,
                    isExpanded = isExpanded,
                    isActive = true,
                    onClick = { viewModel.toggleSession(seriesId) },
                    onDeleteAction = { viewModel.deleteSession(it) },
                    onChartAction = { onNavigateToStats(it.series.id) },
                    modifier = mod
                )
            }

            if (isExpanded) {
                session.series.drinks.forEachIndexed { drinkIndex, drinkReg ->
                    val isLast = drinkIndex == drinkCount - 1
                    val position = if (isLast) GroupPosition.BOTTOM else GroupPosition.MIDDLE
                    item(key = "active_drink_$drinkIndex") {
                        SwipableDrinkRegistrationChip(
                            drinkRegistration = drinkReg,
                            onDeleteAction = { viewModel.deleteDrink(session, it) },
                            modifier = Modifier.groupConnector(position)
                        )
                    }
                }
            }
        }

        // Historical sessions grouped by month
        groupedByMonth.forEach { (monthKey, sessions) ->
            val isMonthExpanded = viewModel.expandedMonths[monthKey] ?: false

            item(key = "month_$monthKey") {
                MonthHeaderChip(
                    modifier = Modifier.padding(top = 4.dp),
                    monthLabel = monthKey,
                    sessionCount = sessions.size,
                    isExpanded = isMonthExpanded,
                    onClick = { viewModel.toggleMonth(monthKey) }
                )
            }

            if (isMonthExpanded) {
                sessions.forEachIndexed { sessionIndex, session ->
                    val seriesId = session.series.id
                    val isSessionExpanded = viewModel.expandedSessions[seriesId] ?: false
                    val drinkCount = session.series.drinks.size

                    item(key = "session_${monthKey}_$sessionIndex") {
                        val sessionModifier = Modifier.padding(top = 4.dp).then(
                            if (isSessionExpanded && drinkCount > 0) Modifier.groupConnector(GroupPosition.TOP) else Modifier
                        )
                        SwipableSeriesSummary(
                            session = session,
                            isExpanded = isSessionExpanded,
                            isActive = false,
                            onClick = { viewModel.toggleSession(seriesId) },
                            onDeleteAction = { viewModel.deleteSession(it) },
                            onChartAction = { onNavigateToStats(it.series.id) },
                            modifier = sessionModifier
                        )
                    }

                    if (isSessionExpanded) {
                        session.series.drinks.forEachIndexed { drinkIndex, drinkReg ->
                            val isLast = drinkIndex == drinkCount - 1
                            val position = if (isLast) GroupPosition.BOTTOM else GroupPosition.MIDDLE
                            item(key = "drink_${monthKey}_${sessionIndex}_$drinkIndex") {
                                SwipableDrinkRegistrationChip(
                                    drinkRegistration = drinkReg,
                                    onDeleteAction = { viewModel.deleteDrink(session, it) },
                                    modifier = Modifier.groupConnector(position)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}