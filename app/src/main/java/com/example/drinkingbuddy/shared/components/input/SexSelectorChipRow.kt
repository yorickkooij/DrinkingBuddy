package com.example.drinkingbuddy.shared.components.input

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.compose.ui.res.painterResource
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import com.example.drinkingbuddy.R
import androidx.wear.compose.material3.Text
import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.tooling.preview.devices.WearDevices
import com.example.drinkingbuddy.shared.components.ScreenWrapper
import com.example.drinkingbuddy.shared.components.isSmallScreen
import com.example.drinkingbuddy.shared.models.Sex

@Composable
fun SexSelectorChipRow(
    selectedSex: Sex,
    onSexSelected: (Sex) -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp)) // same shape as the outline below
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
                        // Wear minimum touch target; a bit lower on small screens so the title above
                        // keeps clear (the segments stay ~50dp wide, so still easy to hit).
                        .heightIn(min = if (isSmallScreen()) 40.dp else 48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer)
                        .padding(2.dp)
                        .align(Alignment.CenterVertically)
                        .clickable { onSexSelected(sex) },
                ) {
                    Icon(
                        painter = painterResource(sex.iconRes()),
                        contentDescription = sex.label,
                        tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.align(Alignment.Center).size(24.dp),
                    )
                }
            }
        }
    }
}

private fun Sex.iconRes(): Int = when (this) {
    Sex.MALE   -> R.drawable.sex_male
    Sex.FEMALE -> R.drawable.sex_female
    Sex.OTHER  -> R.drawable.sex_other
}

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun PreviewSexSelectorChipRow() {
    var sex = remember { mutableStateOf(Sex.FEMALE) }
    ScreenWrapper {
        item { SexSelectorChipRow(selectedSex = sex.value, onSexSelected = { sex.value = it }) }
    }
}


