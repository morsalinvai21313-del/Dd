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
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

public class AnimatedDividerView extends View implements AnimatedDividerManager.OnDividerStyleChangeListener {

    private static final int COLOR_WHITE = 0xFFFFFFFF;

    private int previewStyle = -1; // -1 means use global style from manager
    private float animProgress = 0f;
    private ValueAnimator animator;

    private Paint primaryPaint;
    private Paint glowPaint;
    private Paint particlePaint;
    private Paint highlightPaint;
    private Path dynamicPath;
    private Path dynamicPath2;
    private final RectF tempRect = new RectF();

    private float density = 1f;
    private boolean isAttached = false;

    public AnimatedDividerView(Context context) {
        super(context);
        init();
    }

    public AnimatedDividerView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public AnimatedDividerView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        density = getResources().getDisplayMetrics().density;

        primaryPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        primaryPaint.setStyle(Paint.Style.STROKE);
        primaryPaint.setStrokeWidth(2.2f * density);
        primaryPaint.setColor(AnimatedDividerManager.DEFAULT_COLOR);
        primaryPaint.setStrokeCap(Paint.Cap.ROUND);

        glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStrokeWidth(5.5f * density);
        glowPaint.setColor(0x5500E5FF);
        glowPaint.setStrokeCap(Paint.Cap.ROUND);

        particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        particlePaint.setStyle(Paint.Style.FILL);

        highlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        highlightPaint.setStyle(Paint.Style.FILL);
        highlightPaint.setColor(COLOR_WHITE);

        dynamicPath = new Path();
        dynamicPath2 = new Path();

