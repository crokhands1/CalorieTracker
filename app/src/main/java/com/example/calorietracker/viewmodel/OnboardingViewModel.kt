package com.example.calorietracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.calorietracker.CalorieTrackerApp
import com.example.calorietracker.data.local.entity.UserProfileEntity
import com.example.calorietracker.domain.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

class OnboardingViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as CalorieTrackerApp).repository

    val name = MutableStateFlow("")
    val age = MutableStateFlow("")
    val weight = MutableStateFlow("")
    val height = MutableStateFlow("")
    val targetWeight = MutableStateFlow("")
    val gender = MutableStateFlow(Gender.MALE)
    val activityLevel = MutableStateFlow(ActivityLevel.SEDENTARY)
    val goal = MutableStateFlow(GoalType.MAINTAIN)

    private val _norm = MutableStateFlow<DailyNorm?>(null)
    val norm: StateFlow<DailyNorm?> = _norm

    fun calculate() {
        val w = weight.value.toFloatOrNull() ?: return
        val h = height.value.toIntOrNull() ?: return
        val a = age.value.toIntOrNull() ?: return
        val bmr = if (gender.value == Gender.MALE) {
            88.362 + (13.397 * w) + (4.799 * h) - (5.677 * a)
        } else {
            447.593 + (9.247 * w) + (3.098 * h) - (4.330 * a)
        }
        val tdee = bmr * activityLevel.value.coefficient
        val targetCal = when (goal.value) {
            GoalType.MAINTAIN -> tdee
            GoalType.LOSE_WEIGHT -> tdee * 0.8
            GoalType.GAIN_WEIGHT -> tdee * 1.15
        }
        val protein = w * 1.6f
        val fat = w * 1.1f
        val carbs = (targetCal - protein * 4 - fat * 9) / 4
        _norm.value = DailyNorm(targetCal.toFloat(), protein, fat, carbs.toFloat())
    }

    fun saveProfile() {
        viewModelScope.launch {
            val profile = UserProfileEntity(
                name = name.value,
                age = age.value.toInt(),
                weightKg = weight.value.toFloat(),
                heightCm = height.value.toInt(),
                targetWeightKg = targetWeight.value.toFloat(),
                gender = gender.value,
                activityLevel = activityLevel.value,
                goal = goal.value,
                lastUpdateDate = LocalDate.now().toString()
            )
            repository.saveProfile(profile)
        }
    }
}