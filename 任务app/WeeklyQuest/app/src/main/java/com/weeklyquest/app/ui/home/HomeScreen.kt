package com.weeklyquest.app.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.weeklyquest.app.R
import com.weeklyquest.app.domain.GameRules
import com.weeklyquest.app.domain.HomeState
import com.weeklyquest.app.domain.RepeatType
import com.weeklyquest.app.domain.Task
import com.weeklyquest.app.domain.WeeklyProgress
import com.weeklyquest.app.ui.components.CompleteBurst
import com.weeklyquest.app.ui.components.TaskCard
import com.weeklyquest.app.ui.components.XpBar
import com.weeklyquest.app.ui.components.tierStyleOf
import com.weeklyquest.app.ui.taskedit.TaskEditSheet
import com.weeklyquest.app.ui.theme.BgDeep
import com.weeklyquest.app.ui.theme.CyanAccent
import com.weeklyquest.app.ui.theme.GlassBorder
import com.weeklyquest.app.ui.theme.GlassFill
import com.weeklyquest.app.ui.theme.GoldPrimary
import com.weeklyquest.app.ui.theme.GoldTint
import com.weeklyquest.app.ui.theme.KickerViolet
import com.weeklyquest.app.ui.theme.TextMuted
import com.weeklyquest.app.ui.theme.TextPrimary
import com.weeklyquest.app.ui.theme.TextSecondary
import com.weeklyquest.app.ui.theme.VioletLight
import com.weeklyquest.app.ui.theme.VioletPrimary
import com.weeklyquest.app.ui.theme.VioletTint
import com.weeklyquest.app.ui.theme.XpGradient
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/**
 * 首页（P5/P6 完整版，已移除金币系统）。
 * 竖屏/窄屏：单栏滚动；宽屏（≥900dp，如平板横屏）：左英雄区 + 右任务区双栏。
 */
@Composable
fun HomeScreen(viewModel: HomeViewModel) {
    val state by viewModel.home.collectAsStateWithLifecycle()
    val celebrationWeek by viewModel.celebrationWeek.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showAddSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<Task?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }

    // 完成特效状态
    var burstTrigger by remember { mutableLongStateOf(0L) }
    var burstX by remember { mutableStateOf(0.5f) }
    var burstY by remember { mutableStateOf(0.5f) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { snackbarHostState.showSnackbar(it) }
    }

    LaunchedEffect(Unit) {
        viewModel.completeBurst.collect { (x, y) ->
            burstX = x
            burstY = y
            burstTrigger = System.currentTimeMillis()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(BgDeep)) {
        AuroraBackground()

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { _ ->
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                if (maxWidth >= 900.dp) {
                    WideHomeLayout(
                        state = state,
                        onNew = { showAddSheet = true },
                        onReset = { showResetDialog = true },
                        onComplete = { task, x, y -> viewModel.completeTask(task.id, x, y) },
                        onEdit = { editingTask = it }
                    )
                } else {
                    CompactHomeLayout(
                        state = state,
                        onNew = { showAddSheet = true },
                        onReset = { showResetDialog = true },
                        onComplete = { task, x, y -> viewModel.completeTask(task.id, x, y) },
                        onEdit = { editingTask = it }
                    )
                }
            }
        }

        // ── 完成任务特效覆盖层 ─────────────────────
        CompleteBurst(
            trigger = burstTrigger,
            originX = burstX,
            originY = burstY
        )

        // ── 弹层 ─────────────────────────────────────

        if (showAddSheet) {
            TaskEditSheet(
                initial = null,
                onDismiss = { showAddSheet = false },
                onSave = { title, subtitle, xp, repeatType ->
                    viewModel.addTask(title, subtitle, xp, repeatType) {
                        showAddSheet = false
                    }
                }
            )
        }

        editingTask?.let { task ->
            TaskEditSheet(
                initial = task,
                onDismiss = { editingTask = null },
                onSave = { title, subtitle, xp, repeatType ->
                    viewModel.updateTask(task.id, title, subtitle, xp, repeatType) {
                        editingTask = null
                    }
                },
                onDelete = {
                    viewModel.archiveTask(task.id) { editingTask = null }
                }
            )
        }

        if (showResetDialog) {
            ResetConfirmDialog(
                onConfirm = { viewModel.resetXp { showResetDialog = false } },
                onDismiss = { showResetDialog = false }
            )
        }

        if (celebrationWeek >= 0) {
            CelebrationOverlay(
                completedWeekIndex = celebrationWeek,
                onDismiss = viewModel::dismissCelebration
            )
        }
    }
}

