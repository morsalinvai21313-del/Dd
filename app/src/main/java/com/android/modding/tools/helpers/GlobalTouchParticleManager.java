package com.android.modding.tools.helpers;

import android.app.Activity;
import android.content.Context;

/**
 * Legacy touch manager stub. Retained for backwards compatibility across activities.
 */
public class GlobalTouchParticleManager {

    public static final int STYLE_NONE = 0;

    public static int getSavedStyle(Context context) {
        return STYLE_NONE;
    }

    public static void setSavedStyle(Context context, int style) {}

    public static boolean isEnabled(Context context) {
        return false;
    }

    public static void setEnabled(Context context, boolean enabled) {}

    public static int getSavedIntensity(Context context) {
        return 1;
    }

    public static void setSavedIntensity(Context context, int intensity) {}

    public static void attach(Activity activity) {
        // No-op: legacy particle animations removed per user configuration
    }

    public static void refreshAll(Activity activity) {
        // No-op
    }
}
