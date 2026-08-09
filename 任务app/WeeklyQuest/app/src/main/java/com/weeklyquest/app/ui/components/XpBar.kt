package com.weeklyquest.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.weeklyquest.app.domain.GameRules
import com.weeklyquest.app.ui.theme.GlassBorder
import com.weeklyquest.app.ui.theme.TextPrimary
import com.weeklyquest.app.ui.theme.TrackFill
import kotlin.math.roundToInt

/**
 * 游戏化经验条（需求 R1 + R7，特效强化版）。
 *
 * - 进度变化：900ms 缓动动画
 * - 特效随档位自动切换：呼吸辉光 / 流光扫过 / 星火粒子 / 全满金色庆典
 * - 全部用 Canvas 绘制，不依赖 Modifier.blur，兼容 minSdk 26
 */
@Composable
fun XpBar(
    currentXp: Int,
    cap: Int,
    modifier: Modifier = Modifier,
    height: Dp = 46.dp
) {
    val style = tierStyleOf(GameRules.tierOf(currentXp, cap))
    val target = if (cap > 0) (currentXp.toFloat() / cap).coerceIn(0f, 1f) else 0f

    val progress by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "xpProgress"
    )

    val fx = rememberInfiniteTransition(label = "xpFx")
    val breath by fx.animateFloat(
        initialValue = 0.55f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breath"
    )
    val shimmerT by fx.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmer"
    )
    val twinkle by fx.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Reverse),
        label = "twinkle"
    )

    // 额外辉光脉冲（用于 BLAZE/FULL 档位）
    val pulse by fx.animateFloat(
        initialValue = 0.7f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(TrackFill)
            .border(1.dp, GlassBorder, RoundedCornerShape(height / 2))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp)
        ) {
            val w = size.width * progress
            if (w < 1f) return@Canvas
            val corner = CornerRadius(size.height / 2)
            val breathAlpha = if (style.glowBreathes) breath else 1f

            // ── 外层辉光环（强辉光效果） ──────────────
            if (style.glowAlpha > 0f) {
                // 主辉光
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            style.glowColor.copy(alpha = style.glowAlpha * breathAlpha * 1.2f),
                            style.glowColor.copy(alpha = style.glowAlpha * breathAlpha * 0.3f),
                            Color.Transparent
                        ),
                        center = Offset(w, size.height / 2),
                        radius = size.height * 2.2f
                    ),
                    center = Offset(w, size.height / 2),
                    radius = size.height * 2.2f
                )
                // 二次辉光（BLAZE/FULL 增强）
                if (style.tier >= GameRules.XpTier.BLAZE) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.15f * pulse),
                                Color.Transparent
                            ),
                            center = Offset(w, size.height / 2),
                            radius = size.height * 1.5f
                        ),
                        center = Offset(w, size.height / 2),
                        radius = size.height * 1.5f
                    )
                }
            }

            // ── 填充主体 ─────────────────────────────
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = style.gradient.map { it.copy(alpha = style.gradientOpacity) },
                    startX = 0f,
                    endX = size.width
                ),
                topLeft = Offset.Zero,
                size = Size(w, size.height),
                cornerRadius = corner
            )

            // ── 流光扫过（FLOW 及以上） ──────────────
            if (style.shimmer && w > size.height) {
                clipRect(0f, 0f, w, size.height) {
                    val band = size.height * 1.4f
                    val cx = -band + (w + band * 2f) * shimmerT
                    // 主流光
                    rotate(degrees = 20f, pivot = Offset(cx, size.height / 2)) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.55f),
                                    Color.Transparent
                                ),
                                startX = cx - band / 2,
                                endX = cx + band / 2
                            ),
                            topLeft = Offset(cx - band / 2, -size.height),
                            size = Size(band, size.height * 3f)
                        )
                    }
                    // 次流光（BLAZE/FULL 双流光）
                    if (style.tier >= GameRules.XpTier.BLAZE) {
                        val cx2 = cx - band * 0.6f
                        rotate(degrees = -15f, pivot = Offset(cx2, size.height / 2)) {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        style.glowColor.copy(alpha = 0.3f),
                                        Color.Transparent
                                    ),
                                    startX = cx2 - band / 3,
                                    endX = cx2 + band / 3
                                ),
                                topLeft = Offset(cx2 - band / 3, -size.height),
                                size = Size(band / 2, size.height * 3f)
                            )
                        }
                    }
                }
            }

            // ── 星火粒子（BLAZE 及以上） ─────────────
            if (style.particles && w > size.height * 2) {
                // 主星火（靠近前沿）
                drawSparkle(
                    center = Offset(w - size.height * 0.9f, size.height * 0.25f),
                    r = size.height * 0.18f,
                    color = Color(0xFFD9F0FF).copy(alpha = 0.4f + 0.6f * twinkle)
                )
                drawSparkle(
                    center = Offset(w - size.height * 0.4f, size.height * 0.72f),
                    r = size.height * 0.14f,
                    color = Color(0xFFB9A8FF).copy(alpha = 0.4f + 0.6f * (1f - twinkle))
                )
                // 散落小粒子
                drawSparkle(
                    center = Offset(w - size.height * 1.8f, size.height * 0.35f),
                    r = size.height * 0.08f,
                    color = Color(0xFFD9F0FF).copy(alpha = 0.25f + 0.3f * twinkle)
                )
                drawSparkle(
                    center = Offset(w - size.height * 2.5f, size.height * 0.65f),
                    r = size.height * 0.06f,
                    color = Color(0xFFB9A8FF).copy(alpha = 0.2f + 0.3f * (1f - twinkle))
                )

                // FULL 档额外金色粒子
                if (style.tier == GameRules.XpTier.FULL) {
                    drawSparkle(
                        center = Offset(w - size.height * 1.6f, size.height * 0.5f),
                        r = size.height * 0.16f,
                        color = Color(0xFFFFE9A8).copy(alpha = 0.4f + 0.6f * twinkle)
                    )
                    drawSparkle(
                        center = Offset(w - size.height * 2.2f, size.height * 0.2f),
                        r = size.height * 0.1f,
                        color = Color(0xFFFFC94D).copy(alpha = 0.3f + 0.4f * twinkle)
                    )
                    drawSparkle(
                        center = Offset(w - size.height * 0.7f, size.height * 0.8f),
                        r = size.height * 0.09f,
                        color = Color(0xFFFFE9A8).copy(alpha = 0.3f + 0.4f * (1f - twinkle))
                    )
                }
            }
        }

        Text(
            text = "${(progress * 100).roundToInt()}%",
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

/** 四角星（星火粒子形状） */
private fun DrawScope.drawSparkle(center: Offset, r: Float, color: Color) {
    val p = Path()
    p.moveTo(center.x, center.y - r)
    p.quadraticBezierTo(center.x, center.y, center.x + r, center.y)
    p.quadraticBezierTo(center.x, center.y, center.x, center.y + r)
    p.quadraticBezierTo(center.x, center.y, center.x - r, center.y)
    p.quadraticBezierTo(center.x, center.y, center.x, center.y - r)
    p.close()
    drawPath(path = p, color = color)
}