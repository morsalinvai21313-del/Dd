package com.android.modding.tools.dialogmaker;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.BounceInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.modding.tools.R;
import com.android.modding.tools.helpers.MorsalinToast;

public class DialogPreviewHelper {

    public static final int[] ICON_RES = {
            R.drawable.ic_about_dev,
            R.drawable.ic_code_convert,
            R.drawable.ic_save,
            R.drawable.ic_refresh,
            0
    };

    public static int parseColorSafe(String hex, int fallback) {
        if (hex == null || hex.trim().isEmpty()) return fallback;
        try {
            return Color.parseColor(hex.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    public static int dpToPx(Context context, int dp) {
        if (context == null) return dp * 2;
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, context.getResources().getDisplayMetrics());
    }

    public static GradientDrawable buildDialogDrawable(DialogConfig config, Context context) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(parseColorSafe(config.bgHex, 0xFF0C2230));
        gd.setCornerRadius(dpToPx(context, config.cornerRadiusDp));
        gd.setStroke(dpToPx(context, config.borderWidthDp), parseColorSafe(config.borderHex, 0xFF00E5FF));
        int pad = dpToPx(context, config.paddingDp);
        gd.setPadding(pad, pad, pad, pad);
        return gd;
    }

    public static GradientDrawable buildButtonDrawable(DialogConfig config, String bgHex, Context context) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setColor(parseColorSafe(bgHex, 0xFF122C3D));
        gd.setCornerRadius(dpToPx(context, Math.max(4, config.cornerRadiusDp / 2)));
        gd.setStroke(dpToPx(context, 1), parseColorSafe(config.borderHex, 0xFF00E5FF));
        return gd;
    }

