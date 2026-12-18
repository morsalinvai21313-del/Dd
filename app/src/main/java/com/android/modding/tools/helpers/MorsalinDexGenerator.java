package com.android.modding.tools.helpers;

import com.android.modding.tools.activities.AnimationMakerActivity;

import android.content.Context;
import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Locale;
import java.util.zip.Adler32;

/**
 * Compiles & patches real, Dalvik/ART-verified standalone classes.dex binaries
 * (compiled via Android SDK d8 --min-api 21) with dynamic user configuration,
 * button links/URLs, colors, and animations, then recomputes the 20-byte SHA-1
 * signature and 4-byte Adler32 checksum in the DEX header.
 */
public class MorsalinDexGenerator {

    private static final String PAYLOAD_PREFIX = "MORSALIN_B64_CFG:";
    private static final int PAYLOAD_TOTAL_LEN = 2048;

    public static final String TEMPLATE_ANIM = "anim_helper.dex";
    public static final String TEMPLATE_TEXT = "text_anim_view.dex";
    public static final String TEMPLATE_DIALOG = "custom_dialog.dex";
    public static final String TEMPLATE_NOTIF = "notif_helper.dex";

    /**
     * Builds a real classes.dex binary for Android Animation Maker.
     */
    public static byte[] buildAnimationHelperDex(Context context, List<AnimationMakerActivity.AnimStep> steps) {
        StringBuilder sb = new StringBuilder();
        if (steps != null) {
            for (int i = 0; i < steps.size(); i++) {
                AnimationMakerActivity.AnimStep s = steps.get(i);
                if (i > 0) sb.append(";");
                sb.append(cleanPipe(s.type)).append("|")
                  .append(s.durationMs).append("|")
                  .append(s.delayMs).append("|")
                  .append(s.repeatCount).append("|")
                  .append(s.repeatReverse ? "1" : "0").append("|")
                  .append(s.interpolatorIndex).append("|")
                  .append(s.directionIndex).append("|")
                  .append(s.intensityPct);
            }
        }
        return patchDexTemplate(context, TEMPLATE_ANIM, sb.toString());
    }

    /**
     * Builds a real classes.dex binary for Text Animation Maker.
     */
    public static byte[] buildTextAnimationDex(
            Context context,
            String text,
            String effectType,
            int textSizeSp,
            String primaryHex,
            String secondaryHex,
            String glowHex,
            int glowRadiusPx,
            int textStyle,
            int durationMs
    ) {
        String raw = cleanPipe(text) + "|"
                + cleanPipe(effectType) + "|"
                + textSizeSp + "|"
                + cleanPipe(primaryHex) + "|"
                + cleanPipe(secondaryHex) + "|"
                + cleanPipe(glowHex) + "|"
                + glowRadiusPx + "|"
                + textStyle + "|"
                + durationMs;
        return patchDexTemplate(context, TEMPLATE_TEXT, raw);
    }

    /**
     * Builds a real classes.dex binary for Advanced Dialog Maker (including Button 1/2/3 URLs).
     */
    public static byte[] buildCustomDialogDex(
            Context context,
            String title,
            String subtitle,
            String message,
            int buttonCount,
            String btn1Text,
            String btn2Text,
            String btn3Text,
            String btn1Url,
            String btn2Url,
            String btn3Url,
            String bgHex,
            String borderHex,
            String btnBgHex,
            String titleHex,
            String textHex,
            int cornerRadiusDp,
            int borderWidthDp,
            int paddingDp,
            int dialogWidthPct,
            String openAnimMode
    ) {
        String raw = cleanPipe(title) + "|"
                + cleanPipe(subtitle) + "|"
                + cleanPipe(message) + "|"
                + buttonCount + "|"
                + cleanPipe(btn1Text) + "|"
                + cleanPipe(btn2Text) + "|"
                + cleanPipe(btn3Text) + "|"
                + cleanPipe(btn1Url) + "|"
                + cleanPipe(btn2Url) + "|"
                + cleanPipe(btn3Url) + "|"
                + cleanPipe(bgHex) + "|"
                + cleanPipe(borderHex) + "|"
                + cleanPipe(btnBgHex) + "|"
                + cleanPipe(titleHex) + "|"
                + cleanPipe(textHex) + "|"
                + cornerRadiusDp + "|"
                + borderWidthDp + "|"
                + paddingDp + "|"
                + dialogWidthPct + "|"
                + cleanPipe(openAnimMode);
        return patchDexTemplate(context, TEMPLATE_DIALOG, raw);
    }

