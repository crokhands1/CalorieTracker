package com.example.calorietracker.data.local.dao

import androidx.room.*
import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.sqlite.db.SupportSQLiteQuery
import com.example.calorietracker.data.local.entity.UserProfileEntity

@Dao
interface UserProfileDao {
    @RawQuery
    suspend fun get(query: SupportSQLiteQuery): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(profile: UserProfileEntity)

    companion object {
        fun getProfileQuery(): SupportSQLiteQuery {
            return SimpleSQLiteQuery("SELECT * FROM user_profile LIMIT 1")
        }
    }
}