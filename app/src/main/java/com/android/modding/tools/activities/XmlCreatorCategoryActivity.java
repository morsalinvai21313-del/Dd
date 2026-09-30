package com.android.modding.tools.activities;

import com.android.modding.tools.R;
import com.android.modding.tools.helpers.GlobalTouchParticleManager;
import com.android.modding.tools.helpers.TransitionAnimationManager;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public class XmlCreatorCategoryActivity extends AppCompatActivity {

    private static final String URL_TELEGRAM = "https://t.me/anonymous_modder_king";
    private static final String URL_FACEBOOK = "https://www.facebook.com/share/19bhVG8oJF/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_xml_creator);

        GlobalTouchParticleManager.attach(this);
        initViews();
    }

    private void initViews() {
        findViewById(R.id.btn_category_back).setOnClickListener(v -> {
            finish();
            TransitionAnimationManager.applyBackward(this);
        });

        View.OnClickListener openAbout = v -> {
            Intent intent = new Intent(this, SettingsActivity.class);
            intent.putExtra(SettingsActivity.EXTRA_OPEN_ABOUT, true);
            startActivity(intent);
            TransitionAnimationManager.applyForward(this);
        };

        findViewById(R.id.btn_category_about).setOnClickListener(openAbout);
        findViewById(R.id.btn_category_bottom_about).setOnClickListener(openAbout);

        // Social Links
        View.OnClickListener openTg = v -> openUrl(URL_TELEGRAM);
        View.OnClickListener openFb = v -> openUrl(URL_FACEBOOK);

        findViewById(R.id.btn_social_telegram_left).setOnClickListener(openTg);
        findViewById(R.id.btn_social_telegram_right).setOnClickListener(openTg);
        findViewById(R.id.btn_social_facebook_left).setOnClickListener(openFb);
        findViewById(R.id.btn_social_facebook_right).setOnClickListener(openFb);

        // Tools Navigation
        findViewById(R.id.btn_tool_normal_xml).setOnClickListener(v -> launchTool(NormalEditorActivity.class));
        findViewById(R.id.btn_tool_gradient_xml).setOnClickListener(v -> launchTool(GradientEditorActivity.class));
        findViewById(R.id.btn_tool_3d_xml).setOnClickListener(v -> launchTool(ThreeDEditorActivity.class));
        findViewById(R.id.btn_tool_layout_xml).setOnClickListener(v -> launchTool(LayoutXmlEditorActivity.class));
        findViewById(R.id.btn_tool_presets_xml).setOnClickListener(v -> launchTool(PresetsActivity.class));
        findViewById(R.id.btn_tool_history_xml).setOnClickListener(v -> launchTool(HistoryActivity.class));
    }

    private void launchTool(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        startActivity(intent);
        TransitionAnimationManager.applyForward(this);
    }

    private void openUrl(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception ignored) {}
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        TransitionAnimationManager.applyBackward(this);
    }
}
