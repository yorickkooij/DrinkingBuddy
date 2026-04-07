package com.example.drinkingbuddy.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drinkingbuddy.shared.models.DrinkModel
import com.example.drinkingbuddy.shared.models.DrinkSettings
import com.example.drinkingbuddy.shared.repositories.IDrinkSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DrinkConfigViewModel @Inject constructor(
    private val settingsRepo: IDrinkSettingsRepository
) : ViewModel() {
    private val _currentSettings = MutableStateFlow<DrinkSettings?>(null)
    val currentSettings: StateFlow<DrinkSettings?> = _currentSettings

    private val _drinkState = MutableStateFlow<DrinkModel?>(null)
    val drinkState: StateFlow<DrinkModel?> = _drinkState

    fun loadDrink(drinkId: String) {
        viewModelScope.launch {
            val settings = settingsRepo.loadSettings()
            _currentSettings.value = settings
            _drinkState.value = settings?.drinks?.find { it.id == drinkId }
                ?: DrinkModel("New Drink", "drink001", "#FFD700", 5.0f, 33.0f)
        }
    }

    fun saveDrink(drink: DrinkModel) {
        val currentSettings = _currentSettings.value ?: return
        val existingIndex = currentSettings.drinks.indexOfFirst { it.id == drink.id }
        val updatedDrinks = if (existingIndex >= 0) {
            currentSettings.drinks.map { d -> if (d.id != drink.id) d else drink }
        } else {
            currentSettings.drinks + drink
        }
        val newSettings = currentSettings.copy(drinks = updatedDrinks)
        viewModelScope.launch {
            settingsRepo.saveSettings(newSettings)
            _currentSettings.value = newSettings
            _drinkState.value = drink
        }
    }
}

