package com.android.modding.tools.helpers;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

public class AnimatedDividerManager {

    private static final String PREF_NAME = "morsalin_app_settings";
    public static final String KEY_DIVIDER_STYLE = "global_animated_divider_style";

    public static final int STYLE_LIGHT_SWEEP_LTR = 0;       // 1. Light Sweep (Left → Right)
    public static final int STYLE_DUAL_INWARD_BEAMS = 1;     // 2. Dual Inward Beams (Colliding Flare)
    public static final int STYLE_CENTER_GLOW = 2;           // 3. Center Glow (Core Pulse)
    public static final int STYLE_PLASMA_COMET = 3;          // 4. Plasma Comet (Sparkling Tail)
    public static final int STYLE_CYBER_GLITCH_SCAN = 4;     // 5. Cyber Glitch Scanner
    public static final int STYLE_QUANTUM_RIPPLE = 5;        // 6. Quantum Ripple (Drop Shockwave)
    public static final int STYLE_ELECTRIC_TESLA_ARC = 6;    // 7. Electric Tesla Arc (Live Sparks)
    public static final int STYLE_COSMIC_HELIX_DNA = 7;      // 8. Cosmic Helix DNA (Swirling Waves) [Upgraded]
    public static final int STYLE_PHOENIX_FIRE_WINGS = 8;    // 9. Phoenix Fire Wings (Pulsing Energy Flare) [Upgraded]
    public static final int STYLE_DUAL_PING_PONG = 9;        // 10. Dual Orb Ping-Pong
    public static final int STYLE_SUPERNOVA_LASER = 10;      // 11. Supernova Laser Burst
    public static final int STYLE_PRISMATIC_DIAMOND = 11;    // 12. Prismatic Diamond Crystal (Refraction Laser) [Upgraded]
    public static final int STYLE_OVERDRIVE_LIGHTNING = 12;  // 13. Overdrive Lightning Storm (Plasma Surge) [Upgraded]

    // Backwards compatibility aliases
    public static final int STYLE_DIGITAL_BINARY_STREAM = STYLE_COSMIC_HELIX_DNA;
    public static final int STYLE_HYPERDRIVE_WARP = STYLE_PHOENIX_FIRE_WINGS;
    public static final int STYLE_AURORA_CYBER_RIBBON = STYLE_PRISMATIC_DIAMOND;
    public static final int STYLE_BREATHING_STARLIGHT_RAIL = STYLE_OVERDRIVE_LIGHTNING;

    public static final int TOTAL_STYLES = 13;

    public static final String[] STYLE_NAMES = {
            "1. Light Sweep (Left → Right)",
            "2. Dual Inward Beams (Colliding Flare)",
            "3. Center Glow (Core Pulse)",
            "4. Plasma Comet (Sparkling Tail)",
            "5. Cyber Glitch Scanner",
            "6. Quantum Ripple (Drop Shockwave)",
            "7. Electric Tesla Arc (Live Sparks)",
            "8. Cosmic Helix Wave (Swirling Energy DNA)",
            "9. Phoenix Flame Surge (Pulsing Energy Flare)",
            "10. Dual Orb Ping-Pong",
            "11. Supernova Laser Burst",
            "12. Prismatic Crystal Horizon (Refraction Laser)",
            "13. Cyber Plasma Liquid Pulse (Surging Wave)"
    };

    public static final String[] STYLE_DESCRIPTIONS = {
            "Smooth luminous beam sweeping left to right",
            "Two energetic light pulses meeting in the center with a flare",
            "Intense luminous glow expanding outward from the center",
            "Radiant plasma comet with smooth glowing tapering tail",
            "High-tech sci-fi scanner bar sweeping with digital micro-hops and cyber flicker",
            "Periodic droplet impulse at center sending high-speed capillary ripple waves outward",
            "High-voltage lightning arc sparking along the rail with jittering micro-branches",
            "Harmonic intertwined continuous double-helix waves dancing like cosmic energy with smooth glowing nodes",
            "Blazing central core spreading magnificent expanding flame wings and surging ripples of light",
            "Two luminous neon orbs bouncing off opposite walls and passing through at center",
            "Central photon charge builds up and unleashes an intense double-sided laser blade eruption",
            "Brilliant prismatic crystal laser glides across, refracting light into vivid diamond facets and shimmering aura",
            "Continuous fluid plasma wave surging back and forth in smooth molten energy pulses"
    };

    public interface OnDividerStyleChangeListener {
        void onDividerStyleChanged(int newStyle);
    }

