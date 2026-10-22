package com.android.modding.tools.activities;

import android.os.Bundle;

/**
 * Dedicated Activity for converting Kotlin source code into Java.
 * Pre-configures direction to KOTLIN_TO_JAVA with Kotlin sample code.
 */
public class KotlinToJavaActivity extends JavaKotlinConverterActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        if (getIntent() != null) {
            getIntent().putExtra(EXTRA_INITIAL_DIRECTION, "KOTLIN_TO_JAVA");
            getIntent().putExtra(EXTRA_SCREEN_TITLE, "Kotlin To Java");
        }
        super.onCreate(savedInstanceState);
    }
}
