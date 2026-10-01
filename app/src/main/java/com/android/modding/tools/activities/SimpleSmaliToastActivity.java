package com.android.modding.tools.activities;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.modding.tools.R;
import com.android.modding.tools.helpers.FileExporter;
import com.android.modding.tools.helpers.GlobalTouchParticleManager;
import com.android.modding.tools.helpers.MorsalinToast;
import com.android.modding.tools.helpers.SmaliToastGenerator;
import com.android.modding.tools.helpers.ToastPreviewHelper;
import com.android.modding.tools.helpers.TransitionAnimationManager;

public class SimpleSmaliToastActivity extends AppCompatActivity {

    private EditText etMessage;
    private Button btnDurationShort, btnDurationLong;
    private Button btnGravityBottom, btnGravityCenter, btnGravityTop;
    private TextView tvSimplePreviewBubble;
    private TextView tvGeneratedSmali;

    private boolean isLongDuration = true;
    private int gravity = 0; // 0=Bottom, 1=Center, 2=Top

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_smali_toast);

        GlobalTouchParticleManager.attach(this);
        initViews();
        updatePreviewBubble();
        generateSmaliCode();
    }

    private void initViews() {
        findViewById(R.id.btn_toast_back).setOnClickListener(v -> {
            finish();
            TransitionAnimationManager.applyBackward(this);
        });

        findViewById(R.id.btn_toast_reset).setOnClickListener(v -> {
            etMessage.setText("Welcome to Modded App by Morsalin!");
            isLongDuration = true;
            gravity = 0;
            updateDurationButtons();
            updateGravityButtons();
            updatePreviewBubble();
            generateSmaliCode();
            MorsalinToast.show(this, R.drawable.ic_refresh, "Reset", "Values restored to default.");
        });

        etMessage = findViewById(R.id.et_toast_message);
        btnDurationShort = findViewById(R.id.btn_duration_short);
        btnDurationLong = findViewById(R.id.btn_duration_long);
        btnGravityBottom = findViewById(R.id.btn_gravity_bottom);
        btnGravityCenter = findViewById(R.id.btn_gravity_center);
        btnGravityTop = findViewById(R.id.btn_gravity_top);
        tvSimplePreviewBubble = findViewById(R.id.tv_simple_preview_bubble);
        tvGeneratedSmali = findViewById(R.id.tv_generated_smali);

        btnDurationShort.setOnClickListener(v -> {
            isLongDuration = false;
            updateDurationButtons();
            generateSmaliCode();
        });

        btnDurationLong.setOnClickListener(v -> {
            isLongDuration = true;
            updateDurationButtons();
            generateSmaliCode();
        });

        btnGravityBottom.setOnClickListener(v -> {
            gravity = 0;
            updateGravityButtons();
            generateSmaliCode();
        });

        btnGravityCenter.setOnClickListener(v -> {
            gravity = 1;
            updateGravityButtons();
            generateSmaliCode();
        });

        btnGravityTop.setOnClickListener(v -> {
            gravity = 2;
            updateGravityButtons();
            generateSmaliCode();
        });

        tvSimplePreviewBubble.setOnClickListener(v -> testToast());

        etMessage.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                updatePreviewBubble();
                generateSmaliCode();
            }
        });

        findViewById(R.id.btn_test_toast).setOnClickListener(v -> testToast());
        findViewById(R.id.btn_generate_smali).setOnClickListener(v -> {
            generateSmaliCode();
            MorsalinToast.show(this, R.drawable.ic_code_convert, "Smali Generated", "Code is ready to copy!");
        });

        findViewById(R.id.btn_copy_smali).setOnClickListener(v -> copySmaliCode());
        findViewById(R.id.btn_save_smali).setOnClickListener(v -> saveSmaliToFile());
        findViewById(R.id.btn_share_smali).setOnClickListener(v -> shareSmaliCode());

        updateDurationButtons();
        updateGravityButtons();
    }

    private void updateDurationButtons() {
        if (isLongDuration) {
            btnDurationLong.setBackgroundResource(R.drawable.morsalin_button_bg);
            btnDurationLong.setTextColor(getResources().getColor(R.color.morsalin_cyan));
            btnDurationShort.setBackgroundResource(R.drawable.dialog_step_button_bg);
            btnDurationShort.setTextColor(Color.WHITE);
        } else {
            btnDurationShort.setBackgroundResource(R.drawable.morsalin_button_bg);
            btnDurationShort.setTextColor(getResources().getColor(R.color.morsalin_cyan));
            btnDurationLong.setBackgroundResource(R.drawable.dialog_step_button_bg);
            btnDurationLong.setTextColor(Color.WHITE);
        }
    }

    private void updateGravityButtons() {
        btnGravityBottom.setBackgroundResource(gravity == 0 ? R.drawable.morsalin_button_bg : R.drawable.dialog_step_button_bg);
        btnGravityBottom.setTextColor(gravity == 0 ? getResources().getColor(R.color.morsalin_cyan) : Color.WHITE);

        btnGravityCenter.setBackgroundResource(gravity == 1 ? R.drawable.morsalin_button_bg : R.drawable.dialog_step_button_bg);
        btnGravityCenter.setTextColor(gravity == 1 ? getResources().getColor(R.color.morsalin_cyan) : Color.WHITE);

        btnGravityTop.setBackgroundResource(gravity == 2 ? R.drawable.morsalin_button_bg : R.drawable.dialog_step_button_bg);
        btnGravityTop.setTextColor(gravity == 2 ? getResources().getColor(R.color.morsalin_cyan) : Color.WHITE);
    }

    private void updatePreviewBubble() {
        String msg = etMessage.getText().toString().trim();
        if (msg.isEmpty()) {
            msg = "Welcome to Modded App by Morsalin!";
        }
        tvSimplePreviewBubble.setText(msg);
    }

    private void generateSmaliCode() {
        String msg = etMessage.getText().toString();
        if (msg.trim().isEmpty()) {
            msg = "Welcome to Modded App by Morsalin!";
        }
        String smali = SmaliToastGenerator.generateSimpleToast(msg, isLongDuration, gravity);
        tvGeneratedSmali.setText(smali);
    }

    private void testToast() {
        String msg = etMessage.getText().toString().trim();
        if (msg.isEmpty()) {
            msg = "Welcome to Modded App by Morsalin!";
        }
        ToastPreviewHelper.showSimplePreview(this, msg, isLongDuration, gravity);
    }

    private void copySmaliCode() {
        String code = tvGeneratedSmali.getText().toString();
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("Simple Smali Toast Hook", code));
            MorsalinToast.show(this, R.drawable.ic_content_copy, "Copied!", "Simple Smali code copied.");
        }
    }

    private void saveSmaliToFile() {
        String code = tvGeneratedSmali.getText().toString();
        FileExporter.exportText(this, code, "Morsalin_Simple_Toast.smali");
    }

    private void shareSmaliCode() {
        String code = tvGeneratedSmali.getText().toString();
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, "Morsalin Simple Toast Hook");
        intent.putExtra(Intent.EXTRA_TEXT, code);
        startActivity(Intent.createChooser(intent, "Share Smali Code"));
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        TransitionAnimationManager.applyBackward(this);
    }
}
