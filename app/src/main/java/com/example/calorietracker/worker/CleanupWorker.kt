package com.example.calorietracker.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.calorietracker.CalorieTrackerApp
import java.time.LocalDate

class CleanupWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val repo = (applicationContext as CalorieTrackerApp).repository
        val thirtyDaysAgo = System.currentTimeMillis() - 30L * 24 * 3600 * 1000
        repo.deleteEntriesOlderThan(thirtyDaysAgo)
        repo.deleteSummariesBefore(LocalDate.now().minusDays(30).toString())
        return Result.success()
    }
}