package com.android.modding.tools.helpers;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

import java.util.ArrayList;
import java.util.List;

/**
 * Manager for the "Animation View Lighting Text" feature.
 * Provides 14 distinct, ultra-vibrant multi-color flowing gradient animations for text across the app,
 * along with custom color selection and flowing gradient controls.
 */
public class LightingTextAnimationManager {

    private static final String PREF_NAME = "morsalin_app_settings";
    public static final String KEY_LIGHTING_STYLE = "global_lighting_text_style";
    public static final String KEY_LIGHTING_ENABLED = "global_lighting_text_enabled";
    public static final String KEY_LIGHTING_SPEED = "global_lighting_text_speed";
    public static final String KEY_LIGHTING_GRADIENT = "global_lighting_text_gradient_enabled";
    public static final String KEY_LIGHTING_COLOR = "global_lighting_text_color";

    public static final int STYLE_CYBER_NEON = 0;        // 1. Cyber Neon Pulse
    public static final int STYLE_GOLDEN_SUNSET = 1;     // 2. Royal Sunset Flare
    public static final int STYLE_SYNTHWAVE = 2;         // 3. Synthwave Cyberpunk
    public static final int STYLE_AURORA_BOREALIS = 3;   // 4. Mystic Aurora Borealis
    public static final int STYLE_TOXIC_MATRIX = 4;      // 5. Matrix Terminal Jade
    public static final int STYLE_SUPERNOVA = 5;         // 6. Supernova Solar Flare
    public static final int STYLE_DEEP_NEBULA = 6;       // 7. Deep Space Nebula
    public static final int STYLE_ICE_CRYSTAL = 7;       // 8. Arctic Diamond Prism
    public static final int STYLE_ELECTRIC_PLASMA = 8;   // 9. Hyper-Voltage Plasma
    public static final int STYLE_RAINBOW_STREAM = 9;    // 10. Chromatic Rainbow
    public static final int STYLE_PHOENIX_FIRE = 10;     // 11. Molten Phoenix Blaze
    public static final int STYLE_BIOLUMINESCENT = 11;   // 12. Bioluminescent Abyss
    public static final int STYLE_NEON_SAKURA = 12;      // 13. Neon Sakura Blossom
    public static final int STYLE_PRISMATIC_CORE = 13;   // 14. Prismatic Diamond Core

    public static final int TOTAL_STYLES = 14;

    public static final String[] STYLE_NAMES = {
            "1. Cyber Neon Pulse",
            "2. Royal Sunset Flare",
            "3. Synthwave Cyberpunk",
            "4. Mystic Aurora Borealis",
            "5. Matrix Terminal Jade",
            "6. Supernova Solar Flare",
            "7. Deep Space Nebula",
            "8. Arctic Diamond Prism",
            "9. Hyper-Voltage Plasma",
            "10. Chromatic Rainbow",
            "11. Molten Phoenix Blaze",
            "12. Bioluminescent Abyss",
            "13. Neon Sakura Blossom",
            "14. Prismatic Diamond Core"
    };

    public static final String[] STYLE_DESCRIPTIONS = {
            "Laser cyan, electric blue, pure starlight white, and radiant azure",
            "Warm molten gold, amber honey, flaming coral, and neon magenta flare",
            "White flare, neon hot pink, cyber ultraviolet, and electric purple stream",
            "White flare, luminous turquoise cyan, vivid emerald, and deep oceanic teal",
            "White flare, toxic high-tech lime, matrix jade, and dark emerald stream",
            "Solar white core, sunburst gold, molten lava orange, and blazing crimson",
            "White flare, cosmic magenta, electric violet, and deep midnight nebula",
            "White diamond flare, glacial ice cyan, sky blue, and deep sapphire",
            "White flare, high-voltage electric lemon, laser lime, and amber plasma",
            "White flare with full chromatic spectral prism rainbow wave",
            "White flare, blazing molten gold, volcanic scarlet, and charcoal ruby fire",
            "White flare, glowing aqua mint, oceanic cyan, and deep abyssal navy",
            "White flare, vivid sakura pink, hot neon rose, and royal plum glow",
            "White diamond flare, crystal cyan, laser emerald, and royal amethyst"
    };