// ── 布局：窄屏单栏 ────────────────────────────────────

@Composable
private fun CompactHomeLayout(
    state: HomeState,
    onNew: () -> Unit,
    onReset: () -> Unit,
    onComplete: (Task, Float, Float) -> Unit,
    onEdit: (Task) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 32.dp)
    ) {
        item { HomeHeader(week = state.week, streakWeeks = state.streakWeeks) }
        item { HeroCard(week = state.week) }
        item { ActionButtons(onNew = onNew, onReset = onReset) }
        item {
            TaskListHeader(
                done = state.completedTodayIds.size.coerceAtMost(state.tasks.size),
                total = state.tasks.size
            )
        }
        item {
            TaskList(
                tasks = state.tasks,
                completedTodayIds = state.completedTodayIds,
                completedThisWeekIds = state.completedThisWeekIds,
                onComplete = onComplete,
                onEdit = onEdit
            )
        }
        item { MotivationFooter() }
    }
}

// ── 布局：宽屏双栏（P6 平板横屏） ──────────────────────

@Composable
private fun WideHomeLayout(
    state: HomeState,
    onNew: () -> Unit,
    onReset: () -> Unit,
    onComplete: (Task, Float, Float) -> Unit,
    onEdit: (Task) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 32.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        // 左栏：进度与操作
        Column(
            modifier = Modifier
                .weight(5f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            HomeHeader(week = state.week, streakWeeks = state.streakWeeks)
            HeroCard(week = state.week)
            ActionButtons(onNew = onNew, onReset = onReset)
            MotivationFooter()
        }
        // 右栏：任务列表
        Column(modifier = Modifier.weight(6f)) {
            TaskListHeader(
                done = state.completedTodayIds.size.coerceAtMost(state.tasks.size),
                total = state.tasks.size
            )
            Spacer(modifier = Modifier.height(20.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                items(state.tasks, key = { it.id }) { task ->
                    val completed = when (task.repeatType) {
                        RepeatType.DAILY -> task.id in state.completedTodayIds
                        RepeatType.WEEKLY -> task.id in state.completedThisWeekIds
                        RepeatType.ONCE -> task.id in state.completedTodayIds
                    }
                    TaskCard(
                        task = task,
                        completedToday = completed,
                        onComplete = { x, y -> onComplete(task, x, y) },
                        onEdit = { onEdit(task) }
                    )
                }
                if (state.tasks.isEmpty()) {
                    item { EmptyTaskHint() }
                }
            }
        }
    }
}

@Composable
private fun TaskList(
    tasks: List<Task>,
    completedTodayIds: Set<Long>,
    completedThisWeekIds: Set<Long>,
    onComplete: (Task, Float, Float) -> Unit,
    onEdit: (Task) -> Unit
) {
    if (tasks.isEmpty()) {
        EmptyTaskHint()
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        tasks.forEach { task ->
            val completed = when (task.repeatType) {
                RepeatType.DAILY -> task.id in completedTodayIds
                RepeatType.WEEKLY -> task.id in completedThisWeekIds
                RepeatType.ONCE -> task.id in completedTodayIds
            }
            TaskCard(
                task = task,
                completedToday = completed,
                onComplete = { x, y -> onComplete(task, x, y) },
                onEdit = { onEdit(task) }
            )
        }
    }
}

// ── 背景 ─────────────────────────────────────────────

/** 极光背景（设计稿同款紫/青光晕） */
@Composable
private fun AuroraBackground() {
    Box(
        modifier = Modifier
            .size(760.dp)
            .offset(x = 300.dp, y = (-280).dp)
            .background(
                Brush.radialGradient(
                    listOf(VioletPrimary.copy(alpha = 0.30f), Color.Transparent)
                ),
                shape = CircleShape
            )
    )
    Box(
        modifier = Modifier
            .size(660.dp)
            .offset(x = (-260).dp, y = 440.dp)
            .background(
                Brush.radialGradient(
                    listOf(CyanAccent.copy(alpha = 0.18f), Color.Transparent)
                ),
                shape = CircleShape
            )
    )
}

// ── 页头 ─────────────────────────────────────────────

@Composable
private fun HomeHeader(week: WeeklyProgress?, streakWeeks: Int) {
    val daysRemaining = week?.let {
        val today = LocalDate.now()
        val endDate = LocalDate.parse(it.endDate)
        (endDate.toEpochDay() - today.toEpochDay()).toInt().coerceAtLeast(0)
    } ?: 0

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.home_kicker),
                style = MaterialTheme.typography.labelLarge,
                color = KickerViolet
            )
            Text(
                text = "本周剩余 $daysRemaining 天",
                style = MaterialTheme.typography.displayMedium,
                color = TextPrimary
            )
            week?.let {
                Text(
                    text = formatDateRange(it.startDate, it.endDate),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        if (streakWeeks > 0) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(GoldTint)
                    .border(1.dp, GoldPrimary.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Whatshot,
                    contentDescription = null,
                    tint = GoldPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "连续 $streakWeeks 周满级",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldPrimary
                )
            }
        }
    }
}

