package com.android.modding.tools.helpers;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

/**
 * Manages smooth staggered entry animations for cards and lists across screens.
 */
public class StaggeredEntranceAnimationHelper {

    private static final String PREF_NAME = "morsalin_settings";
    public static final String KEY_STAGGERED_STYLE = "key_staggered_entrance_style";

    public static final int STYLE_OFF = 0;
    public static final int STYLE_CASCADE_SLIDE = 1;
    public static final int STYLE_ELASTIC_POP = 2;
    public static final int STYLE_CYBER_DRIFT = 3;
    public static final int STYLE_3D_FLIP = 4;
    public static final int STYLE_SPIRAL_UNFURL = 5;
    public static final int STYLE_SHUTTER_WAVE = 6;
    public static final int STYLE_MATRIX_DROP = 7;
    public static final int STYLE_WARP_ZOOM = 8;
    public static final int STYLE_DIAGONAL_SLIDE = 9;
    public static final int STYLE_SLIDE_LEFT_ALPHA = 10;
    public static final int STYLE_SLIDE_RIGHT_ALPHA = 11;
    public static final int STYLE_SCALE_FADE_IN = 12;
    public static final int STYLE_OVERSHOOT_SNAP = 13;
    public static final int STYLE_ANTICIPATE_LAUNCH = 14;
    public static final int STYLE_ICON_CARD_FADE = 15;

    public static final String[] STYLE_NAMES = {
            "Disabled (Instant)",
            "Smooth Cascade Slide-Up",
            "Pop & Elastic Scale",
            "Horizontal Alternating Drift",
            "3D Flip Cascade",
            "Spiral Swirl Unfurl",
            "Shutter Wave Unfold",
            "Matrix Quantum Drop",
            "Hyperspace Warp Zoom",
            "Diagonal Neon Slide",
            "Slide Left + Alpha (Reference)",
            "Slide Right + Alpha (Reference)",
            "Scale + Fade In (Reference)",
            "Overshoot Elastic Snap (Reference)",
            "Anticipate & Launch (Reference)",
            "Icon & Card Smooth Fade (Reference)"
    };

    public static final String[] STYLE_DESCRIPTIONS = {
            "Cards appear instantly without entrance delay",
            "Cards glide up sequentially with smooth deceleration",
            "Cards scale and pop in with elastic bounce",
            "Cards glide in alternately from left and right",
            "Cards rotate on X-axis and cascade smoothly into place",
            "Cards swirl into view with subtle angular velocity",
            "Cards expand vertically like a camera shutter",
            "High-energy drop-in from top with snappy bounce",
            "Zoom in from deep background with cosmic momentum",
            "Sleek diagonal glide from bottom corner",
            "Slides in from right to left with smooth alpha fade",
            "Slides in from left to right with smooth alpha fade",
            "Simultaneous center scale-up and alpha fade-in",
            "Dynamic overshoot physics that snaps into place",
            "Pulls back slightly before launching forward",
            "Pure sequential alpha fade for cards and icons"
    };

    public static final String KEY_STAGGERED_DELAY = "key_staggered_entrance_delay";
    public static final String KEY_LAST_ACTIVE_STYLE = "key_staggered_last_active_style";
    private static int cachedStyle = -1;
    private static int cachedDelay = -1;

    public static int getSavedStyle(Context context) {
        if (cachedStyle >= 0) return cachedStyle;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        cachedStyle = sp.getInt(KEY_STAGGERED_STYLE, STYLE_CASCADE_SLIDE);
        return cachedStyle;
    }

