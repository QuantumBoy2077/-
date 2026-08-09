package com.weeklyquest.app.domain

import com.weeklyquest.app.data.local.TaskEntity
import com.weeklyquest.app.data.local.WeeklyProgressEntity

/** 领域模型：任务 */
data class Task(
    val id: Long,
    val title: String,
    val subtitle: String,
    val xp: Int,
    val repeatType: RepeatType,
    val sortOrder: Int,
    val createdAt: Long
)

enum class RepeatType { DAILY, WEEKLY, ONCE }

/** 领域模型：当前周进度 */
data class WeeklyProgress(
    val id: Long,
    val weekIndex: Int,
    val currentXp: Int,
    val cap: Int,
    val startDate: String,
    val endDate: String
) {
    val percent: Int get() = if (cap <= 0) 0 else (currentXp * 100 / cap).coerceIn(0, 100)
    val tier: GameRules.XpTier get() = GameRules.tierOf(currentXp, cap)
    val isFull: Boolean get() = currentXp >= cap
}

/** 首页聚合状态（P3 接入 ViewModel） */
data class HomeState(
    val week: WeeklyProgress?,
    val tasks: List<Task>,
    val completedTodayIds: Set<Long>,
    val completedThisWeekIds: Set<Long>,
    val streakWeeks: Int
) {
    companion object {
        val EMPTY = HomeState(
            week = null,
            tasks = emptyList(),
            completedTodayIds = emptySet(),
            completedThisWeekIds = emptySet(),
            streakWeeks = 0
        )
    }
}

// ── 实体 → 领域 映射 ─────────────────────────────────

fun TaskEntity.toDomain(): Task = Task(
    id = id,
    title = title,
    subtitle = subtitle,
    xp = xp,
    repeatType = runCatching { RepeatType.valueOf(repeatType) }.getOrDefault(RepeatType.DAILY),
    sortOrder = sortOrder,
    createdAt = createdAt
)

fun WeeklyProgressEntity.toDomain(): WeeklyProgress = WeeklyProgress(
    id = id,
    weekIndex = weekIndex,
    currentXp = currentXp,
    cap = cap,
    startDate = startDate,
    endDate = endDate
)
