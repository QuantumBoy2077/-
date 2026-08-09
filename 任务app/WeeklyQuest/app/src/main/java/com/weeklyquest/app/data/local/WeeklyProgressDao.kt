package com.weeklyquest.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WeeklyProgressDao {

    @Query("SELECT * FROM weekly_progress WHERE isCurrent = 1 LIMIT 1")
    fun observeCurrent(): Flow<WeeklyProgressEntity?>

    @Query("SELECT * FROM weekly_progress WHERE isCurrent = 1 LIMIT 1")
    suspend fun getCurrent(): WeeklyProgressEntity?

    @Insert
    suspend fun insert(week: WeeklyProgressEntity): Long

    @Update
    suspend fun update(week: WeeklyProgressEntity)

    /** 满级且正常休完一周的条数，用于「连续 N 周满级」徽章 */
    @Query("SELECT COUNT(*) FROM weekly_progress WHERE isCurrent = 0 AND currentXp >= cap")
    fun observeFullWeeksCount(): Flow<Int>
}
