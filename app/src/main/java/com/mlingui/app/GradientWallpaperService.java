package com.mlingui.app;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.Handler;
import android.os.Looper;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;

public class GradientWallpaperService extends WallpaperService {
    @Override public Engine onCreateEngine() { return new GradientEngine(); }

    private final class GradientEngine extends Engine {
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean visible;
        private long started = System.currentTimeMillis();
        private final int[][] palettes = {
            {0xff17131f, 0xff7151a2, 0xffd4a7df},
            {0xff101a36, 0xff3869c8, 0xff8bd5ff},
            {0xff101f1c, 0xff267a62, 0xffb4df9b},
            {0xff321b34, 0xffc65c9c, 0xffffc1d9},
            {0xffdce6ee, 0xff8ea7c6, 0xfff8fbff}
        };
        private final Runnable drawTask = new Runnable() {
            @Override public void run() {
                drawFrame();
                if (visible) handler.postDelayed(this, 42);
            }
        };

        @Override public void onVisibilityChanged(boolean isVisible) {
            visible = isVisible;
            handler.removeCallbacks(drawTask);
            if (visible) handler.post(drawTask);
        }
        @Override public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
            drawFrame();
        }
        @Override public void onSurfaceDestroyed(SurfaceHolder holder) {
            visible = false; handler.removeCallbacks(drawTask); super.onSurfaceDestroyed(holder);
        }
        @Override public void onDestroy() {
            visible = false; handler.removeCallbacks(drawTask); super.onDestroy();
        }

        private void drawFrame() {
            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;
            try {
                canvas = holder.lockCanvas();
                if (canvas == null) return;
                int index = getSharedPreferences("mlingui", MODE_PRIVATE).getInt("wallpaper", 1);
                index = Math.max(0, Math.min(index, palettes.length - 1));
                int[] c = palettes[index];
                float w = canvas.getWidth(), h = canvas.getHeight();
                float t = (System.currentTimeMillis() - started) / 5000f;
                float drift = (float)Math.sin(t) * w * .12f;
                paint.setShader(new LinearGradient(0, 0, w, h, c[0], c[1], Shader.TileMode.CLAMP));
                canvas.drawRect(0, 0, w, h, paint);
                paint.setShader(new RadialGradient(w * (.28f + .08f * (float)Math.sin(t)) + drift,
                        h * (.32f + .06f * (float)Math.cos(t * .8f)), w * .72f,
                        new int[]{c[2], c[1] & 0x00ffffff}, null, Shader.TileMode.CLAMP));
                canvas.drawRect(0, 0, w, h, paint);
                paint.setShader(new RadialGradient(w * (.82f - .06f * (float)Math.sin(t * .7f)),
                        h * (.78f + .04f * (float)Math.cos(t)), w * .58f,
                        new int[]{c[1] & 0x99ffffff, c[0] & 0x00ffffff}, null, Shader.TileMode.CLAMP));
                canvas.drawRect(0, 0, w, h, paint);
                paint.setShader(null);
            } catch (RuntimeException ignored) {
            } finally {
                if (canvas != null) holder.unlockCanvasAndPost(canvas);
            }
        }
    }
}