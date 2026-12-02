package com.example.drinkingbuddy.tile

import android.annotation.SuppressLint
import android.content.Context
import androidx.wear.protolayout.material.Button
import androidx.wear.tiles.tooling.preview.Preview
import androidx.wear.tiles.tooling.preview.TilePreviewData
import androidx.wear.tooling.preview.devices.WearDevices
import com.example.drinkingbuddy.RegisterDrinkActivity
import com.example.drinkingbuddy.shared.models.DrinkModel
import com.example.drinkingbuddy.shared.models.DrinkSession
import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.google.android.horologist.tiles.SuspendingTileService
import androidx.wear.protolayout.ActionBuilders.AndroidActivity
import androidx.wear.protolayout.ActionBuilders.AndroidStringExtra
import androidx.wear.protolayout.ActionBuilders.LaunchAction
import androidx.wear.protolayout.ColorBuilders.ColorProp
import androidx.wear.protolayout.ColorBuilders.argb
import androidx.wear.protolayout.DimensionBuilders
import androidx.wear.protolayout.DimensionBuilders.SpProp
import androidx.wear.protolayout.DimensionBuilders.dp
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.LayoutElementBuilders.Arc
import androidx.wear.protolayout.LayoutElementBuilders.ArcText
import androidx.wear.protolayout.LayoutElementBuilders.Box
import androidx.wear.protolayout.LayoutElementBuilders.ColorFilter
import androidx.wear.protolayout.LayoutElementBuilders.Column
import androidx.wear.protolayout.LayoutElementBuilders.FontStyle
import androidx.wear.protolayout.LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER
import androidx.wear.protolayout.LayoutElementBuilders.Image
import androidx.wear.protolayout.LayoutElementBuilders.Layout
import androidx.wear.protolayout.LayoutElementBuilders.LayoutElement
import androidx.wear.protolayout.LayoutElementBuilders.Row
import androidx.wear.protolayout.LayoutElementBuilders.Spacer
import androidx.wear.protolayout.LayoutElementBuilders.Text
import androidx.wear.protolayout.LayoutElementBuilders.VERTICAL_ALIGN_CENTER
import androidx.wear.protolayout.ModifiersBuilders.Clickable
import androidx.wear.protolayout.ResourceBuilders.AndroidImageResourceByResId
import androidx.wear.protolayout.ResourceBuilders.ImageResource
import androidx.wear.protolayout.ResourceBuilders.Resources
import androidx.wear.protolayout.TimelineBuilders.Timeline
import androidx.wear.protolayout.TimelineBuilders.TimelineEntry
import androidx.wear.tiles.RequestBuilders.ResourcesRequest
import androidx.wear.tiles.RequestBuilders.TileRequest
import androidx.wear.tiles.TileBuilders.Tile
import com.example.drinkingbuddy.presentation.screens.getAllIconsByPrefix
import com.example.drinkingbuddy.shared.models.DrinkRegistrationModel
import com.example.drinkingbuddy.shared.models.DrinkRegistrationSeriesModel
import com.example.drinkingbuddy.shared.repositories.FakeDrinkSettingsRepository
import dagger.hilt.android.EntryPointAccessors
import java.math.RoundingMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.collections.map

private const val RESOURCES_VERSION = "0"

@OptIn(ExperimentalHorologistApi::class)
class MainTileService : SuspendingTileService() {

    override suspend fun resourcesRequest(requestParams: ResourcesRequest) = resources(requestParams)

    override suspend fun tileRequest(requestParams: TileRequest): Tile {
        val entryPoint = EntryPointAccessors.fromApplication(applicationContext, TileServiceEntryPoint::class.java)
        val settingsRepository = entryPoint.settingsRepository()
        val seriesRepository = entryPoint.seriesRepository()

        return tile(this, DrinkSession(
            series = seriesRepository.loadSeries(),
            settings = settingsRepository.loadSettings()
        ))
    }
}

private fun resources(requestParams: ResourcesRequest): Resources {
    val icons = getAllIconsByPrefix("drink")
    val builder = Resources.Builder()
    builder.setVersion(RESOURCES_VERSION)
    icons.forEach { (name, resId) -> builder.addIdToImageMapping(
        name,
        ImageResource.Builder()
            .setAndroidResourceByResId(
                AndroidImageResourceByResId.Builder()
                    .setResourceId(resId)
                    .build()
            ).build()
    ) }
    return builder.build()
}

private fun tile(context: Context, session: DrinkSession): Tile {
    val timeline = Timeline.Builder().addTimelineEntry(
        TimelineEntry.Builder().setLayout(
            Layout.Builder().setRoot(tileLayout(context, session)).build()
        ).build()
    ).build()

    val bac = session.estimateBac()
    return Tile.Builder()
        .setResourcesVersion(RESOURCES_VERSION)
        // Logging a drink or changing settings pushes an update; this only refreshes the decaying BAC.
        // Also while a session has drinks: pacing can outlast the BAC and greys the buttons until it ends.
        .setFreshnessIntervalMillis(if (bac > 0 || session.series.drinks.isNotEmpty()) 5 * 60_000L else 0L) // 0 = only on push
        .setTileTimeline(timeline)
        .build()
}

