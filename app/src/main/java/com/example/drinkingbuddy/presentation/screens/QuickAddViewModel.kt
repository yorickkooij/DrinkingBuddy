package com.example.drinkingbuddy.presentation.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drinkingbuddy.shared.models.DrinkModel
import com.example.drinkingbuddy.shared.services.DrinkService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuickAddViewModel @Inject constructor(
    private val drinkService: DrinkService
) : ViewModel() {

    fun registerDrink(drink: DrinkModel, onSuccess: () -> Unit) {
        viewModelScope.launch {
            drinkService.registerDrinkModel(drink)
            onSuccess()
        }
    }
}

