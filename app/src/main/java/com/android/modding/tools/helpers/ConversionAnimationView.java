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
 * Holographic Quantum AST Code Conversion Animation View.
 * Renders dual live-scanning code terminals, curved bezier token streams,
 * a multi-ring counter-rotating quantum reactor core, particle bursts,
 * and a 6-stage visual compiler pipeline indicator.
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

    private final RectF coreOuterRect = new RectF();
    private final RectF coreMidRect = new RectF();
    private final RectF coreInnerRect = new RectF();
    private final RectF leftTerminalRect = new RectF();
    private final RectF rightTerminalRect = new RectF();
    private final RectF pipelineCardRect = new RectF();
    private final RectF progressTrackRect = new RectF();
    private final RectF progressFillRect = new RectF();

    private final Path streamPathLeft = new Path();
    private final Path streamPathRight = new Path();
    private final Path hexPath = new Path();
    private final PathMeasure pathMeasure = new PathMeasure();
    private final float[] posTanPos = new float[2];
    private final float[] posTanTan = new float[2];

    private ValueAnimator loopAnimator;
    private float animPhase = 0f;
    private int progress = 0;
    private int currentStepIndex = 0;
    private String currentStepText = "Analyzing Source Code...";
    private String sourceLang = "JAVA";
    private String targetLang = "KOTLIN";

    private static final String[] STEP_SHORT_LABELS = {
            "LEXER", "AST", "SYNTAX", "ANDROID", "VERIFY", "DONE"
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
    }

    private final List<StreamOrb> streamOrbs = new ArrayList<>();
    private final List<SparkParticle> sparks = new ArrayList<>();
    private final Random random = new Random(42);

    // Simulated syntax-highlighted code line widths & colors inside the terminals
    private final float[] codeLineWidths = {0.75f, 0.52f, 0.88f, 0.64f, 0.92f, 0.45f, 0.80f, 0.68f, 0.58f};
    private final int[] javaLineColors = {
            0xFF00E5FF, 0xFFFF80AB, 0xFFB388FF, 0xFF69F0AE, 0xFF00E5FF,
            0xFFFFD54F, 0xFF82B1FF, 0xFFFF80AB, 0xFF00E5FF
    };
    private final int[] kotlinLineColors = {
            0xFFFF2A85, 0xFF00E5FF, 0xFF69F0AE, 0xFFB388FF, 0xFFFFD54F,
            0xFF00E5FF, 0xFFFF2A85, 0xFF69F0AE, 0xFFB388FF
    };

    private static final String[] JAVA_TOKENS = {
            "@Override", "public", "class", "void", "final", "Intent", "Bundle", "List<T>", "return"
    };
    private static final String[] KOTLIN_TOKENS = {
            "override", "fun", "val", "data class", "?.let", "->", "companion", "by lazy", "when"
    };

    public ConversionAnimationView(Context context) {
        super(context);
        init();
    }

    public ConversionAnimationView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ConversionAnimationView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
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
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        subTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        subTextPaint.setColor(0xFF00E5FF);
        subTextPaint.setTextAlign(Paint.Align.CENTER);
        subTextPaint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));

        badgeTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        badgeTextPaint.setColor(Color.WHITE);
        badgeTextPaint.setTextAlign(Paint.Align.CENTER);
        badgeTextPaint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));

        percentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        percentPaint.setColor(Color.WHITE);
        percentPaint.setTextAlign(Paint.Align.CENTER);
        percentPaint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));

        particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        particlePaint.setStyle(Paint.Style.FILL);

        stepNodePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        seedParticles();
    }

    private void seedParticles() {
        streamOrbs.clear();
        String[] srcTokens = "JAVA".equals(sourceLang) ? JAVA_TOKENS : KOTLIN_TOKENS;
        String[] dstTokens = "KOTLIN".equals(targetLang) ? KOTLIN_TOKENS : JAVA_TOKENS;
        for (int i = 0; i < 12; i++) {
            StreamOrb orb = new StreamOrb();
            orb.t = (i / 12f);
            orb.speed = 0.014f + random.nextFloat() * 0.010f;
            orb.lane = (i % 3) - 1;
            orb.leftToCenter = (i % 2 == 0);
            orb.token = orb.leftToCenter
                    ? srcTokens[i % srcTokens.length]
                    : dstTokens[i % dstTokens.length];
            orb.color = orb.leftToCenter ? 0xFF00E5FF : 0xFFFF2A85;
            orb.size = 5f + (i % 3) * 1.5f;
            streamOrbs.add(orb);
        }

        sparks.clear();
        for (int i = 0; i < 28; i++) {
            SparkParticle sp = new SparkParticle();
            resetSpark(sp, 500, 400);
            sparks.add(sp);
        }
    }

    private void resetSpark(SparkParticle sp, float cx, float cy) {
        double angle = random.nextDouble() * Math.PI * 2.0;
        float speed = 1.2f + random.nextFloat() * 3.8f;
        sp.x = cx + (random.nextFloat() - 0.5f) * 30f;
        sp.y = cy + (random.nextFloat() - 0.5f) * 30f;
        sp.vx = (float) Math.cos(angle) * speed;
        sp.vy = (float) Math.sin(angle) * speed;
        sp.alpha = 0.45f + random.nextFloat() * 0.55f;
        sp.radius = 2.2f + random.nextFloat() * 3.5f;
        int pick = random.nextInt(3);
        sp.color = pick == 0 ? 0xFF00E5FF : (pick == 1 ? 0xFFFF2A85 : 0xFF69F0AE);
    }

    public void setConversionDirection(boolean isJavaToKotlin) {
        if (isJavaToKotlin) {
            sourceLang = "JAVA";
            targetLang = "KOTLIN";
        } else {
            sourceLang = "KOTLIN";
            targetLang = "JAVA";
        }
        seedParticles();
        invalidate();
    }

    public void setLanguages(String srcLang, String dstLang) {
        this.sourceLang = srcLang != null ? srcLang.toUpperCase() : "JAVA";
        this.targetLang = dstLang != null ? dstLang.toUpperCase() : "KOTLIN";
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
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;
        float cx = w / 2f;
        float cy = h * 0.43f;
        for (SparkParticle sp : sparks) {
            sp.x += sp.vx;
            sp.y += sp.vy;
            sp.alpha -= 0.018f;
            if (sp.alpha <= 0.05f) {
                resetSpark(sp, cx, cy);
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
        float cy = h * 0.42f;

        // 1. Deep Cyberpunk Background with Radial Core Aura
        bgPaint.setShader(new LinearGradient(
                0, 0, 0, h,
                new int[]{0xFF050814, 0xFF0A1026, 0xFF060916},
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRect(0, 0, w, h, bgPaint);

        // Animated cyber grid lines
        gridPaint.setColor(0x1600E5FF);
        float gridSpacing = 34f * density;
        float gridShift = (animPhase * gridSpacing);
        for (float x = -gridSpacing + gridShift; x < w + gridSpacing; x += gridSpacing) {
            canvas.drawLine(x, 0, x, h, gridPaint);
        }
        for (float y = -gridSpacing + gridShift; y < h + gridSpacing; y += gridSpacing) {
            canvas.drawLine(0, y, w, y, gridPaint);
        }

        // Dual ambient neon aura around reactor core
        float pulseScale = 1f + 0.10f * (float) Math.sin(animPhase * Math.PI * 2);
        float auraRadius = Math.min(w, h) * 0.42f * pulseScale;
        glowPaint.setShader(new RadialGradient(
                cx, cy, Math.max(1f, auraRadius),
                new int[]{0x4400E5FF, 0x26FF2A85, 0x00050814},
                new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(cx, cy, auraRadius, glowPaint);

        // 2. Top Header Banner ("QUANTUM AST COMPILER ENGINE")
        subTextPaint.setTextSize(11.5f * density);
        subTextPaint.setColor(0xFF00E5FF);
        subTextPaint.setLetterSpacing(0.16f);
        canvas.drawText("⚡ QUANTUM AST COMPILER ENGINE ⚡", cx, h * 0.08f, subTextPaint);
        subTextPaint.setLetterSpacing(0f);

        textPaint.setTextSize(15f * density);
        textPaint.setColor(0xCCFFFFFF);
        canvas.drawText(sourceLang + "  ━━━▶  " + targetLang, cx, h * 0.125f, textPaint);

        // 3. Layout Coordinates for Left/Right Holographic Code Terminals & Central Core
        float terminalWidth = Math.min(w * 0.27f, 118f * density);
        float terminalHeight = Math.min(h * 0.30f, 168f * density);
        float marginX = Math.max(12f * density, w * 0.035f);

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

        float coreRadius = Math.min(w * 0.165f, 68f * density);

        // 4. Curved Bezier Energy Streams & Flowing Syntax Tokens
        drawBezierStreamsAndTokens(canvas, leftTerminalRect.right, rightTerminalRect.left, cx, cy, coreRadius, density);

        // 5. Left Source Code Terminal (with live laser scanner)
        drawCodeTerminal(canvas, leftTerminalRect, sourceLang, true, density);

        // 6. Right Target Code Terminal (materializing lines with progress)
        drawCodeTerminal(canvas, rightTerminalRect, targetLang, false, density);

        // 7. Sparks around the Central Reactor Core
        for (SparkParticle sp : sparks) {
            particlePaint.setColor(sp.color);
            particlePaint.setAlpha((int) (sp.alpha * 255));
            canvas.drawCircle(sp.x, sp.y, sp.radius, particlePaint);
        }

        // 8. Central Multi-Ring Counter-Rotating Quantum Reactor Core
        drawQuantumReactorCore(canvas, cx, cy, coreRadius, density);

        // 9. Bottom 6-Stage Compiler Pipeline HUD Card
        drawCompilerPipelineCard(canvas, w, h, cx, density);
    }

    private void drawBezierStreamsAndTokens(Canvas canvas, float leftEdge, float rightEdge,
                                            float cx, float cy, float coreRadius, float density) {
        float coreLeft = cx - coreRadius * 0.92f;
        float coreRight = cx + coreRadius * 0.92f;

        // Draw 3 curved lanes on each side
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
            streamPaint.setColor(0x3800E5FF);
            canvas.drawPath(streamPathLeft, streamPaint);

            streamPathRight.reset();
            streamPathRight.moveTo(coreRight, cy + yOffset * 0.35f);
            streamPathRight.cubicTo(
                    (coreRight + rightEdge) * 0.5f, cy - ctrlYOffset * 0.4f,
                    (coreRight + rightEdge) * 0.5f, cy + ctrlYOffset,
                    rightEdge, cy + yOffset
            );
            streamPaint.setColor(0x38FF2A85);
            canvas.drawPath(streamPathRight, streamPaint);
        }

        // Draw moving token orbs along the Bezier paths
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

                // Outer glow halo
                particlePaint.setColor(orb.color);
                particlePaint.setAlpha(70);
                canvas.drawCircle(px, py, orb.size * 2.1f, particlePaint);

                // Core orb
                particlePaint.setAlpha(245);
                canvas.drawCircle(px, py, orb.size, particlePaint);

                // Floating syntax token label above selected orbs
                if (orb.lane != 0) {
                    badgeTextPaint.setColor(orb.color);
                    badgeTextPaint.setAlpha(210);
                    canvas.drawText(orb.token, px, py - 7f * density, badgeTextPaint);
                }
            }
        }
    }

    private void drawCodeTerminal(Canvas canvas, RectF rect, String langTitle,
                                  boolean isSource, float density) {
        int primaryColor = "JAVA".equals(langTitle) ? 0xFF00E5FF : 0xFFFF2A85;
        int secondaryColor = "JAVA".equals(langTitle) ? 0xFF0077FF : 0xFF9C27B0;

        // Outer neon glow
        panelBgPaint.setColor(0xEE0C1329);
        canvas.drawRoundRect(rect, 14f * density, 14f * density, panelBgPaint);

        panelStrokePaint.setStrokeWidth(2.2f * density);
        panelStrokePaint.setShader(new LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                primaryColor, secondaryColor, Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(rect, 14f * density, 14f * density, panelStrokePaint);
        panelStrokePaint.setShader(null);

        // Header bar inside terminal
        float headerH = 26f * density;
        RectF headerRect = new RectF(rect.left, rect.top, rect.right, rect.top + headerH);
        panelBgPaint.setColor(0x3300E5FF);
        if (!"JAVA".equals(langTitle)) {
            panelBgPaint.setColor(0x33FF2A85);
        }
        canvas.drawRoundRect(headerRect, 14f * density, 14f * density, panelBgPaint);

        // Window control dots
        float dotY = rect.top + headerH / 2f;
        particlePaint.setAlpha(220);
        particlePaint.setColor(0xFFFF5252);
        canvas.drawCircle(rect.left + 10f * density, dotY, 3f * density, particlePaint);
        particlePaint.setColor(0xFFFFD740);
        canvas.drawCircle(rect.left + 19f * density, dotY, 3f * density, particlePaint);
        particlePaint.setColor(0xFF69F0AE);
        canvas.drawCircle(rect.left + 28f * density, dotY, 3f * density, particlePaint);

        // Language Title in Header
        badgeTextPaint.setTextSize(10.5f * density);
        badgeTextPaint.setColor(Color.WHITE);
        canvas.drawText(langTitle, rect.centerX() + 10f * density, dotY + 3.5f * density, badgeTextPaint);

        // Draw simulated code lines inside terminal
        float contentTop = rect.top + headerH + 10f * density;
        float contentBottom = rect.bottom - 10f * density;
        float availableH = Math.max(20f, contentBottom - contentTop);
        int lineCount = codeLineWidths.length;
        float lineStep = availableH / lineCount;
        float maxLineW = rect.width() - 22f * density;

        codeLinePaint.setStrokeWidth(3.6f * density);
        int[] palette = "JAVA".equals(langTitle) ? javaLineColors : kotlinLineColors;

        for (int i = 0; i < lineCount; i++) {
            float ly = contentTop + i * lineStep + lineStep * 0.4f;
            float indent = ((i == 1 || i == 2 || i == 4 || i == 5 || i == 6) ? 10f : 0f) * density;
            float lineW = Math.max(12f * density, (maxLineW - indent) * codeLineWidths[i]);

            if (!isSource) {
                // Target terminal lines materialize progressively as conversion advances
                float threshold = (i / (float) lineCount) * 92f;
                if (progress < threshold) {
                    codeLinePaint.setColor(0x1FFFFFFF);
                    canvas.drawLine(rect.left + 11f * density + indent, ly,
                            rect.left + 11f * density + indent + lineW * 0.5f, ly, codeLinePaint);
                    continue;
                }
            }

            codeLinePaint.setColor(palette[i % palette.length]);
            codeLinePaint.setAlpha(isSource ? 210 : 245);
            canvas.drawLine(
                    rect.left + 11f * density + indent,
                    ly,
                    rect.left + 11f * density + indent + lineW,
                    ly,
                    codeLinePaint
            );
        }

        // Live horizontal laser scan beam inside the terminal
        float scanRatio = isSource
                ? animPhase
                : Math.min(1f, progress / 100f);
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

        // Status tag at bottom of terminal
        badgeTextPaint.setTextSize(8.5f * density);
        badgeTextPaint.setColor(primaryColor);
        String tag = isSource ? "SCANNING AST" : (progress >= 100 ? "READY ✓" : "SYNTHESIZING");
        canvas.drawText(tag, rect.centerX(), rect.bottom + 14f * density, badgeTextPaint);
    }

    private void drawQuantumReactorCore(Canvas canvas, float cx, float cy, float coreRadius, float density) {
        // Outer segmented telemetry ring (rotates clockwise)
        float outerR = coreRadius * 1.18f;
        coreOuterRect.set(cx - outerR, cy - outerR, cx + outerR, cy + outerR);
        ringPaint.setStrokeWidth(2.5f * density);
        ringPaint.setColor(0x4400E5FF);
        canvas.drawOval(coreOuterRect, ringPaint);

        arcPaint.setStrokeWidth(4f * density);
        float rot1 = animPhase * 360f;
        for (int i = 0; i < 4; i++) {
            arcPaint.setColor(i % 2 == 0 ? 0xFF00E5FF : 0xFFFF2A85);
            canvas.drawArc(coreOuterRect, rot1 + i * 90f, 38f, false, arcPaint);
        }

        // Middle counter-rotating plasma ring
        float midR = coreRadius * 0.96f;
        coreMidRect.set(cx - midR, cy - midR, cx + midR, cy + midR);
        ringPaint.setStrokeWidth(2f * density);
        ringPaint.setColor(0x33FF2A85);
        canvas.drawOval(coreMidRect, ringPaint);

        // Rotating hexagon inside the core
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
        ringPaint.setColor(0x5500E5FF);
        canvas.drawPath(hexPath, ringPaint);

        // High-precision progress arc around coreInnerRect
        coreInnerRect.set(cx - coreRadius, cy - coreRadius, cx + coreRadius, cy + coreRadius);
        arcPaint.setStrokeWidth(7.5f * density);
        arcPaint.setShader(new LinearGradient(
                coreInnerRect.left, coreInnerRect.top,
                coreInnerRect.right, coreInnerRect.bottom,
                new int[]{0xFF00E5FF, 0xFF7C4DFF, 0xFFFF2A85, 0xFF69F0AE},
                null,
                Shader.TileMode.CLAMP
        ));
        float sweepAngle = (progress / 100f) * 360f;
        canvas.drawArc(coreInnerRect, -90f, sweepAngle, false, arcPaint);
        arcPaint.setShader(null);

        // Inner dark core shield
        panelBgPaint.setColor(0xF2080D1F);
        canvas.drawCircle(cx, cy, coreRadius * 0.72f, panelBgPaint);

        // Percentage text inside reactor core
        percentPaint.setTextSize(22f * density);
        percentPaint.setColor(progress >= 100 ? 0xFF69F0AE : Color.WHITE);
        canvas.drawText(progress + "%", cx, cy + 4f * density, percentPaint);

        subTextPaint.setTextSize(8.5f * density);
        subTextPaint.setColor(progress >= 100 ? 0xFF69F0AE : 0xFF00E5FF);
        canvas.drawText(progress >= 100 ? "VERIFIED" : "AST CORE", cx, cy + 19f * density, subTextPaint);
    }

    private void drawCompilerPipelineCard(Canvas canvas, int w, int h, float cx, float density) {
        float cardMarginX = Math.max(16f * density, w * 0.05f);
        float cardTop = h * 0.69f;
        float cardBottom = Math.min(h - 16f * density, cardTop + 148f * density);
        pipelineCardRect.set(cardMarginX, cardTop, w - cardMarginX, cardBottom);

        // Card background & glowing stroke
        panelBgPaint.setColor(0xE80B1228);
        canvas.drawRoundRect(pipelineCardRect, 16f * density, 16f * density, panelBgPaint);

        panelStrokePaint.setStrokeWidth(1.8f * density);
        panelStrokePaint.setShader(new LinearGradient(
                pipelineCardRect.left, pipelineCardRect.top,
                pipelineCardRect.right, pipelineCardRect.bottom,
                0x9900E5FF, 0x99FF2A85, Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(pipelineCardRect, 16f * density, 16f * density, panelStrokePaint);
        panelStrokePaint.setShader(null);

        // Active Step Title
        textPaint.setTextSize(14.5f * density);
        textPaint.setColor(progress >= 100 ? 0xFF69F0AE : 0xFF00E5FF);
        canvas.drawText(currentStepText, cx, pipelineCardRect.top + 28f * density, textPaint);

        // 6-Node Visual Stepper
        int stepCount = STEP_SHORT_LABELS.length;
        float nodeStartX = pipelineCardRect.left + 26f * density;
        float nodeEndX = pipelineCardRect.right - 26f * density;
        float stepSpan = (nodeEndX - nodeStartX) / (stepCount - 1);
        float nodeY = pipelineCardRect.top + 62f * density;

        // Connecting line behind nodes
        stepNodePaint.setStyle(Paint.Style.STROKE);
        stepNodePaint.setStrokeWidth(2.2f * density);
        stepNodePaint.setColor(0x33FFFFFF);
        canvas.drawLine(nodeStartX, nodeY, nodeEndX, nodeY, stepNodePaint);

        // Active filled line up to currentStepIndex
        float activeEndX = nodeStartX + stepSpan * currentStepIndex;
        stepNodePaint.setColor(0xFF00E5FF);
        canvas.drawLine(nodeStartX, nodeY, activeEndX, nodeY, stepNodePaint);

        badgeTextPaint.setTextSize(8f * density);
        for (int i = 0; i < stepCount; i++) {
            float nx = nodeStartX + i * stepSpan;
            boolean completed = i < currentStepIndex || progress >= 100;
            boolean active = (i == currentStepIndex) && progress < 100;

            if (active) {
                stepNodePaint.setStyle(Paint.Style.FILL);
                stepNodePaint.setColor(0x44FF2A85);
                canvas.drawCircle(nx, nodeY, 11f * density, stepNodePaint);
            }

            stepNodePaint.setStyle(Paint.Style.FILL);
            if (completed) {
                stepNodePaint.setColor(0xFF69F0AE);
            } else if (active) {
                stepNodePaint.setColor(0xFFFF2A85);
            } else {
                stepNodePaint.setColor(0xFF1E2949);
            }
            canvas.drawCircle(nx, nodeY, 6.5f * density, stepNodePaint);

            badgeTextPaint.setColor(completed ? 0xFF69F0AE : (active ? 0xFFFFFFFF : 0x77FFFFFF));
            canvas.drawText(STEP_SHORT_LABELS[i], nx, nodeY + 19f * density, badgeTextPaint);
        }

        // Liquid Neon Progress Bar at bottom of pipeline card
        float barMargin = 22f * density;
        float barTop = pipelineCardRect.bottom - 34f * density;
        float barBottom = barTop + 9f * density;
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
                    new int[]{0xFF00E5FF, 0xFFFF2A85, 0xFF69F0AE},
                    null,
                    Shader.TileMode.CLAMP
            ));
            canvas.drawRoundRect(progressFillRect, 6f * density, 6f * density, glowPaint);

            // Leading flare dot on progress bar
            particlePaint.setColor(Color.WHITE);
            particlePaint.setAlpha(240);
            canvas.drawCircle(progressFillRect.right, (barTop + barBottom) * 0.5f, 5.5f * density, particlePaint);
        }

        // Telemetry footer inside card
        subTextPaint.setTextSize(9f * density);
        subTextPaint.setColor(0xAAFFFFFF);
        String telemetry = "STEP " + (currentStepIndex + 1) + "/6  •  AST SYNTAX VERIFIER  •  ZERO DATA LOSS";
        canvas.drawText(telemetry, cx, pipelineCardRect.bottom - 10f * density, subTextPaint);
    }
}
