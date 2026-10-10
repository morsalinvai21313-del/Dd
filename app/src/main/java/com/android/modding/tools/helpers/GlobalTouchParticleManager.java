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
        cachedStyle = sp.getInt(KEY_PARTICLE_STYLE, TouchParticleOverlayView.STYLE_NONE);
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
    /**
     * Attaches the touch particle overlay to the given activity's decor view
     * only when particle features are enabled, otherwise leaves views and window callbacks completely unhooked.
     */
    public static TouchParticleOverlayView attach(final Activity activity) {
        if (activity == null || activity.isFinishing()) return null;
        try {
            int touchStyle = getSavedStyle(activity);
            int ambientStyle = AmbientBackgroundAnimationManager.getSavedStyle(activity);
            boolean touchEnabled = (touchStyle != TouchParticleOverlayView.STYLE_NONE);
            boolean ambientEnabled = (ambientStyle != AmbientBackgroundAnimationManager.STYLE_NONE);

            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();

            TouchParticleOverlayView existing = null;
            for (int i = 0; i < decor.getChildCount(); i++) {
                if (decor.getChildAt(i) instanceof TouchParticleOverlayView) {
                    existing = (TouchParticleOverlayView) decor.getChildAt(i);
                    break;
                }
            }

            if (!touchEnabled && !ambientEnabled) {
                if (existing != null) {
                    decor.removeView(existing);
                }
                attachOptionalEntrance(activity, decor);
                return null;
            }

            if (existing == null) {
                existing = new TouchParticleOverlayView(activity);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                );
                decor.addView(existing, lp);
            }
            existing.setStyle(touchStyle);
            existing.setAmbientStyle(ambientStyle);

            final TouchParticleOverlayView overlay = existing;

            if (touchEnabled) {
                final Window window = activity.getWindow();
                final Window.Callback currentCallback = window.getCallback();
                if (!(currentCallback instanceof WindowCallbackWrapper)) {
                    window.setCallback(new WindowCallbackWrapper(currentCallback) {
                        @Override
                        public boolean dispatchTouchEvent(MotionEvent event) {
                            if (event == null) return super.dispatchTouchEvent(event);
                            boolean handled = super.dispatchTouchEvent(event);
                            int action = event.getActionMasked();
                            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
                                if (getSavedStyle(activity) != TouchParticleOverlayView.STYLE_NONE) {
                                    overlay.spawnBurst(event.getX(), event.getY());
                                }
                            }
                            return handled;
                        }
                    });
                }
            }

            attachOptionalEntrance(activity, decor);
            return existing;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void attachOptionalEntrance(final Activity activity, ViewGroup decor) {
        if (!ButtonPressAnimationHelper.isEnabled(activity) && !StaggeredEntranceAnimationHelper.isEnabled(activity)) {
            return;
        }
        decor.post(() -> {
            try {
                android.view.View contentRoot = activity.findViewById(android.R.id.content);
                if (contentRoot != null) {
                    if (ButtonPressAnimationHelper.isEnabled(activity)) {
                        ButtonPressAnimationHelper.attachToHierarchy(contentRoot);
                    }
                    if (StaggeredEntranceAnimationHelper.isEnabled(activity)) {
                        String cls = activity.getClass().getSimpleName();
                        if (!"MainActivity".equals(cls) && !"SettingsActivity".equals(cls)) {
                            ViewGroup scrollInner = findFirstScrollInnerGroup(contentRoot);
                            if (scrollInner != null) {
                                StaggeredEntranceAnimationHelper.animateContainer(scrollInner, activity);
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {}
        });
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
        if (activity == null || activity.isFinishing()) return;
        attach(activity);
    }
}
