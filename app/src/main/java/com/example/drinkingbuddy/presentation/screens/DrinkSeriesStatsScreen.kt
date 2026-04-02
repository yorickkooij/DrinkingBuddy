package com.example.drinkingbuddy.presentation.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import com.example.drinkingbuddy.shared.components.ScreenWrapper
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.common.fill
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import com.patrykandpatrick.vico.core.cartesian.layer.LineCartesianLayer
import java.math.RoundingMode

@Composable
fun DrinkSeriesStatsScreen(
    seriesId: String,
    viewModel: DrinkSeriesStatsViewModel = hiltViewModel()
) {
    LaunchedEffect(seriesId) {
        viewModel.loadStats(seriesId)
    }
    val stats by viewModel.stats.collectAsState()

    val modelProducer = remember { CartesianChartModelProducer() }

    stats?.let { s ->
        LaunchedEffect(s) {
            if (s.chartPoints.isNotEmpty()) {
                modelProducer.runTransaction {
                    lineSeries {
                        series(
                            x = s.chartPoints.map { it.minutesSinceStart },
                            y = s.chartPoints.map { it.bac }
                        )
                    }
                }
            }
        }

        val peakFormatted = s.peakBac.toBigDecimal().setScale(3, RoundingMode.HALF_UP).toString()
        val alcoholFormatted = s.totalAlcoholGrams.toBigDecimal().setScale(1, RoundingMode.HALF_UP).toString()
        val hoursFormatted = s.hoursUntilSober.toBigDecimal().setScale(1, RoundingMode.HALF_UP).toString()

        ScreenWrapper(title = s.dateLabel) {
            item {
                Text(
                    text = "${s.drinkCount} drink${if (s.drinkCount != 1) "s" else ""} · ${alcoholFormatted}g alcohol",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
            item {
                Text(
                    text = "Peak BAC: $peakFormatted% · Sober in ${hoursFormatted}h",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
            item {
                val chartColor = Color(0xFFFF6B35)
                CartesianChartHost(
                    chart = rememberCartesianChart(
                        rememberLineCartesianLayer(
                            lineProvider = LineCartesianLayer.LineProvider.series(
                                LineCartesianLayer.rememberLine(
                                    fill = LineCartesianLayer.LineFill.single(fill(chartColor)),
                                    areaFill = LineCartesianLayer.AreaFill.single(
                                        fill(chartColor.copy(alpha = 0.3f))
                                    )
                                )
                            )
                        ),
                        startAxis = VerticalAxis.rememberStart(),
                        bottomAxis = HorizontalAxis.rememberBottom(),
                    ),
                    modelProducer = modelProducer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .padding(horizontal = 4.dp),
                )
            }
        }
    } ?: run {
        ScreenWrapper(title = "Loading...") {}
    }
}

