package com.android.modding.tools.helpers;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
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
 * Universal Multi-Engine Hacking & Cinematic Visual Animation View.
 * Supports 17 distinct procedural Canvas visual engines, 6 neon color palettes,
 * overdrive particle physics, and can be used across any conversion workflow.
 */
public class ConversionAnimationView extends View {

    private Paint bgPaint;
    private Paint gridPaint;
    private Paint glowPaint;
    private Paint ringPaint;
    private Paint arcPaint;
    private Paint panelBgPaint;
    private Paint panelStrokePaint;
    private Paint codeLinePaint;
    private Paint laserPaint;
    private Paint textPaint;
    private Paint subTextPaint;
    private Paint badgeTextPaint;
    private Paint percentPaint;
    private Paint particlePaint;
    private Paint streamPaint;
    private Paint stepNodePaint;
    private Paint matrixPaint;

    private final RectF coreOuterRect = new RectF();
    private final RectF coreMidRect = new RectF();
    private final RectF coreInnerRect = new RectF();
    private final RectF leftTerminalRect = new RectF();
    private final RectF rightTerminalRect = new RectF();
    private final RectF pipelineCardRect = new RectF();
    private final RectF progressTrackRect = new RectF();
    private final RectF progressFillRect = new RectF();
    private final RectF tempRect = new RectF();

    private final Path streamPathLeft = new Path();
    private final Path streamPathRight = new Path();
    private final Path hexPath = new Path();
    private final Path lightningPath = new Path();
    private final PathMeasure pathMeasure = new PathMeasure();
    private final float[] posTanPos = new float[2];
    private final float[] posTanTan = new float[2];

    private ValueAnimator loopAnimator;
    private float animPhase = 0f;
    private float continuousTime = 0f;
    private int progress = 0;
    private int currentStepIndex = 0;
    private String currentStepText = "Initializing Conversion Pipeline...";
    private String sourceLang = "INPUT";
    private String targetLang = "OUTPUT";

    // Active Visual Animation Configuration
    private int activeEngineType = ConverterAnimationManager.ENGINE_QUANTUM_REACTOR;
    private int activePaletteType = ConverterAnimationManager.PALETTE_SIGNATURE;
    private boolean overdriveParticles = false;
    private String activeHeaderBanner = "⚡ QUANTUM CORE CONVERSION ENGINE ⚡";
    private String activeStyleTitle = "1. Quantum Core Reactor";

    // Resolved active theme colors
    private int themePrimary = 0xFF00E5FF;
    private int themeSecondary = 0xFFFF2A85;
    private int themeAccent = 0xFF69F0AE;
    private int themeBgTop = 0xFF050814;
    private int themeBgMid = 0xFF0A1026;

    private static final String[] STEP_SHORT_LABELS = {
            "PARSE", "TREE", "TRANSFORM", "OPTIMIZE", "VERIFY", "DONE"
    };

    private static class StreamOrb {
        float t;
        float speed;
        int lane; // -1, 0, 1
        boolean leftToCenter;
        String token;
        int color;
        float size;
    }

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

    private static class MatrixColumn {
        float xRatio;
        float headYRatio;
        float speed;
        int length;
        int charSeed;
    }

    private final List<StreamOrb> streamOrbs = new ArrayList<>();
    private final List<SparkParticle> sparks = new ArrayList<>();
    private final List<MatrixColumn> matrixColumns = new ArrayList<>();
    private final Random random = new Random(42);

    private final float[] codeLineWidths = {0.75f, 0.52f, 0.88f, 0.64f, 0.92f, 0.45f, 0.80f, 0.68f, 0.58f};
    private final int[] srcLineColors = {
            0xFF00E5FF, 0xFFFF80AB, 0xFFB388FF, 0xFF69F0AE, 0xFF00E5FF,
            0xFFFFD54F, 0xFF82B1FF, 0xFFFF80AB, 0xFF00E5FF
    };
    private final int[] dstLineColors = {
            0xFFFF2A85, 0xFF00E5FF, 0xFF69F0AE, 0xFFB388FF, 0xFFFFD54F,
            0xFF00E5FF, 0xFFFF2A85, 0xFF69F0AE, 0xFFB388FF
    };

    private static final String[] UNIVERSAL_SRC_TOKENS = {
            "0x7FA0", "PARSE", "BLOCK", "NODE", "STREAM", "TOKEN", "INPUT", "BYTE", "SYNC"
    };
    private static final String[] UNIVERSAL_DST_TOKENS = {
            "0x9FF4", "SYNTH", "CORE", "VALID", "PACKET", "OUTPUT", "READY", "HASH", "EXEC"
    };
    private static final String[] MATRIX_GLYPHS = {
            "0", "1", "F", "A", "9", "C", "λ", "∑", "∆", "Ω", "7", "E", "3", "B", "D", "8"
    };
    private static final String[] HEX_BYTES = {
            "BD", "E9", "1C", "55", "7A", "FF", "48", "89", "E5", "90", "C3", "0F", "1F", "84", "00", "A4"
    };
    private static final int[] RAINBOW_SPECTRUM = {
            0xFFFF1744, 0xFFFF9100, 0xFFFFEA00, 0xFF00E676, 0xFF00E5FF, 0xFF2979FF, 0xFFD500F9
    };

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

        codeLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        codeLinePaint.setStyle(Paint.Style.STROKE);
        codeLinePaint.setStrokeCap(Paint.Cap.ROUND);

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

        matrixPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        matrixPaint.setTypeface(boldTf);
        matrixPaint.setTextAlign(Paint.Align.CENTER);

        resolveThemeColors();
        seedParticles();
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
            themeBgTop = 0xFF050814;
            themeBgMid = 0xFF0A1026;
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
            themeBgTop = 0xFF120307;
            themeBgMid = 0xFF22060E;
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

