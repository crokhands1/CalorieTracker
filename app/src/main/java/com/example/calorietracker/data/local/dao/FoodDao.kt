package com.example.calorietracker.data.local.dao

import androidx.room.*
import com.example.calorietracker.data.local.entity.FoodEntity

@Dao
interface FoodDao {
    @Query("SELECT * FROM food WHERE name LIKE '%' || :query || '%' LIMIT 20")
    suspend fun search(query: String): List<FoodEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(food: FoodEntity): Long

    @Query("SELECT * FROM food WHERE id = :id")
    suspend fun getById(id: Long): FoodEntity?
    @Query("SELECT * FROM food")
    suspend fun getAll(): List<FoodEntity>
}