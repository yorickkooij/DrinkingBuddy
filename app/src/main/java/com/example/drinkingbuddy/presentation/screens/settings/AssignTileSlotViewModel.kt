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
        val ids = assignSlot(_originalDrinks.value.map { it.id }, assignDrink.id, slot)
        viewModelScope.launch { drinkService.saveTileSlotDrinks(ids) }
    }
}

/** New tile slot ids after putting [drinkId] in [slot]. A slot at or past the end means "the empty slot". */
internal fun assignSlot(ids: List<String>, drinkId: String, slot: Int): List<String> {
    val result = ids.toMutableList()
    if (slot >= result.size) {
        // Empty slot picked: move the drink to the end.
        result.remove(drinkId)
        result += drinkId
    } else {
        // Taken slot picked: swap if the drink was already on the tile, else replace.
        val existing = result.indexOf(drinkId)
        if (existing != -1) result[existing] = result[slot]
        result[slot] = drinkId
    }
    return result
}

