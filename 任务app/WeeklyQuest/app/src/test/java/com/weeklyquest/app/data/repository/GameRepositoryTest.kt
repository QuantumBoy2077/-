package com.weeklyquest.app.data.repository

import com.weeklyquest.app.domain.RepeatType
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

/**
 * GameRepository 业务规则验收（对应 AGENTS.md P1 验收清单）。
 * 伪 DAO + 固定时钟（2026-08-05 周三 10:00，Asia/Shanghai），纯 JVM 运行。
 * 已移除金币相关测试。
 */
class GameRepositoryTest {

    private val zone: ZoneId = ZoneId.of("Asia/Shanghai")
    private val fixedMillis: Long =
        LocalDateTime.of(2026, 8, 5, 10, 0).atZone(zone).toInstant().toEpochMilli()

    private lateinit var taskDao: FakeTaskDao
    private lateinit var weeklyDao: FakeWeeklyProgressDao
    private lateinit var completionDao: FakeCompletionDao
    private lateinit var repository: GameRepository

    @Before
    fun setup() {
        taskDao = FakeTaskDao()
        weeklyDao = FakeWeeklyProgressDao()
        completionDao = FakeCompletionDao()
        repository = GameRepository(
            taskDao = taskDao,
            weeklyDao = weeklyDao,
            completionDao = completionDao,
            tx = object : TransactionRunner {
                override suspend fun <T> run(block: suspend () -> T): T = block()
            },
            prefs = null,
            clock = { fixedMillis },
            zone = zone
        )
    }

    // ── 周初始化 ──────────────────────────────────────

    @Test
    fun `ensureCurrentWeek creates week 1 with calendar dates`() = runTest {
        val week = repository.ensureCurrentWeek()
        assertEquals(1, week.weekIndex)
        assertEquals(0, week.currentXp)
        assertEquals(1000, week.cap)
        assertEquals("2026-08-03", week.startDate) // 周一
        assertEquals("2026-08-09", week.endDate)   // 周日
        assertTrue(week.isCurrent)
    }

    @Test
    fun `ensureCurrentWeek is idempotent`() = runTest {
        val first = repository.ensureCurrentWeek()
        val second = repository.ensureCurrentWeek()
        assertEquals(first.id, second.id)
        assertEquals(1, weeklyDao.allWeeks().size)
    }

    @Test
    fun `ensureCurrentWeek rolls over when week has expired`() = runTest {
        // 固定时钟在 2026-08-05（周三），首周为 08-03 ~ 08-09
        val first = repository.ensureCurrentWeek()
        assertEquals("2026-08-03", first.startDate)
        assertEquals("2026-08-09", first.endDate)
        assertEquals(1, first.weekIndex)

        // 模拟时钟前进到 2026-08-10（下周一），此时旧周已过期
        val laterMillis = LocalDateTime.of(2026, 8, 10, 8, 0)
            .atZone(zone).toInstant().toEpochMilli()
        val repo2 = GameRepository(
            taskDao = taskDao, weeklyDao = weeklyDao,
            completionDao = completionDao,
            tx = FakeTx(), clock = { laterMillis }, zone = zone
        )
        val next = repo2.ensureCurrentWeek()

        // 新周应基于当前日期（2026-08-10 周一）
        assertEquals(2, next.weekIndex)
        assertEquals("2026-08-10", next.startDate)
        assertEquals("2026-08-16", next.endDate)
        assertEquals(0, next.currentXp)
        assertTrue(next.isCurrent)

        // 验证旧周不再 current
        val old = weeklyDao.allWeeks().first { it.weekIndex == 1 }
        assertFalse(old.isCurrent)
    }

    // ── 新建任务校验（R4） ─────────────────────────────

    @Test
    fun `addTask inserts valid task`() = runTest {
        val id = repository.addTask("晨跑 3 公里", "每日任务", xp = 20, RepeatType.DAILY)
        val saved = taskDao.getById(id)
        assertNotNull(saved)
        assertEquals(20, saved!!.xp)
    }

    @Test
    fun `addTask rejects illegal rewards`() = runTest {
        assertSuspendFails<IllegalArgumentException> {
            repository.addTask("负经验任务", xp = -1)
        }
    }

