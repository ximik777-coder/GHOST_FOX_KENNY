package com.ghostfox.kenny.wallpaper;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.Handler;
import android.os.Looper;
import android.service.wallpaper.WallpaperService;
import android.view.MotionEvent;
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
        private final Paint addPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Matrix cam = new Matrix();

        private Bitmap bg;
        private int w;
        private int h;
        private long tick;
        private boolean visible;
        private float xOffset = 0.5f;

        private RadialGradient vignette;
        private LinearGradient horizonGlow;

        private static final int STAR_COUNT = 120;
        private float[] starX;
        private float[] starY;
        private float[] starR;
        private float[] starP;
        private int[] starLayer;

        private static final int FLY_COUNT = 14;
        private float[] flyCx;
        private float[] flyCy;
        private float[] flyR1;
        private float[] flyR2;
        private float[] flySp;
        private float[] flyP;

        private static final int COMETS = 2;
        private float[] cometX;
        private float[] cometY;
        private float[] cometVx;
        private float[] cometVy;
        private int[] cometLife;

        private int snowCount = 110;
        private float[] snowX;
        private float[] snowY;
        private float[] snowS;
        private float[] snowR;

        private static final int COL_W = 26;
        private int colsF;
        private float[] colYF;
        private float[] colSpF;
        private int colsN;
        private float[] colYN;
        private float[] colSpN;
        private static final String GLYPHS = "01KENNY0123456789\uff8a\uff8b\uff7c\uff71\uff73\uff74\uff75\uff76\uff77\uff7b\uff9d\uff81\uff8f\uff97\uff93";

        private int flashLife = 0;
        private int nextFlash = 240;
        private final float[] bolt = new float[64];
        private int boltSegs = 0;

        private static final int SPARKS = 96;
        private float[] sparkX;
        private float[] sparkY;
        private float[] sparkVx;
        private float[] sparkVy;
        private int[] sparkLife;
        private int sparkCursor = 0;

        private static final int RINGS = 4;
        private float[] ringX;
        private float[] ringY;
        private float[] ringR;
        private int[] ringLife;
        private int ringCursor = 0;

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
            setTouchEventsEnabled(true);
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
        public void onOffsetsChanged(float newXOffset, float newYOffset, float newXStep,
                                     float newYStep, int xPixels, int yPixels) {
            xOffset = newXOffset;
        }

        @Override
        public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
            w = width;
            h = height;
            buildBackground();
            initScene();
            cacheShaders();
        }

        @Override
        public void onDestroy() {
            super.onDestroy();
            handler.removeCallbacks(drawRunner);
            visible = false;
        }

        @Override
        public void onTouchEvent(MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                burst(event.getX(), event.getY());
            }
        }

        private void burst(float x, float y) {
            ringX[ringCursor] = x;
            ringY[ringCursor] = y;
            ringR[ringCursor] = 4f;
            ringLife[ringCursor] = 30;
            ringCursor = (ringCursor + 1) % RINGS;
            for (int k = 0; k < 24; k++) {
                int i = sparkCursor;
                float ang = rnd.nextFloat() * 6.2832f;
                float sp = 4f + rnd.nextFloat() * 9f;
                sparkX[i] = x;
                sparkY[i] = y;
                sparkVx[i] = (float) Math.cos(ang) * sp;
                sparkVy[i] = (float) Math.sin(ang) * sp;
                sparkLife[i] = 24 + rnd.nextInt(18);
                sparkCursor = (sparkCursor + 1) % SPARKS;
            }
        }

        private void buildBackground() {
            Bitmap src = BitmapFactory.decodeResource(getResources(), R.drawable.bg_fox);
            if (src == null) {
                bg = null;
                return;
            }
            float overscan = 1.14f;
            float scale = Math.max((float) w / src.getWidth(), (float) h / src.getHeight()) * overscan;
            int bw = Math.round(src.getWidth() * scale);
            int bh = Math.round(src.getHeight() * scale);
            Bitmap cropped = Bitmap.createScaledBitmap(src, bw, bh, true);
            int dx = Math.max(0, (bw - Math.round(w * overscan)) / 2);
            int dy = Math.max(0, (bh - Math.round(h * overscan)) / 2);
            int cw = Math.min(bw - dx, Math.round(w * overscan));
            int ch = Math.min(bh - dy, Math.round(h * overscan));
            bg = Bitmap.createBitmap(cropped, dx, dy, cw, ch, null, false);
            if (cropped != bg && cropped != src) {
                cropped.recycle();
            }
            src.recycle();
        }

        private void cacheShaders() {
            vignette = new RadialGradient(
                    w * 0.5f, h * 0.45f, Math.max(w, h) * 0.78f,
                    new int[]{Color.TRANSPARENT, Color.argb(150, 0, 0, 0)},
                    new float[]{0.55f, 1f}, Shader.TileMode.CLAMP);
            horizonGlow = new LinearGradient(
                    0f, h * 0.72f, 0f, h,
                    new int[]{Color.TRANSPARENT, Color.argb(60, 255, 120, 0)},
                    new float[]{0f, 1f}, Shader.TileMode.CLAMP);
        }

        private void initScene() {
            starX = new float[STAR_COUNT];
            starY = new float[STAR_COUNT];
            starR = new float[STAR_COUNT];
            starP = new float[STAR_COUNT];
            starLayer = new int[STAR_COUNT];
            for (int i = 0; i < STAR_COUNT; i++) {
                starX[i] = rnd.nextFloat() * w * 1.2f - w * 0.1f;
                starY[i] = rnd.nextFloat() * h * 0.72f;
                float lr = rnd.nextFloat();
                if (lr < 0.55f) {
                    starLayer[i] = 0;
                    starR[i] = 0.8f + rnd.nextFloat() * 0.7f;
                } else if (lr < 0.87f) {
                    starLayer[i] = 1;
                    starR[i] = 1.4f + rnd.nextFloat() * 1.1f;
                } else {
                    starLayer[i] = 2;
                    starR[i] = 2.2f + rnd.nextFloat() * 1.6f;
                }
                starP[i] = rnd.nextFloat() * 6.2832f;
            }

            flyCx = new float[FLY_COUNT];
            flyCy = new float[FLY_COUNT];
            flyR1 = new float[FLY_COUNT];
            flyR2 = new float[FLY_COUNT];
            flySp = new float[FLY_COUNT];
            flyP = new float[FLY_COUNT];
            for (int i = 0; i < FLY_COUNT; i++) {
                flyCx[i] = rnd.nextFloat() * w;
                flyCy[i] = h * 0.35f + rnd.nextFloat() * h * 0.55f;
                flyR1[i] = w * 0.02f + rnd.nextFloat() * w * 0.07f;
                flyR2[i] = h * 0.01f + rnd.nextFloat() * h * 0.04f;
                flySp[i] = 0.004f + rnd.nextFloat() * 0.010f;
                flyP[i] = rnd.nextFloat() * 6.2832f;
            }

            cometX = new float[COMETS];
            cometY = new float[COMETS];
            cometVx = new float[COMETS];
            cometVy = new float[COMETS];
            cometLife = new int[COMETS];
            for (int i = 0; i < COMETS; i++) {
                cometLife[i] = 0;
            }

            snowX = new float[snowCount];
            snowY = new float[snowCount];
            snowS = new float[snowCount];
            snowR = new float[snowCount];
            for (int i = 0; i < snowCount; i++) {
                respawnSnow(i, true);
            }

            colsF = (w / 13) + 1;
            colYF = new float[colsF];
            colSpF = new float[colsF];
            for (int c = 0; c < colsF; c++) {
                colYF[c] = rnd.nextFloat() * h;
                colSpF[c] = 1.2f + rnd.nextFloat() * 2.5f;
            }
            colsN = (w / COL_W) + 1;
            colYN = new float[colsN];
            colSpN = new float[colsN];
            for (int c = 0; c < colsN; c++) {
                colYN[c] = rnd.nextFloat() * h;
                colSpN[c] = 3.5f + rnd.nextFloat() * 7f;
            }

            sparkX = new float[SPARKS];
            sparkY = new float[SPARKS];
            sparkVx = new float[SPARKS];
            sparkVy = new float[SPARKS];
            sparkLife = new int[SPARKS];

            ringX = new float[RINGS];
            ringY = new float[RINGS];
            ringR = new float[RINGS];
            ringLife = new int[RINGS];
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
                drawBackground(canvas);
                drawAurora(canvas);
                drawStars(canvas);
                drawComets(canvas);
                drawFireflies(canvas);
                drawMatrixFar(canvas);
                drawMatrixNear(canvas);
                drawSnow(canvas);
                drawSparks(canvas);
                drawLightning(canvas);
                drawVignette(canvas);
            } finally {
                if (canvas != null) {
                    try {
                        holder.unlockCanvasAndPost(canvas);
                    } catch (IllegalStateException ignored) {
                    }
                }
            }
        }

        private void drawBackground(Canvas canvas) {
            if (bg == null) {
                return;
            }
            float zoom = 1.06f + 0.035f * (float) Math.sin(tick / 700.0);
            float drift = (float) Math.sin(tick / 1100.0) * w * 0.014f + (xOffset - 0.5f) * w * 0.05f;
            cam.reset();
            cam.setScale(zoom, zoom, w * 0.5f, h * 0.45f);
            cam.postTranslate(drift, (float) Math.sin(tick / 900.0) * h * 0.009f);
            canvas.drawBitmap(bg, cam, paint);
        }

        private void drawAurora(Canvas canvas) {
            ribbon(canvas, h * 0.15f, h * 0.075f, 0.9f, Color.argb(85, 0, 255, 136), (int) tick);
            ribbon(canvas, h * 0.24f, h * 0.095f, 1.4f, Color.argb(60, 0, 200, 255), (int) tick + 900);
            ribbon(canvas, h * 0.33f, h * 0.06f, 0.6f, Color.argb(70, 255, 140, 0), (int) tick + 1800);
        }

        private void ribbon(Canvas canvas, float baseY, float amp, float speed, int color, int t) {
            float top = baseY - amp - h * 0.09f;
            float bot = baseY + amp + h * 0.09f;
            LinearGradient g = new LinearGradient(0f, top, 0f, bot,
                    new int[]{Color.TRANSPARENT, color, Color.TRANSPARENT},
                    new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP);
            addPaint.setShader(g);
            addPaint.setStyle(Paint.Style.STROKE);
            float k1 = t * 0.004f * speed;
            float k2 = t * 0.0016f * speed;
            Path p = new Path();
            float step = w / 26f;
            for (float x = 0; x <= w + step; x += step) {
                float u = x / w;
                float y = baseY
                        + (float) Math.sin(k1 + u * 4.2) * amp * 0.7f
                        + (float) Math.sin(k2 + u * 9.1) * amp * 0.3f;
                if (x == 0) {
                    p.moveTo(x, y);
                } else {
                    p.lineTo(x, y);
                }
            }
            addPaint.setStrokeWidth(h * 0.045f * (0.88f + 0.12f * (float) Math.sin(t * 0.011 + baseY)));
            canvas.drawPath(p, addPaint);
            addPaint.setShader(null);
            addPaint.setStyle(Paint.Style.FILL);
        }

        private void drawStars(Canvas canvas) {
            float par = (xOffset - 0.5f);
            for (int i = 0; i < STAR_COUNT; i++) {
                starP[i] += 0.045f;
                float tw = 0.3f + 0.7f * Math.abs((float) Math.sin(starP[i] + i));
                float a;
                if (starLayer[i] == 0) {
                    a = 0.35f * tw;
                } else if (starLayer[i] == 1) {
                    a = 0.6f * tw;
                } else {
                    a = 0.95f * tw;
                }
                paint.setColor(Color.argb((int) (a * 255), 255, 255, 255));
                float sx = starX[i] - par * w * 0.02f * starLayer[i];
                canvas.drawCircle(sx, starY[i], starR[i], paint);
                if (starLayer[i] == 2 && tw > 0.75f) {
                    addPaint.setShader(null);
                    addPaint.setColor(Color.argb((int) (70 * tw), 180, 255, 220));
                    canvas.drawCircle(sx, starY[i], starR[i] * 3f, addPaint);
                }
            }
        }

        private void drawComets(Canvas canvas) {
            for (int i = 0; i < COMETS; i++) {
                if (cometLife[i] == 0) {
                    if (rnd.nextInt(400) == 0) {
                        cometX[i] = w * 0.1f + rnd.nextFloat() * w * 0.8f;
                        cometY[i] = h * 0.02f + rnd.nextFloat() * h * 0.12f;
                        float dir = rnd.nextBoolean() ? 1f : -1f;
                        cometVx[i] = dir * (11f + rnd.nextFloat() * 7f);
                        cometVy[i] = 6f + rnd.nextFloat() * 3f;
                        cometLife[i] = 34;
                    }
                    continue;
                }
                cometLife[i]--;
                float a = cometLife[i] / 34f;
                for (int s = 0; s < 6; s++) {
                    float k = 1f - s / 6f;
                    addPaint.setShader(null);
                    addPaint.setColor(Color.argb((int) (a * 190 * k), 200, 255, 235));
                    addPaint.setStrokeWidth(2.6f * k + 0.6f);
                    canvas.drawLine(
                            cometX[i] - cometVx[i] * s * 1.6f,
                            cometY[i] - cometVy[i] * s * 1.6f,
                            cometX[i] - cometVx[i] * (s + 1) * 1.6f,
                            cometY[i] - cometVy[i] * (s + 1) * 1.6f,
                            addPaint);
                }
                addPaint.setShader(null);
                addPaint.setColor(Color.argb((int) (a * 255), 255, 255, 255));
                canvas.drawCircle(cometX[i], cometY[i], 2.6f, addPaint);
                cometX[i] += cometVx[i];
                cometY[i] += cometVy[i];
                if (cometLife[i] == 0 || cometX[i] < -80 || cometX[i] > w + 80 || cometY[i] > h) {
                    cometLife[i] = 0;
                }
            }
            addPaint.setStrokeWidth(1f);
        }

        private void drawFireflies(Canvas canvas) {
            for (int i = 0; i < FLY_COUNT; i++) {
                float x = flyCx[i] + (float) Math.sin(tick * flySp[i] + flyP[i]) * flyR1[i];
                float y = flyCy[i] + (float) Math.cos(tick * flySp[i] * 0.8f + flyP[i] * 2f) * flyR2[i];
                float pulse = 0.35f + 0.65f * Math.abs((float) Math.sin(tick * 0.03f + flyP[i] * 3f));
                boolean orange = (i % 3) == 0;
                if (orange) {
                    addPaint.setColor(Color.argb((int) (150 * pulse), 255, 170, 60));
                } else {
                    addPaint.setColor(Color.argb((int) (140 * pulse), 140, 255, 170));
                }
                canvas.drawCircle(x, y, 2.2f, addPaint);
                addPaint.setColor(Color.argb((int) (45 * pulse),
                        orange ? 255 : 120, orange ? 190 : 255, orange ? 80 : 190));
                canvas.drawCircle(x, y, 9f, addPaint);
            }
        }

        private void drawMatrixFar(Canvas canvas) {
            paint.setTextSize(11f);
            for (int c = 0; c < colsF; c++) {
                colYF[c] += colSpF[c];
                if (colYF[c] - 6 * 13f > h) {
                    colYF[c] = 0f;
                    colSpF[c] = 1.2f + rnd.nextFloat() * 2.5f;
                }
                float x = c * 13f + 2f - (xOffset - 0.5f) * w * 0.015f;
                for (int k = 0; k < 6; k++) {
                    float y = colYF[c] - k * 13f;
                    if (y < 0 || y > h) {
                        continue;
                    }
                    int a = Math.max(0, 26 - k * 5);
                    if (k == 0) {
                        paint.setColor(Color.argb(90, 0, 255, 150));
                    } else {
                        paint.setColor(Color.argb(a, 0, 255, 136));
                    }
                    canvas.drawText(String.valueOf(GLYPHS.charAt(rnd.nextInt(GLYPHS.length()))), x, y, paint);
                }
            }
        }

        private void drawMatrixNear(Canvas canvas) {
            paint.setTextSize(22f);
            for (int c = 0; c < colsN; c++) {
                boolean orange = (c % 7) == 3;
                colYN[c] += colSpN[c];
                if (colYN[c] - 8 * 24f > h) {
                    colYN[c] = 0f;
                    colSpN[c] = 3.5f + rnd.nextFloat() * 7f;
                }
                float x = c * COL_W + 4f - (xOffset - 0.5f) * w * 0.03f;
                for (int k = 0; k < 8; k++) {
                    float y = colYN[c] - k * 24f;
                    if (y < 0 || y > h) {
                        continue;
                    }
                    char g = GLYPHS.charAt(rnd.nextInt(GLYPHS.length()));
                    if (k == 0) {
                        addPaint.setShader(null);
                        addPaint.setColor(orange ? Color.argb(90, 255, 170, 40) : Color.argb(80, 120, 255, 180));
                        canvas.drawCircle(x + 8f, y - 7f, 11f, addPaint);
                        paint.setColor(Color.argb(230, 255, 255, 255));
                    } else {
                        int a = Math.max(0, 60 - k * 8);
                        if (orange) {
                            paint.setColor(Color.argb(a, 255, 136, 0));
                        } else {
                            paint.setColor(Color.argb(a, 0, 255, 136));
                        }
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
                    addPaint.setShader(null);
                    addPaint.setColor(Color.argb(70, 255, 170, 60));
                    canvas.drawCircle(snowX[i], snowY[i], snowR[i] * 2.4f, addPaint);
                    addPaint.setColor(Color.argb(200, 255, 200, 130));
                    canvas.drawCircle(snowX[i], snowY[i], snowR[i], addPaint);
                } else {
                    paint.setColor(Color.argb(150, 255, 255, 255));
                    canvas.drawCircle(snowX[i], snowY[i], snowR[i], paint);
                }
            }
        }

        private void drawSparks(Canvas canvas) {
            for (int i = 0; i < SPARKS; i++) {
                if (sparkLife[i] > 0) {
                    sparkLife[i]--;
                    sparkX[i] += sparkVx[i];
                    sparkY[i] += sparkVy[i];
                    sparkVy[i] += 0.22f;
                    float a = sparkLife[i] / 42f;
                    addPaint.setShader(null);
                    addPaint.setColor(Color.argb((int) (a * 220), 255, 190, 90));
                    canvas.drawCircle(sparkX[i], sparkY[i], 2.4f, addPaint);
                }
            }
            for (int i = 0; i < RINGS; i++) {
                if (ringLife[i] > 0) {
                    ringLife[i]--;
                    ringR[i] += w * 0.018f;
                    float a = ringLife[i] / 30f;
                    addPaint.setShader(null);
                    addPaint.setStyle(Paint.Style.STROKE);
                    addPaint.setStrokeWidth(3f);
                    addPaint.setColor(Color.argb((int) (a * 200), 120, 255, 170));
                    canvas.drawCircle(ringX[i], ringY[i], ringR[i], addPaint);
                    addPaint.setStrokeWidth(1.5f);
                    addPaint.setColor(Color.argb((int) (a * 140), 255, 170, 60));
                    canvas.drawCircle(ringX[i], ringY[i], ringR[i] * 0.6f, addPaint);
                    addPaint.setStyle(Paint.Style.FILL);
                }
            }
            addPaint.setStrokeWidth(1f);
        }

        private void drawLightning(Canvas canvas) {
            if (flashLife == 0) {
                if (--nextFlash <= 0) {
                    nextFlash = 260 + rnd.nextInt(420);
                    flashLife = 6 + rnd.nextInt(4);
                    boltSegs = 8 + rnd.nextInt(8);
                    float x = w * (0.15f + rnd.nextFloat() * 0.7f);
                    float y = 0f;
                    for (int i = 0; i < boltSegs; i++) {
                        bolt[2 * i] = x;
                        bolt[2 * i + 1] = y;
                        x += (rnd.nextFloat() - 0.5f) * w * 0.06f;
                        y += h * 0.55f / boltSegs;
                    }
                }
                return;
            }
            flashLife--;
            float fade = flashLife / 10f;
            addPaint.setShader(null);
            addPaint.setStyle(Paint.Style.STROKE);
            for (int pass = 0; pass < 2; pass++) {
                if (pass == 0) {
                    addPaint.setStrokeWidth(7f);
                    addPaint.setColor(Color.argb((int) (70 * fade), 150, 255, 210));
                } else {
                    addPaint.setStrokeWidth(2.4f);
                    addPaint.setColor(Color.argb((int) (200 * fade), 210, 255, 240));
                }
                for (int i = 0; i < boltSegs - 1; i++) {
                    canvas.drawLine(bolt[2 * i], bolt[2 * i + 1], bolt[2 * i + 2], bolt[2 * i + 3], addPaint);
                }
            }
            addPaint.setStyle(Paint.Style.FILL);
            canvas.drawColor(Color.argb((int) (26 * fade), 120, 255, 200));
        }

        private void drawVignette(Canvas canvas) {
            paint.setShader(horizonGlow);
            canvas.drawRect(0, h * 0.7f, w, h, paint);
            paint.setShader(vignette);
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(null);
        }
    }
}
