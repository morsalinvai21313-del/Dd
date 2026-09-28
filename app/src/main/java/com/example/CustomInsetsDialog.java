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

import com.example.model.InsetsModel;

public class CustomInsetsDialog extends Dialog {

    public interface OnInsetsAppliedListener {
        void onInsetsApplied(int left, int top, int right, int bottom, boolean linked);
    }

    private final InsetsModel initialInsets;
    private final OnInsetsAppliedListener listener;
    private OnInsetsAppliedListener liveListener;

    private CheckBox cbLink;
    private SeekBar seekLeft, seekTop, seekRight, seekBottom;
    private TextView tvLeftVal, tvTopVal, tvRightVal, tvBottomVal;

    public CustomInsetsDialog(Context context, InsetsModel initialInsets, OnInsetsAppliedListener listener) {
        super(context, R.style.Theme_MyApplication_Dialog);
        this.initialInsets = initialInsets != null ? initialInsets.copy() : new InsetsModel();
        this.listener = listener;
    }

    public CustomInsetsDialog setLiveListener(OnInsetsAppliedListener liveListener) {
        this.liveListener = liveListener;
        return this;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_custom_insets);

        if (getWindow() != null) {
            getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            getWindow().setLayout((int) (getContext().getResources().getDisplayMetrics().widthPixels * 0.90),
                    LinearLayout.LayoutParams.WRAP_CONTENT);
        }

        cbLink = findViewById(R.id.cb_link_insets);

        seekLeft = findViewById(R.id.seek_inset_left);
        seekTop = findViewById(R.id.seek_inset_top);
        seekRight = findViewById(R.id.seek_inset_right);
        seekBottom = findViewById(R.id.seek_inset_bottom);

        tvLeftVal = findViewById(R.id.tv_inset_left_val);
        tvTopVal = findViewById(R.id.tv_inset_top_val);
        tvRightVal = findViewById(R.id.tv_inset_right_val);
        tvBottomVal = findViewById(R.id.tv_inset_bottom_val);

        Button btnLeftMinus = findViewById(R.id.btn_inset_left_minus);
        Button btnLeftPlus = findViewById(R.id.btn_inset_left_plus);
        Button btnTopMinus = findViewById(R.id.btn_inset_top_minus);
        Button btnTopPlus = findViewById(R.id.btn_inset_top_plus);
        Button btnRightMinus = findViewById(R.id.btn_inset_right_minus);
        Button btnRightPlus = findViewById(R.id.btn_inset_right_plus);
        Button btnBottomMinus = findViewById(R.id.btn_inset_bottom_minus);
        Button btnBottomPlus = findViewById(R.id.btn_inset_bottom_plus);

        Button btnCancel = findViewById(R.id.btn_insets_cancel);
        Button btnApply = findViewById(R.id.btn_insets_apply);

        // Keep insets unlinked by default so user can adjust Left, Top, Right, Bottom independently
        cbLink.setChecked(initialInsets.isLinked());
        seekLeft.setProgress(initialInsets.getLeftDp());
        seekTop.setProgress(initialInsets.getTopDp());
        seekRight.setProgress(initialInsets.getRightDp());
        seekBottom.setProgress(initialInsets.getBottomDp());
        updateLabels();

        cbLink.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                int val = seekLeft.getProgress();
                seekTop.setProgress(val);
                seekRight.setProgress(val);
                seekBottom.setProgress(val);
                updateLabels();
            }
            notifyLiveChange();
        });

        setupInsetSlider(seekLeft, btnLeftMinus, btnLeftPlus);
        setupInsetSlider(seekTop, btnTopMinus, btnTopPlus);
        setupInsetSlider(seekRight, btnRightMinus, btnRightPlus);
        setupInsetSlider(seekBottom, btnBottomMinus, btnBottomPlus);

        btnCancel.setOnClickListener(v -> {
            if (liveListener != null) {
                liveListener.onInsetsApplied(
                        initialInsets.getLeftDp(),
                        initialInsets.getTopDp(),
                        initialInsets.getRightDp(),
                        initialInsets.getBottomDp(),
                        initialInsets.isLinked()
                );
            }
            dismiss();
        });

        btnApply.setOnClickListener(v -> {
            if (listener != null) {
                listener.onInsetsApplied(
                        seekLeft.getProgress(),
                        seekTop.getProgress(),
                        seekRight.getProgress(),
                        seekBottom.getProgress(),
                        cbLink.isChecked()
                );
            }
            dismiss();
        });
    }

    private void setupInsetSlider(SeekBar seekBar, Button minus, Button plus) {
        minus.setOnClickListener(v -> {
            int newProgress = Math.max(0, seekBar.getProgress() - 1);
            seekBar.setProgress(newProgress);
            if (cbLink.isChecked()) {
                syncAllTo(newProgress);
            }
            updateLabels();
            notifyLiveChange();
        });

        plus.setOnClickListener(v -> {
            int newProgress = Math.min(50, seekBar.getProgress() + 1);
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
        seekLeft.setProgress(val);
        seekTop.setProgress(val);
        seekRight.setProgress(val);
        seekBottom.setProgress(val);
    }

    private void notifyLiveChange() {
        if (liveListener != null) {
            liveListener.onInsetsApplied(
                    seekLeft.getProgress(),
                    seekTop.getProgress(),
                    seekRight.getProgress(),
                    seekBottom.getProgress(),
                    cbLink.isChecked()
            );
        }
    }

    private void updateLabels() {
        tvLeftVal.setText(seekLeft.getProgress() + "dp");
        tvTopVal.setText(seekTop.getProgress() + "dp");
        tvRightVal.setText(seekRight.getProgress() + "dp");
        tvBottomVal.setText(seekBottom.getProgress() + "dp");
    }
}
