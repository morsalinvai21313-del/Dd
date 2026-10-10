package com.android.modding.tools.helpers;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

/**
 * Manages Button & Card Press Micro-Interactions across the app.
 * Provides physics-based spring bounce, cyber pulse, gentle depth,
 * and high-speed responsive animations without blocking click dispatch.
 */
public class ButtonPressAnimationHelper {

    private static final String PREF_NAME = "morsalin_settings";
    public static final String KEY_BUTTON_PRESS_STYLE = "key_button_press_anim_style";
    public static final String KEY_BUTTON_PRESS_DURATION = "key_button_press_anim_duration";

    public static final int STYLE_OFF = 0;
    public static final int STYLE_SPRING_BOUNCE = 1;
    public static final int STYLE_CYBER_PULSE = 2;
    public static final int STYLE_GENTLE_DEPTH = 3;
    public static final int STYLE_POP_OVERSHOOT = 4;
    public static final int STYLE_3D_TILT = 5;
    public static final int STYLE_CYBER_GLITCH = 6;
    public static final int STYLE_NEON_SHOCKWAVE = 7;
    public static final int STYLE_RUBBER_BAND = 8;
    public static final int STYLE_MAGNETIC_LIFT = 9;
    public static final int STYLE_QUANTUM_RIPPLE = 10;

    public static final String[] STYLE_NAMES = {
            "Disabled (Normal)",
            "Spring Elastic Bounce",
            "Glow Pulse",
            "Gentle Depth Squeeze",
            "Pop & Overshoot",
            "3D Hologram Tilt",
            "Cyber Glitch Jitter",
            "Neon Shockwave Halo",
            "Rubber Band Flex",
            "Magnetic Elevation Lift",
            "Matrix Quantum Ripple"
    };

    public static final String[] STYLE_DESCRIPTIONS = {
            "Standard touch response with no extra motion",
            "Physics-based spring bounce back when clicked",
            "Subtle glow pulse on press",
            "Smooth and subtle depth scaling",
            "Pops out slightly and settles back",
            "Tilts slightly in 3D perspective with depth shadow",
            "Cyberpunk rapid horizontal twitch jitter",
            "Expands with luminous alpha flash",
            "Horizontal stretch & snappy rubber rebound",
            "Floats upward slightly like a magnetic pad",
            "Subtle quantum rotation twist and snap"
    };

    private static int cachedStyle = -1;
    private static int cachedDuration = -1;

    public static int getSavedStyle(Context context) {
        if (cachedStyle >= 0) return cachedStyle;
        if (context == null) return STYLE_OFF;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        cachedStyle = sp.getInt(KEY_BUTTON_PRESS_STYLE, STYLE_OFF);
        return cachedStyle;
    }

    public static final String KEY_LAST_ACTIVE_STYLE = "key_button_press_last_active_style";

    public static void setSavedStyle(Context context, int style) {
        cachedStyle = style;
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit().putInt(KEY_BUTTON_PRESS_STYLE, style);
        if (style != STYLE_OFF) {
            editor.putInt(KEY_LAST_ACTIVE_STYLE, style);
        }
        editor.apply();
    }

    public static int getSavedDuration(Context context) {
        if (cachedDuration > 0) return cachedDuration;
        if (context == null) return 120;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        cachedDuration = sp.getInt(KEY_BUTTON_PRESS_DURATION, 120);
        return cachedDuration;
    }

