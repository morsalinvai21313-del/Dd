package com.android.modding.tools.activities;

import com.android.modding.tools.R;
import com.android.modding.tools.helpers.FastNavigator;
import com.android.modding.tools.helpers.GlobalTouchParticleManager;
import com.android.modding.tools.helpers.SocialButtonAnimationHelper;
import com.android.modding.tools.dialogs.MorsalinDialogHelper;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Java Tools Category Activity.
 * Houses primary developer utilities:
 * 1. Java To Smali & DEX
 * 2. DEX To Java / Smali
 * 3. Java ↔ Kotlin Converter
 */
public class JavaToolsCategoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_java_tools);

        GlobalTouchParticleManager.attach(this);
        initViews();
    }

    private void initViews() {
        findViewById(R.id.btn_category_back).setOnClickListener(v -> FastNavigator.finishFast(this));

        View.OnClickListener openAbout = v -> MorsalinDialogHelper.showAboutDialog(this);
        findViewById(R.id.btn_category_about).setOnClickListener(openAbout);
        findViewById(R.id.btn_category_bottom_about).setOnClickListener(openAbout);

        // Social Links with smooth micro-animations
        SocialButtonAnimationHelper.bindSocialButtons(findViewById(android.R.id.content), this);

        // Tool 1: Java To Smali & DEX
        View btnJavaToSmali = findViewById(R.id.btn_tool_java_to_smali);
        if (btnJavaToSmali != null) {
            btnJavaToSmali.setOnClickListener(v -> launchTool(ClassToSmaliActivity.class));
        }

        // Tool 2: DEX To Java / Smali Decompiler
        View btnDexToJava = findViewById(R.id.btn_tool_dex_to_java);
        if (btnDexToJava != null) {
            btnDexToJava.setOnClickListener(v -> launchTool(DexToJavaActivity.class));
        }

        // Tool 3: Java To Kotlin
        View btnJavaToKotlin = findViewById(R.id.btn_tool_java_to_kotlin);
        if (btnJavaToKotlin != null) {
            btnJavaToKotlin.setOnClickListener(v -> launchTool(JavaToKotlinActivity.class));
        }

        // Tool 4: Kotlin To Java
        View btnKotlinToJava = findViewById(R.id.btn_tool_kotlin_to_java);
        if (btnKotlinToJava != null) {
            btnKotlinToJava.setOnClickListener(v -> launchTool(KotlinToJavaActivity.class));
        }
    }

    private void launchTool(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        FastNavigator.startActivityFast(this, intent);
    }

    @Override
    public void onBackPressed() {
        FastNavigator.finishFast(this);
    }
}
