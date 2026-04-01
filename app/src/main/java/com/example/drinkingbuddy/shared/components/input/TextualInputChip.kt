package com.example.drinkingbuddy.shared.components.input

import android.app.Activity
import android.app.RemoteInput
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import androidx.wear.input.RemoteInputIntentHelper
import androidx.wear.tooling.preview.devices.WearDevices

@Composable
inline fun <reified T> TextualInputChip(
    label: String,
    value: T?,
    noinline convert: (String) -> T?,
    crossinline display: (T?) -> String = { it.toString() },
    inputLabel: String = label,
    showLabel: Boolean = true,
    secondaryLabel: String? = null,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    inputType: Int = android.text.InputType.TYPE_CLASS_TEXT,
    crossinline onChange: (T?) -> Unit = {}
) {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val input = RemoteInput.getResultsFromIntent(result.data)?.getCharSequence("input")?.toString()
            val parsed = input?.let { convert(it) }
            onChange(parsed)
        }
    }

    Button(
        modifier = modifier,
        contentPadding = contentPadding,
        onClick = {
            val intent = RemoteInputIntentHelper.createActionRemoteInputIntent()
            val inputExtras = Bundle().apply {
                putInt("android.text.inputType", inputType)
            }
            val remoteInput = RemoteInput.Builder("input")
                .setLabel(inputLabel)
                .addExtras(inputExtras)
                .build()
            intent.putExtra("android.text.inputType", inputType)
            RemoteInputIntentHelper.putRemoteInputsExtra(intent, listOf(remoteInput))
            launcher.launch(intent)
        },
        label = {
            if (secondaryLabel != null) {
                Text(label)
            } else {
                Text(if (showLabel) "$label: ${display(value)}" else display(value))
            }
        },
        secondaryLabel = if (secondaryLabel != null) {
            { Text("${display(value)} $secondaryLabel") }
        } else null
    )
}

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun DefaultPreview() {
    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        TextualInputChip(
            label = "Name",
            value = "John Doe",
            convert = { it }
        )
    }
}