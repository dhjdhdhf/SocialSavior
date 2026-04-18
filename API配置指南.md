# 🔑 API 配置完全指南

社恐救星支持所有兼容 OpenAI 格式的 API。以下是详细的配置说明。

---

## 🌐 支持的 API 服务商

### 1. OpenAI（官方）⭐

**API 地址**: `https://api.openai.com/v1/chat/completions`

**优点**:
- 最稳定，质量最好
- GPT-4 Turbo 模型可用

**缺点**:
- 需要海外信用卡
- 国内访问可能不稳定

**价格**:
- GPT-3.5 Turbo: $0.002/1K tokens
- GPT-4 Turbo: $0.01/1K tokens

**获取 Key**:
1. 访问: https://platform.openai.com/signup
2. 注册账户
3. 进入: https://platform.openai.com/api-keys
4. 创建新密钥

---

### 2. OpenRouter 🌟 推荐

**API 地址**: `https://openrouter.ai/api/v1/chat/completions`

**优点**:
- 支持多种支付方式（包括加密货币）
- 国内可直接访问
- 自动选择最佳模型
- 有免费额度

**价格**:
- 因模型而异，通常比 OpenAI 便宜

**获取 Key**:
1. 访问: https://openrouter.ai/
2. 注册/登录
3. Keys → Create Key
4. 复制密钥

---

### 3. SiliconFlow（硅基流动）🇨🇳

**API 地址**: `https://api.siliconflow.cn/v1/chat/completions`

**优点**:
- 国内服务，速度快
- 支持支付宝/微信
- 有免费额度

**价格**:
- Qwen（通义千问）: 非常便宜
- 其他模型: 按需定价

**获取 Key**:
1. 访问: https://cloud.siliconflow.cn/
2. 注册账户
3. 控制台 → API密钥
4. 创建密钥

---

### 4. 其他兼容 API

任何支持 OpenAI 格式的 API 都可以使用，包括：

- **百度文心一言**（需要启用兼容模式）
- **阿里通义千问**（需要启用兼容模式）
- **自托管模型**（如 Ollama、LocalAI）
- **其他云服务**（Azure OpenAI、AWS Bedrock 等）

---

## ⚙️ 配置步骤

### 在应用中配置

1. **打开应用**
2. 在 "API 地址" 框输入 API 端点
3. 在 "API Key" 框输入密钥
4. 点击 "💾 保存设置"
5. 点击 "🚀 启动悬浮窗"

### 配置示例

#### OpenAI 配置
```
API 地址: https://api.openai.com/v1/chat/completions
API Key: sk-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
```

#### OpenRouter 配置
```
API 地址: https://openrouter.ai/api/v1/chat/completions
API Key: sk-or-v1-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
```

#### SiliconFlow 配置
```
API 地址: https://api.siliconflow.cn/v1/chat/completions
API Key: sk-xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
```

---

## 🔒 安全提示

### ✅ 最佳实践

1. **不要分享 API Key**
   - API Key 等同密码
   - 不要截图发给他人
   - 不要在公开场合展示

2. **定期轮换 Key**
   - 每 3-6 个月更换一次
   - 怀疑泄露时立即更换

3. **设置使用限额**
   - OpenAI: Settings → Billing → Set spending limit
   - OpenRouter: Keys → 设置月度限额
   - SiliconFlow: 控制台 → 设置预算

4. **监控使用情况**
   - 定期检查账单
   - 设置邮件/短信提醒

### ❌ 避免的做法

- ❌ 将 Key 硬编码到代码中
- ❌ 将 Key 上传到 GitHub
- ❌ 在公共论坛分享 Key
- ❌ 使用他人共享的 Key

---

## 💰 费用估算

### 日常使用场景

假设每天使用 20 次（生成 20 个回复）：

#### 使用 GPT-3.5 Turbo
- 每次调用: ~500 tokens
- 每日消耗: 10,000 tokens
- 每月消耗: 300,000 tokens
- **月费用**: ~$0.60 (约 ¥4.3)

#### 使用 GPT-4 Turbo
- 每次调用: ~500 tokens
- 每日消耗: 10,000 tokens
- 每月消耗: 300,000 tokens
- **月费用**: ~$3.00 (约 ¥22)

### 重度使用场景

假设每天使用 50 次：

#### GPT-3.5 Turbo
- **月费用**: ~$1.50 (约 ¥11)

