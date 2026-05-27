package com.example.calorietracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.calorietracker.CalorieTrackerApp
import com.example.calorietracker.data.local.entity.FoodEntity
import com.example.calorietracker.data.local.entity.MealEntryEntity
import com.example.calorietracker.domain.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class DiaryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as CalorieTrackerApp).repository

    val date = MutableStateFlow(LocalDate.now())
    val entries = MutableStateFlow<List<MealEntryEntity>>(emptyList())
    val foodMap = MutableStateFlow<Map<Long, FoodEntity>>(emptyMap())
    val dailyNorm = MutableStateFlow(DailyNorm(2000f, 100f, 70f, 250f))

    init {
        loadProfileNorm()
        loadEntries()
    }

    fun loadProfileNorm() {
        viewModelScope.launch {
            val profile = repository.getProfile()
            profile?.let {
                val w = it.weightKg
                val bmr = if (it.gender == Gender.MALE) {
                    88.362 + (13.397 * w) + (4.799 * it.heightCm) - (5.677 * it.age)
                } else {
                    447.593 + (9.247 * w) + (3.098 * it.heightCm) - (4.330 * it.age)
                }
                val tdee = bmr * it.activityLevel.coefficient
                val targetCal = when (it.goal) {
                    GoalType.MAINTAIN -> tdee
                    GoalType.LOSE_WEIGHT -> tdee * 0.8
                    GoalType.GAIN_WEIGHT -> tdee * 1.15
                }
                val protein = w * 1.6f
                val fat = w * 1.1f
                val carbs = (targetCal - protein * 4 - fat * 9) / 4
                dailyNorm.value = DailyNorm(targetCal.toFloat(), protein, fat, carbs.toFloat())
            }
        }
    }

    fun loadEntries() {
        viewModelScope.launch {
            val allFoods = repository.getAllFoods()
            foodMap.value = allFoods.associateBy { it.id }
            entries.value = repository.getEntriesForDate(date.value.toString())
        }
    }

    fun addMeal(mealType: MealType, food: FoodEntity, weightGrams: Float) {
        viewModelScope.launch {
            val factor = weightGrams / 100f
            val now = LocalDate.now().atTime(LocalTime.now())
                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val todayString = LocalDate.now().toString()
            val entry = MealEntryEntity(
                foodId = food.id,
                mealType = mealType,
                weightGrams = weightGrams,
                timestamp = now,
                date = todayString,
                calories = food.caloriesPer100 * factor,
                protein = food.proteinPer100 * factor,
                fat = food.fatPer100 * factor,
                carbs = food.carbsPer100 * factor
            )
            repository.addMealEntry(entry)
            loadEntries()
            repository.updateDailySummary(date.value.toString())
        }
    }

    fun deleteEntry(entry: MealEntryEntity) {
        viewModelScope.launch {
            repository.deleteMealEntry(entry)
            loadEntries()
            repository.updateDailySummary(date.value.toString())
        }
    }
}