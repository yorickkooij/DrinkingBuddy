package com.example.drinkingbuddy.tile

import android.content.Context
import androidx.wear.protolayout.ActionBuilders.AndroidActivity
import androidx.wear.protolayout.ActionBuilders.AndroidStringExtra
import androidx.wear.protolayout.ActionBuilders.LaunchAction
import androidx.wear.protolayout.DeviceParametersBuilders.DeviceParameters
import androidx.wear.protolayout.DimensionBuilders.dp
import androidx.wear.protolayout.DimensionBuilders.expand
import androidx.wear.protolayout.LayoutElementBuilders.Box
import androidx.wear.protolayout.LayoutElementBuilders.Column
import androidx.wear.protolayout.LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER
import androidx.wear.protolayout.LayoutElementBuilders.Layout
import androidx.wear.protolayout.LayoutElementBuilders.LayoutElement
import androidx.wear.protolayout.LayoutElementBuilders.Row
import androidx.wear.protolayout.LayoutElementBuilders.Spacer
import androidx.wear.protolayout.LayoutElementBuilders.VERTICAL_ALIGN_CENTER
import androidx.wear.protolayout.ModifiersBuilders.Clickable
import androidx.wear.protolayout.ResourceBuilders.AndroidImageResourceByResId
import androidx.wear.protolayout.ResourceBuilders.ImageResource
import androidx.wear.protolayout.ResourceBuilders.Resources
import androidx.wear.protolayout.TimelineBuilders.Timeline
import androidx.wear.protolayout.TimelineBuilders.TimelineEntry
import androidx.wear.protolayout.material3.ButtonDefaults.filledTonalButtonColors
import androidx.wear.protolayout.material3.MaterialScope
import androidx.wear.protolayout.material3.Typography
import androidx.wear.protolayout.material3.icon
import androidx.wear.protolayout.material3.iconButton
import androidx.wear.protolayout.material3.materialScope
import androidx.wear.protolayout.material3.text
import androidx.wear.protolayout.modifiers.LayoutModifier
import androidx.wear.protolayout.modifiers.contentDescription
import androidx.wear.protolayout.modifiers.toProtoLayoutModifiers
import androidx.wear.protolayout.types.argb
import androidx.wear.protolayout.types.layoutString
import androidx.wear.protolayout.types.LayoutString
import androidx.wear.protolayout.TypeBuilders.StringLayoutConstraint
import androidx.wear.protolayout.expression.DynamicBuilders.DynamicInstant
import androidx.wear.protolayout.expression.DynamicBuilders.DynamicInt32
import androidx.wear.protolayout.expression.DynamicBuilders.DynamicString
import androidx.wear.tiles.RequestBuilders.ResourcesRequest
import androidx.wear.tiles.RequestBuilders.TileRequest
import androidx.wear.tiles.TileBuilders.Tile
import androidx.wear.tiles.tooling.preview.Preview
import androidx.wear.tiles.tooling.preview.TilePreviewData
import androidx.wear.tooling.preview.devices.WearDevices
import com.example.drinkingbuddy.R
import com.example.drinkingbuddy.RegisterDrinkActivity
import com.example.drinkingbuddy.presentation.screens.getAllIconsByPrefix
import com.example.drinkingbuddy.shared.models.DrinkModel
import com.example.drinkingbuddy.shared.models.DrinkRegistrationModel
import com.example.drinkingbuddy.shared.models.DrinkRegistrationSeriesModel
import com.example.drinkingbuddy.shared.models.DrinkSession
import com.example.drinkingbuddy.shared.repositories.FakeDrinkSettingsRepository
import com.google.android.horologist.annotations.ExperimentalHorologistApi
import com.google.android.horologist.tiles.SuspendingTileService
import dagger.hilt.android.EntryPointAccessors
import java.math.RoundingMode

private const val RESOURCES_VERSION = "1" // bump when resources change (1: lock icon)

@OptIn(ExperimentalHorologistApi::class)
class MainTileService : SuspendingTileService() {

    override suspend fun resourcesRequest(requestParams: ResourcesRequest) = resources(requestParams)

