package com.android.modding.tools.helpers;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

/**
 * Concert Stage Lighting & Laser Beams View.
 * Renders moving volumetric spotlights and laser beams to recreate
 * a live rock concert / stage lighting atmosphere.
 */
public class ConcertStageLightsView extends View {

    public static final int STYLE_ROCK_CONCERT = 0;
    public static final int STYLE_CYBERPUNK_LASERS = 1;
    public static final int STYLE_STADIUM_SEARCHLIGHTS = 2;
    public static final int STYLE_AURORA_GLOW = 3;

    public static final String[] STYLE_NAMES = {
            "🎸 Rock Concert Beams (রক কনসার্ট স্পটলাইট)",
            "🌈 Cyberpunk Lasers (সাইবারপাঙ্ক লেজার)",
            "🌌 Stadium Searchlights (স্টেডিয়াম সার্চলাইট)",
            "🎆 Aurora Stage Glow (অরোরা কনসার্ট গ্লো)"
    };

    private final Paint beamPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint laserPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path beamPath = new Path();

    private int lightingStyle = STYLE_ROCK_CONCERT;
    private boolean isLightingEnabled = true;
    private long startTime;

    public ConcertStageLightsView(Context context) {
        super(context);
        init();
    }

    public ConcertStageLightsView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        startTime = SystemClock.uptimeMillis();
        laserPaint.setStrokeCap(Paint.Cap.ROUND);
        beamPaint.setStyle(Paint.Style.FILL);
    }

    public void setLightingEnabled(boolean enabled) {
        this.isLightingEnabled = enabled;
        setVisibility(enabled ? VISIBLE : GONE);
        if (enabled) {
            postInvalidateOnAnimation();
        }
    }

    public boolean isLightingEnabled() {
        return isLightingEnabled;
    }

    public void setLightingStyle(int style) {
        this.lightingStyle = Math.max(0, Math.min(style, STYLE_AURORA_GLOW));
        postInvalidateOnAnimation();
    }

    public int getLightingStyle() {
        return lightingStyle;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!isLightingEnabled) return;

        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        long elapsed = SystemClock.uptimeMillis() - startTime;
        float timeSec = elapsed / 1000.0f;

        switch (lightingStyle) {
            case STYLE_ROCK_CONCERT:
                drawRockConcertBeams(canvas, w, h, timeSec);
                break;
            case STYLE_CYBERPUNK_LASERS:
                drawCyberpunkLasers(canvas, w, h, timeSec);
                break;
            case STYLE_STADIUM_SEARCHLIGHTS:
                drawStadiumSearchlights(canvas, w, h, timeSec);
                break;
            case STYLE_AURORA_GLOW:
                drawAuroraGlow(canvas, w, h, timeSec);
                break;
        }

        postInvalidateOnAnimation();
    }

    /**
     * 5 moving volumetric spotlight cones sweeping across stage.
     */
    private void drawRockConcertBeams(Canvas canvas, int w, int h, float t) {
        int[] beamColors = {
                0x5500E5FF, // Cyan
                0x55E040FB, // Magenta
                0x5500E676, // Neon Green
                0x55FFD600, // Gold
                0x557C4DFF  // Purple
        };

        float[] sourceX = {
                w * 0.10f,
                w * 0.30f,
                w * 0.50f,
                w * 0.70f,
                w * 0.90f
        };

        for (int i = 0; i < 5; i++) {
            float speed = 0.8f + (i * 0.25f);
            float offset = i * 1.25f;
            float sweepAngle = (float) Math.sin((t * speed) + offset) * 42f; // degrees sweep

            float apexX = sourceX[i];
            float apexY = 0f;

            // Target position at bottom
            float targetCenterX = apexX + (float) Math.tan(Math.toRadians(sweepAngle)) * h;
            float coneWidth = w * 0.22f;

            beamPath.reset();
            beamPath.moveTo(apexX, apexY);
            beamPath.lineTo(targetCenterX - coneWidth / 2f, h * 0.95f);
            beamPath.lineTo(targetCenterX + coneWidth / 2f, h * 0.95f);
            beamPath.close();

            int color = beamColors[i % beamColors.length];
            LinearGradient lg = new LinearGradient(
                    apexX, apexY, targetCenterX, h * 0.95f,
                    color, 0x00000000, Shader.TileMode.CLAMP
            );
            beamPaint.setShader(lg);
            canvas.drawPath(beamPath, beamPaint);

            // Draw apex glowing bulb
            glowPaint.setColor(color | 0xAA000000);
            canvas.drawCircle(apexX, apexY, 14f, glowPaint);
        }
    }

    /**
     * High-speed criss-crossing neon laser beams.
     */
    private void drawCyberpunkLasers(Canvas canvas, int w, int h, float t) {
        int[] laserColors = {0xFF00E5FF, 0xFFFF007F, 0xFF00FF66, 0xFFFFEA00};

        laserPaint.setStyle(Paint.Style.STROKE);

        for (int i = 0; i < 6; i++) {
            float speed = 1.2f + i * 0.4f;
            float phase = (float) Math.sin(t * speed + i);
            float startX = (i % 2 == 0) ? 0 : w;
            float startY = h * (0.05f + (i * 0.08f));

            float endX = (i % 2 == 0) ? w : 0;
            float endY = h * (0.4f + phase * 0.35f);

            int baseCol = laserColors[i % laserColors.length];

            // Outer laser glow
            laserPaint.setStrokeWidth(9f);
            laserPaint.setColor((baseCol & 0x00FFFFFF) | 0x44000000);
            canvas.drawLine(startX, startY, endX, endY, laserPaint);

            // Core laser line
            laserPaint.setStrokeWidth(2.5f);
            laserPaint.setColor(baseCol);
            canvas.drawLine(startX, startY, endX, endY, laserPaint);

            // Laser hit spot
            glowPaint.setColor(baseCol);
            canvas.drawCircle(endX, endY, 6f, glowPaint);
        }
    }

    /**
     * Massive stadium searchlights rotating through the night sky.
     */
    private void drawStadiumSearchlights(Canvas canvas, int w, int h, float t) {
        float[] bases = {w * 0.15f, w * 0.85f};
        int[] searchColors = {0x6600E5FF, 0x667C4DFF};

        for (int i = 0; i < 2; i++) {
            float base = bases[i];
            float angle = (float) Math.sin(t * 0.7f + (i * Math.PI)) * 36f;
            float targetX = base + (float) Math.tan(Math.toRadians(angle)) * (h * 1.1f);
            float coneRadius = w * 0.35f;

            beamPath.reset();
            beamPath.moveTo(base, h * 0.02f);
            beamPath.lineTo(targetX - coneRadius, h);
            beamPath.lineTo(targetX + coneRadius, h);
            beamPath.close();

            int col = searchColors[i];
            LinearGradient lg = new LinearGradient(
                    base, 0f, targetX, h,
                    col, 0x00000000, Shader.TileMode.CLAMP
            );
            beamPaint.setShader(lg);
            canvas.drawPath(beamPath, beamPaint);
        }
    }

    /**
     * Flowing multi-wave aurora concert atmosphere glow.
     */
    private void drawAuroraGlow(Canvas canvas, int w, int h, float t) {
        for (int i = 0; i < 3; i++) {
            float cx = w * (0.3f + 0.4f * (float) Math.sin(t * 0.6f + i));
            float cy = h * (0.15f + 0.1f * (float) Math.cos(t * 0.8f + i * 1.5f));
            float radius = w * 0.45f;

            int[] colors = (i == 0)
                    ? new int[]{0x4400E5FF, 0x00000000}
                    : (i == 1 ? new int[]{0x44E040FB, 0x00000000} : new int[]{0x3300E676, 0x00000000});

            RadialGradient rg = new RadialGradient(cx, cy, radius, colors, null, Shader.TileMode.CLAMP);
            beamPaint.setShader(rg);
            canvas.drawCircle(cx, cy, radius, beamPaint);
        }
    }
}
