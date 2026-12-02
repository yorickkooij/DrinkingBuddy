package com.example.drinkingbuddy.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import com.example.drinkingbuddy.shared.components.GroupPosition
import com.example.drinkingbuddy.shared.components.MonthHeaderChip
import com.example.drinkingbuddy.shared.components.HeaderToScreenCentreOffset
import com.example.drinkingbuddy.shared.components.PagerPage
import com.example.drinkingbuddy.shared.components.SwipableDrinkRegistrationChip
import com.example.drinkingbuddy.shared.components.SwipableSeriesSummary
import com.example.drinkingbuddy.shared.components.groupConnector
import java.time.Instant
import java.time.temporal.ChronoUnit

@Composable
fun DrinkSeriesListScreen(
    leftNeighbourIcon: (@Composable () -> Unit)? = null,
    rightNeighbourIcon: (@Composable () -> Unit)? = null,
    onLeftNeighbourTap: (() -> Unit)? = null,
    onRightNeighbourTap: (() -> Unit)? = null,
    onNavigateToStats: (seriesId: String) -> Unit = {},
    /** Increment this to trigger a data refresh (e.g. after a drink is logged). */
    refreshTrigger: Int = 0,
    viewModel: DrinkSeriesListViewModel = hiltViewModel()
) {
    val groupedByMonth by viewModel.groupedByMonth.collectAsState()
    val activeSession by viewModel.activeSession.collectAsState()

    // Re-load whenever the parent signals that new data may be available.
    LaunchedEffect(refreshTrigger) {
        viewModel.refresh()
    }

    PagerPage(
        bannerIcon = { Icon(imageVector = Icons.Default.DateRange, contentDescription = "History") },
        leftNeighbourIcon = leftNeighbourIcon,
        rightNeighbourIcon = rightNeighbourIcon,
        onLeftNeighbourTap = onLeftNeighbourTap,
        onRightNeighbourTap = onRightNeighbourTap,
        itemSpacing = 0.dp,
        header = {
            // Title at the same height as the other pages' titles; the rest is offset down so it is
            // centred on the screen, level with the edge indicators.
            val session = activeSession
            Text(
                text = if (session != null) "Active session" else "No active session",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = (LocalConfiguration.current.screenHeightDp * 0.15f).dp),
            )
            if (session != null) {
                // ── Active session overview ────────────────────────────────
                val bac           = session.estimateBac()
                val drinkCount    = session.series.drinks.size
                val units         = session.series.totalAlcoholUnits()
                val soberAt       = session.estimatedSoberAt()
                val minsRemaining = Instant.now()
                    .until(soberAt, ChronoUnit.MINUTES)
                    .coerceAtLeast(0)
                val soberText = when {
                    minsRemaining == 0L          -> "Sober now"
                    minsRemaining < 60           -> "Sober in ${minsRemaining}m"
                    else                         -> {
                        val h = minsRemaining / 60
                        val m = minsRemaining % 60
                        if (m == 0L) "Sober in ${h}h" else "Sober in ${h}h ${m}m"
                    }
                }

                Column(
                    modifier = Modifier.offset(y = HeaderToScreenCentreOffset),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "${"%.2f".format(bac)}‰",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "$drinkCount drinks · ${"%.1f".format(units)} units",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = soberText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                // ── No active session ──────────────────────────────────────
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth().offset(y = HeaderToScreenCentreOffset),
                ) {
                    Text(
                        text = "Swipe to Drinks and\nlog a drink to start",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        },
    ) {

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
                    item(key = "active_drink_${drinkReg.id}") {
                        SwipableDrinkRegistrationChip(
                            drinkRegistration = drinkReg,
                            onDeleteAction = { viewModel.deleteDrink(session, it) },
                            modifier = Modifier.groupConnector(position)
                        )
                    }
                }
            }
        }

        // Historical sessions grouped by month. Rows are keyed by id, not position, so a row's
        // swipe/undo state never passes to the row that moves up after a delete.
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

                    item(key = "session_$seriesId") {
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
                            item(key = "drink_${drinkReg.id}") {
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