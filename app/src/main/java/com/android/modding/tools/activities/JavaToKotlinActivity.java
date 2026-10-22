package com.android.modding.tools.activities;

import android.os.Bundle;

/**
 * Dedicated Activity for converting Java source code into Kotlin.
 * Pre-configures direction to JAVA_TO_KOTLIN with Java sample code.
 */
public class JavaToKotlinActivity extends JavaKotlinConverterActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (getIntent() != null) {
            getIntent().putExtra(EXTRA_INITIAL_DIRECTION, "JAVA_TO_KOTLIN");
            getIntent().putExtra(EXTRA_SCREEN_TITLE, "Java To Kotlin");
        }
        super.onCreate(savedInstanceState);
    }
}
