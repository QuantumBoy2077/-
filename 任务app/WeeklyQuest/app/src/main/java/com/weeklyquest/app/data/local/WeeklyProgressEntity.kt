package com.weeklyquest.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 周进度。每一周一行；[isCurrent] 标记当前进行中的周（至多一行）。
 * 经验满触发溢出结转时：当前行封存（isCurrent=false），插入新一周并写入结转经验。
 */
@Entity(tableName = "weekly_progress")
data class WeeklyProgressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weekIndex: Int,
    val currentXp: Int,
    val cap: Int,
    /** ISO 日期，如 2026-08-03（周一） */
    val startDate: String,
    /** ISO 日期，如 2026-08-09（周日） */
    val endDate: String,
    val isCurrent: Boolean = true
)
