package com.android.modding.tools.activities;

import com.android.modding.tools.toastmaker.ToastConfig;

/**
 * Simple Smali Toast Maker.
 * Focused on clean, minimal, production-ready Dalvik Toast executables (classes.dex),
 * GUIDE.smali hooks, and asset bundling.
 */
public class SimpleSmaliToastActivity extends BaseToastMakerActivity {

    @Override
    protected ToastConfig getInitialConfig() {
        return ToastConfig.createSimpleDefault();
    }

    @Override
    protected String getScreenTitle() {
        return "Simple Smali Toast Maker";
    }

    @Override
    protected void setupPresets() {
        if (tvPresetsCardTitle != null) {
            tvPresetsCardTitle.setText("⚡ SIMPLE SMALI QUICK PRESETS");
        }

        if (btnPreset1 != null) {
            btnPreset1.setText("Clean Minimal");
            btnPreset1.setOnClickListener(v -> {
                ToastConfig p = ToastConfig.createSimpleDefault();
                p.toastName = "Simple_Clean_Toast";
                p.messageText = "Welcome to Modded App by Morsalin!";
                p.bgHex = "#1A1D2E";
                p.borderHex = "#00E5FF";
                p.cornerRadiusDp = 16;
                p.borderWidthDp = 2;
                p.animMode = "Fade";
                applyPreset(p, "Clean Minimal");
            });
        }

        if (btnPreset2 != null) {
            btnPreset2.setText("Slate Dark");
            btnPreset2.setOnClickListener(v -> {
                ToastConfig p = ToastConfig.createSimpleDefault();
                p.toastName = "Simple_Slate_Dark";
                p.messageText = "System Feature Initialized Successfully";
                p.bgHex = "#121820";
                p.borderHex = "#37474F";
                p.cornerRadiusDp = 12;
                p.borderWidthDp = 1;
                p.animMode = "Slide";
                applyPreset(p, "Slate Dark");
            });
        }

        if (btnPreset3 != null) {
            btnPreset3.setText("Cyan Alert");
            btnPreset3.setOnClickListener(v -> {
                ToastConfig p = ToastConfig.createSimpleDefault();
                p.toastName = "Simple_Cyan_Alert";
                p.messageText = "VIP Privileges Activated • Morsalin";
                p.bgHex = "#051A24";
                p.borderHex = "#00E5FF";
                p.cornerRadiusDp = 20;
                p.borderWidthDp = 2;
                p.animMode = "Bounce";
                applyPreset(p, "Cyan Alert");
            });
        }

        if (btnPreset4 != null) {
            btnPreset4.setText("Emerald Success");
            btnPreset4.setOnClickListener(v -> {
                ToastConfig p = ToastConfig.createSimpleDefault();
                p.toastName = "Simple_Emerald_Toast";
                p.messageText = "Anti-Ban Protection Enabled (Active)";
                p.bgHex = "#0A2016";
                p.borderHex = "#00E676";
                p.cornerRadiusDp = 18;
                p.borderWidthDp = 2;
                p.animMode = "Zoom";
                applyPreset(p, "Emerald Success");
            });
        }
    }
}
