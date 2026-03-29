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
class DrinkSeriesListViewModel @Inject constructor(
    private val drinkService: DrinkService
) : ViewModel() {
    private val _allDrinkSessions = MutableStateFlow<List<DrinkSession>>(emptyList())
    val allDrinkSessions: StateFlow<List<DrinkSession>> = _allDrinkSessions

    init {
        viewModelScope.launch {
            _allDrinkSessions.value = drinkService.getAllDrinkSessions()
        }
    }
}
