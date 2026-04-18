# 社恐救星 - 构建指南

## ✅ 已完成

所有项目文件已创建完成，包括：
- ✅ 完整的 Android 项目结构
- ✅ Java 源代码（MainActivity, FloatingService, ReplyGenerator, ApiManager）
- ✅ UI 布局文件（主界面、悬浮窗、回复面板）
- ✅ 配置文件（build.gradle, AndroidManifest.xml）
- ✅ 资源文件（样式、图标）

## 📦 已安装的环境

- ✅ JDK 17 (OpenJDK Microsoft)
- ✅ Android Studio (包含 Android SDK)

## 🚀 下一步操作

### 方法1: 使用 Android Studio（推荐）

1. **打开 Android Studio**
   - 从开始菜单启动 "Android Studio"

2. **首次启动向导**
   - 按照向导完成设置
   - Android Studio 会自动下载 SDK 组件

3. **导入项目**
   - 选择 "Open an Existing Project"
   - 导航到: `C:\Users\Administrator\.openclaw\workspace\SocialSavior`
   - 点击 OK

4. **同步 Gradle**
   - Android Studio 会自动同步 Gradle
   - 等待同步完成

5. **构建 APK**
   - 菜单: Build → Build Bundle(s) / APK(s) → Build APK(s)
   - APK 位置: `app\build\outputs\apk\debug\app-debug.apk`

### 方法2: 命令行构建

等待 Android Studio 首次安装完成 SDK 后，可以使用命令行：

```powershell
# 设置环境变量
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:JAVA_HOME = "C:\Program Files\Microsoft\jdk-17.*"

# 进入项目目录
cd C:\Users\Administrator\.openclaw\workspace\SocialSavior

# 构建 APK
.\gradlew.bat assembleDebug
```

## 📱 安装到设备

1. **启用开发者选项**
   - 设置 → 关于手机 → 连续点击"版本号"7次

2. **启用 USB 调试**
   - 设置 → 开发者选项 → USB 调试

3. **连接手机并安装**
   ```powershell
   adb install app\build\outputs\apk\debug\app-debug.apk
   ```

## 🎯 使用说明

### 应用功能

1. **配置 API**
   - 打开应用
   - 输入 OpenAI API Key (https://platform.openai.com/api-keys)
   - 默认 API 地址: `https://api.openai.com/v1/chat/completions`
   - 点击"保存设置"

2. **启动悬浮窗**
   - 授予悬浮窗权限
   - 点击"启动悬浮窗"
   - 应用会最小化，悬浮窗图标出现在屏幕上

3. **生成回复**
   - 在微信中复制聊天记录
   - 点击悬浮窗的 💬 按钮
   - 等待 AI 生成 3 个回复选项
   - 点击任意回复即可复制

### 支持的 API

- OpenAI GPT-4 / GPT-3.5
- 任何兼容 OpenAI API 格式的服务
- 例如:
  - OpenRouter: `https://openrouter.ai/api/v1/chat/completions`
  - SiliconFlow: `https://api.siliconflow.cn/v1/chat/completions`
  - 百度文心一言（兼容模式）

## 🔧 故障排除

### 悬浮窗不显示
- 确保已授予"显示在其他应用上层"权限
- 检查通知权限是否开启

### API 调用失败
- 检查 API Key 是否正确
- 确保网络连接正常
- 查看日志: `adb logcat | findstr "ReplyGenerator"`

### 构建失败
- 确保 Android Studio 已完全安装
- 同步 Gradle: File → Sync Project with Gradle Files
- 清理重建: Build → Clean Project → Rebuild Project

## 📝 项目结构

```
SocialSavior/
├── app/
│   ├── src/main/
│   │   ├── java/com/socialsavior/
│   │   │   ├── MainActivity.java        # 主界面
│   │   │   ├── FloatingService.java     # 悬浮窗服务
│   │   │   ├── ReplyGenerator.java      # AI 回复生成
│   │   │   └── ApiManager.java          # API 配置管理
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml    # 主界面布局
│   │   │   │   ├── floating_button.xml  # 悬浮按钮
│   │   │   │   ├── reply_panel.xml      # 回复面板
│   │   │   │   └── reply_item.xml       # 回复项
│   │   │   ├── values/
│   │   │   │   ├── strings.xml
│   │   │   │   └── styles.xml
│   │   │   └── drawable/
│   │   │       ├── floating_bg.xml
│   │   │       └── ic_notification.xml
│   │   └── AndroidManifest.xml
│   ├── build.gradle
│   └── proguard-rules.pro
├── build.gradle
├── settings.gradle
└── README.md
```

## 💰 API 费用

- OpenAI GPT-4: ~$0.01/次
- GPT-3.5 Turbo: ~$0.002/次
- 建议使用 GPT-3.5 进行日常使用

## 🎨 自定义

可以修改以下内容来自定义应用：

1. **回复提示词**: `ReplyGenerator.java` 中的 `buildPrompt()` 方法
2. **UI 样式**: `res/values/styles.xml` 和布局文件
3. **悬浮窗图标**: `res/drawable/floating_bg.xml`
