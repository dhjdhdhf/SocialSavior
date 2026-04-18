<div align="center">

# 🛟 社恐救星 SocialSavior

**让 AI 替你社交，你只负责发出去**

*一个帮你高情商回复消息的 Android 悬浮窗助手*

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://android.com)
[![API](https://img.shields.io/badge/API-Alibaba%20Qwen-FF6A00?logo=tongyi)](https://dashscope.aliyuncs.com)
[![Java](https://img.shields.io/badge/Language-Java_17-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

---

💬 回消息卡壳？  
🤔 不知道怎么高情商回复领导？  
😰 看到消息就焦虑？

**交给社恐救星。**

</div>

---

## ✨ 它是怎么工作的？

```
收到消息 → 截图识别 → AI 分析 → 高情商回复 → 一键复制发送
```

1. 📱 **悬浮球** — 随时唤起，任何聊天界面都能用
2. 📸 **智能截图** — 自动截取当前聊天内容（需要无障碍权限）
3. 🧠 **AI 理解** — 通义千问 multimodal 模型看图理解上下文
4. 💬 **角色回复** — 根据你和对方的关系，生成最合适的回复
5. 📋 **一键复制** — 满意就直接复制，不满意就换一个

> 本质上就是：**你截图，AI 帮你想怎么回，你只负责点击发送。**

---

## 🎭 四种人格，四种社交风格

| 角色 | 适用场景 | 回复风格 |
|:---:|------|------|
| 🎯 **默认模式** | 日常万能 | 礼貌得体，不卑不亢 |
| 🤝 **朋友模式** | 好友聊天 | 轻松随意，偶尔搞怪 |
| 💼 **同事模式** | 职场沟通 | 专业克制，情商拉满 |
| 💕 **恋人模式** | 甜蜜日常 | 温柔体贴，满分情话 |

> 还可以自定义 Prompt，打造你专属的社交人格 😎

---

## 🚀 快速开始

### 1️⃣ 安装 APK

```bash
# 直接安装 debug APK（如果手边有编译好的）
adb install app-debug.apk
```

或者自己编译：

```bash
git clone https://github.com/dhjdhdhf/SocialSavior.git
cd SocialSavior
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

### 2️⃣ 配置 API Key

1. 打开 App → 点击 **⚙️ 设置**
2. 填入你的 API Key（默认使用阿里云通义千问）
3. 也可以改成任何兼容 OpenAI 格式的 API

> 💡 **没有 API Key？** 去 [阿里云百炼平台](https://bailian.console.aliyun.com/) 免费注册，通义千问有免费额度！

### 3️⃣ 授予权限

App 需要三个权限才能完整工作：

| 权限 | 用途 | 怎么开 |
|------|------|--------|
| 🔘 **悬浮窗** | 在任何界面上显示悬浮球 | 设置 → 应用 → SocialSavior → 悬浮窗权限 |
| ♿ **无障碍服务** | 自动截图识别聊天内容 | 设置 → 无障碍 → 已安装的服务 → SocialSavior |
| 📁 **存储** | 保存截图文件 | 正常权限，安装时授予 |

### 4️⃣ 开始使用

1. 打开任意聊天 App（微信、QQ、Telegram... 都行）
2. 点击悬浮球 🛟
3. App 会自动截图并分析聊天内容
4. 选择回复风格，点击生成
5. 满意就复制粘贴，不满意就再生成一次 🎲

---

## 🏗️ 技术架构

```
┌─────────────────────────────────────────────┐
│                  MainActivity               │
│         主界面 · 角色选择 · 权限管理          │
└──────────────┬──────────────────────────────┘
               │
    ┌──────────┼────────────────┐
    ▼          ▼                ▼
┌────────┐ ┌─────────┐  ┌──────────────┐
│Floating│ │Accessib.│  │   Settings    │
│Service │ │Screenshot│  │  Activity    │
│悬浮窗   │ │Service  │  │  API 配置     │
└────┬───┘ │无障碍截图│  └──────┬───────┘
     │     └────┬────┘         │
     │          ▼              │
     │   ┌──────────────┐     │
     │   │  Screenshot   │     │
     │   │  Helper       │     │
     │   │ 截图处理+OCR  │     │
     │   └──────┬───────┘     │
     │          │              │
     ▼          ▼              ▼
┌──────────────────────────────────┐
│          ReplyGenerator          │
│   AI 回复生成（Multimodal API）   │
│                                  │
│  📸 截图 → Base64 → Vision API   │
│  📝 文本 → Completion API       │
│  🎭 角色 Prompt 模板注入         │
└──────────────┬───────────────────┘
               ▼
┌──────────────────────────────────┐
│           ApiManager             │
│    API 配置管理（加密存储）        │
│   EncryptedSharedPreferences     │
└──────────────────────────────────┘
```

### 技术栈

| 组件 | 技术 |
|------|------|
| 语言 | Java 17 |
| 最低 SDK | 28 (Android 9.0) |
| 目标 SDK | 34 (Android 14) |
| 网络请求 | OkHttp 4.12 |
| JSON 解析 | Gson |
| 安全存储 | AndroidX Security Crypto |
| 默认 AI | 阿里云通义千问 qwen3.5-flash |

---

## 📁 项目结构

```
SocialSavior/
├── app/src/main/java/com/socialsavior/
│   ├── MainActivity.java           # 主界面入口
│   ├── FloatingService.java        # 悬浮窗服务
│   ├── AccessibilityScreenshotService.java  # 无障碍截图
│   ├── ScreenshotRequestActivity.java        # MediaProjection 请求
│   ├── ScreenshotHelper.java       # 截图工具类
│   ├── ReplyGenerator.java         # AI 回复生成核心
│   ├── ApiManager.java             # API 配置管理
│   └── SettingsActivity.java       # 设置页面
├── app/src/main/res/
│   ├── layout/                     # 界面布局
│   ├── drawable/                   # 图标资源
│   └── values/                     # 字符串、主题
├── docs/                           # 项目文档
├── .gitignore
├── build.gradle
└── settings.gradle
```

---

## ⚠️ 安全提示

- 🔑 **API Key 使用 EncryptedSharedPreferences 加密存储**，不会明文保存在设备上
- 📸 **截图仅保存在本地**，不会上传到任何第三方服务器（除了你配置的 AI API）
- 🌐 **网络请求仅发往你配置的 API 地址**，无其他外传
- 🚫 **不收集任何用户数据**，这是一个纯本地工具

---

## 🤔 为什么做这个？

> "我只是个社恐，看到消息先焦虑三分钟，想好怎么回又觉得太晚了，最后回了个'嗯'。"
>
> "如果有个 AI 能帮我回消息就好了。"
>
> —— 某个社恐开发者

这个项目的初衷很简单：**让社恐也能轻松社交**。

不改变你的性格，不强迫你变外向，只是在你想说却不知道怎么说的时候，给你一个高情商的参考答案。

你可以直接用，也可以作为灵感自己改一改。反正开源了，随便玩 😄

---

## 📄 开源协议

[MIT License](LICENSE) — 随便用，随便改，开心就好。

---

<div align="center">

**社恐不是病，是生活方式 🫣**

Made with 😰 and ❤️ by a fellow social anxiety warrior

</div>