        setupAnimator();
    }

    public int getActiveColor() {
        return AnimatedDividerManager.getSavedColor(getContext());
    }

    public boolean isGradientMode() {
        return AnimatedDividerManager.isGradientEnabled(getContext());
    }

    private int applyAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((Math.max(0, Math.min(255, alpha)) & 0xFF) << 24);
    }

    /**
     * Generates a dynamic linear gradient based on either user-selected custom color
     * or animated flowing multi-color spectrum ("সব ধরনের কালার একদিক থেকে আরেক দিকে চলে যাবে").
     */
    private LinearGradient createMovingGradient(float x1, float y1, float x2, float y2) {
        if (isGradientMode()) {
            float shift = (animProgress * 360f) % 360f;
            int c1 = Color.HSVToColor(new float[]{(shift) % 360f, 1f, 1f});
            int c2 = Color.HSVToColor(new float[]{(shift + 60f) % 360f, 1f, 1f});
            int c3 = Color.HSVToColor(new float[]{(shift + 120f) % 360f, 1f, 1f});
            int c4 = Color.HSVToColor(new float[]{(shift + 180f) % 360f, 1f, 1f});
            int c5 = Color.HSVToColor(new float[]{(shift + 240f) % 360f, 1f, 1f});
            int c6 = Color.HSVToColor(new float[]{(shift + 300f) % 360f, 1f, 1f});

            return new LinearGradient(
                    x1, y1, x2, y2,
                    new int[]{
                            applyAlpha(c1, 0),
                            applyAlpha(c2, 190),
                            c3,
                            COLOR_WHITE,
                            c4,
                            applyAlpha(c5, 190),
                            applyAlpha(c6, 0)
                    },
                    new float[]{0f, 0.2f, 0.4f, 0.5f, 0.6f, 0.8f, 1f},
                    Shader.TileMode.CLAMP);
        } else {
            int baseCol = getActiveColor();
            return new LinearGradient(
                    x1, y1, x2, y2,
                    new int[]{
                            applyAlpha(baseCol, 0),
                            applyAlpha(baseCol, 180),
                            baseCol,
                            COLOR_WHITE,
                            baseCol,
                            applyAlpha(baseCol, 180),
                            applyAlpha(baseCol, 0)
                    },
                    new float[]{0f, 0.2f, 0.4f, 0.5f, 0.6f, 0.8f, 1f},
                    Shader.TileMode.CLAMP);
        }
    }

    private int getSpectrumColorAt(float positionFraction) {
        if (isGradientMode()) {
            float hue = ((animProgress * 360f) + (positionFraction * 360f)) % 360f;
            return Color.HSVToColor(new float[]{hue, 1f, 1f});
        } else {
            return getActiveColor();
        }
    }

    private void setupAnimator() {
        if (animator != null) {
            animator.cancel();
        }
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(1800);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setRepeatMode(ValueAnimator.RESTART);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(animation -> {
            animProgress = (float) animation.getAnimatedValue();
            invalidate();
        });
    }

    public void setPreviewStyle(int style) {
        this.previewStyle = style;
        adjustAnimatorDurationForStyle(getActiveStyle());
        invalidate();
    }

    public int getActiveStyle() {
        if (previewStyle >= 0 && previewStyle < AnimatedDividerManager.TOTAL_STYLES) {
            return previewStyle;
        }
        return AnimatedDividerManager.getSavedStyle(getContext());
    }

    private void adjustAnimatorDurationForStyle(int style) {
        if (animator == null) return;
        long duration = 1800;
        switch (style) {
            case AnimatedDividerManager.STYLE_LIGHT_SWEEP_LTR:
                duration = 1800;
                break;
            case AnimatedDividerManager.STYLE_DUAL_INWARD_BEAMS:
                duration = 1900;
                break;
            case AnimatedDividerManager.STYLE_CENTER_GLOW:
                duration = 1600;
                break;
            case AnimatedDividerManager.STYLE_PLASMA_COMET:
                duration = 2000;
                break;
            case AnimatedDividerManager.STYLE_CYBER_GLITCH_SCAN:
                duration = 1500;
                break;
            case AnimatedDividerManager.STYLE_QUANTUM_RIPPLE:
                duration = 1700;
                break;
            case AnimatedDividerManager.STYLE_ELECTRIC_TESLA_ARC:
                duration = 1300;
                break;
            case AnimatedDividerManager.STYLE_COSMIC_HELIX_DNA:
                duration = 2000;
                break;
            case AnimatedDividerManager.STYLE_PHOENIX_FIRE_WINGS:
                duration = 1800;
                break;
            case AnimatedDividerManager.STYLE_DUAL_PING_PONG:
                duration = 2100;
                break;
            case AnimatedDividerManager.STYLE_SUPERNOVA_LASER:
                duration = 1800;
                break;
            case AnimatedDividerManager.STYLE_PRISMATIC_DIAMOND:
                duration = 1900;
                break;
            case AnimatedDividerManager.STYLE_OVERDRIVE_LIGHTNING:
            default:
                duration = 1700;
                break;
        }
        int spdMs = AnimatedDividerManager.getSavedSpeed(getContext());
        if (spdMs > 100) {
            duration = Math.max(350L, (long) (duration * (spdMs / 1500f)));
        }
        if (animator.getDuration() != duration) {
            animator.setDuration(duration);
        }
    }

    public void refreshSpeed() {
        adjustAnimatorDurationForStyle(getActiveStyle());
        updateAnimationState();
        invalidate();
    }

    @Override
    public void onDividerStyleChanged(int newStyle) {
        adjustAnimatorDurationForStyle(getActiveStyle());
        updateAnimationState();
        postInvalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        isAttached = true;
        AnimatedDividerManager.registerListener(this);
        adjustAnimatorDurationForStyle(getActiveStyle());
        updateAnimationState();
        post(this::updateAnimationState);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        isAttached = false;
        AnimatedDividerManager.unregisterListener(this);
        stopAnimation();
    }

    @Override
    protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        updateAnimationState();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        updateAnimationState();
    }

    private void updateAnimationState() {
        boolean masterEnabled = (previewStyle != -1) || AnimatedDividerManager.isEnabled(getContext());
        if (isAttached && masterEnabled && getVisibility() == VISIBLE && getWindowVisibility() == VISIBLE) {
            startAnimation();
        } else {
            stopAnimation();
        }
    }

    private void startAnimation() {
        if (animator != null && !animator.isRunning()) {
            animator.start();
        }
    }

    private void stopAnimation() {
        if (animator != null && animator.isRunning()) {
            animator.cancel();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        // If animation is disabled and not in preview, draw nothing (no dotted line, no artifact!)
        if (previewStyle == -1 && !AnimatedDividerManager.isEnabled(getContext())) {
            return;
        }

        float centerY = h / 2f;
        int style = getActiveStyle();

        // Note: We do NOT draw any base rail or dot-dot lines under the buttons,
        // fulfilling the user request completely!
        switch (style) {
            case AnimatedDividerManager.STYLE_LIGHT_SWEEP_LTR:
                drawLightSweep(canvas, w, centerY);
                break;
            case AnimatedDividerManager.STYLE_DUAL_INWARD_BEAMS:
                drawDualInwardBeams(canvas, w, centerY);
                break;
            case AnimatedDividerManager.STYLE_CENTER_GLOW:
                drawCenterGlow(canvas, w, centerY);
                break;
            case AnimatedDividerManager.STYLE_PLASMA_COMET:
                drawPlasmaComet(canvas, w, centerY);
                break;
            case AnimatedDividerManager.STYLE_CYBER_GLITCH_SCAN:
                drawCyberGlitchScan(canvas, w, centerY);
                break;
            case AnimatedDividerManager.STYLE_QUANTUM_RIPPLE:
                drawQuantumRipple(canvas, w, centerY);
                break;
            case AnimatedDividerManager.STYLE_ELECTRIC_TESLA_ARC:
                drawElectricTeslaArc(canvas, w, centerY);
                break;
            case AnimatedDividerManager.STYLE_COSMIC_HELIX_DNA:
                drawCosmicHelixDNA(canvas, w, centerY);
                break;
            case AnimatedDividerManager.STYLE_PHOENIX_FIRE_WINGS:
                drawPhoenixFireWings(canvas, w, centerY);
                break;
            case AnimatedDividerManager.STYLE_DUAL_PING_PONG:
                drawDualPingPong(canvas, w, centerY);
                break;
            case AnimatedDividerManager.STYLE_SUPERNOVA_LASER:
                drawSupernovaLaser(canvas, w, centerY);
                break;
            case AnimatedDividerManager.STYLE_PRISMATIC_DIAMOND:
                drawPrismaticDiamondCrystal(canvas, w, centerY);
                break;
            case AnimatedDividerManager.STYLE_OVERDRIVE_LIGHTNING:
            default:
                drawOverdriveLightningStorm(canvas, w, centerY);
                break;
        }
    }

    /** 1. Light Sweep (Left → Right) */
    private void drawLightSweep(Canvas canvas, int width, float centerY) {
        float beamLength = Math.max(width * 0.38f, 110f * density);
        float totalDist = width + beamLength * 2f;
        float cx = totalDist * animProgress - beamLength;

        float left = Math.max(0, cx - beamLength / 2f);
        float right = Math.min(width, cx + beamLength / 2f);

        if (right > left) {
            LinearGradient gradient = createMovingGradient(
                    cx - beamLength / 2f, centerY,
                    cx + beamLength / 2f, centerY);

            glowPaint.setShader(gradient);
            glowPaint.setStrokeWidth(5.5f * density);
            canvas.drawLine(left, centerY, right, centerY, glowPaint);

            primaryPaint.setShader(gradient);
            primaryPaint.setStrokeWidth(2.4f * density);
            canvas.drawLine(left, centerY, right, centerY, primaryPaint);

            glowPaint.setShader(null);
            primaryPaint.setShader(null);

            if (cx >= 0 && cx <= width) {
                int col = getSpectrumColorAt(cx / (float) width);
                particlePaint.setColor(applyAlpha(col, 160));
                canvas.drawCircle(cx, centerY, 4.5f * density, particlePaint);
                highlightPaint.setColor(COLOR_WHITE);
                canvas.drawCircle(cx, centerY, 2.2f * density, highlightPaint);
            }
        }
    }

    /** 2. Dual Inward Beams (Colliding Flare) */
    private void drawDualInwardBeams(Canvas canvas, int width, float centerY) {
        float midX = width / 2f;
        float p = animProgress;
        float beamLength = width * 0.25f;

        float t = Math.min(p / 0.7f, 1f);
        float leftHead = midX * t;
        float rightHead = width - midX * t;

        int colLeft = getSpectrumColorAt(leftHead / (float) width);
        int colRight = getSpectrumColorAt(rightHead / (float) width);

        LinearGradient gradLeft = new LinearGradient(
                leftHead - beamLength, centerY, leftHead, centerY,
                new int[]{applyAlpha(colLeft, 0), applyAlpha(colLeft, 190), COLOR_WHITE},
                new float[]{0f, 0.65f, 1f}, Shader.TileMode.CLAMP);
        primaryPaint.setShader(gradLeft);
        primaryPaint.setStrokeWidth(2.5f * density);
        canvas.drawLine(Math.max(0, leftHead - beamLength), centerY, leftHead, centerY, primaryPaint);

        LinearGradient gradRight = new LinearGradient(
                rightHead, centerY, rightHead + beamLength, centerY,
                new int[]{COLOR_WHITE, applyAlpha(colRight, 190), applyAlpha(colRight, 0)},
                new float[]{0f, 0.35f, 1f}, Shader.TileMode.CLAMP);
        primaryPaint.setShader(gradRight);
        canvas.drawLine(rightHead, centerY, Math.min(width, rightHead + beamLength), centerY, primaryPaint);
        primaryPaint.setShader(null);

        if (p >= 0.65f) {
            float flareProgress = (p - 0.65f) / 0.35f;
            float radius = (6f + 24f * flareProgress) * density;
            int alpha = (int) (255 * (1f - flareProgress));
            if (alpha > 0) {
                int flareCol = getSpectrumColorAt(0.5f);
                RadialGradient flare = new RadialGradient(
                        midX, centerY, radius,
                        new int[]{Color.argb(alpha, 255, 255, 255), applyAlpha(flareCol, alpha / 2), applyAlpha(flareCol, 0)},
                        new float[]{0f, 0.4f, 1f}, Shader.TileMode.CLAMP);
                particlePaint.setShader(flare);
                canvas.drawCircle(midX, centerY, radius, particlePaint);
                particlePaint.setShader(null);
            }
        }
    }

    /** 3. Center Glow (Core Pulse) */
    private void drawCenterGlow(Canvas canvas, int width, float centerY) {
        float midX = width / 2f;
        float p = animProgress;
        float spread = (midX + 40f * density) * p;
        int alpha = (int) (255 * (1f - p * 0.85f));

        int col = getSpectrumColorAt(0.5f);
        LinearGradient grad = new LinearGradient(
                midX - spread, centerY, midX + spread, centerY,
                new int[]{applyAlpha(col, 0), applyAlpha(col, alpha), Color.argb(alpha, 255, 255, 255), applyAlpha(col, alpha), applyAlpha(col, 0)},
                new float[]{0f, 0.38f, 0.5f, 0.62f, 1f},
                Shader.TileMode.CLAMP);

        glowPaint.setShader(grad);
        glowPaint.setStrokeWidth(5.5f * density);
        canvas.drawLine(Math.max(0, midX - spread), centerY, Math.min(width, midX + spread), centerY, glowPaint);

        primaryPaint.setShader(grad);
        primaryPaint.setStrokeWidth(2.5f * density);
        canvas.drawLine(Math.max(0, midX - spread), centerY, Math.min(width, midX + spread), centerY, primaryPaint);

        glowPaint.setShader(null);
        primaryPaint.setShader(null);
    }

    /** 4. Plasma Comet (Sparkling Tail - Clean continuous flow, no dots) */
    private void drawPlasmaComet(Canvas canvas, int width, float centerY) {
        float trailLen = width * 0.48f;
        float headX = (width + trailLen * 1.5f) * animProgress - trailLen * 0.5f;

        int col = getSpectrumColorAt(Math.max(0f, Math.min(1f, headX / (float) width)));

        // Long tapering gradient trail
        LinearGradient cometGrad = new LinearGradient(
                headX - trailLen, centerY, headX, centerY,
                new int[]{applyAlpha(col, 0), applyAlpha(col, 60), applyAlpha(col, 220), COLOR_WHITE},
                new float[]{0f, 0.4f, 0.85f, 1f}, Shader.TileMode.CLAMP);

        glowPaint.setShader(cometGrad);
        glowPaint.setStrokeWidth(5.5f * density);
        canvas.drawLine(Math.max(0, headX - trailLen), centerY, Math.min(width, headX), centerY, glowPaint);

        primaryPaint.setShader(cometGrad);
        primaryPaint.setStrokeWidth(2.6f * density);
        canvas.drawLine(Math.max(0, headX - trailLen), centerY, Math.min(width, headX), centerY, primaryPaint);
        glowPaint.setShader(null);
        primaryPaint.setShader(null);

        // Brilliant comet nucleus with soft halo
        if (headX >= 0 && headX <= width) {
            particlePaint.setColor(applyAlpha(col, 170));
            canvas.drawCircle(headX, centerY, 5.5f * density, particlePaint);
            highlightPaint.setColor(COLOR_WHITE);
            canvas.drawCircle(headX, centerY, 3f * density, highlightPaint);
        }
    }

    /** 5. Cyber Glitch Scanner */
    private void drawCyberGlitchScan(Canvas canvas, int width, float centerY) {
        float p = animProgress;
        float jitter = ((int)(p * 28)) % 2 == 0 ? 0f : (density * 1.2f);
        float barLen = width * 0.20f;
        float cx = width * p;

        float left = Math.max(0, cx - barLen / 2f);
        float right = Math.min(width, cx + barLen / 2f);

        LinearGradient scanGrad = createMovingGradient(left, centerY, right, centerY);

        glowPaint.setShader(scanGrad);
        glowPaint.setStrokeWidth(5.5f * density);
        canvas.drawLine(left, centerY + jitter, right, centerY + jitter, glowPaint);

        primaryPaint.setShader(scanGrad);
        primaryPaint.setStrokeWidth(2.6f * density);
        canvas.drawLine(left, centerY, right, centerY, primaryPaint);
        glowPaint.setShader(null);
        primaryPaint.setShader(null);

        // Secondary digital glitch echo
        if (p > 0.2f && p < 0.8f) {
            float echoX = cx - width * 0.14f;
            if (echoX >= 0 && echoX <= width) {
                int col = getSpectrumColorAt(echoX / (float) width);
                primaryPaint.setColor(applyAlpha(col, 130));
                primaryPaint.setStrokeWidth(1.8f * density);
                canvas.drawLine(Math.max(0, echoX - 12f * density), centerY - 1.2f * density,
                        Math.min(width, echoX + 12f * density), centerY - 1.2f * density, primaryPaint);
            }
        }
    }

    /** 6. Quantum Ripple (Drop Shockwave) */
    private void drawQuantumRipple(Canvas canvas, int width, float centerY) {
        float midX = width / 2f;
        float maxSpread = midX + 30f * density;

        for (int ring = 0; ring < 3; ring++) {
            float ringProgress = (animProgress + ring * 0.33f) % 1.0f;
            float spread = maxSpread * ringProgress;
            int alpha = (int) (230 * (1f - ringProgress));

            if (alpha > 0) {
                float left = Math.max(0, midX - spread);
                float right = Math.min(width, midX + spread);
                float waveLen = 24f * density;

                int colL = getSpectrumColorAt(left / (float) width);
                int colR = getSpectrumColorAt(right / (float) width);

                LinearGradient gradL = new LinearGradient(
                        left, centerY, left + waveLen, centerY,
                        new int[]{applyAlpha(colL, alpha), applyAlpha(colL, 0)},
                        null, Shader.TileMode.CLAMP);
                primaryPaint.setShader(gradL);
                primaryPaint.setStrokeWidth(2.3f * density);
                canvas.drawLine(left, centerY, Math.min(midX, left + waveLen), centerY, primaryPaint);

                LinearGradient gradR = new LinearGradient(
                        right - waveLen, centerY, right, centerY,
                        new int[]{applyAlpha(colR, 0), applyAlpha(colR, alpha)},
                        null, Shader.TileMode.CLAMP);
                primaryPaint.setShader(gradR);
                canvas.drawLine(Math.max(midX, right - waveLen), centerY, right, centerY, primaryPaint);
                primaryPaint.setShader(null);
            }
        }

        // Center drop origin
        int centerCol = getSpectrumColorAt(0.5f);
        particlePaint.setColor(applyAlpha(centerCol, 180));
        canvas.drawCircle(midX, centerY, 3.5f * density, particlePaint);
        highlightPaint.setColor(COLOR_WHITE);
        canvas.drawCircle(midX, centerY, 2f * density, highlightPaint);
    }

    /** 7. Electric Tesla Arc (Live Sparks) */
    private void drawElectricTeslaArc(Canvas canvas, int width, float centerY) {
        float arcLen = width * 0.34f;
        float startX = (width + arcLen) * animProgress - arcLen;

        dynamicPath.reset();
        int segments = 16;
        float segW = arcLen / segments;

        boolean started = false;
        for (int i = 0; i <= segments; i++) {
            float x = startX + i * segW;
            if (x < 0) x = 0;
            if (x > width) x = width;

            float jitterY = (i == 0 || i == segments) ? 0 :
                    (float) Math.sin((animProgress * 32f) + i * 2.3f) * (2.4f * density);

            float y = centerY + jitterY;
            if (!started) {
                dynamicPath.moveTo(x, y);
                started = true;
            } else {
                dynamicPath.lineTo(x, y);
            }
        }

        int col = getSpectrumColorAt(Math.max(0f, Math.min(1f, (startX + arcLen * 0.5f) / (float) width)));
        glowPaint.setColor(applyAlpha(col, 160));
        glowPaint.setStrokeWidth(5f * density);
        canvas.drawPath(dynamicPath, glowPaint);

        primaryPaint.setColor(COLOR_WHITE);
        primaryPaint.setStrokeWidth(2.2f * density);
        canvas.drawPath(dynamicPath, primaryPaint);
    }

    /**
     * 8. NEW: Cosmic Helix Wave (Harmonic Intertwined Sine Waves)
     * Replaces previous dots. Completely continuous harmonic ribbons flowing with zero dots!
     */
    private void drawCosmicHelixDNA(Canvas canvas, int width, float centerY) {
        float amp = Math.min(3.2f * density, (getHeight() / 2f) - 1.5f);
        float wavelength = width * 0.32f;
        float phase = animProgress * 2f * (float) Math.PI;

        dynamicPath.reset();
        dynamicPath2.reset();

        for (int x = 0; x <= width; x += 3) {
            float angle = (x / wavelength) * 2f * (float) Math.PI - phase;
            float y1 = centerY + (float) Math.sin(angle) * amp;
            float y2 = centerY - (float) Math.sin(angle) * amp;

            if (x == 0) {
                dynamicPath.moveTo(x, y1);
                dynamicPath2.moveTo(x, y2);
            } else {
                dynamicPath.lineTo(x, y1);
                dynamicPath2.lineTo(x, y2);
            }
        }

        LinearGradient helixGrad = createMovingGradient(0, centerY, width, centerY);

        // Draw soft radiant glow behind both intertwined waves
        glowPaint.setShader(helixGrad);
        glowPaint.setStrokeWidth(5f * density);
        canvas.drawPath(dynamicPath, glowPaint);
        canvas.drawPath(dynamicPath2, glowPaint);

        // Draw crisp luminous core waves
        primaryPaint.setShader(helixGrad);
        primaryPaint.setStrokeWidth(2.2f * density);
        canvas.drawPath(dynamicPath, primaryPaint);
        canvas.drawPath(dynamicPath2, primaryPaint);

        glowPaint.setShader(null);
        primaryPaint.setShader(null);

        // Highlight harmonic nodes where the two waves cross
        float nodeSpacing = wavelength / 2f;
        float startNodeX = (phase / (2f * (float) Math.PI)) * wavelength;
        for (float nx = (startNodeX % nodeSpacing); nx <= width; nx += nodeSpacing) {
            if (nx >= 0 && nx <= width) {
                int nodeCol = getSpectrumColorAt(nx / (float) width);
                particlePaint.setColor(applyAlpha(nodeCol, 170));
                canvas.drawCircle(nx, centerY, 3.2f * density, particlePaint);
                highlightPaint.setColor(COLOR_WHITE);
                canvas.drawCircle(nx, centerY, 1.8f * density, highlightPaint);
            }
        }
    }

    /**
     * 9. NEW: Phoenix Flame Surge (Pulsing Energy Flare)
     * Replaces previous animation with a gorgeous expanding flame surge and flowing ripples!
     */
    private void drawPhoenixFireWings(Canvas canvas, int width, float centerY) {
        float midX = width / 2f;
        float p = animProgress;

        // Symmetric flame surge spreading smoothly outward
        float wingSpan = (midX + 20f * density) * (float) Math.sin(p * Math.PI);
        float wingLeft = Math.max(0, midX - wingSpan);
        float wingRight = Math.min(width, midX + wingSpan);

        if (wingRight > wingLeft) {
            LinearGradient flameGrad = createMovingGradient(wingLeft, centerY, wingRight, centerY);

            // Wide fiery aura
            glowPaint.setShader(flameGrad);
            glowPaint.setStrokeWidth(6.5f * density);
            canvas.drawLine(wingLeft, centerY, wingRight, centerY, glowPaint);

            // Inner high-heat blade
            primaryPaint.setShader(flameGrad);
            primaryPaint.setStrokeWidth(2.6f * density);
            canvas.drawLine(wingLeft, centerY, wingRight, centerY, primaryPaint);
            glowPaint.setShader(null);
            primaryPaint.setShader(null);

            // Wingtip flares
            int tipColL = getSpectrumColorAt(wingLeft / (float) width);
            int tipColR = getSpectrumColorAt(wingRight / (float) width);

            particlePaint.setColor(applyAlpha(tipColL, 190));
            canvas.drawCircle(wingLeft, centerY, 4f * density, particlePaint);
            particlePaint.setColor(applyAlpha(tipColR, 190));
            canvas.drawCircle(wingRight, centerY, 4f * density, particlePaint);

            highlightPaint.setColor(COLOR_WHITE);
            canvas.drawCircle(wingLeft, centerY, 2.2f * density, highlightPaint);
            canvas.drawCircle(wingRight, centerY, 2.2f * density, highlightPaint);
        }

        // Center blazing core
        int coreCol = getSpectrumColorAt(0.5f);
        float pulseR = (3.5f + 2.5f * (float) Math.sin(p * 2 * Math.PI)) * density;
        particlePaint.setColor(applyAlpha(coreCol, 180));
        canvas.drawCircle(midX, centerY, pulseR * 1.5f, particlePaint);
        highlightPaint.setColor(COLOR_WHITE);
        canvas.drawCircle(midX, centerY, pulseR, highlightPaint);
    }

    /** 10. Dual Orb Ping-Pong */
    private void drawDualPingPong(Canvas canvas, int width, float centerY) {
        float t1 = (float) (0.5 - 0.5 * Math.cos(animProgress * 2 * Math.PI));
        float t2 = 1.0f - t1;

        float x1 = width * t1;
        float x2 = width * t2;

        int col1 = getSpectrumColorAt(t1);
        int col2 = getSpectrumColorAt(t2);

        // Smooth subtle glow connecting the path
        LinearGradient bridge = new LinearGradient(
                Math.min(x1, x2), centerY, Math.max(x1, x2), centerY,
                new int[]{applyAlpha(col1, 0), applyAlpha(col1, 90), applyAlpha(col2, 90), applyAlpha(col2, 0)},
                null, Shader.TileMode.CLAMP);
        glowPaint.setShader(bridge);
        glowPaint.setStrokeWidth(3.5f * density);
        canvas.drawLine(Math.min(x1, x2), centerY, Math.max(x1, x2), centerY, glowPaint);
        glowPaint.setShader(null);

        // Orb 1
        particlePaint.setColor(applyAlpha(col1, 160));
        canvas.drawCircle(x1, centerY, 5f * density, particlePaint);
        highlightPaint.setColor(COLOR_WHITE);
        canvas.drawCircle(x1, centerY, 2.4f * density, highlightPaint);

        // Orb 2
        particlePaint.setColor(applyAlpha(col2, 160));
        canvas.drawCircle(x2, centerY, 5f * density, particlePaint);
        canvas.drawCircle(x2, centerY, 2.4f * density, highlightPaint);

        // Meeting flash at center
        float dist = Math.abs(x1 - x2);
        if (dist < 22f * density) {
            float flare = 1f - (dist / (22f * density));
            int flareCol = getSpectrumColorAt(0.5f);
            particlePaint.setColor(applyAlpha(flareCol, (int)(210 * flare)));
            canvas.drawCircle((x1 + x2) / 2f, centerY, (4f + 7f * flare) * density, particlePaint);
        }
    }

    /** 11. Supernova Laser Burst */
    private void drawSupernovaLaser(Canvas canvas, int width, float centerY) {
        float midX = width / 2f;
        float p = animProgress;

        if (p < 0.35f) {
            // Charging phase at center
            float charge = p / 0.35f;
            float r = (3f + 4.5f * charge) * density;
            int col = getSpectrumColorAt(0.5f);
            particlePaint.setColor(applyAlpha(col, 190));
            canvas.drawCircle(midX, centerY, r * 1.5f, particlePaint);
            highlightPaint.setColor(COLOR_WHITE);
            canvas.drawCircle(midX, centerY, r, highlightPaint);
        } else {
            // Explosive double-sided laser eruption
            float eruptProgress = (p - 0.35f) / 0.65f;
            float beamW = midX * eruptProgress;
            int alpha = (int) (255 * (1f - eruptProgress * 0.75f));

            int col = getSpectrumColorAt(0.5f);
            LinearGradient burstGrad = new LinearGradient(
                    midX - beamW, centerY, midX + beamW, centerY,
                    new int[]{applyAlpha(col, 0), applyAlpha(col, alpha), Color.argb(alpha, 255, 255, 255), applyAlpha(col, alpha), applyAlpha(col, 0)},
                    new float[]{0f, 0.35f, 0.5f, 0.65f, 1f}, Shader.TileMode.CLAMP);

            glowPaint.setShader(burstGrad);
            glowPaint.setStrokeWidth(6f * density);
            canvas.drawLine(Math.max(0, midX - beamW), centerY, Math.min(width, midX + beamW), centerY, glowPaint);

            primaryPaint.setShader(burstGrad);
            primaryPaint.setStrokeWidth(2.8f * density);
            canvas.drawLine(Math.max(0, midX - beamW), centerY, Math.min(width, midX + beamW), centerY, primaryPaint);
            glowPaint.setShader(null);
            primaryPaint.setShader(null);
        }
    }

    /**
     * 12. NEW: Prismatic Crystal Horizon (Refraction Laser)
     * Replaces previous style with a multi-layered prismatic crystal beam gliding smoothly across!
     */
    private void drawPrismaticDiamondCrystal(Canvas canvas, int width, float centerY) {
        float laserLen = width * 0.36f;
        // Harmonic smooth sweep back and forth
        float sweep = (float) (0.5 - 0.5 * Math.cos(animProgress * 2 * Math.PI));
        float cx = laserLen * 0.5f + (width - laserLen) * sweep;

        float left = Math.max(0, cx - laserLen * 0.5f);
        float right = Math.min(width, cx + laserLen * 0.5f);

        LinearGradient prismGrad = createMovingGradient(left, centerY, right, centerY);

        // Wide prismatic aura
        glowPaint.setShader(prismGrad);
        glowPaint.setStrokeWidth(6.5f * density);
        canvas.drawLine(left, centerY, right, centerY, glowPaint);

        // Intense crystal beam core
        primaryPaint.setShader(prismGrad);
        primaryPaint.setStrokeWidth(2.8f * density);
        canvas.drawLine(left, centerY, right, centerY, primaryPaint);
        glowPaint.setShader(null);
        primaryPaint.setShader(null);

        // Crystal facet diamond at center of the beam
        if (cx >= 0 && cx <= width) {
            float diamondR = 4f * density;
            dynamicPath.reset();
            dynamicPath.moveTo(cx, centerY - diamondR);
            dynamicPath.lineTo(cx + diamondR * 1.4f, centerY);
            dynamicPath.lineTo(cx, centerY + diamondR);
            dynamicPath.lineTo(cx - diamondR * 1.4f, centerY);
            dynamicPath.close();

            int col = getSpectrumColorAt(cx / (float) width);
            particlePaint.setColor(applyAlpha(col, 200));
            canvas.drawPath(dynamicPath, particlePaint);

            highlightPaint.setColor(COLOR_WHITE);
            canvas.drawCircle(cx, centerY, 2f * density, highlightPaint);
        }
    }

    /**
     * 13. NEW: Cyber Plasma Liquid Pulse (Surging Molten Energy)
     * Replaces previous 7 dots! Continuous liquid plasma flow wave surging smoothly with zero dots!
     */
    private void drawOverdriveLightningStorm(Canvas canvas, int width, float centerY) {
        float amp = Math.min(3f * density, (getHeight() / 2f) - 1.2f);
        float wavelength = width * 0.28f;
        float phase = animProgress * 2f * (float) Math.PI;

        dynamicPath.reset();
        for (int x = 0; x <= width; x += 3) {
            float angle1 = (x / wavelength) * 2f * (float) Math.PI - phase;
            float angle2 = (x / (wavelength * 0.5f)) * 2f * (float) Math.PI + phase * 0.5f;
            // Dual harmonic liquid wave equation
            float waveY = (float) (Math.sin(angle1) * 0.7 + Math.sin(angle2) * 0.3) * amp;
            float y = centerY + waveY;

            if (x == 0) dynamicPath.moveTo(x, y);
            else dynamicPath.lineTo(x, y);
        }

        LinearGradient plasmaGrad = createMovingGradient(0, centerY, width, centerY);

        // Wide liquid glow
        glowPaint.setShader(plasmaGrad);
        glowPaint.setStrokeWidth(6.5f * density);
        canvas.drawPath(dynamicPath, glowPaint);

        // Core liquid stream
        primaryPaint.setShader(plasmaGrad);
        primaryPaint.setStrokeWidth(2.6f * density);
        canvas.drawPath(dynamicPath, primaryPaint);
        glowPaint.setShader(null);
        primaryPaint.setShader(null);

        // Traveling plasma crest pulse
        float crestX = ((animProgress * 1.5f) % 1.0f) * width;
        if (crestX >= 0 && crestX <= width) {
            int col = getSpectrumColorAt(crestX / (float) width);
            particlePaint.setColor(applyAlpha(col, 190));
            canvas.drawCircle(crestX, centerY, 4.2f * density, particlePaint);
            highlightPaint.setColor(COLOR_WHITE);
            canvas.drawCircle(crestX, centerY, 2.2f * density, highlightPaint);
        }
    }
}
