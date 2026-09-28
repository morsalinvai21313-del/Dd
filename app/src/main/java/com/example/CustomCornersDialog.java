package com.example;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Window;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import com.example.model.CornersModel;

public class CustomCornersDialog extends Dialog {

    public interface OnCornersAppliedListener {
        void onCornersApplied(int tl, int tr, int bl, int br, boolean linked);
    }

    private final CornersModel initialCorners;
    private final OnCornersAppliedListener listener;
    private OnCornersAppliedListener liveListener;

    private CheckBox cbLink;
    private SeekBar seekTl, seekTr, seekBl, seekBr;
    private TextView tvTlVal, tvTrVal, tvBlVal, tvBrVal;

    public CustomCornersDialog(Context context, CornersModel initialCorners, OnCornersAppliedListener listener) {
        super(context, R.style.Theme_MyApplication_Dialog);
        this.initialCorners = initialCorners != null ? initialCorners.copy() : new CornersModel();
        this.listener = listener;
    }

    public CustomCornersDialog setLiveListener(OnCornersAppliedListener liveListener) {
        this.liveListener = liveListener;
        return this;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_custom_corners);

        if (getWindow() != null) {
            getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            getWindow().setLayout((int) (getContext().getResources().getDisplayMetrics().widthPixels * 0.90),
                    LinearLayout.LayoutParams.WRAP_CONTENT);
        }

        cbLink = findViewById(R.id.cb_link_corners);

        seekTl = findViewById(R.id.seek_corner_tl);
        seekTr = findViewById(R.id.seek_corner_tr);
        seekBl = findViewById(R.id.seek_corner_bl);
        seekBr = findViewById(R.id.seek_corner_br);

        tvTlVal = findViewById(R.id.tv_corner_tl_val);
        tvTrVal = findViewById(R.id.tv_corner_tr_val);
        tvBlVal = findViewById(R.id.tv_corner_bl_val);
        tvBrVal = findViewById(R.id.tv_corner_br_val);

        Button btnTlMinus = findViewById(R.id.btn_corner_tl_minus);
        Button btnTlPlus = findViewById(R.id.btn_corner_tl_plus);
        Button btnTrMinus = findViewById(R.id.btn_corner_tr_minus);
        Button btnTrPlus = findViewById(R.id.btn_corner_tr_plus);
        Button btnBlMinus = findViewById(R.id.btn_corner_bl_minus);
        Button btnBlPlus = findViewById(R.id.btn_corner_bl_plus);
        Button btnBrMinus = findViewById(R.id.btn_corner_br_minus);
        Button btnBrPlus = findViewById(R.id.btn_corner_br_plus);

        Button btnCancel = findViewById(R.id.btn_corners_cancel);
        Button btnApply = findViewById(R.id.btn_corners_apply);

        // Keep corners unlinked by default so user can adjust Top-Left, Top-Right, etc. independently
        cbLink.setChecked(initialCorners.isLinked());
        seekTl.setProgress(initialCorners.getTopLeftDp());
        seekTr.setProgress(initialCorners.getTopRightDp());
        seekBl.setProgress(initialCorners.getBottomLeftDp());
        seekBr.setProgress(initialCorners.getBottomRightDp());
        updateLabels();

        cbLink.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                int val = seekTl.getProgress();
                seekTr.setProgress(val);
                seekBl.setProgress(val);
                seekBr.setProgress(val);
                updateLabels();
            }
            notifyLiveChange();
        });

        setupCornerSlider(seekTl, btnTlMinus, btnTlPlus);
        setupCornerSlider(seekTr, btnTrMinus, btnTrPlus);
        setupCornerSlider(seekBl, btnBlMinus, btnBlPlus);
        setupCornerSlider(seekBr, btnBrMinus, btnBrPlus);

        btnCancel.setOnClickListener(v -> {
            if (liveListener != null) {
                liveListener.onCornersApplied(
                        initialCorners.getTopLeftDp(),
                        initialCorners.getTopRightDp(),
                        initialCorners.getBottomLeftDp(),
                        initialCorners.getBottomRightDp(),
                        initialCorners.isLinked()
                );
            }
            dismiss();
        });

        btnApply.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCornersApplied(
                        seekTl.getProgress(),
                        seekTr.getProgress(),
                        seekBl.getProgress(),
                        seekBr.getProgress(),
                        cbLink.isChecked()
                );
            }
            dismiss();
        });
    }

    private void setupCornerSlider(SeekBar seekBar, Button minus, Button plus) {
        minus.setOnClickListener(v -> {
            int newProgress = Math.max(0, seekBar.getProgress() - 2);
            seekBar.setProgress(newProgress);
            if (cbLink.isChecked()) {
                syncAllTo(newProgress);
            }
            updateLabels();
            notifyLiveChange();
        });

        plus.setOnClickListener(v -> {
            int newProgress = Math.min(100, seekBar.getProgress() + 2);
            seekBar.setProgress(newProgress);
            if (cbLink.isChecked()) {
                syncAllTo(newProgress);
            }
            updateLabels();
            notifyLiveChange();
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser && cbLink.isChecked()) {
                    syncAllTo(progress);
                }
                updateLabels();
                notifyLiveChange();
            }
            @Override
            public void onStartTrackingTouch(SeekBar sb) {}
            @Override
            public void onStopTrackingTouch(SeekBar sb) {}
        });
    }

    private void syncAllTo(int val) {
        seekTl.setProgress(val);
        seekTr.setProgress(val);
        seekBl.setProgress(val);
        seekBr.setProgress(val);
    }

    private void notifyLiveChange() {
        if (liveListener != null) {
            liveListener.onCornersApplied(
                    seekTl.getProgress(),
                    seekTr.getProgress(),
                    seekBl.getProgress(),
                    seekBr.getProgress(),
                    cbLink.isChecked()
            );
        }
    }

    private void updateLabels() {
        tvTlVal.setText(seekTl.getProgress() + "dp");
        tvTrVal.setText(seekTr.getProgress() + "dp");
        tvBlVal.setText(seekBl.getProgress() + "dp");
        tvBrVal.setText(seekBr.getProgress() + "dp");
    }
}
