package com.socialsavior;

import android.Manifest;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.List;

public class MainActivity extends AppCompatActivity {
    
    private FrameLayout cardRoleDefault, cardRoleFriend, cardRoleColleague, cardRoleLover;
    private Button btnStartFloating;
    private ImageButton btnSettings;
    private static final int OVERLAY_PERMISSION_CODE = 1001;
    private static final int NOTIFICATION_PERMISSION_CODE = 1002;

    private ApiManager apiManager;
    private String[] roles = {"default", "friend", "colleague", "lover"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_new);
        
        apiManager = new ApiManager(this);
        initViews();
        setupListeners();
        checkPermissions();
        highlightSelectedRole();
    }

    private void initViews() {
        cardRoleDefault = findViewById(R.id.cardRoleDefault);
        cardRoleFriend = findViewById(R.id.cardRoleFriend);
        cardRoleColleague = findViewById(R.id.cardRoleColleague);
        cardRoleLover = findViewById(R.id.cardRoleLover);
        btnStartFloating = findViewById(R.id.btnStartFloating);
        btnSettings = findViewById(R.id.btnSettings);
    }

    private void setupListeners() {
        View.OnClickListener roleClickListener = v -> {
            String role = "default";
            if (v.getId() == R.id.cardRoleFriend) role = "friend";
            else if (v.getId() == R.id.cardRoleColleague) role = "colleague";
            else if (v.getId() == R.id.cardRoleLover) role = "lover";
            
            apiManager.saveRole(role);
            highlightSelectedRole();
        };

        cardRoleDefault.setOnClickListener(roleClickListener);
        cardRoleFriend.setOnClickListener(roleClickListener);
        cardRoleColleague.setOnClickListener(roleClickListener);
        cardRoleLover.setOnClickListener(roleClickListener);

        btnSettings.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, SettingsActivity.class));
        });

        btnStartFloating.setOnClickListener(v -> {
            if (checkAndRequestScreenshotPermissions()) {
                if (checkOverlayPermission()) {
                    startFloatingService();
                } else {
                    requestOverlayPermission();
                }
            }
        });
    }

    private void highlightSelectedRole() {
        int selectedResId = R.id.cardRoleDefault;
        String role = apiManager.getRole();
        if ("friend".equals(role)) selectedResId = R.id.cardRoleFriend;
        else if ("colleague".equals(role)) selectedResId = R.id.cardRoleColleague;
        else if ("lover".equals(role)) selectedResId = R.id.cardRoleLover;

        // 重置所有
        cardRoleDefault.setAlpha(0.5f);
        cardRoleFriend.setAlpha(0.5f);
        cardRoleColleague.setAlpha(0.5f);
        cardRoleLover.setAlpha(0.5f);

        // 高亮选中
        if (selectedResId == R.id.cardRoleDefault) cardRoleDefault.setAlpha(1.0f);
        else if (selectedResId == R.id.cardRoleFriend) cardRoleFriend.setAlpha(1.0f);
        else if (selectedResId == R.id.cardRoleColleague) cardRoleColleague.setAlpha(1.0f);
        else if (selectedResId == R.id.cardRoleLover) cardRoleLover.setAlpha(1.0f);
    }

    private boolean checkAndRequestScreenshotPermissions() {
        boolean hasAccessibility = isAccessibilityServiceEnabled(this, AccessibilityScreenshotService.class);
        boolean hasStorage = checkStoragePermission();

        if (!hasAccessibility || !hasStorage) {
            StringBuilder message = new StringBuilder("启动前请确保以下权限：\n\n");
            if (!hasAccessibility) {
                message.append("1. 无障碍服务（自动截图）\n");
            }
            if (!hasStorage) {
                message.append("2. 相册权限（读取截图）\n");
            }
            message.append("\n是否现在去设置？");

            new AlertDialog.Builder(this)
                    .setTitle("权限引导")
                    .setMessage(message.toString())
                    .setPositiveButton("去开启", (dialog, which) -> {
                        if (!hasAccessibility) {
                            openAccessibilitySettings();
                        } else {
                            requestStoragePermission();
                        }
                    })
                    .setNegativeButton("下次再说", null)
                    .show();
            return false;
        }
        return true;
    }

    private boolean isAccessibilityServiceEnabled(Context context, Class<? extends AccessibilityService> service) {
        AccessibilityManager am = (AccessibilityManager) context.getSystemService(Context.ACCESSIBILITY_SERVICE);
        if (am != null) {
            List<AccessibilityServiceInfo> enabledServices = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK);
            for (AccessibilityServiceInfo enabledService : enabledServices) {
                if (enabledService.getId().contains(context.getPackageName()) &&
                        enabledService.getId().contains(service.getSimpleName())) {
                    return true;
                }
            }
        }
        return false;
    }

    private void openAccessibilitySettings() {
        Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
        startActivity(intent);
    }

    private boolean checkStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED;
        } else {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        }
    }

    private void requestStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(new String[]{Manifest.permission.READ_MEDIA_IMAGES}, 1003);
        } else {
            requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 1003);
        }
    }

    private void startFloatingService() {
        Intent serviceIntent = new Intent(this, FloatingService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent);
        } else {
            startService(serviceIntent);
        }
        Toast.makeText(this, "悬浮窗已启动", Toast.LENGTH_SHORT).show();
        finish();
    }

    private boolean checkOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return Settings.canDrawOverlays(this);
        }
        return true;
    }

    private void requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, OVERLAY_PERMISSION_CODE);
        }
    }

    private void checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_CODE);
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == OVERLAY_PERMISSION_CODE) {
            if (checkOverlayPermission()) {
                startFloatingService();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == NOTIFICATION_PERMISSION_CODE && grantResults.length > 0) {
            if (grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "通知权限被拒绝，服务可能无法正常运行", Toast.LENGTH_LONG).show();
            }
        }
    }
}
