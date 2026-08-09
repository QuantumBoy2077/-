package com.weeklyquest.app.data.repository

import com.weeklyquest.app.data.local.CompletionDao
import com.weeklyquest.app.data.local.CompletionEntity
import com.weeklyquest.app.data.local.TaskDao
import com.weeklyquest.app.data.local.TaskEntity
import com.weeklyquest.app.data.local.WeeklyProgressDao
import com.weeklyquest.app.data.local.WeeklyProgressEntity
import com.weeklyquest.app.data.prefs.Prefs
import com.weeklyquest.app.domain.GameRules
import com.weeklyquest.app.domain.HomeState
import com.weeklyquest.app.domain.RepeatType
import com.weeklyquest.app.domain.Task
import com.weeklyquest.app.domain.WeeklyProgress
import com.weeklyquest.app.domain.toDomain
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.ExperimentalCoroutinesApi

/**
 * 游戏数据唯一入口（AGENTS.md §7：所有写库操作必须走这里 + 事务）。
 *
 * 依赖 DAO 接口 + [TransactionRunner]，因此单元测试可以用内存伪实现
 * 在纯 JVM 下覆盖全部业务规则（溢出结转 / 重置）。
 *
 * @param prefs 可选；溢出满级时写入「待庆祝」标记，UI 展示一次后清除。
 * @param clock 时间源（测试可注入固定时间）。
 */
