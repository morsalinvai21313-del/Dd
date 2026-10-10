package com.android.modding.tools.helpers;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.view.View;
import android.view.animation.AnticipateOvershootInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

/**
 * Manages Icon & Social Emblem Animations across the app.
 * Supports Reference Icon Fade Effects, Spin & Bounce, Overshoot Pop,
 * Anticipate Snap, Scale + Fade, and Translate + Alpha with persistent settings.
 */
public class SocialButtonAnimationHelper {

    public static final String URL_TELEGRAM = "https://t.me/anonymous_modder_king";
    public static final String URL_FACEBOOK = "https://www.facebook.com/share/19bhVG8oJF/";

    private static final String PREF_NAME = "morsalin_settings";
    public static final String KEY_ICON_ANIM_STYLE = "key_icon_anim_style";
    public static final String KEY_ICON_ANIM_DURATION = "key_icon_anim_duration";
    public static final String KEY_ICON_ANIM_LAST_STYLE = "key_icon_anim_last_style";

    public static final int STYLE_OFF = 0;
    public static final int STYLE_ICON_FADE = 1;
    public static final int STYLE_SPIN_BOUNCE = 2;
    public static final int STYLE_OVERSHOOT_POP = 3;
    public static final int STYLE_ANTICIPATE_SNAP = 4;
    public static final int STYLE_SCALE_FADE = 5;
    public static final int STYLE_TRANSLATE_ALPHA = 6;
    public static final int STYLE_CYBER_PULSE = 7;

    public static final String[] STYLE_NAMES = {
            "Disabled (Static Icons)",
            "Icon Fade In / Out (Reference)",
            "Spin & Elastic Bounce",
            "Overshoot Pop (Reference)",
            "Anticipate & Launch (Reference)",
            "Scale + Fade (Reference)",
            "Translate + Alpha (Reference)",
            "Cyber Glitch Pulse"
    };

    public static final String[] STYLE_DESCRIPTIONS = {
            "Icons remain static with no extra motion",
            "Smooth icon alpha fade out and luminous fade in",
            "Rotates 25° with elastic spring scale rebound",
            "Expands with overshoot tension and snaps cleanly",
            "Draws back briefly before launching forward",
            "Simultaneous zoom scale and alpha fade transition",
            "Vertical slide motion combined with alpha fade",
            "Rapid cyberpunk horizontal pulse and glow"
    };

    public static int getSavedStyle(Context context) {
        if (context == null) return STYLE_OFF;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getInt(KEY_ICON_ANIM_STYLE, STYLE_OFF);
    }

    public static void setSavedStyle(Context context, int style) {
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor ed = sp.edit().putInt(KEY_ICON_ANIM_STYLE, style);
        if (style != STYLE_OFF) {
            ed.putInt(KEY_ICON_ANIM_LAST_STYLE, style);
        }
        ed.apply();
    }

    public static boolean isEnabled(Context context) {
        return getSavedStyle(context) != STYLE_OFF;
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        if (enabled) {
            SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            int last = sp.getInt(KEY_ICON_ANIM_LAST_STYLE, STYLE_SPIN_BOUNCE);
            if (last == STYLE_OFF) last = STYLE_SPIN_BOUNCE;
            setSavedStyle(context, last);
        } else {
            setSavedStyle(context, STYLE_OFF);
        }
    }

    public static int getSavedDuration(Context context) {
        if (context == null) return 260;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return Math.max(80, Math.min(1000, sp.getInt(KEY_ICON_ANIM_DURATION, 260)));
    }

