package com.android.modding.tools.helpers;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Universal Conversion Visual Animation Manager.
 * Manages 17 built-in Hacking & Cinematic Visual Animations for any conversion
 * workflow across the app, plus user-created custom visual animations and shuffle modes.
 */
public class ConverterAnimationManager {

    private static final String PREF_NAME = "morsalin_converter_anim_prefs";
    private static final String KEY_SELECTED_CONV_ANIM = "selected_conv_anim_id";
    private static final String KEY_CONV_SHUFFLE_MODE = "conv_anim_shuffle_mode";
    private static final String KEY_CUSTOM_CONV_ANIMS = "custom_conv_anims_json";

    public static final int SHUFFLE_OFF = 0;
    public static final int SHUFFLE_ALL = 1;
    public static final int SHUFFLE_HACKING = 2;
    public static final int SHUFFLE_CINEMATIC = 3;

    public static final String CAT_HACKING = "HACKING";
    public static final String CAT_CINEMATIC = "CINEMATIC";
    public static final String CAT_CUSTOM = "CUSTOM";

    // 17 Visual Engine IDs (0 to 16)
    public static final int ENGINE_QUANTUM_REACTOR = 0;
    public static final int ENGINE_MATRIX_RAIN = 1;
    public static final int ENGINE_NEURAL_SYNAPSE = 2;
    public static final int ENGINE_REDTEAM_EXPLOIT = 3;
    public static final int ENGINE_BLACKHOLE_SINGULARITY = 4;
    public static final int ENGINE_CYBERPUNK_GLITCH = 5;
    public static final int ENGINE_DNA_HELIX = 6;
    public static final int ENGINE_TESLA_LIGHTNING = 7;
    public static final int ENGINE_ORBITAL_RADAR = 8;
    public static final int ENGINE_4D_TESSERACT = 9;
    public static final int ENGINE_HYPERSPACE_WARP = 10;
    public static final int ENGINE_SAMURAI_KATANA = 11;
    public static final int ENGINE_MYSTIC_MANDALA = 12;
    public static final int ENGINE_JARVIS_HUD = 13;
    public static final int ENGINE_SUPERNOVA_PULSAR = 14;
    public static final int ENGINE_SYNTHWAVE_SPECTRUM = 15;
    public static final int ENGINE_CRYSTAL_PRISM = 16;

    // Color Palettes
    public static final int PALETTE_SIGNATURE = 0;
    public static final int PALETTE_CYBER_NEON = 1;
    public static final int PALETTE_MATRIX_GREEN = 2;
    public static final int PALETTE_RED_OVERDRIVE = 3;
    public static final int PALETTE_QUANTUM_VIOLET = 4;
    public static final int PALETTE_SOLAR_GOLD = 5;

    private static final Random RANDOM = new Random();

    public static class ConverterAnimItem {
        public final String id;
        public final String name;
        public final String description;
        public final String category;
        public final String headerBanner;
        public final int engineType;
        public final int paletteType;
        public final boolean overdriveParticles;
        public final boolean isCustom;