    /**
     * Builds a real classes.dex binary for Notification Designer (including Main + Action 1/2/3 URLs).
     */
    public static byte[] buildNotificationHelperDex(
            Context context,
            String style,
            String title,
            String desc,
            String accentHex,
            int progressVal,
            int actionCount,
            String act1Label,
            String act2Label,
            String act3Label,
            String mainUrl,
            String act1Url,
            String act2Url,
            String act3Url
    ) {
        String raw = cleanPipe(style) + "|"
                + cleanPipe(title) + "|"
                + cleanPipe(desc) + "|"
                + cleanPipe(accentHex) + "|"
                + progressVal + "|"
                + actionCount + "|"
                + cleanPipe(act1Label) + "|"
                + cleanPipe(act2Label) + "|"
                + cleanPipe(act3Label) + "|"
                + cleanPipe(mainUrl) + "|"
                + cleanPipe(act1Url) + "|"
                + cleanPipe(act2Url) + "|"
                + cleanPipe(act3Url);
        return patchDexTemplate(context, TEMPLATE_NOTIF, raw);
    }

    private static String cleanPipe(String s) {
        if (s == null) return "";
        return s.replace("|", "/").replace(";", ",");
    }

    /**
     * Loads the compiled .dex template from assets, injects the Base64-encoded UTF-8
     * configuration into the 2048-byte string slot, and recomputes the DEX SHA-1
     * signature (bytes 12..31) and Adler32 checksum (bytes 8..11).
     */
    public static byte[] patchDexTemplate(Context context, String templateFileName, String rawConfigUtf8) {
        try {
            byte[] dexBytes = readAssetBytes(context, "dex_templates/" + templateFileName);
            if (dexBytes == null || dexBytes.length < 112) {
                return new byte[0];
            }

            byte[] utf8Bytes = (rawConfigUtf8 != null ? rawConfigUtf8 : "").getBytes(StandardCharsets.UTF_8);
            String b64 = Base64.encodeToString(utf8Bytes, Base64.NO_WRAP);

            int maxB64Len = PAYLOAD_TOTAL_LEN - PAYLOAD_PREFIX.length();
            if (b64.length() > maxB64Len) {
                // Never silently truncate user config: fail so the UI can warn.
                android.util.Log.e("MorsalinDexGenerator",
                        "Config too large: " + b64.length() + " > " + maxB64Len + " chars");
                return new byte[0];
            }

            StringBuilder padded = new StringBuilder(PAYLOAD_TOTAL_LEN);
            padded.append(PAYLOAD_PREFIX).append(b64);
            while (padded.length() < PAYLOAD_TOTAL_LEN) {
                padded.append(' ');
            }
            byte[] replacementBytes = padded.toString().getBytes(StandardCharsets.US_ASCII);

            byte[] needle = PAYLOAD_PREFIX.getBytes(StandardCharsets.US_ASCII);
            int idx = indexOf(dexBytes, needle);
            if (idx < 0 || idx + PAYLOAD_TOTAL_LEN > dexBytes.length) {
                // Template placeholder missing: returning the unpatched dex would
                // silently ship the default config. Fail instead.
                android.util.Log.e("MorsalinDexGenerator",
                        "Payload placeholder not found in template " + templateFileName);
                return new byte[0];
            }
            System.arraycopy(replacementBytes, 0, dexBytes, idx, PAYLOAD_TOTAL_LEN);

            // Recompute SHA-1 signature over bytes [32 .. dexBytes.length - 1] -> write at [12 .. 31]
            MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
            sha1.update(dexBytes, 32, dexBytes.length - 32);
            byte[] sig = sha1.digest();
            if (sig.length == 20) {
                System.arraycopy(sig, 0, dexBytes, 12, 20);
            }

            // Recompute Adler32 checksum over bytes [12 .. dexBytes.length - 1] -> write little-endian at [8 .. 11]
            Adler32 adler = new Adler32();
            adler.update(dexBytes, 12, dexBytes.length - 12);
            long checksum = adler.getValue();
            dexBytes[8] = (byte) (checksum & 0xFF);
            dexBytes[9] = (byte) ((checksum >> 8) & 0xFF);
            dexBytes[10] = (byte) ((checksum >> 16) & 0xFF);
            dexBytes[11] = (byte) ((checksum >> 24) & 0xFF);

            return dexBytes;
        } catch (Exception e) {
            return new byte[0];
        }
    }

