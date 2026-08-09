package com.weeklyquest.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * 设计稿色彩 token（Ardot《每周任务App-游戏化设计稿》）。
 * 改色只改这里，禁止在组件中硬编码色值。
 */

// ── 画布 ─────────────────────────────────────────────
val BgDeep = Color(0xFF030014)          // 主画布 深紫黑
val BgPanel = Color(0xFF0A0618)         // 规范面板底色

// ── 经验 / 极光 ──────────────────────────────────────
val VioletPrimary = Color(0xFF9381FF)   // 经验紫
val VioletLight = Color(0xFFB9A8FF)     // 浅紫（标签、粒子）
val CyanAccent = Color(0xFF2EA7FF)      // 能量青
val IceBlue = Color(0xFFB1E2FF)         // 冰青（高光）
val KickerViolet = Color(0xFF8F7FE0)    // 眉题紫

/** 经验条渐变（左→右） */
val XpGradient = listOf(VioletPrimary, CyanAccent)

/** 满级庆祝渐变（左→右，尾端转金） */
val XpFullGradient = listOf(VioletPrimary, CyanAccent, Color(0xFFFFBF59))

// ── 金币 ─────────────────────────────────────────────
val GoldPrimary = Color(0xFFFFC94D)     // 金币金
val GoldPale = Color(0xFFFFE9A8)        // 高光金
val GoldDeep = Color(0xFFE08E12)        // 深金
val GoldLabel = Color(0xFFC7A25E)       // 金币标签

// ── 文字 ─────────────────────────────────────────────
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFF9BA3C7)
val TextMuted = Color(0xFF767DA3)
val TextFaint = Color(0xFF565C7A)
val TextDone = Color(0xFF6E7494)        // 已完成任务标题

// ── 玻璃拟态 ─────────────────────────────────────────
val GlassFill = Color(0x0DFFFFFF)       // 卡片填充 white 5%
val GlassFillSubtle = Color(0x08FFFFFF) // 完成态卡片 white 3%
val GlassBorder = Color(0x29FFFFFF)     // 卡片描边 white 16%
val GlassBorderSubtle = Color(0x14FFFFFF)
val TrackFill = Color(0x0FFFFFFF)       // 经验条轨道 white 6%

// ── 功能色（Alpha 叠加用） ────────────────────────────
val VioletTint = Color(0x249381FF)      // 紫底 14%
val GoldTint = Color(0x1FFFC94D)        // 金底 12%

// ── 从设计稿衍生的颜色别名 ────────────────────────────

/** 已完成任务标题颜色 = TextDone */
val TextCompleted = TextDone

/** 炽烈档渐变（冰蓝尾焰） */
val HotGradient = listOf(VioletPrimary, IceBlue, CyanAccent)

/** 满级档渐变（金色庆典） */
val FullGradient = XpFullGradient

/** 错误/警告红 */
val ErrorRed = Color(0xFFFF6B6B)
