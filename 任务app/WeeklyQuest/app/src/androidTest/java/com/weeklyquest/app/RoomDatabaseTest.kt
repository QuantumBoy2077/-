package com.weeklyquest.app

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.weeklyquest.app.data.local.AppDatabase
import com.weeklyquest.app.data.local.CoinTransactionEntity
import com.weeklyquest.app.data.local.WeeklyProgressEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Room 内存库冒烟测试（P6 验收用，需真机/模拟器运行）：
 * 验证实体、DAO 与 SQL 在真实 SQLite 上工作正常。
 */
@RunWith(AndroidJUnit4::class)
class RoomDatabaseTest {

    private lateinit var db: AppDatabase

    @Before
    fun createDb() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun weeklyProgress_insertReadUpdate() = runBlocking {
        val dao = db.weeklyProgressDao()

        val id = dao.insert(
            WeeklyProgressEntity(
                weekIndex = 1,
                currentXp = 0,
                cap = 100,
                startDate = "2026-08-03",
                endDate = "2026-08-09"
            )
        )
        assertNotNull(dao.getCurrent())
        assertEquals(1, dao.getCurrent()!!.weekIndex)

        dao.update(dao.getCurrent()!!.copy(currentXp = 68))
        assertEquals(68, dao.getCurrent()!!.currentXp)

        // 封存后不再有当前周
        dao.update(dao.getCurrent()!!.copy(currentXp = 100, isCurrent = false))
        assertEquals(null, dao.getCurrent())
        assertEquals(id > 0, true)
    }

    @Test
    fun coinLedger_balanceIsSumOfDeltas() = runBlocking {
        val dao = db.coinDao()

        dao.insert(CoinTransactionEntity(delta = 15, reason = "晨跑", createdAt = 1L))
        dao.insert(CoinTransactionEntity(delta = 10, reason = "读书", createdAt = 2L))
        dao.insert(CoinTransactionEntity(delta = -8, reason = "奶茶", createdAt = 3L))

        assertEquals(17, dao.getBalance())
    }
}
