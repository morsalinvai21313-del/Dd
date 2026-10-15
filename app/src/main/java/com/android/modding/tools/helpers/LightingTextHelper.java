package com.android.modding.tools.helpers;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Universal helper that applies the smooth multi-color flowing gradient lighting animation
 * to all text across the entire application, while strictly excluding generated XML code,
 * code outputs, syntax containers, and editor code blocks.
 */
public class LightingTextHelper {

    private static class ViewState {
        final Matrix matrix = new Matrix();
        LinearGradient shader;
        int lastWidth = 0;
        int lastStyle = -1;
        ColorStateList originalColors;
    }

    private static final WeakHashMap<TextView, ViewState> activeViews = new WeakHashMap<>();
    private static ValueAnimator masterAnimator;
    private static float currentProgress = 0f;
    private static boolean listenerRegistered = false;
    private static WeakReference<Activity> currentActivityRef = new WeakReference<>(null);

    public static void setCurrentActivity(Activity activity) {
        currentActivityRef = new WeakReference<>(activity);
    }

    public static void onActivityPaused(Activity activity) {
        if (currentActivityRef.get() == activity) {
            currentActivityRef.clear();
        }
    }

    public static void onActivityDestroyed(Activity activity) {
        if (currentActivityRef.get() == activity) {
            currentActivityRef.clear();
        }
    }

    public static void applyToActivity(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        try {
            View decor = activity.getWindow().getDecorView();
            if (decor != null) {
                applyToViewTree(decor);
                decor.post(() -> {
                    if (!activity.isFinishing()) {
                        applyToViewTree(decor);
                    }
                });
            }
        } catch (Exception ignored) {}
    }

    private static synchronized void ensureMasterAnimator() {
        if (masterAnimator != null) return;

        masterAnimator = ValueAnimator.ofFloat(0f, 1f);
        masterAnimator.setDuration(1800);
        masterAnimator.setRepeatCount(ValueAnimator.INFINITE);
        masterAnimator.setInterpolator(new LinearInterpolator());
        masterAnimator.addUpdateListener(animation -> {
            currentProgress = (float) animation.getAnimatedValue();
            dispatchShaderUpdate();
        });

        if (!listenerRegistered) {
            listenerRegistered = true;
            LightingTextAnimationManager.registerListener((newStyle, isEnabled) -> {
                Activity act = currentActivityRef.get();
                if (act != null) {
                    applyToActivity(act);
                }
                rebuildAllShaders();
            });
        }
    }

    private static synchronized void dispatchShaderUpdate() {
        if (activeViews.isEmpty()) {
            if (masterAnimator != null && masterAnimator.isRunning()) {
                masterAnimator.cancel();
            }
            return;
        }

        boolean anyEnabled = false;
        Iterator<Map.Entry<TextView, ViewState>> iterator = activeViews.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<TextView, ViewState> entry = iterator.next();
            TextView tv = entry.getKey();
            ViewState state = entry.getValue();

            if (tv == null) {
                iterator.remove();
                continue;
            }

            if (!tv.isAttachedToWindow() || tv.getVisibility() != View.VISIBLE) {
                continue;
            }

            Context ctx = tv.getContext();
            if (!LightingTextAnimationManager.isEnabled(ctx)) {
                if (state.shader != null) {
                    state.shader = null;
                    tv.getPaint().setShader(null);
                    if (state.originalColors != null) {
                        tv.setTextColor(state.originalColors);
                    }
                    tv.invalidate();
                }
                continue;
            }

            anyEnabled = true;
            long spd = LightingTextAnimationManager.getSavedSpeed(ctx);
            if (masterAnimator != null && masterAnimator.getDuration() != spd) {
                masterAnimator.setDuration(spd);
            }

            int w = tv.getWidth();
            if (w <= 0) continue;

            int currentStyle = LightingTextAnimationManager.getSavedStyle(ctx);

            // Build or update shader if size or style changed
            if (state.shader == null || state.lastWidth != w || state.lastStyle != currentStyle) {
                state.lastWidth = w;
                state.lastStyle = currentStyle;
                int[] colors = LightingTextAnimationManager.getColorsForStyle(currentStyle, ctx);
                float gradW = Math.max(w * 1.8f, 200f);
                state.shader = new LinearGradient(
                        0, 0, gradW, 0, colors, null, Shader.TileMode.REPEAT
                );
                tv.getPaint().setShader(state.shader);
            }

            // Translate matrix smoothly
            float gradW = Math.max(w * 1.8f, 200f);
            state.matrix.setTranslate(-currentProgress * gradW, 0);
            state.shader.setLocalMatrix(state.matrix);
            tv.getPaint().setShader(state.shader);
            tv.invalidate();
        }

