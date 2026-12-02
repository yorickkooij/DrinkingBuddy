package com.example.drinkingbuddy.shared.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChangeIgnoreConsumed
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnScope
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

// ── Constants ─────────────────────────────────────────────────────────────────

/** Diameter of the circular banner button. */
private val BannerSize = 48.dp

/**
 * Vertical gap between the bottom of the banner button and the first content
 * item below it.  Also the gap between the banner and the bottom of the header.
 */
private val BannerGap = 6.dp

/** Size of the neighbour-page icon shown inside the header indicators. */
private val NeighbourIconSize = 20.dp

/**
 * Horizontal space (from the edge of the header box) occupied by one
 * neighbour indicator pill, including its outer padding.
 *
 *   outer padding  │  pill h-padding  │  chevron  │  spacer  │  icon  │  pill h-padding
 *       4 dp       │      8 dp        │   ~12 dp  │   4 dp   │ 20 dp  │      8 dp
 *                                                                            = 56 dp
 *
 * Used to pad the header content area so it never overlaps the indicators.
 */
private val IndicatorZoneWidth = 56.dp

// ── PagerPage ─────────────────────────────────────────────────────────────────

/**
 * Standard page composable for the horizontal pager.
 *
 * ## Layout layers (all in one [TransformingLazyColumn])
 *
 * ```
 * ┌─────────────────────────────────┐  ← top of screen
 * │                                 │
 * │   [header]                      │  height = screenHeight − BannerSize − BannerGap
 * │   └─ neighbour indicators       │    (arrow + neighbour icon at left/right edges)
 * │                                 │
 * ├─────────────────────────────────┤  ← (BannerSize + BannerGap) from bottom
 * │   [spacer item]                 │  height = BannerSize + BannerGap
 * ├─────────────────────────────────┤
 * │   [content items ...]           │  from the caller — same DSL as ScreenWrapper
 * └─────────────────────────────────┘
 * ```
 *
 * ## Banner behaviour
 *
 * The [bannerIcon] floats above the scroll content as a drag-handle pill.
 * Its Y offset is derived from the header item's position in the column's layout info:
 *
 * - **Scroll = 0**: banner sits at the foot of the header
 *   (`offsetY = screenHeight − BannerSize − BannerGap`).
 * - **Scrolling**: offsetY decreases 1 px per px of scroll — the banner appears
 *   to travel upward with the content.
 * - **Header fully gone**: offsetY clamps to `0`; banner is pinned to the top,
 *   and sideways swipes on the list no longer change page.
 *
 * ## Banner tap toggle
 *
 * | Position                   | Tap result                      |
 * |----------------------------|---------------------------------|
 * | At the list top (scroll=0) | Animate to first content item   |
 * | Anywhere else              | Animate back to item 0 (top)    |
 *
 * @param bannerIcon         Circular icon that identifies the page.
 * @param leftNeighbourIcon  Banner icon of the page to the left; `null` = none.
 * @param rightNeighbourIcon Banner icon of the page to the right; `null` = none.
 * @param header             Full-screen header composable (receives [BoxScope]).
 * @param content            Scrollable items — same DSL as [ScreenWrapper].
 *                           Do NOT prepend a top spacer; [PagerPage] inserts one.
 */
