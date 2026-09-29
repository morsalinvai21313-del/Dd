package com.android.modding.tools.helpers;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;

import java.util.Random;

/**
 * Universal Typing & Animated Text Manager for Morsalin XML Creator.
 * Supports Classic Typewriter with cursor, Cyber Hacker Scramble,
 * Neon Glow Pulse, Rainbow Shimmer Wave, Bounce Drop, and Cinematic Fade.
 */
public class MorsalinTypingTextHelper {

    private static final String PREF_NAME = "morsalin_typing_text_prefs";
    public static final String KEY_TYPING_ENABLED = "key_typing_text_enabled";
    public static final String KEY_TYPING_STYLE = "key_typing_text_style";
    public static final String KEY_TYPING_SPEED = "key_typing_text_speed";
    public static final String KEY_TYPING_CURSOR = "key_typing_text_cursor";

    public static final int STYLE_TYPEWRITER = 0;
    public static final int STYLE_HACKER_SCRAMBLE = 1;
    public static final int STYLE_NEON_PULSE = 2;
    public static final int STYLE_RAINBOW_SHIMMER = 3;
    public static final int STYLE_BOUNCE_DROP = 4;
    public static final int STYLE_CINEMATIC_FADE = 5;
    public static final int STYLE_QUANTUM_GLITCH = 6;
    public static final int STYLE_ELASTIC_POP = 7;
    public static final int STYLE_GOLD_SHIMMER = 8;

    public static final String[] STYLE_NAMES = {
            "1. Classic Typewriter (Cursor)",
            "2. Cyber Hacker Scramble",
            "3. Neon Glow Pulse",
            "4. Rainbow Shimmer Wave",
            "5. Bounce Letter Drop",
            "6. Cinematic Smooth Fade",
            "7. Quantum Teleport Glitch",
            "8. Elastic Word Pop",
            "9. Cyber Gold Shimmer"
    };

    public static final String[] STYLE_DESCRIPTIONS = {
            "Types character by character with blinking terminal cursor",
            "Letters rapidly scramble with cyber symbols before resolving",
            "Glowing neon pulse that sweeps across words with breathing brightness",
            "Dynamic iridescent rainbow spectrum gradient traveling across letters",
            "Playful letter-by-letter spring drop-in from top into position",
            "High-end cinematic word-by-word smooth alpha transition",
            "Reverse binary quantum glitch pulse resolving into razor cyan",
            "Playful elastic scale overshoot pop for friendly titles",
            "Luxurious golden metallic wave shimmer across characters"
    };

    public static final String[] CURSOR_SYMBOLS = {"|", "_", "█", ""};
    public static final String[] CURSOR_NAMES = {"Bar (|)", "Underscore (_)", "Block (█)", "None"};

    private static final String SCRAMBLE_CHARS = "0101XYZ#%@&<>[]{}/*+=?!$";
    private static final int[] RAINBOW_COLORS = {
            0xFFFF1744, 0xFFFF9100, 0xFFFFEA00, 0xFF00E676,
            0xFF00E5FF, 0xFF2979FF, 0xFFD500F9
    };

    private static final Random RANDOM = new Random();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    public static boolean isTypingEnabled(Context context) {
        if (context == null) return true;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getBoolean(KEY_TYPING_ENABLED, true);
    }

    public static void setTypingEnabled(Context context, boolean enabled) {
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putBoolean(KEY_TYPING_ENABLED, enabled).apply();
    }

    public static int getTypingStyle(Context context) {
        if (context == null) return STYLE_TYPEWRITER;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getInt(KEY_TYPING_STYLE, STYLE_TYPEWRITER);
    }

