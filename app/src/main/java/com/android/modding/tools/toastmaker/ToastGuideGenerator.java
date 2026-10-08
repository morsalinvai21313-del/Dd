package com.android.modding.tools.toastmaker;

import com.android.modding.tools.dialogmaker.DexValidator;

/**
 * Generates Clean Standalone hook.smali for MT Manager, APKTool, and NP Manager.
 * Contains purely the Dalvik hook invocation, stylish divider, and Islamic blessing with developer credit.
 */
public class ToastGuideGenerator {

    public static final String STYLISH_BORDER = "# ▰▱▰▱▰▱▰▱▰▱▰▱▰▱▰▱▰▱▰▱▰▱▰▱▰▱▰▱▰▱▰▱▰▱▰▱▰▱▰▱▰▱▰▱▰";

    public static String generateSmaliGuide(
            ToastConfig config,
            DexValidator.ValidationResult valResult,
            String inlineSmali
    ) {
        StringBuilder sb = new StringBuilder();

        sb.append("# ----------------------------------------------------\n");
        sb.append("# REAL DALVIK SMALI HOOK FOR ONCREATE\n");
        sb.append("# ----------------------------------------------------\n\n");

        sb.append("invoke-static {p0}, Lcom/morsalin/toast/MorsalinCustomToast;->show(Landroid/content/Context;)V\n\n");

        if (inlineSmali != null && !inlineSmali.trim().isEmpty()) {
            sb.append("# ALTERNATIVE IN-LINE SMALI HOOK:\n\n");
            sb.append(inlineSmali.trim()).append("\n\n");
        }

        sb.append(STYLISH_BORDER).append("\n");
        sb.append("# 🌸 لَا اِلَهَاِلّا اللهُمَحَمّدُرّসُوْলُالله(ﷺ)__🥰\n");
        sb.append("# -লা ইলাহা ইল্লাল্লাহু মুহাম্মাদর রসূল্লাহ\n");
        sb.append("# ডেভলপার বাই মোরসালিন খান 🇧🇩\n");
        sb.append(STYLISH_BORDER).append("\n");

        return sb.toString();
    }
}


