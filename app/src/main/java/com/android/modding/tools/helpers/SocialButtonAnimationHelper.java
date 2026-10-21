package com.android.modding.tools.helpers;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.View;

/**
 * Manages Social Media Links & Buttons across the app.
 */
public class SocialButtonAnimationHelper {

    public static final String URL_TELEGRAM = "https://t.me/anonymous_modder_king";
    public static final String URL_FACEBOOK = "https://www.facebook.com/share/19bhVG8oJF/";

    public static final int STYLE_OFF = 0;

    public static int getSavedStyle(Context context) {
        return STYLE_OFF;
    }

    public static void setSavedStyle(Context context, int style) {}

    public static boolean isEnabled(Context context) {
        return false;
    }

    public static void setEnabled(Context context, boolean enabled) {}

    public static int getSavedDuration(Context context) {
        return 120;
    }

    public static void setSavedDuration(Context context, int durationMs) {}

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
            }
        }
    }

    public static void playIconAnimation(View v, Context context, Runnable onEnd) {
        if (onEnd != null) onEnd.run();
    }

    public static void animateAndOpen(View v, String url, Context context) {
        openUrl(url, context);
    }

    public static void openUrl(String url, Context context) {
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
