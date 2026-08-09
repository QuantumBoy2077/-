package com.weeklyquest.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "weekly_quest_prefs")

/**
 * 轻量偏好存储。
 * 注意：业务事实（经验/金币/任务）一律在 Room，这里只放 UI 态偏好。
 */
class Prefs(private val context: Context) {

    companion object {
        /** 待展示「满级庆祝」的周序号（溢出结转后写入，UI 展示一次后清除）；-1 = 无 */
        private val KEY_PENDING_CELEBRATION_WEEK = intPreferencesKey("pending_celebration_week")
    }

    val pendingCelebrationWeek: Flow<Int> =
        context.dataStore.data.map { it[KEY_PENDING_CELEBRATION_WEEK] ?: -1 }

    suspend fun setPendingCelebration(weekIndex: Int) {
        context.dataStore.edit { it[KEY_PENDING_CELEBRATION_WEEK] = weekIndex }
    }

    suspend fun clearPendingCelebration() {
        context.dataStore.edit { it[KEY_PENDING_CELEBRATION_WEEK] = -1 }
    }
}
