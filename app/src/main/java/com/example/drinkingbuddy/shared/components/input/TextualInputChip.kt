package com.example.drinkingbuddy.shared.components.input

import android.app.Activity
import android.app.RemoteInput
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.compose.material3.Button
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
        onClick = {
            val intent = RemoteInputIntentHelper.createActionRemoteInputIntent()
            val remoteInput = RemoteInput.Builder("input")
                .setLabel(inputLabel)
                .build()
            RemoteInputIntentHelper.putRemoteInputsExtra(intent, listOf(remoteInput))
            launcher.launch(intent)
        },
        label = { Text( if(showLabel) "$label: ${display(value)}" else display(value)) }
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