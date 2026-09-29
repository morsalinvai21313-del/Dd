package com.android.modding.tools.activities;

import com.android.modding.tools.R;
import com.android.modding.tools.models.*;
import com.android.modding.tools.generators.*;
import com.android.modding.tools.helpers.*;
import com.android.modding.tools.dialogs.*;
import com.android.modding.tools.activities.*;


import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class SettingsActivity extends AppCompatActivity {

    public static final String EXTRA_OPEN_TRANSITIONS = "extra_open_transitions";
    private static final String PREF_SETTINGS = "morsalin_app_settings";
    public static final String KEY_CONVERTER_SPEED = "converter_anim_speed"; // 0=Fast, 1=Normal, 2=Cinematic
    public static final String KEY_XML_INDENT = "xml_indent_spaces"; // 4 or 2

    private LinearLayout layoutAnimOptions;
    private View scrollSettingsMenu;
    private View scrollTransitionPicker;
    private TextView tvHeaderTitle;
    private TextView tvMenuCurrentTransition;
    private TextView tvMenuConverterSpeed;
    private TextView tvMenuXmlIndent;
    private boolean isShowingTransitions = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        scrollSettingsMenu = findViewById(R.id.scroll_settings_menu);
        scrollTransitionPicker = findViewById(R.id.scroll_transition_picker);
        tvHeaderTitle = findViewById(R.id.tv_settings_header_title);
        tvMenuCurrentTransition = findViewById(R.id.tv_menu_current_transition);
        tvMenuConverterSpeed = findViewById(R.id.tv_menu_converter_speed);
        tvMenuXmlIndent = findViewById(R.id.tv_menu_xml_indent);
        layoutAnimOptions = findViewById(R.id.layout_anim_options);

        findViewById(R.id.btn_settings_back).setOnClickListener(v -> handleBackNavigation());

        findViewById(R.id.card_menu_transitions).setOnClickListener(v -> showTransitionPicker(true));

        findViewById(R.id.card_menu_converter_speed).setOnClickListener(v -> {
            android.content.SharedPreferences sp = getSharedPreferences(PREF_SETTINGS, MODE_PRIVATE);
            int current = sp.getInt(KEY_CONVERTER_SPEED, 1);
            int next = (current + 1) % 3;
            sp.edit().putInt(KEY_CONVERTER_SPEED, next).apply();
            refreshMenuSummaries();
            String label = next == 0 ? "Fast (Turbo)" : (next == 1 ? "Normal (Balanced)" : "Cinematic (Detailed)");
            MorsalinToast.show(this, R.drawable.ic_code_convert,
                    "Converter Speed Updated",
                    "Animation speed set to " + label);
        });

        findViewById(R.id.card_menu_xml_indent).setOnClickListener(v -> {
            android.content.SharedPreferences sp = getSharedPreferences(PREF_SETTINGS, MODE_PRIVATE);
            int current = sp.getInt(KEY_XML_INDENT, 4);
            int next = (current == 4) ? 2 : 4;
            sp.edit().putInt(KEY_XML_INDENT, next).apply();
            refreshMenuSummaries();
            MorsalinToast.show(this, R.drawable.ic_cat_layout,
                    "Indentation Updated",
                    "Code & XML indentation set to " + next + " spaces.");
        });

        findViewById(R.id.card_menu_reset_defaults).setOnClickListener(v -> {
            TransitionAnimationManager.setSelectedAnimation(this, "anim_slide_horizontal");
            android.content.SharedPreferences sp = getSharedPreferences(PREF_SETTINGS, MODE_PRIVATE);
            sp.edit().putInt(KEY_CONVERTER_SPEED, 1).putInt(KEY_XML_INDENT, 4).apply();
            refreshMenuSummaries();
            populateAnimationList();
            MorsalinToast.show(this, R.drawable.ic_refresh_reset,
                    "Defaults Restored",
                    "All settings and transition animations reset to default.");
        });

        refreshMenuSummaries();
        populateAnimationList();

        if (getIntent().getBooleanExtra(EXTRA_OPEN_TRANSITIONS, false)) {
            showTransitionPicker(false);
        }
    }

    private void refreshMenuSummaries() {
        TransitionAnimationManager.AnimItem currentAnim = TransitionAnimationManager.getSelectedAnimation(this);
        if (tvMenuCurrentTransition != null) {
            tvMenuCurrentTransition.setText("Active: " + currentAnim.name);
        }
        android.content.SharedPreferences sp = getSharedPreferences(PREF_SETTINGS, MODE_PRIVATE);
        int speed = sp.getInt(KEY_CONVERTER_SPEED, 1);
        if (tvMenuConverterSpeed != null) {
            String label = speed == 0 ? "Fast (Turbo Quantum Matrix)"
                    : (speed == 1 ? "Normal (Balanced Quantum Matrix)" : "Cinematic (Detailed Quantum Matrix)");
            tvMenuConverterSpeed.setText("Mode: " + label);
        }
        int indent = sp.getInt(KEY_XML_INDENT, 4);
        if (tvMenuXmlIndent != null) {
            tvMenuXmlIndent.setText(indent + " Spaces (Standard Android Studio)");
        }
    }

    private void showTransitionPicker(boolean animate) {
        isShowingTransitions = true;
        tvHeaderTitle.setText("Transition Animations");
        scrollSettingsMenu.setVisibility(View.GONE);
        scrollTransitionPicker.setVisibility(View.VISIBLE);
        if (animate) {
            scrollTransitionPicker.setAlpha(0f);
            scrollTransitionPicker.setTranslationX(60f);
            scrollTransitionPicker.animate().alpha(1f).translationX(0f).setDuration(220).start();
        }
    }

    private void showMainSettingsMenu() {
        isShowingTransitions = false;
        tvHeaderTitle.setText("Settings Menu");
        refreshMenuSummaries();
        scrollTransitionPicker.setVisibility(View.GONE);
        scrollSettingsMenu.setVisibility(View.VISIBLE);
        scrollSettingsMenu.setAlpha(0f);
        scrollSettingsMenu.setTranslationX(-60f);
        scrollSettingsMenu.animate().alpha(1f).translationX(0f).setDuration(220).start();
    }

    private void handleBackNavigation() {
        if (isShowingTransitions) {
            showMainSettingsMenu();
        } else {
            finish();
            TransitionAnimationManager.applyBackward(this);
        }
    }

    private void populateAnimationList() {
        layoutAnimOptions.removeAllViews();
        List<TransitionAnimationManager.AnimItem> items = TransitionAnimationManager.getAnimations();
        TransitionAnimationManager.AnimItem currentSelected = TransitionAnimationManager.getSelectedAnimation(this);

        LayoutInflater inflater = LayoutInflater.from(this);

        for (TransitionAnimationManager.AnimItem item : items) {
            View itemView = inflater.inflate(R.layout.item_anim_option, layoutAnimOptions, false);

            RadioButton rbSelect = itemView.findViewById(R.id.rb_anim_select);
            TextView tvName = itemView.findViewById(R.id.tv_anim_name);
            TextView tvDesc = itemView.findViewById(R.id.tv_anim_desc);
            Button btnTest = itemView.findViewById(R.id.btn_test_preview);

            tvName.setText(item.name);
            tvDesc.setText(item.description);

            boolean isCurrent = item.id.equals(currentSelected.id);
            rbSelect.setChecked(isCurrent);

            if (isCurrent) {
                itemView.setBackgroundResource(R.drawable.morsalin_preview_frame);
                tvName.setTextColor(getResources().getColor(R.color.morsalin_cyan));
            } else {
                itemView.setBackgroundResource(R.drawable.morsalin_button_bg);
                tvName.setTextColor(getResources().getColor(R.color.white));
            }

            View.OnClickListener selectListener = v -> {
                TransitionAnimationManager.setSelectedAnimation(this, item.id);
                refreshMenuSummaries();
                populateAnimationList();
                MorsalinToast.show(this, R.drawable.ic_content_copy,
                        "Transition Set Successfully!",
                        item.name + " is now active across the entire app.");
            };

            itemView.setOnClickListener(selectListener);

            btnTest.setOnClickListener(v -> {
                TransitionAnimationManager.setSelectedAnimation(this, item.id);
                Intent testIntent = new Intent(this, SettingsActivity.class);
                testIntent.putExtra(EXTRA_OPEN_TRANSITIONS, true);
                finish();
                overridePendingTransition(0, 0);
                startActivity(testIntent);
                overridePendingTransition(item.enterAnim, item.exitAnim);
            });

            layoutAnimOptions.addView(itemView);
        }
    }

    @Override
    public void onBackPressed() {
        if (isShowingTransitions) {
            showMainSettingsMenu();
        } else {
            super.onBackPressed();
            TransitionAnimationManager.applyBackward(this);
        }
    }
}
