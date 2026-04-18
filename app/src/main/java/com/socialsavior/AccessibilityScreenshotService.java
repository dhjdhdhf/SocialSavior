package com.socialsavior;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Build;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import androidx.annotation.RequiresApi;

import java.util.List;

public class AccessibilityScreenshotService extends AccessibilityService {

    private static final String TAG = "AccessibilityScreenshot";
    public static AccessibilityScreenshotService instance;

    public interface ScreenshotCallback {
        void onScreenshotTriggered();
        void onError(String error);
    }

    private ScreenshotCallback currentCallback;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        Log.d(TAG, "onServiceConnected");
        instance = this;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
    }

    @Override
    public void onInterrupt() {
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        instance = null;
    }

    /**
     * 触发截图：通过模拟同时按下【音量减小】和【电源键】（不同机型可能不同）
     * 或者调用系统的截图手势/Intent。
     * 
     * 最通用的方法是触发系统截图 Intent: "android.intent.action.CAPTURE_SCREENSHOT" (API 34+)
     * 或者使用 gestures 模拟长按电源键+音量键（太复杂且机型差异大）。
     * 
     * 这里我们尝试一种更稳妥的方式：如果系统支持，使用 system service 截图（需要 root 或 system app）。
     * 对于普通 App，最简单的还是触发系统的“截图按钮”（如果状态栏有的话）或者通过快捷键。
     * 
     * 实际上，AccessibilityService 直接触发截图最稳妥的方式是：
     * 1. 模拟按下【Home】键（进入桌面）
     * 2. 模拟按下【Power】+【Volume Down】（大部分手机通用）
     * 
     * 但由于模拟 Power 键在 AccessibilityService 中通常被禁用，我们改用：
     * **发送系统广播或 Intent**：部分定制 ROM 支持。
     * 
     * 最终方案：
     * 我们尝试调用 `performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT)`。
     * 这是 Android 11 (API 30) 引入的原生无障碍截图功能！
     */
    @RequiresApi(api = Build.VERSION_CODES.R)
    public void triggerScreenshot(ScreenshotCallback callback) {
        Log.d(TAG, "triggerScreenshot");
        this.currentCallback = callback;
        
        if (performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT)) {
            Log.d(TAG, "Screenshot action performed");
            // 等待系统处理截图并保存到相册，然后我们读取最新截图
            // 由于 performGlobalAction 是异步的，我们无法直接获取 Bitmap
            // 这里我们假设用户授权了存储权限，我们在回调中读取最新截图
            if (callback != null) {
                callback.onScreenshotTriggered();
            }
        } else {
            Log.e(TAG, "Failed to perform screenshot action");
            if (callback != null) {
                callback.onError("截图失败：设备不支持无障碍截图或非 Android 11+");
            }
        }
    }
}
