package com.floodresponse.citizen.util;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.util.Base64;
import android.util.Log;
import android.util.LruCache;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.core.content.FileProvider;
import com.floodresponse.citizen.network.ApiClient;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PhotoHelper {

    private static final String TAG = "PhotoHelper";

    // Memory LRU Cache (1/8th of available runtime memory)
    private static final int maxMemory = (int) (Runtime.getRuntime().maxMemory() / 1024);
    private static final int cacheSize = maxMemory / 8;
    private static final LruCache<String, Bitmap> memoryCache = new LruCache<String, Bitmap>(cacheSize) {
        @Override
        protected int sizeOf(String key, Bitmap bitmap) {
            return bitmap.getByteCount() / 1024;
        }
    };

    private static final ExecutorService imageExecutor = Executors.newFixedThreadPool(4);
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static File createCameraImageFile(Context context) throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "FLOOD_" + timeStamp + "_";
        File storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (storageDir != null && !storageDir.exists()) {
            storageDir.mkdirs();
        }
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }

    public static Uri getCameraImageUri(Context context, File file) {
        return FileProvider.getUriForFile(
                context,
                context.getPackageName() + ".fileprovider",
                file
        );
    }

    public static File copyGalleryImageToAppStorage(Context context, Uri sourceUri) throws IOException {
        String fileName = getFileNameFromUri(context, sourceUri);
        if (fileName == null || fileName.isEmpty()) {
            fileName = "gallery_photo_" + System.currentTimeMillis() + ".jpg";
        }

        File storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (storageDir != null && !storageDir.exists()) {
            storageDir.mkdirs();
        }

        File destFile = new File(storageDir, "ATTACH_" + System.currentTimeMillis() + "_" + fileName);
        try (InputStream in = context.getContentResolver().openInputStream(sourceUri);
             OutputStream out = new FileOutputStream(destFile)) {
            if (in == null) throw new IOException("Cannot open input stream from selected image URI");
            byte[] buffer = new byte[8192];
            int length;
            while ((length = in.read(buffer)) > 0) {
                out.write(buffer, 0, length);
            }
        }
        return destFile;
    }

    public static String getFileNameFromUri(Context context, Uri uri) {
        String result = null;
        if ("content".equals(uri.getScheme())) {
            try (Cursor cursor = context.getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (nameIndex >= 0) {
                        result = cursor.getString(nameIndex);
                    }
                }
            } catch (Exception ignored) {}
        }
        if (result == null) {
            result = uri.getLastPathSegment();
        }
        return result;
    }

    /**
     * Universal Image Loader: Supports local file paths, Content URIs, Base64 strings,
     * backend server relative paths (/api/v1/reports/images/...), and full HTTP/HTTPS URLs.
     */
    public static void loadIncidentImage(Context context,
                                         String pathOrUrl,
                                         ImageView imageView,
                                         View noPhotoView,
                                         ProgressBar loadingSpinner) {
        if (imageView == null) return;

        if (pathOrUrl == null || pathOrUrl.trim().isEmpty() || "null".equalsIgnoreCase(pathOrUrl.trim())) {
            imageView.setImageDrawable(null);
            imageView.setVisibility(View.GONE);
            if (loadingSpinner != null) loadingSpinner.setVisibility(View.GONE);
            if (noPhotoView != null) {
                if (noPhotoView instanceof TextView) {
                    ((TextView) noPhotoView).setText("No photographic evidence attached.");
                }
                noPhotoView.setVisibility(View.VISIBLE);
            }
            return;
        }

        final String cleanPath = pathOrUrl.trim();

        // 1. Check if it is a local file that exists on disk
        File localFile = new File(cleanPath);
        if (localFile.exists()) {
            Bitmap cached = memoryCache.get(cleanPath);
            if (cached != null) {
                imageView.setImageBitmap(cached);
                imageView.setVisibility(View.VISIBLE);
                if (loadingSpinner != null) loadingSpinner.setVisibility(View.GONE);
                if (noPhotoView != null) noPhotoView.setVisibility(View.GONE);
                return;
            }

            if (loadingSpinner != null) loadingSpinner.setVisibility(View.VISIBLE);
            imageView.setTag(cleanPath);

            imageExecutor.execute(() -> {
                Bitmap bmp = loadScaledBitmap(cleanPath, 800, 600);
                if (bmp != null) {
                    memoryCache.put(cleanPath, bmp);
                }
                mainHandler.post(() -> {
                    if (cleanPath.equals(imageView.getTag())) {
                        if (loadingSpinner != null) loadingSpinner.setVisibility(View.GONE);
                        if (bmp != null) {
                            imageView.setImageBitmap(bmp);
                            imageView.setVisibility(View.VISIBLE);
                            if (noPhotoView != null) noPhotoView.setVisibility(View.GONE);
                        } else {
                            imageView.setVisibility(View.GONE);
                            if (noPhotoView != null) {
                                if (noPhotoView instanceof TextView) {
                                    ((TextView) noPhotoView).setText("Unable to decode local photo");
                                }
                                noPhotoView.setVisibility(View.VISIBLE);
                            }
                        }
                    }
                });
            });
            return;
        }

        // 2. Check if it is a Base64 data URI
        if (cleanPath.startsWith("data:image/") || (cleanPath.length() > 200 && !cleanPath.contains("/") && cleanPath.endsWith("="))) {
            String base64Data = cleanPath;
            if (cleanPath.contains(",")) {
                base64Data = cleanPath.substring(cleanPath.indexOf(",") + 1);
            }
            final String fBase64 = base64Data;
            if (loadingSpinner != null) loadingSpinner.setVisibility(View.VISIBLE);
            imageView.setTag(cleanPath);

            imageExecutor.execute(() -> {
                Bitmap bmp = null;
                try {
                    byte[] decoded = Base64.decode(fBase64, Base64.DEFAULT);
                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    opts.inJustDecodeBounds = true;
                    BitmapFactory.decodeByteArray(decoded, 0, decoded.length, opts);
                    opts.inSampleSize = calculateInSampleSize(opts, 800, 600);
                    opts.inJustDecodeBounds = false;
                    bmp = BitmapFactory.decodeByteArray(decoded, 0, decoded.length, opts);
                } catch (Exception e) {
                    Log.w(TAG, "Failed to decode base64 image: " + e.getMessage());
                }

                final Bitmap finalBmp = bmp;
                mainHandler.post(() -> {
                    if (cleanPath.equals(imageView.getTag())) {
                        if (loadingSpinner != null) loadingSpinner.setVisibility(View.GONE);
                        if (finalBmp != null) {
                            imageView.setImageBitmap(finalBmp);
                            imageView.setVisibility(View.VISIBLE);
                            if (noPhotoView != null) noPhotoView.setVisibility(View.GONE);
                        } else {
                            imageView.setVisibility(View.GONE);
                            if (noPhotoView != null) noPhotoView.setVisibility(View.VISIBLE);
                        }
                    }
                });
            });
            return;
        }

        // 3. Resolve Full URL for Web / Backend paths
        String fullUrl;
        if (cleanPath.startsWith("http://") || cleanPath.startsWith("https://")) {
            fullUrl = cleanPath;
        } else if (cleanPath.startsWith("/")) {
            fullUrl = ApiClient.SERVER_IMAGE_BASE_URL + cleanPath;
        } else {
            fullUrl = ApiClient.SERVER_IMAGE_BASE_URL + "/" + cleanPath;
        }

        // Check memory cache
        Bitmap cached = memoryCache.get(fullUrl);
        if (cached != null) {
            imageView.setImageBitmap(cached);
            imageView.setVisibility(View.VISIBLE);
            if (loadingSpinner != null) loadingSpinner.setVisibility(View.GONE);
            if (noPhotoView != null) noPhotoView.setVisibility(View.GONE);
            return;
        }

        if (loadingSpinner != null) loadingSpinner.setVisibility(View.VISIBLE);
        imageView.setTag(fullUrl);

        final String targetUrl = fullUrl;
        imageExecutor.execute(() -> {
            Bitmap bmp = null;
            try {
                URL url = new URL(targetUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Android; FloodCitizenApp/2.0)");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(15000);
                conn.setDoInput(true);
                conn.connect();

                int code = conn.getResponseCode();
                if (code == HttpURLConnection.HTTP_OK) {
                    try (InputStream in = conn.getInputStream();
                         ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {
                        byte[] data = new byte[8192];
                        int nRead;
                        while ((nRead = in.read(data, 0, data.length)) != -1) {
                            buffer.write(data, 0, nRead);
                        }
                        byte[] imageBytes = buffer.toByteArray();

                        BitmapFactory.Options options = new BitmapFactory.Options();
                        options.inJustDecodeBounds = true;
                        BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length, options);
                        options.inSampleSize = calculateInSampleSize(options, 800, 600);
                        options.inJustDecodeBounds = false;
                        bmp = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length, options);
                    }
                } else {
                    Log.w(TAG, "HTTP " + code + " while fetching image from: " + targetUrl);
                }
                conn.disconnect();
            } catch (Exception e) {
                Log.e(TAG, "Network error fetching incident photo: " + e.getMessage());
            }

            final Bitmap finalBmp = bmp;
            if (finalBmp != null) {
                memoryCache.put(targetUrl, finalBmp);
            }

            mainHandler.post(() -> {
                if (targetUrl.equals(imageView.getTag())) {
                    if (loadingSpinner != null) loadingSpinner.setVisibility(View.GONE);
                    if (finalBmp != null) {
                        imageView.setImageBitmap(finalBmp);
                        imageView.setVisibility(View.VISIBLE);
                        if (noPhotoView != null) noPhotoView.setVisibility(View.GONE);
                    } else {
                        imageView.setVisibility(View.GONE);
                        if (noPhotoView != null) {
                            if (noPhotoView instanceof TextView) {
                                ((TextView) noPhotoView).setText("Attached photo preview unavailable");
                            }
                            noPhotoView.setVisibility(View.VISIBLE);
                        }
                    }
                }
            });
        });
    }

    public static Bitmap loadScaledBitmap(String filePath, int reqWidth, int reqHeight) {
        if (filePath == null || filePath.isEmpty()) return null;
        File file = new File(filePath);
        if (!file.exists()) return null;

        try {
            final BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(filePath, options);

            options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);
            options.inJustDecodeBounds = false;
            return BitmapFactory.decodeFile(filePath, options);
        } catch (Exception e) {
            return null;
        }
    }

    private static int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }

    public static String encodeImageToBase64(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) return null;
        try {
            Bitmap bitmap = loadScaledBitmap(filePath, 500, 500);
            if (bitmap != null) {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 75, baos);
                byte[] bytes = baos.toByteArray();
                return "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP);
            }
        } catch (Exception e) {
            Log.w(TAG, "Failed to encode image to Base64: " + e.getMessage());
        }
        return null;
    }
}
