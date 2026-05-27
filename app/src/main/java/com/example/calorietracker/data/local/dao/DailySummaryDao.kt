package com.example.calorietracker.data.local.dao

import androidx.room.*
import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.sqlite.db.SupportSQLiteQuery
import com.example.calorietracker.data.local.entity.DailySummaryEntity

@Dao
interface DailySummaryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(summary: DailySummaryEntity)

    @RawQuery
    suspend fun getBetween(query: SupportSQLiteQuery): List<DailySummaryEntity>

    @RawQuery
    suspend fun deleteBefore(query: SupportSQLiteQuery): Int

    companion object {
        fun getBetweenQuery(start: String, end: String): SupportSQLiteQuery {
            return SimpleSQLiteQuery(
                "SELECT * FROM daily_summary WHERE date BETWEEN ? AND ? ORDER BY date",
                arrayOf(start, end)
            )
        }

        fun deleteBeforeQuery(cutoff: String): SupportSQLiteQuery {
            return SimpleSQLiteQuery(
                "DELETE FROM daily_summary WHERE date < ?",
                arrayOf(cutoff)
            )
        }
    }
}