private fun tileLayout(context: Context, session: DrinkSession): LayoutElement {
    val settings = session.settings
    val series = session.series
    val now = java.time.Instant.now()
    // Same rule as the pacing notification: a non-alcoholic drink does not reset pacing.
    val lastAlcoholic = series.drinks.filter { it.drink.alcoholPercentage > 0 }.maxByOrNull { it.time }
    val pacingActive = lastAlcoholic != null &&
        java.time.Duration.between(lastAlcoholic.time, now).toMinutes() < settings.pacingMinutes(lastAlcoholic.drink)
    val inactiveColor = 0xFFCCCCCC.toInt()
    val drinks: MutableList<LayoutElement> =
        settings.tileSlotDrinkIds.map { id ->
            val drink = settings.drinks.find { it.id == id }
            // All buttons are always clickable, but use gray look if pacingActive
            makeDrinkButton(context, drink, enabled = true, overrideColor = if (pacingActive) inactiveColor else null)
        }.toMutableList()
    while (drinks.size < 4) { drinks += makeSpacer() }
    val buttons = drinks.chunked(2).take(2).map { makeRow(*it.toTypedArray(), gap = 12f) }

    return Box.Builder().setWidth(expand()).setHeight(expand())
        .addContent(getTime())
        .addContent(makeColumn(*buttons.toTypedArray()))
        .addContent(getBac(session))
        .build()
}

private fun getTime(): LayoutElement {
    val currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    val sp = SpProp.Builder().setValue(14f).build()
    val style = FontStyle.Builder().setSize(sp).build()
    return Arc.Builder().addContent(
        ArcText.Builder().setText(currentTime).setFontStyle(style).build()
    ).build()
}

@SuppressLint("RestrictedApi")
private fun getBac(session: DrinkSession, overrideColor: Int? = null): LayoutElement {
    val bac = (10 * session.estimateBac()).toBigDecimal().setScale(2, RoundingMode.HALF_UP).toFloat()
    var color = 0xFF2ECC71.toInt()
    var fontSize = 12f
    if (bac > 0.2) color = 0xFFF39C12.toInt()
    if (bac > 0.5) color = 0xFFFF4081.toInt()
    if (bac > 1.5) fontSize = 14f
    if (overrideColor != null) color = overrideColor
    return makeLabel(text = "$bac‰", fontSize = fontSize, color = color)
}

private fun makeDrinkButton(context: Context, drink: DrinkModel?, enabled: Boolean = true, overrideColor: Int? = null): Button {
    // Action
    val extraData = AndroidStringExtra.Builder().setValue(drink?.id ?: "").build()
    val activity = AndroidActivity.Builder()
        .setPackageName("com.example.drinkingbuddy")
        .setClassName(RegisterDrinkActivity::class.java.name)
        .addKeyToExtraMapping("drinkId", extraData)
        .build()
    val launchAction = LaunchAction.Builder().setAndroidActivity(activity).build()
    val clickable = if (drink != null && enabled) Clickable.Builder().setOnClick(launchAction).build() else Clickable.Builder().build()
    val button = Button.Builder(context, clickable).setSize(64f)
    if (drink != null) button.setContentDescription("Log ${drink.name}") // read by screen readers
    if (drink?.icon != null) {
        val iconImage = Image.Builder()
            .setResourceId(drink.icon)
            .setWidth(dp(36f))
            .setHeight(dp(36f))
        val tintArgb: Int? = overrideColor ?: try {
            android.graphics.Color.parseColor(drink.iconColor)
        } catch (_: Exception) { null }
        if (tintArgb != null) {
            iconImage.setColorFilter(
                ColorFilter.Builder().setTint(
                    ColorProp.Builder().setArgb(tintArgb).build()
                ).build()
            )
        }
        button.setCustomContent(iconImage.build())
    } else {
        if (overrideColor != null) {
            button.setTextContent("") // No text, but could set a gray text if needed
        } else {
            button.setTextContent("")
        }
    }
    // Removed setBackgroundColor, use color filter instead
    return button.build()
}

private fun makeSpacer(): LayoutElement {
    return Spacer.Builder().setWidth(DimensionBuilders.dp(64f)).setHeight(DimensionBuilders.dp(64f)).build()
}

private fun makeColumn(vararg elements: LayoutElement, gap: Float = 12f): Column {
    val column = Column.Builder().setHorizontalAlignment(HORIZONTAL_ALIGN_CENTER)
    elements.forEachIndexed { index, it ->
        column.addContent(it)
        if (index != elements.size - 1) {
            column.addContent(Spacer.Builder().setHeight(DimensionBuilders.dp(gap)).build())
        }
    }
    return column.build()
}

private fun makeRow(vararg elements: LayoutElement, gap: Float = 12f): Row {
    val row = Row.Builder().setVerticalAlignment(VERTICAL_ALIGN_CENTER)
    elements.forEachIndexed { index, it ->
        row.addContent(it)
        if (index != elements.size - 1) {
            row.addContent(Spacer.Builder().setWidth(DimensionBuilders.dp(gap)).build())
        }
    }
    return row.build()
}
private fun makeLabel(text: String, fontSize: Float = 12f, color: Int = 0xFFFFFFFF.toInt()): Text {
    val sp = SpProp.Builder().setValue(fontSize).build()
    val style = FontStyle.Builder().setSize(sp).setColor(argb(color)).build()
    return Text.Builder().setText(text).setFontStyle(style).setMaxLines(1).build()
}

@Preview(device = WearDevices.SMALL_ROUND)
//@Preview(device = WearDevices.LARGE_ROUND)
fun tilePreview(context: Context) = TilePreviewData(::resources) {
    tile(
        context = context,
        session = DrinkSession(
            settings = FakeDrinkSettingsRepository().FakeDrinkSettings(),
            series = DrinkRegistrationSeriesModel(drinks = listOf(
                DrinkRegistrationModel(DrinkModel("Beer", "drink001", "#FFD700", 5.0f, 33.0f)),
                DrinkRegistrationModel(DrinkModel("Whiskey", "drink006", "#800080", 40.0f, 50.0f)),
            ))
        )
    )
}