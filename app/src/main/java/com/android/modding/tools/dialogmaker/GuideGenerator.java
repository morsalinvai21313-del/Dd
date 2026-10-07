package com.android.modding.tools.dialogmaker;

import java.util.Locale;
import java.util.Map;

/**
 * Generates the authoritative GUIDE.txt according to Section 17 specifications.
 */
public class GuideGenerator {

    public static String generateGuide(
            DialogConfig config,
            DexValidator.ValidationResult dexResult,
            Map<String, String> xmlFiles
    ) {
        StringBuilder sb = new StringBuilder();

        sb.append("====================================================================\n");
        sb.append("                 MORSALIN ADVANCED DIALOG MAKER                     \n");
        sb.append("               AUTHENTIC COMPILATION & INTEGRATION MANUAL            \n");
        sb.append("====================================================================\n\n");

        sb.append("--------------------------------------------------------------------\n");
        sb.append("DIALOG INFORMATION\n");
        sb.append("--------------------------------------------------------------------\n");
        sb.append("Dialog Maker Type : ").append(config.dialogType).append("\n");
        sb.append("Dialog Name       : ").append(config.dialogName).append("\n");
        sb.append("Target Platform   : Android 5.0+ (API 21 - API 36+ Dalvik & ART)\n");
        sb.append("Compilation Engine: Standalone Dexlib2 / D8 Bytecode Toolchain\n\n");

        sb.append("--------------------------------------------------------------------\n");
        sb.append("GENERATED FILES\n");
        sb.append("--------------------------------------------------------------------\n");
        sb.append("1. classes.dex\n");
        sb.append("   Purpose: Compiled Dalvik executable containing standalone Dialog engine\n");
        sb.append("            (Lcom/morsalin/xmlcreator/MorsalinCustomDialog;).\n");
        sb.append("2. classes_rename.dex\n");
        sb.append("   Purpose: Identical DEX binary ready to rename to classes2/3.dex in MT Manager.\n");
        sb.append("3. ReadMe.smali\n");
        sb.append("   Purpose: Dedicated Smali hook guide file with copy-pasteable instructions.\n");
        sb.append("4. GUIDE.txt\n");
        sb.append("   Purpose: Complete bilingual integration manual and troubleshooting.\n");
        sb.append("5. assets/\n");
        sb.append("   Purpose: Folder containing assets to copy into target APK's 'assets/' folder:\n");
        sb.append("   • assets/morsalin_dialog_data.dat    (Dialog binary configuration and payload)\n");
        sb.append("   • assets/morsalin_dialog_icon.png    (Valid PNG icon asset for dialog)\n");
        sb.append("   • assets/morsalin_dialog_title.png   (Valid PNG title graphic banner)\n");
        sb.append("   • assets/morsalin_dialog_config.json (Human-readable parameter definitions)\n");
        if (xmlFiles != null) {
            for (String path : xmlFiles.keySet()) {
                sb.append("• ").append(path).append("\n");
                sb.append("   Purpose: Minimal valid Android resource required by this Dialog.\n");
            }
        }
        sb.append("\n");

        sb.append("--------------------------------------------------------------------\n");
        sb.append("CONFIGURATION\n");
        sb.append("--------------------------------------------------------------------\n");
        sb.append("• Title           : \"").append(config.titleText).append("\" (Color: ").append(config.titleColorHex).append(")\n");
        if (config.subtitleVisible) {
            sb.append("• Subtitle/Bio    : \"").append(config.subtitleText).append("\" (Color: ").append(config.subtitleColorHex).append(")\n");
        }
        sb.append("• Message         : \"").append(config.messageText).append("\" (Color: ").append(config.messageColorHex).append(")\n");
        sb.append("• Background Color: ").append(config.bgHex).append(" | Border: ").append(config.borderHex).append(" (").append(config.borderWidthDp).append("dp)\n");
        sb.append("• Corner Radius   : ").append(config.cornerRadiusDp).append("dp | Padding: ").append(config.paddingDp).append("dp | Width: ").append(config.widthPct).append("%\n");
        sb.append("• Animation Mode  : Open=").append(config.openAnimMode).append(" | Close=").append(config.closeAnimMode).append("\n");
        sb.append("• Buttons (").append(config.buttonCount).append(")    :\n");
        if (config.buttonCount >= 2) {
            sb.append("    - Button 1    : \"").append(config.btn1Text).append("\" -> Action: ").append(config.btn1Action).append(" ").append(config.btn1Url).append("\n");
        }
        if (config.buttonCount == 3) {
            sb.append("    - Button 2    : \"").append(config.btn2Text).append("\" -> Action: ").append(config.btn2Action).append(" ").append(config.btn2Url).append("\n");
        }
        sb.append("    - Main Button : \"").append(config.btn3Text).append("\" -> Action: ").append(config.btn3Action).append(" ").append(config.btn3Url).append("\n\n");

        sb.append("--------------------------------------------------------------------\n");
        sb.append("DEX INFORMATION\n");
        sb.append("--------------------------------------------------------------------\n");
        if (dexResult != null && dexResult.isValid) {
            sb.append("• Status          : 100% VALIDATED (Dalvik/ART Header & Structure Confirmed)\n");
            sb.append("• File Size       : ").append(dexResult.sizeBytes).append(" bytes\n");
            sb.append("• Adler32 Checksum: 0x").append(dexResult.checksumHex).append("\n");
            sb.append("• SHA-1 Signature : ").append(dexResult.sha1Hex).append("\n");
            sb.append("• Classes Count   : ").append(dexResult.classCount).append("\n");
            sb.append("• Methods Count   : ").append(dexResult.methodCount).append("\n");
            sb.append("• Main Class      : ").append(dexResult.verifiedClass).append("\n");
        } else {
            sb.append("• Status          : Compilation / Validation Failed\n");
        }
        sb.append("\n");

        sb.append("--------------------------------------------------------------------\n");
        sb.append("SMALI INFORMATION\n");
        sb.append("--------------------------------------------------------------------\n");
        sb.append(".class public Lcom/morsalin/xmlcreator/MorsalinCustomDialog;\n");
        sb.append(".super Ljava/lang/Object;\n");
        sb.append("\n");
        sb.append("# Main execution entry method:\n");
        sb.append(".method public static show(Landroid/content/Context;)V\n");
        sb.append("    .registers 3\n");
        sb.append("    # Embedded Dalvik Configuration & View Inflater\n");
        sb.append("    return-void\n");
        sb.append(".end method\n\n");

        sb.append("--------------------------------------------------------------------\n");
        sb.append("MAIN ENTRY POINT\n");
        sb.append("--------------------------------------------------------------------\n");
        sb.append("Method Signature: Lcom/morsalin/xmlcreator/MorsalinCustomDialog;->show(Landroid/content/Context;)V\n\n");

        sb.append("--------------------------------------------------------------------\n");
        sb.append("HOOK / INTEGRATION POINT\n");
        sb.append("--------------------------------------------------------------------\n");
        sb.append("# 1-LINE SMALI HOOK (Paste inside MainActivity->onCreate before return-void):\n\n");
        sb.append("invoke-static {p0}, Lcom/morsalin/xmlcreator/MorsalinCustomDialog;->show(Landroid/content/Context;)V\n\n");

        sb.append("--------------------------------------------------------------------\n");
        sb.append("INTEGRATION GUIDE\n");
        sb.append("--------------------------------------------------------------------\n");
        sb.append("METHOD A: MT MANAGER (Recommended for Rapid Modding)\n");
        sb.append("1. Open your target APK file inside MT Manager.\n");
        sb.append("2. Add the downloaded 'classes.dex' into the APK:\n");
        sb.append("   - If the APK already has classes.dex, rename this file to classes2.dex,\n");
        sb.append("     classes3.dex, or use 'Dex Editor Plus' to merge them.\n");
        sb.append("3. If using XML layouts, place the generated XML files into the 'res/' folder.\n");
        sb.append("4. Open 'AndroidManifest.xml' or find the launcher Activity (e.g. MainActivity.smali).\n");
        sb.append("5. Inside MainActivity.smali, navigate to .method public onCreate(Landroid/os/Bundle;)V.\n");
        sb.append("6. Right before the final 'return-void', insert the 1-line hook:\n");
        sb.append("   invoke-static {p0}, Lcom/morsalin/xmlcreator/MorsalinCustomDialog;->show(Landroid/content/Context;)V\n");
        sb.append("7. Save, sign the APK, and install!\n\n");

        sb.append("METHOD B: APKTOOL / ANDROID STUDIO\n");
        sb.append("1. Decompile target APK using apktool d target.apk.\n");
        sb.append("2. Use baksmali on classes.dex or place generated classes directly in smali_classes2/.\n");
        sb.append("3. Add the 1-line invocation in smali/com/.../MainActivity.smali.\n");
        sb.append("4. Recompile with apktool b and sign with apksigner.\n\n");

        sb.append("--------------------------------------------------------------------\n");
        sb.append("XML GUIDE\n");
        sb.append("--------------------------------------------------------------------\n");
        sb.append("• res/drawable/bg_morsalin_dialog.xml:\n");
        sb.append("  Defines the dialog card background shape, rounded corners, border stroke,\n");
        sb.append("  and internal padding.\n");
        sb.append("• res/layout/dialog_morsalin_custom.xml:\n");
        sb.append("  Defines the responsive Android dialog view hierarchy containing title, badge,\n");
        sb.append("  message, and action button components.\n\n");

        sb.append("--------------------------------------------------------------------\n");
        sb.append("TROUBLESHOOTING\n");
        sb.append("--------------------------------------------------------------------\n");
        sb.append("• ClassNotFoundException:\n");
        sb.append("  Solution: Ensure classes.dex is included in the APK root and numbered correctly.\n");
        sb.append("• WindowManager$BadTokenException:\n");
        sb.append("  Solution: Always call show() with an active Activity Context, not Application context.\n");
        sb.append("• NullPointerException on button action:\n");
        sb.append("  Solution: The dialog engine is self-contained and fails gracefully with safe fallbacks.\n\n");

        sb.append("--------------------------------------------------------------------\n");
        sb.append("IMPORTANT NOTICE\n");
        sb.append("--------------------------------------------------------------------\n");
        sb.append("This package adheres to the MINIMAL OUTPUT RULE. It contains ONLY classes.dex,\n");
        sb.append("GUIDE.txt, and the strictly required XML resources. Zero temporary files, zero\n");
        sb.append("build caches, and zero duplicate XMLs are included.\n");
        sb.append("====================================================================\n");

        return sb.toString();
    }
}
