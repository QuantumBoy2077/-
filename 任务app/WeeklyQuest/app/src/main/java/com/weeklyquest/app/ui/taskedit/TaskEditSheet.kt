package com.weeklyquest.app.ui.taskedit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.weeklyquest.app.domain.GameRules
import com.weeklyquest.app.domain.RepeatType
import com.weeklyquest.app.domain.Task
import com.weeklyquest.app.ui.theme.BgPanel
import com.weeklyquest.app.ui.theme.ErrorRed
import com.weeklyquest.app.ui.theme.GlassBorder
import com.weeklyquest.app.ui.theme.GlassFill
import com.weeklyquest.app.ui.theme.TextMuted
import com.weeklyquest.app.ui.theme.TextPrimary
import com.weeklyquest.app.ui.theme.TextSecondary
import com.weeklyquest.app.ui.theme.VioletPrimary
import kotlin.math.roundToInt

/**
 * 新建 / 编辑任务弹层。
 * 经验滑条范围 0~100，另提供「自定义」按钮输入超过 100 的值。
 * 已移除金币相关设计。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditSheet(
    initial: Task?,
    onDismiss: () -> Unit,
    onSave: (title: String, subtitle: String, xp: Int, repeatType: RepeatType) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var subtitle by remember { mutableStateOf(initial?.subtitle.orEmpty()) }
    var xp by remember { mutableIntStateOf(initial?.xp ?: 10) }
    var repeatType by remember { mutableStateOf(initial?.repeatType ?: RepeatType.DAILY) }
    var showCustomXp by remember { mutableStateOf(false) }
    var customXpText by remember { mutableStateOf("") }

    // 自定义经验输入校验
    val customXpError: String? = when {
        customXpText.isEmpty() -> null
        customXpText.toIntOrNull() == null -> "请输入正整数"
        customXpText.toInt() < 0 -> "经验不能为负"
        else -> null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = BgPanel
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp)
                .padding(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = if (initial == null) "新建任务" else "编辑任务",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("任务内容") },
                placeholder = { Text("比如：晨跑 3 公里") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it },
                label = { Text("备注（可选）") },
                placeholder = { Text("比如：每日任务 · 早上 6:30") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // ── 经验奖励 ─────────────────────────────
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text(
                        text = "经验奖励",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                    Text(
                        text = "+$xp XP",
                        style = MaterialTheme.typography.titleSmall,
                        color = VioletPrimary
                    )
                }

                if (!showCustomXp) {
                    // 滑条 0–100
                    Slider(
                        value = xp.toFloat().coerceIn(
                            GameRules.TASK_XP_RANGE.first.toFloat(),
                            GameRules.TASK_XP_RANGE.last.toFloat()
                        ),
                        onValueChange = { xp = it.roundToInt() },
                        valueRange = GameRules.TASK_XP_RANGE.first.toFloat()..GameRules.TASK_XP_RANGE.last.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = VioletPrimary,
                            activeTrackColor = VioletPrimary,
                            inactiveTrackColor = GlassFill
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("0", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        Text("100", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                    OutlinedButton(
                        onClick = {
                            showCustomXp = true
                            customXpText = if (xp > 100) xp.toString() else ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("自定义经验（超出 100）", color = VioletPrimary)
                    }
                } else {
                    // 自定义输入
                    OutlinedTextField(
                        value = customXpText,
                        onValueChange = { customXpText = it.filter(Char::isDigit).take(5) },
                        label = { Text("自定义经验值") },
                        placeholder = { Text("比如：200") },
                        singleLine = true,
                        isError = customXpError != null,
                        supportingText = {
                            if (customXpError != null) Text(customXpError, color = ErrorRed)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                customXpText.toIntOrNull()?.let {
                                    if (it >= 0) {
                                        xp = it
                                        showCustomXp = false
                                    }
                                }
                            },
                            enabled = customXpText.isNotBlank() && customXpError == null,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VioletPrimary,
                                contentColor = TextPrimary
                            )
                        ) {
                            Text("确认")
                        }
                        OutlinedButton(onClick = { showCustomXp = false }) {
                            Text("取消", color = TextSecondary)
                        }
                    }
                }
            }

            // ── 重复方式 ─────────────────────────────
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "重复方式",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    RepeatType.entries.forEach { type ->
                        FilterChip(
                            selected = repeatType == type,
                            onClick = { repeatType = type },
                            label = {
                                Text(
                                    when (type) {
                                        RepeatType.DAILY -> "每日"
                                        RepeatType.WEEKLY -> "每周"
                                        RepeatType.ONCE -> "一次性"
                                    }
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = GlassFill,
                                labelColor = TextSecondary,
                                selectedContainerColor = VioletPrimary.copy(alpha = 0.25f),
                                selectedLabelColor = TextPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = repeatType == type,
                                borderColor = GlassBorder,
                                selectedBorderColor = VioletPrimary
                            )
                        )
                    }
                }
            }

            Button(
                onClick = {
                    onSave(title.trim(), subtitle.trim(), xp, repeatType)
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VioletPrimary,
                    contentColor = TextPrimary,
                    disabledContainerColor = GlassFill,
                    disabledContentColor = TextMuted
                )
            ) {
                Text(if (initial == null) "创建任务" else "保存修改")
            }

            if (onDelete != null) {
                TextButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) {
                    Text("删除此任务", color = ErrorRed)
                }
            }
        }
    }
}