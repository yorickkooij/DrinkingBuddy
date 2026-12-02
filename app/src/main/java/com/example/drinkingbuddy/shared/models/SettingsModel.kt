package com.example.drinkingbuddy.shared.models

import kotlinx.serialization.Serializable
import kotlin.math.roundToLong

enum class Sex(val label: String, val constant: Double) {
    MALE("Male", 0.68),
    OTHER("Other", 0.60),
    FEMALE("Female", 0.55)
}

val defaultDrinkList = listOf(
    DrinkModel("Beer", "drink001", "#FFD700", 5.0f, 33.0f, "Beer"),
    DrinkModel("Special Beer", "drink013", "#FFD700", 8.0f, 33.0f, "Special Beer"),
    DrinkModel("Wine", "drink033", "#800080", 12.0f, 15.0f, "Wine"),
    DrinkModel("Vodka", "drink023", "#FFFFFF", 40.0f, 4.0f, "Vodka"),
    DrinkModel("Whiskey", "drink006", "#8B4513", 40.0f, 4.0f, "Whiskey"),
    DrinkModel("Cocktail", "drink016", "#FF6347", 15.0f, 10.0f, "Cocktail"),
    DrinkModel("Shot", "drink012", "#8B4513", 40.0f, 4.0f, "Shot"),
    DrinkModel("Non-Alcoholic", "drink020", "#FF6347", 0.0f, 33.0f, "Non-Alcoholic"),
)

@Serializable
data class DrinkSettings(
    val weight: Int = 60,                  // User weight in kg
    val sex: Sex = Sex.FEMALE,             // User sex (Male, Female, Other)
    val alcoholConsumptionRate: Int = 60,  // Time interval (minutes) for consuming a standard unit of alcohol. 0 disables pacing.
    val drinks: List<DrinkModel> = defaultDrinkList, // List of drink configurations
    val tileSlotDrinkIds: List<String> = emptyList(), // List of drink IDs assigned to tile slots
    val onboarded: Boolean = false,       // Set once the app has opened on Settings for the first launch
) {
    /** Minutes to wait after [drink] before the next one. 0 for non-alcoholic drinks or when pacing is off. */
    fun pacingMinutes(drink: DrinkModel): Long = (alcoholConsumptionRate * drink.alcoholUnits()).roundToLong()
}
