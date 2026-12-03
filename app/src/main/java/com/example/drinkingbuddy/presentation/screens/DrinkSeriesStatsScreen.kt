package com.example.drinkingbuddy.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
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
import android.graphics.DashPathEffect
import android.graphics.Paint
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import com.example.drinkingbuddy.R
import com.patrykandpatrick.vico.core.cartesian.CartesianDrawingContext
import com.patrykandpatrick.vico.core.cartesian.decoration.Decoration
import com.patrykandpatrick.vico.core.cartesian.CartesianMeasuringContext
import com.patrykandpatrick.vico.core.cartesian.axis.Axis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.core.common.Position
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberEnd
import com.example.drinkingbuddy.shared.components.input.resolveDrawableId
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import com.example.drinkingbuddy.shared.components.ScreenWrapper
import com.example.drinkingbuddy.shared.components.input.DisplayDrinkIcon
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
import java.time.Instant
import java.time.ZoneId
import kotlin.math.ceil

private const val MAX_AXIS_LABELS = 3 // more clock labels don't fit across a round screen
private val HH_MM = java.time.format.DateTimeFormatter.ofPattern("HH:mm") // 24h throughout the app

@Composable
fun DrinkSeriesStatsScreen(
    seriesId: String,
    viewModel: DrinkSeriesStatsViewModel = hiltViewModel(),
) {
    LaunchedEffect(seriesId) {
        viewModel.loadStats(seriesId)
    }
    val stats by viewModel.stats.collectAsState()
    val notFound by viewModel.notFound.collectAsState()
    val clock = { instant: Instant -> instant.atZone(ZoneId.systemDefault()).format(HH_MM) }

    val modelProducer = remember { CartesianChartModelProducer() }

    val s = stats ?: run {
        ScreenWrapper(title = if (notFound) "Session not found" else "Loading...") {}
        return
    }

    LaunchedEffect(s) {
        if (s.chartPoints.isNotEmpty()) {
            modelProducer.runTransaction {
                lineSeries { series(x = s.chartPoints.map { it.minutesSinceStart }, y = s.chartPoints.map { it.bac }) }
            }
        }
    }

    // Same unit and precision as the tile: per mille, 2 decimals.
    val peakFormatted = (10 * s.peakBac).toBigDecimal().setScale(2, RoundingMode.HALF_UP).toString()
    val alcoholFormatted = s.totalAlcoholGrams.toBigDecimal().setScale(1, RoundingMode.HALF_UP).toString()

    ScreenWrapper(title = s.dateLabel, initialTopItemIndex = 1) {
        item {
            Text(
                text = "${s.drinkCount} drink${if (s.drinkCount != 1) "s" else ""} · ${alcoholFormatted}g",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
        item {
            val sober = s.soberAt?.let { " · Sober ${clock(it)}" } ?: ""
            Text(
                text = "Peak $peakFormatted‰$sober",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
        if (s.chartPoints.size > 1) {
            item { BacChart(s, modelProducer, clock) }
        }
        // Legend: what was drunk when, in clock time like the chart's axis.
        s.drinkEvents.forEach { event ->
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DisplayDrinkIcon(event.icon, size = 20, tint = Color.White)
                    Text(text = "${clock(event.time)}  ${event.drinkName}", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

/** Chart x (minutes since the chart start) to pixels, as Vico's line layer maps it. shortcut: left-to-right only. */
private fun CartesianDrawingContext.xPx(x: Double): Float =
    layerBounds.left + layerDimensions.startPadding - scroll + ((x - ranges.minX) / ranges.xStep).toFloat() * layerDimensions.xSpacing

/** Chart y (BAC) to pixels. */
private fun CartesianDrawingContext.yPx(y: Double): Float {
    val range = ranges.getYRange(null)
    return layerBounds.bottom - ((y - range.minY) / range.length).toFloat() * layerBounds.height()
}

/**
 * An icon pinned to a point on the curve: [above] puts its bottom 1px above the point (drink icons on
 * the peak each drink caused), otherwise its top 3px below it (the "now" clock, under the curve).
 */
private class CurveIcon(val x: Double, val y: Double, val icon: Drawable, val above: Boolean)

private class CurveIcons(private val icons: List<CurveIcon>, private val sizePx: Int) : Decoration {
    override fun drawOverLayers(context: CartesianDrawingContext) {
        with(context) {
            for (i in icons) {
                if (i.x < ranges.minX || i.x > ranges.maxX) continue
                val px = xPx(i.x).toInt()
                val py = yPx(i.y).toInt()
                // Below the curve, but never below the plot (near BAC 0 the curve runs along the bottom).
                val top = if (i.above) py - 1 - sizePx else minOf(py + 3, layerBounds.bottom.toInt() - sizePx)
                i.icon.setBounds(px - sizePx / 2, top, px + sizePx / 2, top + sizePx)
                i.icon.draw(canvas)
            }
        }
    }
}

/** Right-hand axis labels at exactly the reference levels that fall inside the y range. */
private class ReferenceLevelPlacer(private val levels: List<Double>) : VerticalAxis.ItemPlacer {
    private fun visible(context: CartesianMeasuringContext, position: Axis.Position.Vertical?): List<Double> {
        val range = context.ranges.getYRange(position)
        return levels.filter { it >= range.minY && it <= range.maxY }
    }
    override fun getShiftTopLines(context: CartesianDrawingContext) = false
    override fun getLabelValues(context: CartesianDrawingContext, axisHeight: Float, maxLabelHeight: Float, position: Axis.Position.Vertical) = visible(context, position)
    override fun getWidthMeasurementLabelValues(context: CartesianMeasuringContext, axisHeight: Float, maxLabelHeight: Float, position: Axis.Position.Vertical) = levels
    override fun getHeightMeasurementLabelValues(context: CartesianMeasuringContext, position: Axis.Position.Vertical) = levels
    override fun getLineValues(context: CartesianDrawingContext, axisHeight: Float, maxLabelHeight: Float, position: Axis.Position.Vertical) = visible(context, position)
    override fun getTopLayerMargin(context: CartesianMeasuringContext, verticalLabelPosition: Position.Vertical, maxLabelHeight: Float, maxLineThickness: Float) = 0f
    override fun getBottomLayerMargin(context: CartesianMeasuringContext, verticalLabelPosition: Position.Vertical, maxLabelHeight: Float, maxLineThickness: Float) = 0f
}

/** Room above the highest peak for the drink icon placed on it. */
private const val Y_HEADROOM = 1.3

/** BAC levels marked on the chart: 0.02 / 0.05 (0.2‰ / 0.5‰ driving limits, as the tile's colours), 0.15, 0.3. */
private val ReferenceBacLevels = listOf(0.02, 0.05, 0.15, 0.3)

/** Faint dashed horizontal lines at [levels]; levels above the chart's peak simply aren't drawn. */
private class ReferenceLines(private val levels: List<Double>, density: Float) : Decoration {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(90, 255, 255, 255)
        strokeWidth = 1f * density
        pathEffect = DashPathEffect(floatArrayOf(2f * density, 3f * density), 0f)
    }

    override fun drawUnderLayers(context: CartesianDrawingContext) {
        with(context) {
            val y = ranges.getYRange(null)
            for (level in levels) {
                if (level < y.minY || level > y.maxY) continue
                val py = yPx(level)
                canvas.drawLine(layerBounds.left, py, layerBounds.right, py, paint)
            }
        }
    }
}

/** BAC curve over the whole session in one view: no horizontal scrolling inside the vertical list. */
@Composable
private fun BacChart(s: DrinkSeriesStats, modelProducer: CartesianChartModelProducer, clock: (Instant) -> String) {
    val chartColor = Color(0xFFFF6B35)
    val totalHours = s.chartPoints.last().minutesSinceStart / 60.0
    val stepsPerHour = (60 / CHART_STEP_MINUTES).toInt()
    val labelEveryHours = maxOf(1, ceil(totalHours / MAX_AXIS_LABELS).toInt())
    // Steps from the chart start to the first full hour, so labels read 22:00, 23:00, …
    val startMinute = s.chartStart.atZone(ZoneId.systemDefault()).minute
    val stepsToFullHour = ((60 - startMinute) % 60) / CHART_STEP_MINUTES.toInt()
    // Minutes from the chart start to now; the marker is only drawn while now falls inside the chart.
    val nowMinutes = remember(s) { (Instant.now().toEpochMilli() - s.chartStart.toEpochMilli()) / 60_000.0 }
    val density = LocalDensity.current.density
    val context = LocalContext.current
    val decorations = remember(s, nowMinutes, density) {
        val whiteIcon = { resId: Int -> ContextCompat.getDrawable(context, resId)!!.mutate().apply { setTint(android.graphics.Color.WHITE) } }
        val drinkIcons = s.drinkEvents.map { e ->
            val minutes = (e.time.toEpochMilli() - s.chartStart.toEpochMilli()) / 60_000.0
            CurveIcon(minutes, e.bac, whiteIcon(resolveDrawableId(context, e.icon)), above = true)
        }
        val now = CurveIcon(nowMinutes, s.nowBac, whiteIcon(R.drawable.ic_schedule).apply { alpha = 200 }, above = false)
        listOf(ReferenceLines(ReferenceBacLevels, density), CurveIcons(drinkIcons + now, (12 * density).toInt()))
    }
    // Fixed y range from 0 to a bit above the peak, so the icon on the highest peak stays inside the chart.
    val maxY = maxOf(s.peakBac * Y_HEADROOM, 0.01)
    val rangeProvider = remember(maxY) { CartesianLayerRangeProvider.fixed(minY = 0.0, maxY = maxY) }

    CartesianChartHost(
        chart = rememberCartesianChart(
            rememberLineCartesianLayer(
                lineProvider = LineCartesianLayer.LineProvider.series(
                    LineCartesianLayer.rememberLine(
                        fill = LineCartesianLayer.LineFill.single(fill(chartColor)),
                        areaFill = LineCartesianLayer.AreaFill.single(fill(chartColor.copy(alpha = 0.3f)))
                    )
                ),
                rangeProvider = rangeProvider,
            ),
            // Labels for the reference lines; the lines themselves are the ReferenceLines decoration.
            endAxis = VerticalAxis.rememberEnd(
                line = null,
                label = rememberTextComponent(color = Color.White.copy(alpha = 0.7f), textSize = 9.sp),
                valueFormatter = remember { CartesianValueFormatter { _, y, _ -> "${(y * 10).toBigDecimal().stripTrailingZeros().toPlainString()}‰" } },
                tick = null,
                guideline = null,
                itemPlacer = remember { ReferenceLevelPlacer(ReferenceBacLevels) },
            ),
            bottomAxis = HorizontalAxis.rememberBottom(
                label = rememberTextComponent(color = Color.White, textSize = 11.sp),
                valueFormatter = remember(s.chartStart) {
                    CartesianValueFormatter { _, x, _ -> clock(s.chartStart.plusSeconds(Math.round(x) * 60)) }
                },
                itemPlacer = remember(labelEveryHours, stepsToFullHour) {
                    HorizontalAxis.ItemPlacer.aligned(
                        spacing = { labelEveryHours * stepsPerHour },
                        offset = { stepsToFullHour },
                    )
                },
            ),
            decorations = decorations,
        ),
        modelProducer = modelProducer,
        scrollState = rememberVicoScrollState(scrollEnabled = false),
        zoomState = rememberVicoZoomState(zoomEnabled = false, initialZoom = Zoom.Content),
        modifier = Modifier.fillMaxWidth().height(110.dp).padding(horizontal = 12.dp),
    )
}
