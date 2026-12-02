import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.drinkingbuddy.presentation.screens.settings.AssignTileSlotViewModel
import com.example.drinkingbuddy.shared.components.DrinkButton
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.drinkingbuddy.shared.components.input.FloatingActionButton

@Composable
fun AssignTileSlotScreen(
    drinkId: String,
    onBack: () -> Unit,
    viewModel: AssignTileSlotViewModel = hiltViewModel()
) {
    val originalDrinks by viewModel.originalDrinks.collectAsState()
    val assignDrink by viewModel.assignDrink.collectAsState()
    var selectedSlot by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(drinkId) {
        viewModel.loadDrinks(drinkId)
    }

    fun saveDrinkSlots() {
        viewModel.saveDrinkSlots(selectedSlot)
        onBack()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(4.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            for (row in 0 until 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (col in 0 until 2) {
                        val index = row * 2 + col
                        var drink = originalDrinks.getOrNull(index)
                        val isSelected = selectedSlot == index
                        if (!isSelected && drink?.id == assignDrink?.id && assignDrink != null && selectedSlot != null)
                            drink = originalDrinks.getOrNull(selectedSlot!!)
                        if (drink != null || index == originalDrinks.size) {
                            DrinkButton(
                                drink = if(isSelected) assignDrink else drink,
                                isSelected = isSelected,
                                onClick =  { selectedSlot = if (selectedSlot == index) null else index },
                                size = 60,
                            )
                        } else {
                            Spacer(modifier = Modifier.size(60.dp))
                        }
                    }
                }
            }
        }
        // Confirm only once a slot is picked; going back without saving is a swipe right.
        if (selectedSlot != null) {
            FloatingActionButton(
                icon = Icons.Default.Check,
                contentDescription = "Save tile slot",
                onClick = ::saveDrinkSlots, // saves, then goes back once
            )
        }
    }
}