        public ConverterAnimItem(String id, String name, String description, String category,
                                 String headerBanner, int engineType, int paletteType,
                                 boolean overdriveParticles, boolean isCustom) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.category = category;
            this.headerBanner = headerBanner;
            this.engineType = engineType;
            this.paletteType = paletteType;
            this.overdriveParticles = overdriveParticles;
            this.isCustom = isCustom;
        }
    }

    private static final List<ConverterAnimItem> BUILTIN_LIST = new ArrayList<>();

    static {
        BUILTIN_LIST.add(new ConverterAnimItem(
                "conv_quantum_reactor",
                "1. Quantum Core Reactor",
                "Dual live-scanning holographic terminals, curved Bezier streams & counter-rotating plasma core",
                CAT_CINEMATIC,
                "⚡ QUANTUM CORE CONVERSION ENGINE ⚡",
                ENGINE_QUANTUM_REACTOR,
                PALETTE_SIGNATURE,
                false,
                false
        ));

        BUILTIN_LIST.add(new ConverterAnimItem(
                "conv_matrix_rain",
                "2. Matrix Digital Breach (Hacker Rain)",
                "Cascading green phosphor digital code rain, [ROOT@SYSTEM]# hacker consoles & decryption shield",
                CAT_HACKING,
                "💻 MATRIX DIGITAL BREACH ENGINE 💻",
                ENGINE_MATRIX_RAIN,
                PALETTE_SIGNATURE,
                true,
                false
        ));

        BUILTIN_LIST.add(new ConverterAnimItem(
                "conv_neural_synapse",
                "3. AI Neural Synapse Cortex",
                "4-layer 3D neural network brain mesh firing high-speed electric axon pulses across data nodes",
                CAT_CINEMATIC,
                "🧠 NEURAL SYNAPSE CORTEX ENGINE 🧠",
                ENGINE_NEURAL_SYNAPSE,
                PALETTE_SIGNATURE,
                false,
                false
        ));

        BUILTIN_LIST.add(new ConverterAnimItem(
                "conv_redteam_exploit",
                "4. Red-Team Rootkit Exploit (DarkNet CLI)",
                "Live scrolling 0x7FFF hex memory dump, brute-force cipher vault tumblers & tactical exploit HUD",
                CAT_HACKING,
                "🔓 RED-TEAM ROOTKIT INJECTOR 🔓",
                ENGINE_REDTEAM_EXPLOIT,
                PALETTE_SIGNATURE,
                true,
                false
        ));

        BUILTIN_LIST.add(new ConverterAnimItem(
                "conv_blackhole_singularity",
                "5. Gargantua Singularity Vortex",
                "Relativistic gravitational accretion disk pulling source streams into the event horizon with plasma jets",
                CAT_CINEMATIC,
                "🌌 GARGANTUA SINGULARITY VORTEX 🌌",
                ENGINE_BLACKHOLE_SINGULARITY,
                PALETTE_SIGNATURE,
                true,
                false
        ));

        BUILTIN_LIST.add(new ConverterAnimItem(
                "conv_cyberpunk_glitch",
                "6. Night City Cyberdeck Glitch",
                "Chromatic aberration RGB glitch bars, BD E9 1C 55 breach protocol matrix & tactical yellow/cyan HUD",
                CAT_HACKING,
                "👾 CYBERDECK BREACH PROTOCOL v4.02 👾",
                ENGINE_CYBERPUNK_GLITCH,
                PALETTE_SIGNATURE,
                true,
                false
        ));

        BUILTIN_LIST.add(new ConverterAnimItem(
                "conv_dna_helix",
                "7. Bio-Digital DNA Double Helix",
                "3D rotating intertwined DNA double-helix strand with nucleotide data rungs & laser splice beam",
                CAT_CINEMATIC,
                "🧬 BIO-DIGITAL DNA HELIX SPLICER 🧬",
                ENGINE_DNA_HELIX,
                PALETTE_SIGNATURE,
                false,
                false
        ));

        BUILTIN_LIST.add(new ConverterAnimItem(
                "conv_tesla_lightning",
                "8. High-Voltage Tesla Arc Storm",
                "Procedural multi-branched fractal lightning bolts arcing between terminals & a central plasma globe",
                CAT_CINEMATIC,
                "⚡ HIGH-VOLTAGE TESLA PLASMA ENGINE ⚡",
                ENGINE_TESLA_LIGHTNING,
                PALETTE_SIGNATURE,
                true,
                false
        ));

        BUILTIN_LIST.add(new ConverterAnimItem(
                "conv_orbital_radar",
                "9. Orbital Satellite & Tactical Radar",
                "360° phosphor radar sweep with target lock-on reticles, orbital ion cannon & waveform oscilloscopes",
                CAT_HACKING,
                "🛰️ ORBITAL TACTICAL RADAR UPLINK 🛰️",
                ENGINE_ORBITAL_RADAR,
                PALETTE_SIGNATURE,
                false,
                false
        ));

        BUILTIN_LIST.add(new ConverterAnimItem(
                "conv_4d_tesseract",
                "10. 4D Hypercube Tesseract",
                "Real-time 3D/4D rotating wireframe Tesseract projection with laser planes & orbital data rings",
                CAT_CINEMATIC,
                "🧊 4D HYPERCUBE TESSERACT PROJECTOR 🧊",
                ENGINE_4D_TESSERACT,
                PALETTE_SIGNATURE,
                false,
                false
        ));

        BUILTIN_LIST.add(new ConverterAnimItem(
                "conv_hyperspace_warp",
                "11. Hyperspace Warp Tunnel",
                "3D radial starfield & neon light-streaks flying through expanding octagonal quantum warp gates",
                CAT_CINEMATIC,
                "🚀 HYPERSPACE QUANTUM WARP TUNNEL 🚀",
                ENGINE_HYPERSPACE_WARP,
                PALETTE_SIGNATURE,
                true,
                false
        ));

        BUILTIN_LIST.add(new ConverterAnimItem(
                "conv_samurai_katana",
                "12. Cyber Ronin Katana Matrix",
                "High-velocity crisscrossing neon katana laser slashes crystallizing data blocks into glowing shards",
                CAT_HACKING,
                "⚔️ CYBER RONIN KATANA BLADE ENGINE ⚔️",
                ENGINE_SAMURAI_KATANA,
                PALETTE_SIGNATURE,
                true,
                false
        ));

        BUILTIN_LIST.add(new ConverterAnimItem(
                "conv_mystic_mandala",
                "13. Mystic Eldritch Mandala Portal",
                "Rotating fiery golden sacred-geometry magic circles, inscribed hexagrams & glowing portal embers",
                CAT_CINEMATIC,
                "🔮 MYSTIC ELDRITCH MANDALA PORTAL 🔮",
                ENGINE_MYSTIC_MANDALA,
                PALETTE_SIGNATURE,
                true,
                false
        ));

        BUILTIN_LIST.add(new ConverterAnimItem(
                "conv_jarvis_hud",
                "14. Holographic Mech Armor OS HUD",
                "Multi-layer arc-reactor telemetry gauges, rotating iris blades & 3D holographic HUD callouts",
                CAT_CINEMATIC,
                "🤖 HOLOGRAPHIC MECH ARMOR OS HUD 🤖",
                ENGINE_JARVIS_HUD,
                PALETTE_SIGNATURE,
                false,
                false
        ));

        BUILTIN_LIST.add(new ConverterAnimItem(
                "conv_supernova_pulsar",
                "15. Cosmic Supernova Pulsar",
                "Blazing stellar corona with solar plasma loops, twin sweeping pulsar gamma-ray beams & nebula waves",
                CAT_CINEMATIC,
                "☀️ COSMIC SUPERNOVA PULSAR CORE ☀️",
                ENGINE_SUPERNOVA_PULSAR,
                PALETTE_SIGNATURE,
                true,
                false
        ));

        BUILTIN_LIST.add(new ConverterAnimItem(
                "conv_synthwave_spectrum",
                "16. Synthwave Liquid Audio Spectrum",
                "Mirrored 28-band neon equalizer bars, flowing harmonic sine ribbons & retro-futuristic cyber sun",
                CAT_CINEMATIC,
                "🌊 SYNTHWAVE LIQUID SPECTRUM ENGINE 🌊",
                ENGINE_SYNTHWAVE_SPECTRUM,
                PALETTE_SIGNATURE,
                false,
                false
        ));

        BUILTIN_LIST.add(new ConverterAnimItem(
                "conv_crystal_prism",
                "17. Quantum Crystal Prism Refraction",
                "Rotating 3D optical glass prism splitting a white-hot laser beam into a 7-band rainbow neon spectrum",
                CAT_CINEMATIC,
                "💎 QUANTUM CRYSTAL PRISM OPTICS 💎",
                ENGINE_CRYSTAL_PRISM,
                PALETTE_SIGNATURE,
                true,
                false
        ));
    }

    public static List<ConverterAnimItem> getBuiltInAnimations() {
        return BUILTIN_LIST;
    }

    public static List<ConverterAnimItem> getAllAnimations(Context context) {
        List<ConverterAnimItem> all = new ArrayList<>(BUILTIN_LIST);
        if (context != null) {
            all.addAll(getCustomAnimations(context));
        }
        return all;
    }

    public static List<ConverterAnimItem> getCustomAnimations(Context context) {
        List<ConverterAnimItem> list = new ArrayList<>();
        if (context == null) return list;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String raw = sp.getString(KEY_CUSTOM_CONV_ANIMS, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                String id = obj.optString("id", "custom_conv_" + i);
                String name = obj.optString("name", "Custom Cyber FX");
                int engine = obj.optInt("engineType", ENGINE_MATRIX_RAIN);
                int palette = obj.optInt("paletteType", PALETTE_CYBER_NEON);
                boolean overdrive = obj.optBoolean("overdrive", true);
                String engineLabel = getEngineShortName(engine);
                String paletteLabel = getPaletteShortName(palette);
                String desc = "Custom Studio: " + engineLabel + " • " + paletteLabel
                        + (overdrive ? " • Overdrive FX" : "");
                list.add(new ConverterAnimItem(
                        id,
                        "★ " + name,
                        desc,
                        CAT_CUSTOM,
                        "⚡ " + name.toUpperCase() + " ENGINE ⚡",
                        engine,
                        palette,
                        overdrive,
                        true
                ));
            }
        } catch (Exception ignored) {}
        return list;
    }

    public static ConverterAnimItem createCustomAnimation(
            Context context, String customName, int engineType, int paletteType, boolean overdrive) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String raw = sp.getString(KEY_CUSTOM_CONV_ANIMS, "[]");
        String newId = "custom_conv_" + System.currentTimeMillis();
        try {
            JSONArray arr = new JSONArray(raw);
            JSONObject obj = new JSONObject();
            obj.put("id", newId);
            obj.put("name", customName);
            obj.put("engineType", engineType);
            obj.put("paletteType", paletteType);
            obj.put("overdrive", overdrive);
            arr.put(obj);
            sp.edit()
                    .putString(KEY_CUSTOM_CONV_ANIMS, arr.toString())
                    .putString(KEY_SELECTED_CONV_ANIM, newId)
                    .putInt(KEY_CONV_SHUFFLE_MODE, SHUFFLE_OFF)
                    .apply();
        } catch (Exception ignored) {}
        return getSelectedAnimation(context);
    }

    public static void deleteCustomAnimation(Context context, String customId) {
        if (context == null || customId == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String raw = sp.getString(KEY_CUSTOM_CONV_ANIMS, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            JSONArray updated = new JSONArray();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                if (!customId.equals(obj.optString("id"))) {
                    updated.put(obj);
                }
            }
            SharedPreferences.Editor editor = sp.edit().putString(KEY_CUSTOM_CONV_ANIMS, updated.toString());
            if (customId.equals(sp.getString(KEY_SELECTED_CONV_ANIM, ""))) {
                editor.putString(KEY_SELECTED_CONV_ANIM, "conv_quantum_reactor");
            }
            editor.apply();
        } catch (Exception ignored) {}
    }

    public static ConverterAnimItem getSelectedAnimation(Context context) {
        if (context == null) return BUILTIN_LIST.get(0);
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String id = sp.getString(KEY_SELECTED_CONV_ANIM, "conv_quantum_reactor");
        for (ConverterAnimItem item : getAllAnimations(context)) {
            if (item.id.equals(id)) {
                return item;
            }
        }
        return BUILTIN_LIST.get(0);
    }

    public static void setSelectedAnimation(Context context, String animId) {
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_SELECTED_CONV_ANIM, animId).apply();
    }

    public static int getShuffleMode(Context context) {
        if (context == null) return SHUFFLE_OFF;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getInt(KEY_CONV_SHUFFLE_MODE, SHUFFLE_OFF);
    }

    public static void setShuffleMode(Context context, int mode) {
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_CONV_SHUFFLE_MODE, mode).apply();
    }

    public static ConverterAnimItem resolveAnimationForConversion(Context context) {
        if (context == null) return BUILTIN_LIST.get(0);
        int shuffle = getShuffleMode(context);
        List<ConverterAnimItem> all = getAllAnimations(context);
        if (shuffle == SHUFFLE_ALL && !all.isEmpty()) {
            return all.get(RANDOM.nextInt(all.size()));
        } else if (shuffle == SHUFFLE_HACKING) {
            List<ConverterAnimItem> pool = new ArrayList<>();
            for (ConverterAnimItem item : all) {
                if (CAT_HACKING.equals(item.category) || item.isCustom) {
                    pool.add(item);
                }
            }
            if (!pool.isEmpty()) return pool.get(RANDOM.nextInt(pool.size()));
        } else if (shuffle == SHUFFLE_CINEMATIC) {
            List<ConverterAnimItem> pool = new ArrayList<>();
            for (ConverterAnimItem item : all) {
                if (CAT_CINEMATIC.equals(item.category) || item.isCustom) {
                    pool.add(item);
                }
            }
            if (!pool.isEmpty()) return pool.get(RANDOM.nextInt(pool.size()));
        }
        return getSelectedAnimation(context);
    }

    public static void resetToDefault(Context context) {
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit()
                .putString(KEY_SELECTED_CONV_ANIM, "conv_quantum_reactor")
                .putInt(KEY_CONV_SHUFFLE_MODE, SHUFFLE_OFF)
                .apply();
    }

    public static String getEngineShortName(int engineType) {
        switch (engineType) {
            case ENGINE_QUANTUM_REACTOR: return "Quantum Reactor";
            case ENGINE_MATRIX_RAIN: return "Matrix Breach Rain";
            case ENGINE_NEURAL_SYNAPSE: return "AI Neural Cortex";
            case ENGINE_REDTEAM_EXPLOIT: return "Red-Team Rootkit CLI";
            case ENGINE_BLACKHOLE_SINGULARITY: return "Gargantua Singularity";
            case ENGINE_CYBERPUNK_GLITCH: return "Cyberdeck RGB Glitch";
            case ENGINE_DNA_HELIX: return "3D DNA Double Helix";
            case ENGINE_TESLA_LIGHTNING: return "Tesla Plasma Lightning";
            case ENGINE_ORBITAL_RADAR: return "Orbital Radar HUD";
            case ENGINE_4D_TESSERACT: return "4D Hypercube Tesseract";
            case ENGINE_HYPERSPACE_WARP: return "Hyperspace Warp Gate";
            case ENGINE_SAMURAI_KATANA: return "Cyber Ronin Katana";
            case ENGINE_MYSTIC_MANDALA: return "Mystic Eldritch Mandala";
            case ENGINE_JARVIS_HUD: return "Mech Armor OS HUD";
            case ENGINE_SUPERNOVA_PULSAR: return "Cosmic Supernova Pulsar";
            case ENGINE_SYNTHWAVE_SPECTRUM: return "Synthwave Audio Spectrum";
            case ENGINE_CRYSTAL_PRISM: return "Quantum Crystal Prism";
            default: return "Quantum Reactor";
        }
    }

    public static String getPaletteShortName(int paletteType) {
        switch (paletteType) {
            case PALETTE_SIGNATURE: return "Signature Theme";
            case PALETTE_CYBER_NEON: return "Cyber Cyan & Magenta";
            case PALETTE_MATRIX_GREEN: return "Matrix Hacker Green";
            case PALETTE_RED_OVERDRIVE: return "Crimson Red & Gold";
            case PALETTE_QUANTUM_VIOLET: return "Ultraviolet & Ice";
            case PALETTE_SOLAR_GOLD: return "Solar Supernova Gold";
            default: return "Signature Theme";
        }
    }
}
