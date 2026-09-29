package com.android.modding.tools.helpers;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;

/**
 * Global Touch Particle Manager.
 * Intercepts touch events on the Window to render particle bursts
 * without blocking clicks, buttons, or scroll gestures.
 */
public class GlobalTouchParticleManager {

    private static final String PREF_NAME = "morsalin_settings";
    public static final String KEY_PARTICLE_STYLE = "key_touch_particle_style";
    public static final String KEY_CONCERT_LIGHTS_ENABLED = "key_concert_lights_enabled";
    public static final String KEY_CONCERT_LIGHTS_STYLE = "key_concert_lights_style";

    private static int cachedStyle = -1;

    public static int getSavedStyle(Context context) {
        if (cachedStyle >= 0) return cachedStyle;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        cachedStyle = sp.getInt(KEY_PARTICLE_STYLE, TouchParticleOverlayView.STYLE_GOLDEN_STARS);
        return cachedStyle;
    }

    public static void setSavedStyle(Context context, int style) {
        cachedStyle = style;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_PARTICLE_STYLE, style).apply();
    }

    public static boolean isConcertLightsEnabled(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getBoolean(KEY_CONCERT_LIGHTS_ENABLED, true);
    }

    public static void setConcertLightsEnabled(Context context, boolean enabled) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putBoolean(KEY_CONCERT_LIGHTS_ENABLED, enabled).apply();
    }

    public static int getConcertLightsStyle(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sp.getInt(KEY_CONCERT_LIGHTS_STYLE, 0);
    }

    public static void setConcertLightsStyle(Context context, int style) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_CONCERT_LIGHTS_STYLE, style).apply();
    }

    /**
     * Attaches the touch particle overlay to the given activity's decor view
     * and listens to touches via a lightweight window callback wrapper.
     */
    public static TouchParticleOverlayView attach(final Activity activity) {
        if (activity == null) return null;

        try {
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
            // Check if already attached
            for (int i = 0; i < decor.getChildCount(); i++) {
                if (decor.getChildAt(i) instanceof TouchParticleOverlayView) {
                    TouchParticleOverlayView existing = (TouchParticleOverlayView) decor.getChildAt(i);
                    existing.setStyle(getSavedStyle(activity));
                    return existing;
                }
            }

            final TouchParticleOverlayView overlay = new TouchParticleOverlayView(activity);
            overlay.setStyle(getSavedStyle(activity));
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
            decor.addView(overlay, lp);

            // Wrap window callback to detect touches cleanly
            final Window window = activity.getWindow();
            final Window.Callback originalCallback = window.getCallback();
            window.setCallback(new WindowCallbackWrapper(originalCallback) {
                @Override
                public boolean dispatchTouchEvent(MotionEvent event) {
                    if (event != null && (event.getAction() == MotionEvent.ACTION_DOWN || event.getAction() == MotionEvent.ACTION_POINTER_DOWN)) {
                        int current = getSavedStyle(activity);
                        overlay.setStyle(current);
                        if (current != TouchParticleOverlayView.STYLE_NONE) {
                            overlay.spawnBurst(event.getX(), event.getY());
                        }
                    }
                    return super.dispatchTouchEvent(event);
                }
            });

            return overlay;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
