package com.example.drinkingbuddy.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drinkingbuddy.shared.models.DrinkModel
import com.example.drinkingbuddy.shared.services.DrinkService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AssignTileSlotViewModel @Inject constructor(
    private val drinkService: DrinkService
) : ViewModel() {
    private val _originalDrinks = MutableStateFlow<List<DrinkModel>>(emptyList())
    val originalDrinks: StateFlow<List<DrinkModel>> = _originalDrinks

    private val _assignDrink = MutableStateFlow<DrinkModel?>(null)
    val assignDrink: StateFlow<DrinkModel?> = _assignDrink

    fun loadDrinks(drinkId: String) {
        viewModelScope.launch {
            _originalDrinks.value = drinkService.getTileSlotDrinks()
            _assignDrink.value = drinkService.getDrinkById(drinkId)
        }
    }

    fun saveDrinkSlots(selectedSlot: Int?) {
        val assignDrink = _assignDrink.value ?: return
        val originalDrinks = _originalDrinks.value
        viewModelScope.launch {
            val newButtonList = originalDrinks.map { it.id }.toMutableList()
            val existingIndex = newButtonList.indexOf(assignDrink.id)
            if (existingIndex != -1 && selectedSlot != null) newButtonList[existingIndex] = newButtonList[selectedSlot]
            if (selectedSlot == originalDrinks.size) newButtonList += assignDrink.id
            else if (selectedSlot != null) newButtonList[selectedSlot] = assignDrink.id
            drinkService.saveTileSlotDrinks(newButtonList)
        }
    }
}

