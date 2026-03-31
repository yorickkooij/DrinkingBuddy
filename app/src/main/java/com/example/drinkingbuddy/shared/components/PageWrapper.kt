package com.example.drinkingbuddy.shared.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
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
    content: TransformingLazyColumnScope.() -> Unit
) {
    val columnState = rememberTransformingLazyColumnState()
    val verticalPadding = (LocalConfiguration.current.screenHeightDp * 0.22f).dp
    ScreenScaffold(scrollState = columnState) {
        TransformingLazyColumn(
            state = columnState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = verticalPadding,
                bottom = verticalPadding,
                start = 10.dp,
                end = 10.dp
            )
        ) {
            if (title != null) {
                item { ListHeader { Text(title) } }
            }
            content()
        }
    }
}

