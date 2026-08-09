package com.weeklyquest.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.weeklyquest.app.data.prefs.Prefs
import com.weeklyquest.app.data.repository.GameRepository
import com.weeklyquest.app.domain.HomeState
import com.weeklyquest.app.domain.RepeatType
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * 首页 ViewModel。
 * 状态：observeHome 单一数据流；操作结果经 [events] 以 Snackbar 反馈。
 */
class HomeViewModel(
    private val repository: GameRepository,
    private val prefs: Prefs
) : ViewModel() {

    val home: StateFlow<HomeState> = repository.observeHome()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeState.EMPTY
        )

    /** 待展示的满级庆祝周序号（-1 = 无） */
    val celebrationWeek: StateFlow<Int> = prefs.pendingCelebrationWeek
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = -1
        )

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val events: SharedFlow<String> = _events

    /** 完成任务特效触发器（时间戳，0=无）；UI 监听此值变化播特效 */
    private val _completeBurst = MutableSharedFlow<Pair<Float, Float>>(extraBufferCapacity = 1)
    val completeBurst: SharedFlow<Pair<Float, Float>> = _completeBurst

    /** 防连点集合 */
    private val completing = mutableSetOf<Long>()

    init {
        viewModelScope.launch { repository.ensureCurrentWeek() }
    }

    // ── 任务 ─────────────────────────────────────────

    fun completeTask(taskId: Long, originX: Float = 0.5f, originY: Float = 0.5f) {
        if (!completing.add(taskId)) return
        viewModelScope.launch {
            try {
                repository.completeTask(taskId)
                _completeBurst.emit(originX to originY)
            } catch (e: Exception) {
                _events.emit(e.message ?: "操作失败")
            } finally {
                completing.remove(taskId)
            }
        }
    }

    fun addTask(
        title: String,
        subtitle: String,
        xp: Int,
        repeatType: RepeatType,
        onSuccess: () -> Unit
    ) = guard(onSuccess) {
        repository.addTask(title, subtitle, xp, repeatType)
        "任务已创建"
    }

    fun updateTask(
        taskId: Long,
        title: String,
        subtitle: String,
        xp: Int,
        repeatType: RepeatType,
        onSuccess: () -> Unit
    ) = guard(onSuccess) {
        repository.updateTask(taskId, title, subtitle, xp, repeatType)
        "任务已保存"
    }

    fun archiveTask(taskId: Long, onSuccess: () -> Unit) = guard(onSuccess) {
        repository.archiveTask(taskId)
        "任务已删除"
    }

    // ── 重置经验（R6） ────────────────────────────────

    fun resetXp(onSuccess: () -> Unit) = guard(onSuccess) {
        repository.resetWeeklyXp()
        "本周经验已重置"
    }

    // ── 满级庆祝 ─────────────────────────────────────

    fun dismissCelebration() {
        viewModelScope.launch { prefs.clearPendingCelebration() }
    }

    // ── 内部 ─────────────────────────────────────────

    /** 统一错误处理：成功 → 发消息 + 回调；失败 → 只发错误消息（弹层不关） */
    private fun guard(onSuccess: () -> Unit, action: suspend () -> String) {
        viewModelScope.launch {
            try {
                _events.emit(action())
                onSuccess()
            } catch (e: Exception) {
                _events.emit(e.message ?: "操作失败")
            }
        }
    }

    companion object {
        fun factory(repository: GameRepository, prefs: Prefs) = viewModelFactory {
            initializer { HomeViewModel(repository, prefs) }
        }
    }
}