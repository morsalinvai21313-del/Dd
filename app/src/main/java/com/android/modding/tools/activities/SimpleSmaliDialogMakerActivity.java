package com.android.modding.tools.activities;

import com.android.modding.tools.dialogmaker.DialogConfig;

/**
 * Simple Smali Dialog Maker.
 * Backed by real Dalvik classes.dex compilation, live preview, and GUIDE.smali.
 */
public class SimpleSmaliDialogMakerActivity extends BaseDialogMakerActivity {

    @Override
    protected DialogConfig getInitialConfig() {
        return DialogConfig.createSimpleSmaliDefault();
    }

    @Override
    protected String getScreenTitle() {
        return "Simple Smali Dialog Maker";
    }
}
