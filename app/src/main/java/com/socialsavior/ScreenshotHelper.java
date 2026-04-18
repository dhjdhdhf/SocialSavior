package com.socialsavior;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class ScreenshotHelper {

    private static final String TAG = "ScreenshotHelper";

    /**
     * 读取系统相册中最新的一张截图
     */
    public static byte[] getLastScreenshotAsJpeg(Context context) {
        ContentResolver resolver = context.getContentResolver();
        Uri externalUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;

        String[] projection = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DATE_ADDED,
                MediaStore.Images.Media.DATA
        };

        // 按时间倒序排列，取第一张
        String sortOrder = MediaStore.Images.Media.DATE_ADDED + " DESC";
        Cursor cursor = null;

        try {
            cursor = resolver.query(externalUri, projection, null, null, sortOrder);
            if (cursor != null && cursor.moveToFirst()) {
                int idColumn = cursor.getColumnIndex(MediaStore.Images.Media._ID);
                int dataColumn = cursor.getColumnIndex(MediaStore.Images.Media.DATA);

                if (idColumn != -1) {
                    long id = cursor.getLong(idColumn);
                    Uri imageUri = Uri.withAppendedPath(externalUri, String.valueOf(id));

                    // 读取图片
                    Bitmap bitmap = MediaStore.Images.Media.getBitmap(resolver, imageUri);
                    if (bitmap != null) {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
                        bitmap.recycle();
                        return baos.toByteArray();
                    }
                } else if (dataColumn != -1) {
                    String path = cursor.getString(dataColumn);
                    if (path != null) {
                        File file = new File(path);
                        if (file.exists()) {
                            Bitmap bitmap = BitmapFactory.decodeFile(path);
                            if (bitmap != null) {
                                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
                                bitmap.recycle();
                                return baos.toByteArray();
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to read last screenshot", e);
        } finally {
            if (cursor != null) {
                try { cursor.close(); } catch (Exception ignored) { }
            }
        }
        return null;
    }
}
