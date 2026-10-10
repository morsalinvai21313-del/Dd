package com.android.modding.tools.helpers;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

/**
 * Manages Ambient Neon Glow & Shimmer Border animation for cards and headers.
 */
public class AmbientGlowAnimationHelper {

    private static final String PREF_NAME = "morsalin_settings";
    public static final String KEY_AMBIENT_GLOW_STYLE = "key_ambient_glow_style";

    public static final int STYLE_OFF = 0;
    public static final int STYLE_CYBER_NEON = 1;
    public static final int STYLE_MATRIX_PULSE = 2;
    public static final int STYLE_SOLAR_GOLD = 3;
    public static final int STYLE_HOLO_AURORA = 4;
    public static final int STYLE_VIOLET_PLASMA = 5;
    public static final int STYLE_CRIMSON_PHOENIX = 6;
    public static final int STYLE_ARCTIC_DIAMOND = 7;
    public static final int STYLE_SYNTHWAVE_SUNSET = 8;
    public static final int STYLE_TOXIC_CYBER = 9;
    public static final int STYLE_CELESTIAL_STARLIGHT = 10;

    public static final String[] STYLE_NAMES = {
            "Disabled (Normal)",
            "Cyber Cyan & Magenta",
            "Matrix Emerald Pulse",
            "Solar Flare Gold",
            "Holographic Aurora",
            "Electric Violet Plasma",
            "Crimson Phoenix Flame",
            "Arctic Diamond Glacier",
            "Synthwave Sunset Horizon",
            "Toxic Cyber Green",
            "Celestial Starlight Breathing"
    };

    public static final String[] STYLE_DESCRIPTIONS = {
            "Standard borders with no additional glowing pulse",
            "Subtle pulsing cyan and magenta border illumination",
            "Matrix emerald green breathing pulse effect",
            "Warm golden glow with smooth ambient rhythm",
            "Dynamic holographic chromatic border shimmer",
            "High-energy violet & electric purple breathing aura",
            "Blazing crimson red heat pulsation",
            "Cool arctic ice cyan crystalline shimmer",
            "Warm retro synthwave neon magenta horizon",
            "Ultra-vivid toxic neon green hacker glow",
            "Ethereal cosmic starlight gentle luminance"
    };

    public static final String KEY_AMBIENT_GLOW_DURATION = "key_ambient_glow_duration";
    public static final String KEY_LAST_ACTIVE_STYLE = "key_ambient_glow_last_active_style";
    private static int cachedStyle = -1;
    private static int cachedDuration = -1;

    public static int getSavedStyle(Context context) {
        if (cachedStyle >= 0) return cachedStyle;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        cachedStyle = sp.getInt(KEY_AMBIENT_GLOW_STYLE, STYLE_CYBER_NEON);
        return cachedStyle;
    }

    public static void setSavedStyle(Context context, int style) {
        cachedStyle = style;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit().putInt(KEY_AMBIENT_GLOW_STYLE, style);
        if (style != STYLE_OFF) {
            editor.putInt(KEY_LAST_ACTIVE_STYLE, style);
        }
        editor.apply();
    }

    public static boolean isEnabled(Context context) {
        return getSavedStyle(context) != STYLE_OFF;
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        if (enabled) {
            SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            int last = sp.getInt(KEY_LAST_ACTIVE_STYLE, STYLE_CYBER_NEON);
            if (last == STYLE_OFF) last = STYLE_CYBER_NEON;
            setSavedStyle(context, last);
        } else {
            setSavedStyle(context, STYLE_OFF);
        }
    }

    public static int getSavedDuration(Context context) {
        if (cachedDuration > 0) return cachedDuration;
        if (context == null) return 1800;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        cachedDuration = sp.getInt(KEY_AMBIENT_GLOW_DURATION, 1800);
        return cachedDuration;
    }

    public static void setSavedDuration(Context context, int durationMs) {
        cachedDuration = Math.max(800, Math.min(3600, durationMs));
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_AMBIENT_GLOW_DURATION, cachedDuration).apply();
    }

    public static String getDurationLabel(Context context) {
        int d = getSavedDuration(context);
        if (d <= 1200) return d + " ms (Rapid Pulse)";
        if (d <= 2200) return d + " ms (Smooth Breathe)";
        return d + " ms (Cosmic Slow)";
    }

    public static int getAccentColorForStyle(int style) {
        switch (style) {
            case STYLE_CYBER_NEON: return 0xFF00E5FF;
            case STYLE_MATRIX_PULSE: return 0xFF00FF66;
            case STYLE_SOLAR_GOLD: return 0xFFFFD600;
            case STYLE_HOLO_AURORA: return 0xFF69F0AE;
            case STYLE_VIOLET_PLASMA: return 0xFFD500F9;
            case STYLE_CRIMSON_PHOENIX: return 0xFFFF1744;
            case STYLE_ARCTIC_DIAMOND: return 0xFF80D8FF;
            case STYLE_SYNTHWAVE_SUNSET: return 0xFFFF4081;
            case STYLE_TOXIC_CYBER: return 0xFF76FF03;
            case STYLE_CELESTIAL_STARLIGHT: return 0xFFFFF59D;
            default: return 0xFFFFFFFF;
        }
    }

    public static ValueAnimator attachPulseToView(final View view, Context context) {
        if (view == null || context == null) return null;
        Object oldObj = view.getTag(com.android.modding.tools.R.id.card_glow_preview_box);
        if (oldObj instanceof ValueAnimator) {
            ((ValueAnimator) oldObj).cancel();
        }
        int style = getSavedStyle(context);
        if (style == STYLE_OFF) {
            view.setAlpha(1.0f);
            view.setScaleX(1.0f);
            view.setScaleY(1.0f);
            return null;
        }

        view.animate().cancel();
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(getSavedDuration(context));
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setRepeatMode(ValueAnimator.REVERSE);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            float frac = (Float) animation.getAnimatedValue();
            view.setAlpha(0.82f + 0.18f * frac);
            float sc = 0.985f + 0.025f * frac;
            view.setScaleX(sc);
            view.setScaleY(sc);
        });
        view.setTag(com.android.modding.tools.R.id.card_glow_preview_box, animator);
        animator.start();
        return animator;
    }
}