#### GPT-4 Turbo
- **月费用**: ~$7.50 (约 ¥54)

> 💡 **建议**: 日常使用 GPT-3.5 足够，仅在重要场合使用 GPT-4

---

## 🆓 免费方案

### 1. OpenRouter 免费额度
- 新用户有一定免费额度
- 可用于测试

### 2. SiliconFlow 免费套餐
- 每月有一定免费 tokens
- 适合轻度用户

### 3. 本地运行（高级）
- 使用 Ollama 在本地运行开源模型
- 无需 API Key，完全免费
- 需要较强的硬件（8GB+ RAM）

**本地配置示例**（Ollama）:
```
API 地址: http://localhost:11434/v1/chat/completions
API Key: 任意字符串（如 "ollama"）
模型: qwen2.5:14b
```

---

## 🐛 故障排除

### Q: 提示 "API 请求失败: 401"
**A**: API Key 无效或过期
- 检查 Key 是否正确复制
- 确认账户未欠费
- 重新生成新 Key

### Q: 提示 "API 请求失败: 429"
**A**: 超出速率限制
- 等待几分钟后重试
- 降低使用频率
- 升级到更高套餐

### Q: 提示 "API 请求失败: 500"
**A**: 服务器错误
- 检查服务商状态页面
- 稍后重试
- 联系技术支持

### Q: 响应很慢（>30秒）
**A**: 网络问题或服务器负载高
- 检查网络连接
- 尝试更换 API 服务商
- 使用国内服务（如 SiliconFlow）

### Q: 回复质量差
**A**: 可能是模型问题
- 切换到 GPT-4
- 检查 prompt 设置
- 确保聊天记录清晰

---

## 🔧 高级配置

### 修改模型

编辑 `ReplyGenerator.java` 第 44 行：
```java
requestBody.addProperty("model", "gpt-4-turbo-preview");
```

可选模型：
- `gpt-4-turbo-preview` (GPT-4 Turbo，推荐)
- `gpt-4` (GPT-4 标准版)
- `gpt-3.5-turbo` (快速且便宜)
- `claude-3-opus` (通过 OpenRouter)
- 其他支持模型

### 修改温度（创造性）

编辑 `ReplyGenerator.java` 第 45 行：
```java
requestBody.addProperty("temperature", 0.8);
```

- **0.0-0.3**: 非常保守，几乎确定性
- **0.5-0.7**: 平衡（推荐）
- **0.8-1.0**: 更有创意，可能不稳定
- **>1.0**: 非常随机，不推荐

### 修改最大 token

在 `requestBody` 中添加：
```java
requestBody.addProperty("max_tokens", 500);
```

---

## 📊 服务商对比表

| 特性 | OpenAI | OpenRouter | SiliconFlow | 本地 Ollama |
|------|--------|------------|-------------|-------------|
| **设置难度** | ⭐⭐ | ⭐ | ⭐ | ⭐⭐⭐⭐ |
| **稳定性** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐ |
| **速度** | ⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ |
| **价格** | 中等 | 便宜 | 便宜 | 免费 |
| **模型选择** | 多 | 很多 | 中等 | 很多 |
| **国内访问** | ❌ | ✅ | ✅ | ✅ |
| **支付方式** | 信用卡 | 多样 | 支付宝 | 无需 |
| **推荐度** | ⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐ |

---

## 🎯 推荐配置

### 新手入门
```
服务商: OpenRouter
模型: gpt-3.5-turbo
温度: 0.7
适合: 测试和学习
```

### 日常使用
```
服务商: SiliconFlow
模型: Qwen-14B-Chat
温度: 0.7
适合: 大多数场景
```

### 高质量需求
```
服务商: OpenAI
模型: gpt-4-turbo-preview
温度: 0.8
适合: 重要场合、商务沟通
```

### 隐私优先
```
服务商: 本地 Ollama
模型: qwen2.5:14b
温度: 0.7
适合: 敏感信息、离线使用
```

---

## 📞 获取帮助

- **OpenAI 支持**: https://help.openai.com/
- **OpenRouter 社区**: https://discord.gg/openrouter
- **SiliconFlow 文档**: https://docs.siliconflow.cn/
- **项目 Issues**: https://github.com/...

---

## 🔄 更新日志

- **v1.0** (2026-04-04): 初始版本，支持 OpenAI 格式 API

---

祝你使用愉快！如有问题欢迎反馈。💪
