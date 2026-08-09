@echo off
chcp 65001 >nul
cd /d "d:\Desktop\任务app\WeeklyQuest"

:: 设置 JDK 和 Android SDK 路径
set JAVA_HOME=D:\dev\jdk17\jdk-17.0.20+8
set ANDROID_SDK_ROOT=D:\dev\android-sdk

echo ========================================
echo  每周任务 App - 构建与测试脚本
echo ========================================
echo.

echo [1/3] 构建 Debug APK...
call .\gradlew assembleDebug --no-daemon 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [失败] Debug APK 构建失败，请检查错误信息
    pause
    exit /b %ERRORLEVEL%
)
echo [成功] Debug APK 构建成功
echo.

echo [2/3] 构建 Release APK...
call .\gradlew assembleRelease --no-daemon 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [失败] Release APK 构建失败
    pause
    exit /b %ERRORLEVEL%
)
echo [成功] Release APK 构建成功
echo.

echo ========================================
echo  全部完成！
echo  Debug APK:   app\build\outputs\apk\debug\app-debug.apk
echo  Release APK: app\build\outputs\apk\release\app-release.apk
echo ========================================
echo.
echo 安装到平板: adb install -r "app\build\outputs\apk\release\app-release.apk"
echo.
pause