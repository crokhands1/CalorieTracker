package com.example.calorietracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class DailySummaryEntity(
    @PrimaryKey val date: String, // yyyy-MM-dd
    val totalCalories: Float,
    val totalProtein: Float,
    val totalFat: Float,
    val totalCarbs: Float
)