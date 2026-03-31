package com.example.drinkingbuddy.shared.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.ScalingLazyListScope
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import com.example.drinkingbuddy.presentation.theme.DrinkingBuddyTheme

@Composable
fun PageWrapper(
    title: String? = null,
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val columnOffset = LocalConfiguration.current.screenHeightDp * 0.25f
    val modifier = Modifier
        .fillMaxSize()
        .fillMaxWidth()
        .padding(start = 16.dp, end = 16.dp)
        .verticalScroll(rememberScrollState())
    DrinkingBuddyTheme {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (title == null) Box(Modifier.fillMaxWidth().height(columnOffset.dp))
            else {
                Text(
                    text = title,
                    modifier = Modifier.padding(top = (columnOffset * 0.8f).dp),
                    style = MaterialTheme.typography.titleLarge
                )
            }

            content()

            if (onBack == null) Box(Modifier.fillMaxWidth().height(columnOffset.dp))
            else {
                Button(
                    onClick = onBack,
                    modifier = Modifier.padding(bottom = 8.dp),
                    label = { Text("Back") }
                )
            }
        }
    }
}

@Composable
fun LazyPageWrapper(
    centerContent: Boolean = false,
    content: ScalingLazyListScope.() -> Unit
) {
    val halfHeight = LocalConfiguration.current.screenHeightDp * 0.4f
    val modifier = Modifier
        .fillMaxSize()
        .fillMaxWidth()
        .padding(top = halfHeight.dp, bottom = halfHeight.dp)
    DrinkingBuddyTheme {
        ScalingLazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            content = content
        )
    }
}