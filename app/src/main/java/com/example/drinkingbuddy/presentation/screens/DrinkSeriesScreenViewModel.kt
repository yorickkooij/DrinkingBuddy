package com.example.drinkingbuddy.presentation.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drinkingbuddy.shared.models.DrinkRegistrationSeriesModel
import com.example.drinkingbuddy.shared.services.DrinkService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DrinkSeriesScreenViewModel @Inject constructor(
    private val drinkService: DrinkService
) : ViewModel() {
    private val _drinkSeries = MutableStateFlow<DrinkRegistrationSeriesModel?>(null)
    val drinkSeries: StateFlow<DrinkRegistrationSeriesModel?> = _drinkSeries

    fun loadDrinkSeries(drinkSeriesID: String) {
        viewModelScope.launch {
            var allDrinkSeries = drinkService.getDrinkSeriesHistory()
            val activeDrinkSeries = drinkService.getActiveDrinkSeries()
            if (activeDrinkSeries.drinks.isNotEmpty()) {
                allDrinkSeries = allDrinkSeries + activeDrinkSeries
            }
            _drinkSeries.value = allDrinkSeries.find { it.id == drinkSeriesID }
        }
    }
}

