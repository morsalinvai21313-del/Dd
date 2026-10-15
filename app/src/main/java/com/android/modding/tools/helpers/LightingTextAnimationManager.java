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
            "Hot neon magenta, ultraviolet, vivid aquamarine, and cyberpunk neon pink",
            "Luminous turquoise ice, spring emerald, deep oceanic cyan, and mint laser",
            "Phosphor lime, high-tech cyber green, mint flare, and electric jade stream",
            "Solar white core, sunburst gold, molten lava orange, and blazing crimson",
            "Stellar magenta, cosmic violet, royal indigo blue, and celestial cyan nebula",
            "Pure diamond crystal white, glacial cyan, lavender lilac, and arctic ice blue",
            "High-voltage neon lemon, laser turquoise, hot magenta, and electric lime plasma",
            "Ultra high-saturation full chromatic spectral prism rainbow wave",
            "Blazing flame gold, volcanic crimson, deep ruby fire, and amber ember glow",
            "Deep oceanic abyss blue, glowing bioluminescent mint, and electric aqua cyan",
            "Pastel blossom pink, neon rose, warm coral peach, and radiant petal white",
            "Faceted crystal cyan, emerald prism laser, royal amethyst, and diamond white"
    };

    // Color definitions for each of the 14 styles (4 to 7 vibrant colors each)
    private static final int[][] STYLE_COLORS = {
            // 1. Cyber Neon Pulse
            new int[]{0xFF00F5FF, 0xFF0066FF, 0xFFFFFFFF, 0xFF00D4FF, 0xFF00F5FF},
            // 2. Royal Sunset Flare
            new int[]{0xFFFFD600, 0xFFFF9100, 0xFFFF3D00, 0xFFFF007F, 0xFFFFD600},
            // 3. Synthwave Cyberpunk
            new int[]{0xFFFF007F, 0xFF9D4EDD, 0xFF00F5D4, 0xFF7928CA, 0xFFFF007F},
            // 4. Mystic Aurora Borealis
            new int[]{0xFF00F5D4, 0xFF00E676, 0xFF00B4D8, 0xFF69F0AE, 0xFF00F5D4},
            // 5. Matrix Terminal Jade
            new int[]{0xFF39FF14, 0xFF00E676, 0xFF00FFAA, 0xFF76FF03, 0xFF39FF14},
            // 6. Supernova Solar Flare
            new int[]{0xFFFFFFFF, 0xFFFFD700, 0xFFFF6A00, 0xFFFF1744, 0xFFFF6A00},
            // 7. Deep Space Nebula
            new int[]{0xFFD946EF, 0xFF8B5CF6, 0xFF3B82F6, 0xFF06B6D4, 0xFFD946EF},
            // 8. Arctic Diamond Prism
            new int[]{0xFFFFFFFF, 0xFF00E5FF, 0xFFC084FC, 0xFF93C5FD, 0xFFFFFFFF},
            // 9. Hyper-Voltage Plasma
            new int[]{0xFFFFFF00, 0xFF00FFFF, 0xFFFF0080, 0xFF00FF66, 0xFFFFFF00},
            // 10. Chromatic Rainbow
            new int[]{0xFFFF0055, 0xFFFF7700, 0xFFFFEA00, 0xFF00FF66, 0xFF00E5FF, 0xFF9900FF, 0xFFFF0055},
            // 11. Molten Phoenix Blaze
            new int[]{0xFFFFD000, 0xFFFF1E00, 0xFFD00000, 0xFFFF9500, 0xFFFFD000},
            // 12. Bioluminescent Abyss
            new int[]{0xFF0048BA, 0xFF00FFA3, 0xFF00E5FF, 0xFF3A0CA3, 0xFF00FFA3},
            // 13. Neon Sakura Blossom
            new int[]{0xFFFF85A2, 0xFFFF3385, 0xFFFFB4A2, 0xFFFFFFFF, 0xFFFF85A2},
            // 14. Prismatic Diamond Core
            new int[]{0xFF00F0FF, 0xFF00FF87, 0xFF7928CA, 0xFFFFFFFF, 0xFF00F0FF}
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

    public static int getSavedStyle(Context context) {
        if (context == null) return STYLE_CYBER_NEON;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        int style = sp.getInt(KEY_LIGHTING_STYLE, STYLE_CYBER_NEON);
        if (style < 0 || style >= TOTAL_STYLES) {
            style = STYLE_CYBER_NEON;
        }
        return style;
    }

    public static void setSavedStyle(Context context, int style) {
        if (context == null) return;
        if (style < 0 || style >= TOTAL_STYLES) {
            style = STYLE_CYBER_NEON;
        }
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_LIGHTING_STYLE, style).apply();
        notifyListeners(style, isEnabled(context));
    }

    public static boolean isEnabled(Context context) {
        if (context == null) return false;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getBoolean(KEY_LIGHTING_ENABLED, false);
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putBoolean(KEY_LIGHTING_ENABLED, enabled).apply();
        notifyListeners(getSavedStyle(context), enabled);
    }

    public static boolean isGradientEnabled(Context context) {
        if (context == null) return true;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getBoolean(KEY_LIGHTING_GRADIENT, true);
    }

    public static void setGradientEnabled(Context context, boolean enabled) {
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putBoolean(KEY_LIGHTING_GRADIENT, enabled).apply();
        notifyListeners(getSavedStyle(context), isEnabled(context));
    }

    public static int getSavedColor(Context context) {
        if (context == null) return 0xFF00E5FF;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getInt(KEY_LIGHTING_COLOR, 0xFF00E5FF);
    }

    public static void setSavedColor(Context context, int color) {
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_LIGHTING_COLOR, color).apply();
        notifyListeners(getSavedStyle(context), isEnabled(context));
    }

    public static int getSavedSpeed(Context context) {
        if (context == null) return 1800;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getInt(KEY_LIGHTING_SPEED, 1800);
    }

    public static void setSavedSpeed(Context context, int speedMs) {
        if (context == null) return;
        int clamped = Math.max(600, Math.min(4500, speedMs));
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