@OptIn(ExperimentalCoroutinesApi::class)
class GameRepository(
    private val taskDao: TaskDao,
    private val weeklyDao: WeeklyProgressDao,
    private val completionDao: CompletionDao,
    private val tx: TransactionRunner,
    private val prefs: Prefs? = null,
    private val clock: () -> Long = System::currentTimeMillis,
    private val zone: ZoneId = ZoneId.systemDefault()
) {

    // ── 观察流 ────────────────────────────────────────

    fun observeTasks(): Flow<List<Task>> =
        taskDao.observeActive().map { list -> list.map(TaskEntity::toDomain) }

    fun observeCurrentWeek(): Flow<WeeklyProgress?> =
        weeklyDao.observeCurrent().map { it?.toDomain() }

    /** 首页聚合流 */
    fun observeHome(): Flow<HomeState> {
        val taskAndWeek = observeTasks().combine(observeCurrentWeek()) { tasks, week ->
            tasks to week
        }
        val dayCompletions = dayBoundaryFlow().flatMapLatest { since ->
            completionDao.observeSince(since).map { completions ->
                completions.map { it.taskId }.toSet()
            }
        }
        val weekCompletions = weekBoundaryFlow().flatMapLatest { since ->
            completionDao.observeSince(since).map { completions ->
                completions.map { it.taskId }.toSet()
            }
        }
        val fullWeeks = weeklyDao.observeFullWeeksCount()
        return combine(taskAndWeek, dayCompletions, weekCompletions, fullWeeks) { taw, dc, wc, fw ->
            HomeState(
                week = taw.second,
                tasks = taw.first,
                completedTodayIds = dc,
                completedThisWeekIds = wc,
                streakWeeks = fw
            )
        }
    }

    // ── 周初始化 ──────────────────────────────────────

    /**
     * App 启动调用：确保当前周与系统日期一致。
     * - 无当前周 → 创建第 1 周（从当前周一算起）
     * - 当前周已过期（endDate 早于今天）→ 封存旧周，创建新周（从当前周一算起）
     * - 当前周有效 → 不动
     */
    suspend fun ensureCurrentWeek(): WeeklyProgressEntity = tx.run {
        val current = weeklyDao.getCurrent()
        if (current != null) {
            // 修复旧版 cap（数据迁移：旧数据 cap=100，新规则 cap=1000）
            if (current.cap != GameRules.WEEK_XP_CAP) {
                val fixed = current.copy(cap = GameRules.WEEK_XP_CAP)
                weeklyDao.update(fixed)
                return@run fixed
            }
            val today = todayLocalDate()
            val endDate = LocalDate.parse(current.endDate)
            if (today > endDate) {
                // 当前周已结束，封存并开新周（从当前周一算起，经验归零）
                weeklyDao.update(current.copy(isCurrent = false))
                return@run insertWeek(weekIndex = current.weekIndex + 1, carriedXp = 0, previous = null)
            }
            return@run current
        }
        insertWeek(weekIndex = 1, carriedXp = 0, previous = null)
    }

    // ── 任务（R4） ────────────────────────────────────

    suspend fun addTask(
        title: String,
        subtitle: String = "",
        xp: Int,
        repeatType: RepeatType = RepeatType.DAILY
    ): Long {
        require(title.isNotBlank()) { "任务内容不能为空" }
        require(GameRules.validateTaskRewards(xp)) {
            "奖励非法：经验需为非负整数"
        }
        return taskDao.insert(
            TaskEntity(
                title = title.trim(),
                subtitle = subtitle.trim(),
                xp = xp,
                repeatType = repeatType.name,
                sortOrder = taskDao.activeCount(),
                createdAt = clock()
            )
        )
    }

    suspend fun updateTask(
        taskId: Long,
        title: String,
        subtitle: String,
        xp: Int,
        repeatType: RepeatType
    ): Unit = tx.run {
        val existing = taskDao.getById(taskId)
            ?: throw IllegalArgumentException("任务不存在: $taskId")
        require(title.isNotBlank()) { "任务内容不能为空" }
        require(GameRules.validateTaskRewards(xp)) {
            "奖励非法：经验需为非负整数"
        }
        taskDao.update(
            existing.copy(
                title = title.trim(),
                subtitle = subtitle.trim(),
                xp = xp,
                repeatType = repeatType.name
            )
        )
    }

    /** 归档（软删除）：历史完成记录保留，仅移出任务列表 */
    suspend fun archiveTask(taskId: Long): Unit = tx.run {
        taskDao.archive(taskId)
    }

    // ── 完成任务（R3 + R5） ───────────────────────────

    /**
     * 完成任务：记完成记录 → 本周经验累加 → 溢出结算。
     */
    suspend fun completeTask(taskId: Long): Unit = tx.run {
        val task = taskDao.getById(taskId)
            ?: throw IllegalArgumentException("任务不存在: $taskId")
        val week = weeklyDao.getCurrent() ?: insertWeek(weekIndex = 1, carriedXp = 0, previous = null)

        completionDao.insert(
            CompletionEntity(
                taskId = task.id,
                weekIndex = week.weekIndex,
                xpGained = task.xp,
                completedAt = clock()
            )
        )

        // 一次性任务完成后自动归档（R3）
        if (task.repeatType == "ONCE") {
            taskDao.archive(taskId)
        }

        val totalXp = week.currentXp + task.xp
        val settle = GameRules.settleOverflow(totalXp, week.cap)

        if (settle.weeksCompleted > 0) {
            // 满级：封存本周（进度记为 cap），溢出经验结转到新一周
            weeklyDao.update(week.copy(currentXp = week.cap, isCurrent = false))
            insertWeek(weekIndex = week.weekIndex + 1, carriedXp = settle.carriedXp, previous = week)
            prefs?.setPendingCelebration(week.weekIndex)
        } else {
            weeklyDao.update(week.copy(currentXp = totalXp))
        }
    }

    // ── 重置经验（R6） ────────────────────────────────

    /** 本周经验清零；UI 必须二次确认后再调用。 */
    suspend fun resetWeeklyXp(): Unit = tx.run {
        val week = weeklyDao.getCurrent() ?: return@run
        weeklyDao.update(week.copy(currentXp = 0))
    }

    // ── 内部 ─────────────────────────────────────────

    private suspend fun insertWeek(
        weekIndex: Int,
        carriedXp: Int,
        previous: WeeklyProgressEntity?
    ): WeeklyProgressEntity {
        val (start, end) = weekDates(previous)
        val entity = WeeklyProgressEntity(
            weekIndex = weekIndex,
            currentXp = carriedXp,
            cap = GameRules.WEEK_XP_CAP,
            startDate = start.toString(),
            endDate = end.toString(),
            isCurrent = true
        )
        val id = weeklyDao.insert(entity)
        return entity.copy(id = id)
    }

    /** 首周取当前自然周（周一~周日）；溢出产生的新周顺延上一周的日期 +7 天。 */
    private fun weekDates(previous: WeeklyProgressEntity?): Pair<LocalDate, LocalDate> {
        if (previous != null) {
            val start = LocalDate.parse(previous.startDate).plusWeeks(1)
            return start to start.plusDays(6)
        }
        val today = Instant.ofEpochMilli(clock()).atZone(zone).toLocalDate()
        val monday = today.with(DayOfWeek.MONDAY)
        return monday to monday.plusDays(6)
    }

    private fun todayLocalDate(): LocalDate =
        Instant.ofEpochMilli(clock()).atZone(zone).toLocalDate()

    /** 动态日边界流：每天午夜 00:00 自动发射新时间戳，触发 DAO 重新查询 */
    private fun dayBoundaryFlow(): Flow<Long> = flow {
        while (true) {
            val now = clock()
            val zoned = Instant.ofEpochMilli(now).atZone(zone)
            val todayStart = zoned.toLocalDate().atStartOfDay(zone)
            val nextDayStart = todayStart.plusDays(1)
            val millisToNextDay = nextDayStart.toInstant().toEpochMilli() - now

            emit(todayStart.toInstant().toEpochMilli())

            if (millisToNextDay > 0) {
                delay(millisToNextDay)
            } else {
                delay(1_000)
            }
        }
    }

    /** 动态周边界流：每周一 00:00 自动发射新时间戳，触发 DAO 重新查询 */
    private fun weekBoundaryFlow(): Flow<Long> = flow {
        while (true) {
            val now = clock()
            val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
            val monday = today.with(DayOfWeek.MONDAY)
            val nextMonday = monday.plusWeeks(1)
            val mondayStart = monday.atStartOfDay(zone)
            val nextMondayStart = nextMonday.atStartOfDay(zone)
            val millisToNextMonday = nextMondayStart.toInstant().toEpochMilli() - now

            emit(mondayStart.toInstant().toEpochMilli())

            if (millisToNextMonday > 0) {
                delay(millisToNextMonday)
            } else {
                delay(1_000)
            }
        }
    }
}