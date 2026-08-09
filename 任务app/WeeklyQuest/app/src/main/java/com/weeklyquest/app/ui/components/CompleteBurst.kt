package com.weeklyquest.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.weeklyquest.app.ui.theme.CyanAccent
import com.weeklyquest.app.ui.theme.GoldPale
import com.weeklyquest.app.ui.theme.GoldPrimary
import com.weeklyquest.app.ui.theme.IceBlue
import com.weeklyquest.app.ui.theme.VioletLight
import com.weeklyquest.app.ui.theme.VioletPrimary
import kotlin.math.cos
import kotlin.math.sin

/**
 * 完成任务炫酷特效（全屏覆盖层，约 1.2s 后自动消失）。
 *
 * 三层效果叠加：
 * 1. 中心光波扩散（2~3 圈同心环从点击位置爆开）
 * 2. 星火粒子径向飞散（18 颗带渐变色的粒子向外飞溅 + 重力下坠）
 * 3. 闪光放大圈（中心白色光斑快速膨胀淡出）
 *
 * 由 [trigger] 变化驱动；trigger 每次变化都会重新播放。
 */
@Composable
fun CompleteBurst(
    trigger: Long,
    originX: Float,
    originY: Float,
    modifier: Modifier = Modifier
) {
    if (trigger == 0L) return

    val progress = remember { Animatable(0f) }

    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 1200, easing = LinearEasing))
    }

    val particles = remember {
        val rnd = kotlin.random.Random
        val palette = listOf(VioletPrimary, CyanAccent, GoldPrimary, IceBlue, VioletLight, GoldPale)
        List(18) {
            BurstParticle(
                angle = (it * 20f + rnd.nextFloat() * 15f) * (Math.PI / 180f).toFloat(),
                speed = 0.6f + rnd.nextFloat() * 0.5f,
                size = 6f + rnd.nextFloat() * 8f,
                color = palette[it % palette.size],
                gravity = 0.15f + rnd.nextFloat() * 0.1f,
                spin = (rnd.nextFloat() - 0.5f) * 6f
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (progress.value >= 1f) return@Canvas
        val t = progress.value
        val ox = originX * size.width
        val oy = originY * size.height
        val maxR = size.minDimension * 0.6f

        // ── 光波扩散（3 圈错开发射） ──────────────
        for (ring in 0..2) {
            val ringT = (t - ring * 0.08f).coerceIn(0f, 1f)
            if (ringT <= 0f) continue
            val r = maxR * ringT
            val alpha = (1f - ringT) * 0.5f
            if (alpha > 0f && r > 0f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            VioletPrimary.copy(alpha = alpha * 0.8f),
                            CyanAccent.copy(alpha = alpha * 0.4f),
                            Color.Transparent
                        ),
                        center = Offset(ox, oy),
                        radius = r
                    ),
                    center = Offset(ox, oy),
                    radius = r
                )
            }
        }

        // ── 中心闪光（快速膨胀淡出） ──────────────
        val flashT = (t * 2f).coerceIn(0f, 1f)
        val flashR = maxR * 0.35f * flashT
        val flashAlpha = (1f - flashT) * 0.6f
        if (flashAlpha > 0f && flashR > 0f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = flashAlpha),
                        GoldPale.copy(alpha = flashAlpha * 0.5f),
                        Color.Transparent
                    ),
                    center = Offset(ox, oy),
                    radius = flashR
                ),
                center = Offset(ox, oy),
                radius = flashR
            )
        }

        // ── 星火粒子径向飞散 ──────────────────────
        particles.forEach { p ->
            val dist = maxR * p.speed * t
            val fallY = p.gravity * maxR * t * t
            val px = ox + cos(p.angle) * dist
            val py = oy + sin(p.angle) * dist + fallY
            val pAlpha = (1f - t * 0.8f).coerceIn(0f, 1f)
            val pSize = p.size * (1f - t * 0.3f)

            if (pAlpha > 0f && pSize > 0f) {
                rotate(degrees = p.spin * t * 360f, pivot = Offset(px, py)) {
                    // 四角星形粒子
                    drawStar(
                        center = Offset(px, py),
                        r = pSize,
                        color = p.color.copy(alpha = pAlpha)
                    )
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStar(
    center: Offset,
    r: Float,
    color: Color
) {
    val path = androidx.compose.ui.graphics.Path()
    val spikes = 4
    for (i in 0 until spikes * 2) {
        val angle = (i * Math.PI / spikes).toFloat() - Math.PI.toFloat() / 2
        val radius = if (i % 2 == 0) r else r * 0.4f
        val x = center.x + cos(angle) * radius
        val y = center.y + sin(angle) * radius
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}

private data class BurstParticle(
    val angle: Float,
    val speed: Float,
    val size: Float,
    val color: Color,
    val gravity: Float,
    val spin: Float
)
