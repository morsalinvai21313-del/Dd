package com.android.modding.tools.helpers;

/**
 * Universal Watermark & Clean File Formatter for Morsalin Modding Tools.
 * Inserts a professional commented watermark at the top of exported/downloaded files.
 */
public class WatermarkHelper {

    public static final String SMALI_WATERMARK =
            "# ========================================================\n" +
            "# Morsalin Modding Tools\n" +
            "# Developed & Powered by Morsalin\n" +
            "# All Rights Reserved\n" +
            "# ========================================================\n\n";

    public static final String CODE_WATERMARK =
            "/*\n" +
            " * ========================================================\n" +
            " * Morsalin Modding Tools\n" +
            " * Developed & Powered by Morsalin\n" +
            " * All Rights Reserved\n" +
            " * ========================================================\n" +
            " */\n\n";

    /**
     * Applies watermark to Smali code if not already present.
     */
    public static String applySmaliWatermark(String smaliCode) {
        if (smaliCode == null) return SMALI_WATERMARK;
        String trimmed = smaliCode.trim();
        if (trimmed.startsWith("# ========================================================") ||
                trimmed.contains("Morsalin Modding Tools")) {
            return smaliCode;
        }
        return SMALI_WATERMARK + trimmed + "\n";
    }

    /**
     * Applies watermark to Java or Kotlin code if not already present.
     */
    public static String applyJavaOrKotlinWatermark(String code, boolean isKotlin) {
        if (code == null) return CODE_WATERMARK;
        String trimmed = code.trim();
        if (trimmed.startsWith("/*\n * ========================================================") ||
                trimmed.contains("Morsalin Modding Tools")) {
            return code;
        }
        return CODE_WATERMARK + trimmed + "\n";
    }

    /**
     * Automatically inspects filename extension and applies appropriate commented watermark.
     */
    public static String applyWatermarkForFile(String fileName, String content) {
        if (content == null) content = "";
        if (fileName != null && fileName.toLowerCase().endsWith(".smali")) {
            return applySmaliWatermark(content);
        } else {
            boolean isKotlin = fileName != null && fileName.toLowerCase().endsWith(".kt");
            return applyJavaOrKotlinWatermark(content, isKotlin);
        }
    }
}
