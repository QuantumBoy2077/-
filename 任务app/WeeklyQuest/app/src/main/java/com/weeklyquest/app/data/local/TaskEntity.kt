package com.weeklyquest.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 用户自定义任务（需求 R4）。
 * 任务本身是"模板"，完成后往 completions 写记录。
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subtitle: String = "",
    val xp: Int,
    /** DAILY / WEEKLY / ONCE，见 domain.RepeatType */
    val repeatType: String = "DAILY",
    val sortOrder: Int = 0,
    val isArchived: Boolean = false,
    val createdAt: Long
)
