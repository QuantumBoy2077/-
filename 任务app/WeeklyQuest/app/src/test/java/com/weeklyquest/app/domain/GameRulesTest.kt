package com.weeklyquest.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class GameRulesTest {

    // ── 特效档位（R7） ────────────────────────────────

    @Test
    fun `tierOf boundaries across five tiers`() {
        assertEquals(GameRules.XpTier.CALM, GameRules.tierOf(0))
        assertEquals(GameRules.XpTier.CALM, GameRules.tierOf(249))
        assertEquals(GameRules.XpTier.SPARK, GameRules.tierOf(250))
        assertEquals(GameRules.XpTier.SPARK, GameRules.tierOf(499))
        assertEquals(GameRules.XpTier.FLOW, GameRules.tierOf(500))
        assertEquals(GameRules.XpTier.FLOW, GameRules.tierOf(749))
        assertEquals(GameRules.XpTier.BLAZE, GameRules.tierOf(750))
        assertEquals(GameRules.XpTier.BLAZE, GameRules.tierOf(999))
        assertEquals(GameRules.XpTier.FULL, GameRules.tierOf(1000))
        assertEquals(GameRules.XpTier.FULL, GameRules.tierOf(1500))
    }

    @Test
    fun `tierOf clamps negative xp to CALM`() {
        assertEquals(GameRules.XpTier.CALM, GameRules.tierOf(-10))
    }

    // ── 溢出结算（R5） ────────────────────────────────

    @Test
    fun `settleOverflow keeps remainder below cap`() {
        // 本周 995 + 任务 20 = 1015 → 满 1 周，结转 15
        val r = GameRules.settleOverflow(1015)
        assertEquals(1, r.weeksCompleted)
        assertEquals(15, r.carriedXp)
    }

    @Test
    fun `settleOverflow exact cap carries zero`() {
        val r = GameRules.settleOverflow(1000)
        assertEquals(1, r.weeksCompleted)
        assertEquals(0, r.carriedXp)
    }

    @Test
    fun `settleOverflow no overflow stays in same week`() {
        val r = GameRules.settleOverflow(999)
        assertEquals(0, r.weeksCompleted)
        assertEquals(999, r.carriedXp)
    }

    @Test
    fun `settleOverflow supports multiple full weeks`() {
        val r = GameRules.settleOverflow(2600)
        assertEquals(2, r.weeksCompleted)
        assertEquals(600, r.carriedXp)
    }

    // ── 任务经验校验 ─────────────────────────────────

    @Test
    fun `validateTaskRewards`() {
        assertTrue(GameRules.validateTaskRewards(xp = 10))
        assertTrue(GameRules.validateTaskRewards(xp = 0))
        assertFalse(GameRules.validateTaskRewards(xp = -1))
    }
}