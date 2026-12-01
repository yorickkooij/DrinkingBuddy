package com.example.drinkingbuddy.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drinkingbuddy.shared.models.DrinkSettings
import com.example.drinkingbuddy.shared.repositories.IDrinkSettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepo: IDrinkSettingsRepository
) : ViewModel() {
    private val _currentSettings = MutableStateFlow<DrinkSettings?>(null)
    val currentSettings: StateFlow<DrinkSettings?> = _currentSettings

    fun loadSettings() {
        viewModelScope.launch {
            _currentSettings.value = settingsRepo.loadSettings()
        }
    }

    /** Changes only what [transform] touches, on top of the stored settings (not this screen's copy). */
    fun updateSettings(transform: (DrinkSettings) -> DrinkSettings) {
        viewModelScope.launch {
            _currentSettings.value = settingsRepo.updateSettings(transform)
        }
    }
}

