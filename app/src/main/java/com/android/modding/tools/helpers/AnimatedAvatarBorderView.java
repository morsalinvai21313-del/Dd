package com.android.modding.tools.helpers;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

/**
 * Circular Developer Avatar View with a continuous 60-FPS animated
 * multi-ring neon cyber border, rotating sweep gradient, and orbiting plasma nodes.
 */
public class AnimatedAvatarBorderView extends View {

    private Paint avatarPaint;
    private Paint glowPaint;
    private Paint ringPaint;
    private Paint arcPaint;
    private Paint dotPaint;

    private Bitmap avatarBitmap;
    private BitmapShader avatarShader;
    private final Matrix shaderMatrix = new Matrix();
    private final RectF outerArcRect = new RectF();
    private final RectF innerArcRect = new RectF();

    private ValueAnimator animator;
    private float phase = 0f;
    private int primaryColor = 0xFF00F0FF;
    private int secondaryColor = 0xFFFF2A85;
    private int accentColor = 0xFF00FF9D;

    public AnimatedAvatarBorderView(Context context) {
        super(context);
        init();
    }

    public AnimatedAvatarBorderView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public AnimatedAvatarBorderView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        avatarPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        avatarPaint.setStyle(Paint.Style.FILL);

        glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glowPaint.setStyle(Paint.Style.FILL);

        ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        ringPaint.setStyle(Paint.Style.STROKE);

        arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);

        dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dotPaint.setStyle(Paint.Style.FILL);
    }

    public void setAvatarResource(int drawableResId, int primary, int secondary, int accent) {
        this.primaryColor = primary;
        this.secondaryColor = secondary;
        this.accentColor = accent;
        try {
            avatarBitmap = BitmapFactory.decodeResource(getResources(), drawableResId);
            if (avatarBitmap != null) {
                avatarShader = new BitmapShader(avatarBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                avatarPaint.setShader(avatarShader);
            }
        } catch (Exception ignored) {}
        invalidate();
    }

    private void startBorderAnimation() {
        if (animator != null && animator.isRunning()) return;
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(2600);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a -> {
            phase = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    private void stopBorderAnimation() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startBorderAnimation();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopBorderAnimation();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        float density = getResources().getDisplayMetrics().density;
        float cx = w / 2f;
        float cy = h / 2f;
        float maxR = Math.min(w, h) / 2f;

        // 1. Pulsing ambient neon aura behind avatar
        float pulse = 1f + 0.06f * (float) Math.sin(phase * Math.PI * 2.0);
        glowPaint.setShader(new RadialGradient(
                cx, cy, Math.max(1f, maxR * pulse),
                new int[]{
                        (primaryColor & 0x00FFFFFF) | 0x55000000,
                        (secondaryColor & 0x00FFFFFF) | 0x22000000,
                        0x00000000
                },
                new float[]{0.55f, 0.85f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(cx, cy, maxR, glowPaint);

        // 2. Circular clipped avatar image
        float avatarR = maxR - 9.5f * density;
        if (avatarBitmap != null && avatarShader != null && avatarR > 4f) {
            float bw = avatarBitmap.getWidth();
            float bh = avatarBitmap.getHeight();
            float scale = (avatarR * 2f) / Math.min(bw, bh);
            shaderMatrix.reset();
            shaderMatrix.setScale(scale, scale);
            shaderMatrix.postTranslate(cx - (bw * scale) / 2f, cy - (bh * scale) / 2f);
            avatarShader.setLocalMatrix(shaderMatrix);
            canvas.drawCircle(cx, cy, avatarR, avatarPaint);
        } else {
            dotPaint.setColor(0xFF0A1929);
            canvas.drawCircle(cx, cy, avatarR, dotPaint);
        }

        // 3. Inner Rotating SweepGradient Neon Ring
        float innerRingR = avatarR + 2.6f * density;
        canvas.save();
        canvas.rotate(phase * 360f, cx, cy);
        ringPaint.setStrokeWidth(3.2f * density);
        ringPaint.setShader(new SweepGradient(
                cx, cy,
                new int[]{primaryColor, accentColor, secondaryColor, primaryColor},
                new float[]{0f, 0.35f, 0.7f, 1f}
        ));
        canvas.drawCircle(cx, cy, innerRingR, ringPaint);
        ringPaint.setShader(null);
        canvas.restore();

        // 4. Outer Counter-Rotating Cyber Segmented Arcs
        float outerRingR = avatarR + 6.4f * density;
        outerArcRect.set(cx - outerRingR, cy - outerRingR, cx + outerRingR, cy + outerRingR);
        arcPaint.setStrokeWidth(2.4f * density);
        float rotOuter = -phase * 360f;
        for (int i = 0; i < 4; i++) {
            arcPaint.setColor(i % 2 == 0 ? primaryColor : accentColor);
            canvas.drawArc(outerArcRect, rotOuter + i * 90f, 44f, false, arcPaint);
        }

        // 5. Orbiting Glowing Energy Nodes on the perimeter
        for (int k = 0; k < 3; k++) {
            double angleRad = Math.toRadians(phase * 360f * 1.5f + k * 120f);
            float nx = cx + (float) Math.cos(angleRad) * outerRingR;
            float ny = cy + (float) Math.sin(angleRad) * outerRingR;
            dotPaint.setColor(0xFFFFFFFF);
            canvas.drawCircle(nx, ny, 2.6f * density, dotPaint);
        }
    }
}
