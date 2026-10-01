package com.android.modding.tools.activities;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.view.animation.TranslateAnimation;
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

public class AnimatedToastActivity extends AppCompatActivity {

    private EditText etMessage;
    private Button btnAnimScale, btnAnimFade, btnAnimSlide;
    private Button btnDur300, btnDur500, btnDur800;
    private TextView tvAnimatedPreviewBubble;
    private TextView tvGeneratedSmali;

    private int animType = 0; // 0=Scale, 1=Fade, 2=Slide
    private int durationMs = 500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_animated_toast);

        GlobalTouchParticleManager.attach(this);
        initViews();
        playPreviewAnimation();
        generateSmaliCode();
    }

    private void initViews() {
        findViewById(R.id.btn_toast_back).setOnClickListener(v -> {
            finish();
            TransitionAnimationManager.applyBackward(this);
        });

        findViewById(R.id.btn_toast_reset).setOnClickListener(v -> {
            etMessage.setText("Animated Notification by Morsalin");
            animType = 0;
            durationMs = 500;
            updateAnimButtons();
            updateDurationButtons();
            playPreviewAnimation();
            generateSmaliCode();
            MorsalinToast.show(this, R.drawable.ic_refresh, "Reset", "Values restored to default.");
        });

        etMessage = findViewById(R.id.et_toast_message);
        btnAnimScale = findViewById(R.id.btn_anim_scale);
        btnAnimFade = findViewById(R.id.btn_anim_fade);
        btnAnimSlide = findViewById(R.id.btn_anim_slide);

        btnDur300 = findViewById(R.id.btn_dur_300);
        btnDur500 = findViewById(R.id.btn_dur_500);
        btnDur800 = findViewById(R.id.btn_dur_800);

        tvAnimatedPreviewBubble = findViewById(R.id.tv_animated_preview_bubble);
        tvGeneratedSmali = findViewById(R.id.tv_generated_smali);

        btnAnimScale.setOnClickListener(v -> {
            animType = 0;
            updateAnimButtons();
            playPreviewAnimation();
            generateSmaliCode();
        });

        btnAnimFade.setOnClickListener(v -> {
            animType = 1;
            updateAnimButtons();
            playPreviewAnimation();
            generateSmaliCode();
        });

        btnAnimSlide.setOnClickListener(v -> {
            animType = 2;
            updateAnimButtons();
            playPreviewAnimation();
            generateSmaliCode();
        });

        btnDur300.setOnClickListener(v -> {
            durationMs = 300;
            updateDurationButtons();
            playPreviewAnimation();
            generateSmaliCode();
        });

        btnDur500.setOnClickListener(v -> {
            durationMs = 500;
            updateDurationButtons();
            playPreviewAnimation();
            generateSmaliCode();
        });

        btnDur800.setOnClickListener(v -> {
            durationMs = 800;
            updateDurationButtons();
            playPreviewAnimation();
            generateSmaliCode();
        });

        tvAnimatedPreviewBubble.setOnClickListener(v -> playPreviewAnimation());

        etMessage.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                String text = s != null ? s.toString().trim() : "";
                if (text.isEmpty()) text = "Animated Notification by Morsalin";
                tvAnimatedPreviewBubble.setText("✦ " + text + " ✦");
                generateSmaliCode();
            }
        });

        findViewById(R.id.btn_test_toast).setOnClickListener(v -> testToast());
        findViewById(R.id.btn_generate_smali).setOnClickListener(v -> {
            generateSmaliCode();
            MorsalinToast.show(this, R.drawable.ic_code_convert, "Animated Smali Generated", "Hook is ready for onCreate!");
        });

        findViewById(R.id.btn_copy_smali).setOnClickListener(v -> copySmaliCode());
        findViewById(R.id.btn_save_smali).setOnClickListener(v -> saveSmaliToFile());
        findViewById(R.id.btn_share_smali).setOnClickListener(v -> shareSmaliCode());

        updateAnimButtons();
        updateDurationButtons();
    }

    private void updateAnimButtons() {
        btnAnimScale.setBackgroundResource(animType == 0 ? R.drawable.morsalin_button_bg : R.drawable.dialog_step_button_bg);
        btnAnimScale.setTextColor(animType == 0 ? getResources().getColor(R.color.morsalin_cyan) : Color.WHITE);

        btnAnimFade.setBackgroundResource(animType == 1 ? R.drawable.morsalin_button_bg : R.drawable.dialog_step_button_bg);
        btnAnimFade.setTextColor(animType == 1 ? getResources().getColor(R.color.morsalin_cyan) : Color.WHITE);

        btnAnimSlide.setBackgroundResource(animType == 2 ? R.drawable.morsalin_button_bg : R.drawable.dialog_step_button_bg);
        btnAnimSlide.setTextColor(animType == 2 ? getResources().getColor(R.color.morsalin_cyan) : Color.WHITE);
    }

    private void updateDurationButtons() {
        btnDur300.setBackgroundResource(durationMs == 300 ? R.drawable.morsalin_button_bg : R.drawable.dialog_step_button_bg);
        btnDur300.setTextColor(durationMs == 300 ? getResources().getColor(R.color.morsalin_cyan) : Color.WHITE);

        btnDur500.setBackgroundResource(durationMs == 500 ? R.drawable.morsalin_button_bg : R.drawable.dialog_step_button_bg);
        btnDur500.setTextColor(durationMs == 500 ? getResources().getColor(R.color.morsalin_cyan) : Color.WHITE);

        btnDur800.setBackgroundResource(durationMs == 800 ? R.drawable.morsalin_button_bg : R.drawable.dialog_step_button_bg);
        btnDur800.setTextColor(durationMs == 800 ? getResources().getColor(R.color.morsalin_cyan) : Color.WHITE);
    }

    private void playPreviewAnimation() {
        Animation anim;
        if (animType == 0) { // Scale Zoom
            anim = new ScaleAnimation(0.4f, 1f, 0.4f, 1f, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        } else if (animType == 1) { // Fade
            anim = new AlphaAnimation(0.1f, 1f);
        } else { // Slide
            anim = new TranslateAnimation(0, 0, 80, 0);
        }
        anim.setDuration(durationMs);
        tvAnimatedPreviewBubble.startAnimation(anim);
    }

    private void generateSmaliCode() {
        String msg = etMessage.getText().toString();
        if (msg.trim().isEmpty()) {
            msg = "Animated Notification by Morsalin";
        }
        String smali = SmaliToastGenerator.generateAnimatedToast(msg, animType, durationMs, true);
        tvGeneratedSmali.setText(smali);
    }

    private void testToast() {
        String msg = etMessage.getText().toString().trim();
        if (msg.isEmpty()) {
            msg = "Animated Notification by Morsalin";
        }
        ToastPreviewHelper.showAnimatedPreview(this, msg, animType, durationMs, true);
    }

    private void copySmaliCode() {
        String code = tvGeneratedSmali.getText().toString();
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("Animated Smali Toast Hook", code));
            MorsalinToast.show(this, R.drawable.ic_content_copy, "Copied!", "Animated Smali code copied.");
        }
    }

    private void saveSmaliToFile() {
        String code = tvGeneratedSmali.getText().toString();
        FileExporter.exportText(this, code, "Morsalin_Animated_Toast.smali");
    }

    private void shareSmaliCode() {
        String code = tvGeneratedSmali.getText().toString();
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, "Morsalin Animated Toast Hook");
        intent.putExtra(Intent.EXTRA_TEXT, code);
        startActivity(Intent.createChooser(intent, "Share Animated Smali"));
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        TransitionAnimationManager.applyBackward(this);
    }
}
