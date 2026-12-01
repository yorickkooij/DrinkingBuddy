package com.example.drinkingbuddy

import android.content.Context
import androidx.work.WorkManager
import com.example.drinkingbuddy.shared.repositories.DrinkSeriesRepository
import com.example.drinkingbuddy.shared.repositories.DrinkSettingsRepository
import com.example.drinkingbuddy.shared.repositories.IDrinkSeriesRepository
import com.example.drinkingbuddy.shared.repositories.IDrinkSettingsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// Classes with an @Inject constructor (the repositories, DrinkService) need no entry here.

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds abstract fun settingsRepository(impl: DrinkSettingsRepository): IDrinkSettingsRepository
    @Binds abstract fun seriesRepository(impl: DrinkSeriesRepository): IDrinkSeriesRepository
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton
    fun provideWorkManager(@ApplicationContext context: Context) = WorkManager.getInstance(context)
}
