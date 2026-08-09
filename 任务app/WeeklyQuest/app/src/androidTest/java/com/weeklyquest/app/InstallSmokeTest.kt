package com.weeklyquest.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * 安装冒烟测试（P6 验收项之一）：
 * 确认 APK 上下文可用、包名正确。真机/模拟器上运行。
 */
@RunWith(AndroidJUnit4::class)
class InstallSmokeTest {

    @Test
    fun appContext_isAvailable() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertTrue(context.packageName.startsWith("com.weeklyquest.app"))
    }
}
