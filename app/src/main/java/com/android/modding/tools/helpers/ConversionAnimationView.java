package com.android.modding.tools.helpers;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

public class ConversionAnimationView extends View {

    private final Paint ringBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ringProgressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ringGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint panelBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint panelBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint subTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arcRect = new RectF();
    private final RectF panelRect = new RectF();

    private static final String[] SYMBOLS = {"{ }", "fun", "val", "->", "::", "class", "@", "()"};

    private float progress = 0f; // 0f to 100f
    private float phase = 0f;    // 0f to 1f repeating for particle flow
    private String sourceLang = "JAVA";
    private String targetLang = "KOTLIN";
    private String currentStageBadge = "ANALYZING";
    private ValueAnimator loopAnimator;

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
        float density = getResources().getDisplayMetrics().density;

        ringBgPaint.setStyle(Paint.Style.STROKE);
        ringBgPaint.setStrokeWidth(7f * density);
        ringBgPaint.setColor(Color.parseColor("#1E00E5FF"));

        ringGlowPaint.setStyle(Paint.Style.STROKE);
        ringGlowPaint.setStrokeWidth(14f * density);
        ringGlowPaint.setStrokeCap(Paint.Cap.ROUND);
        ringGlowPaint.setColor(Color.parseColor("#3800E5FF"));

        ringProgressPaint.setStyle(Paint.Style.STROKE);
        ringProgressPaint.setStrokeWidth(7f * density);
        ringProgressPaint.setStrokeCap(Paint.Cap.ROUND);

        panelBgPaint.setStyle(Paint.Style.FILL);
        panelBgPaint.setColor(Color.parseColor("#081D29"));

        panelBorderPaint.setStyle(Paint.Style.STROKE);
        panelBorderPaint.setStrokeWidth(1.5f * density);

        particlePaint.setTypeface(Typeface.MONOSPACE);
        particlePaint.setFakeBoldText(true);
        particlePaint.setTextSize(11f * density);
        particlePaint.setTextAlign(Paint.Align.CENTER);

        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setColor(Color.WHITE);

        subTextPaint.setTypeface(Typeface.MONOSPACE);
        subTextPaint.setFakeBoldText(true);
        subTextPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setLanguages(String source, String target) {
        this.sourceLang = source != null ? source.toUpperCase() : "JAVA";
        this.targetLang = target != null ? target.toUpperCase() : "KOTLIN";
        invalidate();
    }

    public void setProgressAndStage(float progressPercent, String stageBadge) {
        this.progress = Math.max(0f, Math.min(100f, progressPercent));
        if (stageBadge != null) {
            this.currentStageBadge = stageBadge;
        }
        invalidate();
    }

    public void startParticleAnimation() {
        stopParticleAnimation();
        loopAnimator = ValueAnimator.ofFloat(0f, 1f);
        loopAnimator.setDuration(1100);
        loopAnimator.setRepeatCount(ValueAnimator.INFINITE);
        loopAnimator.setInterpolator(new LinearInterpolator());
        loopAnimator.addUpdateListener(anim -> {
            phase = (float) anim.getAnimatedValue();
            invalidate();
        });
        loopAnimator.start();
    }

