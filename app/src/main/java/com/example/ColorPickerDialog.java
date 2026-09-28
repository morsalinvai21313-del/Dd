package com.example;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

public class ColorPickerDialog extends Dialog {

    public interface OnColorSelectedListener {
        void onColorSelected(String hexColor);
    }

    private final String initialHex;
    private final OnColorSelectedListener listener;
    private OnColorSelectedListener liveListener;

    private View viewColorPreview;
    private EditText etHexInput;
    private SeekBar seekAlpha, seekRed, seekGreen, seekBlue;
    private TextView tvAlphaVal, tvRedVal, tvGreenVal, tvBlueVal;
    private boolean isUpdatingFromCode = false;

    private static final String[] PRESET_COLORS = {
            "#00FFFF", "#FF007F", "#00FF66", "#FFEE00", "#FF6600",
            "#0088FF", "#AA00FF", "#FFFFFF", "#000000", "#1E2A24", "#00000000"
    };

    public ColorPickerDialog(Context context, String initialHex, OnColorSelectedListener listener) {
        super(context, R.style.Theme_MyApplication_Dialog);
        this.initialHex = initialHex != null ? initialHex : "#00FFFF";
        this.listener = listener;
    }

    public ColorPickerDialog(Context context, String initialHex, OnColorSelectedListener liveListener, OnColorSelectedListener finalListener) {
        super(context, R.style.Theme_MyApplication_Dialog);
        this.initialHex = initialHex != null ? initialHex : "#00FFFF";
        this.liveListener = liveListener;
        this.listener = finalListener;
    }

    public ColorPickerDialog setLiveListener(OnColorSelectedListener liveListener) {
        this.liveListener = liveListener;
        return this;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_color_picker);

        if (getWindow() != null) {
            getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            getWindow().setLayout((int) (getContext().getResources().getDisplayMetrics().widthPixels * 0.90),
                    LinearLayout.LayoutParams.WRAP_CONTENT);
        }

        viewColorPreview = findViewById(R.id.view_color_preview);
        etHexInput = findViewById(R.id.et_hex_input);

        seekAlpha = findViewById(R.id.seek_alpha);
        seekRed = findViewById(R.id.seek_red);
        seekGreen = findViewById(R.id.seek_green);
        seekBlue = findViewById(R.id.seek_blue);

        tvAlphaVal = findViewById(R.id.tv_alpha_val);
        tvRedVal = findViewById(R.id.tv_red_val);
        tvGreenVal = findViewById(R.id.tv_green_val);
        tvBlueVal = findViewById(R.id.tv_blue_val);

        Button btnAlphaMinus = findViewById(R.id.btn_alpha_minus);
        Button btnAlphaPlus = findViewById(R.id.btn_alpha_plus);
        Button btnRedMinus = findViewById(R.id.btn_red_minus);
        Button btnRedPlus = findViewById(R.id.btn_red_plus);
        Button btnGreenMinus = findViewById(R.id.btn_green_minus);
        Button btnGreenPlus = findViewById(R.id.btn_green_plus);
        Button btnBlueMinus = findViewById(R.id.btn_blue_minus);
        Button btnBluePlus = findViewById(R.id.btn_blue_plus);

        Button btnCancel = findViewById(R.id.btn_cancel_color);
        Button btnSet = findViewById(R.id.btn_set_color);
        LinearLayout layoutPresets = findViewById(R.id.layout_preset_colors);

        // Populate preset colors
        for (String preset : PRESET_COLORS) {
            View chip = new View(getContext());
            int size = (int) LiveDrawableRenderer.dpToPx(getContext(), 28);
            int margin = (int) LiveDrawableRenderer.dpToPx(getContext(), 4);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
            lp.setMargins(margin, margin, margin, margin);
            chip.setLayoutParams(lp);

            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor(LiveDrawableRenderer.parseColorSafe(preset, Color.GRAY));
            gd.setStroke((int) LiveDrawableRenderer.dpToPx(getContext(), 1), Color.CYAN);
            chip.setBackground(gd);

            chip.setOnClickListener(v -> {
                parseAndSetColor(preset);
                notifyLiveChange();
                if (listener != null) {
                    listener.onColorSelected(preset);
                }
                dismiss();
            });
            layoutPresets.addView(chip);
        }

