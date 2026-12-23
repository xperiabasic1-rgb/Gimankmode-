package com.mlingui.app;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.service.wallpaper.WallpaperService;
import android.view.Surface;
import android.view.SurfaceHolder;

import java.io.IOException;

public class GradientWallpaperService extends WallpaperService {
    private static final String[] CODES = {"BK", "BL", "DG", "PK", "WH"};

    @Override public Engine onCreateEngine() {
        return new CmfEngine();
    }

    private final class CmfEngine extends Engine {
        private final Handler handler = new Handler(Looper.getMainLooper());
        private MediaPlayer player;
        private Bitmap still;
        private boolean visible;
        private boolean prepared;
        private boolean completed;
        private int selected = 1;

        private final Runnable startTask = new Runnable() {
            @Override public void run() {
                if (visible) startAnimation();
            }
        };

        @Override public void onCreate(SurfaceHolder holder) {
            super.onCreate(holder);
            setTouchEventsEnabled(false);
        }

        @Override public void onVisibilityChanged(boolean isVisible) {
            visible = isVisible;
            if (visible) {
                selected = getSharedPreferences("mlingui", MODE_PRIVATE)
                        .getInt("wallpaper", 1);
                selected = Math.max(0, Math.min(selected, CODES.length - 1));
                releasePlayer();
                completed = false;
                loadStill();
                handler.removeCallbacks(startTask);
                handler.post(startTask);
            } else {
                handler.removeCallbacks(startTask);
                releasePlayer();
                recycleStill();
            }
        }

        @Override public void onSurfaceChanged(SurfaceHolder holder, int format,
                                               int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
            if (visible && player != null && prepared) {
                try { player.setSurface(holder.getSurface()); }
                catch (IllegalStateException ignored) { }
            } else if (visible && completed) {
                drawStill();
            } else if (visible && player == null) {
                handler.removeCallbacks(startTask);
                handler.post(startTask);
            }
        }

        @Override public void onSurfaceDestroyed(SurfaceHolder holder) {
            releasePlayer();
            super.onSurfaceDestroyed(holder);
        }

        @Override public void onDestroy() {
            visible = false;
            handler.removeCallbacks(startTask);
            releasePlayer();
            recycleStill();
            super.onDestroy();
        }

        private String asset(String extension) {
            return "wallpapers/00_CMFdynamic/wallpaper_" + CODES[selected] + extension;
        }

        private void loadStill() {
            recycleStill();
            try {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inPreferredConfig = Bitmap.Config.RGB_565;
                still = BitmapFactory.decodeStream(getAssets().open(asset(".jpg")), null, options);
            } catch (IOException ignored) {
                still = null;
            }
        }

        private void startAnimation() {
            if (!visible || player != null) return;
            try {
                MediaPlayer mp = new MediaPlayer();
                player = mp;
                mp.setAudioStreamType(android.media.AudioManager.STREAM_MUSIC);
                mp.setVolume(0f, 0f);
                mp.setLooping(false);
                mp.setOnPreparedListener(p -> {
                    if (!visible || player != p) {
                        p.release();
                        return;
                    }
                    prepared = true;
                    try {
                        p.setSurface(getSurfaceHolder().getSurface());
                        p.start();
                    } catch (IllegalStateException ignored) {
                        releasePlayer();
                    }
                });
                mp.setOnCompletionListener(p -> {
                    completed = true;
                    releasePlayer();
                    drawStill();
                });
                mp.setOnErrorListener((p, what, extra) -> {
                    completed = true;
                    releasePlayer();
                    drawStill();
                    return true;
                });
                try (android.content.res.AssetFileDescriptor afd = getAssets().openFd(asset(".mp4"))) {
                    mp.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
                }
                mp.prepareAsync();
            } catch (Exception e) {
                completed = true;
                releasePlayer();
                drawStill();
            }
        }

        private void drawStill() {
            if (!visible || still == null) return;
            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;
            try {
                canvas = holder.lockCanvas();
                if (canvas == null) return;
                int cw = canvas.getWidth(), ch = canvas.getHeight();
                float scale = Math.max(cw / (float) still.getWidth(),
                        ch / (float) still.getHeight());
                int sw = Math.round(cw / scale);
                int sh = Math.round(ch / scale);
                int left = (still.getWidth() - sw) / 2;
                int top = (still.getHeight() - sh) / 2;
                Rect src = new Rect(left, top, left + sw, top + sh);
                canvas.drawBitmap(still, src, new Rect(0, 0, cw, ch), null);
            } catch (RuntimeException ignored) {
            } finally {
                if (canvas != null) holder.unlockCanvasAndPost(canvas);
            }
        }

        private void releasePlayer() {
            MediaPlayer old = player;
            player = null;
            prepared = false;
            if (old != null) {
                try { old.setOnPreparedListener(null); old.setOnCompletionListener(null); old.setOnErrorListener(null); }
                catch (Exception ignored) { }
                try { old.stop(); } catch (Exception ignored) { }
                try { old.reset(); } catch (Exception ignored) { }
                try { old.release(); } catch (Exception ignored) { }
            }
        }

        private void recycleStill() {
            if (still != null && !still.isRecycled()) still.recycle();
            still = null;
        }
    }
}
