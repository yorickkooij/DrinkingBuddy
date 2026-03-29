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
import com.example.drinkingbuddy.shared.models.DrinkSession
import java.math.RoundingMode
import java.time.Instant
import com.example.drinkingbuddy.R
import com.example.drinkingbuddy.shared.components.input.DisplayDrinkIcon
import com.example.drinkingbuddy.shared.models.DrinkSettings

@Composable
fun DisplayDrinkRegistrationSeries(
    session: DrinkSession,
    onClick: (DrinkRegistrationModel) -> Unit = {}
) {
    Text(
        text = "Drink Registration",
        style = MaterialTheme.typography.title2,
        modifier = Modifier.padding(bottom = 6.dp)
    )
    DrinkRegistrationSeriesSummary(session)
    Text(
        text = "Drinks",
        style = MaterialTheme.typography.title3,
        modifier = Modifier.padding(top = 6.dp, bottom = 6.dp)
    )
    session.series.drinks.map {
        DrinkRegistrationChip(it, onClick = { onClick(it) })
    }
}

@Composable
fun DisplayDrinkRegistrationSeriesList(
    sessions: List<DrinkSession>,
    onClick: (session: DrinkSession) -> Unit = {}
) {
    Text(
        text = "Drink Registration Series",
        style = MaterialTheme.typography.title2,
        modifier = Modifier.padding(bottom = 6.dp)
    )
    sessions.map { DrinkRegistrationSeriesSummary(it, onClick = { onClick(it) }) }
}

@Composable
fun DrinkRegistrationSeriesSummary(
    session: DrinkSession,
    onClick: (session: DrinkSession) -> Unit = {}
) {
    val series = session.series
    val totalUnits = series.totalAlcoholUnits().toBigDecimal().setScale(1, RoundingMode.HALF_UP)
    val time = series.firstDrinkTime()?.toString()?.substring(0, 10)
    val duration = series.totalDuration().toBigDecimal().setScale(1, RoundingMode.HALF_UP)
        .toString()
    Chip(
        onClick = { onClick(session) },
        label = { Text("$time") },
        secondaryLabel = { Text("$totalUnits Units - $duration hours") },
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
    val time = drinkRegistration.time.toString().substring(11, 16)
    Chip(
        onClick = { onClick(drinkRegistration) },
        label = { Text(time) },
        secondaryLabel = { Text("${drink.name} ($units Units)") },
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
    val session = DrinkSession(series, DrinkSettings())
    PageWrapper {
        DisplayDrinkRegistrationSeries(session)
    }

}