    public static void setTypingStyle(Context context, int style) {
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_TYPING_STYLE, Math.max(0, Math.min(style, STYLE_NAMES.length - 1))).apply();
    }

    public static int getTypingSpeed(Context context) {
        if (context == null) return 38;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getInt(KEY_TYPING_SPEED, 38);
    }

    public static void setTypingSpeed(Context context, int delayMs) {
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_TYPING_SPEED, delayMs).apply();
    }

    public static int getCursorStyle(Context context) {
        if (context == null) return 0;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getInt(KEY_TYPING_CURSOR, 0);
    }

    public static void setCursorStyle(Context context, int cursorIndex) {
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_TYPING_CURSOR, cursorIndex).apply();
    }

    /**
     * Animate any TextView with the globally configured or custom typing style.
     */
    public static void animateText(final TextView textView, final String targetText) {
        animateText(textView, targetText, null);
    }

    public static void animateText(final TextView textView, final String targetText, final Runnable onComplete) {
        if (textView == null) return;
        if (targetText == null || targetText.isEmpty()) {
            textView.setText("");
            if (onComplete != null) onComplete.run();
            return;
        }

        Context ctx = textView.getContext();
        if (!isTypingEnabled(ctx)) {
            textView.setText(targetText);
            if (onComplete != null) onComplete.run();
            return;
        }

        int style = getTypingStyle(ctx);
        int speed = getTypingSpeed(ctx);
        String cursor = CURSOR_SYMBOLS[Math.max(0, Math.min(getCursorStyle(ctx), CURSOR_SYMBOLS.length - 1))];

        // Cancel any pending animations on this view
        Object oldTag = textView.getTag(com.android.modding.tools.R.id.tag_typing_runnable);
        if (oldTag instanceof Runnable) {
            MAIN_HANDLER.removeCallbacks((Runnable) oldTag);
        }

        switch (style) {
            case STYLE_HACKER_SCRAMBLE:
                runHackerScramble(textView, targetText, speed, cursor, onComplete);
                break;
            case STYLE_NEON_PULSE:
                runNeonPulse(textView, targetText, onComplete);
                break;
            case STYLE_RAINBOW_SHIMMER:
                runRainbowShimmer(textView, targetText, speed, onComplete);
                break;
            case STYLE_BOUNCE_DROP:
                runBounceDrop(textView, targetText, speed, onComplete);
                break;
            case STYLE_CINEMATIC_FADE:
                runCinematicFade(textView, targetText, onComplete);
                break;
            case STYLE_QUANTUM_GLITCH:
                runQuantumGlitch(textView, targetText, speed, onComplete);
                break;
            case STYLE_ELASTIC_POP:
                runElasticPop(textView, targetText, onComplete);
                break;
            case STYLE_GOLD_SHIMMER:
                runGoldShimmer(textView, targetText, speed, onComplete);
                break;
            case STYLE_TYPEWRITER:
            default:
                runClassicTypewriter(textView, targetText, speed, cursor, onComplete);
                break;
        }
    }

    // 1. Classic Typewriter with blinking cursor
    private static void runClassicTypewriter(final TextView tv, final String text, final int delayMs,
                                            final String cursor, final Runnable onComplete) {
        final int length = text.length();
        final int[] index = {0};

        final Runnable typeStep = new Runnable() {
            @Override
            public void run() {
                if (index[0] <= length) {
                    String current = text.substring(0, index[0]);
                    boolean showCursor = (index[0] < length) || ((System.currentTimeMillis() / 450) % 2 == 0);
                    tv.setText(current + (showCursor && !cursor.isEmpty() ? cursor : ""));
                    index[0]++;
                    MAIN_HANDLER.postDelayed(this, delayMs);
                } else {
                    // Final text without cursor
                    tv.setText(text);
                    tv.setTag(com.android.modding.tools.R.id.tag_typing_runnable, null);
                    if (onComplete != null) onComplete.run();
                }
            }
        };

        tv.setTag(com.android.modding.tools.R.id.tag_typing_runnable, typeStep);
        MAIN_HANDLER.post(typeStep);
    }

    // 2. Cyber Hacker Scramble
    private static void runHackerScramble(final TextView tv, final String text, final int delayMs,
                                          final String cursor, final Runnable onComplete) {
        final int length = text.length();
        final int[] revealed = {0};
        final int[] scrambleTicks = {0};

        final Runnable scrambleStep = new Runnable() {
            @Override
            public void run() {
                scrambleTicks[0]++;
                if (scrambleTicks[0] % 2 == 0 && revealed[0] < length) {
                    revealed[0]++;
                }

                if (revealed[0] < length) {
                    StringBuilder sb = new StringBuilder();
                    sb.append(text, 0, revealed[0]);
                    int remaining = length - revealed[0];
                    for (int i = 0; i < remaining; i++) {
                        char c = text.charAt(revealed[0] + i);
                        if (Character.isWhitespace(c)) {
                            sb.append(c);
                        } else {
                            sb.append(SCRAMBLE_CHARS.charAt(RANDOM.nextInt(SCRAMBLE_CHARS.length())));
                        }
                    }
                    if (!cursor.isEmpty()) sb.append(cursor);
                    tv.setText(sb.toString());
                    MAIN_HANDLER.postDelayed(this, Math.max(20, delayMs / 2));
                } else {
                    tv.setText(text);
                    tv.setTag(com.android.modding.tools.R.id.tag_typing_runnable, null);
                    if (onComplete != null) onComplete.run();
                }
            }
        };

        tv.setTag(com.android.modding.tools.R.id.tag_typing_runnable, scrambleStep);
        MAIN_HANDLER.post(scrambleStep);
    }

    // 3. Neon Pulse Glow
    private static void runNeonPulse(final TextView tv, final String text, final Runnable onComplete) {
        tv.setText(text);
        final int origColor = tv.getCurrentTextColor();
        ValueAnimator pulseAnim = ValueAnimator.ofFloat(0.35f, 1.25f, 1.0f);
        pulseAnim.setDuration(850);
        pulseAnim.setInterpolator(new DecelerateInterpolator());
        pulseAnim.addUpdateListener(animation -> {
            float val = (float) animation.getAnimatedValue();
            tv.setScaleX(Math.min(1.08f, val));
            tv.setScaleY(Math.min(1.08f, val));
            tv.setAlpha(Math.min(1f, val * 0.95f));
            if (val > 1.0f) {
                tv.setShadowLayer(16f * (val - 0.9f), 0, 0, 0xFF00E5FF);
            } else {
                tv.setShadowLayer(4f, 0, 0, 0xFF00E5FF);
            }
        });
        pulseAnim.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                tv.setScaleX(1f);
                tv.setScaleY(1f);
                tv.setAlpha(1f);
                tv.setTextColor(origColor);
                if (onComplete != null) onComplete.run();
            }
        });
        pulseAnim.start();
    }

    // 4. Rainbow Shimmer Wave
    private static void runRainbowShimmer(final TextView tv, final String text, final int delayMs,
                                          final Runnable onComplete) {
        final int length = text.length();
        final int[] wavePos = {0};
        final int totalWaves = length + 8;

        final Runnable waveStep = new Runnable() {
            @Override
            public void run() {
                if (wavePos[0] < totalWaves) {
                    SpannableString ss = new SpannableString(text);
                    for (int i = 0; i < length; i++) {
                        int dist = Math.abs(i - wavePos[0]);
                        if (dist < RAINBOW_COLORS.length) {
                            int color = RAINBOW_COLORS[dist % RAINBOW_COLORS.length];
                            ss.setSpan(new ForegroundColorSpan(color), i, i + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        }
                    }
                    tv.setText(ss);
                    wavePos[0]++;
                    MAIN_HANDLER.postDelayed(this, Math.max(30, delayMs));
                } else {
                    tv.setText(text);
                    tv.setTag(com.android.modding.tools.R.id.tag_typing_runnable, null);
                    if (onComplete != null) onComplete.run();
                }
            }
        };

        tv.setTag(com.android.modding.tools.R.id.tag_typing_runnable, waveStep);
        MAIN_HANDLER.post(waveStep);
    }

    // 5. Bounce Letter Drop
    private static void runBounceDrop(final TextView tv, final String text, final int delayMs,
                                      final Runnable onComplete) {
        final int length = text.length();
        final int[] index = {0};

        final Runnable dropStep = new Runnable() {
            @Override
            public void run() {
                if (index[0] <= length) {
                    tv.setText(text.substring(0, index[0]));
                    tv.setTranslationY(-12f + (index[0] % 2 == 0 ? 3f : -3f));
                    tv.animate().translationY(0f).setDuration(Math.max(40, delayMs * 2)).start();
                    index[0]++;
                    MAIN_HANDLER.postDelayed(this, delayMs);
                } else {
                    tv.setText(text);
                    tv.setTranslationY(0f);
                    tv.setTag(com.android.modding.tools.R.id.tag_typing_runnable, null);
                    if (onComplete != null) onComplete.run();
                }
            }
        };

        tv.setTag(com.android.modding.tools.R.id.tag_typing_runnable, dropStep);
        MAIN_HANDLER.post(dropStep);
    }

    // 6. Cinematic Fade
    private static void runCinematicFade(final TextView tv, final String text, final Runnable onComplete) {
        tv.setText(text);
        tv.setAlpha(0f);
        tv.setTranslationY(14f);
        tv.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(700)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(() -> {
                    if (onComplete != null) onComplete.run();
                })
                .start();
    }

    // 7. Quantum Teleport Glitch
    private static void runQuantumGlitch(final TextView tv, final String text, final int delayMs, final Runnable onComplete) {
        final int length = text.length();
        final int[] index = {0};
        final Runnable glitchStep = new Runnable() {
            @Override
            public void run() {
                if (index[0] <= length) {
                    StringBuilder sb = new StringBuilder(text.substring(0, index[0]));
                    if (index[0] < length) {
                        sb.append(RANDOM.nextBoolean() ? "01" : "10");
                    }
                    tv.setText(sb.toString());
                    tv.setAlpha(0.7f + RANDOM.nextFloat() * 0.3f);
                    index[0]++;
                    MAIN_HANDLER.postDelayed(this, Math.max(25, delayMs));
                } else {
                    tv.setText(text);
                    tv.setAlpha(1f);
                    tv.setTag(com.android.modding.tools.R.id.tag_typing_runnable, null);
                    if (onComplete != null) onComplete.run();
                }
            }
        };
        tv.setTag(com.android.modding.tools.R.id.tag_typing_runnable, glitchStep);
        MAIN_HANDLER.post(glitchStep);
    }

    // 8. Elastic Word Pop
    private static void runElasticPop(final TextView tv, final String text, final Runnable onComplete) {
        tv.setText(text);
        tv.setScaleX(0.7f);
        tv.setScaleY(0.7f);
        tv.setAlpha(0f);
        tv.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(550)
                .setInterpolator(new android.view.animation.OvershootInterpolator(2.2f))
                .withEndAction(() -> {
                    if (onComplete != null) onComplete.run();
                })
                .start();
    }

    // 9. Cyber Gold Shimmer
    private static void runGoldShimmer(final TextView tv, final String text, final int delayMs, final Runnable onComplete) {
        final int length = text.length();
        final int[] wavePos = {0};
        final int totalWaves = length + 6;
        final int[] goldPalette = {0xFFFFD700, 0xFFFFA000, 0xFFFFE082, 0xFFFFFFFF, 0xFFFFD700};

        final Runnable waveStep = new Runnable() {
            @Override
            public void run() {
                if (wavePos[0] < totalWaves) {
                    SpannableString ss = new SpannableString(text);
                    for (int i = 0; i < length; i++) {
                        int dist = Math.abs(i - wavePos[0]);
                        if (dist < goldPalette.length) {
                            ss.setSpan(new ForegroundColorSpan(goldPalette[dist]), i, i + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        }
                    }
                    tv.setText(ss);
                    wavePos[0]++;
                    MAIN_HANDLER.postDelayed(this, Math.max(35, delayMs));
                } else {
                    tv.setText(text);
                    tv.setTag(com.android.modding.tools.R.id.tag_typing_runnable, null);
                    if (onComplete != null) onComplete.run();
                }
            }
        };
        tv.setTag(com.android.modding.tools.R.id.tag_typing_runnable, waveStep);
        MAIN_HANDLER.post(waveStep);
    }

    /**
     * Applies Universal Typing / Animated Text to all appropriate TextViews in the Activity hierarchy.
     */
    public static void applyUniversalTextAnimation(final android.app.Activity activity) {
        if (activity == null || !isTypingEnabled(activity)) return;
        try {
            android.view.View content = activity.findViewById(android.R.id.content);
            if (content != null) {
                content.postDelayed(() -> applyUniversalTextAnimation(content), 120);
            }
        } catch (Throwable ignored) {}
    }

    public static void applyUniversalTextAnimation(final android.view.View root) {
        if (root == null || !isTypingEnabled(root.getContext())) return;
        java.util.List<TextView> targets = new java.util.ArrayList<>();
        collectEligibleTextViews(root, targets);

        int count = Math.min(targets.size(), 16);
        for (int i = 0; i < count; i++) {
            final TextView tv = targets.get(i);
            final String original = tv.getText().toString();
            final long delay = i * 40L;
            MAIN_HANDLER.postDelayed(() -> animateText(tv, original), delay);
        }
    }

    private static void collectEligibleTextViews(android.view.View v, java.util.List<TextView> list) {
        if (v == null || list.size() >= 20) return;
        if (v instanceof android.widget.EditText) {
            return; // Never disrupt inputs
        }
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            CharSequence cs = tv.getText();
            if (cs != null) {
                String str = cs.toString().trim();
                // Pick headers, titles, cards, labels between 3 and 70 characters
                if (str.length() >= 3 && str.length() <= 70 && !str.startsWith("0x") && !str.contains("<?xml") && !str.contains("class ")) {
                    list.add(tv);
                }
            }
            return;
        }
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectEligibleTextViews(vg.getChildAt(i), list);
            }
        }
    }
}
