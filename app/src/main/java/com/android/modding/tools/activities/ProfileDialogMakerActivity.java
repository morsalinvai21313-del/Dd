package com.android.modding.tools.activities;

import com.android.modding.tools.dialogmaker.DialogConfig;

/**
 * Profile Card Dialog Maker.
 * Backed by real Dalvik classes.dex compilation, live preview, and GUIDE.smali.
 */
public class ProfileDialogMakerActivity extends BaseDialogMakerActivity {

    @Override
    protected DialogConfig getInitialConfig() {
        return DialogConfig.createProfileDefault();
    }

    @Override
    protected String getScreenTitle() {
        return "Profile Card Dialog Maker";
    }
}
