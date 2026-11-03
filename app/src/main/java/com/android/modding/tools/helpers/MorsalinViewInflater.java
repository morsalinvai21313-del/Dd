package com.android.modding.tools.helpers;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatViewInflater;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatCheckBox;
import androidx.appcompat.widget.AppCompatCheckedTextView;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatRadioButton;
import androidx.appcompat.widget.AppCompatTextView;

/**
 * Custom AppCompatViewInflater that automatically loads the custom font
 * from assets/fonts/comic_neue.ttf and applies it to all text-based views
 * across the entire application while preserving Bold/Italic styles.
 */
public class MorsalinViewInflater extends AppCompatViewInflater {

    private static Typeface cachedRegularTypeface;
    private static Typeface cachedBoldTypeface;
    private static boolean fontLoadAttempted = false;

    public static synchronized Typeface getAppTypeface(Context context, boolean bold) {
        if (!fontLoadAttempted && context != null) {
            fontLoadAttempted = true;
            try {
                cachedRegularTypeface = androidx.core.content.res.ResourcesCompat.getFont(context, com.android.modding.tools.R.font.comic_neue);
            } catch (Throwable ignored) {}
            if (cachedRegularTypeface == null) {
                try {
                    cachedRegularTypeface = Typeface.createFromAsset(context.getAssets(), "fonts/comic_neue.ttf");
                } catch (Throwable ignored) {}
            }
            if (cachedRegularTypeface != null) {
                try {
                    cachedBoldTypeface = Typeface.create(cachedRegularTypeface, Typeface.BOLD);
                } catch (Throwable ignored) {
                    cachedBoldTypeface = cachedRegularTypeface;
                }
            } else {
                cachedRegularTypeface = Typeface.DEFAULT;
                cachedBoldTypeface = Typeface.DEFAULT_BOLD;
            }
        }
        if (bold) {
            return cachedBoldTypeface != null ? cachedBoldTypeface : Typeface.DEFAULT_BOLD;
        } else {
            return cachedRegularTypeface != null ? cachedRegularTypeface : Typeface.DEFAULT;
        }
    }

    public static void applyCustomFont(TextView tv) {
        if (tv == null) return;
        if (LightingTextHelper.isCodeView(tv)) return;
        try {
            Typeface current = tv.getTypeface();
            int style = (current != null) ? current.getStyle() : Typeface.NORMAL;
            boolean isBold = (style & Typeface.BOLD) != 0;
            Typeface base = getAppTypeface(tv.getContext(), isBold);
            tv.setTypeface(base, style);
        } catch (Throwable ignored) {}
    }

    public static void applyStylingAndTextColor(TextView tv) {
        if (tv == null) return;
        if (LightingTextHelper.isCodeView(tv)) {
            tv.setTypeface(Typeface.MONOSPACE);
            tv.setTextColor(android.graphics.Color.parseColor("#00FF88"));
            tv.setTag("code");
            return;
        }
        applyCustomFont(tv);
        tv.setTextColor(android.graphics.Color.WHITE);
        if (tv instanceof android.widget.EditText) {
            ((android.widget.EditText) tv).setHintTextColor(android.graphics.Color.parseColor("#A0FFFFFF"));
        }
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                tv.setCompoundDrawableTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE));
            }
        } catch (Throwable ignored) {}
    }

    @NonNull
    @Override
    protected AppCompatTextView createTextView(Context context, AttributeSet attrs) {
        AppCompatTextView view = super.createTextView(context, attrs);
        applyStylingAndTextColor(view);
        return view;
    }

    @NonNull
    @Override
    protected AppCompatButton createButton(Context context, AttributeSet attrs) {
        AppCompatButton view = super.createButton(context, attrs);
        applyStylingAndTextColor(view);
        try {
            view.setSupportBackgroundTintList(null);
            if (view.getBackground() == null) {
                view.setBackgroundResource(com.android.modding.tools.R.drawable.morsalin_button_bg);
            }
            view.setTextColor(android.graphics.Color.WHITE);
            view.setSupportCompoundDrawablesTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE));
        } catch (Throwable ignored) {}
        return view;
    }

    @NonNull
    @Override
    protected AppCompatEditText createEditText(Context context, AttributeSet attrs) {
        AppCompatEditText view = super.createEditText(context, attrs);
        if (LightingTextHelper.isCodeView(view)) {
            view.setTypeface(Typeface.MONOSPACE);
            view.setTextColor(android.graphics.Color.parseColor("#00FF88"));
            view.setTag("code");
        } else {
            applyStylingAndTextColor(view);
            view.setTextColor(android.graphics.Color.WHITE);
            view.setHintTextColor(android.graphics.Color.parseColor("#A0FFFFFF"));
        }
        return view;
    }

    @NonNull
    @Override
    protected AppCompatCheckBox createCheckBox(Context context, AttributeSet attrs) {
        AppCompatCheckBox view = super.createCheckBox(context, attrs);
        applyStylingAndTextColor(view);
        return view;
    }

    @NonNull
    @Override
    protected AppCompatRadioButton createRadioButton(Context context, AttributeSet attrs) {
        AppCompatRadioButton view = super.createRadioButton(context, attrs);
        applyStylingAndTextColor(view);
        return view;
    }

    @NonNull
    @Override
    protected AppCompatCheckedTextView createCheckedTextView(Context context, @Nullable AttributeSet attrs) {
        AppCompatCheckedTextView view = super.createCheckedTextView(context, attrs);
        applyStylingAndTextColor(view);
        return view;
    }
}
