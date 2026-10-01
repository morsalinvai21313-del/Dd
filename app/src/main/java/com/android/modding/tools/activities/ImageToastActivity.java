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

public class ImageToastActivity extends AppCompatActivity {

    private EditText etTitle, etMessage;
    private Button btnCrown, btnShield, btnRocket, btnFire;
    private TextView tvRenderedIcon, tvRenderedTitle, tvRenderedMsg;
    private TextView tvGeneratedSmali;

    private String selectedSymbol = "👑";
    private String selectedSymbolName = "Crown Pro";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_toast);

        GlobalTouchParticleManager.attach(this);
        initViews();
        updateVisualPreview();
        generateSmaliCode();
    }

    private void initViews() {
        findViewById(R.id.btn_toast_back).setOnClickListener(v -> {
            finish();
            TransitionAnimationManager.applyBackward(this);
        });

        findViewById(R.id.btn_toast_reset).setOnClickListener(v -> {
            etTitle.setText("VIP ACTIVE");
            etMessage.setText("Modded by Morsalin • All Features Unlocked");
            selectedSymbol = "👑";
            selectedSymbolName = "Crown Pro";
            updateSymbolButtons();
            updateVisualPreview();
            generateSmaliCode();
            MorsalinToast.show(this, R.drawable.ic_refresh, "Reset", "Values restored to default.");
        });

        etTitle = findViewById(R.id.et_toast_title);
        etMessage = findViewById(R.id.et_toast_message);

        btnCrown = findViewById(R.id.btn_badge_crown);
        btnShield = findViewById(R.id.btn_badge_shield);
        btnRocket = findViewById(R.id.btn_badge_rocket);
        btnFire = findViewById(R.id.btn_badge_fire);

        tvRenderedIcon = findViewById(R.id.tv_rendered_badge_icon);
        tvRenderedTitle = findViewById(R.id.tv_rendered_title);
        tvRenderedMsg = findViewById(R.id.tv_rendered_message);
        tvGeneratedSmali = findViewById(R.id.tv_generated_smali);

        btnCrown.setOnClickListener(v -> {
            selectedSymbol = "👑";
            selectedSymbolName = "Crown Pro";
            updateSymbolButtons();
            updateVisualPreview();
            generateSmaliCode();
        });

        btnShield.setOnClickListener(v -> {
            selectedSymbol = "🛡️";
            selectedSymbolName = "Shield VIP";
            updateSymbolButtons();
            updateVisualPreview();
            generateSmaliCode();
        });

        btnRocket.setOnClickListener(v -> {
            selectedSymbol = "🚀";
            selectedSymbolName = "Rocket Speed";
            updateSymbolButtons();
            updateVisualPreview();
            generateSmaliCode();
        });

        btnFire.setOnClickListener(v -> {
            selectedSymbol = "🔥";
            selectedSymbolName = "Flame Legend";
            updateSymbolButtons();
            updateVisualPreview();
            generateSmaliCode();
        });

        findViewById(R.id.layout_preview_badge_card).setOnClickListener(v -> testToast());

        TextWatcher tw = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                updateVisualPreview();
                generateSmaliCode();
            }
        };

        etTitle.addTextChangedListener(tw);
        etMessage.addTextChangedListener(tw);

        findViewById(R.id.btn_test_toast).setOnClickListener(v -> testToast());
        findViewById(R.id.btn_generate_smali).setOnClickListener(v -> {
            generateSmaliCode();
            MorsalinToast.show(this, R.drawable.ic_code_convert, "Image Smali Generated", "Hook is ready for onCreate!");
        });

        findViewById(R.id.btn_copy_smali).setOnClickListener(v -> copySmaliCode());
        findViewById(R.id.btn_save_smali).setOnClickListener(v -> saveSmaliToFile());
        findViewById(R.id.btn_share_smali).setOnClickListener(v -> shareSmaliCode());

        updateSymbolButtons();
    }

    private void updateSymbolButtons() {
        btnCrown.setBackgroundResource(selectedSymbol.equals("👑") ? R.drawable.morsalin_button_bg : R.drawable.dialog_step_button_bg);
        btnCrown.setTextColor(selectedSymbol.equals("👑") ? getResources().getColor(R.color.morsalin_cyan) : Color.WHITE);

        btnShield.setBackgroundResource(selectedSymbol.equals("🛡️") ? R.drawable.morsalin_button_bg : R.drawable.dialog_step_button_bg);
        btnShield.setTextColor(selectedSymbol.equals("🛡️") ? getResources().getColor(R.color.morsalin_cyan) : Color.WHITE);

        btnRocket.setBackgroundResource(selectedSymbol.equals("🚀") ? R.drawable.morsalin_button_bg : R.drawable.dialog_step_button_bg);
        btnRocket.setTextColor(selectedSymbol.equals("🚀") ? getResources().getColor(R.color.morsalin_cyan) : Color.WHITE);

        btnFire.setBackgroundResource(selectedSymbol.equals("🔥") ? R.drawable.morsalin_button_bg : R.drawable.dialog_step_button_bg);
        btnFire.setTextColor(selectedSymbol.equals("🔥") ? getResources().getColor(R.color.morsalin_cyan) : Color.WHITE);
    }

    private void updateVisualPreview() {
        String title = etTitle.getText().toString().trim();
        String msg = etMessage.getText().toString().trim();
        if (title.isEmpty()) title = "VIP ACTIVE";
        if (msg.isEmpty()) msg = "Modded by Morsalin • All Features Unlocked";

        tvRenderedIcon.setText(selectedSymbol);
        tvRenderedTitle.setText(title);
        tvRenderedMsg.setText(msg);
    }

    private void generateSmaliCode() {
        String title = etTitle.getText().toString().trim();
        String msg = etMessage.getText().toString().trim();
        if (title.isEmpty()) title = "VIP ACTIVE";
        if (msg.isEmpty()) msg = "Modded by Morsalin • All Features Unlocked";

        String smali = SmaliToastGenerator.generateImageToast(
                title, msg, selectedSymbol + " (" + selectedSymbolName + ")",
                0xEE1E222D, 0xFFFFFFFF, true
        );
        tvGeneratedSmali.setText(smali);
    }

    private void testToast() {
        String title = etTitle.getText().toString().trim();
        String msg = etMessage.getText().toString().trim();
        if (title.isEmpty()) title = "VIP ACTIVE";
        if (msg.isEmpty()) msg = "Modded by Morsalin • All Features Unlocked";

        ToastPreviewHelper.showImagePreview(this, title, msg, selectedSymbol, true);
    }

    private void copySmaliCode() {
        String code = tvGeneratedSmali.getText().toString();
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("Image Smali Toast Hook", code));
            MorsalinToast.show(this, R.drawable.ic_content_copy, "Copied!", "Image Smali code copied.");
        }
    }

    private void saveSmaliToFile() {
        String code = tvGeneratedSmali.getText().toString();
        FileExporter.exportText(this, code, "Morsalin_Image_Toast.smali");
    }

    private void shareSmaliCode() {
        String code = tvGeneratedSmali.getText().toString();
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, "Morsalin Image Toast Hook");
        intent.putExtra(Intent.EXTRA_TEXT, code);
        startActivity(Intent.createChooser(intent, "Share Image Smali"));
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        TransitionAnimationManager.applyBackward(this);
    }
}