    // ── 完成任务（R3） ────────────────────────────────

    @Test
    fun `completeTask gains xp without overflow`() = runTest {
        repository.ensureCurrentWeek()
        val taskId = repository.addTask("读书 30 分钟", xp = 20)

        repository.completeTask(taskId)

        val week = weeklyDao.getCurrent()!!
        assertEquals(20, week.currentXp)
        assertEquals(1, week.weekIndex)
        assertEquals(1, completionDao.all().size)
        assertEquals(20, completionDao.all().first().xpGained)
    }

    // ── 溢出结转（R5） ────────────────────────────────

    @Test
    fun `completeTask overflow seals week and carries remainder`() = runTest {
        repository.ensureCurrentWeek()
        // 把本周经验推到 995
        val seeded = weeklyDao.getCurrent()!!
        weeklyDao.update(seeded.copy(currentXp = 995))

        val taskId = repository.addTask("写完周报", xp = 20)
        repository.completeTask(taskId)

        val weeks = weeklyDao.allWeeks()
        assertEquals(2, weeks.size)

        // 旧周封存：进度记满、不再当前
        val sealed = weeks.first { it.weekIndex == 1 }
        assertEquals(1000, sealed.currentXp)
        assertTrue(!sealed.isCurrent)

        // 新周：序号 +1，结转溢出 15，日期顺延一周
        val newWeek = weeks.first { it.weekIndex == 2 }
        assertEquals(15, newWeek.currentXp)
        assertTrue(newWeek.isCurrent)
        assertEquals("2026-08-10", newWeek.startDate)
        assertEquals("2026-08-16", newWeek.endDate)
    }

    @Test
    fun `completeTask archives one time task`() = runTest {
        repository.ensureCurrentWeek()
        val taskId = repository.addTask("一次性任务", xp = 10, repeatType = RepeatType.ONCE)

        repository.completeTask(taskId)

        // 一次性任务完成即归档，不再出现在活跃列表
        assertEquals(0, taskDao.activeCount())
        // 完成记录保留
        assertEquals(1, completionDao.all().size)
    }

    // ── 重置经验（R6） ────────────────────────────────

    @Test
    fun `resetWeeklyXp zeroes xp`() = runTest {
        repository.ensureCurrentWeek()
        val taskId = repository.addTask("背单词", xp = 30)
        repository.completeTask(taskId)

        repository.resetWeeklyXp()

        assertEquals(0, weeklyDao.getCurrent()!!.currentXp)
    }

    // ── 编辑与归档任务（P3） ──────────────────────────

    @Test
    fun `updateTask modifies fields and validates rewards`() = runTest {
        val id = repository.addTask("晨跑", xp = 10)

        repository.updateTask(id, "晨跑 5 公里", "升级版", xp = 25, repeatType = RepeatType.DAILY)

        val saved = taskDao.getById(id)!!
        assertEquals("晨跑 5 公里", saved.title)
        assertEquals("升级版", saved.subtitle)
        assertEquals(25, saved.xp)

        assertSuspendFails<IllegalArgumentException> {
            repository.updateTask(id, "非法", "", xp = -1, repeatType = RepeatType.DAILY)
        }
    }

    @Test
    fun `archiveTask hides task from active list but keeps history`() = runTest {
        repository.ensureCurrentWeek()
        val id = repository.addTask("背单词", xp = 10)
        repository.completeTask(id)

        repository.archiveTask(id)

        assertEquals(0, taskDao.activeCount())
        assertEquals(1, completionDao.all().size) // 完成记录保留
    }

    // ── 工具 ─────────────────────────────────────────

    private suspend inline fun <reified T : Throwable> assertSuspendFails(
        noinline block: suspend () -> Unit
    ) {
        try {
            block()
            fail("预期抛出 ${T::class.simpleName}，但没有抛出")
        } catch (e: Throwable) {
            if (e !is T) throw e
        }
    }
}

/** 事务伪装：直接透传 block */
private class FakeTx : TransactionRunner {
    override suspend fun <T> run(block: suspend () -> T): T = block()
}