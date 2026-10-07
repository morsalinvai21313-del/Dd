package com.android.modding.tools.activities;

import com.android.modding.tools.dialogmaker.DialogConfig;

/**
 * Notice Alert Dialog Maker.
 * Backed by real Dalvik classes.dex compilation, live preview, and GUIDE.smali.
 */
public class NoticeDialogMakerActivity extends BaseDialogMakerActivity {

    @Override
    protected DialogConfig getInitialConfig() {
        return DialogConfig.createNoticeDefault();
    }

    @Override
    protected String getScreenTitle() {
        return "Notice Alert Dialog Maker";
    }
}
