package com.example.drinkingbuddy.shared.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.pager.HorizontalPager
import androidx.wear.compose.foundation.pager.PagerState
import androidx.wear.compose.foundation.pager.rememberPagerState
import androidx.wear.compose.material3.Text
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Guards the touch-event ordering PagerPage relies on: once the header is
 * scrolled away, sideways swipes on the list must not reach the pager, but
 * sideways swipes on the banner still must.
 */
class PagerPageGestureTest {

    @get:Rule val rule = createComposeRule()

    private lateinit var pagerState: PagerState

    @Before
    fun setUp() {
        rule.setContent {
            pagerState = rememberPagerState(pageCount = { 2 })
            HorizontalPager(state = pagerState) { page ->
                PagerPage(
                    bannerIcon = { Text("banner$page") },
                    header = { Text("header$page") },
                ) {
                    items(30) { Text("item$page-$it", Modifier.fillMaxWidth().height(48.dp)) }
                }
            }
        }
        // Tapping the banner at the top scrolls the header away and pins the banner.
        rule.onNodeWithText("banner0").performClick()
        rule.waitForIdle()
    }

    @Test
    fun swipeOnList_doesNotChangePage() {
        rule.onNodeWithText("item0-2").performTouchInput { swipeLeft() }
        rule.runOnIdle { assertEquals(0, pagerState.currentPage) }
    }

    @Test
    fun swipeOnBanner_changesPage() {
        rule.onNodeWithText("banner0").performTouchInput { swipeLeft() }
        rule.runOnIdle { assertEquals(1, pagerState.currentPage) }
    }
}
