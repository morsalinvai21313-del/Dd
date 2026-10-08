package com.android.modding.tools.toastmaker;

import android.content.Context;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Generates and bundles assets for Toast Package Exporter.
 * Creates clean JSON configs and manifests in assets/ folder.
 */
public class ToastAssetGenerator {

    public static class AssetBundle {
        public final Map<String, byte[]> binaryAssets = new LinkedHashMap<>();
        public final Map<String, String> textAssets = new LinkedHashMap<>();
    }

    public static AssetBundle generateAssets(ToastConfig config, Context context) {
        AssetBundle bundle = new AssetBundle();
        if (config == null) return bundle;

        // 1. JSON Configuration in assets/
        String json = config.toJson();
        bundle.textAssets.put("assets/toast_config.json", json);

        // 2. Technical Manifest
        StringBuilder mf = new StringBuilder();
        mf.append("PACKAGE_NAME: com.morsalin.toast\n");
        mf.append("CLASS_NAME: MorsalinCustomToast\n");
        mf.append("TYPE: ").append(config.toastType).append("\n");
        mf.append("TITLE: ").append(config.titleText).append("\n");
        mf.append("MESSAGE: ").append(config.messageText).append("\n");
        mf.append("ANIMATION: ").append(config.animMode).append("\n");
        mf.append("HOOK: invoke-static {p0}, Lcom/morsalin/toast/MorsalinCustomToast;->show(Landroid/content/Context;)V\n");
        if (config.hasCustomImage && config.customImageBytes != null && config.customImageBytes.length > 0) {
            mf.append("CUSTOM_IMAGE: TRUE\n");
            mf.append("IMAGE_ASSET: assets/toast_icon.png\n");
            bundle.binaryAssets.put("assets/toast_icon.png", config.customImageBytes);
        }
        mf.append("ZERO_XML: TRUE\n");
        bundle.textAssets.put("assets/toast_manifest.txt", mf.toString());

        // 3. Quick Readme
        String readme = "⚡ MORSALIN XML CREATOR PRO — TOAST ASSET BUNDLE ⚡\n\n"
                + "This folder contains optional metadata and assets for the modded application.\n"
                + "The primary functional file is classes.dex located in the root of this ZIP package.\n"
                + "Copy classes.dex into your target APK and invoke via GUIDE.smali.\n";
        bundle.textAssets.put("assets/README_ASSETS.txt", readme);

        return bundle;
    }
}