@Composable
fun PagerPage(
    bannerIcon: @Composable () -> Unit,
    leftNeighbourIcon: (@Composable () -> Unit)? = null,
    rightNeighbourIcon: (@Composable () -> Unit)? = null,
    onLeftNeighbourTap: (() -> Unit)? = null,
    onRightNeighbourTap: (() -> Unit)? = null,
    header: @Composable BoxScope.() -> Unit,
    itemSpacing: androidx.compose.ui.unit.Dp = 4.dp,
    content: TransformingLazyColumnScope.() -> Unit,
) {
    val columnState = rememberTransformingLazyColumnState()
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current

    // ── Pixel-space dimensions ─────────────────────────────────────────────

    val screenHeightPx = remember(configuration, density) {
        with(density) { configuration.screenHeightDp.dp.toPx() }
    }
    val bannerSizePx = remember(density) { with(density) { BannerSize.toPx() } }
    val bannerGapPx  = remember(density) { with(density) { BannerGap.toPx()  } }

    // ── Dp-space dimensions ────────────────────────────────────────────────

    val screenHeightDp = configuration.screenHeightDp
    val sidePadding    = (screenHeightDp * 0.05f).dp
    val bottomPadding  = (screenHeightDp * 0.20f).dp

    /**
     * Height of the header item.
     *
     * Deliberately leaves a (BannerSize + BannerGap) slot at the bottom so the
     * banner's resting position sits flush with the header's lower edge.
     */
    val headerHeightDp = (screenHeightDp.toFloat() - BannerSize.value - BannerGap.value).dp

    // Pixel distance the header must scroll before it is fully gone.
    val headerGonePx = screenHeightPx - bannerSizePx - bannerGapPx

    val scope = rememberCoroutineScope()

    // Reset on first composition so returning from a sub-screen always lands at the top.
    LaunchedEffect(Unit) {
        columnState.scrollToItem(0)
    }

    // ── Derived values ─────────────────────────────────────────────────────

    /**
     * Y offset (px) of the banner relative to the top of the screen.
     *
     *   • Header item (index 0) visible → banner travels with it, by how far the
     *     header has scrolled past the top of the viewport.
     *   • Header item not visible → banner is pinned at the top.
     *
     * derivedStateOf: layoutInfo is a new object after every layout pass; reading it
     * directly in composition recomposes → re-lays-out → recomposes forever.
     */
    val bannerOffsetY by remember(headerGonePx) {
        derivedStateOf {
            val headerInfo = columnState.layoutInfo.visibleItems.firstOrNull { it.index == 0 }
            val effectiveScroll = if (headerInfo != null) {
                (-headerInfo.offset).toFloat().coerceIn(0f, headerGonePx)
            } else {
                headerGonePx   // header out of view → banner pinned at top
            }
            (headerGonePx - effectiveScroll).coerceAtLeast(0f)
        }
    }

    // Once the header is gone the list owns horizontal swipes (e.g. SwipeToReveal chips)
    // instead of the pager. Read through State so the pointerInput below sees updates.
    val lockPagerSwipe by rememberUpdatedState(bannerOffsetY == 0f)

    // Toggle between the header and the first content item.
    val onBannerTap: () -> Unit = {
        scope.launch {
            if (!columnState.canScrollBackward) {
                // scrollToItem centres the item; offset it up so the spacer
                // (index 1) lands at the very top, right under the pinned banner.
                columnState.animateScrollToItem(1, (headerGonePx / 2).roundToInt())
            } else {
                columnState.animateScrollToItem(0)
            }
        }
    }


    // ── Composition ───────────────────────────────────────────────────────

    ScreenScaffold(scrollState = columnState) {
        Box(modifier = Modifier.fillMaxSize()) {

            // ── Scrollable column ──────────────────────────────────────────
            TransformingLazyColumn(
                state = columnState,
                // The column's own scrollable and its children see each event in the
                // Main pass before this modifier does, so consuming here only hides
                // the gesture from the HorizontalPager ancestor. Consume only once the
                // gesture is clearly horizontal: consuming earlier would cancel the
                // column's own vertical touch-slop detection.
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            var total = Offset.Zero
                            var consuming = false
                            while (true) {
                                val change = awaitPointerEvent().changes
                                    .firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) break
                                total += change.positionChangeIgnoreConsumed()
                                if (!consuming && lockPagerSwipe
                                    && abs(total.x) > viewConfiguration.touchSlop
                                    && abs(total.x) > abs(total.y)
                                ) consuming = true
                                if (consuming) change.consume()
                            }
                        }
                    },
                verticalArrangement = Arrangement.spacedBy(itemSpacing),
                contentPadding = PaddingValues(
                    // 0 at the top: vertical space is provided entirely by the
                    // header item and the spacer item below it.
                    top    = 0.dp,
                    bottom = bottomPadding,
                    start  = sidePadding,
                    end    = sidePadding,
                ),
            ) {

                // ── Header ─────────────────────────────────────────────────
                item(key = "pager_header") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(headerHeightDp),
                        contentAlignment = Alignment.Center,
                    ) {
                        // Page-specific header content constrained to the
                        // horizontal space between the indicator pills.
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = if (leftNeighbourIcon != null) IndicatorZoneWidth else 0.dp,
                                    end   = if (rightNeighbourIcon != null) IndicatorZoneWidth else 0.dp,
                                )
                                .align(Alignment.Center),
                            contentAlignment = Alignment.Center,
                        ) {
                            header()
                        }

                        // Directional hints toward adjacent pages — only
                        // drawn when at least one neighbour icon is supplied.
                        if (leftNeighbourIcon != null || rightNeighbourIcon != null) {
                            NeighbourIndicators(
                                leftIcon    = leftNeighbourIcon,
                                rightIcon   = rightNeighbourIcon,
                                onLeftTap   = onLeftNeighbourTap,
                                onRightTap  = onRightNeighbourTap,
                                // The header box is (screenHeight − BannerSize − BannerGap)
                                // tall, so its centre sits (BannerSize + BannerGap)/2 above
                                // the true screen centre.  Offsetting downward by that amount
                                // aligns the row with the screen centre exactly.
                                modifier    = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.Center)
                                    .offset(y = (BannerSize + BannerGap) / 2),
                            )
                        }
                    }
                }

                // ── Banner-height spacer ───────────────────────────────────
                // Guarantees the first real content item starts below the
                // banner's pinned position so it is never hidden beneath it.
                item(key = "pager_banner_spacer") {
                    Spacer(Modifier.height(BannerSize + BannerGap))
                }

                // ── Caller content items ───────────────────────────────────
                content()
            }

            // ── Drag-handle banner ─────────────────────────────────────────
            //
            // Pill that travels with the header. It sits outside the column, so:
            //   tap              → toggle header / content
            //   vertical drag    → scrolls the column (same state, same direction)
            //   horizontal drag  → not handled here, falls through to the pager
            //
            // Visual anatomy (top → bottom, centred):
            //   ─────   drag-handle bar  (signals "swipe me")
            //   [icon]  page identity icon

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = sidePadding)
                    .height(BannerSize)
                    .align(Alignment.TopCenter)
                    .offset { IntOffset(x = 0, y = bannerOffsetY.roundToInt()) }
                    .clip(RoundedCornerShape(percent = 50))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .scrollable(
                        state = columnState,
                        orientation = Orientation.Vertical,
                        reverseDirection = ScrollableDefaults.reverseDirection(
                            LocalLayoutDirection.current, Orientation.Vertical, false,
                        ),
                    )
                    .clickable(onClick = onBannerTap),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    // Drag-handle bar
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(
                                MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.4f)
                            ),
                    )
                    // Page icon
                    Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                        bannerIcon()
                    }
                }
            }
        }
    }
}

