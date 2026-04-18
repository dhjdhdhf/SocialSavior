package com.socialsavior;

import android.Manifest;
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.graphics.PixelFormat;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import java.util.List;

public class FloatingService extends Service {

    private static final String TAG = "FloatingService";
    private static final int SCREENSHOT_REQUEST_CODE = 2001;

    private WindowManager windowManager;
    private View floatingView;
    private View replyPanel;
    private WindowManager.LayoutParams floatingParams;
    private ClipboardManager clipboardManager;
    private ReplyGenerator replyGenerator;
    private ApiManager apiManager;
    private WindowManager.LayoutParams replyParams;

    /** 截图相关 */
    private ScreenshotService screenshotService;
    private boolean isBoundToScreenshot = false;
    private boolean isCapturing = false;

    private final ServiceConnection screenshotConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            ScreenshotService.LocalBinder binder = (ScreenshotService.LocalBinder) service;
            screenshotService = binder.getService();
            screenshotService.setCallback(new ScreenshotService.ScreenshotCallback() {
                @Override
                public void onScreenshotReady(byte[] jpegBytes) {
                    isCapturing = false;
                    Log.d(TAG, "Screenshot ready, sending to vision model");
                    // 截图识别使用用户在设置中配置的模型，或者指定一个默认视觉模型
                    String visionModel = apiManager.getModel();
                    if (visionModel == null || visionModel.isEmpty()) {
                        visionModel = "qwen/qwen-2-vl-72b-instruct";
                    }
                    replyGenerator.generateRepliesFromScreenshot(
                            apiManager.getApiUrl(),
                            apiManager.getApiKey(),
                            visionModel,
                            apiManager.getRole(),
                            jpegBytes,
                            new ReplyGenerator.ReplyCallback() {
                                @Override
                                public void onRepliesGenerated(List<ReplyGenerator.ReplyOption> replies) {
                                    mainHandler.post(() -> updateReplyPanel(replies));
                                }
                                @Override
                                public void onError(String error) {
                                    Log.e(TAG, "Vision model error: " + error);
                                    mainHandler.post(() -> updateErrorPanel(error));
                                }
                            }, apiManager);
                }

                @Override
                public void onScreenshotError(String error) {
                    Log.e(TAG, "Screenshot error: " + error);
                    mainHandler.post(() -> updateErrorPanel(error));
                }
            });
            // 绑定成功后授权结果已通过 startScreenshotService 传入
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            screenshotService = null;
        }
    };

    /** Android 11+ 无障碍截图回调 */
    private final AccessibilityScreenshotService.ScreenshotCallback accessibilityCallback = new AccessibilityScreenshotService.ScreenshotCallback() {
        @Override
        public void onScreenshotTriggered() {
            Log.d(TAG, "Accessibility screenshot triggered, waiting for file...");
            mainHandler.postDelayed(() -> {
                byte[] jpeg = ScreenshotHelper.getLastScreenshotAsJpeg(FloatingService.this);
                if (jpeg != null) {
                    String visionModel = apiManager.getModel();
                    if (visionModel == null || visionModel.isEmpty()) {
                        visionModel = "qwen/qwen-2-vl-72b-instruct";
                    }
                    replyGenerator.generateRepliesFromScreenshot(
                            apiManager.getApiUrl(),
                            apiManager.getApiKey(),
                            visionModel,
                            apiManager.getRole(),
                            jpeg,
                            new ReplyGenerator.ReplyCallback() {
                                @Override
                                public void onRepliesGenerated(List<ReplyGenerator.ReplyOption> replies) {
                                    mainHandler.post(() -> updateReplyPanel(replies));
                                }
                                @Override
                                public void onError(String error) {
                                    Log.e(TAG, "Vision model error: " + error);
                                    mainHandler.post(() -> updateErrorPanel(error));
                                }
                            }, apiManager);
                } else {
                    mainHandler.post(() -> updateErrorPanel("读取截图失败，请检查存储权限"));
                }
            }, 500);
        }

        @Override
        public void onError(String error) {
            Log.e(TAG, "Accessibility screenshot error: " + error);
            mainHandler.post(() -> updateErrorPanel(error));
        }
    };

    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "onCreate");
        try {
            createNotificationChannel();
            showNotification();
            initFloatingView();
            clipboardManager = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            replyGenerator = new ReplyGenerator();
            apiManager = new ApiManager(this);
            Log.d(TAG, "onCreate done");
        } catch (Exception e) {
            Log.e(TAG, "onCreate failed", e);
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "floating_service_channel",
                    "社恐救星悬浮窗",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("社恐救星悬浮窗服务");
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    private void showNotification() {
        Notification notification = new NotificationCompat.Builder(this, "floating_service_channel")
                .setContentTitle("社恐救星运行中")
                .setContentText("点击悬浮窗生成高情商回复")
                .setSmallIcon(R.drawable.ic_notification)
                .setOngoing(true)
                .build();
        startForeground(1, notification);
    }

    private void initFloatingView() {
        Log.d(TAG, "initFloatingView start");
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        floatingView = LayoutInflater.from(this).inflate(R.layout.floating_button, null);
        Log.d(TAG, "inflate done");

        floatingParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ?
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY :
                        WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL |
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
        );

        floatingParams.gravity = Gravity.TOP | Gravity.START;
        floatingParams.x = 0;
        floatingParams.y = 100;

        windowManager.addView(floatingView, floatingParams);
        Log.d(TAG, "addView done");

        final int TOUCH_SLOP = ViewConfiguration.get(this).getScaledTouchSlop();
        final int[] capturedPos = { 0, 0 };
        final float[] capturedTouch = { 0f, 0f };
        final boolean[] hasDragged = { false };
        final int screenHeight = getResources().getDisplayMetrics().heightPixels;

        // 对整个悬浮窗设置拖动
        final View dragHandle = floatingView.findViewById(R.id.floatingContainer);
        if (dragHandle != null) {
            dragHandle.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            capturedPos[0] = floatingParams.x;
                            capturedPos[1] = floatingParams.y;
                            capturedTouch[0] = event.getRawX();
                            capturedTouch[1] = event.getRawY();
                            hasDragged[0] = false;
                            floatingView.setAlpha(0.7f);
                            return false;

                        case MotionEvent.ACTION_MOVE:
                            int dx = (int) (event.getRawX() - capturedTouch[0]);
                            int dy = (int) (event.getRawY() - capturedTouch[1]);
                            if (!hasDragged[0] && (Math.abs(dx) > TOUCH_SLOP || Math.abs(dy) > TOUCH_SLOP)) {
                                hasDragged[0] = true;
                            }
                            if (hasDragged[0]) {
                                floatingParams.x = capturedPos[0] + dx;
                                floatingParams.y = capturedPos[1] + dy;
                                windowManager.updateViewLayout(floatingView, floatingParams);
                            }
                            return hasDragged[0];

                        case MotionEvent.ACTION_UP:
                        case MotionEvent.ACTION_CANCEL:
                            floatingView.setAlpha(1.0f);
                            boolean closed = false;
                            if (hasDragged[0] && floatingParams.y > screenHeight - 350) {
                                // 拖到底部关闭
                                stopSelf();
                                closed = true;
                            }
                            hasDragged[0] = false;
                            return !closed;
                    }
                    return false;
                }
            });
        }

        // 💬 文字回复按钮
        View btnGenerate = floatingView.findViewById(R.id.btnGenerate);
        if (btnGenerate != null) {
            btnGenerate.setOnClickListener(v -> {
                Log.d(TAG, "btnGenerate clicked");
                if (!hasDragged[0]) handleGenerateReply();
            });
        }

        // 📸 截图识别按钮
        View btnScreenshot = floatingView.findViewById(R.id.btnScreenshot);
        if (btnScreenshot != null) {
            btnScreenshot.setOnClickListener(v -> {
                Log.d(TAG, "btnScreenshot clicked");
                if (!hasDragged[0]) handleScreenshotReply();
            });
        }

        Log.d(TAG, "initFloatingView done");
    }

    // ==================== 文字回复（复制剪贴板） ====================

    private void handleGenerateReply() {
        Log.d(TAG, "handleGenerateReply start");
        mainHandler.post(() -> {
            try {
                showReplyPanelForClipboard();
            } catch (Exception e) {
                Log.e(TAG, "handleGenerateReply exception", e);
                Toast.makeText(FloatingService.this,
                        "发生错误: " + e.getClass().getSimpleName() + ": " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showReplyPanelForClipboard() {
        if (replyPanel != null) {
            try { windowManager.removeView(replyPanel); } catch (Exception ignored) { }
            replyPanel = null;
        }

        replyPanel = LayoutInflater.from(this).inflate(R.layout.reply_panel, null);

        replyParams = new WindowManager.LayoutParams(
                (int) (getResources().getDisplayMetrics().widthPixels * 0.9),
                WindowManager.LayoutParams.WRAP_CONTENT,
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ?
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY :
                        WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL |
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
        );
        replyParams.gravity = Gravity.CENTER;

        windowManager.addView(replyPanel, replyParams);
        Log.d(TAG, "replyPanel added WITHOUT FLAG_NOT_FOCUSABLE (to gain focus)");

        replyPanel.post(() -> {
            String chatHistory = getChatFromClipboard();
            Log.d(TAG, "clipboard read: " + (chatHistory == null ? "null" :
                    chatHistory.substring(0, Math.min(50, chatHistory.length()))));

            replyParams.flags |= WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
            windowManager.updateViewLayout(replyPanel, replyParams);
            Log.d(TAG, "FLAG_NOT_FOCUSABLE restored for back button");

            if (chatHistory == null || chatHistory.trim().isEmpty()) {
                if (replyPanel != null) {
                    try { windowManager.removeView(replyPanel); } catch (Exception ignored) { }
                    replyPanel = null;
                }
                Toast.makeText(FloatingService.this, "请先复制聊天记录", Toast.LENGTH_LONG).show();
                return;
            }

            setupReplyPanelUI();
            startApiCall(chatHistory);
        });
    }

    private String getChatFromClipboard() {
        try {
            if (clipboardManager != null && clipboardManager.hasPrimaryClip()) {
                ClipData clipData = clipboardManager.getPrimaryClip();
                if (clipData != null && clipData.getItemCount() > 0) {
                    CharSequence text = clipData.getItemAt(0).getText();
                    if (text != null) return text.toString();
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "clipboard read failed", e);
        }
        return null;
    }

    // ==================== 截图识别 ====================

    /** 保存截图授权结果，等 ScreenshotRequestActivity 传回后使用 */
    private int pendingResultCode = 0;
    private Intent pendingData = null;

    private void handleScreenshotReply() {
        Log.d(TAG, "handleScreenshotReply start");
        if (isCapturing) {
            Toast.makeText(this, "正在截图中...", Toast.LENGTH_SHORT).show();
            return;
        }

        // Android 11+ 优先使用无障碍截图
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (AccessibilityScreenshotService.instance == null) {
                mainHandler.post(() -> {
                    Toast.makeText(this, "请在【设置-无障碍】中开启社恐救星服务", Toast.LENGTH_LONG).show();
                    try {
                        Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                    } catch (Exception e) {
                        Log.e(TAG, "Open accessibility settings failed", e);
                    }
                });
                return;
            }

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                mainHandler.post(() -> {
                    Toast.makeText(this, "请授予读取相册权限以读取截图", Toast.LENGTH_LONG).show();
                    // 悬浮窗中无法直接 requestPermissions，这里可以尝试跳转到设置或提示用户在主界面授予
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    intent.setData(Uri.parse("package:" + getPackageName()));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                });
                return;
            }

            isCapturing = true;
            showScreenshotLoadingPanel();
            AccessibilityScreenshotService.instance.triggerScreenshot(accessibilityCallback);
            return;
        }

        // 降级方案：使用 MediaProjection（会弹窗）
        Intent intent = new Intent(this, ScreenshotRequestActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }

    /**
     * 接收来自 ScreenshotRequestActivity 的授权结果
     */
    public void onProjectionResult(int resultCode, Intent data) {
        if (resultCode != Activity.RESULT_OK || data == null) {
            Log.w(TAG, "MediaProjection denied");
            Toast.makeText(this, "截图权限被拒绝", Toast.LENGTH_SHORT).show();
            return;
        }
        pendingResultCode = resultCode;
        pendingData = data;
        startScreenshotService();
    }

    private void startScreenshotService() {
        // 先绑定 ScreenshotService
        Intent bindIntent = new Intent(this, ScreenshotService.class);
        bindService(bindIntent, screenshotConnection, Context.BIND_AUTO_CREATE);

        // 同时作为前台服务启动（传入授权结果）
        Intent startIntent = new Intent(this, ScreenshotService.class);
        startIntent.putExtra("resultCode", pendingResultCode);
        startIntent.putExtra("data", pendingData);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(startIntent);
        } else {
            startService(startIntent);
        }

        // 显示加载面板
        showScreenshotLoadingPanel();

        // 延迟等绑定完成后再调用 capture
        mainHandler.postDelayed(() -> {
            if (screenshotService != null) {
                screenshotService.startCapture(pendingResultCode, pendingData);
            } else {
                isCapturing = false;
                mainHandler.post(() -> updateErrorPanel("截图服务启动失败"));
            }
        }, 500);
    }

    private void showScreenshotLoadingPanel() {
        isCapturing = true;
        mainHandler.post(() -> {
            if (replyPanel != null) {
                try { windowManager.removeView(replyPanel); } catch (Exception ignored) { }
                replyPanel = null;
            }
            replyPanel = LayoutInflater.from(this).inflate(R.layout.reply_panel, null);
            replyParams = new WindowManager.LayoutParams(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.9),
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ?
                            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY :
                            WindowManager.LayoutParams.TYPE_PHONE,
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL |
                            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT
            );
            replyParams.gravity = Gravity.CENTER;
            windowManager.addView(replyPanel, replyParams);
            replyParams.flags |= WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
            windowManager.updateViewLayout(replyPanel, replyParams);

            TextView txtStatus = replyPanel.findViewById(R.id.txtStatus);
            ProgressBar progressBar = replyPanel.findViewById(R.id.progressBar);
            if (txtStatus != null) txtStatus.setText("正在截屏识别（约5-15秒）...");
            if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

            TextView btnClose = replyPanel.findViewById(R.id.btnClose);
            if (btnClose != null) {
                btnClose.setOnClickListener(v -> {
                    resetScreenshotState();
                });
            }
        });
    }

    private void resetScreenshotState() {
        isCapturing = false;
        if (replyPanel != null) {
            try { windowManager.removeView(replyPanel); } catch (Exception ignored) { }
            replyPanel = null;
        }
        Log.d(TAG, "Screenshot state reset");
    }

    // ==================== 面板 UI ====================

    private void setupReplyPanelUI() {
        if (replyPanel == null) return;
        TextView txtStatus = replyPanel.findViewById(R.id.txtStatus);
        ProgressBar progressBar = replyPanel.findViewById(R.id.progressBar);
        if (txtStatus != null) txtStatus.setText("正在生成（约2-8秒）...");
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

        TextView btnClose = replyPanel.findViewById(R.id.btnClose);
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> {
                try { windowManager.removeView(replyPanel); } catch (Exception ignored) { }
                replyPanel = null;
            });
        }
    }

    private void startApiCall(String chatHistory) {
        String apiUrl = apiManager.getApiUrl();
        String apiKey = apiManager.getApiKey();
        String model = apiManager.getModel();
        Log.d(TAG, "API: " + apiUrl + " model: " + model);

        replyGenerator.generateReplies(apiUrl, apiKey, model, apiManager.getRole(), chatHistory, new ReplyGenerator.ReplyCallback() {
            @Override
            public void onRepliesGenerated(List<ReplyGenerator.ReplyOption> replies) {
                mainHandler.post(() -> updateReplyPanel(replies));
            }

            @Override
            public void onError(String error) {
                mainHandler.post(() -> updateErrorPanel(error));
            }
        }, apiManager);
    }

    private void updateReplyPanel(List<ReplyGenerator.ReplyOption> replies) {
        if (replyPanel == null) return;
        try {
            ProgressBar progressBar = replyPanel.findViewById(R.id.progressBar);
            if (progressBar != null) progressBar.setVisibility(View.GONE);

            LinearLayout container = replyPanel.findViewById(R.id.replyContainer);
            if (container == null) return;
            container.removeAllViews();

            for (ReplyGenerator.ReplyOption option : replies) {
                View replyView = LayoutInflater.from(this).inflate(R.layout.reply_item, null);
                TextView txtContent = replyView.findViewById(R.id.txtContent);
                if (txtContent != null) txtContent.setText(option.content != null ? option.content : "");

                View btnView = replyView.findViewById(R.id.btnCopy);
                if (btnView instanceof Button) {
                    Button btnCopy = (Button) btnView;
                    String contentToCopy = option.content != null ? option.content : "";
                    btnCopy.setOnClickListener(v -> {
                        clipboardManager.setPrimaryClip(ClipData.newPlainText("回复", contentToCopy));
                        Toast.makeText(FloatingService.this, "已复制", Toast.LENGTH_SHORT).show();
                    });
                }
                container.addView(replyView);
            }
        } catch (Exception e) {
            Log.e(TAG, "updateReplyPanel exception", e);
        }
    }

    private void updateErrorPanel(String error) {
        if (replyPanel == null) return;
        try {
            ProgressBar progressBar = replyPanel.findViewById(R.id.progressBar);
            if (progressBar != null) progressBar.setVisibility(View.GONE);

            TextView txtStatus = replyPanel.findViewById(R.id.txtStatus);
            if (txtStatus != null) {
                txtStatus.setText(error);
                txtStatus.setTextColor(0xFFFF0000);
            }
            
            TextView btnClose = replyPanel.findViewById(R.id.btnClose);
            if (btnClose != null) {
                btnClose.setOnClickListener(v -> {
                    resetScreenshotState();
                });
            }
        } catch (Exception e) {
            Log.e(TAG, "updateErrorPanel exception", e);
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onStartCommand(intent, flags, startId);
        if (intent != null && "com.socialsavior.SCREENSHOT_RESULT".equals(intent.getAction())) {
            int resultCode = intent.getIntExtra("resultCode", Activity.RESULT_CANCELED);
            Intent data = intent.getParcelableExtra("data");
            Log.d(TAG, "onStartCommand: received screenshot result=" + resultCode);
            onProjectionResult(resultCode, data);
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (floatingView != null) {
            try { windowManager.removeView(floatingView); } catch (Exception ignored) { }
        }
        if (replyPanel != null) {
            try { windowManager.removeView(replyPanel); } catch (Exception ignored) { }
        }
        if (isBoundToScreenshot) {
            try { unbindService(screenshotConnection); } catch (Exception ignored) { }
        }
    }
}
