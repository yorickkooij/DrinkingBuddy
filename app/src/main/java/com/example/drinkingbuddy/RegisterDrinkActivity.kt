package com.example.drinkingbuddy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import androidx.wear.tiles.TileService
import com.example.drinkingbuddy.shared.services.DrinkService
import com.example.drinkingbuddy.tile.MainTileService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class RegisterDrinkActivity : ComponentActivity() {
    @Inject lateinit var drinkService: DrinkService

    override fun onCreate(savedInstanceState: Bundle?) {
        overridePendingTransition(0, 0)
        super.onCreate(savedInstanceState)
        val drinkId = intent.extras?.getString("drinkId")
        if (drinkId == null) {
            throw IllegalArgumentException("Drink could not be identified")
            finish()
            return
        }
        lifecycleScope.launch {
            drinkService.registerDrink(drinkId)
            finish()
        }
    }

    override fun finish(){
        super.finish()
        overridePendingTransition(0, 0)
    }
}