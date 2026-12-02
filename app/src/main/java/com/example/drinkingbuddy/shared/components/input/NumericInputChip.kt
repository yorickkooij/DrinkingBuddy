package com.example.drinkingbuddy.shared.components.input

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import androidx.wear.tooling.preview.devices.WearDevices
import com.example.drinkingbuddy.shared.numericInput.NumericInputActivity

/**
 * A chip that launches [NumericInputActivity] for number entry and reports back
 * the parsed value via [onChange].
 *
 * @param allowDecimal  When false the decimal point button is hidden in the keypad.
 *                      Pass false for Int fields, leave true (default) for Float/Double.
 */
@Composable
inline fun <reified T> NumericInputChip(
    label: String,
    value: T?,
    noinline convert: (String) -> T?,
    crossinline display: (T?) -> String = { it?.toString() ?: "" },
    inputLabel: String = label,
    showLabel: Boolean = true,
    secondaryLabel: String? = null,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    allowDecimal: Boolean = true,
    textAlign: TextAlign = TextAlign.Start,
    crossinline onChange: (T?) -> Unit = {}
) {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val raw = result.data?.getStringExtra("numeric_input")
            val parsed = raw?.let { convert(it) }
            onChange(parsed)
        }
    }

    Button(
        modifier = modifier,
        contentPadding = contentPadding,
        onClick = {
            val intent = Intent(context, NumericInputActivity::class.java).apply {
                putExtra("label", inputLabel)
                putExtra("value", display(value))
                putExtra("allow_decimal", allowDecimal)
                putExtra("unit", secondaryLabel ?: "")
            }
            launcher.launch(intent)
        },
        label = {
            val text = if (secondaryLabel != null) label else if (showLabel) "$label: ${display(value)}" else display(value)
            Text(text, modifier = Modifier.fillMaxWidth(), textAlign = textAlign)
        },
        secondaryLabel = if (secondaryLabel != null) {
            { Text("${display(value)} $secondaryLabel", modifier = Modifier.fillMaxWidth(), textAlign = textAlign) }
        } else null
    )
}

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun NumericInputChipPreview() {
    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        NumericInputChip(
            label = "Weight",
            value = 75,
            convert = { it.toIntOrNull() },
            secondaryLabel = "kg",
            allowDecimal = false
        )
    }
}