    // Color definitions for each of the 14 styles (Style 1 and 2 preserved; Styles 3-14 adopt the flowing flare motion of Style 6 with distinct color palettes)
    private static final int[][] STYLE_COLORS = {
            // 1. Cyber Neon Pulse (Preserved)
            new int[]{0xFF00F5FF, 0xFF0066FF, 0xFFFFFFFF, 0xFF00D4FF, 0xFF00F5FF},
            // 2. Royal Sunset Flare (Preserved)
            new int[]{0xFFFFD600, 0xFFFF9100, 0xFFFF3D00, 0xFFFF007F, 0xFFFFD600},
            // 3. Synthwave Cyberpunk (Flowing flare)
            new int[]{0xFFFFFFFF, 0xFFFF007F, 0xFFB026FF, 0xFF6200EA, 0xFFB026FF},
            // 4. Mystic Aurora Borealis (Flowing flare)
            new int[]{0xFFFFFFFF, 0xFF00F5D4, 0xFF00E676, 0xFF007791, 0xFF00E676},
            // 5. Matrix Terminal Jade (Flowing flare)
            new int[]{0xFFFFFFFF, 0xFF39FF14, 0xFF00E676, 0xFF005018, 0xFF00E676},
            // 6. Supernova Solar Flare (Reference travelling flare)
            new int[]{0xFFFFFFFF, 0xFFFFD700, 0xFFFF6A00, 0xFFFF1744, 0xFFFF6A00},
            // 7. Deep Space Nebula (Flowing flare)
            new int[]{0xFFFFFFFF, 0xFFD946EF, 0xFF8B5CF6, 0xFF1E1B4B, 0xFF8B5CF6},
            // 8. Arctic Diamond Prism (Flowing flare)
            new int[]{0xFFFFFFFF, 0xFF00E5FF, 0xFF60A5FA, 0xFF1E40AF, 0xFF60A5FA},
            // 9. Hyper-Voltage Plasma (Flowing flare)
            new int[]{0xFFFFFFFF, 0xFFFFFF00, 0xFF76FF03, 0xFFFF9100, 0xFF76FF03},
            // 10. Chromatic Rainbow (Flowing flare)
            new int[]{0xFFFFFFFF, 0xFFFF0055, 0xFFFFEA00, 0xFF00FF66, 0xFF00E5FF, 0xFF9900FF, 0xFFFF0055},
            // 11. Molten Phoenix Blaze (Flowing flare)
            new int[]{0xFFFFFFFF, 0xFFFFD000, 0xFFFF1E00, 0xFF7A0000, 0xFFFF1E00},
            // 12. Bioluminescent Abyss (Flowing flare)
            new int[]{0xFFFFFFFF, 0xFF00FFA3, 0xFF00B4D8, 0xFF03045E, 0xFF00B4D8},
            // 13. Neon Sakura Blossom (Flowing flare)
            new int[]{0xFFFFFFFF, 0xFFFF69B4, 0xFFFF1493, 0xFF6A0572, 0xFFFF1493},
            // 14. Prismatic Diamond Core (Flowing flare)
            new int[]{0xFFFFFFFF, 0xFF00F0FF, 0xFF00FF87, 0xFF581C87, 0xFF00FF87}
    };

    public interface OnLightingStyleChangeListener {
        void onLightingStyleChanged(int newStyle, boolean isEnabled);
    }

    private static final List<OnLightingStyleChangeListener> listeners = new ArrayList<>();

