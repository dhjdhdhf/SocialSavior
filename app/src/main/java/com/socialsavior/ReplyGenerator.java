package com.socialsavior;

import android.util.Base64;
import android.util.Log;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ReplyGenerator {

    private static final String TAG = "ReplyGenerator";
    private final OkHttpClient client;
    private final Gson gson;

    public ReplyGenerator() {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)    // 连接超时 10s
                .readTimeout(60, TimeUnit.SECONDS)        // 读取超时 60s（文本请求）
                .writeTimeout(15, TimeUnit.SECONDS)       // 写入超时 15s
                .build();
        this.gson = new Gson();
    }

    public interface ReplyCallback {
        void onRepliesGenerated(List<ReplyOption> replies);
        void onError(String error);
    }

    public void generateReplies(String apiUrl, String apiKey, String model,
                                String role, String chatHistory, ReplyCallback callback, ApiManager apiManager) {
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", model);
        requestBody.addProperty("temperature", 0.5);  // 降低到0.5，速度和稳定性平衡
        requestBody.addProperty("max_tokens", 120);   // 极限降低到120，只要3句短回复
        requestBody.addProperty("top_p", 0.85);        // 限制采样范围，加快生成

        JsonArray messages = new JsonArray();

        String rolePrompt = apiManager.getPrompt(role);
        if (rolePrompt == null || rolePrompt.isEmpty()) {
            rolePrompt = getSystemPrompt(role);
        }

        JsonObject systemMsg = new JsonObject();
        systemMsg.addProperty("role", "system");
        systemMsg.addProperty("content", rolePrompt);
        messages.add(systemMsg);

        // 精简 user message，减少 token
        JsonObject userMsg = new JsonObject();
        userMsg.addProperty("role", "user");
        userMsg.addProperty("content", truncateChat(chatHistory, 500));  // 截断聊天历史
        messages.add(userMsg);

        requestBody.add("messages", messages);

        Request request = new Request.Builder()
                .url(apiUrl.endsWith("/chat/completions") ? apiUrl : apiUrl + "/chat/completions")
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", "Bearer " + apiKey)
                .post(RequestBody.create(
                        gson.toJson(requestBody),
                        MediaType.parse("application/json; charset=utf-8")))
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "API call failed", e);
                callback.onError("网络请求失败: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    String respBody = response.body() != null ? response.body().string() : "";
                    callback.onError("请求失败 " + response.code() + ": " + respBody);
                    return;
                }

                try {
                    String responseBody = response.body().string();
                    JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();
                    String content = jsonResponse.getAsJsonArray("choices")
                            .get(0).getAsJsonObject()
                            .getAsJsonObject("message")
                            .get("content").getAsString();

                    List<ReplyOption> replies = parseReplies(content);
                    callback.onRepliesGenerated(replies);
                } catch (Exception e) {
                    Log.e(TAG, "Parse error", e);
                    callback.onError("解析失败: " + e.getMessage());
                }
            }
        });
    }

    /**
     * 截图识别：将截图 bitmap 转为 base64，调用视觉模型分析聊天内容并生成回复
     */
    public void generateRepliesFromScreenshot(String apiUrl, String apiKey, String model,
                                              String role, byte[] jpegBytes, ReplyCallback callback, ApiManager apiManager) {
        String base64Image = Base64.encodeToString(jpegBytes, Base64.NO_WRAP);

        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", model);
        requestBody.addProperty("temperature", 0.5);  // 降低到0.5，速度优先
        requestBody.addProperty("max_tokens", 120);   // 极限降低到120
        requestBody.addProperty("max_completion_tokens", 120); // OpenRouter 兼容
        requestBody.addProperty("top_p", 0.85);        // 限制采样范围

        JsonArray messages = new JsonArray();

        String rolePrompt = apiManager.getPrompt(role);
        if (rolePrompt == null || rolePrompt.isEmpty()) {
            rolePrompt = getSystemPrompt(role);
        }

        JsonObject systemMsg = new JsonObject();
        systemMsg.addProperty("role", "system");
        systemMsg.addProperty("content", rolePrompt);
        messages.add(systemMsg);

        // 构建 multimodal user message: text + image_url(base64)
        JsonObject userMsg = new JsonObject();
        userMsg.addProperty("role", "user");

        JsonArray contentParts = new JsonArray();

        JsonObject textPart = new JsonObject();
        textPart.addProperty("type", "text");
        textPart.addProperty("text", 
            "你是一名高情商聊天助手。这是一张微信/社交软件的聊天截图。\n" +
            "请严格按照以下步骤处理：\n" +
            "1. 【区分角色】：根据气泡位置（通常左侧是对方，右侧是我）理清对话逻辑。\n" +
            "2. 【锁定目标】：只关注对方（左侧）发送的**最后一句**消息。\n" +
            "3. 【忽略干扰】：忽略截图顶部的时间、状态栏，以及我自己（右侧）已经发出的回复。\n" +
            "4. 【生成回复】：针对对方的最后一句话，生成3个不同风格的高情商回复。\n\n" +
            "【输出要求】：\n" +
            "- 极度口语化，像真人打字，严禁说教。\n" +
            "- 直接输出3行文本，不要包含任何分析过程、JSON格式或Markdown标记。\n" +
            "- 每行不超过20个字。");
        contentParts.add(textPart);

        JsonObject imagePart = new JsonObject();
        imagePart.addProperty("type", "image_url");
        JsonObject imageUrlObj = new JsonObject();
        imageUrlObj.addProperty("url", "data:image/jpeg;base64," + base64Image);
        imagePart.add("image_url", imageUrlObj);
        contentParts.add(imagePart);

        userMsg.add("content", contentParts);
        messages.add(userMsg);

        requestBody.add("messages", messages);

        String requestUrl = apiUrl.endsWith("/chat/completions") ? apiUrl : apiUrl + "/chat/completions";
        Request request = new Request.Builder()
                .url(requestUrl)
                .addHeader("Content-Type", "application/json")
                .addHeader("Authorization", "Bearer " + apiKey)
                .post(RequestBody.create(
                        gson.toJson(requestBody),
                        MediaType.parse("application/json; charset=utf-8")))
                .build();

        client.newBuilder()
                .readTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build()
                .newCall(request).enqueue(new Callback() {
                    @Override
                    public void onFailure(Call call, IOException e) {
                        Log.e(TAG, "Screenshot API call failed", e);
                        callback.onError("网络请求失败: " + e.getMessage());
                    }

                    @Override
                    public void onResponse(Call call, Response response) throws IOException {
                        if (!response.isSuccessful()) {
                            String respBody = response.body() != null ? response.body().string() : "";
                            Log.e(TAG, "Screenshot API error response: " + respBody);
                            callback.onError("请求失败 " + response.code() + ": " + respBody);
                            return;
                        }
                        try {
                            String responseBody = response.body().string();
                            JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();
                            if (jsonResponse.has("error")) {
                                String errorMsg = jsonResponse.getAsJsonObject("error").get("message").getAsString();
                                callback.onError("API 错误: " + errorMsg);
                                return;
                            }
                            String content = jsonResponse.getAsJsonArray("choices")
                                    .get(0).getAsJsonObject()
                                    .getAsJsonObject("message")
                                    .get("content").getAsString();
                            List<ReplyOption> replies = parseReplies(content);
                            callback.onRepliesGenerated(replies);
                        } catch (Exception e) {
                            Log.e(TAG, "Screenshot parse error", e);
                            callback.onError("解析失败: " + e.getMessage());
                        }
                    }
                });
    }

    private String getSystemPrompt(String role) {
        String baseRule = "你是微信高情商回复助手。收到聊天内容后，在内心完成情绪/意图/风险分析，立即生成3句不同风格的回复。\n" +
                "【绝对禁止】输出任何分析过程、潜台词、风险等级、JSON格式、markdown标记、序号、思考标签。\n" +
                "【只输出】3行纯文本，每行一个回复，每行不超过20字。\n" +
                "【要求】极度口语化，使用微信常用语，严禁说教和机器味。\n";

        String roleDesc;
        switch (role) {
            case "colleague":
                roleDesc = "\n【角色：职场老油条】\n" +
                    "• 内心分析：判断是否涉及甩锅、Deadline、责任归属。下班时间思考如何委婉拖延。\n" +
                    "• 输出风格：不卑不亢，得体有分寸。可用'哈~'、'收到👌'、'稍等我看下'。\n" +
                    "• 禁忌：不说'您好'这种生疏词，不涉及私人话题，不过度谄媚。";
                break;
            case "lover":
                roleDesc = "\n【角色：恋爱军师】\n" +
                    "• 内心分析：判断对方是撒娇、试探、真生气还是分享欲。情绪类消息优先级最高。\n" +
                    "• 输出风格：甜蜜宠溺，带语气词'呀''呢''嘛''~'，提供情绪支撑。\n" +
                    "• 禁忌：严禁直男/直女式说教，不冷淡、不敷衍，避免'嗯''哦'冷场。";
                break;
            case "friend":
                roleDesc = "\n【角色：死党/嘴替】\n" +
                    "• 内心分析：判断是需要一起吐槽、一起嗨，还是可以随意敷衍。能量匹配对方情绪。\n" +
                    "• 输出风格：极度随意，接梗，同仇敌忾。可以互损、用缩写、网络流行语、感叹号。\n" +
                    "• 禁忌：严禁'你好''请问''很高兴听到'，不要长篇大论，不客套。";
                break;
            default:
                roleDesc = "\n【角色：社交距离大师】\n" +
                    "• 内心分析：快速判断对方是想借钱、拉票、砍一刀、还是单纯诈尸。\n" +
                    "• 输出风格：温和亲切，公事公办，用最短字数表达'已阅'但'不想深聊'。\n" +
                    "• 禁忌：不过分热情，不被纠缠，不回废话，不使用完整句子结构。";
                break;
        }

        return baseRule + roleDesc;
    }

    private List<ReplyOption> parseReplies(String content) {
        List<ReplyOption> replies = new ArrayList<>();
        try {
            String cleaned = content.trim();

            // 去掉 GLM 思考模型常见的思考标签
            cleaned = cleaned.replaceAll("<\\|begin_of_box\\|>", "");
            cleaned = cleaned.replaceAll("<\\|end_of_box\\|>", "");

            // 去掉 markdown 代码块包裹
            if (cleaned.startsWith("```")) {
                int firstNewline = cleaned.indexOf('\n');
                if (firstNewline > 0) {
                    cleaned = cleaned.substring(firstNewline + 1);
                }
            }
            if (cleaned.endsWith("```")) {
                cleaned = cleaned.substring(0, cleaned.lastIndexOf("```"));
            }
            cleaned = cleaned.trim();

            // 尝试解析 JSON (兼容旧格式)
            if (cleaned.startsWith("{")) {
                JsonObject json = JsonParser.parseString(cleaned).getAsJsonObject();
                if (json.has("replies")) {
                    JsonArray replyArray = json.getAsJsonArray("replies");
                    for (int i = 0; i < replyArray.size(); i++) {
                        JsonObject replyObj = replyArray.get(i).getAsJsonObject();
                        ReplyOption option = new ReplyOption();
                        option.content = replyObj.get("content").getAsString().trim();
                        replies.add(option);
                    }
                    return replies;
                }
            }

            // 主流逻辑：按行分割 (新格式：3行文本)
            String[] lines = cleaned.split("\n");
            for (String line : lines) {
                line = line.trim();
                // 过滤掉空行和明显的非回复内容（如序号、标点）
                if (line.length() > 1 && !line.matches("^[0-9\\.\\-\\*]+$") && !line.startsWith("{")) {
                    ReplyOption option = new ReplyOption();
                    // 去掉可能存在的序号 1. 2. 3.
                    option.content = line.replaceAll("^[0-9]+[.、]\\s*", "").trim();
                    replies.add(option);
                    if (replies.size() >= 3) break;
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Parse error, using raw fallback", e);
        }

        // 最终兜底：如果解析失败，把整段当做一个回复
        if (replies.isEmpty()) {
            ReplyOption option = new ReplyOption();
            option.content = content.length() > 50 ? content.substring(0, 50) + "..." : content;
            replies.add(option);
        }
        return replies;
    }

    /**
     * 截断聊天历史，只保留最后 maxChars 个字符
     * 减少 token 数量，加快模型响应
     */
    private String truncateChat(String chat, int maxChars) {
        if (chat == null || chat.length() <= maxChars) {
            return chat != null ? chat : "";
        }
        // 保留最后 maxChars 个字符
        return "...（前文省略）" + chat.substring(chat.length() - maxChars);
    }

    public static class ReplyOption {
        public String content;
    }
}
