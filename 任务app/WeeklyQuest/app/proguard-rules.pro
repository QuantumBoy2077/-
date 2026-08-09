# WeeklyQuest 自用规则（P6 启用混淆时生效）

# Room
-keep class com.weeklyquest.app.data.local.** { *; }

# Kotlinx Coroutines
-keepnames class kotlinx.coroutines.** { *; }
-dontwarn kotlinx.coroutines.**

# Compose 运行时不需要额外 keep
