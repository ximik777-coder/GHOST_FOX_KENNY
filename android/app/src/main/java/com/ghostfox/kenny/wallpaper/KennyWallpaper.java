package com.ghostfox.kenny.wallpaper;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.Handler;
import android.os.Looper;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;

import java.util.Random;

public class KennyWallpaper extends WallpaperService {

    private static final long FRAME_MS = 40L;

    @Override
    public Engine onCreateEngine() {
        return new KennyEngine();
    }

    private class KennyEngine extends Engine {

        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Random rnd = new Random();
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private Bitmap bg;
        private int w;
        private int h;
        private long tick;
        private boolean visible;

        private int snowCount = 90;
        private float[] snowX;
        private float[] snowY;
        private float[] snowS;
        private float[] snowR;

        private int starCount = 26;
        private float[] starX;
        private float[] starY;
        private float[] starP;

        private float[] streakX;
        private float[] streakY;
        private float[] streakDx;
        private float[] streakDy;
        private int[] streakLife;
        private static final int STREAKS = 3;

        private static final int COL_W = 26;
        private int cols;
        private float[] colY;
        private float[] colSpeed;
        private static final String GLYPHS = "01KENNY0123456789ﾊﾋｼｱｳｴｵｶｷｻﾝﾁﾏﾗﾓ";

        private final Runnable drawRunner = new Runnable() {
            @Override
            public void run() {
                drawFrame();
                if (visible) {
                    handler.postDelayed(this, FRAME_MS);
                }
            }
        };

        @Override
        public void onCreate(SurfaceHolder surfaceHolder) {
            super.onCreate(surfaceHolder);
            setTouchEventsEnabled(false);
        }

        @Override
        public void onVisibilityChanged(boolean v) {
            visible = v;
            handler.removeCallbacks(drawRunner);
            if (visible) {
                handler.post(drawRunner);
            }
        }

        @Override
        public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
            w = width;
            h = height;
            buildBackground();
            initParticles();
        }

        @Override
        public void onDestroy() {
            super.onDestroy();
            handler.removeCallbacks(drawRunner);
            visible = false;
        }

        private void buildBackground() {
            Bitmap src = BitmapFactory.decodeResource(getResources(), R.drawable.bg_fox);
            if (src == null) {
                bg = null;
                return;
            }
            float scale = Math.max((float) w / src.getWidth(), (float) h / src.getHeight());
            int bw = Math.round(src.getWidth() * scale);
            int bh = Math.round(src.getHeight() * scale);
            Bitmap cropped = Bitmap.createScaledBitmap(src, bw, bh, true);
            int dx = Math.max(0, (bw - w) / 2);
            int dy = Math.max(0, (bh - h) / 2);
            int cw = Math.min(w, bw - dx);
            int ch = Math.min(h, bh - dy);
            bg = Bitmap.createBitmap(cropped, dx, dy, cw, ch, null, false);
            if (cropped != bg && cropped != src) {
                cropped.recycle();
            }
            src.recycle();
        }

        private void initParticles() {
            snowX = new float[snowCount];
            snowY = new float[snowCount];
            snowS = new float[snowCount];
            snowR = new float[snowCount];
            for (int i = 0; i < snowCount; i++) {
                respawnSnow(i, true);
            }
            starX = new float[starCount];
            starY = new float[starCount];
            starP = new float[starCount];
            for (int i = 0; i < starCount; i++) {
                starX[i] = rnd.nextFloat() * w;
                starY[i] = rnd.nextFloat() * h * 0.45f;
                starP[i] = rnd.nextFloat() * 6.28f;
            }
            streakX = new float[STREAKS];
            streakY = new float[STREAKS];
            streakDx = new float[STREAKS];
            streakDy = new float[STREAKS];
            streakLife = new int[STREAKS];
            for (int i = 0; i < STREAKS; i++) {
                streakLife[i] = 0;
            }
            cols = (w / COL_W) + 1;
            colY = new float[cols];
            colSpeed = new float[cols];
            for (int c = 0; c < cols; c++) {
                colY[c] = rnd.nextFloat() * h;
                colSpeed[c] = 3f + rnd.nextFloat() * 7f;
            }
        }

        private void respawnSnow(int i, boolean anywhere) {
            snowX[i] = rnd.nextFloat() * w;
            snowY[i] = anywhere ? rnd.nextFloat() * h : -10f;
            snowS[i] = 0.6f + rnd.nextFloat() * 1.8f;
            snowR[i] = 1f + rnd.nextFloat() * 2.2f;
        }

