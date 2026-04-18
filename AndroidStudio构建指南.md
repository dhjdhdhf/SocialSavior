# 🎯 在 Android Studio 中构建（3步完成）

由于网络问题无法自动下载 Gradle，请直接在 Android Studio 中完成构建：

---

## ✅ 步骤

### 第 1 步：在 Android Studio 中打开项目

1. Android Studio 菜单：**File** → **Open**
2. 选择目录：
   ```
   C:\Users\Administrator\.openclaw\workspace\SocialSavior
   ```
3. 点击 **OK**

### 第 2 步：同步 Gradle

1. 打开后会提示 "Gradle sync needed"
2. 点击 **Sync Now**（顶部黄色横幅）
3. 或者点击右侧 **Gradle** 面板 → 🔄 刷新图标
4. 等待同步完成（底部显示 "BUILD SUCCESSFUL"）

> 💡 如果提示 Gradle 版本问题，点击 **"Apply compatible Gradle JDK configuration and sync"**

### 第 3 步：构建 APK

1. 菜单：**Build** → **Build Bundle(s) / APK(s)** → **Build APK(s)**
2. 等待构建完成（底部进度条）
3. 成功后会弹出提示 "APK(s) generated successfully"
4. 点击 **locate** 查看 APK 文件

---

## 📦 APK 位置

```
C:\Users\Administrator\.openclaw\workspace\SocialSavior\app\build\outputs\apk\debug\app-debug.apk
```

---

## 📱 安装到手机

### 方法1：Android Studio 直接运行
1. 连接手机（开启 USB 调试）
2. 点击 Android Studio 顶部的绿色 ▶️ 运行按钮
3. 选择你的手机
4. 自动安装并启动

### 方法2：手动安装
1. 复制 APK 到手机
2. 在手机上打开安装
3. 或者使用命令行：
   ```powershell
   adb install app\build\outputs\apk\debug\app-debug.apk
   ```

---

## 🎯 完成后使用

1. 打开应用
2. 配置 API Key（见 API配置指南.md）
3. 启动悬浮窗
4. 在微信中复制聊天记录
5. 点击悬浮窗生成回复

---

## ❓ 常见问题

### Q: 同步时卡住？
**A**: 首次同步需要下载依赖，可能需要 5-10 分钟，请耐心等待

### Q: 提示 "SDK location not found"？
**A**: 
1. File → Project Structure → SDK Location
2. 设置 Android SDK 路径：
   ```
   C:\Users\Administrator\AppData\Local\Android\Sdk
   ```

### Q: 构建失败？
**A**: 
1. Build → Clean Project
2. Build → Rebuild Project
3. 或者查看底部 "Build" 窗口的错误信息

---

**就这么简单！Android Studio 会处理所有复杂的配置。** 🚀
