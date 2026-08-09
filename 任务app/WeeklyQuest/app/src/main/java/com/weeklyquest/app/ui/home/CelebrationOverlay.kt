package com.weeklyquest.app.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.weeklyquest.app.ui.theme.BgPanel
import com.weeklyquest.app.ui.theme.CyanAccent
import com.weeklyquest.app.ui.theme.GoldPale
import com.weeklyquest.app.ui.theme.GoldPrimary
import com.weeklyquest.app.ui.theme.IceBlue
import com.weeklyquest.app.ui.theme.TextPrimary
import com.weeklyquest.app.ui.theme.TextSecondary
import com.weeklyquest.app.ui.theme.VioletLight
import com.weeklyquest.app.ui.theme.VioletPrimary
import kotlinx.coroutines.launch
import kotlin.math.sin

/**
 * 满级庆祝（P5 完整版，需求 R5：满级自动进入下周）。
 * 全屏彩带雨 + 卡片弹性入场；由 Prefs.pendingCelebrationWeek 驱动，展示一次。
 */
@Composable
fun CelebrationOverlay(
    completedWeekIndex: Int,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            ConfettiRain(modifier = Modifier.fillMaxSize())

            // 卡片弹性入场
            val scale = remember { Animatable(0.7f) }
            val alpha = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                launch { alpha.animateTo(1f, tween(250)) }
                scale.animateTo(
                    1f,
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
            }

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = BgPanel,
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f)),
                modifier = Modifier
                    .padding(32.dp)
                    .graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                        this.alpha = alpha.value
                    }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = GoldPrimary,
                        modifier = Modifier.size(64.dp)
                    )

                    Text(
                        text = "本周满级！",
                        style = MaterialTheme.typography.displaySmall,
                        color = TextPrimary
                    )

                    Text(
                        text = "第 $completedWeekIndex 周经验已满，溢出经验已结转到新一周。\n这周可以好好休息啦。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = BgPanel
                        )
                    ) {
                        Text("开启第 ${completedWeekIndex + 1} 周")
                    }
                }
            }
        }
    }
}

/** 全屏彩带雨：紫/青/金/冰蓝纸屑旋转下落，约 2.8s 一波 */
@Composable
private fun ConfettiRain(
    modifier: Modifier = Modifier,
    durationMillis: Int = 2800
) {
    val pieces = remember {
        val rnd = kotlin.random.Random
        val palette = listOf(VioletPrimary, CyanAccent, GoldPrimary, IceBlue, VioletLight, GoldPale)
        List(70) {
            ConfettiPiece(
                x = rnd.nextFloat(),
                startOffset = rnd.nextFloat(),
                speed = 0.7f + rnd.nextFloat() * 0.6f,
                size = 8f + rnd.nextFloat() * 10f,
                color = palette[rnd.nextInt(palette.size)],
                spin = (rnd.nextFloat() - 0.5f) * 4f,
                wobbleAmp = 20f + rnd.nextFloat() * 40f,
                wobbleFreq = 1f + rnd.nextFloat() * 2f,
                isCircle = rnd.nextBoolean()
            )
        }
    }
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        t.animateTo(1f, tween(durationMillis = durationMillis, easing = LinearEasing))
    }

    Canvas(modifier = modifier) {
        if (t.value >= 1f) return@Canvas
        pieces.forEach { p ->
            val fall = t.value * p.speed + p.startOffset
            val y = fall * size.height * 1.2f - size.height * 0.2f
            if (y in -50f..size.height + 50f) {
                val x = p.x * size.width +
                    sin(fall * p.wobbleFreq * 2 * Math.PI).toFloat() * p.wobbleAmp
                val pieceAlpha = (1f - (fall - 0.7f).coerceIn(0f, 0.3f) / 0.3f).coerceIn(0f, 1f)
                rotate(degrees = p.spin * t.value * 360f, pivot = Offset(x, y)) {
                    if (p.isCircle) {
                        drawCircle(
                            color = p.color.copy(alpha = pieceAlpha),
                            radius = p.size / 2,
                            center = Offset(x, y)
                        )
                    } else {
                        drawRect(
                            color = p.color.copy(alpha = pieceAlpha),
                            topLeft = Offset(x - p.size / 2, y - p.size * 0.3f),
                            size = Size(p.size, p.size * 0.6f)
                        )
                    }
                }
            }
        }
    }
}

private data class ConfettiPiece(
    val x: Float,
    val startOffset: Float,
    val speed: Float,
    val size: Float,
    val color: Color,
    val spin: Float,
    val wobbleAmp: Float,
    val wobbleFreq: Float,
    val isCircle: Boolean
)
