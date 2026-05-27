package com.example.calorietracker.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.calorietracker.CalorieTrackerApp
import java.time.LocalDate

class DailySummaryWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val repo = (applicationContext as CalorieTrackerApp).repository
        repo.updateDailySummary(LocalDate.now().toString())
        return Result.success()
    }
}