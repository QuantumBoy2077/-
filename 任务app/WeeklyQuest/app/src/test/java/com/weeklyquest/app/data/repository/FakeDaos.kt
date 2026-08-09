package com.weeklyquest.app.data.repository

import com.weeklyquest.app.data.local.CompletionDao
import com.weeklyquest.app.data.local.CompletionEntity
import com.weeklyquest.app.data.local.TaskDao
import com.weeklyquest.app.data.local.TaskEntity
import com.weeklyquest.app.data.local.WeeklyProgressDao
import com.weeklyquest.app.data.local.WeeklyProgressEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * 内存伪 DAO：让 [GameRepository] 的全部业务规则可在纯 JVM 单测下运行。
 * 行为尽量贴近真实 SQL 语义（过滤归档、排序、当前周唯一）。
 */

class FakeTaskDao : TaskDao {
    private val items = mutableListOf<TaskEntity>()
    private val flow = MutableStateFlow<List<TaskEntity>>(emptyList())
    private var nextId = 1L

    override fun observeActive(): Flow<List<TaskEntity>> = flow

    override suspend fun getById(taskId: Long): TaskEntity? =
        items.firstOrNull { it.id == taskId }

    override suspend fun insert(task: TaskEntity): Long {
        val id = if (task.id == 0L) nextId++ else task.id
        items += task.copy(id = id)
        publish()
        return id
    }

    override suspend fun update(task: TaskEntity) {
        val i = items.indexOfFirst { it.id == task.id }
        if (i >= 0) items[i] = task
        publish()
    }

    override suspend fun archive(taskId: Long) {
        val i = items.indexOfFirst { it.id == taskId }
        if (i >= 0) items[i] = items[i].copy(isArchived = true)
        publish()
    }

    override suspend fun activeCount(): Int = items.count { !it.isArchived }

    private fun publish() {
        flow.value = items
            .filter { !it.isArchived }
            .sortedWith(compareBy({ it.sortOrder }, { it.id }))
    }
}

class FakeWeeklyProgressDao : WeeklyProgressDao {
    private val weeks = mutableListOf<WeeklyProgressEntity>()
    private val currentFlow = MutableStateFlow<WeeklyProgressEntity?>(null)
    private val fullWeeksFlow = MutableStateFlow(0)
    private var nextId = 1L

    override fun observeCurrent(): Flow<WeeklyProgressEntity?> = currentFlow

    override suspend fun getCurrent(): WeeklyProgressEntity? =
        weeks.firstOrNull { it.isCurrent }

    override suspend fun insert(week: WeeklyProgressEntity): Long {
        val id = if (week.id == 0L) nextId++ else week.id
        weeks += week.copy(id = id)
        publish()
        return id
    }

    override suspend fun update(week: WeeklyProgressEntity) {
        val i = weeks.indexOfFirst { it.id == week.id }
        if (i >= 0) weeks[i] = week
        publish()
    }

    override fun observeFullWeeksCount(): Flow<Int> = fullWeeksFlow

    fun allWeeks(): List<WeeklyProgressEntity> = weeks.toList()

    private fun publish() {
        currentFlow.value = weeks.firstOrNull { it.isCurrent }
        fullWeeksFlow.value = weeks.count { !it.isCurrent && it.currentXp >= it.cap }
    }
}

class FakeCompletionDao : CompletionDao {
    private val items = mutableListOf<CompletionEntity>()
    private val flow = MutableStateFlow<List<CompletionEntity>>(emptyList())
    private var nextId = 1L

    override suspend fun insert(completion: CompletionEntity): Long {
        val id = if (completion.id == 0L) nextId++ else completion.id
        items += completion.copy(id = id)
        publish()
        return id
    }

    override fun observeWeekCompletions(weekIndex: Int): Flow<List<CompletionEntity>> = flow

    override fun observeSince(sinceMillis: Long): Flow<List<CompletionEntity>> = flow

    fun all(): List<CompletionEntity> = items.toList()

    private fun publish() {
        flow.value = items.sortedByDescending { it.id }
    }
}