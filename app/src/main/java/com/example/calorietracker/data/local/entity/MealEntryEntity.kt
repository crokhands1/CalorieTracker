package com.example.calorietracker.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.calorietracker.domain.model.MealType

@Entity(
    tableName = "meal_entry",
    foreignKeys = [ForeignKey(
        entity = FoodEntity::class,
        parentColumns = ["id"],
        childColumns = ["foodId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("foodId")]
)
data class MealEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val foodId: Long,
    val mealType: MealType,
    val weightGrams: Float,
    val timestamp: Long,
    val date: String,             // "yyyy-MM-dd"
    val calories: Float,
    val protein: Float,
    val fat: Float,
    val carbs: Float
)