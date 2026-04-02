package com.example.drinkingbuddy.shared.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnScope
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text

@Composable
fun ScreenWrapper(
    title: String? = null,
    itemSpacing: Dp = 4.dp,
    titleContentSpacing: Dp = 2.dp,
    initialTopItemIndex: Int = 0,
    content: TransformingLazyColumnScope.() -> Unit
) {
    val columnState = rememberTransformingLazyColumnState()

    if (initialTopItemIndex > 0) {
        LaunchedEffect(Unit) {
            columnState.scrollToItem(initialTopItemIndex)
        }
    }

    val screenHeight = LocalConfiguration.current.screenHeightDp
    val topPadding = if (title != null) (screenHeight * 0.05f).dp else (screenHeight * 0.15f).dp
    val sidePadding = (screenHeight * 0.05f).dp
    val bottomPadding = (screenHeight * 0.2f).dp
    ScreenScaffold(scrollState = columnState) {
        TransformingLazyColumn(
            state = columnState,
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(itemSpacing),
            contentPadding = PaddingValues(
                top = topPadding,
                bottom = bottomPadding,
                start = sidePadding,
                end = sidePadding
            )
        ) {
            if (title != null) {
                item {
                    ListHeader(
                        contentPadding = PaddingValues(
                            start = 14.dp,
                            end = 14.dp,
                            top = 8.dp,
                            bottom = titleContentSpacing
                        )
                    ) { Text(title) }
                }
            }
            content()
        }
    }
}

