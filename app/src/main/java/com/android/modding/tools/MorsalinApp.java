package com.android.modding.tools;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.view.View;

import com.android.modding.tools.helpers.LightingTextHelper;

/**
 * Custom Application class that automatically attaches the Lighting Text Animation
 * to all UI text elements across all activities upon launch and resume,
 * while automatically excluding code and XML generation views.
 */
public class MorsalinApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        ensurePerformanceDefaults();

        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}

            @Override
            public void onActivityStarted(Activity activity) {}

            @Override
            public void onActivityResumed(Activity activity) {
                if (com.android.modding.tools.helpers.LightingTextAnimationManager.isEnabled(activity)) {
                    View content = activity.findViewById(android.R.id.content);
                    if (content != null) {
                        content.post(() -> LightingTextHelper.applyToViewTree(content));
                    }
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                com.android.modding.tools.helpers.LightingTextHelper.pause();
            }

            @Override
            public void onActivityStopped(Activity activity) {}

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

            @Override
            public void onActivityDestroyed(Activity activity) {}
        });
    }

    private void ensurePerformanceDefaults() {
        try {
            android.content.SharedPreferences sp = getSharedPreferences("morsalin_perf_init_v4", MODE_PRIVATE);
            if (!sp.getBoolean("initialized", false)) {
                sp.edit().putBoolean("initialized", true).apply();

                android.content.SharedPreferences appPrefs = getSharedPreferences("morsalin_app_settings", MODE_PRIVATE);
                appPrefs.edit().putBoolean("global_animated_divider_enabled", false).apply();

                android.content.SharedPreferences mainPrefs = getSharedPreferences("morsalin_settings", MODE_PRIVATE);
                mainPrefs.edit()
                        .putInt("key_ambient_glow_style", 0)
                        .putInt("key_icon_anim_style", 0)
                        .putInt("key_touch_particle_style", 0)
                        .putInt("key_ambient_bg_style", 0)
                        .putInt("key_button_press_style", 0)
                        .putInt("key_staggered_entrance_style", 0)
                        .putBoolean("key_typing_enabled", false)
                        .apply();
            }
        } catch (Throwable ignored) {}
    }
}
