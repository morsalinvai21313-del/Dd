package com.android.modding.tools.activities;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.modding.tools.R;
import com.android.modding.tools.helpers.FileExporter;
import com.android.modding.tools.helpers.GlobalTouchParticleManager;
import com.android.modding.tools.helpers.MorsalinToast;
import com.android.modding.tools.helpers.SmaliToastGenerator;
import com.android.modding.tools.helpers.ToastPreviewHelper;
import com.android.modding.tools.helpers.TransitionAnimationManager;

public class ColorfulToastActivity extends AppCompatActivity {

    private EditText etMessage;
    private TextView tvPreviewToastBubble;
    private LinearLayout layoutBgColorChips;
    private Button btnCorner8, btnCorner16, btnCorner28;
    private Button btnModeToast, btnModeDialog;
    private TextView tvCardCodeTitle;
    private TextView tvGeneratedSmali;

    private int selectedBgColor = 0xFFFF1744; // Crimson (as in user screenshot)
    private int selectedTextColor = Color.WHITE;
    private int selectedCornerRadiusDp = 28;
    private int selectedStrokeColor = 0xFF00E5FF;
    private int selectedStrokeWidthDp = 2;

    private boolean isDialogMode = false;

    private static final int[] PRESET_COLORS = {
            0xFFFF1744, // Electric Crimson (User Screenshot)
            0xFF00E5FF, // Neon Cyan
            0xFF00E676, // Matrix Green
            0xFF7C4DFF, // Neon Purple
            0xFFFFD600, // Cyber Gold
            0xFFFF6D00, // Sunset Orange
            0xFF1E222D, // Dark Obsidian
            0xFFE040FB  // Neon Pink
    };

    private static final String[] PRESET_NAMES = {
            "Crimson", "Cyan", "Green", "Purple", "Gold", "Orange", "Dark", "Pink"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_colorful_toast);

