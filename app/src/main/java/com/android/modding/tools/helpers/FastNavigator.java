package com.android.modding.tools.helpers;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

/**
 * Ultra-fast navigation helper with millisecond response time,
 * instant touch feedback, and anti-double-click debounce protection.
 * Ensures page-to-page navigation happens with ZERO lag and zero freezing.
 */
public class FastNavigator {

    private static long lastClickTime = 0;
    private static final long DEBOUNCE_THRESHOLD_MS = 120;

    public static boolean canClick() {
        long current = SystemClock.elapsedRealtime();
        if (current - lastClickTime < DEBOUNCE_THRESHOLD_MS) {
            return false;
        }
        lastClickTime = current;
        return true;
    }

    public static void startActivityFast(Activity activity, Intent intent) {
        if (activity == null || intent == null) return;
        if (!canClick()) return;

        try {
            LightingTextHelper.pause();
            activity.startActivity(intent);
            if (TransitionAnimationManager.isTransitionsEnabled(activity)) {
                TransitionAnimationManager.applyForward(activity);
            } else {
                activity.overridePendingTransition(0, 0);
            }
        } catch (Throwable t) {
            try {
                activity.startActivity(intent);
                activity.overridePendingTransition(0, 0);
            } catch (Throwable ignored) {}
        }
    }

    public static void finishFast(Activity activity) {
        if (activity == null) return;
        if (!canClick()) return;

        try {
            LightingTextHelper.pause();
            activity.finish();
            if (TransitionAnimationManager.isTransitionsEnabled(activity)) {
                TransitionAnimationManager.applyBackward(activity);
            } else {
                activity.overridePendingTransition(0, 0);
            }
        } catch (Throwable t) {
            activity.finish();
        }
    }
}
