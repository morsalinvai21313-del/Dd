package com.android.modding.tools;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;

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
        initActivityLifecycle();
    }

    private void initActivityLifecycle() {
        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}

            @Override
            public void onActivityStarted(Activity activity) {}

            @Override
            public void onActivityResumed(Activity activity) {
                LightingTextHelper.setCurrentActivity(activity);
                LightingTextHelper.applyToActivity(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
                LightingTextHelper.onActivityPaused(activity);
            }

            @Override
            public void onActivityStopped(Activity activity) {}

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

            @Override
            public void onActivityDestroyed(Activity activity) {
                LightingTextHelper.onActivityDestroyed(activity);
            }
        });
    }

    private void ensurePerformanceDefaults() {
        try {
            android.content.SharedPreferences appPrefs = getSharedPreferences("morsalin_app_settings", MODE_PRIVATE);
            // If first run, ensure default states
            if (!appPrefs.contains("global_animated_divider_enabled")) {
                appPrefs.edit().putBoolean("global_animated_divider_enabled", false).apply();
            }

            android.content.SharedPreferences mainPrefs = getSharedPreferences("morsalin_settings", MODE_PRIVATE);
            if (!mainPrefs.contains("key_ambient_glow_style")) {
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

            android.content.SharedPreferences animPrefs = getSharedPreferences("morsalin_anim_prefs", MODE_PRIVATE);
            if (!animPrefs.contains("selected_anim_id")) {
                animPrefs.edit()
                        .putString("selected_anim_id", "anim_none")
                        .putBoolean("transitions_master_enabled", false)
                        .apply();
            }
        } catch (Throwable ignored) {}
    }
}
