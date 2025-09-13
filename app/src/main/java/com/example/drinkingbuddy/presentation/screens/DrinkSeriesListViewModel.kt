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
class DrinkSeriesListViewModel @Inject constructor(
    private val drinkService: DrinkService
) : ViewModel() {
    private val _allDrinkSeries = MutableStateFlow<List<DrinkRegistrationSeriesModel>>(emptyList())
    val allDrinkSeries: StateFlow<List<DrinkRegistrationSeriesModel>> = _allDrinkSeries

    init {
        viewModelScope.launch {
            val history = drinkService.getDrinkSeriesHistory()
            val active = drinkService.getActiveDrinkSeries()
            val combined = if (active.drinks.isNotEmpty()) history + active else history
            _allDrinkSeries.value = combined.reversed()
        }
    }
}

