package com.socialsavior;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;

/**
 * 透明 Activity，仅用于接收 MediaProjection 截屏授权结果。
 * 授权完成后立即将结果传给 FloatingService 并关闭自身。
 */
public class ScreenshotRequestActivity extends Activity {

    private static final String TAG = "ScreenshotRequest";
    private static final int REQUEST_CODE = 2001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate - requesting MediaProjection permission");

        MediaProjectionManager pm = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startActivityForResult(pm.createScreenCaptureIntent(), REQUEST_CODE);
        } else {
            startActivityForResult(pm.createScreenCaptureIntent(), REQUEST_CODE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "onActivityResult: requestCode=" + requestCode + " resultCode=" + resultCode);

        if (requestCode == REQUEST_CODE) {
            // 把授权结果传给 FloatingService
            Intent serviceIntent = new Intent(this, FloatingService.class);
            serviceIntent.setAction("com.socialsavior.SCREENSHOT_RESULT");
            serviceIntent.putExtra("resultCode", resultCode);
            serviceIntent.putExtra("data", data);
            startService(serviceIntent);
        }
        finish();
    }
}
