package com.example.drinkingbuddy.presentation.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drinkingbuddy.shared.models.DrinkModel
import com.example.drinkingbuddy.shared.models.DrinkSettings
import com.example.drinkingbuddy.shared.repositories.IDrinkSeriesRepository
import com.example.drinkingbuddy.shared.repositories.IDrinkSettingsRepository
import com.example.drinkingbuddy.shared.services.DrinkService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DrinkListViewModel @Inject constructor(
    private val settings: IDrinkSettingsRepository,
    private val series: IDrinkSeriesRepository,
    private val drinkservice: DrinkService
) : ViewModel() {
    private val _drinkSettings = MutableStateFlow<DrinkSettings?>(null)
    val drinkSettings: StateFlow<DrinkSettings?> = _drinkSettings

    /** Show the how-to hint until the user has logged any drink (read from their drink data). */
    private val _showHint = MutableStateFlow(false)
    val showHint: StateFlow<Boolean> = _showHint

    private var deletedIndex = 0

    init {
        refreshSettings()
    }

    fun refreshSettings() {
        viewModelScope.launch {
            _drinkSettings.value = settings.loadSettings()
            _showHint.value = series.loadSeries().drinks.isEmpty() && series.loadHistory().all { it.drinks.isEmpty() }
        }
    }

    fun deleteDrink(drink: DrinkModel) {
        deletedIndex = _drinkSettings.value?.drinks?.indexOfFirst { it.id == drink.id } ?: 0
        viewModelScope.launch {
            settings.deleteDrink(drink.id)
            _drinkSettings.value = settings.loadSettings()
        }
    }

    fun undoDelete(drink: DrinkModel) {
        viewModelScope.launch {
            _drinkSettings.value = settings.updateSettings { s ->
                if (s.drinks.any { it.id == drink.id }) s
                else s.copy(drinks = s.drinks.toMutableList().apply { add(deletedIndex.coerceIn(0, size), drink) })
            }
        }
    }

    fun registerDrink(drink: DrinkModel, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            drinkservice.registerDrink(drink.id)
            _showHint.value = false
            onComplete()
        }
    }
}