        GlobalTouchParticleManager.attach(this);
        initViews();
        buildColorChips();
        updateVisualPreview();
        generateSmaliCode();
    }

    private void initViews() {
        findViewById(R.id.btn_toast_back).setOnClickListener(v -> {
            finish();
            TransitionAnimationManager.applyBackward(this);
        });

        findViewById(R.id.btn_toast_reset).setOnClickListener(v -> {
            etMessage.setText("Neon Toast by Morsalin");
            selectedBgColor = 0xFFFF1744;
            selectedTextColor = Color.WHITE;
            selectedCornerRadiusDp = 28;
            isDialogMode = false;
            updateModeButtons();
            buildColorChips();
            updateCornerButtons();
            updateVisualPreview();
            generateSmaliCode();
            MorsalinToast.show(this, R.drawable.ic_refresh, "Reset", "Values restored to default.");
        });

        etMessage = findViewById(R.id.et_toast_message);
        tvPreviewToastBubble = findViewById(R.id.tv_preview_toast_bubble);
        layoutBgColorChips = findViewById(R.id.layout_bg_color_chips);
        btnCorner8 = findViewById(R.id.btn_corner_8);
        btnCorner16 = findViewById(R.id.btn_corner_16);
        btnCorner28 = findViewById(R.id.btn_corner_28);
        btnModeToast = findViewById(R.id.btn_mode_toast);
        btnModeDialog = findViewById(R.id.btn_mode_dialog);
        tvCardCodeTitle = findViewById(R.id.tv_card_code_title);
        tvGeneratedSmali = findViewById(R.id.tv_generated_smali);

        btnCorner8.setOnClickListener(v -> {
            selectedCornerRadiusDp = 8;
            updateCornerButtons();
            updateVisualPreview();
            generateSmaliCode();
        });

        btnCorner16.setOnClickListener(v -> {
            selectedCornerRadiusDp = 16;
            updateCornerButtons();
            updateVisualPreview();
            generateSmaliCode();
        });

        btnCorner28.setOnClickListener(v -> {
            selectedCornerRadiusDp = 28;
            updateCornerButtons();
            updateVisualPreview();
            generateSmaliCode();
        });

        btnModeToast.setOnClickListener(v -> {
            isDialogMode = false;
            updateModeButtons();
            generateSmaliCode();
        });

        btnModeDialog.setOnClickListener(v -> {
            isDialogMode = true;
            updateModeButtons();
            generateSmaliCode();
        });

        tvPreviewToastBubble.setOnClickListener(v -> testToast());

        etMessage.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                updateVisualPreview();
                generateSmaliCode();
            }
        });

        findViewById(R.id.btn_test_toast).setOnClickListener(v -> testToast());
        findViewById(R.id.btn_generate_smali).setOnClickListener(v -> {
            generateSmaliCode();
            MorsalinToast.show(this, R.drawable.ic_code_convert, "Smali Generated", "Ready to paste into target APK!");
        });

        findViewById(R.id.btn_copy_smali).setOnClickListener(v -> copySmaliCode());
        findViewById(R.id.btn_save_smali).setOnClickListener(v -> saveSmaliToFile());
        findViewById(R.id.btn_share_smali).setOnClickListener(v -> shareSmaliCode());

        updateCornerButtons();
        updateModeButtons();
    }

    private void updateModeButtons() {
        if (!isDialogMode) {
            btnModeToast.setBackgroundResource(R.drawable.morsalin_button_bg);
            btnModeToast.setTextColor(getResources().getColor(R.color.morsalin_cyan));
            btnModeDialog.setBackgroundResource(R.drawable.dialog_step_button_bg);
            btnModeDialog.setTextColor(Color.WHITE);
            tvCardCodeTitle.setText("COLORFUL SMALI HOOK");
        } else {
            btnModeDialog.setBackgroundResource(R.drawable.morsalin_button_bg);
            btnModeDialog.setTextColor(getResources().getColor(R.color.morsalin_cyan));
            btnModeToast.setBackgroundResource(R.drawable.dialog_step_button_bg);
            btnModeToast.setTextColor(Color.WHITE);
            tvCardCodeTitle.setText("UNIVERSAL DIALOG HOOK");
        }
    }

    private void buildColorChips() {
        layoutBgColorChips.removeAllViews();
        for (int i = 0; i < PRESET_COLORS.length; i++) {
            final int color = PRESET_COLORS[i];
            final String name = PRESET_NAMES[i];
            final boolean isSelected = (color == selectedBgColor);

            TextView chip = new TextView(this);
            chip.setText(name);
            chip.setTextSize(11f);
            chip.setTypeface(null, android.graphics.Typeface.BOLD);
            chip.setPadding(dpToPx(14), dpToPx(7), dpToPx(14), dpToPx(7));

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            lp.setMargins(0, 0, dpToPx(8), 0);
            chip.setLayoutParams(lp);

            GradientDrawable gd = new GradientDrawable();
            gd.setColor(color);
            gd.setCornerRadius(dpToPx(16));
            if (isSelected) {
                gd.setStroke(dpToPx(2), Color.WHITE);
                chip.setTextColor(color == 0xFF1E222D ? Color.WHITE : Color.BLACK);
            } else {
                chip.setTextColor(color == 0xFF1E222D ? 0xFFAAAAAA : 0xDD000000);
            }
            chip.setBackground(gd);

            chip.setOnClickListener(v -> {
                selectedBgColor = color;
                if (color == 0xFF00E5FF || color == 0xFFFFD600 || color == 0xFF00E676) {
                    selectedTextColor = 0xFF0A0E17;
                } else {
                    selectedTextColor = Color.WHITE;
                }
                buildColorChips();
                updateVisualPreview();
                generateSmaliCode();
            });

            layoutBgColorChips.addView(chip);
        }
    }

    private void updateCornerButtons() {
        btnCorner8.setBackgroundResource(selectedCornerRadiusDp == 8 ? R.drawable.morsalin_button_bg : R.drawable.dialog_step_button_bg);
        btnCorner8.setTextColor(selectedCornerRadiusDp == 8 ? getResources().getColor(R.color.morsalin_cyan) : Color.WHITE);

        btnCorner16.setBackgroundResource(selectedCornerRadiusDp == 16 ? R.drawable.morsalin_button_bg : R.drawable.dialog_step_button_bg);
        btnCorner16.setTextColor(selectedCornerRadiusDp == 16 ? getResources().getColor(R.color.morsalin_cyan) : Color.WHITE);

        btnCorner28.setBackgroundResource(selectedCornerRadiusDp == 28 ? R.drawable.morsalin_button_bg : R.drawable.dialog_step_button_bg);
        btnCorner28.setTextColor(selectedCornerRadiusDp == 28 ? getResources().getColor(R.color.morsalin_cyan) : Color.WHITE);
    }

    private void updateVisualPreview() {
        String msg = etMessage.getText().toString();
        if (msg.trim().isEmpty()) msg = "Neon Toast by Morsalin";
        tvPreviewToastBubble.setText(msg);
        tvPreviewToastBubble.setTextColor(selectedTextColor);

        GradientDrawable gd = new GradientDrawable();
        gd.setColor(selectedBgColor);
        gd.setCornerRadius(dpToPx(selectedCornerRadiusDp));
        if (selectedStrokeWidthDp > 0) {
            gd.setStroke(dpToPx(selectedStrokeWidthDp), selectedStrokeColor);
        }
        tvPreviewToastBubble.setBackground(gd);
    }

    private void generateSmaliCode() {
        String msg = etMessage.getText().toString();
        if (msg.trim().isEmpty()) msg = "Neon Toast by Morsalin";

        if (!isDialogMode) {
            String smali = SmaliToastGenerator.generateColorfulToast(
                    msg, selectedBgColor, selectedTextColor, selectedCornerRadiusDp,
                    selectedStrokeColor, selectedStrokeWidthDp, true
            );
            tvGeneratedSmali.setText(smali);
        } else {
            String smali = SmaliToastGenerator.generateUniversalDialog(
                    "Morsalin VIP Alert", msg, "CONFIRM"
            );
            tvGeneratedSmali.setText(smali);
        }
    }

    private void testToast() {
        String msg = etMessage.getText().toString().trim();
        if (msg.isEmpty()) msg = "Neon Toast by Morsalin";

        if (!isDialogMode) {
            ToastPreviewHelper.showColorfulPreview(
                    this, msg, selectedBgColor, selectedTextColor,
                    selectedCornerRadiusDp, selectedStrokeColor, selectedStrokeWidthDp, true
            );
        } else {
            new AlertDialog.Builder(this)
                    .setTitle("Morsalin VIP Alert")
                    .setMessage(msg)
                    .setPositiveButton("CONFIRM", null)
                    .show();
        }
    }

    private void copySmaliCode() {
        String code = tvGeneratedSmali.getText().toString();
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("Colorful Smali Hook", code));
            MorsalinToast.show(this, R.drawable.ic_content_copy, "Copied!", "Code copied to clipboard.");
        }
    }

    private void saveSmaliToFile() {
        String code = tvGeneratedSmali.getText().toString();
        FileExporter.exportText(this, code, isDialogMode ? "Morsalin_Dialog_Hook.smali" : "Morsalin_Colorful_Toast.smali");
    }

    private void shareSmaliCode() {
        String code = tvGeneratedSmali.getText().toString();
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, "Morsalin Smali Hook");
        intent.putExtra(Intent.EXTRA_TEXT, code);
        startActivity(Intent.createChooser(intent, "Share Smali"));
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        TransitionAnimationManager.applyBackward(this);
    }
}