    public static synchronized void registerListener(OnLightingStyleChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public static synchronized void unregisterListener(OnLightingStyleChangeListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    public static synchronized void notifyListeners(int newStyle, boolean isEnabled) {
        for (int i = listeners.size() - 1; i >= 0; i--) {
            OnLightingStyleChangeListener l = listeners.get(i);
            if (l != null) {
                try {
                    l.onLightingStyleChanged(newStyle, isEnabled);
                } catch (Exception ignored) {}
            }
        }
    }

    private static volatile boolean sInitialized = false;
    private static volatile int sCachedStyle = STYLE_CYBER_NEON;
    private static volatile boolean sCachedEnabled = false;
    private static volatile boolean sCachedGradient = true;
    private static volatile int sCachedColor = 0xFF00E5FF;
    private static volatile int sCachedSpeed = 1800;

    private static synchronized void ensureInitialized(Context context) {
        if (sInitialized || context == null) return;
        try {
            SharedPreferences sp = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            sCachedStyle = sp.getInt(KEY_LIGHTING_STYLE, STYLE_CYBER_NEON);
            if (sCachedStyle < 0 || sCachedStyle >= TOTAL_STYLES) sCachedStyle = STYLE_CYBER_NEON;
            sCachedEnabled = sp.getBoolean(KEY_LIGHTING_ENABLED, false);
            sCachedGradient = sp.getBoolean(KEY_LIGHTING_GRADIENT, true);
            sCachedColor = sp.getInt(KEY_LIGHTING_COLOR, 0xFF00E5FF);
            sCachedSpeed = sp.getInt(KEY_LIGHTING_SPEED, 1800);
            sInitialized = true;
        } catch (Exception ignored) {}
    }

    public static int getSavedStyle(Context context) {
        ensureInitialized(context);
        return sCachedStyle;
    }

    public static void setSavedStyle(Context context, int style) {
        if (style < 0 || style >= TOTAL_STYLES) {
            style = STYLE_CYBER_NEON;
        }
        sCachedStyle = style;
        sInitialized = true;
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_LIGHTING_STYLE, style).apply();
        notifyListeners(style, isEnabled(context));
    }

    public static boolean isEnabled(Context context) {
        ensureInitialized(context);
        return sCachedEnabled;
    }

    public static void setEnabled(Context context, boolean enabled) {
        sCachedEnabled = enabled;
        sInitialized = true;
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putBoolean(KEY_LIGHTING_ENABLED, enabled).apply();
        notifyListeners(getSavedStyle(context), enabled);
    }

    public static boolean isGradientEnabled(Context context) {
        ensureInitialized(context);
        return sCachedGradient;
    }

    public static void setGradientEnabled(Context context, boolean enabled) {
        sCachedGradient = enabled;
        sInitialized = true;
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putBoolean(KEY_LIGHTING_GRADIENT, enabled).apply();
        notifyListeners(getSavedStyle(context), isEnabled(context));
    }

    public static int getSavedColor(Context context) {
        ensureInitialized(context);
        return sCachedColor;
    }

    public static void setSavedColor(Context context, int color) {
        sCachedColor = color;
        sInitialized = true;
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_LIGHTING_COLOR, color).apply();
        notifyListeners(getSavedStyle(context), isEnabled(context));
    }

    public static int getSavedSpeed(Context context) {
        ensureInitialized(context);
        return sCachedSpeed;
    }

    public static void setSavedSpeed(Context context, int speedMs) {
        int clamped = Math.max(600, Math.min(4500, speedMs));
        sCachedSpeed = clamped;
        sInitialized = true;
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_LIGHTING_SPEED, clamped).apply();
        notifyListeners(getSavedStyle(context), isEnabled(context));
    }

    public static int[] getColorsForStyle(int style) {
        if (style >= 0 && style < STYLE_COLORS.length) {
            return STYLE_COLORS[style];
        }
        return STYLE_COLORS[STYLE_CYBER_NEON];
    }

    public static int[] getColorsForStyle(int style, Context context) {
        if (context != null && !isGradientEnabled(context)) {
            int base = getSavedColor(context);
            int highlight = lightenColor(base, 0.45f);
            return new int[]{base, highlight, 0xFFFFFFFF, highlight, base};
        }
        return getColorsForStyle(style);
    }

    private static int lightenColor(int color, float fraction) {
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);
        r = Math.min(255, (int) (r + (255 - r) * fraction));
        g = Math.min(255, (int) (g + (255 - g) * fraction));
        b = Math.min(255, (int) (b + (255 - b) * fraction));
        return Color.rgb(r, g, b);
    }

    public static String getStyleName(int style) {
        if (style >= 0 && style < STYLE_NAMES.length) {
            return STYLE_NAMES[style];
        }
        return STYLE_NAMES[STYLE_CYBER_NEON];
    }

    public static String getStyleDescription(int style) {
        if (style >= 0 && style < STYLE_DESCRIPTIONS.length) {
            return STYLE_DESCRIPTIONS[style];
        }
        return "";
    }
}
