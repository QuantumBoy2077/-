package com.weeklyquest.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CompletionDao {

    @Insert
    suspend fun insert(completion: CompletionEntity): Long

    @Query("SELECT * FROM completions WHERE weekIndex = :weekIndex ORDER BY id DESC")
    fun observeWeekCompletions(weekIndex: Int): Flow<List<CompletionEntity>>

    /** 查询某个时间点之后的完成记录（用于「今日已完成」判断） */
    @Query("SELECT * FROM completions WHERE completedAt >= :sinceMillis ORDER BY id DESC")
    fun observeSince(sinceMillis: Long): Flow<List<CompletionEntity>>
}
