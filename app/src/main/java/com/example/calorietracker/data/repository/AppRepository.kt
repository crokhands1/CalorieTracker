package com.example.calorietracker.data.repository

import com.example.calorietracker.data.local.AppDatabase
import com.example.calorietracker.data.local.dao.DailySummaryDao
import com.example.calorietracker.data.local.dao.UserProfileDao
import com.example.calorietracker.data.local.entity.*

class AppRepository(private val db: AppDatabase) {
    private val foodDao = db.foodDao()
    private val mealDao = db.mealEntryDao()
    private val summaryDao = db.dailySummaryDao()
    private val profileDao = db.userProfileDao()

    suspend fun getProfile() = profileDao.get(UserProfileDao.getProfileQuery())
    suspend fun saveProfile(profile: UserProfileEntity) = profileDao.save(profile)
    suspend fun getAllFoods(): List<FoodEntity> = foodDao.getAll()
    suspend fun searchFood(query: String) = foodDao.search(query)
    suspend fun getFoodById(id: Long) = foodDao.getById(id)
    suspend fun addCustomFood(food: FoodEntity) = foodDao.insert(food)

    suspend fun getEntriesForDate(date: String) = mealDao.getEntriesForDate(date)
    suspend fun addMealEntry(entry: MealEntryEntity) = mealDao.insert(entry)
    suspend fun deleteMealEntry(entry: MealEntryEntity) = mealDao.delete(entry)
    suspend fun deleteEntriesOlderThan(cutoffMillis: Long) = mealDao.deleteOlderThan(cutoffMillis)

    suspend fun updateDailySummary(date: String) {
        val entries = mealDao.getEntriesForDate(date)
        val totalCal = entries.sumOf { it.calories.toDouble() }.toFloat()
        val totalProt = entries.sumOf { it.protein.toDouble() }.toFloat()
        val totalFat = entries.sumOf { it.fat.toDouble() }.toFloat()
        val totalCarbs = entries.sumOf { it.carbs.toDouble() }.toFloat()
        summaryDao.insert(DailySummaryEntity(date, totalCal, totalProt, totalFat, totalCarbs))
    }

    suspend fun getSummariesBetween(start: String, end: String) =
        summaryDao.getBetween(DailySummaryDao.getBetweenQuery(start, end))
    suspend fun deleteSummariesBefore(cutoff: String) {
        summaryDao.deleteBefore(DailySummaryDao.deleteBeforeQuery(cutoff))
    }
}