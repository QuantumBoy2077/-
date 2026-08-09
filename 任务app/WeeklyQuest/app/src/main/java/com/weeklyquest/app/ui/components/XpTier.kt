package com.weeklyquest.app.ui.components

import androidx.compose.ui.graphics.Color
import com.weeklyquest.app.domain.GameRules
import com.weeklyquest.app.ui.theme.CyanAccent
import com.weeklyquest.app.ui.theme.FullGradient
import com.weeklyquest.app.ui.theme.GoldPrimary
import com.weeklyquest.app.ui.theme.HotGradient
import com.weeklyquest.app.ui.theme.VioletPrimary
import com.weeklyquest.app.ui.theme.XpGradient

/**
 * 经验条五档视觉规格（对应设计稿「经验条五档特效规范」面板）：
 *
 * | 档位 | 区间 | 渐变 | 辉光 | 流光 | 粒子 |
 * |------|------|------|------|------|------|
 * | CALM 平静 | 0–24% | 85% 透明度 | 无 | 无 | 无 |
 * | SPARK 微光 | 25–49% | 标准 | 呼吸 0.35 | 无 | 无 |
 * | FLOW 流光 | 50–74% | 标准 | 呼吸 0.50 | ✔ | 无 |
 * | BLAZE 炽烈 | 75–99% | 冰蓝尾焰 | 强呼吸 0.65 + 白脉冲 | ✔ 双流光 | ✔ 4粒子 |
 * | FULL 全满 | 100% | 金色庆典 | 金色 0.60 + 白脉冲 | ✔ 双流光 | ✔ 7粒子 |
 */
data class XpTierStyle(
    val tier: GameRules.XpTier,
    val label: String,
    val gradient: List<Color>,
    val glowColor: Color,
    val glowAlpha: Float,
    val glowBreathes: Boolean,
    val shimmer: Boolean,
    val particles: Boolean,
    val gradientOpacity: Float
)

fun tierStyleOf(tier: GameRules.XpTier): XpTierStyle = when (tier) {
    GameRules.XpTier.CALM -> XpTierStyle(
        tier = tier,
        label = "CALM · 平静",
        gradient = XpGradient,
        glowColor = VioletPrimary,
        glowAlpha = 0f,
        glowBreathes = false,
        shimmer = false,
        particles = false,
        gradientOpacity = 0.85f
    )
    GameRules.XpTier.SPARK -> XpTierStyle(
        tier = tier,
        label = "SPARK · 微光",
        gradient = XpGradient,
        glowColor = VioletPrimary,
        glowAlpha = 0.35f,
        glowBreathes = true,
        shimmer = false,
        particles = false,
        gradientOpacity = 1f
    )
    GameRules.XpTier.FLOW -> XpTierStyle(
        tier = tier,
        label = "FLOW · 流光",
        gradient = XpGradient,
        glowColor = VioletPrimary,
        glowAlpha = 0.50f,
        glowBreathes = true,
        shimmer = true,
        particles = false,
        gradientOpacity = 1f
    )
    GameRules.XpTier.BLAZE -> XpTierStyle(
        tier = tier,
        label = "BLAZE · 炽烈",
        gradient = HotGradient,
        glowColor = CyanAccent,
        glowAlpha = 0.65f,
        glowBreathes = true,
        shimmer = true,
        particles = true,
        gradientOpacity = 1f
    )
    GameRules.XpTier.FULL -> XpTierStyle(
        tier = tier,
        label = "FULL · 全满",
        gradient = FullGradient,
        glowColor = GoldPrimary,
        glowAlpha = 0.60f,
        glowBreathes = true,
        shimmer = true,
        particles = true,
        gradientOpacity = 1f
    )
}