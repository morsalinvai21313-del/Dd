package com.android.modding.tools.dialogmaker;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Generates all required assets inside the assets/ directory for Dialog packages.
 * Produces:
 * - assets/Abc (Binary configuration & payload)
 * - assets/Modder_Hub_Icon (Valid PNG icon asset)
 * - assets/Modder_Hub_Title (Valid PNG title graphic asset)
 * - assets/dialog_config.json (JSON parameter descriptor)
 * - Dialog-type specific assets (e.g. profile_badge.dat, notice_badge.dat, neon_palette.dat)
 */
public class DialogAssetGenerator {

    public static class AssetBundle {
        public final Map<String, byte[]> binaryAssets = new LinkedHashMap<>();
        public final Map<String, String> textAssets = new LinkedHashMap<>();
    }

    public static AssetBundle generateAssets(DialogConfig config, Context context) {
        AssetBundle bundle = new AssetBundle();

        // 1. assets/morsalin_dialog_data.dat (App-branded dialog payload)
        byte[] payloadData = generateDialogPayload(config);
        bundle.binaryAssets.put("assets/morsalin_dialog_data.dat", payloadData);

        // 2. assets/morsalin_dialog_icon.png (App-branded PNG image bytes)
        int primaryColor = parseColorSafe(config.borderHex, Color.CYAN);
        int secondaryColor = parseColorSafe(config.bgHex, Color.DKGRAY);
        byte[] iconPng = createPngGraphic(128, 128, "M", primaryColor, secondaryColor, true);
        bundle.binaryAssets.put("assets/morsalin_dialog_icon.png", iconPng);

        // 3. assets/morsalin_dialog_title.png (App-branded title graphic banner)
        byte[] titlePng = createPngGraphic(320, 80, config.titleText, primaryColor, secondaryColor, false);
        bundle.binaryAssets.put("assets/morsalin_dialog_title.png", titlePng);

        // 4. assets/morsalin_dialog_config.json (Human-readable config)
        bundle.textAssets.put("assets/morsalin_dialog_config.json", config.toJson());

        // 5. Option-specific assets named by Morsalin app convention
        if (DialogConfig.TYPE_PROFILE.equals(config.dialogType)) {
            bundle.binaryAssets.put("assets/morsalin_profile_avatar.png", iconPng);
            bundle.textAssets.put("assets/morsalin_profile_badge.dat",
                    "STATUS:VERIFIED\nNAME:" + config.titleText + "\nBIO:" + config.subtitleText + "\nSHAPE:" + config.avatarShape);
        } else if (DialogConfig.TYPE_NOTICE.equals(config.dialogType)) {
            bundle.textAssets.put("assets/morsalin_notice_badge.dat",
                    "PRIORITY:HIGH\nBADGE:" + config.noticeBadgeText + "\nBG:" + config.noticeBadgeBgHex);
            bundle.textAssets.put("assets/morsalin_priority_alert.cfg", "ALERT_LEVEL=WARNING\nAUDIO_CHIME=FALSE\nCAN_CANCEL=" + config.cancelable);
        } else if (DialogConfig.TYPE_COLORFUL.equals(config.dialogType)) {
            bundle.textAssets.put("assets/morsalin_neon_palette.dat",
                    "PRIMARY:" + config.borderHex + "\nBG:" + config.bgHex + "\nBTN:" + config.btnBgHex + "\nGLOW:TRUE\nANIM:" + config.openAnimMode);
        } else {
            bundle.textAssets.put("assets/morsalin_dialog_manifest.cfg",
                    "ENGINE=MorsalinCustomDialog\nVERSION=2.5\nTYPE=" + config.dialogType + "\nBUTTONS=" + config.buttonCount);
        }

        return bundle;
    }

    private static byte[] generateDialogPayload(DialogConfig config) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            // Magic Header: "MORSALIN\1\0"
            baos.write(new byte[]{'M', 'O', 'R', 'S', 'A', 'L', 'I', 'N', 0x01, 0x00});

            // Encoded metadata block
            String meta = "NAME=" + config.dialogName + ";"
                    + "TITLE=" + config.titleText + ";"
                    + "MSG=" + config.messageText + ";"
                    + "BG=" + config.bgHex + ";"
                    + "BORDER=" + config.borderHex + ";"
                    + "BTNS=" + config.buttonCount + ";"
                    + "BTN1=" + config.btn1Text + ";"
                    + "ACT1=" + config.btn1Action + ";"
                    + "URL1=" + config.btn1Url + ";"
                    + "BTN3=" + config.btn3Text + ";"
                    + "ACT3=" + config.btn3Action + ";"
                    + "URL3=" + config.btn3Url + ";"
                    + "ANIM=" + config.openAnimMode;

            baos.write(meta.getBytes(StandardCharsets.UTF_8));
            return baos.toByteArray();
        } catch (Exception e) {
            return new byte[]{'A', 'B', 'C', 0x01, 0x00};
        }
    }

    private static byte[] createPngGraphic(int width, int height, String text, int primaryColor, int secondaryColor, boolean isSquare) {
        try {
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);

            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

            // Draw Background rounded rectangle with gradient
            LinearGradient gradient = new LinearGradient(0, 0, width, height,
                    secondaryColor, primaryColor, Shader.TileMode.CLAMP);
            paint.setShader(gradient);
            float radius = isSquare ? 20f : 12f;
            canvas.drawRoundRect(new RectF(2, 2, width - 2, height - 2), radius, radius, paint);

            // Draw Outer Neon Stroke
            paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(3f);
            paint.setColor(primaryColor);
            canvas.drawRoundRect(new RectF(4, 4, width - 4, height - 4), radius, radius, paint);

            // Draw Text / Emblem
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.WHITE);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setFakeBoldText(true);

            String safeText = text != null && !text.trim().isEmpty() ? text.trim() : "M";
            if (isSquare) {
                paint.setTextSize(height * 0.45f);
                float y = (height / 2f) - ((paint.descent() + paint.ascent()) / 2f);
                canvas.drawText(safeText.substring(0, Math.min(2, safeText.length())), width / 2f, y, paint);
            } else {
                paint.setTextSize(height * 0.28f);
                float y = (height / 2f) - ((paint.descent() + paint.ascent()) / 2f);
                if (safeText.length() > 20) {
                    safeText = safeText.substring(0, 18) + "...";
                }
                canvas.drawText(safeText, width / 2f, y, paint);
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);
            return baos.toByteArray();
        } catch (Throwable t) {
            return getFallbackPngBytes();
        }
    }

    private static byte[] getFallbackPngBytes() {
        // Standard 1x1 valid transparent PNG
        return new byte[]{
                (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
                0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52,
                0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x01,
                0x08, 0x06, 0x00, 0x00, 0x00, 0x1F, 0x15, (byte) 0xC4, (byte) 0x89,
                0x00, 0x00, 0x00, 0x0A, 0x49, 0x44, 0x41, 0x54,
                0x78, (byte) 0x9C, 0x63, 0x00, 0x01, 0x00, 0x00, 0x05,
                0x00, 0x01, 0x0D, 0x0A, 0x2D, (byte) 0xB4, 0x00, 0x00,
                0x00, 0x00, 0x49, 0x45, 0x4E, 0x44, (byte) 0xAE, 0x42, 0x60, (byte) 0x82
        };
    }

    private static int parseColorSafe(String hex, int def) {
        if (hex == null || hex.trim().isEmpty()) return def;
        try {
            return Color.parseColor(hex.trim());
        } catch (Exception e) {
            return def;
        }
    }
}
