package com.example.calorietracker.data.local.dao

import androidx.room.*
import com.example.calorietracker.data.local.entity.MealEntryEntity

@Dao
interface MealEntryDao {
    @Query("SELECT * FROM meal_entry WHERE date = :date")
    suspend fun getEntriesForDate(date: String): List<MealEntryEntity>

    @Insert
    suspend fun insert(entry: MealEntryEntity)

    @Delete
    suspend fun delete(entry: MealEntryEntity)

    @Query("DELETE FROM meal_entry WHERE timestamp < :cutoffMillis")
    suspend fun deleteOlderThan(cutoffMillis: Long)

    @Query("SELECT * FROM meal_entry WHERE date BETWEEN :start AND :end")
    suspend fun getEntriesBetween(start: String, end: String): List<MealEntryEntity>
}