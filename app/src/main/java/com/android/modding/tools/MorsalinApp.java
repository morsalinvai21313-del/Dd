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
    }

    private void ensurePerformanceDefaults() {
        try {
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

            android.content.SharedPreferences animPrefs = getSharedPreferences("morsalin_anim_prefs", MODE_PRIVATE);
            if (!animPrefs.contains("selected_anim_id") || "anim_none".equals(animPrefs.getString("selected_anim_id", ""))) {
                animPrefs.edit()
                        .putString("selected_anim_id", "anim_slide_horizontal")
                        .putBoolean("transitions_master_enabled", true)
                        .apply();
            }
        } catch (Throwable ignored) {}
    }
}
