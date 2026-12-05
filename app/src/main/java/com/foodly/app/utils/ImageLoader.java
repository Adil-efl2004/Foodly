package com.foodly.app.utils;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;

import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Asynchronous, memory-cached image loader for local food photography drawables.
 * Decodes and downsamples bitmaps on a background thread pool to keep RecyclerView scrolling smooth.
 */
public class ImageLoader {

    private static final int MAX_CACHE_KB = (int) (Runtime.getRuntime().maxMemory() / 1024) / 8;
    private static final LruCache<String, Bitmap> memoryCache = new LruCache<String, Bitmap>(MAX_CACHE_KB) {
        @Override
        protected int sizeOf(String key, Bitmap bitmap) {
            return bitmap.getByteCount() / 1024;
        }
    };

    private static final ExecutorService executor = Executors.newFixedThreadPool(3);
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    /**
     * Loads a drawable resource into an ImageView asynchronously with downsampling and LRU caching.
     * Falls back cleanly to setImageResource for vector/XML drawables.
     */
    public static void load(Context context, int resId, ImageView imageView, int targetWidthPx, int targetHeightPx) {
        String cacheKey = resId + "_" + targetWidthPx + "x" + targetHeightPx;
        imageView.setTag(cacheKey);

        Bitmap cached = memoryCache.get(cacheKey);
        if (cached != null && !cached.isRecycled()) {
            imageView.setImageBitmap(cached);
            return;
        }

        imageView.setImageDrawable(null);
        final Resources res = context.getApplicationContext().getResources();
        final WeakReference<ImageView> imageViewRef = new WeakReference<>(imageView);

        executor.execute(() -> {
            Bitmap decoded = decodeSampledBitmapFromResource(res, resId, targetWidthPx, targetHeightPx);
            if (decoded != null) {
                memoryCache.put(cacheKey, decoded);
            }
            mainHandler.post(() -> {
                ImageView iv = imageViewRef.get();
                if (iv != null && cacheKey.equals(iv.getTag())) {
                    if (decoded != null) {
                        iv.setImageBitmap(decoded);
                    } else {
                        iv.setImageResource(resId);
                    }
                    iv.setAlpha(0f);
                    iv.animate().alpha(1f).setDuration(150).start();
                }
            });
        });
    }

    private static Bitmap decodeSampledBitmapFromResource(Resources res, int resId, int reqWidth, int reqHeight) {
        final BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeResource(res, resId, options);

        if (options.outWidth <= 0 || options.outHeight <= 0) {
            return null;
        }

        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);
        options.inJustDecodeBounds = false;
        options.inPreferredConfig = Bitmap.Config.RGB_565;
        return BitmapFactory.decodeResource(res, resId, options);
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
}
