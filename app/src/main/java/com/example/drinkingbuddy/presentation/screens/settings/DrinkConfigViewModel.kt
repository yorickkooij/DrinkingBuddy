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
        // Load once per edit screen. The screen recomposes when returning from the icon/colour
        // picker; reloading then would race the picker's save and show the old value again.
        if (_drinkState.value != null) return
        viewModelScope.launch {
            val settings = settingsRepo.loadSettings()
            _currentSettings.value = settings
            _drinkState.value = settings?.drinks?.find { it.id == drinkId }
                ?: DrinkModel("New Drink", "drink001", "#FFD700", 5.0f, 33.0f)
        }
    }

    fun saveDrink(drink: DrinkModel) {
        _drinkState.value = drink
        viewModelScope.launch {
            settingsRepo.saveDrink(drink)
            _currentSettings.value = settingsRepo.loadSettings()
        }
    }
}

