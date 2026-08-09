package com.weeklyquest.app

import android.app.Application
import android.content.Context
import com.weeklyquest.app.data.local.AppDatabase
import com.weeklyquest.app.data.prefs.Prefs
import com.weeklyquest.app.data.repository.GameRepository
import com.weeklyquest.app.data.repository.RoomTransactionRunner

class WeeklyQuestApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

/**
 * 手工依赖容器（AGENTS.md §4：不引入 Hilt，保持轻量）。
 * 所有单例在这里组装，Activity/ViewModel 从这里取。
 */
class AppContainer(context: Context) {

    private val db: AppDatabase = AppDatabase.build(context)

    val prefs: Prefs = Prefs(context)

    val repository: GameRepository = GameRepository(
        taskDao = db.taskDao(),
        weeklyDao = db.weeklyProgressDao(),
        completionDao = db.completionDao(),
        tx = RoomTransactionRunner(db),
        prefs = prefs
    )
}