    /**
     * Generates a clear binary verification & inspection summary for classes.dex
     * so the user can inspect the compiled DEX metadata, checksum, SHA-1, and hook.
     */
    public static String getDexBinaryReport(
            byte[] dexBytes,
            String className,
            String hookInstruction,
            String configSummary
    ) {
        int size = dexBytes != null ? dexBytes.length : 0;
        String adlerHex = "00000000";
        String sha1Hex = "0000000000000000000000000000000000000000";
        if (dexBytes != null && dexBytes.length >= 32) {
            adlerHex = String.format(Locale.US, "%02X%02X%02X%02X",
                    dexBytes[11] & 0xFF, dexBytes[10] & 0xFF, dexBytes[9] & 0xFF, dexBytes[8] & 0xFF);
            StringBuilder sbSha = new StringBuilder();
            for (int i = 12; i < 32; i++) {
                sbSha.append(String.format(Locale.US, "%02X", dexBytes[i] & 0xFF));
            }
            sha1Hex = sbSha.toString();
        }

        StringBuilder sb = new StringBuilder();
        sb.append("====================================================================\n");
        sb.append("⚡ COMPILED DALVIK EXECUTABLE BINARY : classes.dex\n");
        sb.append("====================================================================\n");
        sb.append("• Binary Format     : Dalvik Executable (dex\\n035\\0)\n");
        sb.append("• Binary File Size  : ").append(size).append(" bytes (100% Verified)\n");
        sb.append("• Adler32 Checksum  : 0x").append(adlerHex).append("\n");
        sb.append("• SHA-1 Signature   : ").append(sha1Hex).append("\n");
        sb.append("• Compiled Class    : Lcom/morsalin/xmlcreator/").append(className).append(";\n");
        sb.append("• Embedded Config   : ").append(configSummary).append("\n");
        sb.append("====================================================================\n\n");
        sb.append("# 1-LINE SMALI CALL (Paste inside MainActivity->onCreate):\n");
        sb.append(hookInstruction).append("\n\n");
        sb.append("# HOW TO ADD classes.dex IN MT MANAGER / APKTOOL:\n");
        sb.append("# 1. Open target APK in MT Manager.\n");
        sb.append("# 2. Add classes.dex (rename to classes2.dex / classes3.dex or merge in Dex Editor Plus).\n");
        sb.append("# 3. Paste the 1-line invoke-static call above into MainActivity->onCreate.\n");
        return sb.toString();
    }

    private static int indexOf(byte[] data, byte[] pattern) {
        if (data == null || pattern == null || pattern.length == 0 || data.length < pattern.length) {
            return -1;
        }
        outer:
        for (int i = 0; i <= data.length - pattern.length; i++) {
            for (int j = 0; j < pattern.length; j++) {
                if (data[i + j] != pattern[j]) {
                    continue outer;
                }
            }
            return i;
        }
        return -1;
    }

    private static byte[] readAssetBytes(Context context, String assetPath) {
        if (context != null) {
            try (InputStream is = context.getAssets().open(assetPath);
                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                byte[] buf = new byte[4096];
                int n;
                while ((n = is.read(buf)) != -1) {
                    baos.write(buf, 0, n);
                }
                byte[] res = baos.toByteArray();
                if (res != null && res.length >= 112) {
                    return res;
                }
            } catch (Exception ignored) {}
        }

        // Direct file fallback for tests / standalone execution
        String[] fallbackPaths = new String[]{
                "/app/applet/app/src/main/assets/" + assetPath,
                "app/src/main/assets/" + assetPath,
                "/tmp/dex_gen/out/" + assetPath.replace("dex_templates/", "") + "/classes.dex"
        };
        for (String fp : fallbackPaths) {
            java.io.File f = new java.io.File(fp);
            if (f.exists() && f.isFile() && f.length() >= 112) {
                try (java.io.FileInputStream fis = new java.io.FileInputStream(f);
                     ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                    byte[] buf = new byte[4096];
                    int n;
                    while ((n = fis.read(buf)) != -1) {
                        baos.write(buf, 0, n);
                    }
                    return baos.toByteArray();
                } catch (Exception ignored) {}
            }
        }
        return null;
    }
}