        private void drawFrame() {
            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;
            try {
                canvas = holder.lockCanvas();
                if (canvas == null) {
                    return;
                }
                tick++;
                canvas.drawColor(Color.BLACK);
                if (bg != null) {
                    canvas.drawBitmap(bg, 0, 0, paint);
                }
                drawAuroraGlow(canvas);
                drawStars(canvas);
                drawStreaks(canvas);
                drawMatrix(canvas);
                drawSnow(canvas);
            } finally {
                if (canvas != null) {
                    try {
                        holder.unlockCanvasAndPost(canvas);
                    } catch (IllegalStateException ignored) {
                    }
                }
            }
        }

        private void drawAuroraGlow(Canvas canvas) {
            float pulse = 14f + 10f * (float) Math.sin(tick / 90.0);
            paint.setShader(new RadialGradient(
                    w * 0.5f, h * 0.08f, h * 0.35f,
                    Color.argb((int) pulse, 0, 255, 136),
                    Color.TRANSPARENT, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h * 0.5f, paint);
            paint.setShader(null);
        }

        private void drawStars(Canvas canvas) {
            for (int i = 0; i < starCount; i++) {
                starP[i] += 0.05f;
                float a = 0.25f + 0.6f * Math.abs((float) Math.sin(starP[i]));
                paint.setColor(Color.argb((int) (a * 255), 255, 255, 255));
                canvas.drawCircle(starX[i], starY[i], 1.4f, paint);
            }
        }

        private void drawStreaks(Canvas canvas) {
            if (rnd.nextInt(220) == 0) {
                for (int i = 0; i < STREAKS; i++) {
                    if (streakLife[i] == 0) {
                        streakX[i] = w * 0.15f + rnd.nextFloat() * w * 0.7f;
                        streakY[i] = h * 0.03f + rnd.nextFloat() * h * 0.15f;
                        float dir = rnd.nextBoolean() ? 1f : -1f;
                        streakDx[i] = dir * (9f + rnd.nextFloat() * 6f);
                        streakDy[i] = 5f + rnd.nextFloat() * 3f;
                        streakLife[i] = 22;
                        break;
                    }
                }
            }
            for (int i = 0; i < STREAKS; i++) {
                if (streakLife[i] > 0) {
                    float a = streakLife[i] / 22f;
                    paint.setColor(Color.argb((int) (a * 200), 255, 255, 255));
                    paint.setStrokeWidth(2.2f);
                    canvas.drawLine(streakX[i], streakY[i],
                            streakX[i] - streakDx[i] * 5f, streakY[i] - streakDy[i] * 5f, paint);
                    streakX[i] += streakDx[i];
                    streakY[i] += streakDy[i];
                    streakLife[i]--;
                }
            }
            paint.setStrokeWidth(1f);
        }

        private void drawMatrix(Canvas canvas) {
            paint.setTextSize(18f);
            for (int c = 0; c < cols; c++) {
                boolean orange = (c % 7) == 3;
                float x = c * COL_W + 4f;
                colY[c] += colSpeed[c];
                if (colY[c] - 9 * 20f > h) {
                    colY[c] = 0f;
                    colSpeed[c] = 3f + rnd.nextFloat() * 7f;
                }
                for (int k = 0; k < 9; k++) {
                    float y = colY[c] - k * 20f;
                    if (y < 0 || y > h) {
                        continue;
                    }
                    char g = GLYPHS.charAt(rnd.nextInt(GLYPHS.length()));
                    int a = Math.max(0, 38 - k * 4);
                    if (orange) {
                        paint.setColor(Color.argb(a, 255, 136, 0));
                    } else {
                        paint.setColor(Color.argb(a, 0, 255, 136));
                    }
                    if (k == 0) {
                        paint.setColor(Color.argb(150, 255, 255, 255));
                    }
                    canvas.drawText(String.valueOf(g), x, y, paint);
                }
            }
        }

        private void drawSnow(Canvas canvas) {
            for (int i = 0; i < snowCount; i++) {
                snowY[i] += snowS[i] * 2.2f;
                snowX[i] += (float) Math.sin((tick + i * 13) / 40.0) * 0.7f;
                if (snowY[i] > h + 8) {
                    respawnSnow(i, false);
                }
                if ((i % 6) == 0) {
                    paint.setColor(Color.argb(160, 255, 190, 120));
                } else {
                    paint.setColor(Color.argb(140, 255, 255, 255));
                }
                canvas.drawCircle(snowX[i], snowY[i], snowR[i], paint);
            }
        }
    }
}
