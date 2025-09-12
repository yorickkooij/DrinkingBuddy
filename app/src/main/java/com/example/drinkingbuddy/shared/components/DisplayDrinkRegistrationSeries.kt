package com.example.drinkingbuddy.shared.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import androidx.wear.tooling.preview.devices.WearDevices
import com.example.drinkingbuddy.shared.models.DrinkModel
import com.example.drinkingbuddy.shared.models.DrinkRegistrationModel
import com.example.drinkingbuddy.shared.models.DrinkRegistrationSeriesModel
import java.math.RoundingMode
import java.time.Instant
import com.example.drinkingbuddy.R
import com.example.drinkingbuddy.shared.components.input.DisplayDrinkIcon

@Composable
fun DisplayDrinkRegistrationSeries(
    series: DrinkRegistrationSeriesModel,
    onClick: (DrinkRegistrationModel) -> Unit = {}
) {
    Text(
        text = "Drink Registration",
        style = MaterialTheme.typography.title2,
        modifier = Modifier.padding(bottom = 6.dp)
    )
    DrinkRegistrationSeriesSummary(series)
    Text(
        text = "Drinks",
        style = MaterialTheme.typography.title3,
        modifier = Modifier.padding(top = 6.dp, bottom = 6.dp)
    )
    series.drinks.map {
        DrinkRegistrationChip(it, onClick = { onClick(it) })
    }
}

@Composable
fun DisplayDrinkRegistrationSeriesList(
    seriesList: List<DrinkRegistrationSeriesModel>,
    onClick: (series: DrinkRegistrationSeriesModel) -> Unit = {}
) {
    Text(
        text = "Drink Registration Series",
        style = MaterialTheme.typography.title2,
        modifier = Modifier.padding(bottom = 6.dp)
    )
    seriesList.map { DrinkRegistrationSeriesSummary(it, onClick = { onClick(it) }) }
}

@Composable
fun DrinkRegistrationSeriesSummary(
    series: DrinkRegistrationSeriesModel,
    onClick: (series: DrinkRegistrationSeriesModel) -> Unit = {}
) {
    val totalUnits = series.totalAlcoholUnits().toBigDecimal().setScale(1, RoundingMode.HALF_UP)
    val time = series.firstDrinkTime()?.toString()?.substring(0, 16)?.replace("T", " ")
    val duration = series.totalDuration().toBigDecimal().setScale(1, RoundingMode.HALF_UP)
        .toString()
    Chip(
        onClick = { onClick(series) },
        label = { Text("Total: $totalUnits Units") },
        secondaryLabel = { Text("Start: $time\nDuration: $duration hours") },
        icon = { Text("\uD83C\uDF7B") },
        colors = ChipDefaults.primaryChipColors()
    )
}

@Composable
fun DrinkRegistrationChip(
    drinkRegistration: DrinkRegistrationModel,
    onClick: (drinkRegistration: DrinkRegistrationModel) -> Unit = {}
) {
    val drink = drinkRegistration.drink
    val units = drink.alcoholUnits().toBigDecimal().setScale(1, RoundingMode.HALF_UP)
    val time = drinkRegistration.time.toString().substring(0, 16).replace("T", " ")
    Chip(
        onClick = { onClick(drinkRegistration) },
        label = { Text("${drink.name} - $units Units") },
        secondaryLabel = { Text(time) },
        icon = { DisplayDrinkIcon(drink.icon) },
        colors = ChipDefaults.primaryChipColors()
    )
}

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun PreviewDisplayDrinkRegistrationSeries() {
    val drink = DrinkRegistrationModel(
        drink = DrinkModel("Beer", R.drawable.drink001, "#FFD700", 5.0f, 33.0f),
        time = Instant.now().minusSeconds((3600 * 1.5).toLong())
    )
    val drink2 = DrinkRegistrationModel(
        drink = DrinkModel("Wine", R.drawable.drink033, "#800080", 12.0f, 15.0f),
        time = Instant.now()
    )
    val series = DrinkRegistrationSeriesModel(listOf(drink, drink2))
    DisplayDrinkRegistrationSeries(series)
}