    private static final List<OnDividerStyleChangeListener> listeners = new ArrayList<>();

    public static synchronized void registerListener(OnDividerStyleChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public static synchronized void unregisterListener(OnDividerStyleChangeListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    public static synchronized void notifyListeners(int newStyle) {
        for (int i = listeners.size() - 1; i >= 0; i--) {
            OnDividerStyleChangeListener l = listeners.get(i);
            if (l != null) {
                l.onDividerStyleChanged(newStyle);
            }
        }
    }

    public static final String KEY_DIVIDER_SPEED = "global_animated_divider_speed";
    public static final String KEY_DIVIDER_ENABLED = "global_animated_divider_enabled";
    public static final String KEY_DIVIDER_COLOR = "global_animated_divider_color";
    public static final String KEY_DIVIDER_GRADIENT_ENABLED = "global_animated_divider_gradient_enabled";

    public static final int DEFAULT_COLOR = 0xFF00E5FF; // Cyber Cyan

    private static volatile boolean sInitialized = false;
    private static volatile int sCachedColor = DEFAULT_COLOR;
    private static volatile boolean sCachedGradientEnabled = false;
    private static volatile int sCachedStyle = STYLE_LIGHT_SWEEP_LTR;
    private static volatile boolean sCachedEnabled = true;
    private static volatile int sCachedSpeed = 1500;

    private static synchronized void ensureInitialized(Context context) {
        if (sInitialized || context == null) return;
        try {
            SharedPreferences sp = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            sCachedColor = sp.getInt(KEY_DIVIDER_COLOR, DEFAULT_COLOR);
            sCachedGradientEnabled = sp.getBoolean(KEY_DIVIDER_GRADIENT_ENABLED, false);
            sCachedStyle = sp.getInt(KEY_DIVIDER_STYLE, STYLE_LIGHT_SWEEP_LTR);
            if (sCachedStyle < 0 || sCachedStyle >= TOTAL_STYLES) sCachedStyle = STYLE_LIGHT_SWEEP_LTR;
            sCachedEnabled = sp.getBoolean(KEY_DIVIDER_ENABLED, true);
            sCachedSpeed = sp.getInt(KEY_DIVIDER_SPEED, 1500);
            sInitialized = true;
        } catch (Exception ignored) {}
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
        sp.edit().putInt(KEY_DIVIDER_COLOR, color).apply();
        notifyListeners(getSavedStyle(context));
    }

    public static boolean isGradientEnabled(Context context) {
        ensureInitialized(context);
        return sCachedGradientEnabled;
    }

    public static void setGradientEnabled(Context context, boolean enabled) {
        sCachedGradientEnabled = enabled;
        sInitialized = true;
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putBoolean(KEY_DIVIDER_GRADIENT_ENABLED, enabled).apply();
        notifyListeners(getSavedStyle(context));
    }

    public static int getSavedStyle(Context context) {
        ensureInitialized(context);
        return sCachedStyle;
    }

    public static void setSavedStyle(Context context, int style) {
        if (style < 0 || style >= TOTAL_STYLES) {
            style = STYLE_LIGHT_SWEEP_LTR;
        }
        sCachedStyle = style;
        sInitialized = true;
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_DIVIDER_STYLE, style).apply();
        notifyListeners(style);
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
        sp.edit().putBoolean(KEY_DIVIDER_ENABLED, enabled).apply();
        notifyListeners(getSavedStyle(context));
    }

    public static int getSavedSpeed(Context context) {
        ensureInitialized(context);
        return sCachedSpeed;
    }

    public static void setSavedSpeed(Context context, int speedMs) {
        int clamped = Math.max(500, Math.min(4000, speedMs));
        sCachedSpeed = clamped;
        sInitialized = true;
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_DIVIDER_SPEED, clamped).apply();
        notifyListeners(getSavedStyle(context));
    }

    public static String getStyleName(int style) {
        if (style >= 0 && style < STYLE_NAMES.length) {
            return STYLE_NAMES[style];
        }
        return STYLE_NAMES[STYLE_LIGHT_SWEEP_LTR];
    }

    public static String getStyleShortName(int style) {
        if (style >= 0 && style < STYLE_NAMES.length) {
            return STYLE_NAMES[style].replaceFirst("^\\d+\\.\\s*", "").split(" \\(")[0];
        }
        return "Light Sweep";
    }

    public static String getStyleDescription(int style) {
        if (style >= 0 && style < STYLE_DESCRIPTIONS.length) {
            return STYLE_DESCRIPTIONS[style];
        }
        return "";
    }
}
