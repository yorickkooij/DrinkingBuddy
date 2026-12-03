package com.example.drinkingbuddy.shared.numericInput

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.res.painterResource
import com.example.drinkingbuddy.R
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import androidx.wear.tooling.preview.devices.WearDevices
import com.example.drinkingbuddy.shared.components.isSmallScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NumericInputActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val inputLabel = intent.getStringExtra("label") ?: ""
        val allowDecimal = intent.getBooleanExtra("allow_decimal", true)
        val unit = intent.getStringExtra("unit") ?: ""

        setContent {
            MaterialTheme {
                NumericKeypad(
                    initialValue = "",
                    label = inputLabel,
                    unit = unit,
                    allowDecimal = allowDecimal,
                    onCancel = { finish() },     // RESULT_CANCELED by default
                    onConfirm = { value ->
                        setResult(RESULT_OK, Intent().putExtra("numeric_input", value))
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun NumericKeypad(
    initialValue: String = "",
    label: String = "",
    unit: String = "",
    allowDecimal: Boolean = true,
    onCancel: () -> Unit = {},
    onConfirm: (String) -> Unit
) {
    var input by remember { mutableStateOf(initialValue) }
    // Small round screens (192dp): smaller keys pull the bottom row and the label in from the curved
    // edge, and narrower ✕/✓ columns right at the edge make the five columns fit the width.
    val small = isSmallScreen()
    val buttonSize = if (small) 34.dp else 38.dp
    val sideWidth = if (small) 30.dp else buttonSize
    val spacing = 3.dp

    // Intercept hardware back AND left-edge swipe-to-dismiss — both cancel without saving
    BackHandler(enabled = true) { onCancel() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = if (small) 0.dp else 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Display — label + value + unit (unit in gray)
        val grayColor = MaterialTheme.colorScheme.onSurfaceVariant
        val displayText = buildAnnotatedString {
            if (label.isNotEmpty()) append("$label: ")
            append(input.ifEmpty { "0" })
            if (unit.isNotEmpty()) {
                withStyle(SpanStyle(color = grayColor)) { append(" $unit") }
            }
        }
        Text(
            text = displayText,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
        )

        // Cancel (left) | digit grid (centre) | confirm (right)
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing),
            modifier = Modifier.height(IntrinsicSize.Min)   // padding(start) removed — cancel button fills that space
        ) {
            // Left: cancel button — mirrors the confirm button height
            Box(
                modifier = Modifier
                    .width(sideWidth)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                FilledTonalButton(
                    onClick = { onCancel() },
                    modifier = Modifier
                        .width(sideWidth)
                        .height(buttonSize * 2 + spacing),
                    contentPadding = PaddingValues(0.dp),
                    label = {
                        Text(
                            "✕",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                )
            }

            // Centre: 3×3 digits + bottom row (decimal / 0 / backspace)
            Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
                for (row in 0..2) {
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing)) {
                        for (col in 1..3) {
                            val digit = row * 3 + col
                            FilledTonalButton(
                                onClick = { input += digit.toString() },
                                modifier = Modifier.size(buttonSize),
                                contentPadding = PaddingValues(0.dp),
                                label = {
                                    Text(
                                        "$digit",
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            )
                        }
                    }
                }
                // Bottom row: decimal · 0 · backspace
                Row(horizontalArrangement = Arrangement.spacedBy(spacing)) {
                    if (allowDecimal) {
                        FilledTonalButton(
                            onClick = { if (!input.contains('.')) input += '.' },
                            enabled = !input.contains('.'),
                            modifier = Modifier.size(buttonSize),
                            contentPadding = PaddingValues(0.dp),
                            label = {
                                Text(
                                    ".",
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )
                            }
                        )
                    } else {
                        Box(modifier = Modifier.size(buttonSize))
                    }
                    FilledTonalButton(
                        onClick = { input += "0" },
                        modifier = Modifier.size(buttonSize),
                        contentPadding = PaddingValues(0.dp),
                        label = {
                            Text(
                                "0",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                    )
                    FilledTonalButton(
                        onClick = { input = input.dropLast(1) },
                        modifier = Modifier.size(buttonSize),
                        contentPadding = PaddingValues(0.dp),
                        label = {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_backspace), // not ✕: that's cancel
                                    contentDescription = "Backspace",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    )
                }
            }

            // Right: confirm button — 2-button height, centred within the grid
            Box(
                modifier = Modifier
                    .width(sideWidth)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = { onConfirm(input) },
                    modifier = Modifier
                        .width(sideWidth)
                        .height(buttonSize * 2 + spacing),
                    contentPadding = PaddingValues(0.dp),
                    label = {
                        Text(
                            "✓",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                )
            }
        }
    }
}

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun NumericInputActivityPreview() {
    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        NumericKeypad(initialValue = "1.5") {}
    }
}
