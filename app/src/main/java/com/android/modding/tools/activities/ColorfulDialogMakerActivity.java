package com.android.modding.tools.activities;

import com.android.modding.tools.dialogmaker.DialogConfig;

/**
 * Colorful Neon Dialog Maker.
 * Backed by real Dalvik classes.dex compilation, live preview, and GUIDE.smali.
 */
public class ColorfulDialogMakerActivity extends BaseDialogMakerActivity {

    @Override
    protected DialogConfig getInitialConfig() {
        return DialogConfig.createColorfulDefault();
    }

    @Override
    protected String getScreenTitle() {
        return "Colorful Neon Dialog Maker";
    }
}
