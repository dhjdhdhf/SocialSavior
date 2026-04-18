package com.socialsavior;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.WindowManager;

import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;

/**
 * 独立的前台 Service，专门处理 MediaProjection 截屏。
 * 使用 foregroundServiceType="mediaProjection"，与 FloatingService 隔离，
 * 避免悬浮窗启动时因缺少 MediaProjection 权限而失败。
 */
public class ScreenshotService extends Service {

    private static final String TAG = "ScreenshotService";
    private static final int NOTIFICATION_ID = 2;

    public interface ScreenshotCallback {
        void onScreenshotReady(byte[] jpegBytes);
        void onScreenshotError(String error);
    }

    private final IBinder binder = new LocalBinder();
    private ScreenshotCallback callback;
    private MediaProjectionManager projectionManager;
    private MediaProjection mediaProjection;
    private VirtualDisplay virtualDisplay;
    private ImageReader imageReader;
    private WindowManager windowManager;
    private final Handler handler = new Handler(Looper.getMainLooper());

    public class LocalBinder extends Binder {
        public ScreenshotService getService() { return ScreenshotService.this; }
    }

    public void setCallback(ScreenshotCallback cb) { callback = cb; }

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        projectionManager = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        createNotificationChannel();
        Notification notification = new Notification.Builder(this, "screenshot_channel")
                .setContentTitle("社恐救星截屏中")
                .setContentText("正在截取屏幕...")
                .setSmallIcon(R.drawable.ic_notification)
                .build();
        startForeground(NOTIFICATION_ID, notification);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "screenshot_channel",
                    "社恐救星截屏",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    public void startCapture(int resultCode, Intent data) {
        if (mediaProjection != null) {
            mediaProjection.stop();
            mediaProjection = null;
        }
        mediaProjection = projectionManager.getMediaProjection(resultCode, data);
        if (mediaProjection == null) {
            if (callback != null) callback.onScreenshotError("无法创建 MediaProjection");
            return;
        }
        mediaProjection.registerCallback(new MediaProjection.Callback() {
            @Override
            public void onStop() {
                Log.d(TAG, "MediaProjection stopped");
                mediaProjection = null;
            }
        }, handler);
        doCapture();
    }

    private void doCapture() {
        try {
            DisplayMetrics metrics = new DisplayMetrics();
            windowManager.getDefaultDisplay().getRealMetrics(metrics);
            int width = metrics.widthPixels;
            int height = metrics.heightPixels;
            int density = metrics.densityDpi;

            imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2);
            virtualDisplay = mediaProjection.createVirtualDisplay("ScreenCapture",
                    width, height, density,
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                    imageReader.getSurface(), null, handler);

            imageReader.setOnImageAvailableListener(reader -> {
                Image image = null;
                try {
                    image = reader.acquireLatestImage();
                    if (image == null) return;

                    Image.Plane[] planes = image.getPlanes();
                    ByteBuffer buffer = planes[0].getBuffer();
                    int pixelStride = planes[0].getPixelStride();
                    int rowStride = planes[0].getRowStride();
                    int rowPadding = rowStride - pixelStride * width;

                    Bitmap bitmap = Bitmap.createBitmap(width + rowPadding / pixelStride, height, Bitmap.Config.ARGB_8888);
                    bitmap.copyPixelsFromBuffer(buffer);

                    if (rowPadding > 0) {
                        bitmap = Bitmap.createBitmap(bitmap, 0, 0, width, height);
                    }

                    // 缩小图片（最大宽 480px，加快传输）
                    int maxW = 480;
                    if (width > maxW) {
                        float scale = (float) maxW / width;
                        bitmap = Bitmap.createScaledBitmap(bitmap,
                                (int) (width * scale), (int) (height * scale), true);
                    }

                    ByteArrayOutputStream os = new ByteArrayOutputStream();
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 70, os);  // 质量降到70
                    byte[] jpegBytes = os.toByteArray();
                    bitmap.recycle();
                    Log.d(TAG, "Screenshot captured: " + jpegBytes.length + " bytes");

                    cleanup();
                    if (callback != null) callback.onScreenshotReady(jpegBytes);
                    stopSelf();

                } catch (Exception e) {
                    Log.e(TAG, "Capture error", e);
                    cleanup();
                    if (callback != null) callback.onScreenshotError("截图失败: " + e.getMessage());
                    stopSelf();
                } finally {
                    if (image != null) image.close();
                }
            }, handler);

        } catch (Exception e) {
            Log.e(TAG, "doCapture error", e);
            if (callback != null) callback.onScreenshotError("截图失败: " + e.getMessage());
            stopSelf();
        }
    }

    private void cleanup() {
        if (virtualDisplay != null) {
            virtualDisplay.release();
            virtualDisplay = null;
        }
        if (imageReader != null) {
            imageReader.setOnImageAvailableListener(null, null);
            imageReader.close();
            imageReader = null;
        }
        if (mediaProjection != null) {
            mediaProjection.stop();
            mediaProjection = null;
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onStartCommand(intent, flags, startId);
        return START_NOT_STICKY;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    @Override
    public void onDestroy() {
        cleanup();
        super.onDestroy();
    }
}
