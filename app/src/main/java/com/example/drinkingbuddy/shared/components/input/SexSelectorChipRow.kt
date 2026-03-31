package com.example.drinkingbuddy.shared.components.input

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.tooling.preview.devices.WearDevices
import com.example.drinkingbuddy.shared.components.ScreenWrapper
import com.example.drinkingbuddy.shared.models.Sex

@Composable
fun SexSelectorChipRow(
    selectedSex: Sex,
    onSexSelected: (Sex) -> Unit
) {
    Row(
        modifier = Modifier.padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "Sex",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(end = 8.dp),
            textAlign = TextAlign.Start
        )
        Text(
            "Determines the alcohol breakdown rate constant",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(0.dp),
            textAlign = TextAlign.Center
        )
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Sex.entries.forEach { sex ->
                val isSelected = sex == selectedSex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer)
                        .padding(2.dp)
                        .align(Alignment.CenterVertically)
                        .clickable { onSexSelected(sex) },
                ) {
                    Column(
                        modifier = Modifier
                            .padding(0.dp)
                            .align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = sex.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = sex.constant.toString(),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun PreviewSexSelectorChipRow() {
    var sex = remember { mutableStateOf(Sex.FEMALE) }
    ScreenWrapper {
        item { SexSelectorChipRow(selectedSex = sex.value, onSexSelected = { sex.value = it }) }
    }
}


