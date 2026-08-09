package com.weeklyquest.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 任务完成记录（经验的来源凭证）。
 */
@Entity(tableName = "completions")
data class CompletionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long,
    val weekIndex: Int,
    val xpGained: Int,
    val completedAt: Long
)
