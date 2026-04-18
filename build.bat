@echo off
REM 社恐救星 - 快速构建脚本
REM 此脚本会在 Android Studio 首次安装后使用

setlocal

echo ========================================
echo   社恐救星 SocialSavior - 构建脚本
echo ========================================
echo.

REM 查找 Java
set JAVA_HOME=
for /d %%i in ("C:\Program Files\Microsoft\jdk-*") do (
    set JAVA_HOME=%%i
    goto foundJava
)
for /d %%i in ("C:\Program Files\Java\jdk-*") do (
    set JAVA_HOME=%%i
    goto foundJava
)

:foundJava
if "%JAVA_HOME%"=="" (
    echo [错误] 未找到 Java，请先安装 JDK 17
    echo 运行: winget install Microsoft.OpenJDK.17
    pause
    exit /b 1
)

echo [✓] Java 路径: %JAVA_HOME%

REM 查找 Android SDK
set ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk
if not exist "%ANDROID_HOME%" (
    echo [!] 未找到 Android SDK，请先运行一次 Android Studio
    echo.
    echo Android Studio 首次启动会自动安装 SDK
    echo 1. 从开始菜单启动 Android Studio
    echo 2. 完成初始设置向导
    echo 3. 等待 SDK 组件安装完成
    echo 4. 然后重新运行此脚本
    echo.
    pause
    exit /b 1
)

echo [✓] Android SDK: %ANDROID_HOME%

REM 设置环境变量
set PATH=%JAVA_HOME%\bin;%ANDROID_HOME%\platform-tools;%ANDROID_HOME%\tools;%ANDROID_HOME%\tools\bin;%PATH%

REM 查找 Gradle
set GRADLE_HOME=
if exist "%LOCALAPPDATA%\Android\Sdk\tools\gradle" (
    for /d %%i in ("%LOCALAPPDATA%\Android\Sdk\tools\gradle\*") do (
        set GRADLE_HOME=%%i
        goto foundGradle
    )
)

REM 如果没有找到内置 Gradle，使用 wrapper
if exist "gradlew.bat" (
    echo [✓] 使用 Gradle Wrapper
    echo.
    call gradlew.bat assembleDebug
    goto end
)

:foundGradle
if "%GRADLE_HOME%"=="" (
    echo [!] 未找到 Gradle，尝试使用 Android Studio 内置版本
    set GRADLE_HOME=C:\Program Files\Android\Android Studio\plugins\gradle\lib
    if not exist "%GRADLE_HOME%\gradle-launcher-*.jar" (
        echo [错误] 仍未找到 Gradle
        echo 请手动打开 Android Studio 导入项目进行构建
        pause
        exit /b 1
    )
)

echo [✓] Gradle 路径: %GRADLE_HOME%

echo.
echo ========================================
echo   开始构建...
echo ========================================
echo.

REM 使用 gradle 直接构建（如果能找到）
gradle assembleDebug 2>nul
if %ERRORLEVEL% equ 0 goto success

echo [!] Gradle 命令不可用，请使用 Android Studio 构建
echo.
echo 请在 Android Studio 中:
echo 1. File → Open
echo 2. 选择: %CD%
echo 3. 等待 Gradle 同步
echo 4. Build → Build APK
echo.
pause
exit /b 1

:success
echo.
echo ========================================
echo   构建成功！
echo ========================================
echo.
echo APK 位置: app\build\outputs\apk\debug\app-debug.apk
echo.
pause

:end
if %ERRORLEVEL% neq 0 (
    echo.
    echo [错误] 构建失败，请查看上方错误信息
    echo.
    echo 建议使用 Android Studio 打开项目进行构建
    pause
    exit /b 1
)
echo.
echo ========================================
echo   构建成功！
echo ========================================
echo.
echo APK 位置: app\build\outputs\apk\debug\app-debug.apk
echo.
pause
