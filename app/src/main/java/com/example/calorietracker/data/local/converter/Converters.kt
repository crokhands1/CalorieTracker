package com.example.calorietracker.data.local.converter

import androidx.room.TypeConverter
import com.example.calorietracker.domain.model.*

class Converters {
    @TypeConverter fun fromGender(value: Gender) = value.name
    @TypeConverter fun toGender(value: String) = Gender.valueOf(value)

    @TypeConverter fun fromActivityLevel(value: ActivityLevel) = value.name
    @TypeConverter fun toActivityLevel(value: String) = ActivityLevel.valueOf(value)

    @TypeConverter fun fromGoalType(value: GoalType) = value.name
    @TypeConverter fun toGoalType(value: String) = GoalType.valueOf(value)

    @TypeConverter fun fromMealType(value: MealType) = value.name
    @TypeConverter fun toMealType(value: String) = MealType.valueOf(value)
}