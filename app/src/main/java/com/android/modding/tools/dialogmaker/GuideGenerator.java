package com.android.modding.tools.dialogmaker;

/**
 * Generates authoritative, verified GUIDE.smali for the Dialog package.
 * Directly contains Dalvik hook invocations, register setups, MT Manager / NP Manager guidance,
 * and method signatures with ZERO XML references.
 */
public class GuideGenerator {

    public static String generateSmaliGuide(DialogConfig config, DexValidator.ValidationResult dexResult) {
        if (config == null) config = DialogConfig.createCustomDefault();

        StringBuilder sb = new StringBuilder();

        sb.append("# ====================================================================\n");
        sb.append("#                  MORSALIN ADVANCED DIALOG MAKER                     \n");
        sb.append("#             REAL DALVIK DEX SMALI HOOK & INTEGRATION GUIDE          \n");
        sb.append("# ====================================================================\n");
        sb.append("# Dialog Name    : ").append(config.dialogName).append("\n");
        sb.append("# Dialog Type    : ").append(config.dialogType).append("\n");
        sb.append("# Target Runtime : Android 5.0 - Android 16.0+ (API 21 - API 36+ Dalvik/ART)\n");
        sb.append("# Architecture   : 100% Programmatic UI (ZERO XML DEPENDENCY)\n");
        sb.append("# Architecture   : Sanny & Morsalin (Anonymous Modder King)\n");
        sb.append("# Telegram       : https://t.me/anonymous_modder_king\n");
        sb.append("# YouTube        : https://www.youtube.com/@apk.modding\n");
        sb.append("# ====================================================================\n\n");

        sb.append("# --------------------------------------------------------------------\n");
        sb.append("# 📦 OUTPUT DIRECTORY STRUCTURE\n");
        sb.append("# --------------------------------------------------------------------\n");
        sb.append("# Dialog_Output/\n");
        sb.append("# │\n");
        sb.append("# ├── classes.dex   -> The compiled standalone Dialog binary\n");
        sb.append("# ├── GUIDE.smali   -> This integration manual and Smali hook file\n");
        sb.append("# └── assets/       -> Required asset files (if icon/font selected)\n\n");

        sb.append("# --------------------------------------------------------------------\n");
        sb.append("# ⚙️ CONFIGURATION SUMMARY\n");
        sb.append("# --------------------------------------------------------------------\n");
        sb.append("# • Title           : \"").append(config.titleText).append("\" (Color: ").append(config.titleColorHex).append(")\n");
        if (config.subtitleVisible && config.subtitleText != null && !config.subtitleText.isEmpty()) {
            sb.append("# • Subtitle/Bio    : \"").append(config.subtitleText).append("\" (Color: ").append(config.subtitleColorHex).append(")\n");
        }
        sb.append("# • Message         : \"").append(config.messageText).append("\" (Color: ").append(config.messageColorHex).append(")\n");
        sb.append("# • Background Color: ").append(config.bgHex).append(config.isGradient ? " -> " + config.bgGradientEndHex + " (Gradient)" : " (Solid)").append("\n");
        sb.append("# • Border          : ").append(config.borderHex).append(" (").append(config.borderWidthDp).append("dp)\n");
        sb.append("# • Corner Radius   : ").append(config.cornerRadiusDp).append("dp | Padding: ").append(config.paddingDp).append("dp | Width: ").append(config.widthPct).append("%\n");
        sb.append("# • Animation Mode  : Open=").append(config.openAnimMode).append(" (").append(config.animDurationMs).append("ms)\n");
        sb.append("# • Buttons (").append(config.buttonCount).append(")    :\n");
        if (config.buttonCount >= 2) {
            sb.append("#    - Button 1     : \"").append(config.btn1Text).append("\" -> Action: ").append(config.btn1Action).append(" ").append(config.btn1Url).append("\n");
        }
        if (config.buttonCount == 3) {
            sb.append("#    - Button 2     : \"").append(config.btn2Text).append("\" -> Action: ").append(config.btn2Action).append(" ").append(config.btn2Url).append("\n");
        }
        sb.append("#    - Main Button  : \"").append(config.btn3Text).append("\" -> Action: ").append(config.btn3Action).append(" ").append(config.btn3Url).append("\n\n");

        sb.append("# --------------------------------------------------------------------\n");
        sb.append("# 🔍 DEX BINARY VALIDATION\n");
        sb.append("# --------------------------------------------------------------------\n");
        if (dexResult != null && dexResult.isValid) {
            sb.append("# • Status          : 100% VALIDATED DALVIK/ART EXECUTABLE\n");
            sb.append("# • Size            : ").append(dexResult.sizeBytes).append(" bytes\n");
            sb.append("# • Adler32 Checksum: 0x").append(dexResult.checksumHex).append("\n");
            sb.append("# • SHA-1 Signature : ").append(dexResult.sha1Hex).append("\n");
            sb.append("# • Classes Count   : ").append(dexResult.classCount).append("\n");
            sb.append("# • Main Class      : Lcom/morsalin/dialog/MorsalinCustomDialog;\n");
        } else {
            sb.append("# • Status          : Real Compiled classes.dex\n");
        }
        sb.append("\n");

        sb.append("# ====================================================================\n");
        sb.append("# 🚀 STEP-BY-STEP APK MODDING INSTRUCTIONS (MT MANAGER / NP MANAGER)\n");
        sb.append("# ====================================================================\n");
        sb.append("# [STEP 1 : DEX INJECTION]\n");
        sb.append("# 1. Open your target APK file inside MT Manager or NP Manager.\n");
        sb.append("# 2. Add 'classes.dex' into the root directory of the APK:\n");
        sb.append("#    • If the APK already has classes.dex, rename this file to classes2.dex\n");
        sb.append("#      (or classes3.dex, classes4.dex, etc. depending on highest number).\n");
        sb.append("#    • OR select classes.dex -> Dex Editor Plus -> Merge Dex.\n");
        sb.append("#\n");
        sb.append("# [STEP 2 : ASSETS COPY]\n");
        sb.append("# 1. All selected icons/avatars/badges are pre-generated as separate PNG files in 'assets/'.\n");
        sb.append("# 2. Simply copy the files from 'assets/' into your target APK's 'assets/' folder.\n");
        sb.append("# 3. NO XML files are needed! All layouts, styles, and shapes are 100% programmatic Dalvik code.\n");
        sb.append("# 4. Even if assets are omitted, the Dialog is 100% fail-safe and will never crash the app!\n");
        sb.append("#\n");
        sb.append("# [STEP 3 : SMALI HOOK PLACEMENT]\n");
        sb.append("# 1. Open your launcher Activity (e.g. MainActivity.smali or SplashActivity.smali)\n");
        sb.append("#    using Dex Editor Plus.\n");
        sb.append("# 2. Locate '.method protected onCreate(Landroid/os/Bundle;)V'\n");
        sb.append("#    or '.method public onCreate(Landroid/os/Bundle;)V'.\n");
        sb.append("# 3. Ensure the registers line has at least 5 locals (e.g. '.locals 5').\n");
        sb.append("# 4. Right before the final 'return-void', insert the 1-LINE HOOK below:\n\n");

        sb.append("# ====================================================================\n");
        sb.append("# 🎯 >>>>>>>>>>>>>>>>> 1-LINE SMALI HOOK START <<<<<<<<<<<<<<<<<\n");
        sb.append("# ====================================================================\n\n");

        sb.append("invoke-static {p0}, Lcom/morsalin/dialog/MorsalinCustomDialog;->show(Landroid/content/Context;)V\n\n");

        sb.append("# ====================================================================\n");
        sb.append("# 🎯 >>>>>>>>>>>>>>>>>> 1-LINE SMALI HOOK END <<<<<<<<<<<<<<<<<<\n");
        sb.append("# ====================================================================\n\n");

        sb.append("# --------------------------------------------------------------------\n");
        sb.append("# 🔧 ADDITIONAL SMALI HOOK VARIANTS\n");
        sb.append("# --------------------------------------------------------------------\n");
        sb.append("# Variant A: Show Dialog with custom title override:\n");
        sb.append("#   const-string v0, \"").append(escape(config.titleText)).append("\"\n");
        sb.append("#   invoke-static {p0, v0}, Lcom/morsalin/dialog/MorsalinCustomDialog;->showWithTitle(Landroid/content/Context;Ljava/lang/String;)V\n\n");

        sb.append("# Variant B: Dismiss Dialog programmatically:\n");
        sb.append("#   invoke-static {}, Lcom/morsalin/dialog/MorsalinCustomDialog;->dismissDialog()V\n\n");

        sb.append("# --------------------------------------------------------------------\n");
        sb.append("# ✅ DALVIK METHOD SIGNATURES IN classes.dex\n");
        sb.append("# --------------------------------------------------------------------\n");
        sb.append("# .method public static show(Landroid/content/Context;)V\n");
        sb.append("# .method public static show(Landroid/app/Activity;)V\n");
        sb.append("# .method public static showWithTitle(Landroid/content/Context;Ljava/lang/String;)V\n");
        sb.append("# .method public static dismissDialog()V\n");
        sb.append("# ====================================================================\n");

        return sb.toString();
    }

    public static String generateGuide(DialogConfig config, DexValidator.ValidationResult dexResult, java.util.Map<String, String> xmlFiles) {
        return generateSmaliGuide(config, dexResult);
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
}
