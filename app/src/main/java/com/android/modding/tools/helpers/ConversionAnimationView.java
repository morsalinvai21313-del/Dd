package com.android.modding.tools.helpers;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Universal Multi-Engine Procedural Visual Animation View.
 * Powers the 5 brand-new, ultra-modern loading & conversion animations
 * across Dialog Maker, Toast Maker, Code Converter, and Settings Studio.
 */
public class ConversionAnimationView extends View {

    private Paint bgPaint;
    private Paint gridPaint;
    private Paint glowPaint;
    private Paint ringPaint;
    private Paint arcPaint;
    private Paint panelBgPaint;
    private Paint panelStrokePaint;
    private Paint laserPaint;
    private Paint streamPaint;
    private Paint textPaint;
    private Paint subTextPaint;
    private Paint badgeTextPaint;
    private Paint percentPaint;
    private Paint particlePaint;
    private Paint stepNodePaint;

    private final RectF coreInnerRect = new RectF();
    private final RectF pipelineCardRect = new RectF();
    private final RectF progressTrackRect = new RectF();
    private final RectF progressFillRect = new RectF();
    private final RectF tempRect = new RectF();

    private final Path hexPath = new Path();

    private ValueAnimator loopAnimator;
    private float animPhase = 0f;
    private float continuousTime = 0f;
    private int progress = 0;
    private int currentStepIndex = 0;
    private String currentStepText = "Initializing Dalvik Compiler...";
    private String sourceLang = "INPUT";
    private String targetLang = "OUTPUT";

    // Active Visual Animation Configuration (5 brand new engines)
    private int activeEngineType = ConverterAnimationManager.ENGINE_COSMIC_NEBULA;
    private int activePaletteType = ConverterAnimationManager.PALETTE_SIGNATURE;
    private boolean overdriveParticles = true;
    private String activeHeaderBanner = "🌌 COSMIC NEBULA & PULSAR VORTEX 🌌";
    private String activeStyleTitle = "1. Cosmic Nebula & Pulsar Vortex";

    // Resolved active theme colors
    private int themePrimary = 0xFF7C4DFF;
    private int themeSecondary = 0xFF00E5FF;
    private int themeAccent = 0xFFFF4081;
    private int themeBgTop = 0xFF050314;
    private int themeBgMid = 0xFF10082E;

    private static final String[] STEP_SHORT_LABELS = {
            "PARSE", "TREE", "TRANSFORM", "OPTIMIZE", "VERIFY", "DONE"
    };

    private static class SparkParticle {
        float x, y;
        float vx, vy;
        float alpha;
        float radius;
        int color;
        float angle;
        float orbitRadius;
        float orbitSpeed;
    }

    private final List<SparkParticle> sparks = new ArrayList<>();
    private final Random random = new Random(42);

    public ConversionAnimationView(Context context) {
        super(context);
        init(context);
    }

    public ConversionAnimationView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public ConversionAnimationView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        Typeface boldTf = MorsalinViewInflater.getAppTypeface(context, true);

        bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setStyle(Paint.Style.FILL);

        gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(1.4f);

        glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glowPaint.setStyle(Paint.Style.FILL);

        ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        ringPaint.setStyle(Paint.Style.STROKE);

        arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);

        panelBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        panelBgPaint.setStyle(Paint.Style.FILL);

        panelStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        panelStrokePaint.setStyle(Paint.Style.STROKE);
        panelStrokePaint.setStrokeWidth(3f);

        laserPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        laserPaint.setStyle(Paint.Style.STROKE);

        streamPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        streamPaint.setStyle(Paint.Style.STROKE);
        streamPaint.setStrokeCap(Paint.Cap.ROUND);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(boldTf);

        subTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        subTextPaint.setColor(0xFF00E5FF);
        subTextPaint.setTextAlign(Paint.Align.CENTER);
        subTextPaint.setTypeface(boldTf);

        badgeTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        badgeTextPaint.setColor(Color.WHITE);
        badgeTextPaint.setTextAlign(Paint.Align.CENTER);
        badgeTextPaint.setTypeface(boldTf);

        percentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        percentPaint.setColor(Color.WHITE);
        percentPaint.setTextAlign(Paint.Align.CENTER);
        percentPaint.setTypeface(boldTf);

        particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        particlePaint.setStyle(Paint.Style.FILL);

        stepNodePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        loadSelectedFromPrefs();
    }

    public void applyAnimationConfig(ConverterAnimationManager.ConverterAnimItem item) {
        if (item == null) return;
        this.activeEngineType = item.engineType;
        this.activePaletteType = item.paletteType;
        this.overdriveParticles = item.overdriveParticles;
        this.activeHeaderBanner = item.headerBanner;
        this.activeStyleTitle = item.name;
        resolveThemeColors();
        seedParticles();
        invalidate();
    }

    public void loadSelectedFromPrefs() {
        ConverterAnimationManager.ConverterAnimItem item =
                ConverterAnimationManager.resolveAnimationForConversion(getContext());
        applyAnimationConfig(item);
    }

    public String getActiveStyleTitle() {
        return activeStyleTitle;
    }

    private void resolveThemeColors() {
        if (activePaletteType == ConverterAnimationManager.PALETTE_CYBER_NEON) {
            themePrimary = 0xFF00E5FF;
            themeSecondary = 0xFFFF2A85;
            themeAccent = 0xFF69F0AE;
            themeBgTop = 0xFF02090F;
            themeBgMid = 0xFF051724;
            return;
        } else if (activePaletteType == ConverterAnimationManager.PALETTE_MATRIX_GREEN) {
            themePrimary = 0xFF00FF66;
            themeSecondary = 0xFF00E5FF;
            themeAccent = 0xFFB9F6CA;
            themeBgTop = 0xFF020B05;
            themeBgMid = 0xFF051A0D;
            return;
        } else if (activePaletteType == ConverterAnimationManager.PALETTE_RED_OVERDRIVE) {
            themePrimary = 0xFFFF1744;
            themeSecondary = 0xFFFFD600;
            themeAccent = 0xFFFF5252;
            themeBgTop = 0xFF140502;
            themeBgMid = 0xFF2B0B04;
            return;
        } else if (activePaletteType == ConverterAnimationManager.PALETTE_QUANTUM_VIOLET) {
            themePrimary = 0xFFB388FF;
            themeSecondary = 0xFF00E5FF;
            themeAccent = 0xFFEA80FC;
            themeBgTop = 0xFF080417;
            themeBgMid = 0xFF14092E;
            return;
        } else if (activePaletteType == ConverterAnimationManager.PALETTE_SOLAR_GOLD) {
            themePrimary = 0xFFFFAB00;
            themeSecondary = 0xFFFF3D00;
            themeAccent = 0xFFFFEA00;
            themeBgTop = 0xFF120902;
            themeBgMid = 0xFF241205;
            return;
        }

        // Signature Palette mapped to the 5 engines
        switch (activeEngineType) {
            case ConverterAnimationManager.ENGINE_CYBER_HEX_SHIELD:
                themePrimary = 0xFF00E5FF;
                themeSecondary = 0xFF00FF66;
                themeAccent = 0xFFFFFFFF;
                themeBgTop = 0xFF02090F;
                themeBgMid = 0xFF051724;
                break;
            case ConverterAnimationManager.ENGINE_NEON_WARP_TUNNEL:
                themePrimary = 0xFFFF2A85;
                themeSecondary = 0xFF00E5FF;
                themeAccent = 0xFFEA80FC;
                themeBgTop = 0xFF0B0212;
                themeBgMid = 0xFF1A0629;
                break;
            case ConverterAnimationManager.ENGINE_PHOENIX_INFERNO:
                themePrimary = 0xFFFF6D00;
                themeSecondary = 0xFFFFD600;
                themeAccent = 0xFFFF1744;
                themeBgTop = 0xFF140502;
                themeBgMid = 0xFF2B0B04;
                break;
            case ConverterAnimationManager.ENGINE_QUANTUM_COLLIDER:
                themePrimary = 0xFF00E5FF;
                themeSecondary = 0xFF69F0AE;
                themeAccent = 0xFFFFFFFF;
                themeBgTop = 0xFF030A14;
                themeBgMid = 0xFF07192B;
                break;
            case ConverterAnimationManager.ENGINE_SOLAR_ECLIPSE:
                themePrimary = 0xFFFFAB00;
                themeSecondary = 0xFFFFD600;
                themeAccent = 0xFFFFFFFF;
                themeBgTop = 0xFF08020D;
                themeBgMid = 0xFF170821;
                break;
            case ConverterAnimationManager.ENGINE_WIRE_POLYHEDRON:
                themePrimary = 0xFF00E5FF;
                themeSecondary = 0xFFFF007F;
                themeAccent = 0xFFFFFFFF;
                themeBgTop = 0xFF020914;
                themeBgMid = 0xFF051726;
                break;
            case ConverterAnimationManager.ENGINE_AURORA_BOREALIS:
                themePrimary = 0xFF00E676;
                themeSecondary = 0xFF00E5FF;
                themeAccent = 0xFFE040FB;
                themeBgTop = 0xFF010E09;
                themeBgMid = 0xFF021E18;
                break;
            case ConverterAnimationManager.ENGINE_TESLA_LIGHTNING:
                themePrimary = 0xFF2979FF;
                themeSecondary = 0xFF7C4DFF;
                themeAccent = 0xFF00F0FF;
                themeBgTop = 0xFF04061A;
                themeBgMid = 0xFF0A1033;
                break;
            case ConverterAnimationManager.ENGINE_CLOCKWORK_GEARS:
                themePrimary = 0xFFFFC107;
                themeSecondary = 0xFFFF8F00;
                themeAccent = 0xFFFFE082;
                themeBgTop = 0xFF140D05;
                themeBgMid = 0xFF26190A;
                break;
            case ConverterAnimationManager.ENGINE_COSMIC_NEBULA:
            default:
                themePrimary = 0xFF7C4DFF;
                themeSecondary = 0xFF00E5FF;
                themeAccent = 0xFFFF4081;
                themeBgTop = 0xFF050314;
                themeBgMid = 0xFF10082E;
                break;
        }
    }

    private void seedParticles() {
        sparks.clear();
        int sparkCount = overdriveParticles ? 48 : 30;
        for (int i = 0; i < sparkCount; i++) {
            SparkParticle sp = new SparkParticle();
            resetSpark(sp, 500, 400, i, sparkCount);
            sparks.add(sp);
        }
    }

    private void resetSpark(SparkParticle sp, float cx, float cy, int index, int total) {
        double angle = random.nextDouble() * Math.PI * 2.0;
        float speed = 1.4f + random.nextFloat() * 3.6f;
        sp.x = cx + (random.nextFloat() - 0.5f) * 32f;
        sp.y = cy + (random.nextFloat() - 0.5f) * 32f;
        sp.vx = (float) Math.cos(angle) * speed;
        sp.vy = (float) Math.sin(angle) * speed;
        sp.alpha = 0.55f + random.nextFloat() * 0.45f;
        sp.radius = 2.0f + random.nextFloat() * 3.2f;
        sp.angle = (float) ((index / (double) Math.max(1, total)) * Math.PI * 2.0);
        sp.orbitRadius = 0.25f + random.nextFloat() * 0.75f;
        sp.orbitSpeed = 0.025f + random.nextFloat() * 0.045f;
        int pick = random.nextInt(3);
        sp.color = pick == 0 ? themePrimary : (pick == 1 ? themeSecondary : themeAccent);
    }

    public void setConversionDirection(boolean forwardMode) {
        if (forwardMode) {
            sourceLang = "INPUT";
            targetLang = "OUTPUT";
        } else {
            sourceLang = "SOURCE";
            targetLang = "TARGET";
        }
        seedParticles();
        invalidate();
    }

    public void setLanguages(String srcLang, String dstLang) {
        this.sourceLang = (srcLang != null && !srcLang.trim().isEmpty()) ? srcLang.toUpperCase() : "INPUT";
        this.targetLang = (dstLang != null && !dstLang.trim().isEmpty()) ? dstLang.toUpperCase() : "OUTPUT";
        seedParticles();
        invalidate();
    }

    public void setProgressAndStage(float progressPercent, String stageBadge) {
        int p = Math.round(progressPercent);
        updateState(p, stageBadge != null ? stageBadge : "CONVERTING");
    }

    public void startParticleAnimation() {
        startAnimationLoop();
    }

    public void stopParticleAnimation() {
        stopAnimationLoop();
    }

    public void updateState(int progressPercent, String stepDescription) {
        this.progress = Math.max(0, Math.min(100, progressPercent));
        this.currentStepText = stepDescription;
        if (progressPercent < 18) currentStepIndex = 0;
        else if (progressPercent < 36) currentStepIndex = 1;
        else if (progressPercent < 56) currentStepIndex = 2;
        else if (progressPercent < 76) currentStepIndex = 3;
        else if (progressPercent < 96) currentStepIndex = 4;
        else currentStepIndex = 5;
        invalidate();
    }

    public void startAnimationLoop() {
        stopAnimationLoop();
        if (!ConverterAnimationManager.isConversionAnimEnabled(getContext())) {
            invalidate();
            return;
        }
        float speedMult = ConverterAnimationManager.getSavedSpeedMultiplier(getContext());
        loopAnimator = ValueAnimator.ofFloat(0f, 1f);
        loopAnimator.setDuration((long) (1800 / Math.max(0.25f, speedMult)));
        loopAnimator.setRepeatCount(ValueAnimator.INFINITE);
        loopAnimator.setInterpolator(new LinearInterpolator());
        loopAnimator.addUpdateListener(animation -> {
            float mult = ConverterAnimationManager.getSavedSpeedMultiplier(getContext());
            animPhase = (float) animation.getAnimatedValue();
            continuousTime += 0.032f * mult;
            advancePhysics();
            invalidate();
        });
        loopAnimator.start();
    }

    public void stopAnimationLoop() {
        if (loopAnimator != null) {
            loopAnimator.cancel();
            loopAnimator = null;
        }
    }

    private void advancePhysics() {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        float cx = w / 2f;
        float cy = h * 0.41f;
        for (int i = 0; i < sparks.size(); i++) {
            SparkParticle sp = sparks.get(i);
            sp.x += sp.vx;
            sp.y += sp.vy;
            sp.angle += sp.orbitSpeed;
            sp.alpha -= 0.016f;
            if (sp.alpha <= 0.05f) {
                resetSpark(sp, cx, cy, i, sparks.size());
            }
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopAnimationLoop();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        float density = getResources().getDisplayMetrics().density;
        float cx = w / 2f;
        float cy = h * 0.50f;

        // 1. Deep Atmospheric Background
        bgPaint.setShader(new LinearGradient(
                0, 0, 0, h,
                new int[]{themeBgTop, themeBgMid, themeBgTop},
                new float[]{0f, 0.52f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRect(0, 0, w, h, bgPaint);

        // 2. Engine-Specific Background Layer
        drawEngineBackgroundLayer(canvas, w, h, cx, cy, density);

        float coreRadius = Math.min(w * 0.28f, h * 0.38f);
        float leftBound = w * 0.05f;
        float rightBound = w * 0.95f;

        // 3. Center Spectacle Engine (10 Distinct Engines)
        switch (activeEngineType) {
            case ConverterAnimationManager.ENGINE_CYBER_HEX_SHIELD:
                drawCyberHexShieldCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_NEON_WARP_TUNNEL:
                drawNeonWarpTunnelCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_PHOENIX_INFERNO:
                drawPhoenixInfernoCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_QUANTUM_COLLIDER:
                drawQuantumColliderCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_SOLAR_ECLIPSE:
                drawSolarEclipseCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_WIRE_POLYHEDRON:
                drawWireframePolyhedronCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_AURORA_BOREALIS:
                drawAuroraBorealisCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_TESLA_LIGHTNING:
                drawTeslaLightningCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_CLOCKWORK_GEARS:
                drawClockworkGearsCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_COSMIC_NEBULA:
            default:
                drawCosmicNebulaCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
        }

        // 4. Ambient Sparks
        for (SparkParticle sp : sparks) {
            particlePaint.setColor(sp.color);
            particlePaint.setAlpha((int) (sp.alpha * 220));
            canvas.drawCircle(sp.x, sp.y, sp.radius, particlePaint);
        }
    }

    private void drawEngineBackgroundLayer(Canvas canvas, int w, int h, float cx, float cy, float density) {
        gridPaint.setColor((themePrimary & 0x00FFFFFF) | 0x16000000);
        float gridSpacing = 32f * density;
        float gridShift = (animPhase * gridSpacing);
        for (float x = -gridSpacing + gridShift; x < w + gridSpacing; x += gridSpacing) {
            canvas.drawLine(x, 0, x, h, gridPaint);
        }
        for (float y = -gridSpacing + gridShift; y < h + gridSpacing; y += gridSpacing) {
            canvas.drawLine(0, y, w, y, gridPaint);
        }

        float pulseScale = 1f + 0.10f * (float) Math.sin(animPhase * Math.PI * 2);
        float auraRadius = Math.min(w, h) * 0.44f * pulseScale;
        glowPaint.setShader(new RadialGradient(
                cx, cy, Math.max(1f, auraRadius),
                new int[]{
                        (themePrimary & 0x00FFFFFF) | 0x44000000,
                        (themeSecondary & 0x00FFFFFF) | 0x22000000,
                        0x00050814
                },
                new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(cx, cy, auraRadius, glowPaint);
    }

    // =========================================================================
    // 1. COSMIC NEBULA & PULSAR VORTEX
    // =========================================================================
    private void drawCosmicNebulaCenter(Canvas canvas, float leftEdge, float rightEdge,
                                        float cx, float cy, float coreRadius, float density) {
        ringPaint.setStrokeWidth(1.2f * density);
        for (int r = 1; r <= 3; r++) {
            float orbitR = coreRadius * (0.6f + r * 0.45f);
            ringPaint.setColor((themePrimary & 0x00FFFFFF) | (0x22000000 / r));
            canvas.drawCircle(cx, cy, orbitR, ringPaint);
        }

        // 4 Spiral Galaxy Nebula Arms
        for (int arm = 0; arm < 4; arm++) {
            double armBaseAngle = (animPhase * Math.PI * 2.0) + arm * (Math.PI / 2.0);
            for (int k = 2; k <= 22; k++) {
                float dist = (k / 22f) * coreRadius * 1.85f;
                double angle = armBaseAngle + (k * 0.16);
                float px = cx + (float) (Math.cos(angle) * dist);
                float py = cy + (float) (Math.sin(angle) * dist);

                particlePaint.setColor(k % 2 == 0 ? themePrimary : themeSecondary);
                int alpha = Math.max(15, (int) (180 * (1f - (k / 24f))));
                particlePaint.setAlpha(alpha);
                float pRadius = (2.4f + (k % 4) * 1.1f) * density;
                canvas.drawCircle(px, py, pRadius, particlePaint);
            }
        }

        // Orbiting Celestial Star Clusters (8 bodies with starlight flares)
        for (int i = 0; i < 8; i++) {
            double starAngle = (continuousTime * (0.8 + i * 0.2)) + i * (Math.PI / 4.0);
            float starDist = coreRadius * (0.7f + (i % 3) * 0.45f);
            float sx = cx + (float) (Math.cos(starAngle) * starDist);
            float sy = cy + (float) (Math.sin(starAngle) * starDist);

            particlePaint.setColor(i % 2 == 0 ? themeAccent : Color.WHITE);
            particlePaint.setAlpha(240);
            canvas.drawCircle(sx, sy, 3.2f * density, particlePaint);

            laserPaint.setColor(particlePaint.getColor());
            laserPaint.setAlpha(160);
            laserPaint.setStrokeWidth(1.2f * density);
            float flareLen = 7f * density;
            canvas.drawLine(sx - flareLen, sy, sx + flareLen, sy, laserPaint);
            canvas.drawLine(sx, sy - flareLen, sx, sy + flareLen, laserPaint);
        }

        // Pulsar Shockwave Rings (Expanding outward)
        arcPaint.setStrokeWidth(2.5f * density);
        for (int w = 0; w < 3; w++) {
            float phaseOffset = (animPhase + w * 0.333f) % 1f;
            float waveR = coreRadius * (0.4f + phaseOffset * 1.4f);
            int waveAlpha = (int) (220 * (1f - phaseOffset));
            arcPaint.setColor(themePrimary);
            arcPaint.setAlpha(waveAlpha);
            canvas.drawCircle(cx, cy, waveR, arcPaint);
        }

        // Central Pulsar Core
        float pulseScale = 1f + 0.14f * (float) Math.sin(continuousTime * 5f);
        float pulseR = coreRadius * 0.46f * pulseScale;
        glowPaint.setShader(new RadialGradient(
                cx, cy, pulseR,
                new int[]{0xFFFFFFFF, themeSecondary, (themePrimary & 0x00FFFFFF) | 0x88000000, 0x00000000},
                new float[]{0f, 0.35f, 0.75f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(cx, cy, pulseR, glowPaint);

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.62f, "COSMIC PULSAR", density);
    }

    // =========================================================================
    // 2. CYBER HOLOGRAM HEX-SHIELD
    // =========================================================================
    private void drawCyberHexShieldCenter(Canvas canvas, float leftEdge, float rightEdge,
                                          float cx, float cy, float coreRadius, float density) {
        float hexR = coreRadius * 0.30f;
        float hDistX = hexR * 1.732f;
        float hDistY = hexR * 1.5f;

        float[][] hexCenters = new float[][]{
                {0, 0},
                {hDistX, 0}, {-hDistX, 0},
                {hDistX * 0.5f, hDistY}, {-hDistX * 0.5f, hDistY},
                {hDistX * 0.5f, -hDistY}, {-hDistX * 0.5f, -hDistY},
                {hDistX * 1.5f, hDistY}, {-hDistX * 1.5f, hDistY},
                {hDistX * 1.5f, -hDistY}, {-hDistX * 1.5f, -hDistY},
                {0, hDistY * 2f}, {0, -hDistY * 2f},
                {hDistX * 2f, 0}, {-hDistX * 2f, 0},
                {hDistX, hDistY * 2f}, {-hDistX, hDistY * 2f},
                {hDistX, -hDistY * 2f}, {-hDistX, -hDistY * 2f}
        };

        for (int i = 0; i < hexCenters.length; i++) {
            float hx = cx + hexCenters[i][0];
            float hy = cy + hexCenters[i][1];

            hexPath.reset();
            for (int k = 0; k < 6; k++) {
                double rad = Math.toRadians(k * 60 - 30);
                float px = hx + (float) (Math.cos(rad) * (hexR * 0.94f));
                float py = hy + (float) (Math.sin(rad) * (hexR * 0.94f));
                if (k == 0) hexPath.moveTo(px, py);
                else hexPath.lineTo(px, py);
            }
            hexPath.close();

            float pulse = (float) Math.sin(continuousTime * 3.5f + i * 0.6f);
            boolean active = pulse > 0.1f;

            panelBgPaint.setColor(active ? ((themePrimary & 0x00FFFFFF) | 0x40000000) : 0x14051020);
            canvas.drawPath(hexPath, panelBgPaint);

            ringPaint.setColor(active ? themePrimary : (themePrimary & 0x00FFFFFF) | 0x44000000);
            ringPaint.setStrokeWidth((active ? 2.0f : 1.0f) * density);
            canvas.drawPath(hexPath, ringPaint);

            if (active) {
                particlePaint.setColor(themeAccent);
                particlePaint.setAlpha(200);
                canvas.drawCircle(hx, hy, 2.2f * density, particlePaint);
            }
        }

        // 360-Degree Radar Scanner Sweep
        float sweepAngle = animPhase * 360f;
        double sweepRad = Math.toRadians(sweepAngle);
        float sweepLen = coreRadius * 1.55f;
        float sweepX = cx + (float) Math.cos(sweepRad) * sweepLen;
        float sweepY = cy + (float) Math.sin(sweepRad) * sweepLen;

        laserPaint.setColor(themePrimary);
        laserPaint.setStrokeWidth(2.2f * density);
        laserPaint.setAlpha(240);
        canvas.drawLine(cx, cy, sweepX, sweepY, laserPaint);

        tempRect.set(cx - sweepLen, cy - sweepLen, cx + sweepLen, cy + sweepLen);
        arcPaint.setStrokeWidth(sweepLen * 0.5f);
        arcPaint.setColor((themePrimary & 0x00FFFFFF) | 0x18000000);
        canvas.drawArc(tempRect, sweepAngle - 45f, 45f, false, arcPaint);

        // Tactical Reticle Brackets
        ringPaint.setStrokeWidth(1.6f * density);
        ringPaint.setColor(themeSecondary);
        float bracketDist = coreRadius * 1.45f;
        float bLen = 14f * density;
        canvas.drawLine(cx - bracketDist, cy - bracketDist, cx - bracketDist + bLen, cy - bracketDist, ringPaint);
        canvas.drawLine(cx - bracketDist, cy - bracketDist, cx - bracketDist, cy - bracketDist + bLen, ringPaint);
        canvas.drawLine(cx + bracketDist, cy - bracketDist, cx + bracketDist - bLen, cy - bracketDist, ringPaint);
        canvas.drawLine(cx + bracketDist, cy - bracketDist, cx + bracketDist, cy - bracketDist + bLen, ringPaint);
        canvas.drawLine(cx - bracketDist, cy + bracketDist, cx - bracketDist + bLen, cy + bracketDist, ringPaint);
        canvas.drawLine(cx - bracketDist, cy + bracketDist, cx - bracketDist, cy + bracketDist - bLen, ringPaint);
        canvas.drawLine(cx + bracketDist, cy + bracketDist, cx + bracketDist - bLen, cy + bracketDist, ringPaint);
        canvas.drawLine(cx + bracketDist, cy + bracketDist, cx + bracketDist, cy + bracketDist - bLen, ringPaint);

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.60f, "HEX-SHIELD", density);
    }

    // =========================================================================
    // 3. NEON VORTEX HYPERSPACE TUNNEL
    // =========================================================================
    private void drawNeonWarpTunnelCenter(Canvas canvas, float leftEdge, float rightEdge,
                                         float cx, float cy, float coreRadius, float density) {
        float maxDimension = Math.max(cx, cy) * 1.05f;

        for (int i = 0; i < 8; i++) {
            float z = ((animPhase * 1.3f) + i / 8f) % 1f;
            float scale = (float) Math.pow(z, 2.3);
            float r = coreRadius * 0.16f + maxDimension * scale;
            float rot = (continuousTime * 22f) + (z * 65f);

            int color = (i % 3 == 0) ? themePrimary : ((i % 3 == 1) ? themeSecondary : themeAccent);
            ringPaint.setColor(color);
            int alpha = Math.min(255, (int) (35 + 220 * z));
            ringPaint.setAlpha(alpha);
            ringPaint.setStrokeWidth((1.2f + 3.8f * z) * density);

            hexPath.reset();
            for (int k = 0; k < 8; k++) {
                double rad = Math.toRadians(k * 45 + rot);
                float px = cx + (float) (Math.cos(rad) * r);
                float py = cy + (float) (Math.sin(rad) * r * 0.88f);
                if (k == 0) hexPath.moveTo(px, py);
                else hexPath.lineTo(px, py);
            }
            hexPath.close();
            canvas.drawPath(hexPath, ringPaint);
        }

        laserPaint.setStrokeWidth(1.8f * density);
        for (int k = 0; k < 16; k++) {
            double angle = Math.toRadians(k * 22.5 + (animPhase * 45f));
            float startDist = coreRadius * (0.35f + (float) Math.sin(continuousTime * 3f + k) * 0.1f);
            float endDist = maxDimension * 0.95f;

            float x1 = cx + (float) Math.cos(angle) * startDist;
            float y1 = cy + (float) Math.sin(angle) * startDist * 0.88f;
            float x2 = cx + (float) Math.cos(angle) * endDist;
            float y2 = cy + (float) Math.sin(angle) * endDist * 0.88f;

            laserPaint.setColor(k % 2 == 0 ? themePrimary : themeSecondary);
            laserPaint.setAlpha(180);
            canvas.drawLine(x1, y1, x2, y2, laserPaint);
        }

        float coreGlowR = coreRadius * 0.38f;
        glowPaint.setShader(new RadialGradient(
                cx, cy, coreGlowR,
                new int[]{0xFFFFFFFF, themePrimary, (themeSecondary & 0x00FFFFFF) | 0x88000000, 0x00000000},
                new float[]{0f, 0.3f, 0.7f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(cx, cy, coreGlowR, glowPaint);

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.58f, "WARP TUNNEL", density);
    }

    // =========================================================================
    // 4. DRAGON FIRE & PHOENIX INFERNO
    // =========================================================================
    private void drawPhoenixInfernoCenter(Canvas canvas, float leftEdge, float rightEdge,
                                         float cx, float cy, float coreRadius, float density) {
        for (int i = 0; i < 12; i++) {
            double angle = Math.toRadians(i * 30 + (continuousTime * 15f));
            float flareLength = coreRadius * (0.85f + 0.35f * (float) Math.sin(continuousTime * 6f + i * 1.5f));
            float fx = cx + (float) Math.cos(angle) * flareLength;
            float fy = cy + (float) Math.sin(angle) * flareLength;

            laserPaint.setColor(i % 2 == 0 ? themePrimary : themeSecondary);
            laserPaint.setStrokeWidth(3.0f * density);
            laserPaint.setAlpha(200);
            canvas.drawLine(cx, cy, fx, fy, laserPaint);
        }

        streamPaint.setStrokeWidth(3.2f * density);
        float ribbonTop = cy - coreRadius * 1.45f;
        float ribbonBottom = cy + coreRadius * 1.45f;
        float ribbonSteps = 30;
        float dy = (ribbonBottom - ribbonTop) / ribbonSteps;

        hexPath.reset();
        for (int s = 0; s <= ribbonSteps; s++) {
            float y = ribbonBottom - s * dy;
            float x = cx + (float) Math.sin(continuousTime * 4.5f + s * 0.32f) * (coreRadius * 0.75f);
            if (s == 0) hexPath.moveTo(x, y);
            else hexPath.lineTo(x, y);
        }
        streamPaint.setColor(themePrimary);
        streamPaint.setAlpha(210);
        canvas.drawPath(hexPath, streamPaint);

        hexPath.reset();
        for (int s = 0; s <= ribbonSteps; s++) {
            float y = ribbonBottom - s * dy;
            float x = cx - (float) Math.sin(continuousTime * 4.5f + s * 0.32f) * (coreRadius * 0.75f);
            if (s == 0) hexPath.moveTo(x, y);
            else hexPath.lineTo(x, y);
        }
        streamPaint.setColor(themeSecondary);
        streamPaint.setAlpha(210);
        canvas.drawPath(hexPath, streamPaint);

        for (int i = 0; i < 28; i++) {
            float emberPhase = (animPhase + (i / 28f)) % 1f;
            float ey = ribbonBottom - (emberPhase * (ribbonBottom - ribbonTop + 40f * density));
            float drift = (float) Math.sin(continuousTime * 3f + i * 2f) * (coreRadius * 0.6f);
            float ex = cx + drift;

            particlePaint.setColor(i % 2 == 0 ? themeSecondary : themeAccent);
            int eAlpha = (int) (240 * (1f - emberPhase));
            particlePaint.setAlpha(Math.max(10, eAlpha));
            canvas.drawCircle(ex, ey, (1.8f + (i % 3) * 1.1f) * density, particlePaint);
        }

        float sunR = coreRadius * 0.52f;
        glowPaint.setShader(new RadialGradient(
                cx, cy, sunR,
                new int[]{0xFFFFFFFF, themeSecondary, themePrimary, 0x00FF1744},
                new float[]{0f, 0.35f, 0.75f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(cx, cy, sunR, glowPaint);

        ringPaint.setStrokeWidth(1.8f * density);
        ringPaint.setColor(themePrimary);
        ringPaint.setAlpha(180);
        float haloR = coreRadius * 1.18f;
        canvas.drawCircle(cx, cy, haloR, ringPaint);

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.60f, "PHOENIX INFERNO", density);
    }

    // =========================================================================
    // 5. QUANTUM PARTICLE COLLIDER
    // =========================================================================
    private void drawQuantumColliderCenter(Canvas canvas, float leftEdge, float rightEdge,
                                          float cx, float cy, float coreRadius, float density) {
        float outerRingR = coreRadius * 1.35f;
        float innerRingR = coreRadius * 0.82f;

        ringPaint.setStrokeWidth(2.2f * density);
        ringPaint.setColor(themePrimary);
        ringPaint.setAlpha(180);
        canvas.drawCircle(cx, cy, outerRingR, ringPaint);

        ringPaint.setStrokeWidth(1.8f * density);
        ringPaint.setColor(themeSecondary);
        ringPaint.setAlpha(180);
        canvas.drawCircle(cx, cy, innerRingR, ringPaint);

        for (int p = 0; p < 4; p++) {
            double oAngle = (animPhase * Math.PI * 2.0) + p * (Math.PI / 2.0);
            float opx = cx + (float) Math.cos(oAngle) * outerRingR;
            float opy = cy + (float) Math.sin(oAngle) * outerRingR;
            particlePaint.setColor(Color.WHITE);
            particlePaint.setAlpha(255);
            canvas.drawCircle(opx, opy, 4.2f * density, particlePaint);

            particlePaint.setColor(themePrimary);
            particlePaint.setAlpha(180);
            canvas.drawCircle(opx, opy, 7f * density, particlePaint);

            double iAngle = (-animPhase * Math.PI * 2.0) + p * (Math.PI / 2.0);
            float ipx = cx + (float) Math.cos(iAngle) * innerRingR;
            float ipy = cy + (float) Math.sin(iAngle) * innerRingR;
            particlePaint.setColor(Color.WHITE);
            particlePaint.setAlpha(255);
            canvas.drawCircle(ipx, ipy, 3.8f * density, particlePaint);
            particlePaint.setColor(themeSecondary);
            particlePaint.setAlpha(180);
            canvas.drawCircle(ipx, ipy, 6f * density, particlePaint);
        }

        streamPaint.setStrokeWidth(1.6f * density);
        streamPaint.setColor((themeAccent & 0x00FFFFFF) | 0x88000000);
        hexPath.reset();
        hexPath.moveTo(cx - outerRingR, cy - outerRingR * 0.4f);
        hexPath.cubicTo(cx - outerRingR * 0.5f, cy - outerRingR * 1.5f,
                cx + outerRingR * 0.5f, cy - outerRingR * 1.5f,
                cx + outerRingR, cy - outerRingR * 0.4f);
        canvas.drawPath(hexPath, streamPaint);

        hexPath.reset();
        hexPath.moveTo(cx - outerRingR, cy + outerRingR * 0.4f);
        hexPath.cubicTo(cx - outerRingR * 0.5f, cy + outerRingR * 1.5f,
                cx + outerRingR * 0.5f, cy + outerRingR * 1.5f,
                cx + outerRingR, cy + outerRingR * 0.4f);
        canvas.drawPath(hexPath, streamPaint);

        float pulse = (float) Math.abs(Math.sin(continuousTime * 6f));
        float flashR = coreRadius * (0.35f + pulse * 0.45f);
        glowPaint.setShader(new RadialGradient(
                cx, cy, flashR,
                new int[]{0xFFFFFFFF, themeAccent, themePrimary, 0x00000000},
                new float[]{0f, 0.28f, 0.65f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(cx, cy, flashR, glowPaint);

        laserPaint.setStrokeWidth(1.6f * density);
        for (int k = 0; k < 12; k++) {
            double rAngle = Math.toRadians(k * 30 + (continuousTime * 40f));
            float rLen = coreRadius * (0.55f + 0.35f * (float) Math.sin(continuousTime * 8f + k));
            float rx = cx + (float) Math.cos(rAngle) * rLen;
            float ry = cy + (float) Math.sin(rAngle) * rLen;
            laserPaint.setColor(k % 2 == 0 ? themeAccent : Color.WHITE);
            laserPaint.setAlpha((int) (230 * pulse));
            canvas.drawLine(cx, cy, rx, ry, laserPaint);
        }

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.60f, "QUANTUM COLLIDER", density);
    }

    // =========================================================================
    // 6. NEURAL AI SYNAPSE & BIO-CORTEX
    // =========================================================================
    private void drawNeuralSynapseCenter(Canvas canvas, float leftEdge, float rightEdge,
                                         float cx, float cy, float coreRadius, float density) {
        int nodeCount = 14;
        float[] nx = new float[nodeCount];
        float[] ny = new float[nodeCount];
        float[] nz = new float[nodeCount];

        float pitch = 0.32f;
        float cosPitch = (float) Math.cos(pitch);
        float sinPitch = (float) Math.sin(pitch);
        float sphereR = coreRadius * 1.12f;

        // Calculate 3D spherical positions with dynamic Y-axis rotation
        for (int i = 0; i < nodeCount; i++) {
            double phi = Math.acos(1.0 - 2.0 * (i + 0.5) / nodeCount);
            double theta = Math.PI * (1.0 + Math.sqrt(5.0)) * i + (continuousTime * 1.25);
            float x = (float) (sphereR * Math.sin(phi) * Math.cos(theta));
            float y = (float) (sphereR * Math.cos(phi));
            float z = (float) (sphereR * Math.sin(phi) * Math.sin(theta));

            nx[i] = cx + x;
            ny[i] = cy + y * cosPitch - z * sinPitch;
            nz[i] = y * sinPitch + z * cosPitch;
        }

        // Draw Synaptic Axons (Connecting Dendrites between nearby neural nodes)
        streamPaint.setStrokeWidth(1.6f * density);
        for (int i = 0; i < nodeCount; i++) {
            for (int j = i + 1; j < nodeCount; j++) {
                float dx = nx[i] - nx[j];
                float dy = ny[i] - ny[j];
                float dist = (float) Math.hypot(dx, dy);
                if (dist < sphereR * 1.15f) {
                    float depthNorm = Math.max(0.2f, (nz[i] + nz[j] + sphereR * 2f) / (sphereR * 4f));
                    streamPaint.setColor(themeSecondary);
                    streamPaint.setAlpha((int) (160 * depthNorm * (1f - dist / (sphereR * 1.15f))));
                    canvas.drawLine(nx[i], ny[i], nx[j], ny[j], streamPaint);

                    // Traveling Action Potential Electricity Spark Packet
                    float sparkProgress = (animPhase * 2f + (i * 3 + j) * 0.13f) % 1.0f;
                    float sx = nx[i] + (nx[j] - nx[i]) * sparkProgress;
                    float sy = ny[i] + (ny[j] - ny[i]) * sparkProgress;
                    particlePaint.setColor(Color.WHITE);
                    particlePaint.setAlpha((int) (240 * depthNorm));
                    canvas.drawCircle(sx, sy, 2.4f * density, particlePaint);
                }
            }
        }

        // Concentric Cognitive Brainwave EEG Ripples
        arcPaint.setStrokeWidth(1.8f * density);
        for (int w = 0; w < 3; w++) {
            float phase = (animPhase + w * 0.33f) % 1f;
            float rWave = coreRadius * (0.55f + phase * 0.95f);
            int alpha = (int) (180 * (1f - phase));
            arcPaint.setColor(themePrimary);
            arcPaint.setAlpha(alpha);
            canvas.drawCircle(cx, cy, rWave, arcPaint);
        }

        // Draw 3D Neural Nodes with Depth-Based Lighting
        for (int i = 0; i < nodeCount; i++) {
            float depth = (nz[i] + sphereR) / (sphereR * 2f); // 0.0 (back) to 1.0 (front)
            float nodeRadius = (2.8f + depth * 3.5f) * density;
            particlePaint.setColor(i % 2 == 0 ? themeSecondary : themeAccent);
            particlePaint.setAlpha((int) (60 + depth * 195));
            canvas.drawCircle(nx[i], ny[i], nodeRadius, particlePaint);

            // Node core glint
            if (depth > 0.6f) {
                particlePaint.setColor(Color.WHITE);
                particlePaint.setAlpha((int) (230 * depth));
                canvas.drawCircle(nx[i], ny[i], nodeRadius * 0.45f, particlePaint);
            }
        }

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.55f, "NEURAL SYNAPSE", density);
    }

    // =========================================================================
    // 7. BIOLUMINESCENT DEEP SEA ABYSS
    // =========================================================================
    private void drawBioluminescentAbyssCenter(Canvas canvas, float leftEdge, float rightEdge,
                                              float cx, float cy, float coreRadius, float density) {
        // Rhythmic oceanic respiration / bell contraction
        float breath = (float) Math.sin(continuousTime * 3.0f);
        float bellW = coreRadius * (0.94f + breath * 0.16f);
        float bellH = coreRadius * (0.76f - breath * 0.12f);
        float bellTop = cy - coreRadius * 0.85f - (breath * 10f * density);
        float bellBaseY = bellTop + bellH;

        // 1. Bioluminescent Deep Sea Aura
        glowPaint.setShader(new RadialGradient(
                cx, cy - coreRadius * 0.2f, coreRadius * 1.3f,
                new int[]{0x4400E5FF, 0x227C4DFF, 0x00050814},
                new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(cx, cy - coreRadius * 0.2f, coreRadius * 1.3f, glowPaint);

        // 2. Trailing Ethereal Tentacles (8 flowing fluid ribbons)
        int tentacleCount = 8;
        streamPaint.setStrokeCap(Paint.Cap.ROUND);
        for (int t = 0; t < tentacleCount; t++) {
            float tFrac = (float) t / (tentacleCount - 1);
            float anchorX = cx - bellW * 0.72f + tFrac * (bellW * 1.44f);
            float anchorY = bellBaseY - (float) Math.sin(tFrac * Math.PI) * (8f * density);

            hexPath.reset();
            hexPath.moveTo(anchorX, anchorY);

            int segments = 14;
            float segH = (coreRadius * 1.45f) / segments;
            for (int s = 1; s <= segments; s++) {
                float curY = anchorY + s * segH;
                float wave = (float) Math.sin(continuousTime * 4.2f + s * 0.38f + t * 0.7f);
                float curX = anchorX + wave * (12f * density * (s / (float) segments));
                hexPath.lineTo(curX, curY);

                // Phosphorescent micro-spores along the tentacles
                if (s % 4 == 0) {
                    particlePaint.setColor(t % 2 == 0 ? themeSecondary : 0xFF69F0AE);
                    particlePaint.setAlpha(190 - s * 10);
                    canvas.drawCircle(curX, curY, 2.2f * density, particlePaint);
                }
            }

            streamPaint.setColor(t % 2 == 0 ? themeSecondary : themePrimary);
            streamPaint.setStrokeWidth((3.0f - tFrac * 1.2f) * density);
            streamPaint.setAlpha(175);
            canvas.drawPath(hexPath, streamPaint);
        }

        // 3. Translucent Bioluminescent Jellyfish Bell (Dome)
        hexPath.reset();
        hexPath.moveTo(cx - bellW, bellBaseY);
        hexPath.cubicTo(
                cx - bellW * 0.95f, bellTop,
                cx + bellW * 0.95f, bellTop,
                cx + bellW, bellBaseY
        );
        // Scalloped undulating bottom margin
        hexPath.cubicTo(
                cx + bellW * 0.5f, bellBaseY + 12f * density,
                cx - bellW * 0.5f, bellBaseY + 12f * density,
                cx - bellW, bellBaseY
        );
        hexPath.close();

        // Bell interior luminescent gradient fill
        panelBgPaint.setShader(new RadialGradient(
                cx, bellTop + bellH * 0.4f, bellW * 1.1f,
                new int[]{0xAA00E5FF, 0x667C4DFF, 0x1A051A33},
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawPath(hexPath, panelBgPaint);

        // Specular Luminous Bell Rim
        laserPaint.setColor(Color.WHITE);
        laserPaint.setStrokeWidth(2.2f * density);
        laserPaint.setAlpha(220);
        canvas.drawPath(hexPath, laserPaint);

        // Inner glowing rhopalia organs (light nodes inside bell)
        for (int k = -2; k <= 2; k++) {
            float rx = cx + k * (bellW * 0.28f);
            float ry = bellTop + bellH * 0.45f + Math.abs(k) * (4f * density);
            particlePaint.setColor(themeAccent);
            particlePaint.setAlpha(240);
            canvas.drawCircle(rx, ry, 3.2f * density, particlePaint);
            particlePaint.setColor(Color.WHITE);
            canvas.drawCircle(rx, ry, 1.6f * density, particlePaint);
        }

        drawCoreProgressReadout(canvas, cx, cy + coreRadius * 0.15f, coreRadius * 0.52f, "BIOLUMINESCENT", density);
    }

    // =========================================================================
    // 8. 4D HOLOGRAPHIC TESSERACT MATRIX
    // =========================================================================
    private void drawTesseract4DCenter(Canvas canvas, float leftEdge, float rightEdge,
                                       float cx, float cy, float coreRadius, float density) {
        // Concentric Sacred Geometry Metatron Rings
        ringPaint.setStrokeWidth(1.2f * density);
        ringPaint.setColor((themePrimary & 0x00FFFFFF) | 0x33000000);
        canvas.drawCircle(cx, cy, coreRadius * 1.25f, ringPaint);
        canvas.drawCircle(cx, cy, coreRadius * 0.85f, ringPaint);

        for (int i = 0; i < 6; i++) {
            double angle = (continuousTime * 0.6) + i * (Math.PI / 3.0);
            float mx = cx + (float) Math.cos(angle) * (coreRadius * 0.85f);
            float my = cy + (float) Math.sin(angle) * (coreRadius * 0.85f);
            canvas.drawCircle(mx, my, coreRadius * 0.42f, ringPaint);
        }

        // 16 Vertices of a 4-Dimensional Hypercube (±1, ±1, ±1, ±1)
        float[][] v4 = new float[16][4];
        for (int i = 0; i < 16; i++) {
            v4[i][0] = ((i & 1) == 0 ? -1f : 1f);
            v4[i][1] = ((i & 2) == 0 ? -1f : 1f);
            v4[i][2] = ((i & 4) == 0 ? -1f : 1f);
            v4[i][3] = ((i & 8) == 0 ? -1f : 1f);
        }

        // Dual-plane 4D rotation: XW plane and YZ plane
        double aXW = continuousTime * 1.15;
        double aYZ = continuousTime * 0.78;
        float cosXW = (float) Math.cos(aXW), sinXW = (float) Math.sin(aXW);
        float cosYZ = (float) Math.cos(aYZ), sinYZ = (float) Math.sin(aYZ);

        float[] scrX = new float[16];
        float[] scrY = new float[16];
        float[] depthW = new float[16];

        for (int i = 0; i < 16; i++) {
            float x = v4[i][0];
            float y = v4[i][1];
            float z = v4[i][2];
            float w = v4[i][3];

            // 4D Rotation in X-W plane
            float x1 = x * cosXW - w * sinXW;
            float w1 = x * sinXW + w * cosXW;

            // 4D Rotation in Y-Z plane
            float y1 = y * cosYZ - z * sinYZ;
            float z1 = y * sinYZ + z * cosYZ;

            // 4D -> 3D Perspective Projection
            float d4 = 2.4f;
            float s4 = d4 / (d4 - w1 * 0.62f);
            float px3 = x1 * s4;
            float py3 = y1 * s4;
            float pz3 = z1 * s4;

            // 3D -> 2D Canvas Projection
            float d3 = 3.6f;
            float s3 = d3 / (d3 - pz3 * 0.45f);
            scrX[i] = cx + px3 * s3 * (coreRadius * 0.48f);
            scrY[i] = cy + py3 * s3 * (coreRadius * 0.48f);
            depthW[i] = w1; // for depth-based luminescence
        }

        // Draw 32 Hypercube Edges (2 vertices differ by exactly 1 bit in 4D space)
        laserPaint.setStrokeWidth(1.8f * density);
        for (int i = 0; i < 16; i++) {
            for (int j = i + 1; j < 16; j++) {
                if (Integer.bitCount(i ^ j) == 1) {
                    float avgW = (depthW[i] + depthW[j]) * 0.5f; // -1.4 to 1.4
                    float normW = Math.max(0.15f, Math.min(1.0f, (avgW + 1.4f) / 2.8f));

                    laserPaint.setColor(normW > 0.5f ? themeSecondary : themePrimary);
                    laserPaint.setAlpha((int) (50 + normW * 205));
                    canvas.drawLine(scrX[i], scrY[i], scrX[j], scrY[j], laserPaint);
                }
            }
        }

        // Draw Vertices with Prismatic Diffraction Glints
        for (int i = 0; i < 16; i++) {
            float normW = Math.max(0.2f, Math.min(1.0f, (depthW[i] + 1.4f) / 2.8f));
            float vRadius = (2.2f + normW * 2.8f) * density;
            particlePaint.setColor(normW > 0.6f ? Color.WHITE : themeAccent);
            particlePaint.setAlpha((int) (80 + normW * 175));
            canvas.drawCircle(scrX[i], scrY[i], vRadius, particlePaint);

            if (normW > 0.75f) {
                laserPaint.setColor(Color.WHITE);
                laserPaint.setAlpha(180);
                laserPaint.setStrokeWidth(1.0f);
                float fLen = 6f * density;
                canvas.drawLine(scrX[i] - fLen, scrY[i], scrX[i] + fLen, scrY[i], laserPaint);
                canvas.drawLine(scrX[i], scrY[i] - fLen, scrX[i], scrY[i] + fLen, laserPaint);
            }
        }

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.50f, "4D TESSERACT", density);
    }

    // =========================================================================
    // 9. MOLTEN CHROME & LIQUID MERCURY
    // =========================================================================
    private void drawLiquidMercuryCenter(Canvas canvas, float leftEdge, float rightEdge,
                                         float cx, float cy, float coreRadius, float density) {
        // Surface Tension Expansion Waves (Liquid Ripple Rings)
        arcPaint.setStrokeWidth(2.0f * density);
        for (int w = 0; w < 3; w++) {
            float phase = (animPhase + w * 0.333f) % 1f;
            float ripR = coreRadius * (0.6f + phase * 0.9f);
            arcPaint.setColor(0xFF80DEEA);
            arcPaint.setAlpha((int) (180 * (1f - phase)));
            canvas.drawCircle(cx, cy, ripR, arcPaint);
        }

        // Magnetic Dipole Flux Loops (Figure-8 flux lines arcing top-to-bottom)
        streamPaint.setStrokeWidth(1.5f * density);
        streamPaint.setColor(0xFF80DEEA);
        streamPaint.setAlpha(90);
        for (int sign = -1; sign <= 1; sign += 2) {
            hexPath.reset();
            hexPath.moveTo(cx, cy - coreRadius * 1.15f);
            hexPath.cubicTo(
                    cx + sign * coreRadius * 1.6f, cy - coreRadius * 0.6f,
                    cx + sign * coreRadius * 1.6f, cy + coreRadius * 0.6f,
                    cx, cy + coreRadius * 1.15f
            );
            canvas.drawPath(hexPath, streamPaint);
        }

        // Orbiting Satellite Liquid Mercury Droplets (Splashing & orbiting around core)
        for (int d = 0; d < 6; d++) {
            double dropAngle = (continuousTime * (1.8 + d * 0.3)) + d * (Math.PI / 3.0);
            float orbitDist = coreRadius * (0.85f + 0.28f * (float) Math.sin(continuousTime * 2.5f + d));
            float dx = cx + (float) Math.cos(dropAngle) * orbitDist;
            float dy = cy + (float) Math.sin(dropAngle) * orbitDist;
            float dRadius = (3.5f + (d % 3) * 1.5f) * density;

            // Specular Chrome Droplet
            particlePaint.setColor(0xFFE0F7FA);
            particlePaint.setAlpha(240);
            canvas.drawCircle(dx, dy, dRadius, particlePaint);
            particlePaint.setColor(Color.WHITE);
            canvas.drawCircle(dx - dRadius * 0.3f, dy - dRadius * 0.3f, dRadius * 0.45f, particlePaint);

            // Meniscus fluid bridge connecting to core
            laserPaint.setColor(0xFF80DEEA);
            laserPaint.setAlpha(80);
            laserPaint.setStrokeWidth(1.5f * density);
            canvas.drawLine(cx, cy, dx, dy, laserPaint);
        }

        // Central Organic Morphing Liquid Metal Blob (Multi-harmonic Fourier synthesis)
        hexPath.reset();
        int sampleCount = 64;
        for (int i = 0; i < sampleCount; i++) {
            double theta = (i * 2.0 * Math.PI) / sampleCount;
            float morph = (float) (
                    0.12 * Math.sin(3.0 * theta + continuousTime * 3.6) +
                    0.08 * Math.cos(5.0 * theta - continuousTime * 2.8) +
                    0.05 * Math.sin(7.0 * theta + continuousTime * 4.4)
            );
            float r = coreRadius * (0.68f + morph);
            float px = cx + (float) Math.cos(theta) * r;
            float py = cy + (float) Math.sin(theta) * r;
            if (i == 0) hexPath.moveTo(px, py);
            else hexPath.lineTo(px, py);
        }
        hexPath.close();

        // Liquid Mirror Chrome Specular Radial Gradient Shader
        panelBgPaint.setShader(new RadialGradient(
                cx - coreRadius * 0.22f, cy - coreRadius * 0.24f, coreRadius * 0.95f,
                new int[]{0xFFFFFFFF, 0xFFE0F7FA, 0xFF80DEEA, 0xFF37474F, 0xFF102027},
                new float[]{0f, 0.22f, 0.52f, 0.82f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawPath(hexPath, panelBgPaint);

        // Chrome Surface Highlight Rim
        laserPaint.setColor(Color.WHITE);
        laserPaint.setStrokeWidth(2.6f * density);
        laserPaint.setAlpha(235);
        canvas.drawPath(hexPath, laserPaint);

        // Specular Mirror Reflection Crescent Arc on top-left of the molten core
        tempRect.set(cx - coreRadius * 0.42f, cy - coreRadius * 0.50f, cx + coreRadius * 0.15f, cy + coreRadius * 0.05f);
        arcPaint.setStrokeWidth(4.5f * density);
        arcPaint.setColor(Color.WHITE);
        arcPaint.setAlpha(210);
        canvas.drawArc(tempRect, 180f, 110f, false, arcPaint);

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.52f, "LIQUID CHROME", density);
    }

    // =========================================================================
    // 10. SUPERMASSIVE BLACK HOLE & RELATIVISTIC LENSING
    // =========================================================================
    private void drawBlackHoleCenter(Canvas canvas, float leftEdge, float rightEdge,
                                     float cx, float cy, float coreRadius, float density) {
        float horizonR = coreRadius * 0.48f;

        // 1. Relativistic Polar Plasma Jets (Vertical particle beams blasting up and down)
        laserPaint.setStrokeWidth(3.5f * density);
        laserPaint.setColor(0xFFFFF176);
        laserPaint.setAlpha(230);
        float jetH = coreRadius * 1.45f;
        canvas.drawLine(cx, cy - horizonR, cx, cy - horizonR - jetH, laserPaint);
        canvas.drawLine(cx, cy + horizonR, cx, cy + horizonR + jetH, laserPaint);

        // Helical magnetic plasma spirals wrapping the polar jets
        streamPaint.setStrokeWidth(1.6f * density);
        streamPaint.setColor(0xFFFF8F00);
        streamPaint.setAlpha(190);
        for (int dir = -1; dir <= 1; dir += 2) {
            hexPath.reset();
            for (int s = 0; s <= 20; s++) {
                float jy = cy + dir * (horizonR + (s / 20f) * jetH);
                float jx = cx + (float) Math.sin(continuousTime * 12f + s * 0.6f) * (6f * density);
                if (s == 0) hexPath.moveTo(jx, jy);
                else hexPath.lineTo(jx, jy);
            }
            canvas.drawPath(hexPath, streamPaint);
        }

        // 2. Gravitational Lensing Light Arc (Rear disk light warped over top & bottom)
        arcPaint.setStrokeWidth(10f * density);
        tempRect.set(cx - coreRadius * 0.88f, cy - coreRadius * 0.88f, cx + coreRadius * 0.88f, cy + coreRadius * 0.88f);

        // Top Einstein Gravitational Lensing Arc
        arcPaint.setShader(new LinearGradient(
                tempRect.left, cy, tempRect.right, cy,
                new int[]{0xFFFFFFFF, 0xFFFFD54F, 0xFFFF6D00, 0x88DD2C00},
                null,
                Shader.TileMode.CLAMP
        ));
        canvas.drawArc(tempRect, 185f, 170f, false, arcPaint);

        // Bottom Gravitational Lensing Arc
        tempRect.set(cx - coreRadius * 0.74f, cy - coreRadius * 0.74f, cx + coreRadius * 0.74f, cy + coreRadius * 0.74f);
        canvas.drawArc(tempRect, 5f, 170f, false, arcPaint);
        arcPaint.setShader(null);

        // 3. Tilted 3D Relativistic Accretion Disk (Swirling plasma disk in foreground)
        canvas.save();
        canvas.rotate(-14f, cx, cy);

        // Multiple concentric glowing plasma bands
        for (int band = 4; band >= 0; band--) {
            float rx = coreRadius * (1.45f - band * 0.16f);
            float ry = coreRadius * (0.44f - band * 0.05f);
            tempRect.set(cx - rx, cy - ry, cx + rx, cy + ry);

            arcPaint.setStrokeWidth((7f - band * 0.8f) * density);

            // Relativistic Doppler Beaming: Approaching left side is white-hot and blue-shifted, receding right is dimmer
            int leftColor = (band == 0 ? 0xFFFFFFFF : 0xFFFFF59D);
            int midColor = (band < 2 ? 0xFFFFD54F : 0xFFFF9800);
            int rightColor = (band < 2 ? 0xFFFF6D00 : 0xFFBF360C);

            arcPaint.setShader(new LinearGradient(
                    cx - rx, cy, cx + rx, cy,
                    new int[]{leftColor, midColor, rightColor},
                    new float[]{0f, 0.42f, 1f},
                    Shader.TileMode.CLAMP
            ));
            canvas.drawOval(tempRect, arcPaint);
        }
        canvas.restore();
        arcPaint.setShader(null);

        // 4. Razor-Sharp Photon Sphere Ring (Innermost stable orbit)
        laserPaint.setStrokeWidth(2.5f * density);
        laserPaint.setColor(0xFFFFFFFF);
        laserPaint.setAlpha(255);
        canvas.drawCircle(cx, cy, horizonR * 1.08f, laserPaint);

        // 5. Pure Black Hole Event Horizon (Zero Light Shadow)
        panelBgPaint.setColor(0xFF000000);
        canvas.drawCircle(cx, cy, horizonR, panelBgPaint);

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.50f, "EVENT HORIZON", density);
    }

    // =========================================================================
    // 6. CELESTIAL SOLAR ECLIPSE & DIAMOND CORONA
    // =========================================================================
    private void drawSolarEclipseCenter(Canvas canvas, float leftEdge, float rightEdge,
                                        float cx, float cy, float coreRadius, float density) {
        float moonRadius = coreRadius * 0.58f;

        // 1. Soft billowing coronal atmosphere (undulating radial rays)
        for (int i = 0; i < 28; i++) {
            double angle = (i / 28.0) * Math.PI * 2.0;
            float wave1 = (float) Math.sin(continuousTime * 2.5f + i * 0.8f);
            float rayLen = moonRadius * (1.15f + 0.45f * wave1);

            float x1 = cx + (float) Math.cos(angle) * (moonRadius * 0.96f);
            float y1 = cy + (float) Math.sin(angle) * (moonRadius * 0.96f);
            float x2 = cx + (float) Math.cos(angle) * (moonRadius + rayLen);
            float y2 = cy + (float) Math.sin(angle) * (moonRadius + rayLen);

            laserPaint.setColor(themePrimary);
            laserPaint.setStrokeWidth((1.5f + Math.abs(wave1) * 2f) * density);
            laserPaint.setAlpha((int) (40 + 75 * Math.abs(wave1)));
            canvas.drawLine(x1, y1, x2, y2, laserPaint);
        }

        // 2. Solar Prominence Magnetic Arcs (Plasma loops reaching outward)
        for (int p = 0; p < 5; p++) {
            double baseA = (p * (Math.PI * 2.0 / 5.0)) + (animPhase * 0.3);
            float flareDist = moonRadius * (1.15f + 0.28f * (float) Math.sin(continuousTime * 3f + p * 1.5f));
            float fx = cx + (float) Math.cos(baseA) * flareDist;
            float fy = cy + (float) Math.sin(baseA) * flareDist;

            glowPaint.setColor(themeSecondary);
            glowPaint.setAlpha(160);
            canvas.drawCircle(fx, fy, (5f + p * 1.5f) * density, glowPaint);
        }

        // 3. Radiant Outer Corona Glow
        glowPaint.setShader(new RadialGradient(
                cx, cy, moonRadius * 1.7f,
                new int[]{0xEEFFFFFF, (themeSecondary & 0x00FFFFFF) | 0x88000000, (themePrimary & 0x00FFFFFF) | 0x33000000, 0x00000000},
                new float[]{0.35f, 0.65f, 0.85f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(cx, cy, moonRadius * 1.7f, glowPaint);
        glowPaint.setShader(null);

        // 4. The Pitch-Black Lunar Disk
        panelBgPaint.setColor(0xFF03050C);
        canvas.drawCircle(cx, cy, moonRadius, panelBgPaint);

        // Lunar limb rim light
        ringPaint.setColor(themeSecondary);
        ringPaint.setStrokeWidth(1.8f * density);
        ringPaint.setAlpha(220);
        canvas.drawCircle(cx, cy, moonRadius, ringPaint);

        // 5. The "Diamond Ring" Lens Flare Effect sliding along the rim
        double diamondAngle = animPhase * Math.PI * 2.0;
        float dx = cx + (float) Math.cos(diamondAngle) * moonRadius;
        float dy = cy + (float) Math.sin(diamondAngle) * moonRadius;

        // Blinding flare orb
        glowPaint.setColor(Color.WHITE);
        glowPaint.setAlpha(255);
        canvas.drawCircle(dx, dy, 7.5f * density, glowPaint);

        glowPaint.setColor(themeSecondary);
        glowPaint.setAlpha(180);
        canvas.drawCircle(dx, dy, 15f * density, glowPaint);

        // Cross-flare spikes
        laserPaint.setColor(Color.WHITE);
        laserPaint.setStrokeWidth(1.6f * density);
        laserPaint.setAlpha(240);
        float spikeLen = 28f * density;
        canvas.drawLine(dx - spikeLen, dy, dx + spikeLen, dy, laserPaint);
        canvas.drawLine(dx, dy - spikeLen, dx, dy + spikeLen, laserPaint);
        float diagLen = 14f * density;
        canvas.drawLine(dx - diagLen, dy - diagLen, dx + diagLen, dy + diagLen, laserPaint);
        canvas.drawLine(dx - diagLen, dy + diagLen, dx + diagLen, dy - diagLen, laserPaint);

        drawCoreProgressReadout(canvas, cx, cy, moonRadius * 0.72f, "ECLIPSE", density);
    }

    // =========================================================================
    // 7. HOLOGRAPHIC 3D WIREFRAME POLYHEDRON & LASER CALIPERS
    // =========================================================================
    private void drawWireframePolyhedronCenter(Canvas canvas, float leftEdge, float rightEdge,
                                               float cx, float cy, float coreRadius, float density) {
        float scale = coreRadius * 0.78f;

        // Golden ratio for icosahedron vertices
        float phi = 1.6180339887f;
        float norm = (float) Math.sqrt(1f + phi * phi);
        float a = 1f / norm;
        float b = phi / norm;

        float[][] rawVerts = new float[][]{
                {-a,  b,  0}, { a,  b,  0}, {-a, -b,  0}, { a, -b,  0},
                { 0, -a,  b}, { 0,  a,  b}, { 0, -a, -b}, { 0,  a, -b},
                { b,  0, -a}, { b,  0,  a}, {-b,  0, -a}, {-b,  0,  a}
        };

        int[][] edges = new int[][]{
                {0, 11}, {0, 5}, {0, 1}, {0, 7}, {0, 10},
                {1, 5}, {1, 9}, {1, 8}, {1, 7},
                {2, 11}, {2, 4}, {2, 3}, {2, 6}, {2, 10},
                {3, 9}, {3, 4}, {3, 6}, {3, 8},
                {4, 5}, {4, 9}, {4, 11},
                {5, 9}, {5, 11},
                {6, 7}, {6, 8}, {6, 10},
                {7, 8}, {7, 10},
                {8, 9},
                {10, 11}
        };

        // 3D Rotation Angles
        double rotY = continuousTime * 1.6;
        double rotX = continuousTime * 1.1;
        double rotZ = continuousTime * 0.7;

        float cosY = (float) Math.cos(rotY), sinY = (float) Math.sin(rotY);
        float cosX = (float) Math.cos(rotX), sinX = (float) Math.sin(rotX);
        float cosZ = (float) Math.cos(rotZ), sinZ = (float) Math.sin(rotZ);

        float[][] projected = new float[12][3];
        for (int i = 0; i < 12; i++) {
            float x = rawVerts[i][0];
            float y = rawVerts[i][1];
            float z = rawVerts[i][2];

            // Rotate Y
            float x1 = x * cosY + z * sinY;
            float z1 = -x * sinY + z * cosY;
            // Rotate X
            float y2 = y * cosX - z1 * sinX;
            float z2 = y * sinX + z1 * cosX;
            // Rotate Z
            float x3 = x1 * cosZ - y2 * sinZ;
            float y3 = x1 * sinZ + y2 * cosZ;

            // Perspective factor
            float fov = 3.2f;
            float pers = fov / (fov + z2);

            projected[i][0] = cx + x3 * scale * pers;
            projected[i][1] = cy + y3 * scale * pers;
            projected[i][2] = z2;
        }

        // Draw 30 wireframe edges with depth attenuation
        for (int[] e : edges) {
            float x1 = projected[e[0]][0];
            float y1 = projected[e[0]][1];
            float z1 = projected[e[0]][2];

            float x2 = projected[e[1]][0];
            float y2 = projected[e[1]][1];
            float z2 = projected[e[1]][2];

            float avgZ = (z1 + z2) * 0.5f;
            float depthFactor = (avgZ + 1f) * 0.5f;

            laserPaint.setColor(depthFactor > 0.5f ? themePrimary : themeSecondary);
            laserPaint.setStrokeWidth((1.0f + depthFactor * 1.8f) * density);
            laserPaint.setAlpha((int) (60 + depthFactor * 185));
            canvas.drawLine(x1, y1, x2, y2, laserPaint);
        }

        // Draw glowing vertex nodes
        for (int i = 0; i < 12; i++) {
            float vx = projected[i][0];
            float vy = projected[i][1];
            float vz = projected[i][2];
            float df = (vz + 1f) * 0.5f;

            particlePaint.setColor(df > 0.6f ? themeAccent : Color.WHITE);
            particlePaint.setAlpha((int) (90 + df * 165));
            canvas.drawCircle(vx, vy, (2.2f + df * 2.5f) * density, particlePaint);
        }

        // CAD Holographic Scanning Calipers / Targeting Crosshairs
        float scanY = cy + (float) Math.sin(continuousTime * 2.8f) * (scale * 0.95f);
        laserPaint.setColor(themePrimary);
        laserPaint.setStrokeWidth(1.2f * density);
        laserPaint.setAlpha(170);
        canvas.drawLine(cx - scale * 1.15f, scanY, cx + scale * 1.15f, scanY, laserPaint);

        // Caliper bounding brackets
        float bSize = 14f * density;
        float bX1 = cx - scale * 1.15f;
        float bX2 = cx + scale * 1.15f;
        canvas.drawLine(bX1, scanY - bSize * 0.5f, bX1, scanY + bSize * 0.5f, laserPaint);
        canvas.drawLine(bX2, scanY - bSize * 0.5f, bX2, scanY + bSize * 0.5f, laserPaint);

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.58f, "POLYHEDRON", density);
    }

    // =========================================================================
    // 8. POLAR AURORA BOREALIS & GLACIAL PLASMA RIBBONS
    // =========================================================================
    private void drawAuroraBorealisCenter(Canvas canvas, float leftEdge, float rightEdge,
                                         float cx, float cy, float coreRadius, float density) {
        float width = rightEdge - leftEdge;
        int wavePoints = 36;
        float stepX = width / (wavePoints - 1);

        int[] curtainColors = new int[]{themePrimary, themeSecondary, themeAccent};
        Path auroraPath = new Path();

        for (int c = 0; c < 3; c++) {
            auroraPath.reset();
            float baseWaveY = cy - coreRadius * 0.5f + c * (24f * density);
            float curtainHeight = coreRadius * (0.85f + c * 0.25f);

            float speed = 1.4f + c * 0.6f;
            float freq1 = 0.14f + c * 0.05f;
            float freq2 = 0.28f + c * 0.08f;

            auroraPath.moveTo(leftEdge, baseWaveY + curtainHeight);

            for (int i = 0; i < wavePoints; i++) {
                float wx = leftEdge + i * stepX;
                double waveVal = Math.sin((i * freq1) + continuousTime * speed) * 36f * density
                               + Math.cos((i * freq2) - continuousTime * (speed * 0.7f)) * 18f * density;
                float wy = baseWaveY + (float) waveVal;
                auroraPath.lineTo(wx, wy);
            }

            auroraPath.lineTo(rightEdge, baseWaveY + curtainHeight);
            auroraPath.close();

            int color = curtainColors[c];
            panelBgPaint.setShader(new LinearGradient(
                    cx, baseWaveY - 40f * density,
                    cx, baseWaveY + curtainHeight,
                    new int[]{
                            (color & 0x00FFFFFF) | 0xAA000000,
                            (color & 0x00FFFFFF) | 0x55000000,
                            0x00000000
                    },
                    new float[]{0f, 0.55f, 1f},
                    Shader.TileMode.CLAMP
            ));
            canvas.drawPath(auroraPath, panelBgPaint);
            panelBgPaint.setShader(null);
        }

        // Dancing vertical auroral light pillars (Ray columns)
        for (int p = 0; p < 14; p++) {
            float px = leftEdge + (p / 13f) * width;
            float pillarPulse = (float) Math.sin(continuousTime * 3.2f + p * 1.3f);
            if (pillarPulse > 0.1f) {
                float topY = cy - coreRadius * 0.9f - pillarPulse * 16f * density;
                float bottomY = cy + coreRadius * 0.45f;

                laserPaint.setColor(p % 2 == 0 ? themePrimary : themeSecondary);
                laserPaint.setStrokeWidth((2.0f + pillarPulse * 3f) * density);
                laserPaint.setAlpha((int) (40 + pillarPulse * 150));
                canvas.drawLine(px, topY, px, bottomY, laserPaint);
            }
        }

        // Drifting glacial frost snow/stars
        for (int s = 0; s < 18; s++) {
            float fx = leftEdge + ((s * 47 + (int)(continuousTime * 20)) % (int)width);
            float fy = (cy - coreRadius) + ((s * 31 + (int)(continuousTime * 15)) % (int)(coreRadius * 2));
            float fAlpha = (float) Math.abs(Math.sin(continuousTime * 2f + s));

            particlePaint.setColor(Color.WHITE);
            particlePaint.setAlpha((int) (80 + 170 * fAlpha));
            canvas.drawCircle(fx, fy, (1.5f + (s % 3) * 0.8f) * density, particlePaint);
        }

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.55f, "AURORA", density);
    }

    // =========================================================================
    // 9. TESLA COIL STORM & PLASMA ARC DISCHARGE
    // =========================================================================
    private void drawTeslaLightningCenter(Canvas canvas, float leftEdge, float rightEdge,
                                          float cx, float cy, float coreRadius, float density) {
        float electrodeRadius = coreRadius * 0.28f;

        // 1. High-Voltage Ionized Plasma Field / Orbiting Nodes
        int outerNodes = 6;
        float orbitR = coreRadius * 1.25f;
        float[][] nodeCoords = new float[outerNodes][2];
        for (int i = 0; i < outerNodes; i++) {
            double angle = (i * (Math.PI * 2.0 / outerNodes)) + (animPhase * 0.5);
            nodeCoords[i][0] = cx + (float) Math.cos(angle) * orbitR;
            nodeCoords[i][1] = cy + (float) Math.sin(angle) * orbitR;

            ringPaint.setColor(themeSecondary);
            ringPaint.setStrokeWidth(1.5f * density);
            ringPaint.setAlpha(120);
            canvas.drawCircle(nodeCoords[i][0], nodeCoords[i][1], 5f * density, ringPaint);
        }

        // 2. High-Frequency Branching Procedural Lightning Bolts (6 main arcs)
        Path boltPath = new Path();
        Random boltRand = new Random((long) (continuousTime * 24));

        for (int b = 0; b < 6; b++) {
            float targetX = nodeCoords[b % outerNodes][0] + (boltRand.nextFloat() - 0.5f) * 20f * density;
            float targetY = nodeCoords[b % outerNodes][1] + (boltRand.nextFloat() - 0.5f) * 20f * density;

            boltPath.reset();
            boltPath.moveTo(cx, cy);

            int segments = 7;
            float curX = cx;
            float curY = cy;
            for (int seg = 1; seg <= segments; seg++) {
                float t = seg / (float) segments;
                float segBaseX = cx + (targetX - cx) * t;
                float segBaseY = cy + (targetY - cy) * t;

                float jitter = (1f - Math.abs(t - 0.5f) * 1.5f) * (18f * density);
                float jX = segBaseX + (boltRand.nextFloat() - 0.5f) * jitter;
                float jY = segBaseY + (boltRand.nextFloat() - 0.5f) * jitter;

                if (seg == segments) {
                    boltPath.lineTo(targetX, targetY);
                } else {
                    boltPath.lineTo(jX, jY);
                }
                curX = jX;
                curY = jY;
            }

            // Outer neon glow bolt
            laserPaint.setColor(themePrimary);
            laserPaint.setStrokeWidth(3.8f * density);
            laserPaint.setAlpha(160);
            canvas.drawPath(boltPath, laserPaint);

            // Inner electric white core
            laserPaint.setColor(Color.WHITE);
            laserPaint.setStrokeWidth(1.4f * density);
            laserPaint.setAlpha(240);
            canvas.drawPath(boltPath, laserPaint);
        }

        // 3. Central Glowing Plasma Sphere
        glowPaint.setShader(new RadialGradient(
                cx, cy, electrodeRadius * 1.5f,
                new int[]{0xFFFFFFFF, themeAccent, (themePrimary & 0x00FFFFFF) | 0x88000000, 0x00000000},
                new float[]{0f, 0.4f, 0.75f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(cx, cy, electrodeRadius * 1.5f, glowPaint);
        glowPaint.setShader(null);

        particlePaint.setColor(Color.WHITE);
        particlePaint.setAlpha(255);
        canvas.drawCircle(cx, cy, electrodeRadius * 0.65f, particlePaint);

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.60f, "TESLA COIL", density);
    }

    // =========================================================================
    // 10. MECHANICAL STEAMPUNK CLOCKWORK GEARS & CHRONOMETER
    // =========================================================================
    private void drawClockworkGearsCenter(Canvas canvas, float leftEdge, float rightEdge,
                                          float cx, float cy, float coreRadius, float density) {
        // Gear 1: Large Center Sun Gear (Rotating Clockwise)
        float mainGearR = coreRadius * 0.68f;
        int mainTeeth = 18;
        double mainAngle = continuousTime * 1.2;
        drawSingleGear(canvas, cx, cy, mainGearR, mainTeeth, mainAngle, themePrimary, themeSecondary, density);

        // Gear 2: Planetary Interlocking Gear (Top-Right, Meshed, Rotating Counter-Clockwise)
        float gear2R = coreRadius * 0.38f;
        int gear2Teeth = 10;
        float gear2Dist = mainGearR + gear2R - 3f * density;
        float gear2AnglePos = (float) Math.toRadians(45);
        float g2x = cx + (float) Math.cos(gear2AnglePos) * gear2Dist;
        float g2y = cy + (float) Math.sin(gear2AnglePos) * gear2Dist;
        double gear2Rot = -mainAngle * (mainTeeth / (double) gear2Teeth);
        drawSingleGear(canvas, g2x, g2y, gear2R, gear2Teeth, gear2Rot, themeSecondary, themeAccent, density);

        // Gear 3: Planetary Interlocking Gear (Bottom-Left, Meshed, Rotating Counter-Clockwise)
        float gear3R = coreRadius * 0.42f;
        int gear3Teeth = 11;
        float gear3Dist = mainGearR + gear3R - 3f * density;
        float gear3AnglePos = (float) Math.toRadians(215);
        float g3x = cx + (float) Math.cos(gear3AnglePos) * gear3Dist;
        float g3y = cy + (float) Math.sin(gear3AnglePos) * gear3Dist;
        double gear3Rot = -mainAngle * (mainTeeth / (double) gear3Teeth);
        drawSingleGear(canvas, g3x, g3y, gear3R, gear3Teeth, gear3Rot, themeAccent, themePrimary, density);

        // Chronometer Dial Ring with Hour Tick Marks
        ringPaint.setColor(themePrimary);
        ringPaint.setStrokeWidth(2.2f * density);
        ringPaint.setAlpha(220);
        float dialR = mainGearR * 0.52f;
        canvas.drawCircle(cx, cy, dialR, ringPaint);

        for (int h = 0; h < 12; h++) {
            double tickAngle = Math.toRadians(h * 30);
            float t1 = dialR - 6f * density;
            float t2 = dialR - 1f * density;
            float x1 = cx + (float) Math.cos(tickAngle) * t1;
            float y1 = cy + (float) Math.sin(tickAngle) * t1;
            float x2 = cx + (float) Math.cos(tickAngle) * t2;
            float y2 = cy + (float) Math.sin(tickAngle) * t2;

            laserPaint.setColor(themeAccent);
            laserPaint.setStrokeWidth((h % 3 == 0 ? 2.2f : 1.2f) * density);
            laserPaint.setAlpha(240);
            canvas.drawLine(x1, y1, x2, y2, laserPaint);
        }

        // Sweeping Chrono Hand
        double handAngle = continuousTime * 3.5;
        float handLen = dialR * 0.85f;
        float hx = cx + (float) Math.cos(handAngle) * handLen;
        float hy = cy + (float) Math.sin(handAngle) * handLen;
        laserPaint.setColor(themeSecondary);
        laserPaint.setStrokeWidth(2.5f * density);
        laserPaint.setAlpha(255);
        canvas.drawLine(cx, cy, hx, hy, laserPaint);

        // Center jewel cap
        particlePaint.setColor(Color.WHITE);
        particlePaint.setAlpha(255);
        canvas.drawCircle(cx, cy, 4.5f * density, particlePaint);

        drawCoreProgressReadout(canvas, cx, cy, dialR * 0.65f, "CHRONO", density);
    }

    private void drawSingleGear(Canvas canvas, float gx, float gy, float radius, int teeth,
                                double rotAngle, int primaryColor, int accentColor, float density) {
        Path gearPath = new Path();
        float outerR = radius;
        float innerR = radius * 0.84f;
        double step = (Math.PI * 2.0) / teeth;

        for (int i = 0; i < teeth; i++) {
            double a0 = rotAngle + i * step;
            double a1 = a0 + step * 0.28;
            double a2 = a0 + step * 0.50;
            double a3 = a0 + step * 0.78;

            float p0x = gx + (float) Math.cos(a0) * innerR;
            float p0y = gy + (float) Math.sin(a0) * innerR;
            float p1x = gx + (float) Math.cos(a1) * outerR;
            float p1y = gy + (float) Math.sin(a1) * outerR;
            float p2x = gx + (float) Math.cos(a2) * outerR;
            float p2y = gy + (float) Math.sin(a2) * outerR;
            float p3x = gx + (float) Math.cos(a3) * innerR;
            float p3y = gy + (float) Math.sin(a3) * innerR;

            if (i == 0) gearPath.moveTo(p0x, p0y);
            else gearPath.lineTo(p0x, p0y);
            gearPath.lineTo(p1x, p1y);
            gearPath.lineTo(p2x, p2y);
            gearPath.lineTo(p3x, p3y);
        }
        gearPath.close();

        // Gear body fill
        panelBgPaint.setColor((primaryColor & 0x00FFFFFF) | 0x44000000);
        canvas.drawPath(gearPath, panelBgPaint);

        // Gear tooth outline
        ringPaint.setColor(primaryColor);
        ringPaint.setStrokeWidth(1.6f * density);
        ringPaint.setAlpha(220);
        canvas.drawPath(gearPath, ringPaint);

        // Circular mechanical axle cutouts
        int cutouts = 4;
        float cutDist = radius * 0.52f;
        float cutR = radius * 0.16f;
        for (int c = 0; c < cutouts; c++) {
            double cAngle = rotAngle + c * (Math.PI * 2.0 / cutouts);
            float cxCut = gx + (float) Math.cos(cAngle) * cutDist;
            float cyCut = gy + (float) Math.sin(cAngle) * cutDist;
            ringPaint.setColor(accentColor);
            ringPaint.setStrokeWidth(1.2f * density);
            ringPaint.setAlpha(160);
            canvas.drawCircle(cxCut, cyCut, cutR, ringPaint);
        }
    }

    // =========================================================================
    // BACKWARD COMPATIBILITY ALIASES & ENGINE DRAW DISPATCHERS
    // =========================================================================
    private void drawCrystalPrismCenter(Canvas canvas, float leftEdge, float rightEdge,
                                         float cx, float cy, float coreRadius, float density) {
        drawSolarEclipseCenter(canvas, leftEdge, rightEdge, cx, cy, coreRadius, density);
    }

    private void drawVoxelSoundwaveCenter(Canvas canvas, float leftEdge, float rightEdge,
                                          float cx, float cy, float coreRadius, float density) {
        drawWireframePolyhedronCenter(canvas, leftEdge, rightEdge, cx, cy, coreRadius, density);
    }

    private void drawArcaneRunicCenter(Canvas canvas, float leftEdge, float rightEdge,
                                       float cx, float cy, float coreRadius, float density) {
        drawAuroraBorealisCenter(canvas, leftEdge, rightEdge, cx, cy, coreRadius, density);
    }

    private void drawSynthwaveHorizonCenter(Canvas canvas, float leftEdge, float rightEdge,
                                            float cx, float cy, float coreRadius, float density) {
        drawTeslaLightningCenter(canvas, leftEdge, rightEdge, cx, cy, coreRadius, density);
    }

    private void drawCyberDnaHelixCenter(Canvas canvas, float leftEdge, float rightEdge,
                                         float cx, float cy, float coreRadius, float density) {
        drawClockworkGearsCenter(canvas, leftEdge, rightEdge, cx, cy, coreRadius, density);
    }

    private void drawCyberTerminalCenter(Canvas canvas, float leftEdge, float rightEdge,
                                         float cx, float cy, float coreRadius, float density) {
        drawWireframePolyhedronCenter(canvas, leftEdge, rightEdge, cx, cy, coreRadius, density);
    }

    private void drawAudioEqualizerCenter(Canvas canvas, float leftEdge, float rightEdge,
                                           float cx, float cy, float coreRadius, float density) {
        drawWireframePolyhedronCenter(canvas, leftEdge, rightEdge, cx, cy, coreRadius, density);
    }

    private void drawAvionicsHudCenter(Canvas canvas, float leftEdge, float rightEdge,
                                        float cx, float cy, float coreRadius, float density) {
        drawAuroraBorealisCenter(canvas, leftEdge, rightEdge, cx, cy, coreRadius, density);
    }

    private void drawCadBlueprintCenter(Canvas canvas, float leftEdge, float rightEdge,
                                         float cx, float cy, float coreRadius, float density) {
        drawTeslaLightningCenter(canvas, leftEdge, rightEdge, cx, cy, coreRadius, density);
    }

    private void drawPixelArcadeCenter(Canvas canvas, float leftEdge, float rightEdge,
                                        float cx, float cy, float coreRadius, float density) {
        drawClockworkGearsCenter(canvas, leftEdge, rightEdge, cx, cy, coreRadius, density);
    }

    // =========================================================================
    // SHARED HELPER: SLEEK MINIMAL PROGRESS HALO READOUT
    // =========================================================================
    private void drawCoreProgressReadout(Canvas canvas, float cx, float cy, float shieldRadius,
                                         String subtitle, float density) {
        // Delicate, modern translucent halo ring
        coreInnerRect.set(cx - shieldRadius, cy - shieldRadius,
                cx + shieldRadius, cy + shieldRadius);
        arcPaint.setStrokeWidth(2.5f * density);
        arcPaint.setShader(new LinearGradient(
                coreInnerRect.left, coreInnerRect.top,
                coreInnerRect.right, coreInnerRect.bottom,
                new int[]{themePrimary, themeSecondary, themeAccent},
                null,
                Shader.TileMode.CLAMP
        ));
        float sweepAngle = (progress / 100f) * 360f;
        canvas.drawArc(coreInnerRect, -90f, sweepAngle, false, arcPaint);
        arcPaint.setShader(null);

        // Clean, minimal percentage in center
        if (progress > 0) {
            percentPaint.setTextSize(13.5f * density);
            percentPaint.setColor(progress >= 100 ? themeAccent : Color.WHITE);
            percentPaint.setAlpha(230);
            canvas.drawText(progress + "%", cx, cy + 4.5f * density, percentPaint);
        }
    }

    private void drawCompilerPipelineCard(Canvas canvas, int w, int h, float cx, float density) {
        // Empty stub to prevent cards, extra buttons or redundant text from obscuring the animation canvas.
    }
}
