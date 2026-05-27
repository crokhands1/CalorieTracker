package com.example.calorietracker

import android.app.Application
import androidx.work.*
import com.example.calorietracker.data.local.AppDatabase
import com.example.calorietracker.data.repository.AppRepository
import com.example.calorietracker.worker.CleanupWorker
import com.example.calorietracker.worker.DailySummaryWorker
import java.util.concurrent.TimeUnit

class CalorieTrackerApp : Application() {
    lateinit var repository: AppRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val db = AppDatabase.getInstance(this)
        repository = AppRepository(db)

        // Периодическая очистка старых записей (раз в сутки)
        val cleanupRequest = PeriodicWorkRequestBuilder<CleanupWorker>(1, TimeUnit.DAYS)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "cleanup",
            ExistingPeriodicWorkPolicy.KEEP,
            cleanupRequest
        )

        // Ежечасное обновление дневных сводок
        val summaryRequest = PeriodicWorkRequestBuilder<DailySummaryWorker>(1, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "daily_summary",
            ExistingPeriodicWorkPolicy.KEEP,
            summaryRequest
        )
    }
}