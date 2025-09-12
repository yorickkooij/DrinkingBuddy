package com.example.drinkingbuddy.shared.numericInput

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.LocalTextStyle
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.tooling.preview.devices.WearDevices
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NumericInputActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val inputLabel = intent.getStringExtra("label") ?: "Enter number"
        val currentValue = intent.getStringExtra("value") ?: ""

        setContent { BuildLayout(currentValue) }
    }

    @Composable
    fun BuildLayout(currentValue: String) {
        MaterialTheme {
            var input by remember { mutableStateOf(currentValue) }
            val focusRequester = remember { FocusRequester() }

            Scaffold {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BasicTextField(
                        value = input,
                        onValueChange = {
                            if (it.matches(Regex("^\\d*\\.?\\d{0,2}\\$"))) input = it
                        },
                        modifier = Modifier
                            .focusRequester(focusRequester)
                            .focusable()
                            .padding(12.dp)
                            .fillMaxWidth(),
                        textStyle = LocalTextStyle.current.copy(
                            fontSize = 24.sp,
                            textAlign = TextAlign.Center
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions.Default.copy(
                            keyboardType = KeyboardType.Number
                        )
                    )
                    Button(
                        onClick = {
                            val result = Intent().putExtra("numeric_input", input)
                            setResult(RESULT_OK, result)
                            finish()
                        },
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text("OK")
                    }
                }

            }

            // Give rotary focus once everything is composed
            LaunchedEffect(Unit) {
                focusRequester.requestFocus()
            }
        }
    }

    @Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
    @Composable
    fun NumericInputActivityPreview() {
        Box(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colors.background),
            contentAlignment = Alignment.Center
        ) {
            BuildLayout("TEST")
        }
    }
}