    public static void setSavedDuration(Context context, int durationMs) {
        cachedDuration = Math.max(50, Math.min(500, durationMs));
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_BUTTON_PRESS_DURATION, cachedDuration).apply();
    }

    public static boolean isEnabled(Context context) {
        return getSavedStyle(context) != STYLE_OFF;
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        if (enabled) {
            SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            int last = sp.getInt(KEY_LAST_ACTIVE_STYLE, STYLE_SPRING_BOUNCE);
            if (last == STYLE_OFF) last = STYLE_SPRING_BOUNCE;
            setSavedStyle(context, last);
        } else {
            setSavedStyle(context, STYLE_OFF);
        }
    }

    public static void applyPressDown(View v, int style) {
        if (v == null) return;
        int dur = Math.max(40, getSavedDuration(v.getContext()) / 3);
        switch (style) {
            case STYLE_SPRING_BOUNCE:
                v.animate().cancel();
                v.animate()
                        .scaleX(0.93f)
                        .scaleY(0.93f)
                        .setDuration(dur)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();
                break;
            case STYLE_CYBER_PULSE:
                v.animate().cancel();
                v.animate()
                        .scaleX(0.92f)
                        .scaleY(0.92f)
                        .alpha(0.85f)
                        .setDuration(dur)
                        .start();
                break;
            case STYLE_GENTLE_DEPTH:
                v.animate().cancel();
                v.animate()
                        .scaleX(0.96f)
                        .scaleY(0.96f)
                        .setDuration(dur)
                        .start();
                break;
            case STYLE_POP_OVERSHOOT:
                v.animate().cancel();
                v.animate()
                        .scaleX(1.06f)
                        .scaleY(1.06f)
                        .setDuration(dur)
                        .start();
                break;
            case STYLE_3D_TILT:
                v.animate().cancel();
                v.animate()
                        .rotationX(10f)
                        .scaleX(0.95f)
                        .scaleY(0.95f)
                        .setDuration(dur)
                        .start();
                break;
            case STYLE_CYBER_GLITCH:
                v.animate().cancel();
                v.animate()
                        .translationX(6f)
                        .scaleX(0.96f)
                        .setDuration(50)
                        .start();
                break;
            case STYLE_NEON_SHOCKWAVE:
                v.animate().cancel();
                v.animate()
                        .scaleX(1.07f)
                        .scaleY(1.07f)
                        .alpha(0.80f)
                        .setDuration(dur)
                        .start();
                break;
            case STYLE_RUBBER_BAND:
                v.animate().cancel();
                v.animate()
                        .scaleX(1.12f)
                        .scaleY(0.88f)
                        .setDuration(dur)
                        .start();
                break;
            case STYLE_MAGNETIC_LIFT:
                v.animate().cancel();
                v.animate()
                        .translationY(-6f)
                        .scaleX(1.02f)
                        .scaleY(1.02f)
                        .setDuration(dur)
                        .start();
                break;
            case STYLE_QUANTUM_RIPPLE:
                v.animate().cancel();
                v.animate()
                        .rotation(-3f)
                        .scaleX(0.94f)
                        .scaleY(0.94f)
                        .setDuration(dur)
                        .start();
                break;
        }
    }

    public static void applyPressUp(View v, int style) {
        if (v == null) return;
        int dur = getSavedDuration(v.getContext());
        switch (style) {
            case STYLE_SPRING_BOUNCE:
                v.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(dur)
                        .setInterpolator(new OvershootInterpolator(2.2f))
                        .start();
                break;
            case STYLE_CYBER_PULSE:
                v.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .alpha(1.0f)
                        .setDuration(dur)
                        .setInterpolator(new OvershootInterpolator(1.8f))
                        .start();
                break;
            case STYLE_GENTLE_DEPTH:
                v.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(dur)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();
                break;
            case STYLE_POP_OVERSHOOT:
                v.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(dur)
                        .setInterpolator(new OvershootInterpolator(1.8f))
                        .start();
                break;
            case STYLE_3D_TILT:
                v.animate()
                        .rotationX(0f)
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(dur)
                        .setInterpolator(new OvershootInterpolator(1.8f))
                        .start();
                break;
            case STYLE_CYBER_GLITCH:
                v.animate()
                        .translationX(0f)
                        .scaleX(1.0f)
                        .setDuration(dur)
                        .setInterpolator(new OvershootInterpolator(2.0f))
                        .start();
                break;
            case STYLE_NEON_SHOCKWAVE:
                v.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .alpha(1.0f)
                        .setDuration(dur)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();
                break;
            case STYLE_RUBBER_BAND:
                v.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(dur)
                        .setInterpolator(new OvershootInterpolator(2.4f))
                        .start();
                break;
            case STYLE_MAGNETIC_LIFT:
                v.animate()
                        .translationY(0f)
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(dur)
                        .setInterpolator(new OvershootInterpolator(1.6f))
                        .start();
                break;
            case STYLE_QUANTUM_RIPPLE:
                v.animate()
                        .rotation(0f)
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(dur)
                        .setInterpolator(new OvershootInterpolator(2.0f))
                        .start();
                break;
        }
    }

    public static void animateSingleClick(View v, Context context) {
        if (v == null || context == null) return;
        int style = getSavedStyle(context);
        if (style == STYLE_OFF) return;
        applyPressDown(v, style);
        int delay = Math.max(50, getSavedDuration(context));
        v.postDelayed(() -> applyPressUp(v, style), delay);
    }

    public static void attach(final View view) {
        if (view == null) return;
        view.setOnTouchListener((v, event) -> {
            if (event != null) {
                int style = getSavedStyle(v.getContext());
                if (style != STYLE_OFF) {
                    int action = event.getActionMasked();
                    if (action == android.view.MotionEvent.ACTION_DOWN) {
                        applyPressDown(v, style);
                    } else if (action == android.view.MotionEvent.ACTION_UP
                            || action == android.view.MotionEvent.ACTION_CANCEL) {
                        applyPressUp(v, style);
                    }
                }
            }
            return false; // never consume click events
        });
    }

    public static void attachToHierarchy(View root) {
        if (root == null) return;
        if (root.getContext() == null || !isEnabled(root.getContext())) return;
        if (root instanceof android.widget.Button
                || (root.isClickable() && !(root instanceof android.widget.ScrollView)
                && !(root instanceof android.widget.EditText)
                && !(root instanceof android.widget.CompoundButton))) {
            attach(root);
        }
        if (root instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                attachToHierarchy(vg.getChildAt(i));
            }
        }
    }
}