        switch (activeEngineType) {
            case ConverterAnimationManager.ENGINE_MATRIX_RAIN:
                themePrimary = 0xFF00FF66;
                themeSecondary = 0xFF00E5FF;
                themeAccent = 0xFF69F0AE;
                themeBgTop = 0xFF020C06;
                themeBgMid = 0xFF061C0E;
                break;
            case ConverterAnimationManager.ENGINE_NEURAL_SYNAPSE:
                themePrimary = 0xFFB388FF;
                themeSecondary = 0xFF00E5FF;
                themeAccent = 0xFFFF4081;
                themeBgTop = 0xFF070518;
                themeBgMid = 0xFF110B2E;
                break;
            case ConverterAnimationManager.ENGINE_REDTEAM_EXPLOIT:
                themePrimary = 0xFFFF1744;
                themeSecondary = 0xFFFFD600;
                themeAccent = 0xFF00E676;
                themeBgTop = 0xFF100408;
                themeBgMid = 0xFF1E070F;
                break;
            case ConverterAnimationManager.ENGINE_BLACKHOLE_SINGULARITY:
                themePrimary = 0xFFFFAB00;
                themeSecondary = 0xFF7C4DFF;
                themeAccent = 0xFF00E5FF;
                themeBgTop = 0xFF04030C;
                themeBgMid = 0xFF0E0822;
                break;
            case ConverterAnimationManager.ENGINE_CYBERPUNK_GLITCH:
                themePrimary = 0xFFFFEE00;
                themeSecondary = 0xFF00F0FF;
                themeAccent = 0xFFFF0055;
                themeBgTop = 0xFF0B0A04;
                themeBgMid = 0xFF1A1408;
                break;
            case ConverterAnimationManager.ENGINE_DNA_HELIX:
                themePrimary = 0xFF00E676;
                themeSecondary = 0xFF00E5FF;
                themeAccent = 0xFFFF2A85;
                themeBgTop = 0xFF030D12;
                themeBgMid = 0xFF071E26;
                break;
            case ConverterAnimationManager.ENGINE_TESLA_LIGHTNING:
                themePrimary = 0xFF82B1FF;
                themeSecondary = 0xFFE040FB;
                themeAccent = 0xFFFFFFFF;
                themeBgTop = 0xFF050718;
                themeBgMid = 0xFF0D1130;
                break;
            case ConverterAnimationManager.ENGINE_ORBITAL_RADAR:
                themePrimary = 0xFF00E676;
                themeSecondary = 0xFF00E5FF;
                themeAccent = 0xFFFF9100;
                themeBgTop = 0xFF030F0B;
                themeBgMid = 0xFF072118;
                break;
            case ConverterAnimationManager.ENGINE_4D_TESSERACT:
                themePrimary = 0xFF18FFFF;
                themeSecondary = 0xFFFFD740;
                themeAccent = 0xFFEA80FC;
                themeBgTop = 0xFF040A14;
                themeBgMid = 0xFF09192E;
                break;
            case ConverterAnimationManager.ENGINE_HYPERSPACE_WARP:
                themePrimary = 0xFF00E5FF;
                themeSecondary = 0xFFFF2A85;
                themeAccent = 0xFFFFFFFF;
                themeBgTop = 0xFF02040D;
                themeBgMid = 0xFF070E24;
                break;
            case ConverterAnimationManager.ENGINE_SAMURAI_KATANA:
                themePrimary = 0xFFFF1744;
                themeSecondary = 0xFF00E5FF;
                themeAccent = 0xFFFFD740;
                themeBgTop = 0xFF0E040A;
                themeBgMid = 0xFF1C0814;
                break;
            case ConverterAnimationManager.ENGINE_MYSTIC_MANDALA:
                themePrimary = 0xFFFFAB00;
                themeSecondary = 0xFFFF3D00;
                themeAccent = 0xFFFFEA00;
                themeBgTop = 0xFF140702;
                themeBgMid = 0xFF280E04;
                break;
            case ConverterAnimationManager.ENGINE_JARVIS_HUD:
                themePrimary = 0xFF00E5FF;
                themeSecondary = 0xFFFFD740;
                themeAccent = 0xFF80D8FF;
                themeBgTop = 0xFF030B17;
                themeBgMid = 0xFF071A30;
                break;
            case ConverterAnimationManager.ENGINE_SUPERNOVA_PULSAR:
                themePrimary = 0xFFFF6D00;
                themeSecondary = 0xFF00E5FF;
                themeAccent = 0xFFFFEA00;
                themeBgTop = 0xFF0E0412;
                themeBgMid = 0xFF1E0926;
                break;
            case ConverterAnimationManager.ENGINE_SYNTHWAVE_SPECTRUM:
                themePrimary = 0xFFFF2A85;
                themeSecondary = 0xFF00E5FF;
                themeAccent = 0xFFFFD600;
                themeBgTop = 0xFF0C031A;
                themeBgMid = 0xFF1C0736;
                break;
            case ConverterAnimationManager.ENGINE_CRYSTAL_PRISM:
                themePrimary = 0xFFFFFFFF;
                themeSecondary = 0xFF00E5FF;
                themeAccent = 0xFFFF2A85;
                themeBgTop = 0xFF050712;
                themeBgMid = 0xFF0C1024;
                break;
            case ConverterAnimationManager.ENGINE_QUANTUM_REACTOR:
            default:
                themePrimary = 0xFF00E5FF;
                themeSecondary = 0xFFFF2A85;
                themeAccent = 0xFF69F0AE;
                themeBgTop = 0xFF050814;
                themeBgMid = 0xFF0A1026;
                break;
        }
    }

    private void seedParticles() {
        streamOrbs.clear();
        int orbCount = overdriveParticles ? 16 : 12;
        for (int i = 0; i < orbCount; i++) {
            StreamOrb orb = new StreamOrb();
            orb.t = (i / (float) orbCount);
            orb.speed = 0.015f + random.nextFloat() * 0.011f;
            orb.lane = (i % 3) - 1;
            orb.leftToCenter = (i % 2 == 0);
            orb.token = orb.leftToCenter
                    ? UNIVERSAL_SRC_TOKENS[i % UNIVERSAL_SRC_TOKENS.length]
                    : UNIVERSAL_DST_TOKENS[i % UNIVERSAL_DST_TOKENS.length];
            orb.color = orb.leftToCenter ? themePrimary : themeSecondary;
            orb.size = 4.8f + (i % 3) * 1.4f;
            streamOrbs.add(orb);
        }

        sparks.clear();
        int sparkCount = overdriveParticles ? 52 : 34;
        for (int i = 0; i < sparkCount; i++) {
            SparkParticle sp = new SparkParticle();
            resetSpark(sp, 500, 400, i, sparkCount);
            sparks.add(sp);
        }

        matrixColumns.clear();
        for (int i = 0; i < 24; i++) {
            MatrixColumn col = new MatrixColumn();
            col.xRatio = (i + 0.5f) / 24f;
            col.headYRatio = random.nextFloat();
            col.speed = 0.012f + random.nextFloat() * 0.018f;
            col.length = 6 + random.nextInt(8);
            col.charSeed = random.nextInt(100);
            matrixColumns.add(col);
        }
    }

    private void resetSpark(SparkParticle sp, float cx, float cy, int index, int total) {
        double angle = random.nextDouble() * Math.PI * 2.0;
        float speed = 1.2f + random.nextFloat() * 4.0f;
        sp.x = cx + (random.nextFloat() - 0.5f) * 28f;
        sp.y = cy + (random.nextFloat() - 0.5f) * 28f;
        sp.vx = (float) Math.cos(angle) * speed;
        sp.vy = (float) Math.sin(angle) * speed;
        sp.alpha = 0.45f + random.nextFloat() * 0.55f;
        sp.radius = 2.0f + random.nextFloat() * 3.4f;
        sp.angle = (float) ((index / (double) Math.max(1, total)) * Math.PI * 2.0);
        sp.orbitRadius = 0.22f + random.nextFloat() * 0.78f;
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
        loopAnimator = ValueAnimator.ofFloat(0f, 1f);
        loopAnimator.setDuration(1800);
        loopAnimator.setRepeatCount(ValueAnimator.INFINITE);
        loopAnimator.setInterpolator(new LinearInterpolator());
        loopAnimator.addUpdateListener(animation -> {
            animPhase = (float) animation.getAnimatedValue();
            continuousTime += 0.032f;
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
        for (StreamOrb orb : streamOrbs) {
            orb.t += orb.speed;
            if (orb.t >= 1f) {
                orb.t -= 1f;
            }
        }
        for (MatrixColumn col : matrixColumns) {
            col.headYRatio += col.speed;
            if (col.headYRatio > 1.25f) {
                col.headYRatio = -0.15f;
                col.charSeed = random.nextInt(1000);
            }
        }
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        float cx = w / 2f;
        float cy = h * 0.42f;
        for (int i = 0; i < sparks.size(); i++) {
            SparkParticle sp = sparks.get(i);
            sp.x += sp.vx;
            sp.y += sp.vy;
            sp.angle += sp.orbitSpeed;
            sp.alpha -= 0.018f;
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
        float cy = h * 0.41f;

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

        // 3. Top Header Banner
        subTextPaint.setTextSize(10.5f * density);
        subTextPaint.setColor(themePrimary);
        subTextPaint.setLetterSpacing(0.10f);
        canvas.drawText(activeHeaderBanner, cx, h * 0.075f, subTextPaint);
        subTextPaint.setLetterSpacing(0f);

        textPaint.setTextSize(13.5f * density);
        textPaint.setColor(0xEEFFFFFF);
        canvas.drawText(sourceLang + "  ━━━▶  " + targetLang, cx, h * 0.122f, textPaint);

        // 4. Layout Coordinates for Left/Right Holographic Terminals & Central Core
        boolean usesDualTerminals = (activeEngineType == ConverterAnimationManager.ENGINE_QUANTUM_REACTOR);
        float terminalWidth = Math.min(w * 0.265f, 114f * density);
        float terminalHeight = Math.min(h * 0.31f, 162f * density);
        float marginX = Math.max(10f * density, w * 0.03f);

        leftTerminalRect.set(
                marginX,
                cy - terminalHeight / 2f,
                marginX + terminalWidth,
                cy + terminalHeight / 2f
        );
        rightTerminalRect.set(
                w - marginX - terminalWidth,
                cy - terminalHeight / 2f,
                w - marginX,
                cy + terminalHeight / 2f
        );

        float coreRadius = usesDualTerminals ? Math.min(w * 0.155f, 64f * density) : Math.min(w * 0.22f, 92f * density);
        float leftBound = usesDualTerminals ? leftTerminalRect.right : (w * 0.06f);
        float rightBound = usesDualTerminals ? rightTerminalRect.left : (w * 0.94f);

        // 5. Engine-Specific Central Spectacle & Stream Connectors (17 Engines)
        switch (activeEngineType) {
            case ConverterAnimationManager.ENGINE_MATRIX_RAIN:
                drawMatrixBreachCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_NEURAL_SYNAPSE:
                drawNeuralSynapseCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_REDTEAM_EXPLOIT:
                drawRedTeamExploitCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_BLACKHOLE_SINGULARITY:
                drawBlackHoleSingularityCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_CYBERPUNK_GLITCH:
                drawCyberpunkGlitchCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_DNA_HELIX:
                drawDnaDoubleHelixCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_TESLA_LIGHTNING:
                drawTeslaLightningCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_ORBITAL_RADAR:
                drawOrbitalRadarCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_4D_TESSERACT:
                draw4DTesseractCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_HYPERSPACE_WARP:
                drawHyperspaceWarpCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_SAMURAI_KATANA:
                drawSamuraiKatanaCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_MYSTIC_MANDALA:
                drawMysticMandalaCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_JARVIS_HUD:
                drawJarvisHudCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_SUPERNOVA_PULSAR:
                drawSupernovaPulsarCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_SYNTHWAVE_SPECTRUM:
                drawSynthwaveSpectrumCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_CRYSTAL_PRISM:
                drawCrystalPrismCenter(canvas, leftBound, rightBound, cx, cy, coreRadius, density);
                break;
            case ConverterAnimationManager.ENGINE_QUANTUM_REACTOR:
            default:
                drawBezierStreamsAndTokens(canvas, leftTerminalRect.right, rightTerminalRect.left, cx, cy, coreRadius, density);
                drawQuantumReactorCore(canvas, cx, cy, coreRadius, density);
                break;
        }

        // 6. Left Source Terminal & Right Target Terminal (Only when dual terminals engine)
        if (usesDualTerminals) {
            drawCodeTerminal(canvas, leftTerminalRect, sourceLang, true, density);
            drawCodeTerminal(canvas, rightTerminalRect, targetLang, false, density);
        }

        // 7. Ambient Sparks
        for (SparkParticle sp : sparks) {
            particlePaint.setColor(sp.color);
            particlePaint.setAlpha((int) (sp.alpha * 220));
            canvas.drawCircle(sp.x, sp.y, sp.radius, particlePaint);
        }

        // 8. Bottom 6-Stage Conversion Pipeline HUD Card
        drawCompilerPipelineCard(canvas, w, h, cx, density);
    }

    private void drawEngineBackgroundLayer(Canvas canvas, int w, int h, float cx, float cy, float density) {
        if (activeEngineType == ConverterAnimationManager.ENGINE_MATRIX_RAIN) {
            matrixPaint.setTextSize(10f * density);
            for (int c = 0; c < matrixColumns.size(); c++) {
                MatrixColumn col = matrixColumns.get(c);
                float x = col.xRatio * w;
                float headY = col.headYRatio * h;
                float stepY = 12.5f * density;
                for (int k = 0; k < col.length; k++) {
                    float gy = headY - k * stepY;
                    if (gy < 0 || gy > h) continue;
                    String glyph = MATRIX_GLYPHS[(col.charSeed + k * 3 + c) % MATRIX_GLYPHS.length];
                    if (k == 0) {
                        matrixPaint.setColor(0xFFFFFFFF);
                        matrixPaint.setAlpha(235);
                    } else {
                        matrixPaint.setColor(themePrimary);
                        int alpha = Math.max(20, 190 - (k * 170 / col.length));
                        matrixPaint.setAlpha(alpha);
                    }
                    canvas.drawText(glyph, x, gy, matrixPaint);
                }
            }
        } else if (activeEngineType == ConverterAnimationManager.ENGINE_REDTEAM_EXPLOIT
                || activeEngineType == ConverterAnimationManager.ENGINE_CYBERPUNK_GLITCH) {
            matrixPaint.setTextSize(8.5f * density);
            matrixPaint.setColor(themePrimary);
            matrixPaint.setAlpha(36);
            int rows = 14;
            float rowStep = h / (float) rows;
            int offsetRow = (int) (continuousTime * 8f);
            for (int r = 0; r < rows; r++) {
                float ry = ((r * rowStep) + (animPhase * rowStep)) % h;
                String hexLine = "0x7FFF0" + ((r + offsetRow) % 9) + "A0  "
                        + HEX_BYTES[(r + offsetRow) % HEX_BYTES.length] + " "
                        + HEX_BYTES[(r * 2 + offsetRow) % HEX_BYTES.length] + " "
                        + HEX_BYTES[(r * 3 + offsetRow) % HEX_BYTES.length] + " "
                        + HEX_BYTES[(r * 5 + offsetRow) % HEX_BYTES.length];
                canvas.drawText(hexLine, w * 0.24f, ry, matrixPaint);
                canvas.drawText(hexLine, w * 0.76f, ry, matrixPaint);
            }
            gridPaint.setColor(0x18FFFFFF);
            for (float y = 0; y < h; y += 5f * density) {
                canvas.drawLine(0, y, w, y, gridPaint);
            }
        } else {
            gridPaint.setColor((themePrimary & 0x00FFFFFF) | 0x18000000);
            float gridSpacing = 34f * density;
            float gridShift = (animPhase * gridSpacing);
            for (float x = -gridSpacing + gridShift; x < w + gridSpacing; x += gridSpacing) {
                canvas.drawLine(x, 0, x, h, gridPaint);
            }
            for (float y = -gridSpacing + gridShift; y < h + gridSpacing; y += gridSpacing) {
                canvas.drawLine(0, y, w, y, gridPaint);
            }
        }

        float pulseScale = 1f + 0.10f * (float) Math.sin(animPhase * Math.PI * 2);
        float auraRadius = Math.min(w, h) * 0.42f * pulseScale;
        glowPaint.setShader(new RadialGradient(
                cx, cy, Math.max(1f, auraRadius),
                new int[]{
                        (themePrimary & 0x00FFFFFF) | 0x44000000,
                        (themeSecondary & 0x00FFFFFF) | 0x24000000,
                        0x00050814
                },
                new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(cx, cy, auraRadius, glowPaint);
    }

    // =========================================================================
    // ENGINE 2: MATRIX DIGITAL BREACH
    // =========================================================================
    private void drawMatrixBreachCenter(Canvas canvas, float leftEdge, float rightEdge,
                                        float cx, float cy, float coreRadius, float density) {
        int w = getWidth();
        int h = getHeight();

        // 1. Moving Cyber Laser Scanline with Bloom
        laserPaint.setStrokeWidth(2.5f * density);
        laserPaint.setColor(themeAccent);
        laserPaint.setAlpha(175);
        float scanY = ((continuousTime * 115f * density) % (h * 0.65f));
        canvas.drawLine(0, scanY, w, scanY, laserPaint);

        // 2. Retro Hacker Terminal Prompts at top-mid
        matrixPaint.setColor(themePrimary);
        matrixPaint.setTextSize(11f * density);
        matrixPaint.setTypeface(Typeface.MONOSPACE);
        canvas.drawText("> ROOT@TERMINAL: INITIATING KERNEL BYPASS...", w * 0.08f, cy - 84f * density, matrixPaint);
        canvas.drawText("> TARGET: " + targetLang + " // 0x7FFA DECRYPTED", w * 0.08f, cy - 68f * density, matrixPaint);

        // 3. Central Hex Lock Concentric Tumblers
        for (int r = 0; r < 3; r++) {
            float rad = coreRadius * (1.18f - r * 0.22f);
            coreOuterRect.set(cx - rad, cy - rad, cx + rad, cy + rad);
            arcPaint.setStrokeWidth((3.8f - r * 0.8f) * density);
            arcPaint.setColor(r % 2 == 0 ? themePrimary : themeAccent);
            float baseAngle = (r % 2 == 0 ? 1 : -1) * continuousTime * 110f;
            for (int seg = 0; seg < 6; seg++) {
                canvas.drawArc(coreOuterRect, baseAngle + seg * 60f, 32f, false, arcPaint);
            }
        }

        // Concentric crosshair
        ringPaint.setStrokeWidth(1.5f * density);
        ringPaint.setColor(0x8800FF66);
        canvas.drawLine(cx - coreRadius * 1.35f, cy, cx + coreRadius * 1.35f, cy, ringPaint);
        canvas.drawLine(cx, cy - coreRadius * 1.35f, cx, cy + coreRadius * 1.35f, ringPaint);

        // Rotating digital hex bytes around the ring
        badgeTextPaint.setTextSize(9f * density);
        badgeTextPaint.setColor(themeAccent);
        for (int i = 0; i < 8; i++) {
            double ang = Math.toRadians(continuousTime * 50f + i * 45f);
            float hx = cx + (float) Math.cos(ang) * (coreRadius * 1.32f);
            float hy = cy + (float) Math.sin(ang) * (coreRadius * 1.32f);
            canvas.drawText(HEX_BYTES[(i + (int) (continuousTime * 4)) % HEX_BYTES.length], hx, hy + 3f * density, badgeTextPaint);
        }

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.70f, "ROOT BREACH", density);
    }

    // =========================================================================
    // ENGINE 3: AI NEURAL SYNAPSE CORTEX
    // =========================================================================
    private void drawNeuralSynapseCenter(Canvas canvas, float leftEdge, float rightEdge,
                                         float cx, float cy, float coreRadius, float density) {
        float spanW = rightEdge - leftEdge;
        float[] layerX = {
                leftEdge + spanW * 0.06f,
                leftEdge + spanW * 0.34f,
                leftEdge + spanW * 0.66f,
                rightEdge - spanW * 0.06f
        };
        int[] layerCounts = {3, 4, 4, 3};

        for (int l = 0; l < 3; l++) {
            int c1 = layerCounts[l];
            int c2 = layerCounts[l + 1];
            for (int i = 0; i < c1; i++) {
                float y1 = cy + (i - (c1 - 1) / 2f) * 32f * density;
                for (int j = 0; j < c2; j++) {
                    float y2 = cy + (j - (c2 - 1) / 2f) * 32f * density;
                    streamPaint.setStrokeWidth(1.4f * density);
                    streamPaint.setColor((themePrimary & 0x00FFFFFF) | 0x38000000);
                    canvas.drawLine(layerX[l], y1, layerX[l + 1], y2, streamPaint);

                    float pulseT = (animPhase * 2f + (i * 0.23f + j * 0.31f + l * 0.19f)) % 1f;
                    float px = layerX[l] + pulseT * (layerX[l + 1] - layerX[l]);
                    float py = y1 + pulseT * (y2 - y1);
                    particlePaint.setColor((i + j) % 2 == 0 ? themePrimary : themeAccent);
                    particlePaint.setAlpha(220);
                    canvas.drawCircle(px, py, 3.2f * density, particlePaint);
                }
            }
        }

        for (int l = 0; l < 4; l++) {
            int count = layerCounts[l];
            for (int i = 0; i < count; i++) {
                float ny = cy + (i - (count - 1) / 2f) * 32f * density;
                float pulse = 1f + 0.22f * (float) Math.sin(continuousTime * 4f + l + i);
                particlePaint.setColor(l % 2 == 0 ? themePrimary : themeSecondary);
                particlePaint.setAlpha(75);
                canvas.drawCircle(layerX[l], ny, 10f * density * pulse, particlePaint);
                particlePaint.setAlpha(245);
                canvas.drawCircle(layerX[l], ny, 5.2f * density, particlePaint);
            }
        }

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.68f, "AI CORTEX", density);
    }

    // =========================================================================
    // ENGINE 4: RED-TEAM ROOTKIT EXPLOIT
    // =========================================================================
    private void drawRedTeamExploitCenter(Canvas canvas, float leftEdge, float rightEdge,
                                          float cx, float cy, float coreRadius, float density) {
        laserPaint.setStrokeWidth(2.6f * density);
        laserPaint.setColor(themePrimary);
        canvas.drawLine(leftEdge, cy - 14f * density, cx - coreRadius, cy, laserPaint);
        canvas.drawLine(leftEdge, cy + 14f * density, cx - coreRadius, cy, laserPaint);
        laserPaint.setColor(themeAccent);
        canvas.drawLine(cx + coreRadius, cy, rightEdge, cy - 14f * density, laserPaint);
        canvas.drawLine(cx + coreRadius, cy, rightEdge, cy + 14f * density, laserPaint);

        for (int ring = 0; ring < 3; ring++) {
            float rad = coreRadius * (1.22f - ring * 0.17f);
            coreOuterRect.set(cx - rad, cy - rad, cx + rad, cy + rad);
            ringPaint.setStrokeWidth(2f * density);
            ringPaint.setColor((themePrimary & 0x00FFFFFF) | 0x55000000);
            canvas.drawOval(coreOuterRect, ringPaint);

            float dir = (ring % 2 == 0) ? 1f : -1f;
            float baseDeg = continuousTime * 80f * dir;
            arcPaint.setStrokeWidth(4.5f * density);
            arcPaint.setColor(ring == 0 ? themePrimary : (ring == 1 ? themeSecondary : themeAccent));
            for (int k = 0; k < 8; k++) {
                canvas.drawArc(coreOuterRect, baseDeg + k * 45f, 18f, false, arcPaint);
            }
        }

        float br = coreRadius * 1.32f;
        float len = 14f * density;
        ringPaint.setStrokeWidth(2.5f * density);
        ringPaint.setColor(themeSecondary);
        canvas.drawLine(cx - br, cy - br, cx - br + len, cy - br, ringPaint);
        canvas.drawLine(cx - br, cy - br, cx - br, cy - br + len, ringPaint);
        canvas.drawLine(cx + br, cy - br, cx + br - len, cy - br, ringPaint);
        canvas.drawLine(cx + br, cy - br, cx + br, cy - br + len, ringPaint);
        canvas.drawLine(cx - br, cy + br, cx - br + len, cy + br, ringPaint);
        canvas.drawLine(cx - br, cy + br, cx - br, cy + br - len, ringPaint);
        canvas.drawLine(cx + br, cy + br, cx + br - len, cy + br, ringPaint);
        canvas.drawLine(cx + br, cy + br, cx + br, cy + br - len, ringPaint);

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.72f, "0DAY ROOT", density);
    }

    // =========================================================================
    // ENGINE 5: GARGANTUA SINGULARITY VORTEX
    // =========================================================================
    private void drawBlackHoleSingularityCenter(Canvas canvas, float leftEdge, float rightEdge,
                                                float cx, float cy, float coreRadius, float density) {
        glowPaint.setShader(new LinearGradient(
                cx, cy - coreRadius * 1.7f, cx, cy + coreRadius * 1.7f,
                new int[]{0x0000E5FF, themeAccent, 0xFFFFFFFF, themeAccent, 0x0000E5FF},
                new float[]{0f, 0.35f, 0.5f, 0.65f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRect(cx - 5f * density, cy - coreRadius * 1.65f, cx + 5f * density, cy + coreRadius * 1.65f, glowPaint);

        float maxDiskR = coreRadius * 1.48f;
        for (int i = 0; i < sparks.size(); i++) {
            SparkParticle sp = sparks.get(i);
            float r = coreRadius * 0.68f + sp.orbitRadius * (maxDiskR - coreRadius * 0.68f);
            float angle = sp.angle + continuousTime * (1.8f / Math.max(0.3f, sp.orbitRadius));
            float px = cx + (float) Math.cos(angle) * r;
            float py = cy + (float) Math.sin(angle) * r * 0.56f;
            particlePaint.setColor(i % 2 == 0 ? themePrimary : themeSecondary);
            particlePaint.setAlpha(210);
            canvas.drawCircle(px, py, (2.2f + (i % 3)) * density, particlePaint);
        }

        coreOuterRect.set(cx - coreRadius * 1.05f, cy - coreRadius * 1.05f, cx + coreRadius * 1.05f, cy + coreRadius * 1.05f);
        arcPaint.setStrokeWidth(6f * density);
        arcPaint.setShader(new LinearGradient(
                coreOuterRect.left, coreOuterRect.top, coreOuterRect.right, coreOuterRect.bottom,
                new int[]{themePrimary, 0xFFFFFFFF, themeSecondary, themeAccent},
                null, Shader.TileMode.CLAMP
        ));
        canvas.drawOval(coreOuterRect, arcPaint);
        arcPaint.setShader(null);

        drawBezierStreamsAndTokens(canvas, leftEdge, rightEdge, cx, cy, coreRadius, density);
        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.74f, "SINGULARITY", density);
    }

    // =========================================================================
    // ENGINE 6: NIGHT CITY CYBERDECK GLITCH
    // =========================================================================
    private void drawCyberpunkGlitchCenter(Canvas canvas, float leftEdge, float rightEdge,
                                           float cx, float cy, float coreRadius, float density) {
        int sliceSeed = (int) (continuousTime * 12f);
        for (int s = 0; s < 5; s++) {
            float sy = cy + ((sliceSeed * 19 + s * 37) % 120 - 60) * density;
            float sw = (40 + ((sliceSeed * 13 + s * 29) % 90)) * density;
            float sx = cx + ((sliceSeed * 7 + s * 23) % 80 - 40) * density;
            particlePaint.setColor(s % 2 == 0 ? 0x5500F0FF : 0x55FF0055);
            canvas.drawRect(sx - sw / 2f, sy, sx + sw / 2f, sy + 4.5f * density, particlePaint);
        }

        streamPathLeft.reset();
        int steps = 28;
        float span = rightEdge - leftEdge;
        for (int i = 0; i <= steps; i++) {
            float x = leftEdge + (i / (float) steps) * span;
            float wave = (float) Math.sin(i * 0.65f + continuousTime * 9f) * 18f * density;
            float y = cy + wave;
            if (i == 0) streamPathLeft.moveTo(x, y);
            else streamPathLeft.lineTo(x, y);
        }
        streamPaint.setStrokeWidth(2.4f * density);
        streamPaint.setColor(themeSecondary);
        canvas.drawPath(streamPathLeft, streamPaint);

        float octR = coreRadius * 1.16f;
        hexPath.reset();
        for (int i = 0; i < 8; i++) {
            double rad = Math.toRadians(22.5 + i * 45.0 + continuousTime * 35f);
            float ox = cx + (float) Math.cos(rad) * octR;
            float oy = cy + (float) Math.sin(rad) * octR;
            if (i == 0) hexPath.moveTo(ox, oy);
            else hexPath.lineTo(ox, oy);
        }
        hexPath.close();
        ringPaint.setStrokeWidth(3f * density);
        ringPaint.setColor(themePrimary);
        canvas.drawPath(hexPath, ringPaint);

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.74f, "CYBERDECK", density);
    }

    // =========================================================================
    // ENGINE 7: BIO-DIGITAL DNA DOUBLE HELIX
    // =========================================================================
    private void drawDnaDoubleHelixCenter(Canvas canvas, float leftEdge, float rightEdge,
                                          float cx, float cy, float coreRadius, float density) {
        int rungs = 16;
        float spanX = rightEdge - leftEdge;
        float ampY = coreRadius * 0.95f;

        for (int i = 0; i < rungs; i++) {
            float t = i / (float) (rungs - 1);
            float x = leftEdge + 8f * density + t * (spanX - 16f * density);
            double phase = t * Math.PI * 3.2 + continuousTime * 3.8;
            float y1 = cy + (float) Math.sin(phase) * ampY;
            float y2 = cy - (float) Math.sin(phase) * ampY;

            streamPaint.setStrokeWidth(1.8f * density);
            streamPaint.setColor(0x55FFFFFF);
            canvas.drawLine(x, y1, x, y2, streamPaint);

            particlePaint.setColor(themePrimary);
            particlePaint.setAlpha(240);
            canvas.drawCircle(x, y1, 4.5f * density, particlePaint);

            particlePaint.setColor(themeAccent);
            particlePaint.setAlpha(240);
            canvas.drawCircle(x, y2, 4.5f * density, particlePaint);
        }

        float spliceX = leftEdge + animPhase * spanX;
        laserPaint.setStrokeWidth(2.5f * density);
        laserPaint.setColor(themeSecondary);
        canvas.drawLine(spliceX, cy - coreRadius * 1.25f, spliceX, cy + coreRadius * 1.25f, laserPaint);

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.64f, "DNA SPLICE", density);
    }

    // =========================================================================
    // ENGINE 8: HIGH-VOLTAGE TESLA ARC STORM
    // =========================================================================
    private void drawTeslaLightningCenter(Canvas canvas, float leftEdge, float rightEdge,
                                          float cx, float cy, float coreRadius, float density) {
        for (int b = -1; b <= 1; b++) {
            drawJaggedLightningBolt(canvas, leftEdge, cy + b * 24f * density,
                    cx - coreRadius * 0.7f, cy + b * 8f * density,
                    b == 0 ? 0xFFFFFFFF : themePrimary, density);
            drawJaggedLightningBolt(canvas, cx + coreRadius * 0.7f, cy + b * 8f * density,
                    rightEdge, cy + b * 24f * density,
                    b == 0 ? 0xFFFFFFFF : themeSecondary, density);
        }

        for (int wRing = 0; wRing < 3; wRing++) {
            float waveT = (animPhase + wRing / 3f) % 1f;
            float rad = coreRadius * (0.75f + waveT * 0.75f);
            ringPaint.setStrokeWidth((3f * (1f - waveT)) * density);
            ringPaint.setColor(themePrimary);
            ringPaint.setAlpha((int) ((1f - waveT) * 190));
            canvas.drawCircle(cx, cy, rad, ringPaint);
        }

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.72f, "TESLA COIL", density);
    }

    private void drawJaggedLightningBolt(Canvas canvas, float x1, float y1, float x2, float y2,
                                         int color, float density) {
        lightningPath.reset();
        lightningPath.moveTo(x1, y1);
        int segments = 7;
        for (int i = 1; i < segments; i++) {
            float t = i / (float) segments;
            float bx = x1 + t * (x2 - x1);
            float by = y1 + t * (y2 - y1) + (random.nextFloat() - 0.5f) * 26f * density;
            lightningPath.lineTo(bx, by);
        }
        lightningPath.lineTo(x2, y2);

        streamPaint.setStrokeWidth(4.8f * density);
        streamPaint.setColor((color & 0x00FFFFFF) | 0x44000000);
        canvas.drawPath(lightningPath, streamPaint);

        streamPaint.setStrokeWidth(2.0f * density);
        streamPaint.setColor(color);
        canvas.drawPath(lightningPath, streamPaint);
    }

    // =========================================================================
    // ENGINE 9: ORBITAL SATELLITE & TACTICAL RADAR HUD
    // =========================================================================
    private void drawOrbitalRadarCenter(Canvas canvas, float leftEdge, float rightEdge,
                                        float cx, float cy, float coreRadius, float density) {
        float radarR = coreRadius * 1.28f;

        ringPaint.setStrokeWidth(1.4f * density);
        ringPaint.setColor((themePrimary & 0x00FFFFFF) | 0x44000000);
        canvas.drawCircle(cx, cy, radarR, ringPaint);
        canvas.drawCircle(cx, cy, radarR * 0.72f, ringPaint);
        canvas.drawCircle(cx, cy, radarR * 0.44f, ringPaint);

        canvas.drawLine(cx - radarR, cy, cx + radarR, cy, ringPaint);
        canvas.drawLine(cx, cy - radarR, cx, cy + radarR, ringPaint);

        float sweepDeg = continuousTime * 140f;
        coreOuterRect.set(cx - radarR, cy - radarR, cx + radarR, cy + radarR);
        glowPaint.setShader(null);
        glowPaint.setColor((themePrimary & 0x00FFFFFF) | 0x38000000);
        canvas.drawArc(coreOuterRect, sweepDeg - 42f, 42f, true, glowPaint);

        double sweepRad = Math.toRadians(sweepDeg);
        laserPaint.setStrokeWidth(2.4f * density);
        laserPaint.setColor(themePrimary);
        canvas.drawLine(cx, cy,
                cx + (float) Math.cos(sweepRad) * radarR,
                cy + (float) Math.sin(sweepRad) * radarR,
                laserPaint);

        for (int s = 0; s < 3; s++) {
            double satRad = Math.toRadians(-continuousTime * 75f + s * 120f);
            float sx = cx + (float) Math.cos(satRad) * radarR;
            float sy = cy + (float) Math.sin(satRad) * radarR;
            particlePaint.setColor(themeAccent);
            particlePaint.setAlpha(240);
            canvas.drawCircle(sx, sy, 4.5f * density, particlePaint);
        }

        drawBezierStreamsAndTokens(canvas, leftEdge, rightEdge, cx, cy, coreRadius * 0.85f, density);
        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.66f, "RADAR LOCK", density);
    }

    // =========================================================================
    // ENGINE 10: 4D HYPERCUBE TESSERACT
    // =========================================================================
    private void draw4DTesseractCenter(Canvas canvas, float leftEdge, float rightEdge,
                                       float cx, float cy, float coreRadius, float density) {
        drawBezierStreamsAndTokens(canvas, leftEdge, rightEdge, cx, cy, coreRadius, density);

        float[] outerX = new float[8];
        float[] outerY = new float[8];
        float[] innerX = new float[8];
        float[] innerY = new float[8];

        float angleA = continuousTime * 1.3f;
        float angleB = continuousTime * 0.9f;
        float cosA = (float) Math.cos(angleA), sinA = (float) Math.sin(angleA);
        float cosB = (float) Math.cos(angleB), sinB = (float) Math.sin(angleB);

        float outerScale = coreRadius * 0.88f;
        float innerScale = coreRadius * 0.46f;

        for (int v = 0; v < 8; v++) {
            float vx = ((v & 1) == 0) ? -1f : 1f;
            float vy = ((v & 2) == 0) ? -1f : 1f;
            float vz = ((v & 4) == 0) ? -1f : 1f;

            float rx1 = vx * cosA - vz * sinA;
            float rz1 = vx * sinA + vz * cosA;
            float ry1 = vy * cosB - rz1 * sinB;
            float rz2 = vy * sinB + rz1 * cosB;
            float persp1 = 2.6f / (2.6f - rz2 * 0.45f);
            outerX[v] = cx + rx1 * outerScale * persp1;
            outerY[v] = cy + ry1 * outerScale * persp1;

            float irx1 = vx * cosB + vz * sinB;
            float irz1 = -vx * sinB + vz * cosB;
            float iry1 = vy * cosA - irz1 * sinA;
            float irz2 = vy * sinA + irz1 * cosA;
            float persp2 = 2.6f / (2.6f - irz2 * 0.45f);
            innerX[v] = cx + irx1 * innerScale * persp2;
            innerY[v] = cy + iry1 * innerScale * persp2;
        }

        int[][] edges = {
                {0, 1}, {2, 3}, {4, 5}, {6, 7},
                {0, 2}, {1, 3}, {4, 6}, {5, 7},
                {0, 4}, {1, 5}, {2, 6}, {3, 7}
        };

        ringPaint.setStrokeWidth(2.0f * density);
        ringPaint.setColor(themePrimary);
        for (int[] e : edges) {
            canvas.drawLine(outerX[e[0]], outerY[e[0]], outerX[e[1]], outerY[e[1]], ringPaint);
        }

        ringPaint.setStrokeWidth(1.6f * density);
        ringPaint.setColor(themeSecondary);
        for (int[] e : edges) {
            canvas.drawLine(innerX[e[0]], innerY[e[0]], innerX[e[1]], innerY[e[1]], ringPaint);
        }

        ringPaint.setStrokeWidth(1.3f * density);
        ringPaint.setColor((themeAccent & 0x00FFFFFF) | 0x99000000);
        for (int v = 0; v < 8; v++) {
            canvas.drawLine(outerX[v], outerY[v], innerX[v], innerY[v], ringPaint);
            particlePaint.setColor(themePrimary);
            particlePaint.setAlpha(235);
            canvas.drawCircle(outerX[v], outerY[v], 3.2f * density, particlePaint);
        }

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.52f, "TESSERACT", density);
    }

    // =========================================================================
    // ENGINE 11: HYPERSPACE WARP TUNNEL
    // =========================================================================
    private void drawHyperspaceWarpCenter(Canvas canvas, float leftEdge, float rightEdge,
                                          float cx, float cy, float coreRadius, float density) {
        int w = getWidth();
        int h = getHeight();

        // 1. Perspective Hyperdrive Star Streaks zooming towards the viewer
        float maxDist = (float) Math.hypot(w, h) * 0.7f;
        int starCount = 56;
        for (int i = 0; i < starCount; i++) {
            float baseAngle = (i / (float) starCount) * 360f;
            float speed = 0.7f + (i % 4) * 0.2f;
            float t = (continuousTime * speed + (i * 0.17f)) % 1.0f;
            float rStart = t * t * maxDist;
            float rEnd = rStart + (10f + t * 40f) * density;

            double rad = Math.toRadians(baseAngle);
            float x1 = cx + (float) Math.cos(rad) * rStart;
            float y1 = cy + (float) Math.sin(rad) * rStart;
            float x2 = cx + (float) Math.cos(rad) * rEnd;
            float y2 = cy + (float) Math.sin(rad) * rEnd;

            laserPaint.setStrokeWidth((1.4f + t * 3.2f) * density);
            int color = (i % 3 == 0) ? themePrimary : ((i % 3 == 1) ? themeSecondary : Color.WHITE);
            laserPaint.setColor(color);
            laserPaint.setAlpha(Math.min(255, (int) (t * 260)));
            canvas.drawLine(x1, y1, x2, y2, laserPaint);
        }

        // 2. Cockpit Navigational HUD Rings
        for (int g = 0; g < 3; g++) {
            float gateT = (animPhase + g * 0.33f) % 1f;
            float rad = coreRadius * (0.35f + gateT * 1.05f);
            ringPaint.setStrokeWidth((1.5f + gateT * 2f) * density);
            ringPaint.setColor(g % 2 == 0 ? themePrimary : themeSecondary);
            ringPaint.setAlpha((int) ((1f - gateT) * 200));
            canvas.drawCircle(cx, cy, rad, ringPaint);
        }

        coreOuterRect.set(cx - coreRadius * 0.85f, cy - coreRadius * 0.85f, cx + coreRadius * 0.85f, cy + coreRadius * 0.85f);
        arcPaint.setStrokeWidth(3.5f * density);
        arcPaint.setColor(themeAccent);
        canvas.drawArc(coreOuterRect, continuousTime * 110f, 60f, false, arcPaint);
        canvas.drawArc(coreOuterRect, continuousTime * 110f + 180f, 60f, false, arcPaint);

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.65f, "WARP 9.9", density);
    }

    // =========================================================================
    // ENGINE 12: CYBER RONIN KATANA MATRIX
    // =========================================================================
    private void drawSamuraiKatanaCenter(Canvas canvas, float leftEdge, float rightEdge,
                                         float cx, float cy, float coreRadius, float density) {
        float slashReach = coreRadius * 1.55f;
        float[][] slashes = {
                {-slashReach, -slashReach * 0.7f, slashReach, slashReach * 0.7f},
                {-slashReach, slashReach * 0.7f, slashReach, -slashReach * 0.7f},
                {-slashReach * 0.8f, -slashReach, slashReach * 0.8f, slashReach}
        };

        for (int s = 0; s < slashes.length; s++) {
            float[] sl = slashes[s];
            float sx1 = cx + sl[0], sy1 = cy + sl[1];
            float sx2 = cx + sl[2], sy2 = cy + sl[3];

            laserPaint.setStrokeWidth(6.5f * density);
            laserPaint.setColor(((s % 2 == 0 ? themePrimary : themeSecondary) & 0x00FFFFFF) | 0x66000000);
            canvas.drawLine(sx1, sy1, sx2, sy2, laserPaint);

            laserPaint.setStrokeWidth(2.2f * density);
            laserPaint.setColor(0xFFFFFFFF);
            canvas.drawLine(sx1, sy1, sx2, sy2, laserPaint);

            float glintT = (animPhase * 1.8f + s * 0.33f) % 1f;
            float gx = sx1 + glintT * (sx2 - sx1);
            float gy = sy1 + glintT * (sy2 - sy1);
            particlePaint.setColor(themeAccent);
            particlePaint.setAlpha(245);
            canvas.drawCircle(gx, gy, 6f * density, particlePaint);
        }

        // Concentric Ronin Seal
        coreOuterRect.set(cx - coreRadius * 0.75f, cy - coreRadius * 0.75f, cx + coreRadius * 0.75f, cy + coreRadius * 0.75f);
        arcPaint.setStrokeWidth(3f * density);
        arcPaint.setColor(themePrimary);
        canvas.drawArc(coreOuterRect, continuousTime * 90f, 90f, false, arcPaint);
        canvas.drawArc(coreOuterRect, continuousTime * 90f + 180f, 90f, false, arcPaint);

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.65f, "KATANA", density);
    }

    // =========================================================================
    // ENGINE 13: MYSTIC ELDRITCH MANDALA PORTAL (NEW!)
    // =========================================================================
    private void drawMysticMandalaCenter(Canvas canvas, float leftEdge, float rightEdge,
                                         float cx, float cy, float coreRadius, float density) {
        float mandalaR = coreRadius * 1.32f;
        ringPaint.setStrokeWidth(2.2f * density);
        ringPaint.setColor(themePrimary);
        canvas.drawCircle(cx, cy, mandalaR, ringPaint);
        canvas.drawCircle(cx, cy, mandalaR * 0.86f, ringPaint);

        // Two counter-rotating inscribed sacred-geometry squares (8-pointed star)
        for (int sq = 0; sq < 2; sq++) {
            float rot = continuousTime * 45f * (sq == 0 ? 1f : -1f) + sq * 45f;
            hexPath.reset();
            for (int i = 0; i < 4; i++) {
                double rad = Math.toRadians(rot + i * 90.0);
                float px = cx + (float) Math.cos(rad) * mandalaR * 0.95f;
                float py = cy + (float) Math.sin(rad) * mandalaR * 0.95f;
                if (i == 0) hexPath.moveTo(px, py);
                else hexPath.lineTo(px, py);
            }
            hexPath.close();
            ringPaint.setStrokeWidth(2.0f * density);
            ringPaint.setColor(sq == 0 ? themePrimary : themeAccent);
            canvas.drawPath(hexPath, ringPaint);
        }

        // Rotating eldritch rune glyphs around portal ring
        matrixPaint.setTextSize(9f * density);
        matrixPaint.setColor(themeAccent);
        for (int r = 0; r < 12; r++) {
            double rad = Math.toRadians(-continuousTime * 50f + r * 30.0);
            float rx = cx + (float) Math.cos(rad) * (mandalaR * 0.93f);
            float ry = cy + (float) Math.sin(rad) * (mandalaR * 0.93f) + 3f * density;
            canvas.drawText(MATRIX_GLYPHS[(r + 4) % MATRIX_GLYPHS.length], rx, ry, matrixPaint);
        }

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.68f, "MANDALA", density);
    }

    // =========================================================================
    // ENGINE 14: HOLOGRAPHIC MECH ARMOR OS HUD (NEW!)
    // =========================================================================
    private void drawJarvisHudCenter(Canvas canvas, float leftEdge, float rightEdge,
                                     float cx, float cy, float coreRadius, float density) {
        // Multi-segmented Arc-Reactor Telemetry Rings
        for (int layer = 0; layer < 3; layer++) {
            float rad = coreRadius * (1.30f - layer * 0.16f);
            coreOuterRect.set(cx - rad, cy - rad, cx + rad, cy + rad);
            arcPaint.setStrokeWidth((4.0f - layer) * density);
            arcPaint.setColor(layer == 1 ? themeSecondary : themePrimary);
            float dir = (layer % 2 == 0) ? 1f : -1.4f;
            float base = continuousTime * 65f * dir;
            int segs = 5 + layer * 2;
            float step = 360f / segs;
            for (int s = 0; s < segs; s++) {
                canvas.drawArc(coreOuterRect, base + s * step, step * 0.55f, false, arcPaint);
            }
        }

        // Holographic angled callout lines & live OS readouts
        ringPaint.setStrokeWidth(1.5f * density);
        ringPaint.setColor(themeAccent);
        float cTopY = cy - coreRadius * 1.25f;
        canvas.drawLine(cx + coreRadius * 0.6f, cy - coreRadius * 0.6f, cx + coreRadius * 1.05f, cTopY, ringPaint);
        canvas.drawLine(cx + coreRadius * 1.05f, cTopY, cx + coreRadius * 1.55f, cTopY, ringPaint);
        badgeTextPaint.setTextSize(7.8f * density);
        badgeTextPaint.setColor(themeSecondary);
        canvas.drawText("SYS.FLUX: 99.8%", cx + coreRadius * 1.28f, cTopY - 4f * density, badgeTextPaint);

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.68f, "MECH HUD", density);
    }

    // =========================================================================
    // ENGINE 15: COSMIC SUPERNOVA PULSAR (NEW!)
    // =========================================================================
    private void drawSupernovaPulsarCenter(Canvas canvas, float leftEdge, float rightEdge,
                                           float cx, float cy, float coreRadius, float density) {
        // Twin Sweeping Relativistic Pulsar Lighthouse Beams
        double beamAngle = continuousTime * 2.2;
        float beamLen = coreRadius * 1.75f;
        float bx = (float) Math.cos(beamAngle) * beamLen;
        float by = (float) Math.sin(beamAngle) * beamLen;

        laserPaint.setStrokeWidth(9f * density);
        laserPaint.setColor((themeSecondary & 0x00FFFFFF) | 0x44000000);
        canvas.drawLine(cx - bx, cy - by, cx + bx, cy + by, laserPaint);

        laserPaint.setStrokeWidth(3f * density);
        laserPaint.setColor(0xFFFFFFFF);
        canvas.drawLine(cx - bx, cy - by, cx + bx, cy + by, laserPaint);

        // Solar Prominence Corona Flares around the star
        int flares = 12;
        for (int f = 0; f < flares; f++) {
            double a = Math.toRadians(f * (360.0 / flares) + continuousTime * 40f);
            float pulseR = coreRadius * (0.95f + 0.32f * (float) Math.sin(continuousTime * 5f + f));
            float fx = cx + (float) Math.cos(a) * pulseR;
            float fy = cy + (float) Math.sin(a) * pulseR;
            particlePaint.setColor(f % 2 == 0 ? themePrimary : themeAccent);
            particlePaint.setAlpha(185);
            canvas.drawCircle(fx, fy, 6.5f * density, particlePaint);
        }

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.72f, "SUPERNOVA", density);
    }

    // =========================================================================
    // ENGINE 16: SYNTHWAVE LIQUID AUDIO SPECTRUM (NEW!)
    // =========================================================================
    private void drawSynthwaveSpectrumCenter(Canvas canvas, float leftEdge, float rightEdge,
                                             float cx, float cy, float coreRadius, float density) {
        // Mirrored 20-Band Neon Equalizer Bars spanning between terminals
        int bars = 20;
        float span = rightEdge - leftEdge - 12f * density;
        float startX = leftEdge + 6f * density;
        float barStep = span / bars;

        codeLinePaint.setStrokeWidth(3.2f * density);
        for (int i = 0; i < bars; i++) {
            float bx = startX + i * barStep + barStep * 0.5f;
            float wave = 0.25f + 0.75f * Math.abs((float) Math.sin(continuousTime * 4.5f + i * 0.45f));
            float barHalfH = wave * coreRadius * 1.15f;
            codeLinePaint.setColor(i % 2 == 0 ? themePrimary : themeSecondary);
            codeLinePaint.setAlpha(195);
            canvas.drawLine(bx, cy - barHalfH, bx, cy + barHalfH, codeLinePaint);
        }

        // Flowing Harmonic Sine Wave Ribbon
        streamPathLeft.reset();
        int pts = 32;
        for (int p = 0; p <= pts; p++) {
            float x = leftEdge + (p / (float) pts) * (rightEdge - leftEdge);
            float y = cy + (float) Math.cos(p * 0.35f - continuousTime * 6f) * coreRadius * 0.55f;
            if (p == 0) streamPathLeft.moveTo(x, y);
            else streamPathLeft.lineTo(x, y);
        }
        streamPaint.setStrokeWidth(2.6f * density);
        streamPaint.setColor(themeAccent);
        canvas.drawPath(streamPathLeft, streamPaint);

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.68f, "SPECTRUM", density);
    }

    // =========================================================================
    // ENGINE 17: QUANTUM CRYSTAL PRISM REFRACTION (NEW!)
    // =========================================================================
    private void drawCrystalPrismCenter(Canvas canvas, float leftEdge, float rightEdge,
                                        float cx, float cy, float coreRadius, float density) {
        // Concentrated White-Hot Input Laser Beam from Left Terminal into Prism Center
        laserPaint.setStrokeWidth(6.5f * density);
        laserPaint.setColor(0x5500E5FF);
        canvas.drawLine(leftEdge, cy, cx - coreRadius * 0.35f, cy, laserPaint);
        laserPaint.setStrokeWidth(2.6f * density);
        laserPaint.setColor(0xFFFFFFFF);
        canvas.drawLine(leftEdge, cy, cx - coreRadius * 0.35f, cy, laserPaint);

        // 7-Band Rainbow Dispersion Spectrum Fanning from Prism to Right Terminal
        for (int band = 0; band < RAINBOW_SPECTRUM.length; band++) {
            float offsetRatio = (band - 3f) / 3f; // -1 to +1
            float endY = cy + offsetRatio * coreRadius * 1.05f;
            streamPaint.setStrokeWidth(3.0f * density);
            streamPaint.setColor(RAINBOW_SPECTRUM[band]);
            streamPaint.setAlpha(225);
            canvas.drawLine(cx + coreRadius * 0.25f, cy + offsetRatio * 8f * density, rightEdge, endY, streamPaint);
        }

        // Rotating Optical Triangle Prism around Core
        float prismR = coreRadius * 1.24f;
        hexPath.reset();
        for (int i = 0; i < 3; i++) {
            double rad = Math.toRadians(-90.0 + i * 120.0 + Math.sin(continuousTime * 2f) * 14.0);
            float px = cx + (float) Math.cos(rad) * prismR;
            float py = cy + (float) Math.sin(rad) * prismR;
            if (i == 0) hexPath.moveTo(px, py);
            else hexPath.lineTo(px, py);
        }
        hexPath.close();
        ringPaint.setStrokeWidth(3.2f * density);
        ringPaint.setColor(0xEEFFFFFF);
        canvas.drawPath(hexPath, ringPaint);

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.62f, "PRISM OPTIC", density);
    }

    // =========================================================================
    // SHARED HELPER: CENTRAL PROGRESS SHIELD READOUT
    // =========================================================================
    private void drawCoreProgressReadout(Canvas canvas, float cx, float cy, float shieldRadius,
                                         String subtitle, float density) {
        coreInnerRect.set(cx - shieldRadius * 1.16f, cy - shieldRadius * 1.16f,
                cx + shieldRadius * 1.16f, cy + shieldRadius * 1.16f);
        arcPaint.setStrokeWidth(6.5f * density);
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

        panelBgPaint.setColor(0xEE070C1D);
        canvas.drawCircle(cx, cy, shieldRadius, panelBgPaint);

        percentPaint.setTextSize(19.5f * density);
        percentPaint.setColor(progress >= 100 ? themeAccent : Color.WHITE);
        canvas.drawText(progress + "%", cx, cy + 3.5f * density, percentPaint);

        subTextPaint.setTextSize(7.8f * density);
        subTextPaint.setColor(progress >= 100 ? themeAccent : themePrimary);
        canvas.drawText(progress >= 100 ? "VERIFIED ✓" : subtitle, cx, cy + 17.5f * density, subTextPaint);
    }

    private void drawBezierStreamsAndTokens(Canvas canvas, float leftEdge, float rightEdge,
                                            float cx, float cy, float coreRadius, float density) {
        float coreLeft = cx - coreRadius * 0.92f;
        float coreRight = cx + coreRadius * 0.92f;

        int[] laneOffsets = {-1, 0, 1};
        for (int lane : laneOffsets) {
            float yOffset = lane * 24f * density;
            float ctrlYOffset = lane * 42f * density;

            streamPathLeft.reset();
            streamPathLeft.moveTo(leftEdge, cy + yOffset);
            streamPathLeft.cubicTo(
                    (leftEdge + coreLeft) * 0.5f, cy + ctrlYOffset,
                    (leftEdge + coreLeft) * 0.5f, cy - ctrlYOffset * 0.4f,
                    coreLeft, cy + yOffset * 0.35f
            );
            streamPaint.setStrokeWidth(1.8f * density);
            streamPaint.setColor((themePrimary & 0x00FFFFFF) | 0x38000000);
            canvas.drawPath(streamPathLeft, streamPaint);

            streamPathRight.reset();
            streamPathRight.moveTo(coreRight, cy + yOffset * 0.35f);
            streamPathRight.cubicTo(
                    (coreRight + rightEdge) * 0.5f, cy - ctrlYOffset * 0.4f,
                    (coreRight + rightEdge) * 0.5f, cy + ctrlYOffset,
                    rightEdge, cy + yOffset
            );
            streamPaint.setColor((themeSecondary & 0x00FFFFFF) | 0x38000000);
            canvas.drawPath(streamPathRight, streamPaint);
        }

        badgeTextPaint.setTextSize(8.5f * density);
        for (StreamOrb orb : streamOrbs) {
            float yOffset = orb.lane * 24f * density;
            float ctrlYOffset = orb.lane * 42f * density;
            Path activePath = orb.leftToCenter ? streamPathLeft : streamPathRight;
            activePath.reset();
            if (orb.leftToCenter) {
                activePath.moveTo(leftEdge, cy + yOffset);
                activePath.cubicTo(
                        (leftEdge + coreLeft) * 0.5f, cy + ctrlYOffset,
                        (leftEdge + coreLeft) * 0.5f, cy - ctrlYOffset * 0.4f,
                        coreLeft, cy + yOffset * 0.35f
                );
            } else {
                activePath.moveTo(coreRight, cy + yOffset * 0.35f);
                activePath.cubicTo(
                        (coreRight + rightEdge) * 0.5f, cy - ctrlYOffset * 0.4f,
                        (coreRight + rightEdge) * 0.5f, cy + ctrlYOffset,
                        rightEdge, cy + yOffset
                );
            }

            pathMeasure.setPath(activePath, false);
            float len = pathMeasure.getLength();
            if (len > 1f) {
                pathMeasure.getPosTan(orb.t * len, posTanPos, posTanTan);
                float px = posTanPos[0];
                float py = posTanPos[1];

                int orbColor = orb.leftToCenter ? themePrimary : themeSecondary;
                particlePaint.setColor(orbColor);
                particlePaint.setAlpha(70);
                canvas.drawCircle(px, py, orb.size * 2.1f, particlePaint);

                particlePaint.setAlpha(245);
                canvas.drawCircle(px, py, orb.size, particlePaint);

                if (orb.lane != 0) {
                    badgeTextPaint.setColor(orbColor);
                    badgeTextPaint.setAlpha(215);
                    canvas.drawText(orb.token, px, py - 7f * density, badgeTextPaint);
                }
            }
        }
    }

    private void drawCodeTerminal(Canvas canvas, RectF rect, String langTitle,
                                  boolean isSource, float density) {
        int primaryColor = isSource ? themePrimary : themeSecondary;
        int secondaryColor = isSource ? themeAccent : themePrimary;

        panelBgPaint.setColor(0xEE0A1124);
        canvas.drawRoundRect(rect, 13f * density, 13f * density, panelBgPaint);

        panelStrokePaint.setStrokeWidth(2.2f * density);
        panelStrokePaint.setShader(new LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                primaryColor, secondaryColor, Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(rect, 13f * density, 13f * density, panelStrokePaint);
        panelStrokePaint.setShader(null);

        float headerH = 24f * density;
        tempRect.set(rect.left, rect.top, rect.right, rect.top + headerH);
        panelBgPaint.setColor((primaryColor & 0x00FFFFFF) | 0x33000000);
        canvas.drawRoundRect(tempRect, 13f * density, 13f * density, panelBgPaint);

        float dotY = rect.top + headerH / 2f;
        particlePaint.setAlpha(220);
        particlePaint.setColor(0xFFFF5252);
        canvas.drawCircle(rect.left + 9f * density, dotY, 2.8f * density, particlePaint);
        particlePaint.setColor(0xFFFFD740);
        canvas.drawCircle(rect.left + 17f * density, dotY, 2.8f * density, particlePaint);
        particlePaint.setColor(0xFF69F0AE);
        canvas.drawCircle(rect.left + 25f * density, dotY, 2.8f * density, particlePaint);

        badgeTextPaint.setTextSize(10f * density);
        badgeTextPaint.setColor(Color.WHITE);
        canvas.drawText(langTitle, rect.centerX() + 9f * density, dotY + 3.5f * density, badgeTextPaint);

        float contentTop = rect.top + headerH + 9f * density;
        float contentBottom = rect.bottom - 9f * density;
        float availableH = Math.max(20f, contentBottom - contentTop);
        int lineCount = codeLineWidths.length;
        float lineStep = availableH / lineCount;
        float maxLineW = rect.width() - 20f * density;

        codeLinePaint.setStrokeWidth(3.4f * density);
        int[] palette = isSource ? srcLineColors : dstLineColors;

        for (int i = 0; i < lineCount; i++) {
            float ly = contentTop + i * lineStep + lineStep * 0.4f;
            float indent = ((i == 1 || i == 2 || i == 4 || i == 5 || i == 6) ? 9f : 0f) * density;
            float lineW = Math.max(10f * density, (maxLineW - indent) * codeLineWidths[i]);

            if (!isSource) {
                float threshold = (i / (float) lineCount) * 92f;
                if (progress < threshold) {
                    codeLinePaint.setColor(0x1FFFFFFF);
                    canvas.drawLine(rect.left + 10f * density + indent, ly,
                            rect.left + 10f * density + indent + lineW * 0.5f, ly, codeLinePaint);
                    continue;
                }
            }

            if (activeEngineType == ConverterAnimationManager.ENGINE_MATRIX_RAIN) {
                codeLinePaint.setColor(i % 2 == 0 ? themePrimary : themeAccent);
            } else {
                codeLinePaint.setColor(palette[i % palette.length]);
            }
            codeLinePaint.setAlpha(isSource ? 210 : 245);
            canvas.drawLine(
                    rect.left + 10f * density + indent,
                    ly,
                    rect.left + 10f * density + indent + lineW,
                    ly,
                    codeLinePaint
            );
        }

        float scanRatio = isSource ? animPhase : Math.min(1f, progress / 100f);
        float scanY = contentTop + scanRatio * availableH;
        laserPaint.setStrokeWidth(2.2f * density);
        laserPaint.setShader(new LinearGradient(
                rect.left, scanY, rect.right, scanY,
                new int[]{0x00FFFFFF, primaryColor, 0xFFFFFFFF, primaryColor, 0x00FFFFFF},
                new float[]{0f, 0.25f, 0.5f, 0.75f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawLine(rect.left + 4f * density, scanY, rect.right - 4f * density, scanY, laserPaint);
        laserPaint.setShader(null);

        badgeTextPaint.setTextSize(8f * density);
        badgeTextPaint.setColor(primaryColor);
        String tag = isSource ? "SCANNING" : (progress >= 100 ? "READY ✓" : "SYNTHESIZING");
        canvas.drawText(tag, rect.centerX(), rect.bottom + 13f * density, badgeTextPaint);
    }

    private void drawQuantumReactorCore(Canvas canvas, float cx, float cy, float coreRadius, float density) {
        float outerR = coreRadius * 1.18f;
        coreOuterRect.set(cx - outerR, cy - outerR, cx + outerR, cy + outerR);
        ringPaint.setStrokeWidth(2.5f * density);
        ringPaint.setColor((themePrimary & 0x00FFFFFF) | 0x44000000);
        canvas.drawOval(coreOuterRect, ringPaint);

        arcPaint.setStrokeWidth(4f * density);
        float rot1 = animPhase * 360f;
        for (int i = 0; i < 4; i++) {
            arcPaint.setColor(i % 2 == 0 ? themePrimary : themeSecondary);
            canvas.drawArc(coreOuterRect, rot1 + i * 90f, 38f, false, arcPaint);
        }

        float midR = coreRadius * 0.96f;
        coreMidRect.set(cx - midR, cy - midR, cx + midR, cy + midR);
        ringPaint.setStrokeWidth(2f * density);
        ringPaint.setColor((themeSecondary & 0x00FFFFFF) | 0x33000000);
        canvas.drawOval(coreMidRect, ringPaint);

        float hexR = coreRadius * 0.82f;
        float rot2 = -animPhase * 360f;
        hexPath.reset();
        for (int i = 0; i < 6; i++) {
            double rad = Math.toRadians(rot2 + i * 60.0);
            float hx = cx + (float) Math.cos(rad) * hexR;
            float hy = cy + (float) Math.sin(rad) * hexR;
            if (i == 0) hexPath.moveTo(hx, hy);
            else hexPath.lineTo(hx, hy);
        }
        hexPath.close();
        ringPaint.setStrokeWidth(1.8f * density);
        ringPaint.setColor((themePrimary & 0x00FFFFFF) | 0x66000000);
        canvas.drawPath(hexPath, ringPaint);

        drawCoreProgressReadout(canvas, cx, cy, coreRadius * 0.72f, "CORE ENGINE", density);
    }

    private void drawCompilerPipelineCard(Canvas canvas, int w, int h, float cx, float density) {
        float cardMarginX = Math.max(14f * density, w * 0.045f);
        float cardTop = h * 0.68f;
        float cardBottom = Math.min(h - 10f * density, cardTop + 144f * density);
        pipelineCardRect.set(cardMarginX, cardTop, w - cardMarginX, cardBottom);

        panelBgPaint.setColor(0xE80A1126);
        canvas.drawRoundRect(pipelineCardRect, 15f * density, 15f * density, panelBgPaint);

        panelStrokePaint.setStrokeWidth(1.8f * density);
        panelStrokePaint.setShader(new LinearGradient(
                pipelineCardRect.left, pipelineCardRect.top,
                pipelineCardRect.right, pipelineCardRect.bottom,
                (themePrimary & 0x00FFFFFF) | 0xAA000000,
                (themeSecondary & 0x00FFFFFF) | 0xAA000000,
                Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(pipelineCardRect, 15f * density, 15f * density, panelStrokePaint);
        panelStrokePaint.setShader(null);

        textPaint.setTextSize(13.5f * density);
        textPaint.setColor(progress >= 100 ? themeAccent : themePrimary);
        canvas.drawText(currentStepText, cx, pipelineCardRect.top + 24f * density, textPaint);

        int stepCount = STEP_SHORT_LABELS.length;
        float nodeStartX = pipelineCardRect.left + 24f * density;
        float nodeEndX = pipelineCardRect.right - 24f * density;
        float stepSpan = (nodeEndX - nodeStartX) / (stepCount - 1);
        float nodeY = pipelineCardRect.top + 54f * density;

        stepNodePaint.setStyle(Paint.Style.STROKE);
        stepNodePaint.setStrokeWidth(2.2f * density);
        stepNodePaint.setColor(0x33FFFFFF);
        canvas.drawLine(nodeStartX, nodeY, nodeEndX, nodeY, stepNodePaint);

        float activeEndX = nodeStartX + stepSpan * currentStepIndex;
        stepNodePaint.setColor(themePrimary);
        canvas.drawLine(nodeStartX, nodeY, activeEndX, nodeY, stepNodePaint);

        badgeTextPaint.setTextSize(7.8f * density);
        for (int i = 0; i < stepCount; i++) {
            float nx = nodeStartX + i * stepSpan;
            boolean completed = i < currentStepIndex || progress >= 100;
            boolean active = (i == currentStepIndex) && progress < 100;

            if (active) {
                stepNodePaint.setStyle(Paint.Style.FILL);
                stepNodePaint.setColor((themeSecondary & 0x00FFFFFF) | 0x44000000);
                canvas.drawCircle(nx, nodeY, 10.5f * density, stepNodePaint);
            }

            stepNodePaint.setStyle(Paint.Style.FILL);
            if (completed) {
                stepNodePaint.setColor(themeAccent);
            } else if (active) {
                stepNodePaint.setColor(themeSecondary);
            } else {
                stepNodePaint.setColor(0xFF1E2949);
            }
            canvas.drawCircle(nx, nodeY, 6f * density, stepNodePaint);

            badgeTextPaint.setColor(completed ? themeAccent : (active ? 0xFFFFFFFF : 0x77FFFFFF));
            canvas.drawText(STEP_SHORT_LABELS[i], nx, nodeY + 17.5f * density, badgeTextPaint);
        }

        float barMargin = 20f * density;
        float barTop = pipelineCardRect.bottom - 31f * density;
        float barBottom = barTop + 8.5f * density;
        progressTrackRect.set(
                pipelineCardRect.left + barMargin,
                barTop,
                pipelineCardRect.right - barMargin,
                barBottom
        );
        panelBgPaint.setColor(0xFF18223F);
        canvas.drawRoundRect(progressTrackRect, 6f * density, 6f * density, panelBgPaint);

        float fillW = progressTrackRect.width() * (progress / 100f);
        if (fillW > 2f) {
            progressFillRect.set(
                    progressTrackRect.left,
                    barTop,
                    progressTrackRect.left + fillW,
                    barBottom
            );
            glowPaint.setShader(new LinearGradient(
                    progressFillRect.left, barTop,
                    progressFillRect.right, barBottom,
                    new int[]{themePrimary, themeSecondary, themeAccent},
                    null,
                    Shader.TileMode.CLAMP
            ));
            canvas.drawRoundRect(progressFillRect, 6f * density, 6f * density, glowPaint);

            particlePaint.setColor(Color.WHITE);
            particlePaint.setAlpha(240);
            canvas.drawCircle(progressFillRect.right, (barTop + barBottom) * 0.5f, 5f * density, particlePaint);
        }

        subTextPaint.setTextSize(8.2f * density);
        subTextPaint.setColor(0xAAFFFFFF);
        String telemetry = "STYLE: " + activeStyleTitle.toUpperCase() + "  •  STEP " + (currentStepIndex + 1) + "/6";
        canvas.drawText(telemetry, cx, pipelineCardRect.bottom - 9f * density, subTextPaint);
    }
}
