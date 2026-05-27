package com.example.calorietracker.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "food")
data class FoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val brand: String = "",
    @ColumnInfo(name = "calories_per_100") val caloriesPer100: Float,
    @ColumnInfo(name = "protein_per_100") val proteinPer100: Float,
    @ColumnInfo(name = "fat_per_100") val fatPer100: Float,
    @ColumnInfo(name = "carbs_per_100") val carbsPer100: Float,
    @ColumnInfo(name = "is_custom") val isCustom: Boolean = false
)