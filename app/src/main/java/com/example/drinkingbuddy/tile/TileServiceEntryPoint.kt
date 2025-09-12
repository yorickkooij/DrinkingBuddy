package com.example.drinkingbuddy.tile

import com.example.drinkingbuddy.shared.repositories.IDrinkSeriesRepository
import com.example.drinkingbuddy.shared.repositories.IDrinkSettingsRepository
import com.example.drinkingbuddy.shared.services.DrinkService
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface TileServiceEntryPoint {
    fun settingsRepository(): IDrinkSettingsRepository
    fun seriesRepository(): IDrinkSeriesRepository
    fun drinkService(): DrinkService
}