package com.example.calorietracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.calorietracker.domain.model.ActivityLevel
import com.example.calorietracker.domain.model.Gender
import com.example.calorietracker.domain.model.GoalType

@Entity
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val age: Int,
    val gender: Gender,
    val heightCm: Int,
    val weightKg: Float,
    val targetWeightKg: Float,
    val activityLevel: ActivityLevel,
    val goal: GoalType,
    val lastUpdateDate: String
)