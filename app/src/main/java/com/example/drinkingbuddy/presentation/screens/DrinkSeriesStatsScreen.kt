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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
    viewModel: DrinkSeriesStatsViewModel = hiltViewModel(),
    showLegend: Boolean = true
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
        // Use a fixed pixel size for the icon bitmap (not density-scaled)
        // so drawImage renders it at exactly this size in the DrawScope
        val iconBitmapSize = 28 // fixed pixels — renders as ~14dp on 2x screens
        val drinkEventMarkers = remember(s.drinkEvents) {
            s.drinkEvents.map { event ->
                val resId = resolveDrawableId(context, event.icon)
                val drawable = ResourcesCompat.getDrawable(context.resources, resId, context.theme)
                val bitmap = drawable?.toBitmap(iconBitmapSize, iconBitmapSize)
                    ?: Bitmap.createBitmap(iconBitmapSize, iconBitmapSize, Bitmap.Config.ARGB_8888)
                // Tint to white
                val whiteBitmap = Bitmap.createBitmap(iconBitmapSize, iconBitmapSize, Bitmap.Config.ARGB_8888)
                whiteBitmap.density = Bitmap.DENSITY_NONE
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
                // Also strip density from source to avoid scaling during drawBitmap
                bitmap.density = Bitmap.DENSITY_NONE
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

        // Zoom: target ~4 hours visible at a time on a watch screen.
        // Vico's default spacing per data point is wide; 0.25 compresses ~4x to show ~2h.
        val targetHoursVisible = 4.0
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
                    text = "BAC peak: $peakFormatted‰ · Sober: ${hoursFormatted}h",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
            item {
                val segmentsPer30Min = 6
                val offsetToNextHalfHour = ((30 - (s.firstDrinkMinuteOfDay % 30)) % 30) / 5

                val scrollState = rememberVicoScrollState(scrollEnabled = true)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .graphicsLayer(clip = false)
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
                                itemPlacer = remember(offsetToNextHalfHour) {
                                    HorizontalAxis.ItemPlacer.aligned(
                                        spacing = { segmentsPer30Min },
                                        offset = { offsetToNextHalfHour },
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

                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer(clip = false)
                        ) {
                            val scrollOffset = scrollState.value
                            val chartHeight = size.height - bottomAxisHeightPx
                            // Actual content width = viewport + max scroll distance
                            val contentWidth = size.width + scrollState.maxValue

                            val guidelineColor = Color.White.copy(alpha = 0.3f)
                            val dottedEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))

                            translate(-scrollOffset) {
                                // First 30-min mark at or after xMin aligned to clock
                                val firstMarkMinute = ((s.firstDrinkMinuteOfDay / 30) + 1) * 30
                                val firstMarkHour = (firstMarkMinute - s.firstDrinkMinuteOfDay) / 60.0
                                var markHour = firstMarkHour
                                while (markHour <= xMax) {
                                    if (markHour >= xMin) {
                                        val fraction = ((markHour - xMin) / (xMax - xMin)).toFloat()
                                        val px = fraction * contentWidth
                                        val clockMinute = (s.firstDrinkMinuteOfDay + (markHour * 60).toInt()) % (24 * 60)
                                        val isOnTheHour = clockMinute % 60 == 0

                                        drawLine(
                                            color = guidelineColor,
                                            start = Offset(px, 0f),
                                            end = Offset(px, chartHeight),
                                            strokeWidth = if (isOnTheHour) 2f else 1f,
                                            pathEffect = if (isOnTheHour) null else dottedEffect
                                        )
                                    }
                                    markHour += 0.5
                                }

                                // Draw drink event icons
                                for ((xVal, yVal, imageBitmap) in drinkEventMarkers) {
                                    if (chartHeight <= 0) continue
                                    val dataFractionX = ((xVal - xMin) / (xMax - xMin)).toFloat()
                                    val dataFractionY = ((yVal - yMin) / (yMax - yMin)).toFloat()
                                    val px = dataFractionX * contentWidth
                                    val py = chartHeight * (1f - dataFractionY)

                                    // Draw icon above the data point using simple topLeft overload
                                    drawImage(
                                        image = imageBitmap,
                                        topLeft = Offset(
                                            px + iconBitmapSize / 2f, // center horizontally on data point
                                            py + iconBitmapSize / 3f
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
            // Drink event legend below the chart
            if (showLegend) {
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

        }
    } ?: run {
        ScreenWrapper(title = "Loading...") {}
    }
}

