package com.weeklyquest.app.domain

/**
 * 全局数值规则（对应 AGENTS.md §5.1）。
 * 纯 Kotlin 实现，无任何 Android 依赖，保证 JVM 单元测试可直接运行。
 *
 * 所有经验/金币相关的魔法数字只允许出现在这里。
 */
object GameRules {

    /** 每周经验上限。经验达到上限 = 本周可以休息。 */
    const val WEEK_XP_CAP = 1000

    /** 单个任务经验奖励允许范围（滑条 0~100，自定义按钮可超限） */
    val TASK_XP_RANGE = 0..100

    /** 经验条五档特效（对应设计稿「经验条五档特效规范」） */
    enum class XpTier { CALM, SPARK, FLOW, BLAZE, FULL }

    /**
     * 按当前经验计算特效档位。
     * 0–24% CALM | 25–49% SPARK | 50–74% FLOW | 75–99% BLAZE | ≥100% FULL
     */
    fun tierOf(xp: Int, cap: Int = WEEK_XP_CAP): XpTier {
        require(cap > 0) { "cap 必须为正数" }
        val safeXp = xp.coerceAtLeast(0)
        val percent = safeXp * 100 / cap
        return when {
            percent >= 100 -> XpTier.FULL
            percent >= 75 -> XpTier.BLAZE
            percent >= 50 -> XpTier.FLOW
            percent >= 25 -> XpTier.SPARK
            else -> XpTier.CALM
        }
    }

    /**
     * 溢出结算（需求 R5）：
     * 经验达到/超过上限时自动重置，溢出经验结转到下周。
     *
     * @param totalXp 加完本次奖励后的本周总经验（未结算）
     * @return [OverflowResult.weeksCompleted] 连续满级的周数（通常 0 或 1），
     *         [OverflowResult.carriedXp] 结转到新一周的经验
     *
     * 例：本周 95 XP + 任务 20 XP = 115 → weeksCompleted=1, carriedXp=15
     */
    fun settleOverflow(totalXp: Int, cap: Int = WEEK_XP_CAP): OverflowResult {
        require(cap > 0) { "cap 必须为正数" }
        require(totalXp >= 0) { "经验不能为负" }
        return OverflowResult(
            weeksCompleted = totalXp / cap,
            carriedXp = totalXp % cap
        )
    }

    /** 新建任务经验校验（需求 R4）：经验必须在合法范围内。 */
    fun validateTaskRewards(xp: Int): Boolean =
        xp >= 0
}

/** 溢出结算结果，见 [GameRules.settleOverflow]。 */
data class OverflowResult(
    val weeksCompleted: Int,
    val carriedXp: Int
)
