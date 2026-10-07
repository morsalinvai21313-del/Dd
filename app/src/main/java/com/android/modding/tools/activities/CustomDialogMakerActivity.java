package com.android.modding.tools.activities;

import com.android.modding.tools.dialogmaker.DialogConfig;

/**
 * Custom / Mix & Match Dialog Maker.
 * Backed by real Dalvik classes.dex compilation, live preview, and GUIDE.smali.
 */
public class CustomDialogMakerActivity extends BaseDialogMakerActivity {

    @Override
    protected DialogConfig getInitialConfig() {
        return DialogConfig.createCustomDefault();
    }

    @Override
    protected String getScreenTitle() {
        return "Custom Dialog Maker";
    }
}
