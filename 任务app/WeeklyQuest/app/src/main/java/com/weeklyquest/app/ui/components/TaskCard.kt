package com.weeklyquest.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.weeklyquest.app.domain.Task
import com.weeklyquest.app.ui.theme.GlassBorder
import com.weeklyquest.app.ui.theme.GlassFill
import com.weeklyquest.app.ui.theme.TextCompleted
import com.weeklyquest.app.ui.theme.TextFaint
import com.weeklyquest.app.ui.theme.TextMuted
import com.weeklyquest.app.ui.theme.TextPrimary
import com.weeklyquest.app.ui.theme.TextSecondary
import com.weeklyquest.app.ui.theme.VioletLight
import com.weeklyquest.app.ui.theme.VioletPrimary
import com.weeklyquest.app.ui.theme.VioletTint
import com.weeklyquest.app.ui.theme.XpGradient

/**
 * 任务卡（需求 R4）：勾选框 + 任务信息 + 奖励标签。
 * 点击卡片 = 完成任务（获得经验）；今日已完成 → 置灰打勾、不可重复点击。
 */
@Composable
fun TaskCard(
    task: Task,
    completedToday: Boolean,
    onComplete: (Float, Float) -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    var cardX = 0f
    var cardY = 0f
    var cardW = 0
    var cardH = 0

    Row(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                val pos = coords.positionInWindow()
                cardX = pos.x
                cardY = pos.y
                cardW = coords.size.width
                cardH = coords.size.height
            }
            .clip(RoundedCornerShape(20.dp))
            .background(if (completedToday) Color(0x08FFFFFF) else GlassFill)
            .border(
                width = 1.dp,
                color = if (completedToday) Color(0x14FFFFFF) else GlassBorder,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(enabled = !completedToday) {
                val winW = view.width
                val winH = view.height
                val cx = if (winW > 0) (cardX + cardW / 2f) / winW else 0.5f
                val cy = if (winH > 0) (cardY + cardH / 2f) / winH else 0.5f
                onComplete(cx, cy)
            }
            .padding(22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 勾选框（完成瞬间弹性放大）
        val checkScale = remember { Animatable(1f) }
        LaunchedEffect(completedToday) {
            if (completedToday) {
                checkScale.snapTo(0.5f)
                checkScale.animateTo(
                    1f,
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
        }
        Box(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = checkScale.value
                    scaleY = checkScale.value
                }
                .size(30.dp)
                .clip(CircleShape)
                .then(
                    if (completedToday) {
                        Modifier.background(Brush.horizontalGradient(XpGradient))
                    } else {
                        Modifier
                            .background(Color(0x08FFFFFF))
                            .border(2.dp, VioletPrimary.copy(alpha = 0.6f), CircleShape)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (completedToday) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "已完成",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // 任务信息
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (completedToday) TextCompleted else TextPrimary
            )
            if (task.subtitle.isNotEmpty()) {
                Text(
                    text = task.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (completedToday) TextFaint else TextSecondary
                )
            }
        }

        // 奖励标签
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.alpha(if (completedToday) 0.45f else 1f)
        ) {
            RewardChip(text = "+${task.xp} XP", textColor = VioletLight, background = VioletTint)
        }

        IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = "编辑任务",
                tint = TextMuted,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun RewardChip(text: String, textColor: Color, background: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelMedium, color = textColor)
    }
}
