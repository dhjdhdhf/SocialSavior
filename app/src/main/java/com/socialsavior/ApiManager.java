package com.socialsavior;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKeys;

import java.io.IOException;
import java.security.GeneralSecurityException;

public class ApiManager {
    
    private static final String PREFS_NAME = "api_settings";
    private static final String KEY_API_URL = "api_url";
    private static final String KEY_API_KEY = "api_key";
    private static final String KEY_MODEL = "model_name";
    private static final String KEY_ROLE = "role_type";
    private static final String KEY_ENCRYPTED = "encrypted_";
    private static final String KEY_PROMPT_LOVER = "prompt_lover";
    private static final String KEY_PROMPT_COLLEAGUE = "prompt_colleague";
    private static final String KEY_PROMPT_FRIEND = "prompt_friend";
    private static final String KEY_PROMPT_DEFAULT = "prompt_default";
    
    private static final String DEFAULT_API_URL = "https://dashscope.aliyuncs.com/compatible-mode/v1";
    private static final String DEFAULT_MODEL = "qwen3.5-flash";
    
    private Context context;
    private SharedPreferences prefs;

    public ApiManager(Context context) {
        this.context = context;
        this.prefs = getEncryptedPrefs();
    }

    private SharedPreferences getEncryptedPrefs() {
        try {
            String masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC);
            return EncryptedSharedPreferences.create(
                    KEY_ENCRYPTED + PREFS_NAME,
                    masterKeyAlias,
                    context,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
            // Fallback to regular SharedPreferences
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
    }

    public void saveApiUrl(String url) {
        prefs.edit().putString(KEY_API_URL, url).apply();
    }

    public String getApiUrl() {
        return prefs.getString(KEY_API_URL, DEFAULT_API_URL);
    }

    public void saveApiKey(String key) {
        prefs.edit().putString(KEY_API_KEY, key).apply();
    }

    public String getApiKey() {
        return prefs.getString(KEY_API_KEY, "");
    }

    public void saveModel(String model) {
        prefs.edit().putString(KEY_MODEL, model).apply();
    }

    public String getModel() {
        return prefs.getString(KEY_MODEL, DEFAULT_MODEL);
    }

    public void saveRole(String role) {
        prefs.edit().putString(KEY_ROLE, role).apply();
    }

    /** 返回角色值：default / friend / colleague / lover，默认 default */
    public String getRole() {
        return prefs.getString(KEY_ROLE, "default");
    }

    /** 根据角色 key 返回中文标签 */
    public static String getRoleLabel(String role) {
        if (role == null) return "默认";
        switch (role) {
            case "colleague": return "同事";
            case "lover": return "恋人";
            case "friend": return "朋友";
            default: return "默认";
        }
    }

    public void savePrompt(String role, String prompt) {
        String key;
        switch (role) {
            case "lover": key = KEY_PROMPT_LOVER; break;
            case "colleague": key = KEY_PROMPT_COLLEAGUE; break;
            case "friend": key = KEY_PROMPT_FRIEND; break;
            default: key = KEY_PROMPT_DEFAULT; break;
        }
        prefs.edit().putString(key, prompt).apply();
    }

    public String getPrompt(String role) {
        String key;
        switch (role) {
            case "lover": key = KEY_PROMPT_LOVER; break;
            case "colleague": key = KEY_PROMPT_COLLEAGUE; break;
            case "friend": key = KEY_PROMPT_FRIEND; break;
            default: key = KEY_PROMPT_DEFAULT; break;
        }
        return prefs.getString(key, null);
    }
}
