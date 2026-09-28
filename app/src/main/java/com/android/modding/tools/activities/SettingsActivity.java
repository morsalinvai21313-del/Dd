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

    private LinearLayout layoutAnimOptions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        findViewById(R.id.btn_settings_back).setOnClickListener(v -> {
            finish();
            TransitionAnimationManager.applyBackward(this);
        });

        layoutAnimOptions = findViewById(R.id.layout_anim_options);
        populateAnimationList();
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
                populateAnimationList();
                MorsalinToast.show(this, R.drawable.ic_content_copy,
                        "Transition Set Successfully!",
                        item.name + " is now active across the entire app.");
            };

            itemView.setOnClickListener(selectListener);

            btnTest.setOnClickListener(v -> {
                // Test transition effect immediately by restarting this screen with the test animation
                TransitionAnimationManager.setSelectedAnimation(this, item.id);
                Intent testIntent = new Intent(this, SettingsActivity.class);
                testIntent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                finish();
                overridePendingTransition(0, 0);
                startActivity(new Intent(this, SettingsActivity.class));
                overridePendingTransition(item.enterAnim, item.exitAnim);
            });

            layoutAnimOptions.addView(itemView);
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        TransitionAnimationManager.applyBackward(this);
    }
}
