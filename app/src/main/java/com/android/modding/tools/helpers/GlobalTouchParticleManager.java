package com.android.modding.tools.helpers;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;

/**
 * Ultra-responsive Global Touch Particle Manager.
 * Spawns canvas-based particle bursts on user touches with ZERO lag,
 * never blocks button clicks, views, or gesture dispatching.
 */
public class GlobalTouchParticleManager {

    private static final String PREF_NAME = "morsalin_settings";
    public static final String KEY_PARTICLE_STYLE = "key_touch_particle_style";
    public static final String KEY_PARTICLE_INTENSITY = "key_touch_particle_intensity";
    public static final String KEY_LAST_ACTIVE_STYLE = "key_touch_particle_last_active_style";
    private static int cachedStyle = -1;
    private static int cachedIntensity = -1;

    public static int getSavedStyle(Context context) {
        if (cachedStyle >= 0) return cachedStyle;
        if (context == null) return TouchParticleOverlayView.STYLE_NONE;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        cachedStyle = sp.getInt(KEY_PARTICLE_STYLE, TouchParticleOverlayView.STYLE_GOLDEN_STARS);
        return cachedStyle;
    }

    public static void setSavedStyle(Context context, int style) {
        cachedStyle = style;
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit().putInt(KEY_PARTICLE_STYLE, style);
        if (style != TouchParticleOverlayView.STYLE_NONE) {
            editor.putInt(KEY_LAST_ACTIVE_STYLE, style);
        }
        editor.apply();
    }

    public static boolean isEnabled(Context context) {
        return getSavedStyle(context) != TouchParticleOverlayView.STYLE_NONE;
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        if (enabled) {
            SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            int last = sp.getInt(KEY_LAST_ACTIVE_STYLE, TouchParticleOverlayView.STYLE_GOLDEN_STARS);
            if (last == TouchParticleOverlayView.STYLE_NONE) last = TouchParticleOverlayView.STYLE_GOLDEN_STARS;
            setSavedStyle(context, last);
        } else {
            setSavedStyle(context, TouchParticleOverlayView.STYLE_NONE);
        }
    }

    public static int getSavedIntensity(Context context) {
        if (cachedIntensity > 0) return cachedIntensity;
        if (context == null) return 2; // Default High
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        cachedIntensity = sp.getInt(KEY_PARTICLE_INTENSITY, 2);
        return cachedIntensity;
    }

    public static void setSavedIntensity(Context context, int intensity) {
        cachedIntensity = Math.max(1, Math.min(3, intensity));
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putInt(KEY_PARTICLE_INTENSITY, cachedIntensity).apply();
    }

    public static String getIntensityLabel(Context context) {
        int i = getSavedIntensity(context);
        switch (i) {
            case 1: return "Subtle (20 Particles)";
            case 3: return "Ultra Hyper (70 Particles)";
            case 2:
            default: return "High (50 Particles)";
        }
    }

    public static TouchParticleOverlayView getOverlay(Activity activity) {
        if (activity == null) return null;
        try {
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
            for (int i = 0; i < decor.getChildCount(); i++) {
                if (decor.getChildAt(i) instanceof TouchParticleOverlayView) {
                    return (TouchParticleOverlayView) decor.getChildAt(i);
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    /**
     * Attaches the touch particle overlay to the given activity's decor view
     * and listens to touches via a non-blocking, zero-latency window callback.
     */
    public static TouchParticleOverlayView attach(final Activity activity) {
        if (activity == null || activity.isFinishing()) return null;
        try {
            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();

            // Check if already attached
            for (int i = 0; i < decor.getChildCount(); i++) {
                if (decor.getChildAt(i) instanceof TouchParticleOverlayView) {
                    TouchParticleOverlayView existing = (TouchParticleOverlayView) decor.getChildAt(i);
                    existing.setStyle(getSavedStyle(activity));
                    existing.setAmbientStyle(AmbientBackgroundAnimationManager.getSavedStyle(activity));
                    return existing;
                }
            }

            final TouchParticleOverlayView overlay = new TouchParticleOverlayView(activity);
            overlay.setStyle(getSavedStyle(activity));
            overlay.setAmbientStyle(AmbientBackgroundAnimationManager.getSavedStyle(activity));

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
            decor.addView(overlay, lp);

            // Apply universal forward screen transition smoothly
            try {
                TransitionAnimationManager.applyForward(activity);
            } catch (Throwable ignored) {}

            // Wire global Button & Card Press Physics and Staggered Entrance across all screens automatically
            decor.post(() -> {
                try {
                    android.view.View contentRoot = activity.findViewById(android.R.id.content);
                    if (contentRoot != null) {
                        ButtonPressAnimationHelper.attachToHierarchy(contentRoot);
                        String cls = activity.getClass().getSimpleName();
                        if (!"MainActivity".equals(cls) && !"SettingsActivity".equals(cls)) {
                            ViewGroup scrollInner = findFirstScrollInnerGroup(contentRoot);
                            if (scrollInner != null) {
                                StaggeredEntranceAnimationHelper.animateContainer(scrollInner, activity);
                            }
                        }
                    }
                } catch (Throwable ignored) {}
            });

            // Wrap window callback to spawn particles with zero touch delay
            final Window window = activity.getWindow();
            final Window.Callback originalCallback = window.getCallback();
            window.setCallback(new WindowCallbackWrapper(originalCallback) {
                @Override
                public boolean dispatchTouchEvent(MotionEvent event) {
                    if (event != null) {
                        int action = event.getAction();
                        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
                            int current = getSavedStyle(activity);
                            if (current != TouchParticleOverlayView.STYLE_NONE) {
                                overlay.setStyle(current);
                                overlay.spawnBurst(event.getX(), event.getY());
                            }
                        }
                    }
                    // Always delegate immediately to ensure zero latency on clicks & buttons
                    return super.dispatchTouchEvent(event);
                }
            });

            return overlay;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static ViewGroup findFirstScrollInnerGroup(android.view.View v) {
        if (v instanceof android.widget.ScrollView) {
            android.widget.ScrollView sv = (android.widget.ScrollView) v;
            if (sv.getChildCount() > 0 && sv.getChildAt(0) instanceof ViewGroup) {
                return (ViewGroup) sv.getChildAt(0);
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                ViewGroup found = findFirstScrollInnerGroup(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    public static void refreshAll(Activity activity) {
        TouchParticleOverlayView overlay = getOverlay(activity);
        if (overlay != null) {
            overlay.setStyle(getSavedStyle(activity));
            overlay.setAmbientStyle(AmbientBackgroundAnimationManager.getSavedStyle(activity));
            overlay.reinitAmbientParticles();
        }
    }
}
