package com.android.modding.tools.dialogmaker;

import android.content.Context;

import com.android.modding.tools.helpers.GeneratedPackageExporter;
import com.android.modding.tools.helpers.MorsalinDexGenerator;

import java.util.Map;

/**
 * End-to-end Build Pipeline for Dialog Maker.
 * Executes validation, source generation, real DEX compilation, DEX binary validation,
 * guide generation, and clean packaging.
 */
public class DialogPackageBuilder {

    public static class BuildResult {
        public final boolean success;
        public final String errorMessage;
        public final GeneratedPackageExporter.GeneratedPackage generatedPackage;
        public final DexValidator.ValidationResult dexValidation;
        public final byte[] dexBytes;
        public final String guideContent;
        public final String readMeSmali;
        public final Map<String, String> xmlFiles;
        public final DialogAssetGenerator.AssetBundle assetBundle;

        public BuildResult(boolean success, String errorMessage,
                           GeneratedPackageExporter.GeneratedPackage generatedPackage,
                           DexValidator.ValidationResult dexValidation,
                           byte[] dexBytes, String guideContent,
                           String readMeSmali, Map<String, String> xmlFiles,
                           DialogAssetGenerator.AssetBundle assetBundle) {
            this.success = success;
            this.errorMessage = errorMessage;
            this.generatedPackage = generatedPackage;
            this.dexValidation = dexValidation;
            this.dexBytes = dexBytes;
            this.guideContent = guideContent;
            this.readMeSmali = readMeSmali;
            this.xmlFiles = xmlFiles;
            this.assetBundle = assetBundle;
        }

        public static BuildResult failure(String message) {
            return new BuildResult(false, message, null, null, null, null, null, null, null);
        }
    }

    public static BuildResult buildDialogPackage(Context context, DialogConfig config) {
        if (context == null || config == null) {
            return BuildResult.failure("Invalid context or null configuration.");
        }

        // 1. Validate Configuration
        if (config.titleText == null || config.titleText.trim().isEmpty()) {
            config.titleText = "Notice";
        }
        if (config.buttonCount < 1) config.buttonCount = 1;
        if (config.buttonCount > 3) config.buttonCount = 3;

        // 2. Generate Minimal Required XMLs
        XmlMinimizer.XmlBundle xmlBundle = XmlMinimizer.generateRequiredXmls(config);
        if (!xmlBundle.isValid) {
            return BuildResult.failure("XML Generation failed: " + xmlBundle.errorMessage);
        }

        // 3. Compile Real Dalvik DEX Binary
        byte[] dexBytes = MorsalinDexGenerator.buildCustomDialogDex(
                context,
                config.titleText,
                config.subtitleVisible ? config.subtitleText : "",
                config.messageVisible ? config.messageText : "",
                config.buttonCount,
                config.btn1Text,
                config.btn2Text,
                config.btn3Text,
                config.btn1Url,
                config.btn2Url,
                config.btn3Url,
                config.bgHex,
                config.borderHex,
                config.btnBgHex,
                config.titleColorHex,
                config.messageColorHex,
                config.cornerRadiusDp,
                config.borderWidthDp,
                config.paddingDp,
                config.widthPct,
                config.openAnimMode
        );

        if (dexBytes == null || dexBytes.length == 0) {
            return BuildResult.failure("DEX compilation engine returned empty binary.");
        }

        // 4. Validate Generated DEX Binary (Header, Checksum, SHA-1, Dexlib2)
        DexValidator.ValidationResult valResult = DexValidator.validate(dexBytes, context.getCacheDir());
        if (!valResult.isValid) {
            return BuildResult.failure("DEX binary validation failed: " + valResult.errorMessage);
        }

        // 5. Generate Guide & ReadMe.smali Hook Files
        String guideText = GuideGenerator.generateGuide(config, valResult, xmlBundle.files);
        String readMeSmali = SmaliHookGenerator.generateReadMeSmali(config, valResult);

        // 6. Generate Assets Directory Bundle (assets/Abc, assets/Modder_Hub_Icon, assets/Modder_Hub_Title, etc.)
        DialogAssetGenerator.AssetBundle assetBundle = DialogAssetGenerator.generateAssets(config, context);

        // 7. Assemble Clean Output Package
        String folderName = "Morsalin_" + config.dialogName.replaceAll("[^a-zA-Z0-9_]", "_");
        GeneratedPackageExporter.GeneratedPackage pkg =
                new GeneratedPackageExporter.GeneratedPackage(folderName, config.dialogType);

        // Primary DEX and MT Manager Rename DEX
        pkg.addDexBinary(dexBytes); // classes.dex
        pkg.binaryFiles.put("classes_rename.dex", dexBytes); // classes_rename.dex

        // Guides and Smali Hook
        pkg.setGuideContent("GUIDE.txt", guideText);
        pkg.addFile("ReadMe.smali", readMeSmali);

        // Assets directory files
        for (Map.Entry<String, byte[]> entry : assetBundle.binaryAssets.entrySet()) {
            pkg.binaryFiles.put(entry.getKey(), entry.getValue());
        }
        for (Map.Entry<String, String> entry : assetBundle.textAssets.entrySet()) {
            pkg.addFile(entry.getKey(), entry.getValue());
        }

        // Minimal required XML files
        for (Map.Entry<String, String> entry : xmlBundle.files.entrySet()) {
            pkg.addFile(entry.getKey(), entry.getValue());
        }

        return new BuildResult(true, null, pkg, valResult, dexBytes, guideText,
                readMeSmali, xmlBundle.files, assetBundle);
    }
}
