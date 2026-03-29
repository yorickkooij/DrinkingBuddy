package com.example.drinkingbuddy.presentation.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drinkingbuddy.shared.models.DrinkSession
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
    private val _drinkSession = MutableStateFlow<DrinkSession?>(null)
    val drinkSession: StateFlow<DrinkSession?> = _drinkSession

    fun loadDrinkSeries(drinkSeriesID: String) {
        viewModelScope.launch {
            _drinkSession.value = drinkService.getAllDrinkSessions()
                .find { it.series.id == drinkSeriesID }
        }
    }
}
