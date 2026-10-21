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
                        tv.setTextColor(0xFF00FF88);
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

    /**
     * Attaches lighting animation to a specific TextView, unless it's identified as a code view.
     */
    public static void attach(TextView textView) {
        if (textView == null) return;
        if (textView instanceof EditText) {
            if (isCodeView(textView)) {
                applyGreenToCodeView(textView);
            }
            return; // Strictly exclude user editable inputs
        }
        if (textView instanceof Button) {
            // Buttons always have crisp white text
            textView.getPaint().setShader(null);
            textView.setTextColor(Color.WHITE);
            return;
        }
        if (isCodeView(textView)) {
            // Strictly exclude code and ensure clean vibrant green text rendering
            applyGreenToCodeView(textView);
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
            textView.setTextColor(isCodeView(textView) ? 0xFF00FF88 : Color.WHITE);
            textView.invalidate();
        }
    }

    /**
     * Recursively walks through any View tree and attaches lighting animation
     * to all TextViews & Buttons, strictly skipping code and XML generation views
     * and forcing all code views to display in vibrant green #00FF88.
     */
    public static void applyToViewTree(View root) {
        if (root == null) return;

        // Code containers are styled green immediately and skipped from animation
        if (isCodeContainer(root)) {
            applyGreenToCodeContainer(root);
            return;
        }

        if (root instanceof TextView) {
            if (isCodeView((TextView) root)) {
                applyGreenToCodeView((TextView) root);
                return;
            }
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
     * Directly formats a code view to vibrant matrix green #00FF88 with monospace font.
     */
    public static void applyGreenToCodeView(TextView tv) {
        if (tv == null) return;
        tv.getPaint().setShader(null);
        tv.setTextColor(0xFF00FF88);
        tv.setTypeface(Typeface.MONOSPACE);
        tv.setTag("code");
    }

    /**
     * Recursively walks a container and ensures every TextView/EditText is styled green #00FF88.
     */
    public static void applyGreenToCodeContainer(View root) {
        if (root == null) return;
        if (root instanceof TextView && !(root instanceof Button)) {
            applyGreenToCodeView((TextView) root);
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                applyGreenToCodeContainer(vg.getChildAt(i));
            }
        }
    }

    private static final android.util.SparseIntArray sCodeContainerCache = new android.util.SparseIntArray();
    private static final android.util.SparseIntArray sCodeViewCache = new android.util.SparseIntArray();

    /**
     * Checks if a view group is a dedicated code or XML preview container.
     */
    public static boolean isCodeContainer(View view) {
        if (view == null) return false;

        Object tag = view.getTag();
        if (tag != null && "code".equalsIgnoreCase(tag.toString())) {
            return true;
        }

        if (view instanceof HorizontalScrollView) {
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
            if (name.contains("code") ||
                name.contains("xml") ||
                name.contains("smali") ||
                name.contains("syntax") ||
                name.contains("scroll_code") ||
                name.contains("code_scroll") ||
                name.contains("xml_scroll") ||
                name.contains("code_box") ||
                name.contains("code_container") ||
                name.contains("xml_container") ||
                name.contains("syntax_container") ||
                name.contains("syntax_scroll") ||
                name.contains("editor")) {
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

        // Monospace font (standard for code editors and outputs)
        Typeface tf = tv.getTypeface();
        if (tf != null && (tf.equals(Typeface.MONOSPACE) || Typeface.MONOSPACE.equals(tf))) {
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
                        !name.contains("title") && !name.contains("icon") &&
                        (name.contains("code") ||
                         name.contains("xml") ||
                         name.contains("smali") ||
                         name.contains("java") ||
                         name.contains("kotlin") ||
                         name.contains("kt") ||
                         name.contains("d2j") ||
                         name.contains("dex") ||
                         name.contains("generated") ||
                         name.contains("output") ||
                         name.contains("syntax") ||
                         name.contains("hook") ||
                         name.contains("source") ||
                         name.contains("preview") ||
                         name.contains("editor") ||
                         name.contains("notepad") ||
                         name.contains("script") ||
                         name.contains("payload") ||
                         name.contains("decomp") ||
                         name.contains("converted") ||
                         name.contains("hash") ||
                         name.contains("analysis"))) {
                        isCode = true;
                    }
                } catch (Exception ignored) {}
                sCodeViewCache.put(id, isCode ? 1 : 2);
                if (isCode) return true;
            }
        }

        // Check if placed inside a horizontal scroll container or code scroll
        View parent = (View) tv.getParent();
        int depth = 0;
        while (parent != null && depth < 5) {
            if (parent instanceof HorizontalScrollView) {
                return true;
            }
            if (isCodeContainer(parent)) {
                return true;
            }
            if (parent.getParent() instanceof View) {
                parent = (View) parent.getParent();
                depth++;
            } else {
                break;
            }
        }

        // Check text content heuristics for generated XML/code
        CharSequence cs = tv.getText();
        if (cs != null && cs.length() > 0) {
            String text = cs.toString().trim();
            if (text.startsWith("<?xml") ||
                text.startsWith("<shape") ||
                text.startsWith("<selector") ||
                text.startsWith("<layer-list") ||
                text.startsWith("<vector") ||
                text.startsWith("<gradient") ||
                text.startsWith("<corners") ||
                text.startsWith("<stroke") ||
                text.startsWith("<solid") ||
                text.startsWith("<item") ||
                text.startsWith("<!-- XML") ||
                text.startsWith("<!--") ||
                text.startsWith(".class") ||
                text.startsWith(".method") ||
                text.startsWith(".super") ||
                text.startsWith(".field") ||
                text.startsWith("invoke-") ||
                text.startsWith("const-") ||
                text.startsWith("return-") ||
                text.startsWith("package ") ||
                text.startsWith("import ") ||
                text.startsWith("public class") ||
                text.startsWith("fun ") ||
                text.startsWith("val ") ||
                text.startsWith("var ") ||
                text.startsWith("DEX:") ||
                text.startsWith("⚡ DALVIK")) {
                return true;
            }
        }

        return false;
    }
}
