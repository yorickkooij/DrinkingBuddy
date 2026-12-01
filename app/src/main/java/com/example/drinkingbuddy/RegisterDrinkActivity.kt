package com.example.drinkingbuddy

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.example.drinkingbuddy.shared.services.DrinkService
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
            Log.w("RegisterDrinkActivity", "Started without a drinkId")
            finish()
            return
        }
        lifecycleScope.launch {
            try {
                drinkService.registerDrink(drinkId)
            } catch (e: IllegalArgumentException) {
                // A tile button can still point at a drink that was just deleted.
                Log.w("RegisterDrinkActivity", "Unknown drink $drinkId", e)
            }
            finish()
        }
    }

    override fun finish(){
        super.finish()
        overridePendingTransition(0, 0)
    }
}