    public static void setSavedStyle(Context context, int style) {
        cachedStyle = style;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit().putInt(KEY_STAGGERED_STYLE, style);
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
            int last = sp.getInt(KEY_LAST_ACTIVE_STYLE, STYLE_CASCADE_SLIDE);
            if (last == STYLE_OFF) last = STYLE_CASCADE_SLIDE;
            setSavedStyle(context, last);
        } else {
            setSavedStyle(context, STYLE_OFF);
        }
    }

    public static int getSavedDelay(Context context) {
        if (cachedDelay > 0) return cachedDelay;
        if (context == null) return 35;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        cachedDelay = sp.getInt(KEY_STAGGERED_DELAY, 35);
        return cachedDelay;
    }

    public static void setSavedDelay(Context context, int delayMs) {
        cachedDelay = Math.max(15, Math.min(150, delayMs));
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_STAGGERED_DELAY, cachedDelay).apply();
    }

    public static void animateContainer(ViewGroup container, Context context) {
        if (container == null || context == null) return;
        int style = getSavedStyle(context);
        if (style == STYLE_OFF) return;
        animateContainerWithStyle(container, context, style, getSavedDelay(context));
    }

    public static void animateContainerWithStyle(ViewGroup container, Context context, int style, int delayMs) {
        if (container == null || context == null || style == STYLE_OFF) return;
        int count = container.getChildCount();
        for (int i = 0; i < count; i++) {
            final View child = container.getChildAt(i);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;

            child.setAlpha(0f);
            long delay = Math.min((long) i * delayMs, 500L);

            switch (style) {
                case STYLE_CASCADE_SLIDE:
                    child.setTranslationY(45f);
                    child.animate()
                            .alpha(1f)
                            .translationY(0f)
                            .setStartDelay(delay)
                            .setDuration(260)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                    break;

                case STYLE_ELASTIC_POP:
                    child.setScaleX(0.85f);
                    child.setScaleY(0.85f);
                    child.animate()
                            .alpha(1f)
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setStartDelay(delay)
                            .setDuration(300)
                            .setInterpolator(new OvershootInterpolator(1.8f))
                            .start();
                    break;

                case STYLE_CYBER_DRIFT:
                    child.setTranslationX((i % 2 == 0) ? -45f : 45f);
                    child.animate()
                            .alpha(1f)
                            .translationX(0f)
                            .setStartDelay(delay)
                            .setDuration(240)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                    break;

                case STYLE_3D_FLIP:
                    child.setRotationX(24f);
                    child.setTranslationY(30f);
                    child.animate()
                            .alpha(1f)
                            .rotationX(0f)
                            .translationY(0f)
                            .setStartDelay(delay)
                            .setDuration(280)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                    break;

                case STYLE_SPIRAL_UNFURL:
                    child.setRotation((i % 2 == 0) ? -6f : 6f);
                    child.setScaleX(0.88f);
                    child.setScaleY(0.88f);
                    child.animate()
                            .alpha(1f)
                            .rotation(0f)
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setStartDelay(delay)
                            .setDuration(300)
                            .setInterpolator(new OvershootInterpolator(1.6f))
                            .start();
                    break;

                case STYLE_SHUTTER_WAVE:
                    child.setScaleY(0.2f);
                    child.animate()
                            .alpha(1f)
                            .scaleY(1.0f)
                            .setStartDelay(delay)
                            .setDuration(240)
                            .setInterpolator(new OvershootInterpolator(1.4f))
                            .start();
                    break;

                case STYLE_MATRIX_DROP:
                    child.setTranslationY(-60f);
                    child.animate()
                            .alpha(1f)
                            .translationY(0f)
                            .setStartDelay(delay)
                            .setDuration(280)
                            .setInterpolator(new OvershootInterpolator(2.0f))
                            .start();
                    break;

                case STYLE_WARP_ZOOM:
                    child.setScaleX(0.55f);
                    child.setScaleY(0.55f);
                    child.animate()
                            .alpha(1f)
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setStartDelay(delay)
                            .setDuration(320)
                            .setInterpolator(new OvershootInterpolator(2.2f))
                            .start();
                    break;

                case STYLE_DIAGONAL_SLIDE:
                    child.setTranslationX(-35f);
                    child.setTranslationY(35f);
                    child.animate()
                            .alpha(1f)
                            .translationX(0f)
                            .translationY(0f)
                            .setStartDelay(delay)
                            .setDuration(280)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                    break;

                case STYLE_SLIDE_LEFT_ALPHA:
                    child.setTranslationX(85f);
                    child.animate()
                            .alpha(1f)
                            .translationX(0f)
                            .setStartDelay(delay)
                            .setDuration(280)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                    break;

                case STYLE_SLIDE_RIGHT_ALPHA:
                    child.setTranslationX(-85f);
                    child.animate()
                            .alpha(1f)
                            .translationX(0f)
                            .setStartDelay(delay)
                            .setDuration(280)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                    break;

                case STYLE_SCALE_FADE_IN:
                    child.setScaleX(0.65f);
                    child.setScaleY(0.65f);
                    child.animate()
                            .alpha(1f)
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setStartDelay(delay)
                            .setDuration(270)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                    break;

                case STYLE_OVERSHOOT_SNAP:
                    child.setTranslationY(50f);
                    child.setScaleX(0.82f);
                    child.setScaleY(0.82f);
                    child.animate()
                            .alpha(1f)
                            .translationY(0f)
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setStartDelay(delay)
                            .setDuration(340)
                            .setInterpolator(new OvershootInterpolator(2.3f))
                            .start();
                    break;

                case STYLE_ANTICIPATE_LAUNCH:
                    child.setTranslationY(-28f);
                    child.setScaleX(0.90f);
                    child.setScaleY(0.90f);
                    child.animate()
                            .alpha(1f)
                            .translationY(0f)
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setStartDelay(delay)
                            .setDuration(330)
                            .setInterpolator(new android.view.animation.AnticipateOvershootInterpolator(1.8f))
                            .start();
                    break;

                case STYLE_ICON_CARD_FADE:
                    child.animate()
                            .alpha(1f)
                            .setStartDelay(delay)
                            .setDuration(310)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                    break;
            }
        }
    }
}