        if (!anyEnabled && masterAnimator != null && masterAnimator.isRunning()) {
            masterAnimator.cancel();
        }
    }

    public static synchronized void rebuildAllShaders() {
        boolean anyEnabled = false;
        for (Map.Entry<TextView, ViewState> entry : activeViews.entrySet()) {
            TextView tv = entry.getKey();
            ViewState state = entry.getValue();
            if (tv != null && state != null) {
                Context ctx = tv.getContext();
                if (!LightingTextAnimationManager.isEnabled(ctx)) {
                    state.shader = null;
                    tv.getPaint().setShader(null);
                    if (state.originalColors != null) {
                        tv.setTextColor(state.originalColors);
                    }
                    tv.invalidate();
                } else {
                    anyEnabled = true;
                    int w = tv.getWidth();
                    if (w > 0) {
                        int currentStyle = LightingTextAnimationManager.getSavedStyle(ctx);
                        state.lastWidth = w;
                        state.lastStyle = currentStyle;
                        int[] colors = LightingTextAnimationManager.getColorsForStyle(currentStyle, ctx);
                        float gradW = Math.max(w * 1.8f, 200f);
                        state.shader = new LinearGradient(
                                0, 0, gradW, 0, colors, null, Shader.TileMode.REPEAT
                        );
                        tv.getPaint().setShader(state.shader);
                        tv.invalidate();
                    }
                }
            }
        }

        ensureMasterAnimator();
        if (anyEnabled) {
            if (masterAnimator != null && !masterAnimator.isRunning() && !activeViews.isEmpty()) {
                masterAnimator.start();
            }
        } else {
            if (masterAnimator != null && masterAnimator.isRunning()) {
                masterAnimator.cancel();
            }
        }
    }

    public static synchronized void pause() {
        if (masterAnimator != null && masterAnimator.isRunning()) {
            masterAnimator.cancel();
        }
    }

    public static synchronized void resume() {
        if (masterAnimator != null && !masterAnimator.isRunning() && !activeViews.isEmpty()) {
            masterAnimator.start();
        }
    }

    /**
     * Attaches lighting animation to a specific TextView, unless it's identified as a code view.
     */
    public static void attach(TextView textView) {
        if (textView == null) return;
        if (textView instanceof EditText) return; // Strictly exclude user editable inputs
        if (isCodeView(textView)) {
            // Strictly exclude code and ensure clean green text rendering
            textView.getPaint().setShader(null);
            textView.setTextColor(0xFF00FF88);
            return;
        }

        ensureMasterAnimator();

        ViewState state = activeViews.get(textView);
        if (state == null) {
            state = new ViewState();
            state.originalColors = textView.getTextColors();
            activeViews.put(textView, state);

            textView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    if (LightingTextAnimationManager.isEnabled(v.getContext())
                            && masterAnimator != null && !masterAnimator.isRunning()) {
                        masterAnimator.start();
                    }
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    // Handled automatically by WeakHashMap
                }
            });
        }

        Context ctx = textView.getContext();
        if (LightingTextAnimationManager.isEnabled(ctx)) {
            int w = textView.getWidth();
            if (w > 0) {
                int currentStyle = LightingTextAnimationManager.getSavedStyle(ctx);
                state.lastWidth = w;
                state.lastStyle = currentStyle;
                int[] colors = LightingTextAnimationManager.getColorsForStyle(currentStyle, ctx);
                float gradW = Math.max(w * 1.8f, 200f);
                state.shader = new LinearGradient(
                        0, 0, gradW, 0, colors, null, Shader.TileMode.REPEAT
                );
                textView.getPaint().setShader(state.shader);
                textView.invalidate();
            }
            if (masterAnimator != null && !masterAnimator.isRunning()) {
                masterAnimator.start();
            }
        } else {
            if (state.shader != null) {
                state.shader = null;
                textView.getPaint().setShader(null);
                if (state.originalColors != null) {
                    textView.setTextColor(state.originalColors);
                }
                textView.invalidate();
            }
        }
    }

    /**
     * Recursively walks through any View tree and attaches lighting animation
     * to all TextViews & Buttons, strictly skipping code and XML generation views.
     */
    public static void applyToViewTree(View root) {
        if (root == null) return;

        // Skip code containers entirely
        if (isCodeContainer(root)) {
            return;
        }

        if (root instanceof TextView) {
            if (!(root instanceof EditText)) {
                attach((TextView) root);
            }
        }

        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                applyToViewTree(vg.getChildAt(i));
            }
        }
    }

    /**
     * Checks if a view group is a dedicated code or XML preview container.
     */
    private static boolean isCodeContainer(View view) {
        if (view == null) return false;

        Object tag = view.getTag();
        if (tag != null && "code".equalsIgnoreCase(tag.toString())) {
            return true;
        }

        int id = view.getId();
        if (id != View.NO_ID && view.getResources() != null) {
            try {
                String name = view.getResources().getResourceEntryName(id).toLowerCase();
                if (name.contains("code_box") ||
                    name.contains("code_container") ||
                    name.contains("xml_container") ||
                    name.contains("code_scroll") ||
                    name.contains("xml_scroll") ||
                    name.contains("syntax_container") ||
                    name.contains("syntax_scroll")) {
                    return true;
                }
            } catch (Exception ignored) {}
        }
        return false;
    }

    /**
     * Returns true if the given TextView is a generated XML code block, code editor,
     * monospace code view, or syntax display.
     */
    public static boolean isCodeView(TextView tv) {
        if (tv == null) return false;

        // Explicit tag check
        Object tag = tv.getTag();
        if (tag != null && "code".equalsIgnoreCase(tag.toString())) {
            return true;
        }

        // Check view ID
        int id = tv.getId();
        if (id != View.NO_ID && tv.getResources() != null) {
            try {
                String name = tv.getResources().getResourceEntryName(id).toLowerCase();
                if (name.contains("code_output") ||
                    name.contains("xml_output") ||
                    name.contains("generated_code") ||
                    name.contains("generated_xml") ||
                    name.contains("code_preview") ||
                    name.contains("preview_code") ||
                    name.contains("editor_code") ||
                    name.contains("code_content") ||
                    name.contains("xml_content") ||
                    name.contains("tv_code") ||
                    name.contains("et_code") ||
                    name.contains("syntax") ||
                    name.contains("source") ||
                    name.contains("smali")) {
                    return true;
                }
            } catch (Exception ignored) {}
        }

        // Monospace font (standard for code editors and outputs)
        Typeface tf = tv.getTypeface();
        if (tf != null && tf.equals(Typeface.MONOSPACE)) {
            return true;
        }

        // Check if placed inside a horizontal scroll container (characteristic of code boxes)
        View parent = (View) tv.getParent();
        if (parent instanceof HorizontalScrollView) {
            return true;
        }
        if (parent != null && parent.getParent() instanceof HorizontalScrollView) {
            return true;
        }

        return false;
    }
}
