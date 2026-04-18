# 🔧 Gradle Wrapper 使用说明

## 什么是 Gradle Wrapper？

Gradle Wrapper 是一个脚本文件，它会自动下载并使用正确版本的 Gradle 来构建项目。你不需要手动安装 Gradle。

---

## 📋 前置要求

在使用 Wrapper 之前，确保已安装：

### ✅ 已自动安装
- **JDK 17**: 已通过 winget 安装
  - 位置: `C:\Program Files\Microsoft\jdk-17.*`

### ⏳ 需要准备
- **Android SDK**: 需要运行一次 Android Studio 来完成安装
  1. 打开 Android Studio
  2. 完成初始设置向导
  3. 等待 SDK 组件下载完成（2-5 分钟）

---

## 🚀 使用 Gradle Wrapper 构建

### 方法1: 双击脚本（最简单）

```
直接双击: build.bat
```

这个脚本会：
- 自动检测 Java 和 Android SDK
- 使用 Gradle Wrapper 构建
- 显示构建结果

### 方法2: 命令行

```powershell
# 打开 PowerShell 或 CMD
cd C:\Users\Administrator\.openclaw\workspace\SocialSavior

# 运行 Wrapper
.\gradlew.bat assembleDebug
```

### 方法3: 在 Android Studio 中

1. 打开项目
2. 右侧 Gradle 面板
3. 展开 `SocialSavior` → `Tasks` → `build`
4. 双击 `assembleDebug`

---

## 📦 构建输出

构建成功后，APK 位置：
```
app\build\outputs\apk\debug\app-debug.apk
```

---

## 🐛 常见问题

### Q: 提示 "Java not found"
**A**: JDK 可能未正确安装
```powershell
# 重新安装
winget install Microsoft.OpenJDK.17

# 验证
java -version
```

### Q: 提示 "SDK not found"
**A**: Android SDK 尚未安装
- 运行 Android Studio 并完成首次设置
- 或者手动设置 `ANDROID_HOME` 环境变量

### Q: 提示 "Gradle download failed"
**A**: 网络问题
- 检查网络连接
- 使用代理或镜像
- 或在 Android Studio 中构建（它会缓存 Gradle）

### Q: 构建卡住不动
**A**: 首次构建需要下载依赖
- 请耐心等待（可能需要 5-10 分钟）
- 查看底部的进度条
- 确保网络连接正常

---

## ⚙️ 高级用法

### 清理构建
```powershell
.\gradlew.bat clean
```

### 构建发布版
```powershell
.\gradlew.bat assembleRelease
```

### 查看依赖
```powershell
.\gradlew.bat dependencies
```

### 运行测试
```powershell
.\gradlew.bat test
```

---

## 🔗 相关链接

- Gradle 官方文档: https://docs.gradle.org/
- Android Gradle 插件: https://developer.android.com/studio/build
- Gradle Wrapper 原理: https://docs.gradle.org/current/userguide/gradle_wrapper.html

---

## 💡 提示

- **首次构建**会比较慢，因为需要下载 Gradle 和依赖
- **后续构建**会快很多，因为使用了缓存
- 如果构建失败，尝试 `clean` 后重新构建
- 查看详细日志: `.\gradlew.bat assembleDebug --info`