        // Stepper buttons
        btnAlphaMinus.setOnClickListener(v -> {
            seekAlpha.setProgress(Math.max(0, seekAlpha.getProgress() - 10));
            updateFromSliders();
        });
        btnAlphaPlus.setOnClickListener(v -> {
            seekAlpha.setProgress(Math.min(255, seekAlpha.getProgress() + 10));
            updateFromSliders();
        });
        btnRedMinus.setOnClickListener(v -> {
            seekRed.setProgress(Math.max(0, seekRed.getProgress() - 10));
            updateFromSliders();
        });
        btnRedPlus.setOnClickListener(v -> {
            seekRed.setProgress(Math.min(255, seekRed.getProgress() + 10));
            updateFromSliders();
        });
        btnGreenMinus.setOnClickListener(v -> {
            seekGreen.setProgress(Math.max(0, seekGreen.getProgress() - 10));
            updateFromSliders();
        });
        btnGreenPlus.setOnClickListener(v -> {
            seekGreen.setProgress(Math.min(255, seekGreen.getProgress() + 10));
            updateFromSliders();
        });
        btnBlueMinus.setOnClickListener(v -> {
            seekBlue.setProgress(Math.max(0, seekBlue.getProgress() - 10));
            updateFromSliders();
        });
        btnBluePlus.setOnClickListener(v -> {
            seekBlue.setProgress(Math.min(255, seekBlue.getProgress() + 10));
            updateFromSliders();
        });

        SeekBar.OnSeekBarChangeListener seekListener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    updateFromSliders();
                }
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        };

        seekAlpha.setOnSeekBarChangeListener(seekListener);
        seekRed.setOnSeekBarChangeListener(seekListener);
        seekGreen.setOnSeekBarChangeListener(seekListener);
        seekBlue.setOnSeekBarChangeListener(seekListener);

        etHexInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                if (isUpdatingFromCode) return;
                String text = s.toString().trim();
                if (text.startsWith("#") && (text.length() == 7 || text.length() == 9)) {
                    try {
                        int c = Color.parseColor(text);
                        updateSlidersFromColor(c, false);
                        notifyLiveChange();
                    } catch (Exception ignored) {}
                }
            }
        });

        btnCancel.setOnClickListener(v -> {
            if (liveListener != null) {
                liveListener.onColorSelected(initialHex);
            }
            dismiss();
        });

        btnSet.setOnClickListener(v -> {
            String finalHex = getCurrentHex();
            if (listener != null) {
                listener.onColorSelected(finalHex);
            }
            dismiss();
        });

        // Initialize with initial hex
        parseAndSetColor(initialHex);
    }

    private void parseAndSetColor(String hex) {
        int color = LiveDrawableRenderer.parseColorSafe(hex, Color.CYAN);
        updateSlidersFromColor(color, true);
    }

    private void updateSlidersFromColor(int color, boolean updateHexText) {
        isUpdatingFromCode = true;
        int a = Color.alpha(color);
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);

        seekAlpha.setProgress(a);
        seekRed.setProgress(r);
        seekGreen.setProgress(g);
        seekBlue.setProgress(b);

        tvAlphaVal.setText(String.valueOf(a));
        tvRedVal.setText(String.valueOf(r));
        tvGreenVal.setText(String.valueOf(g));
        tvBlueVal.setText(String.valueOf(b));

        if (updateHexText) {
            String hex = String.format("#%02X%02X%02X%02X", a, r, g, b);
            etHexInput.setText(hex);
        }

        updatePreviewCircle(color);
        isUpdatingFromCode = false;
    }

    private void updateFromSliders() {
        int a = seekAlpha.getProgress();
        int r = seekRed.getProgress();
        int g = seekGreen.getProgress();
        int b = seekBlue.getProgress();

        tvAlphaVal.setText(String.valueOf(a));
        tvRedVal.setText(String.valueOf(r));
        tvGreenVal.setText(String.valueOf(g));
        tvBlueVal.setText(String.valueOf(b));

        int color = Color.argb(a, r, g, b);
        updatePreviewCircle(color);

        isUpdatingFromCode = true;
        String hex = String.format("#%02X%02X%02X%02X", a, r, g, b);
        etHexInput.setText(hex);
        isUpdatingFromCode = false;

        notifyLiveChange();
    }

    private void notifyLiveChange() {
        if (liveListener != null) {
            liveListener.onColorSelected(getCurrentHex());
        }
    }

    private void updatePreviewCircle(int color) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(color);
        gd.setStroke((int) LiveDrawableRenderer.dpToPx(getContext(), 2), Color.CYAN);
        viewColorPreview.setBackground(gd);
    }

    public String getCurrentHex() {
        int a = seekAlpha.getProgress();
        int r = seekRed.getProgress();
        int g = seekGreen.getProgress();
        int b = seekBlue.getProgress();
        return String.format("#%02X%02X%02X%02X", a, r, g, b);
    }
}