private fun formatDateRange(start: String, end: String): String = runCatching {
    val formatter = DateTimeFormatter.ofPattern("M月d日")
    val s = LocalDate.parse(start)
    val e = LocalDate.parse(end)
    "${s.format(formatter)} – ${e.format(formatter)}"
}.getOrDefault("$start – $end")

// ── 经验英雄卡（R1 + R7，已移除金币） ─────────────────

@Composable
private fun HeroCard(week: WeeklyProgress?) {
    val currentXp = week?.currentXp ?: 0
    val cap = week?.cap ?: GameRules.WEEK_XP_CAP
    val tierStyle = tierStyleOf(GameRules.tierOf(currentXp, cap))
    val percent = if (cap > 0) (currentXp * 100f / cap).coerceIn(0f, 100f) else 0f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(GlassFill)
            .border(1.dp, GlassBorder, RoundedCornerShape(28.dp))
            .padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.xp_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                Text(
                    text = "$currentXp / $cap XP",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
            }
            TierBadge(label = tierStyle.label)
        }

        // 经验条 — 占据完整宽度，更加突出
        XpBar(
            currentXp = currentXp,
            cap = cap,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            height = 56.dp
        )

        // 精度进度文本
        val progressAnim by animateFloatAsState(
            targetValue = percent,
            animationSpec = tween(durationMillis = 900),
            label = "heroProgress"
        )
        Text(
            text = "本周进度 ${progressAnim.roundToInt()}% · 经验满格即可休息",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
    }
}

@Composable
private fun TierBadge(label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(VioletTint)
            .border(1.dp, VioletPrimary.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(VioletPrimary)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = VioletLight
        )
    }
}

// ── 操作按钮（R6，已移除消费金币） ───────────────────

private enum class ActionStyle { GLASS, PRIMARY }

@Composable
private fun ActionButtons(onNew: () -> Unit, onReset: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        ActionButton(
            label = stringResource(R.string.action_reset_xp),
            icon = Icons.Default.Refresh,
            style = ActionStyle.GLASS,
            onClick = onReset,
            modifier = Modifier.weight(1f)
        )
        ActionButton(
            label = stringResource(R.string.action_new_task),
            icon = Icons.Default.Add,
            style = ActionStyle.PRIMARY,
            onClick = onNew,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ActionButton(
    label: String,
    icon: ImageVector,
    style: ActionStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    val background: Modifier = when (style) {
        ActionStyle.GLASS -> Modifier.background(GlassFill)
        ActionStyle.PRIMARY -> Modifier.background(Brush.horizontalGradient(XpGradient))
    }
    val borderColor = when (style) {
        ActionStyle.GLASS -> GlassBorder
        ActionStyle.PRIMARY -> Color.Transparent
    }
    val contentColor = when (style) {
        ActionStyle.GLASS -> TextSecondary
        ActionStyle.PRIMARY -> TextPrimary
    }

    Row(
        modifier = modifier
            .height(64.dp)
            .clip(shape)
            .then(background)
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = contentColor,
            modifier = Modifier.padding(start = 10.dp)
        )
    }
}

// ── 任务列表 ─────────────────────────────────────────

@Composable
private fun TaskListHeader(done: Int, total: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "本周任务",
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary
        )
        Text(
            text = "今日完成 $done / $total",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
    }
}

@Composable
private fun EmptyTaskHint() {
    Text(
        text = stringResource(R.string.task_empty_hint),
        style = MaterialTheme.typography.bodyMedium,
        color = TextMuted,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp)
    )
}

@Composable
private fun MotivationFooter() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = VioletLight,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = "经验满格，本周就可以好好休息",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}