    public static void showInteractiveTestDialog(Activity activity, DialogConfig config) {
        if (activity == null || activity.isFinishing()) return;

        Dialog dialog = new Dialog(activity, R.style.Theme_MyApplication_Dialog);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(config.cancelable);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = dpToPx(activity, config.paddingDp);
        root.setPadding(pad, pad, pad, pad);
        root.setBackground(buildDialogDrawable(config, activity));

        // 1. Image / Icon / Badge
        if (config.hasNoticeBadge) {
            TextView tvBadge = new TextView(activity);
            tvBadge.setText(config.noticeBadgeText);
            tvBadge.setTextColor(parseColorSafe(config.noticeBadgeBgHex, 0xFFFFB703));
            tvBadge.setTextSize(11f);
            tvBadge.setTypeface(null, android.graphics.Typeface.BOLD);
            tvBadge.setPadding(dpToPx(activity, 10), dpToPx(activity, 3), dpToPx(activity, 10), dpToPx(activity, 3));
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(0x25FFFFFF);
            badgeBg.setCornerRadius(dpToPx(activity, 8));
            tvBadge.setBackground(badgeBg);
            root.addView(tvBadge);
        }

        if (config.hasImage) {
            ImageView iv = new ImageView(activity);
            if ("ICON".equalsIgnoreCase(config.imageKind)) {
                int res = ICON_RES[Math.min(config.iconResIndex, ICON_RES.length - 1)];
                if (res != 0) {
                    iv.setImageResource(res);
                    iv.setColorFilter(parseColorSafe(config.borderHex, Color.CYAN));
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dpToPx(activity, 40), dpToPx(activity, 40));
                    lp.topMargin = dpToPx(activity, 6);
                    root.addView(iv, lp);
                }
            } else if ("AVATAR".equalsIgnoreCase(config.imageKind)) {
                int avatarRes = R.drawable.avatar_morsalin_cyber_1790834216696;
                if ("Morsalin Neon".equalsIgnoreCase(config.avatarPreset)) {
                    avatarRes = R.drawable.avatar_morsalin_neon_1790834232712;
                } else if ("Sanny DJ".equalsIgnoreCase(config.avatarPreset)) {
                    avatarRes = R.drawable.avatar_sanny_dj_1790834248190;
                } else if ("Sanny Modder".equalsIgnoreCase(config.avatarPreset)) {
                    avatarRes = R.drawable.avatar_sanny_modder_1790834263619;
                }
                iv.setImageResource(avatarRes);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dpToPx(activity, 64), dpToPx(activity, 64));
                lp.topMargin = dpToPx(activity, 6);
                root.addView(iv, lp);
            }
        }

        // 2. Title
        if (config.titleVisible) {
            TextView tvTitle = new TextView(activity);
            tvTitle.setText(config.titleText);
            tvTitle.setTextSize(config.titleSizeSp);
            tvTitle.setTextColor(parseColorSafe(config.titleColorHex, Color.CYAN));
            tvTitle.setGravity(Gravity.CENTER);
            if (config.titleBold) tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dpToPx(activity, 8);
            root.addView(tvTitle, lp);
        }

        // 3. Subtitle
        if (config.subtitleVisible && config.subtitleText != null && !config.subtitleText.isEmpty()) {
            TextView tvSub = new TextView(activity);
            tvSub.setText(config.subtitleText);
            tvSub.setTextSize(config.subtitleSizeSp);
            tvSub.setTextColor(parseColorSafe(config.subtitleColorHex, 0xFF00FF88));
            tvSub.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dpToPx(activity, 4);
            root.addView(tvSub, lp);
        }

        // 4. Message
        if (config.messageVisible && config.messageText != null && !config.messageText.isEmpty()) {
            TextView tvMsg = new TextView(activity);
            tvMsg.setText(config.messageText);
            tvMsg.setTextSize(config.messageSizeSp);
            tvMsg.setTextColor(parseColorSafe(config.messageColorHex, Color.WHITE));
            tvMsg.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dpToPx(activity, 10);
            root.addView(tvMsg, lp);
        }

        // 5. Button Row
        LinearLayout btnRow = new LinearLayout(activity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lpRow = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(activity, 44));
        lpRow.topMargin = dpToPx(activity, 16);

        if (config.buttonCount >= 2) {
            Button b1 = new Button(activity);
            b1.setText(config.btn1Text);
            b1.setTextSize(12.5f);
            b1.setTextColor(parseColorSafe(config.btn1ColorHex, Color.WHITE));
            b1.setBackground(buildButtonDrawable(config, config.btn1BgHex, activity));
            LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            lp1.rightMargin = dpToPx(activity, 4);
            b1.setOnClickListener(v -> handleAction(activity, config.btn1Action, config.btn1Url, config.btn1Text, dialog));
            btnRow.addView(b1, lp1);
        }

        if (config.buttonCount == 3) {
            Button b2 = new Button(activity);
            b2.setText(config.btn2Text);
            b2.setTextSize(12.5f);
            b2.setTextColor(parseColorSafe(config.btn2ColorHex, Color.WHITE));
            b2.setBackground(buildButtonDrawable(config, config.btn2BgHex, activity));
            LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            lp2.leftMargin = dpToPx(activity, 2);
            lp2.rightMargin = dpToPx(activity, 2);
            b2.setOnClickListener(v -> handleAction(activity, config.btn2Action, config.btn2Url, config.btn2Text, dialog));
            btnRow.addView(b2, lp2);
        }

        Button b3 = new Button(activity);
        b3.setText(config.btn3Text);
        b3.setTextSize(12.5f);
        b3.setTextColor(parseColorSafe(config.btn3ColorHex, Color.CYAN));
        b3.setBackground(buildButtonDrawable(config, config.btn3BgHex, activity));
        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        if (config.buttonCount >= 2) lp3.leftMargin = dpToPx(activity, 4);
        b3.setOnClickListener(v -> handleAction(activity, config.btn3Action, config.btn3Url, config.btn3Text, dialog));
        btnRow.addView(b3, lp3);

        root.addView(btnRow, lpRow);
        dialog.setContentView(root);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            int screenWidth = activity.getResources().getDisplayMetrics().widthPixels;
            int w = (int) (screenWidth * (config.widthPct / 100f));
            dialog.getWindow().setLayout(w, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        dialog.show();
        playOpeningAnimation(root, config.openAnimMode);
    }

    private static void handleAction(Activity activity, String action, String param, String label, Dialog dialog) {
        if (dialog != null) {
            try { dialog.dismiss(); } catch (Exception ignored) {}
        }
        if (DialogConfig.ACTION_OPEN_URL.equals(action) && param != null && !param.trim().isEmpty()) {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(param.trim()));
                activity.startActivity(intent);
            } catch (Exception e) {
                MorsalinToast.show(activity, R.drawable.ic_cat_arrow, "Action", "Opening URL: " + param);
            }
        } else if (DialogConfig.ACTION_COPY_TEXT.equals(action)) {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("DialogText", param != null ? param : label));
                MorsalinToast.show(activity, R.drawable.ic_content_copy, "Copied", "Copied to clipboard!");
            }
        } else if (DialogConfig.ACTION_SHOW_TOAST.equals(action)) {
            MorsalinToast.show(activity, R.drawable.ic_about_dev, label, param != null ? param : "Dialog Action Triggered!");
        } else {
            MorsalinToast.show(activity, R.drawable.ic_about_dev, "Dialog Dismissed", "Action: " + label);
        }
    }

    public static void playOpeningAnimation(View view, String mode) {
        if (view == null) return;
        if ("Fade".equalsIgnoreCase(mode)) {
            ObjectAnimator oa = ObjectAnimator.ofFloat(view, View.ALPHA, 0.1f, 1f);
            oa.setDuration(320);
            oa.start();
        } else if ("Slide".equalsIgnoreCase(mode)) {
            ObjectAnimator oa = ObjectAnimator.ofFloat(view, View.TRANSLATION_Y, 100f, 0f);
            oa.setDuration(360);
            oa.setInterpolator(new OvershootInterpolator(1.2f));
            oa.start();
        } else if ("Bounce".equalsIgnoreCase(mode)) {
            PropertyValuesHolder pvhX = PropertyValuesHolder.ofFloat(View.SCALE_X, 0.5f, 1.06f, 0.96f, 1f);
            PropertyValuesHolder pvhY = PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.5f, 1.06f, 0.96f, 1f);
            ObjectAnimator oa = ObjectAnimator.ofPropertyValuesHolder(view, pvhX, pvhY);
            oa.setDuration(460);
            oa.setInterpolator(new BounceInterpolator());
            oa.start();
        } else { // Zoom / Scale
            PropertyValuesHolder pvhX = PropertyValuesHolder.ofFloat(View.SCALE_X, 0.35f, 1f);
            PropertyValuesHolder pvhY = PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.35f, 1f);
            PropertyValuesHolder pvhA = PropertyValuesHolder.ofFloat(View.ALPHA, 0.2f, 1f);
            ObjectAnimator oa = ObjectAnimator.ofPropertyValuesHolder(view, pvhX, pvhY, pvhA);
            oa.setDuration(340);
            oa.setInterpolator(new OvershootInterpolator(1.3f));
            oa.start();
        }
    }
}
