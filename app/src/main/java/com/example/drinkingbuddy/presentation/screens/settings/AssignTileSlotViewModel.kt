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
        val slot = selectedSlot ?: return
        val ids = _originalDrinks.value.map { it.id }.toMutableList()
        if (slot >= ids.size) {
            // Empty slot picked: move the drink to the end.
            ids.remove(assignDrink.id)
            ids += assignDrink.id
        } else {
            // Taken slot picked: swap if the drink was already on the tile, else replace.
            val existing = ids.indexOf(assignDrink.id)
            if (existing != -1) ids[existing] = ids[slot]
            ids[slot] = assignDrink.id
        }
        viewModelScope.launch { drinkService.saveTileSlotDrinks(ids) }
    }
}

