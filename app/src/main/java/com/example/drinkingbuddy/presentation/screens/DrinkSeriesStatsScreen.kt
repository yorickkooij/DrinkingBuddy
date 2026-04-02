package com.example.drinkingbuddy.presentation.screens

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.ColorMatrix
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import com.example.drinkingbuddy.shared.components.ScreenWrapper
import com.example.drinkingbuddy.shared.components.input.DisplayDrinkIcon
import com.example.drinkingbuddy.shared.components.input.resolveDrawableId
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoZoomState
import com.patrykandpatrick.vico.compose.common.component.rememberTextComponent
import com.patrykandpatrick.vico.compose.common.fill
import com.patrykandpatrick.vico.core.cartesian.Zoom
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.CartesianValueFormatter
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

        // Format bottom axis as real clock time (HH:mm)
        val startMinuteOfDay = s.firstDrinkMinuteOfDay
        val hourFormatter = CartesianValueFormatter { _, value, _ ->
            val totalMinutes = (startMinuteOfDay + (value * 60).toInt()) % (24 * 60)
            val h = totalMinutes / 60
            val m = totalMinutes % 60
            "%02d:%02d".format(h, m)
        }

        val chartColor = Color(0xFFFF6B35)
        val axisLabelColor = Color.White

        // Prepare drink event icon ImageBitmaps for the chart overlay
        val context = LocalContext.current
        val density = LocalDensity.current
        val iconSizeDp = 14
        val iconSizePx = with(density) { iconSizeDp.dp.toPx() }.toInt()
        val drinkEventMarkers = remember(s.drinkEvents, iconSizePx) {
            s.drinkEvents.map { event ->
                val resId = resolveDrawableId(context, event.icon)
                val drawable = ResourcesCompat.getDrawable(context.resources, resId, context.theme)
                val bitmap = drawable?.toBitmap(iconSizePx, iconSizePx)
                    ?: Bitmap.createBitmap(iconSizePx, iconSizePx, Bitmap.Config.ARGB_8888)
                // Tint to white
                val whiteBitmap = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
                val canvas = AndroidCanvas(whiteBitmap)
                val paint = Paint().apply {
                    colorFilter = ColorMatrixColorFilter(ColorMatrix().apply {
                        set(floatArrayOf(
                            0f, 0f, 0f, 0f, 255f,
                            0f, 0f, 0f, 0f, 255f,
                            0f, 0f, 0f, 0f, 255f,
                            0f, 0f, 0f, 1f, 0f
                        ))
                    })
                }
                canvas.drawBitmap(bitmap, 0f, 0f, paint)
                Triple(event.hoursSinceStart, event.bacAtEvent, whiteBitmap.asImageBitmap())
            }
        }

        // Compute data ranges for icon positioning
        val xMin = s.chartPoints.minOf { it.minutesSinceStart }
        val xMax = s.chartPoints.maxOf { it.minutesSinceStart }
        val yMin = 0.0
        val yMax = s.chartPoints.maxOf { it.bac }
        val totalHours = xMax - xMin

        // Zoom: target ~2 hours visible at a time on a watch screen.
        // Vico's default spacing per data point is wide; 0.25 compresses ~4x to show ~2h.
        val targetHoursVisible = 2.0
        val zoomFactor = if (totalHours > targetHoursVisible)
            (totalHours / targetHoursVisible).toFloat() * 0.25f
        else 0.25f

        ScreenWrapper(title = s.dateLabel, initialTopItemIndex = 1) {
            item {
                Text(
                    text = "${s.drinkCount} drink${if (s.drinkCount != 1) "s" else ""} · ${alcoholFormatted}g",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
            item {
                Text(
                    text = "Peak: $peakFormatted‰ · Sober: ${hoursFormatted}h",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
            item {
                val segmentsPer15Min = 3
                val offsetToNextQuarter = ((15 - (s.firstDrinkMinuteOfDay % 15)) % 15) / 5

                val scrollState = rememberVicoScrollState(scrollEnabled = true)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                ) {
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
                            bottomAxis = HorizontalAxis.rememberBottom(
                                label = rememberTextComponent(
                                    color = axisLabelColor,
                                    textSize = 9.sp,
                                ),
                                guideline = null,
                                valueFormatter = hourFormatter,
                                itemPlacer = remember(offsetToNextQuarter) {
                                    HorizontalAxis.ItemPlacer.aligned(
                                        spacing = { segmentsPer15Min },
                                        offset = { offsetToNextQuarter },
                                    )
                                },
                            ),
                        ),
                        modelProducer = modelProducer,
                        scrollState = scrollState,
                        zoomState = rememberVicoZoomState(
                            zoomEnabled = false,
                            initialZoom = remember(zoomFactor) { Zoom { _, _, _ -> zoomFactor } },
                        ),
                        modifier = Modifier.fillMaxSize(),
                    )

                    // Overlay drink icons on the chart, synchronized with scroll
                    if (xMax > xMin && yMax > yMin) {
                        val bottomAxisHeightPx = with(density) { 18.dp.toPx() }
                        val iconDrawSize = with(density) { iconSizeDp.dp.toPx() }

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val scrollOffset = scrollState.value
                            val chartHeight = size.height - bottomAxisHeightPx
                            val contentWidth = size.width * zoomFactor

                            translate(-scrollOffset) {
                                for ((xVal, yVal, imageBitmap) in drinkEventMarkers) {
                                    if (chartHeight <= 0) continue
                                    val dataFractionX = ((xVal - xMin) / (xMax - xMin)).toFloat()
                                    val dataFractionY = ((yVal - yMin) / (yMax - yMin)).toFloat()
                                    val px = dataFractionX * contentWidth
                                    val py = chartHeight * (1f - dataFractionY)

                                    // Draw a small white circle as fallback indicator
                                    drawCircle(
                                        color = Color.White,
                                        radius = 4.dp.toPx(),
                                        center = androidx.compose.ui.geometry.Offset(px, py)
                                    )

                                    // Draw icon centered at the data point
                                    val halfIcon = iconDrawSize / 2f
                                    drawImage(
                                        image = imageBitmap,
                                        dstOffset = IntOffset(
                                            (px - halfIcon).toInt(),
                                            (py - iconDrawSize).toInt()
                                        ),
                                        dstSize = IntSize(
                                            iconDrawSize.toInt(),
                                            iconDrawSize.toInt()
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
            // Drink event legend below the chart
            s.drinkEvents.forEach { event ->
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DisplayDrinkIcon(event.icon, size = 20, tint = Color.White)
                        val timeLabel = run {
                            val h = event.hoursSinceStart.toInt()
                            val m = ((event.hoursSinceStart - h) * 60).toInt()
                            if (h == 0) "${m}min" else "${h}h${if (m > 0) "${m}" else ""}"
                        }
                        Text(
                            text = "+$timeLabel  ${event.drinkName}",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        }
    } ?: run {
        ScreenWrapper(title = "Loading...") {}
    }
}