    public void stopParticleAnimation() {
        if (loopAnimator != null) {
            loopAnimator.cancel();
            loopAnimator = null;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        stopParticleAnimation();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;
        float d = getResources().getDisplayMetrics().density;

        float cx = w / 2f;
        float ringRadius = Math.min(w, h) * 0.23f;
        float ringCy = h * 0.30f;

        // 1. Draw Circular Progress Ring + Glow
        arcRect.set(cx - ringRadius, ringCy - ringRadius, cx + ringRadius, ringCy + ringRadius);
        canvas.drawOval(arcRect, ringBgPaint);

        Shader gradient = new LinearGradient(
                arcRect.left, arcRect.top, arcRect.right, arcRect.bottom,
                Color.parseColor("#00E5FF"), Color.parseColor("#FF007F"),
                Shader.TileMode.CLAMP
        );
        ringProgressPaint.setShader(gradient);

        float sweepAngle = (progress / 100f) * 360f;
        canvas.drawArc(arcRect, -90f, sweepAngle, false, ringGlowPaint);
        canvas.drawArc(arcRect, -90f, sweepAngle, false, ringProgressPaint);

        // Percentage inside ring
        textPaint.setTextSize(20f * d);
        textPaint.setColor(Color.parseColor("#00E5FF"));
        String pctStr = Math.round(progress) + "%";
        canvas.drawText(pctStr, cx, ringCy + (7f * d), textPaint);

        // 2. Draw Source -> Stage -> Target Flow Panels below ring
        float flowTop = ringCy + ringRadius + (18f * d);
        float flowBottom = h - (10f * d);
        float availH = Math.max(80f * d, flowBottom - flowTop);

        float boxW = Math.min(w * 0.56f, 200f * d);
        float boxH = Math.min(26f * d, availH * 0.22f);

        float ySource = flowTop;
        float yMiddle = flowTop + (availH - boxH) * 0.50f;
        float yTarget = flowBottom - boxH;

        // Moving particles along vertical track between panels
        for (int i = 0; i < 6; i++) {
            float pOffset = (phase + (i / 6f)) % 1f;
            float py = ySource + boxH * 0.5f + pOffset * (yTarget - ySource);
            float xWave = (float) Math.sin((pOffset * Math.PI * 2) + i) * (24f * d);
            int color = (i % 2 == 0) ? Color.parseColor("#00E5FF") : Color.parseColor("#FF007F");
            particlePaint.setColor(color);
            particlePaint.setAlpha((int) (190 * (1f - Math.abs(pOffset - 0.5f))));
            canvas.drawText(SYMBOLS[i % SYMBOLS.length], cx + xWave, py, particlePaint);
        }

        // Draw Source Panel (e.g., JAVA)
        drawNodePanel(canvas, cx, ySource, boxW * 0.72f, boxH, sourceLang,
                Color.parseColor("#00E5FF"), Color.WHITE, d);

        // Draw arrow down 1
        subTextPaint.setColor(Color.parseColor("#00E5FF"));
        subTextPaint.setTextSize(12f * d);
        canvas.drawText("↓", cx, (ySource + boxH + yMiddle) / 2f + 4f * d, subTextPaint);

        // Draw Middle Active Stage Panel (e.g. [ ANALYZING ] / [ CONVERTING ])
        drawNodePanel(canvas, cx, yMiddle, boxW, boxH, "[ " + currentStageBadge + " ]",
                Color.parseColor("#FF007F"), Color.parseColor("#00E5FF"), d);

        // Draw arrow down 2
        subTextPaint.setColor(Color.parseColor("#FF007F"));
        canvas.drawText("↓", cx, (yMiddle + boxH + yTarget) / 2f + 4f * d, subTextPaint);

        // Draw Target Panel (e.g. KOTLIN ✓)
        boolean done = progress >= 99f;
        String targetText = done ? (targetLang + " ✓") : targetLang;
        int targetBorder = done ? Color.parseColor("#00FF88") : Color.parseColor("#00E5FF");
        int targetTextCol = done ? Color.parseColor("#00FF88") : Color.WHITE;
        drawNodePanel(canvas, cx, yTarget, boxW * 0.78f, boxH, targetText, targetBorder, targetTextCol, d);
    }

    private void drawNodePanel(Canvas canvas, float cx, float top, float width, float height,
                               String label, int borderColor, int textColor, float d) {
        panelRect.set(cx - width / 2f, top, cx + width / 2f, top + height);
        canvas.drawRoundRect(panelRect, 6f * d, 6f * d, panelBgPaint);
        panelBorderPaint.setColor(borderColor);
        canvas.drawRoundRect(panelRect, 6f * d, 6f * d, panelBorderPaint);

        subTextPaint.setColor(textColor);
        subTextPaint.setTextSize(11.5f * d);
        Paint.FontMetrics fm = subTextPaint.getFontMetrics();
        float textY = panelRect.centerY() - (fm.ascent + fm.descent) / 2f;
        canvas.drawText(label, cx, textY, subTextPaint);
    }
}
