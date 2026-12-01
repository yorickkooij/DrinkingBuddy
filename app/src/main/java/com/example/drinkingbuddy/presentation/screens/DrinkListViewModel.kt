package com.example.drinkingbuddy.presentation.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drinkingbuddy.shared.models.DrinkModel
import com.example.drinkingbuddy.shared.models.DrinkSettings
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
    private val drinkservice: DrinkService
) : ViewModel() {
    private val _drinkSettings = MutableStateFlow<DrinkSettings?>(null)
    val drinkSettings: StateFlow<DrinkSettings?> = _drinkSettings

    private var oldList: List<DrinkModel> = emptyList()

    init {
        refreshSettings()
    }

    fun refreshSettings() {
        viewModelScope.launch {
            _drinkSettings.value = settings.loadSettings()
        }
    }

    fun deleteDrink(drink: DrinkModel) {
        oldList = _drinkSettings.value?.drinks ?: emptyList()
        viewModelScope.launch {
            settings.deleteDrink(drink.id)
            _drinkSettings.value = settings.loadSettings()
        }
    }

    fun undoDelete(drink: DrinkModel) {
        viewModelScope.launch {
            val currentSettings = settings.loadSettings()
            // oldList is the list from before the delete, so it already contains the drink.
            settings.saveSettings(currentSettings.copy(drinks = oldList))
            _drinkSettings.value = settings.loadSettings()
        }
    }

    fun registerDrink(drink: DrinkModel, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            drinkservice.registerDrink(drink.id)
            onComplete()
        }
    }
}
