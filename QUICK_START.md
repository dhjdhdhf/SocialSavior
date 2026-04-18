# 🚀 社恐救星 - 5分钟快速开始

## ✅ 环境已就绪

已自动安装：
- ✅ JDK 17
- ✅ Android Studio
- ✅ Gradle Wrapper

## 📱 立即开始（3步）

### 第1步：初始化 Android SDK（只需首次）

1. **打开 Android Studio**（从开始菜单）
2. 选择 "Do not import settings"（如果是首次）
3. 选择安装类型：**Standard**
4. 选择 UI 主题：随意
5. **等待下载组件**（约 2-5 分钟，取决于网速）
6. 看到欢迎界面即完成

> ⏱️ 这是最关键的一步，需要等待 Android Studio 下载 SDK

### 第2步：打开项目

**方法A：使用 Android Studio（推荐）**

1. Android Studio 欢迎界面 → **Open**
2. 导航到: `C:\Users\Administrator\.openclaw\workspace\SocialSavior`
3. 点击 **OK**
4. 等待 Gradle 同步（底部进度条，约 1-3 分钟）
5. 看到 "BUILD SUCCESSFUL" 即完成

**方法B：使用命令行**

```powershell
cd C:\Users\Administrator\.openclaw\workspace\SocialSavior
.\gradlew.bat assembleDebug
```

### 第3步：生成并安装 APK

**在 Android Studio 中：**

1. 菜单栏: **Build** → **Build Bundle(s) / APK(s)** → **Build APK(s)**
2. 等待构建完成（底部提示 "APK(s) generated successfully"）
3. 点击提示中的 **locate** 查看 APK
4. APK 位置: `app\build\outputs\apk\debug\app-debug.apk`

**安装到手机：**

1. 手机开启开发者模式：
   - 设置 → 关于手机 → 连续点击"版本号"7次
2. 开启 USB 调试：
   - 设置 → 开发者选项 → USB 调试
3. 连接手机到电脑
4. 在 Android Studio 中点击 **Run** (绿色三角形)
5. 选择你的手机
6. 自动安装并启动

---

## 🎮 首次使用

### 1. 配置 API

打开应用后：

```
API 地址: https://api.openai.com/v1/chat/completions
API Key: sk-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
```

获取 API Key:
- OpenAI: https://platform.openai.com/api-keys（需要海外信用卡）
- OpenRouter: https://openrouter.ai/keys（支持更多支付方式）
- SiliconFlow: https://cloud.siliconflow.cn/（国内可用）

### 2. 启动悬浮窗

1. 点击 "**🚀 启动悬浮窗**"
2. 授予权限：
   - ✅ 允许显示在其他应用上层
   - ✅ 允许通知
3. 应用最小化，屏幕上出现 💬 悬浮按钮

### 3. 生成回复

1. **在微信中**复制聊天记录
2. **点击悬浮窗** 💬 按钮
3. **等待 3-5 秒**，出现 3 个回复选项
4. **点击任意回复** 自动复制
5. **粘贴到微信** 发送

---

## 💡 使用示例

### 场景1：老板临时加任务

复制的聊天记录：
```
老板：小王，这个方案客户不太满意，你今天重新改一版，明天早上要
```

AI 生成的回复：
- **选项1（得体）**: "好的，我马上着手修改。请问客户主要是对哪些方面不满意？我针对性地调整。"
  - 💭 对方可能：详细说明要求
- **选项2（幽默）**: "收到！我的键盘已经准备好加班模式了🔥 大概需要改到什么程度呢？"
  - 💭 对方可能：被幽默缓解压力
- **选项3（有风险）**: "理解。不过今天手头还有A、B两个项目也在赶进度，这个新方案的优先级是？"
  - 💭 对方可能：协调优先级或不满

### 场景2：暧昧对象聊天

复制的聊天记录：
```
TA：周末有什么安排吗？
```

AI 生成的回复：
- **选项1（安全）**: "还没具体计划，可能在家休息吧。你有什么好建议吗？"
- **选项2（暧昧）**: "在等某个神秘人的邀请呢~ 你有什么好玩的想法？"
- **选项3（直接）**: "本来没计划，但如果你约我的话，随时有空😏"

### 场景3：亲戚催婚

复制的聊天记录：
```
亲戚：你都多大了还不找对象？你看隔壁老李家的孩子都二胎了
```

AI 生成的回复：
- **选项1（礼貌）**: "谢谢关心，目前专注于事业发展，缘分到了自然会考虑的。"
- **选项2（幽默）**: "这不是在等国家分配嘛，听说下一批质量特别好😄"
- **选项3（反击）**: "每个人节奏不一样嘛，我看您当年也不着急，不也过得挺幸福的？"

---

## 🔧 常见问题

### Q: 悬浮窗不显示？
**A:** 
1. 进入手机设置 → 应用 → 社恐救星 → 权限
2. 开启 "显示在其他应用上层"
3. 重启应用

### Q: API 调用失败？
**A:**
1. 检查 API Key 是否正确（不要有多余空格）
2. 确认账户有余额
3. 检查网络连接
4. 尝试更换 API 地址

### Q: 回复生成太慢？
**A:**
1. 使用 GPT-3.5 而非 GPT-4（更快更便宜）
2. 复制的聊天记录不要太长（建议 < 500字）
3. 检查网络延迟

### Q: 构建失败？
**A:**
1. 确保 Android Studio 已完成首次设置
2. File → Invalidate Caches → Restart
3. Build → Clean Project → Rebuild Project

---

## 📊 项目文件清单

```
SocialSavior/
├── 📄 README.md              # 项目说明
├── 📄 BUILD_GUIDE.md         # 详细构建指南
├── 📄 build.bat              # 快速构建脚本
├── 📄 gradlew.bat            # Gradle Wrapper
├── 📄 build.gradle           # 顶层构建配置
├── 📄 settings.gradle        # 项目设置
│
├── app/
│   ├── build.gradle          # 应用构建配置
│   ├── proguard-rules.pro    # 代码混淆规则
│   │
│   └── src/main/
│       ├── AndroidManifest.xml  # 应用清单
│       │
│       ├── java/com/socialsavior/
│       │   ├── MainActivity.java       # 📱 主界面
│       │   ├── FloatingService.java    # 💬 悬浮窗服务
│       │   ├── ReplyGenerator.java     # 🤖 AI 回复生成
│       │   └── ApiManager.java         # ⚙️ API 管理
│       │
│       └── res/
│           ├── layout/
│           │   ├── activity_main.xml    # 主界面布局
│           │   ├── floating_button.xml  # 悬浮按钮
│           │   ├── reply_panel.xml      # 回复面板
│           │   └── reply_item.xml       # 回复项
│           │
│           ├── values/
│           │   ├── strings.xml          # 字符串
│           │   └── styles.xml           # 样式
│           │
│           └── drawable/
│               ├── floating_bg.xml      # 悬浮窗背景
│               └── ic_notification.xml  # 通知图标
```

---

## 🎯 下一步

项目已经完成！你可以：

1. **现在**: 打开 Android Studio 导入项目并构建
2. **之后**: 根据需要自定义 UI、提示词、功能
3. **发布**: 使用 Build → Generate Signed Bundle/APK 生成正式版

祝你使用愉快！💪
