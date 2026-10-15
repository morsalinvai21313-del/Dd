package com.android.modding.tools.dialogs;

import com.android.modding.tools.R;
import com.android.modding.tools.helpers.AnimatedAvatarBorderView;
import com.android.modding.tools.helpers.MovieCreditsTickerView;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MorsalinDialogHelper {

    private static final String URL_TELEGRAM_MORSALIN = "https://t.me/anonymous_modder_king";
    private static final String URL_TELEGRAM_SANNY = "https://t.me/anonymous_modder_king";
    private static final String URL_YOUTUBE = "https://youtube.com/@anonymous_modder_king";
    private static final String URL_TELEGRAM_CHANNEL = "https://t.me/anonymous_modder_king";
    private static final String URL_TELEGRAM_DISCUSS = "https://t.me/anonymous_modder_king";

    public interface OnConfirmedListener {
        void onConfirmed();
    }

    public static void showResetDialog(Context context, String title, String message, OnConfirmedListener listener) {
        if (context == null) return;
        Dialog dialog = new Dialog(context, R.style.Theme_MyApplication_Dialog);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_custom_confirm);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            int width = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.88);
            dialog.getWindow().setLayout(width, LinearLayout.LayoutParams.WRAP_CONTENT);
        }

        ImageView ivIcon = dialog.findViewById(R.id.iv_dialog_icon);
        TextView tvTitle = dialog.findViewById(R.id.tv_dialog_title);
        TextView tvMsg = dialog.findViewById(R.id.tv_dialog_message);
        Button btnCancel = dialog.findViewById(R.id.btn_dialog_cancel);
        Button btnConfirm = dialog.findViewById(R.id.btn_dialog_confirm);

        ivIcon.setImageResource(R.drawable.ic_refresh);
        if (title != null) tvTitle.setText(title);
        if (message != null) tvMsg.setText(message);
        btnConfirm.setText("Reset Now");

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnConfirm.setOnClickListener(v -> {
            dialog.dismiss();
            if (listener != null) {
                listener.onConfirmed();
            }
        });

        dialog.show();
        applyLightingToDialog(dialog);
    }

    /**
     * Shows the floating modal About Dialog styled exactly as requested in the screenshot:
     * - Floating neon cyan bordered card
     * - Two avatars with rotating cyber rings & auto vertical slide slideshows (3 photos each)
     * - Two developer info cards for MX MORSALIN and DJ SANNY
     * - Individual TELEGRAM buttons
     * - Continuous auto-scrolling credits ticker
     * - CHANNEL & DISCUSS buttons
     * - CLOSE button
     */
    public static void showAboutDialog(Context context) {
        if (context == null) return;

        Dialog dialog = new Dialog(context, R.style.Theme_MyApplication_Dialog);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_about_morsalin);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.85);
            dialog.getWindow().setLayout(width, LinearLayout.LayoutParams.WRAP_CONTENT);
        }

        // Title Lighting Text Animation
        TextView tvTitle = dialog.findViewById(R.id.tv_about_dialog_title);
        if (tvTitle != null) {
            com.android.modding.tools.helpers.LightingTextHelper.attach(tvTitle);
        }

        // Left Avatar (MX MORSALIN with 3 alternating photos)
        AnimatedAvatarBorderView avatarMorsalin = dialog.findViewById(R.id.dialog_avatar_morsalin);
        if (avatarMorsalin != null) {
            avatarMorsalin.setAvatarList(new int[]{
                    R.drawable.img_avatar_morsalin,
                    R.drawable.avatar_morsalin_cyber_1790834216696,
                    R.drawable.avatar_morsalin_neon_1790834232712
            }, 0xFF00E5FF, 0xFF0096C7, 0xFF48CAE4);
        }

        // Right Avatar (DJ SANNY with 3 alternating photos)
        AnimatedAvatarBorderView avatarSanny = dialog.findViewById(R.id.dialog_avatar_sanny);
        if (avatarSanny != null) {
            avatarSanny.setAvatarList(new int[]{
                    R.drawable.img_avatar_sanny,
                    R.drawable.avatar_sanny_dj_1790834248190,
                    R.drawable.avatar_sanny_modder_1790834263619
            }, 0xFF00E5FF, 0xFF0096C7, 0xFF48CAE4);
        }

        // Auto-scrolling movie credits ticker
        MovieCreditsTickerView ticker = dialog.findViewById(R.id.dialog_credits_ticker);
        if (ticker != null) {
            ticker.setCreditLines(new String[]{
                    "Special thanks & mentorship of DJ SANNY.",
                    "His profound insights, creative ideas,",
                    "and constant guidance were the sparks",
                    "that ignited many of the features",
                    "you see today. This app is as much",
                    "a testament to his collaborative spirit",
                    "as it is to my coding efforts.",
                    "",
                    "★ MX MORSALIN & DJ SANNY ★",
                    "Android Modding & Creative Studio",
                    "All Rights Reserved 2025"
            });
        }

        // Social Buttons
        Button btnTelegramMorsalin = dialog.findViewById(R.id.btn_about_telegram_morsalin);
        if (btnTelegramMorsalin != null) {
            btnTelegramMorsalin.setOnClickListener(v -> openUrl(context, URL_TELEGRAM_MORSALIN));
        }

        Button btnYoutubeSanny = dialog.findViewById(R.id.btn_about_youtube_sanny);
        if (btnYoutubeSanny != null) {
            btnYoutubeSanny.setOnClickListener(v -> openUrl(context, URL_YOUTUBE));
        }

        Button btnChannel = dialog.findViewById(R.id.btn_about_channel);
        if (btnChannel != null) {
            btnChannel.setOnClickListener(v -> openUrl(context, URL_TELEGRAM_CHANNEL));
        }

        Button btnDiscuss = dialog.findViewById(R.id.btn_about_discuss);
        if (btnDiscuss != null) {
            btnDiscuss.setOnClickListener(v -> openUrl(context, URL_TELEGRAM_DISCUSS));
        }

        Button btnClose = dialog.findViewById(R.id.btn_about_close);
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
        applyLightingToDialog(dialog);
    }

    public static void showLightingTextDialog(Context context, Runnable onDismissCallback) {
        if (context == null) return;
        Dialog dialog = new Dialog(context, R.style.Theme_MyApplication_Dialog);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_lighting_text_anim);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int w = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.92);
            dialog.getWindow().setLayout(w, LinearLayout.LayoutParams.WRAP_CONTENT);
        }

        com.android.modding.tools.helpers.LightingTextView previewText = dialog.findViewById(R.id.preview_lighting_text);
        androidx.appcompat.widget.SwitchCompat switchToggle = dialog.findViewById(R.id.switch_lighting_text_toggle);
        TextView btnSpeedMinus = dialog.findViewById(R.id.btn_lighting_speed_minus);
        TextView btnSpeedPlus = dialog.findViewById(R.id.btn_lighting_speed_plus);
        TextView tvSpeedVal = dialog.findViewById(R.id.tv_lighting_speed_val);
        Button btnGradientToggle = dialog.findViewById(R.id.btn_lighting_gradient_toggle);
        View viewColorIndicator = dialog.findViewById(R.id.view_lighting_color_indicator);
        LinearLayout layoutColorPalette = dialog.findViewById(R.id.layout_lighting_color_palette);
        Button btnCustomColor = dialog.findViewById(R.id.btn_lighting_custom_color);
        LinearLayout layoutItems = dialog.findViewById(R.id.layout_lighting_text_items);
        Button btnClose = dialog.findViewById(R.id.btn_close_lighting_text_dialog);

        boolean isEnabled = com.android.modding.tools.helpers.LightingTextAnimationManager.isEnabled(context);

        if (tvSpeedVal != null) {
            tvSpeedVal.setText(com.android.modding.tools.helpers.LightingTextAnimationManager.getSavedSpeed(context) + " ms");
        }
        if (btnSpeedMinus != null) {
            btnSpeedMinus.setOnClickListener(v -> {
                int next = Math.max(600, com.android.modding.tools.helpers.LightingTextAnimationManager.getSavedSpeed(context) - 200);
                com.android.modding.tools.helpers.LightingTextAnimationManager.setSavedSpeed(context, next);
                if (tvSpeedVal != null) tvSpeedVal.setText(next + " ms");
                if (previewText != null) previewText.refreshSpeed();
            });
        }
        if (btnSpeedPlus != null) {
            btnSpeedPlus.setOnClickListener(v -> {
                int next = Math.min(4500, com.android.modding.tools.helpers.LightingTextAnimationManager.getSavedSpeed(context) + 200);
                com.android.modding.tools.helpers.LightingTextAnimationManager.setSavedSpeed(context, next);
                if (tvSpeedVal != null) tvSpeedVal.setText(next + " ms");
                if (previewText != null) previewText.refreshSpeed();
            });
        }

        float density = context.getResources().getDisplayMetrics().density;
        int dp6 = (int) (6 * density);
        int dp10 = (int) (10 * density);
        int dp11 = (int) (11 * density);
        int dp14 = (int) (14 * density);

        final Runnable[] rebuildListRef = new Runnable[1];

        final int[] presetColors = {
                0xFF00E5FF, // Cyan
                0xFF00FF66, // Electric Lime
                0xFFFFD600, // Gold
                0xFFFF007F, // Magenta Pink
                0xFF8A2BE2, // Purple
                0xFFFF6A00, // Neon Orange
                0xFFFF0055, // Crimson Red
                0xFF00BBF9, // Sky Blue
                0xFFFFFFFF  // Pure White
        };

        final Runnable[] updateColorAndGradientUI = new Runnable[1];
        updateColorAndGradientUI[0] = () -> {
            boolean gradientOn = com.android.modding.tools.helpers.LightingTextAnimationManager.isGradientEnabled(context);
            int curCol = com.android.modding.tools.helpers.LightingTextAnimationManager.getSavedColor(context);

            if (btnGradientToggle != null) {
                if (gradientOn) {
                    btnGradientToggle.setText("🌈 Flowing Rainbow Gradient: ON");
                    btnGradientToggle.setTextColor(Color.parseColor("#00E5FF"));
                } else {
                    btnGradientToggle.setText("🌈 Flowing Rainbow Gradient: OFF");
                    btnGradientToggle.setTextColor(Color.parseColor("#CCCCCC"));
                }
            }

            if (viewColorIndicator != null) {
                android.graphics.drawable.GradientDrawable ind = new android.graphics.drawable.GradientDrawable();
                ind.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                ind.setColor(gradientOn ? Color.parseColor("#00E5FF") : curCol);
                ind.setStroke((int) (1.5f * density), Color.WHITE);
                viewColorIndicator.setBackground(ind);
            }

            if (layoutColorPalette != null) {
                layoutColorPalette.removeAllViews();
                int circleSize = (int) (26 * density);
                int marginH = (int) (5 * density);

                for (int col : presetColors) {
                    final int colorVal = col;
                    boolean isThisColor = (!gradientOn) && (colorVal == curCol);

                    View circle = new View(context);
                    LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(circleSize, circleSize);
                    clp.setMargins(marginH, 0, marginH, 0);
                    circle.setLayoutParams(clp);

                    android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable();
                    gd.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                    gd.setColor(colorVal);
                    if (isThisColor) {
                        gd.setStroke((int) (3 * density), Color.WHITE);
                    } else {
                        gd.setStroke((int) (1 * density), Color.parseColor("#55FFFFFF"));
                    }
                    circle.setBackground(gd);

                    circle.setOnClickListener(v -> {
                        com.android.modding.tools.helpers.LightingTextAnimationManager.setGradientEnabled(context, false);
                        com.android.modding.tools.helpers.LightingTextAnimationManager.setSavedColor(context, colorVal);
                        updateColorAndGradientUI[0].run();
                        if (previewText != null) previewText.rebuildShader();
                        if (rebuildListRef[0] != null) rebuildListRef[0].run();
                        if (onDismissCallback != null) onDismissCallback.run();
                        showToast(context, R.drawable.ic_code_convert, "Lighting Color", "Color updated");
                    });

                    layoutColorPalette.addView(circle);
                }
            }

            if (previewText != null) {
                previewText.rebuildShader();
            }
        };

        if (btnGradientToggle != null) {
            btnGradientToggle.setOnClickListener(v -> {
                boolean next = !com.android.modding.tools.helpers.LightingTextAnimationManager.isGradientEnabled(context);
                com.android.modding.tools.helpers.LightingTextAnimationManager.setGradientEnabled(context, next);
                updateColorAndGradientUI[0].run();
                if (previewText != null) previewText.rebuildShader();
                if (rebuildListRef[0] != null) rebuildListRef[0].run();
                if (onDismissCallback != null) onDismissCallback.run();
                showToast(context, R.drawable.ic_code_convert, "Gradient Mode",
                        next ? "Flowing Rainbow Gradient: ON" : "Custom Solid Color: ON");
            });
        }

        if (btnCustomColor != null) {
            btnCustomColor.setOnClickListener(v -> {
                int cur = com.android.modding.tools.helpers.LightingTextAnimationManager.getSavedColor(context);
                String hex = String.format("#%06X", (0xFFFFFF & cur));
                ColorPickerDialog colorDialog = new ColorPickerDialog(context, hex, selectedHex -> {
                    try {
                        int parsed = Color.parseColor(selectedHex);
                        com.android.modding.tools.helpers.LightingTextAnimationManager.setGradientEnabled(context, false);
                        com.android.modding.tools.helpers.LightingTextAnimationManager.setSavedColor(context, parsed);
                        updateColorAndGradientUI[0].run();
                        if (previewText != null) previewText.rebuildShader();
                        if (rebuildListRef[0] != null) rebuildListRef[0].run();
                        if (onDismissCallback != null) onDismissCallback.run();
                        showToast(context, R.drawable.ic_code_convert, "Custom Color Set", selectedHex);
                    } catch (Exception ignored) {}
                });
                colorDialog.show();
            });
        }

        updateColorAndGradientUI[0].run();

        if (switchToggle != null) {
            switchToggle.setChecked(isEnabled);
            switchToggle.setOnCheckedChangeListener((btn, checked) -> {
                com.android.modding.tools.helpers.LightingTextAnimationManager.setEnabled(context, checked);
                if (previewText != null) {
                    previewText.setPreviewStyle(com.android.modding.tools.helpers.LightingTextAnimationManager.getSavedStyle(context));
                }
                if (rebuildListRef[0] != null) rebuildListRef[0].run();
                if (onDismissCallback != null) onDismissCallback.run();
                showToast(context, R.drawable.ic_code_convert,
                        "Lighting Text Effect", checked ? "Lighting Text: Enabled" : "Lighting Text: Disabled");
            });
        }

        if (previewText != null) {
            previewText.setPreviewStyle(com.android.modding.tools.helpers.LightingTextAnimationManager.getSavedStyle(context));
        }

        rebuildListRef[0] = () -> {
            if (layoutItems == null) return;
            layoutItems.removeAllViews();
            int currentSelected = com.android.modding.tools.helpers.LightingTextAnimationManager.getSavedStyle(context);
            boolean masterOn = com.android.modding.tools.helpers.LightingTextAnimationManager.isEnabled(context);

            for (int i = 0; i < com.android.modding.tools.helpers.LightingTextAnimationManager.TOTAL_STYLES; i++) {
                final int styleIdx = i;
                String styleName = com.android.modding.tools.helpers.LightingTextAnimationManager.getStyleName(i);
                String styleDesc = com.android.modding.tools.helpers.LightingTextAnimationManager.getStyleDescription(i);
                boolean isSelected = masterOn && (styleIdx == currentSelected);

                LinearLayout card = new LinearLayout(context);
                card.setOrientation(LinearLayout.HORIZONTAL);
                card.setGravity(android.view.Gravity.CENTER_VERTICAL);
                card.setBackgroundResource(R.drawable.morsalin_button_bg);
                card.setClickable(true);
                card.setFocusable(true);
                card.setPadding(dp14, dp10, dp14, dp10);

                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.setMargins(0, 0, 0, dp6);
                card.setLayoutParams(lp);

                int[] colors = com.android.modding.tools.helpers.LightingTextAnimationManager.getColorsForStyle(styleIdx);
                for (int k = 0; k < Math.min(4, colors.length); k++) {
                    View dot = new View(context);
                    android.graphics.drawable.GradientDrawable dotDrawable = new android.graphics.drawable.GradientDrawable();
                    dotDrawable.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                    dotDrawable.setColor(colors[k]);
                    dot.setBackground(dotDrawable);
                    LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp11, dp11);
                    dotLp.setMargins(0, 0, (int)(4 * density), 0);
                    dot.setLayoutParams(dotLp);
                    card.addView(dot);
                }

                LinearLayout textCol = new LinearLayout(context);
                textCol.setOrientation(LinearLayout.VERTICAL);
                LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                colLp.setMargins((int)(4 * density), 0, (int)(6 * density), 0);
                textCol.setLayoutParams(colLp);

                TextView tv = new TextView(context);
                tv.setText(styleName);
                tv.setTextSize(13f);
                tv.setTextColor(isSelected ? Color.parseColor("#00E5FF") : Color.WHITE);
                tv.setTypeface(null, android.graphics.Typeface.BOLD);
                textCol.addView(tv);

                if (styleDesc != null && !styleDesc.isEmpty()) {
                    TextView tvDesc = new TextView(context);
                    tvDesc.setText(styleDesc);
                    tvDesc.setTextSize(10.5f);
                    tvDesc.setTextColor(Color.parseColor("#CCFFFFFF"));
                    textCol.addView(tvDesc);
                }

                card.addView(textCol);

                TextView tvBadge = new TextView(context);
                tvBadge.setText(isSelected ? "✓ ACTIVE" : "SELECT");
                tvBadge.setTextSize(10.5f);
                tvBadge.setTypeface(null, android.graphics.Typeface.BOLD);
                tvBadge.setTextColor(isSelected ? Color.parseColor("#00E5FF") : Color.WHITE);
                tvBadge.setBackgroundResource(R.drawable.dialog_step_button_bg);
                tvBadge.setPadding(dp10, (int)(3 * density), dp10, (int)(3 * density));
                card.addView(tvBadge);

                card.setOnClickListener(v -> {
                    com.android.modding.tools.helpers.LightingTextAnimationManager.setSavedStyle(context, styleIdx);
                    com.android.modding.tools.helpers.LightingTextAnimationManager.setEnabled(context, true);
                    if (switchToggle != null && !switchToggle.isChecked()) {
                        switchToggle.setChecked(true);
                    }
                    if (previewText != null) previewText.setPreviewStyle(styleIdx);
                    if (rebuildListRef[0] != null) rebuildListRef[0].run();
                    if (onDismissCallback != null) onDismissCallback.run();
                    showToast(context, R.drawable.ic_code_convert,
                            "Lighting Text Style Applied", styleName);
                });

                layoutItems.addView(card);
            }
        };
        rebuildListRef[0].run();

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> {
                dialog.dismiss();
                if (onDismissCallback != null) onDismissCallback.run();
            });
        }
        dialog.setOnDismissListener(d -> {
            if (onDismissCallback != null) onDismissCallback.run();
        });
        dialog.show();
        applyLightingToDialog(dialog);
    }

    public static void showAnimatedDividerDialog(Context context, Runnable onDismissCallback) {
        if (context == null) return;

        Dialog dialog = new Dialog(context, R.style.Theme_MyApplication_Dialog);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_animated_divider);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.92);
            dialog.getWindow().setLayout(width, LinearLayout.LayoutParams.WRAP_CONTENT);
        }

        Button btnToggle = dialog.findViewById(R.id.btn_divider_master_toggle);
        Button btnGradientToggle = dialog.findViewById(R.id.btn_divider_gradient_toggle);
        View viewColorIndicator = dialog.findViewById(R.id.view_current_color_indicator);
        Button btnCustomColor = dialog.findViewById(R.id.btn_divider_custom_color);
        LinearLayout layoutColorPalette = dialog.findViewById(R.id.layout_divider_color_palette);
        TextView tvSpeedVal = dialog.findViewById(R.id.tv_divider_speed_val);
        Button btnSpeedMinus = dialog.findViewById(R.id.btn_divider_speed_minus);
        Button btnSpeedPlus = dialog.findViewById(R.id.btn_divider_speed_plus);
        com.android.modding.tools.helpers.AnimatedDividerView previewDivider = dialog.findViewById(R.id.view_dialog_divider_preview);
        LinearLayout layoutItems = dialog.findViewById(R.id.layout_divider_anim_items);
        Button btnClose = dialog.findViewById(R.id.btn_close_divider_dialog);

        boolean isEnabled = com.android.modding.tools.helpers.AnimatedDividerManager.isEnabled(context);
        int curSpeed = com.android.modding.tools.helpers.AnimatedDividerManager.getSavedSpeed(context);

        if (tvSpeedVal != null) {
            tvSpeedVal.setText(curSpeed + " ms");
        }

        if (btnSpeedMinus != null) {
            btnSpeedMinus.setOnClickListener(v -> {
                int spd = com.android.modding.tools.helpers.AnimatedDividerManager.getSavedSpeed(context);
                int next = Math.max(500, spd - 250);
                com.android.modding.tools.helpers.AnimatedDividerManager.setSavedSpeed(context, next);
                if (tvSpeedVal != null) tvSpeedVal.setText(next + " ms");
                if (previewDivider != null) previewDivider.refreshSpeed();
            });
        }

        if (btnSpeedPlus != null) {
            btnSpeedPlus.setOnClickListener(v -> {
                int spd = com.android.modding.tools.helpers.AnimatedDividerManager.getSavedSpeed(context);
                int next = Math.min(3500, spd + 250);
                com.android.modding.tools.helpers.AnimatedDividerManager.setSavedSpeed(context, next);
                if (tvSpeedVal != null) tvSpeedVal.setText(next + " ms");
                if (previewDivider != null) previewDivider.refreshSpeed();
            });
        }

        float density = context.getResources().getDisplayMetrics().density;
        int dp6 = (int) (6 * density);
        int dp10 = (int) (10 * density);
        int dp14 = (int) (14 * density);

        final Runnable[] rebuildListRef = new Runnable[1];

        final int[] presetColors = new int[]{
                0xFF00E5FF, // Cyber Cyan
                0xFF9D4EDD, // Electric Purple
                0xFF00F5D4, // Neon Emerald
                0xFFFF007F, // Neon Pink
                0xFFFF5400, // Fiery Orange
                0xFFFFD166, // Warm Gold
                0xFF3A86FF, // Electric Blue
                0xFFFFFFFF, // Pure White
                0xFFFF0055, // Crimson Red
                0xFF00BBF9  // Sky Blue
        };

        final Runnable[] updateColorAndGradientUI = new Runnable[1];
        updateColorAndGradientUI[0] = () -> {
            boolean gradientOn = com.android.modding.tools.helpers.AnimatedDividerManager.isGradientEnabled(context);
            int curCol = com.android.modding.tools.helpers.AnimatedDividerManager.getSavedColor(context);

            if (btnGradientToggle != null) {
                if (gradientOn) {
                    btnGradientToggle.setText("🌈 Flowing Rainbow Gradient: ON");
                    btnGradientToggle.setTextColor(Color.parseColor("#00E5FF"));
                } else {
                    btnGradientToggle.setText("🌈 Flowing Rainbow Gradient: OFF");
                    btnGradientToggle.setTextColor(Color.parseColor("#CCCCCC"));
                }
            }

            if (viewColorIndicator != null) {
                android.graphics.drawable.GradientDrawable ind = new android.graphics.drawable.GradientDrawable();
                ind.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                ind.setColor(gradientOn ? Color.parseColor("#00E5FF") : curCol);
                ind.setStroke((int) (1.5f * density), Color.WHITE);
                viewColorIndicator.setBackground(ind);
            }

            if (layoutColorPalette != null) {
                layoutColorPalette.removeAllViews();
                int circleSize = (int) (26 * density);
                int marginH = (int) (5 * density);

                for (int col : presetColors) {
                    final int colorVal = col;
                    boolean isThisColor = (!gradientOn) && (colorVal == curCol);

                    View circle = new View(context);
                    LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(circleSize, circleSize);
                    clp.setMargins(marginH, 0, marginH, 0);
                    circle.setLayoutParams(clp);

                    android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable();
                    gd.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                    gd.setColor(colorVal);
                    if (isThisColor) {
                        gd.setStroke((int) (3 * density), Color.WHITE);
                    } else {
                        gd.setStroke((int) (1 * density), Color.parseColor("#55FFFFFF"));
                    }
                    circle.setBackground(gd);

                    circle.setOnClickListener(v -> {
                        com.android.modding.tools.helpers.AnimatedDividerManager.setGradientEnabled(context, false);
                        com.android.modding.tools.helpers.AnimatedDividerManager.setSavedColor(context, colorVal);
                        updateColorAndGradientUI[0].run();
                        if (previewDivider != null) previewDivider.invalidate();
                        if (rebuildListRef[0] != null) rebuildListRef[0].run();
                        if (onDismissCallback != null) onDismissCallback.run();
                        showToast(context, R.drawable.ic_cat_layout, "Divider Color", "Color updated");
                    });

                    layoutColorPalette.addView(circle);
                }
            }

            if (previewDivider != null) {
                previewDivider.invalidate();
            }
        };

        if (btnGradientToggle != null) {
            btnGradientToggle.setOnClickListener(v -> {
                boolean next = !com.android.modding.tools.helpers.AnimatedDividerManager.isGradientEnabled(context);
                com.android.modding.tools.helpers.AnimatedDividerManager.setGradientEnabled(context, next);
                updateColorAndGradientUI[0].run();
                if (previewDivider != null) previewDivider.invalidate();
                if (rebuildListRef[0] != null) rebuildListRef[0].run();
                if (onDismissCallback != null) onDismissCallback.run();
                showToast(context, R.drawable.ic_cat_layout, "Gradient Mode",
                        next ? "Flowing Rainbow Gradient: ON" : "Custom Solid Color: ON");
            });
        }

        if (btnCustomColor != null) {
            btnCustomColor.setOnClickListener(v -> {
                int cur = com.android.modding.tools.helpers.AnimatedDividerManager.getSavedColor(context);
                String hex = String.format("#%06X", (0xFFFFFF & cur));
                ColorPickerDialog colorDialog = new ColorPickerDialog(context, hex, selectedHex -> {
                    try {
                        int parsed = Color.parseColor(selectedHex);
                        com.android.modding.tools.helpers.AnimatedDividerManager.setGradientEnabled(context, false);
                        com.android.modding.tools.helpers.AnimatedDividerManager.setSavedColor(context, parsed);
                        updateColorAndGradientUI[0].run();
                        if (previewDivider != null) previewDivider.invalidate();
                        if (rebuildListRef[0] != null) rebuildListRef[0].run();
                        if (onDismissCallback != null) onDismissCallback.run();
                        showToast(context, R.drawable.ic_cat_layout, "Custom Color Set", selectedHex);
                    } catch (Exception ignored) {}
                });
                colorDialog.show();
            });
        }

        updateColorAndGradientUI[0].run();

        Runnable updateToggleUI = () -> {
            boolean on = com.android.modding.tools.helpers.AnimatedDividerManager.isEnabled(context);
            if (btnToggle != null) {
                btnToggle.setText(on ? "⚡ Divider Animation: ON" : "⚪ Divider Animation: OFF");
                btnToggle.setTextColor(on ? Color.parseColor("#00E5FF") : Color.parseColor("#AAAAAA"));
            }
            if (previewDivider != null) {
                previewDivider.setPreviewStyle(on ? com.android.modding.tools.helpers.AnimatedDividerManager.getSavedStyle(context) : -1);
            }
        };
        updateToggleUI.run();

        if (btnToggle != null) {
            btnToggle.setOnClickListener(v -> {
                boolean on = !com.android.modding.tools.helpers.AnimatedDividerManager.isEnabled(context);
                com.android.modding.tools.helpers.AnimatedDividerManager.setEnabled(context, on);
                updateToggleUI.run();
                if (rebuildListRef[0] != null) rebuildListRef[0].run();
                if (onDismissCallback != null) onDismissCallback.run();
                showToast(context, R.drawable.ic_cat_layout,
                        "Divider Animation", on ? "Divider Animation: Enabled" : "Divider Animation: Disabled");
            });
        }

        rebuildListRef[0] = () -> {
            if (layoutItems == null) return;
            layoutItems.removeAllViews();
            int currentSelected = com.android.modding.tools.helpers.AnimatedDividerManager.getSavedStyle(context);
            boolean masterOn = com.android.modding.tools.helpers.AnimatedDividerManager.isEnabled(context);

            for (int i = 0; i < com.android.modding.tools.helpers.AnimatedDividerManager.TOTAL_STYLES; i++) {
                final int styleIdx = i;
                String styleName = com.android.modding.tools.helpers.AnimatedDividerManager.getStyleName(i);
                String styleDesc = com.android.modding.tools.helpers.AnimatedDividerManager.getStyleDescription(i);
                boolean isSelected = masterOn && (styleIdx == currentSelected);

                LinearLayout card = new LinearLayout(context);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setBackgroundResource(R.drawable.morsalin_button_bg);
                card.setClickable(true);
                card.setFocusable(true);
                card.setPadding(dp14, dp10, dp14, dp10);

                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.setMargins(0, 0, 0, dp6);
                card.setLayoutParams(lp);

                LinearLayout topRow = new LinearLayout(context);
                topRow.setOrientation(LinearLayout.HORIZONTAL);
                topRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
                LinearLayout.LayoutParams topRowLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                topRow.setLayoutParams(topRowLp);

                TextView tv = new TextView(context);
                tv.setText(styleName);
                tv.setTextSize(13f);
                tv.setTextColor(isSelected ? Color.parseColor("#00E5FF") : Color.WHITE);
                tv.setTypeface(null, android.graphics.Typeface.BOLD);
                LinearLayout.LayoutParams tvLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                tv.setLayoutParams(tvLp);
                topRow.addView(tv);

                TextView tvBadge = new TextView(context);
                tvBadge.setText(isSelected ? "✓ ACTIVE" : "SELECT");
                tvBadge.setTextSize(10.5f);
                tvBadge.setTypeface(null, android.graphics.Typeface.BOLD);
                tvBadge.setTextColor(isSelected ? Color.parseColor("#00E5FF") : Color.WHITE);
                tvBadge.setBackgroundResource(R.drawable.dialog_step_button_bg);
                tvBadge.setPadding(dp10, (int)(3 * density), dp10, (int)(3 * density));
                topRow.addView(tvBadge);

                card.addView(topRow);

                if (styleDesc != null && !styleDesc.isEmpty()) {
                    TextView tvDesc = new TextView(context);
                    tvDesc.setText(styleDesc);
                    tvDesc.setTextSize(10.5f);
                    tvDesc.setTextColor(Color.parseColor("#CCFFFFFF"));
                    LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    descLp.setMargins(0, (int)(2 * density), 0, (int)(4 * density));
                    tvDesc.setLayoutParams(descLp);
                    card.addView(tvDesc);
                }

                com.android.modding.tools.helpers.AnimatedDividerView inlinePreview =
                        new com.android.modding.tools.helpers.AnimatedDividerView(context);
                inlinePreview.setPreviewStyle(styleIdx);
                LinearLayout.LayoutParams prevLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, (int)(10 * density));
                prevLp.setMargins(0, (int)(4 * density), 0, (int)(2 * density));
                inlinePreview.setLayoutParams(prevLp);
                card.addView(inlinePreview);

                card.setOnClickListener(v -> {
                    com.android.modding.tools.helpers.AnimatedDividerManager.setSavedStyle(context, styleIdx);
                    com.android.modding.tools.helpers.AnimatedDividerManager.setEnabled(context, true);
                    updateToggleUI.run();
                    if (previewDivider != null) previewDivider.setPreviewStyle(styleIdx);
                    if (rebuildListRef[0] != null) rebuildListRef[0].run();
                    if (onDismissCallback != null) onDismissCallback.run();
                    showToast(context, R.drawable.ic_cat_layout,
                            "Divider Style Applied", styleName);
                });

                layoutItems.addView(card);
            }
        };
        rebuildListRef[0].run();

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> {
                dialog.dismiss();
                if (onDismissCallback != null) onDismissCallback.run();
            });
        }
        dialog.setOnDismissListener(d -> {
            if (onDismissCallback != null) onDismissCallback.run();
        });
        dialog.show();
        applyLightingToDialog(dialog);
    }

    private static void applyLightingToDialog(Dialog dialog) {
        if (dialog != null && dialog.getWindow() != null) {
            View decor = dialog.getWindow().getDecorView();
            if (decor != null) {
                decor.post(() -> com.android.modding.tools.helpers.LightingTextHelper.applyToViewTree(decor));
            }
        }
    }

    private static void showToast(Context context, int iconRes, String title, String msg) {
        if (context instanceof Activity) {
            com.android.modding.tools.helpers.MorsalinToast.show((Activity) context, iconRes, title, msg);
        } else if (context != null) {
            Toast.makeText(context, title + ": " + msg, Toast.LENGTH_SHORT).show();
        }
    }

    private static void openUrl(Context context, String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            context.startActivity(intent);
        } catch (Exception ignored) {}
    }
}