// ── Neighbour indicators ──────────────────────────────────────────────────────

/**
 * Row that places at most two directional hints inside the header, each
 * anchored to its own screen edge.  When only one neighbour exists the row
 * uses [Arrangement.Start] or [Arrangement.End] so the absent side is left
 * completely empty — no placeholder fills the gap.
 *
 * Left:  `‹  icon`
 * Right: `icon  ›`
 */
@Composable
private fun NeighbourIndicators(
    leftIcon:   (@Composable () -> Unit)?,
    rightIcon:  (@Composable () -> Unit)?,
    onLeftTap:  (() -> Unit)?,
    onRightTap: (() -> Unit)?,
    modifier:   Modifier = Modifier,
) {
    // Use SpaceBetween only when both indicators are present so neither side
    // wastes space with an invisible placeholder when the neighbour is absent.
    val arrangement = when {
        leftIcon != null && rightIcon != null -> Arrangement.SpaceBetween
        rightIcon != null                    -> Arrangement.End
        else                                 -> Arrangement.Start
    }
    Row(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalArrangement = arrangement,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leftIcon != null) {
            NeighbourIndicator(icon = leftIcon, pointsLeft = true, onClick = onLeftTap)
        }
        if (rightIcon != null) {
            NeighbourIndicator(icon = rightIcon, pointsLeft = false, onClick = onRightTap)
        }
    }
}

/**
 * A small tappable pill showing `‹ [icon]` or `[icon] ›`.
 * Renders with a tonal background when [onClick] is non-null.
 */
@Composable
private fun NeighbourIndicator(
    icon: @Composable () -> Unit,
    pointsLeft: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(percent = 50)
    Row(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (pointsLeft) {
            Text(
                "‹",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Box(Modifier.size(NeighbourIconSize)) { icon() }
        } else {
            Box(Modifier.size(NeighbourIconSize)) { icon() }
            Text(
                "›",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}
