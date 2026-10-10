package com.android.modding.tools.helpers;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Manages Ambient Live Background visual effects across the entire app.
 * Provides Starfield, Matrix Rain, Quantum Orbs, Cyber Embers, Frosted Snow, and Aurora Wave.
 */
public class AmbientBackgroundAnimationManager {

    private static final String PREF_NAME = "morsalin_settings";
    public static final String KEY_AMBIENT_BG_STYLE = "key_ambient_bg_style";

    public static final int STYLE_NONE = 0;
    public static final int STYLE_CYBER_STARFIELD = 1;
    public static final int STYLE_MATRIX_RAIN = 2;
    public static final int STYLE_QUANTUM_ORBS = 3;
    public static final int STYLE_CYBER_EMBERS = 4;
    public static final int STYLE_FROZEN_SNOW = 5;
    public static final int STYLE_AURORA_WAVE = 6;
    public static final int STYLE_HYPERSPACE_WARP = 7;
    public static final int STYLE_HOLO_HEX_GRID = 8;
    public static final int STYLE_CELESTIAL_GOLD = 9;
    public static final int STYLE_PLASMA_STORM = 10;
    public static final int STYLE_SAKURA_BREEZE = 11;
    public static final int STYLE_SYNTHWAVE_GRID = 12;

    public static final String[] STYLE_NAMES = {
            "None (Normal Background)",
            "Cyber Starfield",
            "Matrix Digital Rain",
            "Floating Quantum Orbs",
            "Cyberpunk Embers",
            "Frosted Snow Crystals",
            "Digital Aurora Wave",
            "Hyperspace Warp Streaks",
            "Holographic Hex Matrix",
            "Golden Celestial Dust",
            "Electric Plasma Storm",
            "Sakura Blossom Breeze",
            "Synthwave Horizon Grid"
    };

    public static final String[] STYLE_DESCRIPTIONS = {
            "Standard background without animated particles",
            "Subtle floating neon stars with soft glow",
            "Downward falling matrix code stream",
            "Smooth ambient quantum orbs drifting across screen",
            "Warm glowing embers floating upwards",
            "Delicate frozen snow crystals falling gently",
            "Digital chromatic aurora wave across the top",
            "Cosmic hyperspace speed streaks with luminous trails",
            "Cyan and violet cybernetic tech nodes drifting in space",
            "Sparkling celestial golden dust dancing in the air",
            "Electrified plasma violet and cyan lightning sparks",
            "Gentle floating sakura blossom petals in wind",
            "Retro synthwave neon pink & cyan grid shimmer"
    };

    public static final String KEY_AMBIENT_SPEED = "key_ambient_bg_speed";
    public static final String KEY_LAST_ACTIVE_STYLE = "key_ambient_bg_last_active_style";
    private static int cachedStyle = -1;
    private static int cachedSpeed = -1;

    public static int getSavedStyle(Context context) {
        if (cachedStyle >= 0) return cachedStyle;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        cachedStyle = sp.getInt(KEY_AMBIENT_BG_STYLE, STYLE_CYBER_STARFIELD);
        return cachedStyle;
    }

    public static void setSavedStyle(Context context, int style) {
        cachedStyle = style;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit().putInt(KEY_AMBIENT_BG_STYLE, style);
        if (style != STYLE_NONE) {
            editor.putInt(KEY_LAST_ACTIVE_STYLE, style);
        }
        editor.apply();
    }

    public static boolean isEnabled(Context context) {
        return getSavedStyle(context) != STYLE_NONE;
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        if (enabled) {
            SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            int last = sp.getInt(KEY_LAST_ACTIVE_STYLE, STYLE_CYBER_STARFIELD);
            if (last == STYLE_NONE) last = STYLE_CYBER_STARFIELD;
            setSavedStyle(context, last);
        } else {
            setSavedStyle(context, STYLE_NONE);
        }
    }

    public static int getSavedSpeed(Context context) {
        if (cachedSpeed > 0) return cachedSpeed;
        if (context == null) return 2;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        cachedSpeed = sp.getInt(KEY_AMBIENT_SPEED, 2);
        return cachedSpeed;
    }

    public static void setSavedSpeed(Context context, int speed) {
        cachedSpeed = Math.max(1, Math.min(3, speed));
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_AMBIENT_SPEED, cachedSpeed).apply();
    }

    public static String getSpeedLabel(Context context) {
        int s = getSavedSpeed(context);
        switch (s) {
            case 1: return "Gentle Motion (0.7x)";
            case 3: return "High Energy (1.6x)";
            case 2:
            default: return "Normal Speed (1.0x)";
        }
    }

    public static int getSavedDensity(Context context) {
        return getSavedSpeed(context);
    }

    public static void setSavedDensity(Context context, int density) {
        setSavedSpeed(context, density);
    }

    public static String getDensityLabel(Context context) {
        return getSpeedLabel(context);
    }
}