    public static void setSavedDuration(Context context, int durationMs) {
        if (context == null) return;
        int clamped = Math.max(80, Math.min(1000, durationMs));
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_ICON_ANIM_DURATION, clamped).apply();
    }

    public static void bindSocialButtons(View root, Context context) {
        if (root == null || context == null) return;
        View tgL = root.findViewById(com.android.modding.tools.R.id.btn_social_telegram_left);
        View tgR = root.findViewById(com.android.modding.tools.R.id.btn_social_telegram_right);
        View fbL = root.findViewById(com.android.modding.tools.R.id.btn_social_facebook_left);
        View fbR = root.findViewById(com.android.modding.tools.R.id.btn_social_facebook_right);

        View[] views = {tgL, tgR, fbL, fbR};
        String[] urls = {URL_TELEGRAM, URL_TELEGRAM, URL_FACEBOOK, URL_FACEBOOK};
        for (int i = 0; i < views.length; i++) {
            final View v = views[i];
            final String u = urls[i];
            if (v != null) {
                v.setOnClickListener(clicked -> animateAndOpen(clicked, u, context));
                if (isEnabled(context)) {
                    AmbientGlowAnimationHelper.attachPulseToView(v, context);
                } else {
                    v.animate().cancel();
                    v.setAlpha(1f);
                    v.setScaleX(1f);
                    v.setScaleY(1f);
                    v.setRotation(0f);
                }
            }
        }
    }

    public static void playIconAnimation(View v, Context context, Runnable onEnd) {
        if (v == null) {
            if (onEnd != null) onEnd.run();
            return;
        }
        int style = getSavedStyle(context);
        if (style == STYLE_OFF) {
            if (onEnd != null) onEnd.run();
            return;
        }
        int dur = getSavedDuration(context);
        int half = Math.max(45, dur / 2);
        v.animate().cancel();
        v.setRotation(0f);
        v.setTranslationX(0f);
        v.setTranslationY(0f);
        v.setScaleX(1f);
        v.setScaleY(1f);
        v.setAlpha(1f);

        switch (style) {
            case STYLE_ICON_FADE:
                v.animate().alpha(0.18f).setDuration(half).withEndAction(() -> {
                    v.animate().alpha(1f).setDuration(half).start();
                    if (onEnd != null) onEnd.run();
                }).start();
                break;
            case STYLE_OVERSHOOT_POP:
                v.animate().scaleX(1.28f).scaleY(1.28f).setDuration(half)
                        .setInterpolator(new OvershootInterpolator(2.4f))
                        .withEndAction(() -> {
                            v.animate().scaleX(1f).scaleY(1f).setDuration(half)
                                    .setInterpolator(new DecelerateInterpolator()).start();
                            if (onEnd != null) onEnd.run();
                        }).start();
                break;
            case STYLE_ANTICIPATE_SNAP:
                v.animate().scaleX(0.75f).scaleY(0.75f).rotation(-15f).setDuration(half)
                        .withEndAction(() -> {
                            v.animate().scaleX(1f).scaleY(1f).rotation(0f).setDuration(half)
                                    .setInterpolator(new AnticipateOvershootInterpolator(2.0f)).start();
                            if (onEnd != null) onEnd.run();
                        }).start();
                break;
            case STYLE_SCALE_FADE:
                v.animate().scaleX(0.55f).scaleY(0.55f).alpha(0.25f).setDuration(half)
                        .withEndAction(() -> {
                            v.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(half)
                                    .setInterpolator(new OvershootInterpolator(1.8f)).start();
                            if (onEnd != null) onEnd.run();
                        }).start();
                break;
            case STYLE_TRANSLATE_ALPHA:
                v.animate().translationY(-18f).alpha(0.3f).setDuration(half)
                        .withEndAction(() -> {
                            v.animate().translationY(0f).alpha(1f).setDuration(half)
                                    .setInterpolator(new OvershootInterpolator(1.6f)).start();
                            if (onEnd != null) onEnd.run();
                        }).start();
                break;
            case STYLE_CYBER_PULSE:
                v.animate().translationX(10f).scaleX(1.15f).scaleY(0.88f).setDuration(half)
                        .withEndAction(() -> {
                            v.animate().translationX(0f).scaleX(1f).scaleY(1f).setDuration(half)
                                    .setInterpolator(new OvershootInterpolator(2.0f)).start();
                            if (onEnd != null) onEnd.run();
                        }).start();
                break;
            case STYLE_SPIN_BOUNCE:
            default:
                v.animate()
                        .rotationBy(25f)
                        .scaleX(0.86f)
                        .scaleY(0.86f)
                        .setDuration(half)
                        .withEndAction(() -> {
                            v.animate()
                                    .rotation(0f)
                                    .scaleX(1.0f)
                                    .scaleY(1.0f)
                                    .setDuration(half)
                                    .setInterpolator(new OvershootInterpolator(2.0f))
                                    .start();
                            if (onEnd != null) onEnd.run();
                        })
                        .start();
                break;
        }
    }

    public static void animateAndOpen(View v, String url, Context context) {
        openUrl(url, context);
        if (v != null && isEnabled(context)) {
            playIconAnimation(v, context, null);
        }
    }

    private static void openUrl(String url, Context context) {
        if (context == null || url == null) return;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            if (!(context instanceof android.app.Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Exception ignored) {}
    }
}
