package com.example.drinkingbuddy.presentation.screens

import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drinkingbuddy.shared.models.DrinkRegistrationModel
import com.example.drinkingbuddy.shared.models.DrinkSession
import com.example.drinkingbuddy.shared.services.DrinkService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class DrinkSeriesListViewModel @Inject constructor(
    private val drinkService: DrinkService
) : ViewModel() {
    private val _allDrinkSessions = MutableStateFlow<List<DrinkSession>>(emptyList())
    val allDrinkSessions: StateFlow<List<DrinkSession>> = _allDrinkSessions

    private val _groupedByMonth = MutableStateFlow<Map<String, List<DrinkSession>>>(emptyMap())
    val groupedByMonth: StateFlow<Map<String, List<DrinkSession>>> = _groupedByMonth

    private val _activeSeriesId = MutableStateFlow<String?>(null)
    val activeSeriesId: StateFlow<String?> = _activeSeriesId

    private val _activeSession = MutableStateFlow<DrinkSession?>(null)
    val activeSession: StateFlow<DrinkSession?> = _activeSession

    val expandedMonths = mutableStateMapOf<String, Boolean>()
    val expandedSessions = mutableStateMapOf<String, Boolean>()

    private val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy")

    init {
        viewModelScope.launch { loadData() }
    }

    private suspend fun loadData() {
        val activeSeries = drinkService.getActiveDrinkSeries()
        val activeId = activeSeries.id.takeIf { activeSeries.drinks.isNotEmpty() }
        _activeSeriesId.value = activeId

        val sessions = drinkService.getAllDrinkSessions()
        _allDrinkSessions.value = sessions

        _activeSession.value = sessions.find { it.series.id == activeId }

        val grouped = sessions
            .filter { it.series.id != activeId }
            .sortedByDescending { it.series.firstDrinkTime() }
            .groupBy { session ->
                session.series.firstDrinkTime()
                    ?.atZone(ZoneId.systemDefault())
                    ?.format(monthFormatter)
                    ?: "Unknown"
            }
        _groupedByMonth.value = grouped
    }

    fun deleteSession(session: DrinkSession) {
        viewModelScope.launch {
            drinkService.deleteSeries(session.series.id)
            loadData()
        }
    }

    fun deleteDrink(session: DrinkSession, drinkReg: DrinkRegistrationModel) {
        viewModelScope.launch {
            drinkService.deleteDrinkRegistration(session.series.id, drinkReg.id)
            loadData()
        }
    }

    fun toggleMonth(monthKey: String) {
        expandedMonths[monthKey] = !(expandedMonths[monthKey] ?: false)
    }

    fun toggleSession(seriesId: String) {
        expandedSessions[seriesId] = !(expandedSessions[seriesId] ?: false)
    }
}
