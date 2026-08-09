package com.weeklyquest.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

/**
 * 应用永远使用深色主题（设计稿为暗色极光风，不做浅色适配）。
 */
private val WeeklyColorScheme = darkColorScheme(
    primary = VioletPrimary,
    onPrimary = TextPrimary,
    secondary = CyanAccent,
    onSecondary = TextPrimary,
    tertiary = GoldPrimary,
    onTertiary = BgDeep,
    background = BgDeep,
    onBackground = TextPrimary,
    surface = BgPanel,
    onSurface = TextPrimary,
    surfaceVariant = GlassFill,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder
)

@Composable
fun WeeklyQuestTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WeeklyColorScheme,
        typography = WeeklyTypography,
        content = content
    )
}
