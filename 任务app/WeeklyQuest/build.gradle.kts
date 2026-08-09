// 根构建脚本：只做插件版本声明，具体配置在 app 模块。
plugins {
    id("com.android.application") version "8.5.2" apply false
    kotlin("android") version "2.0.20" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.20" apply false
    id("com.google.devtools.ksp") version "2.0.20-1.0.25" apply false
}