    override suspend fun tileRequest(requestParams: TileRequest): Tile {
        val entryPoint = EntryPointAccessors.fromApplication(applicationContext, TileServiceEntryPoint::class.java)
        val settingsRepository = entryPoint.settingsRepository()
        val seriesRepository = entryPoint.seriesRepository()

        return tile(this, requestParams, DrinkSession(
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
    builder.addIdToImageMapping(
        LOCK_ICON_ID,
        ImageResource.Builder()
            .setAndroidResourceByResId(AndroidImageResourceByResId.Builder().setResourceId(R.drawable.ic_lock).build())
            .build()
    )
    return builder.build()
}

private const val LOCK_ICON_ID = "lock"

/**
 * When pacing ends (the next alcoholic drink is "unlocked"), or null when not pacing.
 * Same rule as the pacing notification: a non-alcoholic drink does not reset pacing.
 */
private fun pacingEnd(session: DrinkSession): java.time.Instant? {
    val lastAlcoholic = session.series.drinks.filter { it.drink.alcoholPercentage > 0 }.maxByOrNull { it.time } ?: return null
    val end = lastAlcoholic.time.plus(java.time.Duration.ofMinutes(session.settings.pacingMinutes(lastAlcoholic.drink)))
    return end.takeIf { it.isAfter(java.time.Instant.now()) }
}

private fun tile(context: Context, request: TileRequest, session: DrinkSession): Tile {
    val timeline = Timeline.Builder().addTimelineEntry(
        TimelineEntry.Builder().setLayout(
            Layout.Builder().setRoot(tileLayout(context, request.deviceConfiguration, session)).build()
        ).build()
    ).build()

    val bac = session.estimateBac()
    // Logging a drink or changing settings pushes an update; this only refreshes the decaying BAC,
    // and re-renders the moment pacing ends so the buttons regain their colour on time.
    val untilPacingEnds = pacingEnd(session)?.let { java.time.Duration.between(java.time.Instant.now(), it).toMillis() + 1_000 }
    val fallback = if (bac > 0 || session.series.drinks.isNotEmpty()) 5 * 60_000L else 0L // 0 = only on push
    return Tile.Builder()
        .setResourcesVersion(RESOURCES_VERSION)
        .setFreshnessIntervalMillis(listOfNotNull(untilPacingEnds, fallback.takeIf { it > 0 }).minOrNull() ?: 0L)
        .setTileTimeline(timeline)
        .build()
}

/**
 * Material 3 tile in the original design: four round drink buttons in a 2×2 grid with the BAC in
 * the middle, in the space the round buttons leave free. Clock on top, pacing time at the bottom.
 */
private fun tileLayout(context: Context, deviceConfiguration: DeviceParameters, session: DrinkSession): LayoutElement {
    val settings = session.settings
    val pacingEnd = pacingEnd(session)
    val pacingActive = pacingEnd != null
    // Always 4 positions so the grid keeps its shape; empty slots stay blank.
    val slots = (0 until 4).map { i -> settings.tileSlotDrinkIds.getOrNull(i)?.let { id -> settings.drinks.find { it.id == id } } }

    return materialScope(context, deviceConfiguration) {
        val row = { left: DrinkModel?, right: DrinkModel? ->
            Row.Builder()
                .setVerticalAlignment(VERTICAL_ALIGN_CENTER)
                .addContent(drinkButton(context, left, pacingActive))
                .addContent(Spacer.Builder().setWidth(dp(GRID_GAP_DP)).build())
                .addContent(drinkButton(context, right, pacingActive))
                .build()
        }
        val grid = Box.Builder()
            .addContent(
                Column.Builder()
                    .setHorizontalAlignment(HORIZONTAL_ALIGN_CENTER)
                    .addContent(row(slots[0], slots[1]))
                    .addContent(Spacer.Builder().setHeight(dp(GRID_GAP_DP)).build())
                    .addContent(row(slots[2], slots[3]))
                    .build()
            )
            .addContent(bacTitle(session)) // Box centres its children, so this lands in the middle of the grid
            .build()
        // Clock above, pacing time below, both in fixed-height slots; the bottom slot stays (empty)
        // without pacing, so the grid is centred and never moves.
        // shortcut: fixed slot height may clip at very large font scales.
        val slot = { element: LayoutElement? ->
            Box.Builder().setHeight(dp(TITLE_HEIGHT_DP)).apply { element?.let { addContent(it) } }.build()
        }
        val gap = { Spacer.Builder().setHeight(dp(TITLE_GAP_DP)).build() }
        val content = Column.Builder().setHorizontalAlignment(HORIZONTAL_ALIGN_CENTER)
            .addContent(slot(clock()))
            .addContent(gap())
            .addContent(grid)
            .addContent(gap())
            .addContent(slot(pacingEnd?.let { pacingTitle(it) }))
        Box.Builder().setWidth(expand()).setHeight(expand()).addContent(content.build()).build()
    }
}

private const val BUTTON_SIZE_DP = 64f
private const val GRID_GAP_DP = 12f
private const val TITLE_GAP_DP = 4f // between the grid and the clock / pacing time
private const val TITLE_HEIGHT_DP = 20f // 140 grid + 2×(4+20) = 188dp, fits the smallest (192dp) round screen

/**
 * Current time that the watch updates itself, so it never goes stale between tile refreshes.
 * Older renderers without dynamic values show the static time from when the tile was rendered.
 */
private fun MaterialScope.clock(): LayoutElement {
    val now = DynamicInstant.platformTimeWithSecondsPrecision().atZone(java.time.ZoneId.systemDefault())
    val twoDigits = DynamicInt32.IntFormatter.Builder().setMinIntegerDigits(2).build()
    val dynamicTime = now.hour.format(twoDigits)
        .concat(DynamicString.constant(":"))
        .concat(now.minute.format(twoDigits))
    val staticTime = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
    return text(
        LayoutString(staticTime, dynamicTime, StringLayoutConstraint.Builder("00:00").build()),
        color = colorScheme.onSurface,
        typography = Typography.LABEL_MEDIUM,
    )
}

/** "[lock] 21:45": when the next drink is unlocked (24h, the app's notation everywhere). */
private fun MaterialScope.pacingTitle(pacingEnd: java.time.Instant): LayoutElement {
    val time = pacingEnd.atZone(java.time.ZoneId.systemDefault()).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
    return Row.Builder()
        .setVerticalAlignment(VERTICAL_ALIGN_CENTER)
        .setModifiers(LayoutModifier.contentDescription("Next drink at $time").toProtoLayoutModifiers())
        .addContent(icon(LOCK_ICON_ID, width = dp(16f), height = dp(16f), tintColor = colorScheme.onSurfaceVariant))
        .addContent(Spacer.Builder().setWidth(dp(4f)).build())
        .addContent(text(time.layoutString, color = colorScheme.onSurfaceVariant, typography = Typography.LABEL_MEDIUM))
        .build()
}

/** BAC in per mille, coloured green / orange / pink as it rises. */
private fun MaterialScope.bacTitle(session: DrinkSession): LayoutElement {
    val bac = (10 * session.estimateBac()).toBigDecimal().setScale(2, RoundingMode.HALF_UP).toFloat()
    val color = when {
        bac > 0.5 -> 0xFFFF4081.toInt()
        bac > 0.2 -> 0xFFF39C12.toInt()
        else      -> 0xFF2ECC71.toInt()
    }
    return text("$bac‰".layoutString, color = color.argb, typography = Typography.LABEL_MEDIUM)
}

/**
 * Icon button that opens [RegisterDrinkActivity] for [drink]. While pacing is active the button
 * stays tappable but turns gray, as a "you may want to wait" hint. A null drink is an empty slot.
 */
private fun MaterialScope.drinkButton(context: Context, drink: DrinkModel?, pacingActive: Boolean): LayoutElement {
    if (drink == null) {
        return Spacer.Builder().setWidth(dp(BUTTON_SIZE_DP)).setHeight(dp(BUTTON_SIZE_DP)).build()
    }
    val activity = AndroidActivity.Builder()
        .setPackageName(context.packageName)
        .setClassName(RegisterDrinkActivity::class.java.name)
        .addKeyToExtraMapping("drinkId", AndroidStringExtra.Builder().setValue(drink.id).build())
        .build()
    val onClick = Clickable.Builder().setOnClick(LaunchAction.Builder().setAndroidActivity(activity).build()).build()
    val drinkColor = try { android.graphics.Color.parseColor(drink.iconColor) } catch (_: Exception) { null }
    val tint = if (pacingActive) colorScheme.onSurfaceVariant else drinkColor?.argb ?: colorScheme.onSurface

    return iconButton(
        onClick = onClick,
        modifier = LayoutModifier.contentDescription("Log ${drink.name}"), // read by screen readers
        width = dp(BUTTON_SIZE_DP),
        height = dp(BUTTON_SIZE_DP), // shape defaults to fully round
        colors = filledTonalButtonColors(),
        iconContent = {
            icon(drink.icon ?: "drink001", width = dp(ICON_SIZE_DP), height = dp(ICON_SIZE_DP), tintColor = tint)
        },
    )
}

private const val ICON_SIZE_DP = 36f

@Preview(device = WearDevices.SMALL_ROUND)
//@Preview(device = WearDevices.LARGE_ROUND)
fun tilePreview(context: Context) = TilePreviewData(::resources) { request ->
    tile(
        context = context,
        request = request,
        session = DrinkSession(
            settings = FakeDrinkSettingsRepository().FakeDrinkSettings(),
            series = DrinkRegistrationSeriesModel(drinks = listOf(
                DrinkRegistrationModel(DrinkModel("Beer", "drink001", "#FFD700", 5.0f, 33.0f)),
                DrinkRegistrationModel(DrinkModel("Whiskey", "drink006", "#800080", 40.0f, 50.0f)),
            ))
        )
    )
}