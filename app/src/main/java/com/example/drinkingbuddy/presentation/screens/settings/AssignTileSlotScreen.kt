import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.wear.tooling.preview.devices.WearDevices
import com.example.drinkingbuddy.shared.components.DrinkButton
import com.example.drinkingbuddy.shared.components.input.FloatingActionButton
import com.example.drinkingbuddy.shared.models.DrinkModel
import com.example.drinkingbuddy.shared.repositories.FakeDrinkSeriesRepository
import com.example.drinkingbuddy.shared.repositories.FakeDrinkSettingsRepository
import com.example.drinkingbuddy.shared.services.DrinkService
import com.example.drinkingbuddy.shared.services.FakeDrinkService
import kotlinx.coroutines.launch

@Composable
fun AssignTileSlotScreen(
    drinkId: String,
    drinkService: DrinkService,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var originalDrinks by remember { mutableStateOf<List<DrinkModel>>(emptyList()) }
    var assignDrink by remember { mutableStateOf<DrinkModel?>(null) }
    var selectedSlot by remember { mutableStateOf<Int?>(null) }

    fun saveDrinkSlots() {
        if(assignDrink == null) return
        scope.launch {
            val newButtonList = originalDrinks.map{ it.id }.toMutableList()

            // Check if drink already exists in tile config
            val existingIndex = newButtonList.indexOf(assignDrink!!.id)
            if (existingIndex != -1) newButtonList[existingIndex] = newButtonList[selectedSlot!!]// Swap

            if (selectedSlot == originalDrinks.size) newButtonList += assignDrink!!.id
            else newButtonList[selectedSlot!!] = assignDrink!!.id

            drinkService.saveTileSlotDrinks(newButtonList)
            onBack()
        }
    }

    LaunchedEffect(Unit) {
        originalDrinks = drinkService.getTileSlotDrinks()
        assignDrink = drinkService.getDrinkById(drinkId)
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
                                isSelected,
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
        // Center button for confirm or return
        FloatingActionButton(
            title = (if (selectedSlot != null) "✅" else "↩"),
            onClick = {
                if (selectedSlot != null) saveDrinkSlots()
                onBack()
            }
        )
    }
}

@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun PreviewAssignTileSlotScreen() {
    AssignTileSlotScreen(
        drinkId = "Beer",
        drinkService = FakeDrinkService(LocalContext.current),
        onBack = {}
    )
}
