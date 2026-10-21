package com.android.modding.tools.activities;

import com.android.modding.tools.R;
import com.android.modding.tools.helpers.GlobalTouchParticleManager;
import com.android.modding.tools.helpers.TransitionAnimationManager;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public class EncryptDecryptCategoryActivity extends AppCompatActivity {

    private static final String URL_TELEGRAM = "https://t.me/anonymous_modder_king";
    private static final String URL_FACEBOOK = "https://www.facebook.com/share/19bhVG8oJF/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_encrypt_decrypt);

        GlobalTouchParticleManager.attach(this);
        initViews();
    }

    private void initViews() {
        findViewById(R.id.btn_category_back).setOnClickListener(v -> com.android.modding.tools.helpers.FastNavigator.finishFast(this));

        View.OnClickListener openAbout = v -> {
            com.android.modding.tools.dialogs.MorsalinDialogHelper.showAboutDialog(this);
        };

        findViewById(R.id.btn_category_about).setOnClickListener(openAbout);
        findViewById(R.id.btn_category_bottom_about).setOnClickListener(openAbout);

        // Social Links with smooth micro-animation
        com.android.modding.tools.helpers.SocialButtonAnimationHelper.bindSocialButtons(findViewById(android.R.id.content), this);

        // Tools Navigation
        findViewById(R.id.btn_tool_text_encrypt).setOnClickListener(v -> launchTool(TextEncryptDecryptActivity.class));
        findViewById(R.id.btn_tool_image_encrypt).setOnClickListener(v -> launchTool(ImageEncryptDecryptActivity.class));
        findViewById(R.id.btn_tool_file_encrypt).setOnClickListener(v -> launchTool(FileEncryptDecryptActivity.class));
        findViewById(R.id.btn_tool_hash_calculator).setOnClickListener(v -> launchTool(HashCalculatorActivity.class));
        findViewById(R.id.btn_tool_smali_obfuscator).setOnClickListener(v -> launchTool(SmaliObfuscatorActivity.class));
    }

    private void launchTool(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        com.android.modding.tools.helpers.FastNavigator.startActivityFast(this, intent);
    }

    private void openUrl(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception ignored) {}
    }

    @Override
    public void onBackPressed() {
        com.android.modding.tools.helpers.FastNavigator.finishFast(this);
    }
}
