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
import android.widget.Button;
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
        pause();
    }

    public static void onActivityDestroyed(Activity activity) {
        if (currentActivityRef.get() == activity) {
            currentActivityRef.clear();
        }
        cleanupActivityViews(activity);
    }

    public static synchronized void cleanupActivityViews(Activity activity) {
        if (activity == null || activeViews.isEmpty()) return;
        Iterator<Map.Entry<TextView, ViewState>> iterator = activeViews.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<TextView, ViewState> entry = iterator.next();
            TextView tv = entry.getKey();
            if (tv == null || tv.getContext() == activity) {
                if (tv != null) {
                    ViewState state = entry.getValue();
                    if (state != null && state.shader != null) {
                        state.shader = null;
                    }
                    tv.getPaint().setShader(null);
                    if (isCodeView(tv)) {
                        tv.setTextColor(Color.parseColor("#00FF88"));
                    } else {
                        tv.setTextColor(Color.WHITE);
                    }
                }
                iterator.remove();
            }
        }
        if (activeViews.isEmpty() && masterAnimator != null && masterAnimator.isRunning()) {
            masterAnimator.cancel();
        }
    }

    public static void applyToActivity(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        try {
            View decor = activity.getWindow().getDecorView();
            if (decor != null) {
                applyToViewTree(decor);
            }
        } catch (Exception ignored) {}
        if (!LightingTextAnimationManager.isEnabled(activity)) {
            pause();
        }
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
                if (act != null && isEnabled) {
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

        Activity act = currentActivityRef.get();
        Context ctx = act != null ? act : null;
        if (ctx == null) {
            for (TextView tv : activeViews.keySet()) {
                if (tv != null) {
                    ctx = tv.getContext();
                    break;
                }
            }
        }

        if (ctx == null || !LightingTextAnimationManager.isEnabled(ctx)) {
            if (masterAnimator != null && masterAnimator.isRunning()) {
                masterAnimator.cancel();
            }
            return;
        }

        int currentStyle = LightingTextAnimationManager.getSavedStyle(ctx);
        int[] cachedColors = LightingTextAnimationManager.getColorsForStyle(currentStyle, ctx);
        long spd = LightingTextAnimationManager.getSavedSpeed(ctx);
        if (masterAnimator != null && masterAnimator.getDuration() != spd) {
            masterAnimator.setDuration(spd);
        }

        boolean anyVisible = false;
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

            anyVisible = true;
            int w = tv.getWidth();
            if (w <= 0) continue;

            // Build or update shader if size or style changed
            if (state.shader == null || state.lastWidth != w || state.lastStyle != currentStyle) {
                state.lastWidth = w;
                state.lastStyle = currentStyle;
                float gradW = Math.max(w * 1.8f, 200f);
                state.shader = new LinearGradient(
                        0, 0, gradW, 0, cachedColors, null, Shader.TileMode.REPEAT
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

        if (!anyVisible && masterAnimator != null && masterAnimator.isRunning()) {
            masterAnimator.cancel();
        }
    }

    public static synchronized void rebuildAllShaders() {
        boolean anyEnabled = false;
        for (Map.Entry<TextView, ViewState> entry : activeViews.entrySet()) {
            TextView tv = entry.getKey();
            ViewState state = entry.getValue();
            if (tv != null && state != null) {
                if (isButtonLike(tv)) {
                    state.shader = null;
                    tv.getPaint().setShader(null);
                    tv.setTextColor(Color.WHITE);
                    tv.invalidate();
                    continue;
                }
                Context ctx = tv.getContext();
                if (!LightingTextAnimationManager.isEnabled(ctx)) {
                    state.shader = null;
                    tv.getPaint().setShader(null);
                    tv.setTextColor(Color.WHITE);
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

    public static boolean isButtonLike(TextView tv) {
        if (tv == null) return false;
        if (tv instanceof Button) return true;

        Object tag = tv.getTag();
        if (tag != null && ("button".equalsIgnoreCase(tag.toString()) || "btn".equalsIgnoreCase(tag.toString()))) {
            return true;
        }

        int id = tv.getId();
        if (id != View.NO_ID && tv.getResources() != null) {
            try {
                String name = tv.getResources().getResourceEntryName(id).toLowerCase();
                if (name.startsWith("btn_") || name.contains("button") || name.startsWith("tab_") || name.contains("btn")) {
                    return true;
                }
            } catch (Exception ignored) {}
        }

        View parent = (View) tv.getParent();
        if (parent != null) {
            Object parentTag = parent.getTag();
            if (parentTag != null && ("button".equalsIgnoreCase(parentTag.toString()) || "btn".equalsIgnoreCase(parentTag.toString()))) {
                return true;
            }
            int parentId = parent.getId();
            if (parentId != View.NO_ID && parent.getResources() != null) {
                try {
                    String pName = parent.getResources().getResourceEntryName(parentId).toLowerCase();
                    if (pName.startsWith("btn_") || pName.contains("button") || pName.startsWith("card_") || pName.startsWith("tab_") || pName.contains("tool_")) {
                        return true;
                    }
                } catch (Exception ignored) {}
            }
            if (parent.isClickable()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Attaches lighting animation to a specific TextView, unless it's identified as a code view or button.
     */
    public static void attach(TextView textView) {
        if (textView == null) return;
        if (textView instanceof EditText) return; // Strictly exclude user editable inputs
        if (isButtonLike(textView)) {
            // Buttons always have crisp white text, never animated with color gradients
            textView.getPaint().setShader(null);
            textView.setTextColor(Color.WHITE);
            return;
        }
        if (isCodeView(textView)) {
            // Strictly exclude code and ensure clean green text rendering
            textView.getPaint().setShader(null);
            textView.setTextColor(Color.parseColor("#00FF88"));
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
            }
            textView.getPaint().setShader(null);
            textView.setTextColor(Color.WHITE);
            textView.invalidate();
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
            TextView tv = (TextView) root;
            if (!(tv instanceof EditText) && !isButtonLike(tv)) {
                attach(tv);
            } else if (isButtonLike(tv)) {
                tv.getPaint().setShader(null);
                tv.setTextColor(Color.WHITE);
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

    private static final android.util.SparseIntArray sCodeContainerCache = new android.util.SparseIntArray();
    private static final android.util.SparseIntArray sCodeViewCache = new android.util.SparseIntArray();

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
        if (id == View.NO_ID || view.getResources() == null) {
            return false;
        }

        int cached = sCodeContainerCache.get(id, 0);
        if (cached == 1) return true;
        if (cached == 2) return false;

        boolean isContainer = false;
        try {
            String name = view.getResources().getResourceEntryName(id).toLowerCase();
            if (name.contains("code_box") ||
                name.contains("code_container") ||
                name.contains("xml_container") ||
                name.contains("code_scroll") ||
                name.contains("xml_scroll") ||
                name.contains("syntax_container") ||
                name.contains("syntax_scroll")) {
                isContainer = true;
            }
        } catch (Exception ignored) {}

        sCodeContainerCache.put(id, isContainer ? 1 : 2);
        return isContainer;
    }

    /**
     * Returns true if the given TextView is a generated XML code block, code editor,
     * monospace code view, or syntax display.
     */
    public static boolean isCodeView(TextView tv) {
        if (tv == null) return false;
        if (tv instanceof Button) return false;

        // Explicit tag check
        Object tag = tv.getTag();
        if (tag != null && "code".equalsIgnoreCase(tag.toString())) {
            return true;
        }

        // Check view ID with fast in-memory cache
        int id = tv.getId();
        if (id != View.NO_ID && tv.getResources() != null) {
            int cached = sCodeViewCache.get(id, 0);
            if (cached == 1) return true;
            if (cached == 0) {
                boolean isCode = false;
                try {
                    String name = tv.getResources().getResourceEntryName(id).toLowerCase();
                    if (!name.startsWith("btn") && !name.contains("button") &&
                        (name.contains("code_output") ||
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
                         name.contains("syntax_code") ||
                         name.contains("smali_code") ||
                         name.contains("smali_preview"))) {
                        isCode = true;
                    }
                } catch (Exception ignored) {}
                sCodeViewCache.put(id, isCode ? 1 : 2);
                if (isCode) return true;
            }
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
