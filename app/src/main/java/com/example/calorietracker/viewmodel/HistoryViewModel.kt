package com.example.calorietracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.calorietracker.CalorieTrackerApp
import com.example.calorietracker.data.local.entity.DailySummaryEntity
import com.example.calorietracker.data.local.entity.FoodEntity
import com.example.calorietracker.data.local.entity.MealEntryEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as CalorieTrackerApp).repository

    val selectedDate = MutableStateFlow(LocalDate.now())
    val entriesForDate = MutableStateFlow<List<MealEntryEntity>>(emptyList())
    val summaries = MutableStateFlow<List<DailySummaryEntity>>(emptyList())
    val foodMap = MutableStateFlow<Map<Long, FoodEntity>>(emptyMap())

    fun loadData() {
        viewModelScope.launch {
            val date = selectedDate.value.toString()
            // загружаем продукты для отображения названий
            val allFoods = repository.getAllFoods()
            foodMap.value = allFoods.associateBy { it.id }
            entriesForDate.value = repository.getEntriesForDate(date)
            val start = selectedDate.value.withDayOfMonth(1).toString()
            val end = selectedDate.value.withDayOfMonth(selectedDate.value.lengthOfMonth()).toString()
            summaries.value = repository.getSummariesBetween(start, end)
        }
    }

    fun changeDate(date: LocalDate) {
        selectedDate.value = date
        loadData()
    }
}