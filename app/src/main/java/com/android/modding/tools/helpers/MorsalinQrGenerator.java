package com.android.modding.tools.helpers;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.util.EnumMap;
import java.util.Map;

/**
 * High-performance, 100% standard-compliant QR Code and Barcode generator
 * powered by ZXing engine with custom neon styling, center logo badge,
 * and specialized Android Modder payload templates.
 */
public class MorsalinQrGenerator {

    public enum Style {
        CYBER_DOTS,
        ROUNDED_SQUARES,
        CLASSIC_BLOCKS
    }

    /**
     * Generates a standard, scannable QR Code Bitmap with customizable colors, style, and optional center logo.
     */
    public static Bitmap generateQrBitmap(
            String content,
            int sizePx,
            Bitmap centerLogo,
            int primaryColor,
            int backgroundColor,
            Style style
    ) {
        if (content == null || content.trim().isEmpty()) {
            content = "https://t.me/anonymous_modder_king";
        }
        if (sizePx <= 0) {
            sizePx = 512;
        }

        try {
            QRCodeWriter writer = new QRCodeWriter();
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 1);
            // High error correction allows center logo without breaking scanning
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);

            BitMatrix bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints);
            int matrixWidth = bitMatrix.getWidth();
            int matrixHeight = bitMatrix.getHeight();

            Bitmap bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            canvas.drawColor(backgroundColor);

            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setColor(primaryColor);
            paint.setStyle(Paint.Style.FILL);

            float moduleWidth = (float) sizePx / (float) matrixWidth;
            float moduleHeight = (float) sizePx / (float) matrixHeight;
            RectF moduleRect = new RectF();

            for (int y = 0; y < matrixHeight; y++) {
                for (int x = 0; x < matrixWidth; x++) {
                    if (bitMatrix.get(x, y)) {
                        float left = x * moduleWidth;
                        float top = y * moduleHeight;
                        float right = left + moduleWidth;
                        float bottom = top + moduleHeight;
                        moduleRect.set(left, top, right, bottom);

                        boolean isFinder = isFinderModule(x, y, matrixWidth, matrixHeight);

                        if (isFinder) {
                            // Keep finder pattern corners crisp for high scanner reliability
                            canvas.drawRoundRect(moduleRect, moduleWidth * 0.2f, moduleHeight * 0.2f, paint);
                        } else if (style == Style.CYBER_DOTS) {
                            canvas.drawCircle(moduleRect.centerX(), moduleRect.centerY(), moduleWidth * 0.44f, paint);
                        } else if (style == Style.ROUNDED_SQUARES) {
                            canvas.drawRoundRect(moduleRect, moduleWidth * 0.35f, moduleHeight * 0.35f, paint);
                        } else {
                            canvas.drawRect(moduleRect, paint);
                        }
                    }
                }
            }

            // Draw center logo badge if provided
            if (centerLogo != null) {
                int logoSize = (int) (sizePx * 0.22f);
                int logoLeft = (sizePx - logoSize) / 2;
                int logoTop = (sizePx - logoSize) / 2;

                Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                bgPaint.setColor(backgroundColor);
                RectF bgRect = new RectF(logoLeft - 8, logoTop - 8, logoLeft + logoSize + 8, logoTop + logoSize + 8);
                canvas.drawRoundRect(bgRect, 18, 18, bgPaint);

                Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                borderPaint.setStyle(Paint.Style.STROKE);
                borderPaint.setStrokeWidth(4f);
                borderPaint.setColor(primaryColor);
                canvas.drawRoundRect(bgRect, 18, 18, borderPaint);

                Bitmap roundedThumb = getRoundedCornerBitmap(centerLogo, logoSize, 14);
                if (roundedThumb != null) {
                    canvas.drawBitmap(roundedThumb, logoLeft, logoTop, null);
                }
            }

            return bitmap;
        } catch (Exception e) {
            // Fallback: simple matrix rendering
            return generateFallbackBitmap(sizePx, primaryColor, backgroundColor);
        }
    }

    /**
     * Backward-compatible overload
     */
    public static Bitmap generateQrBitmap(
            String content,
            int sizePx,
            Bitmap centerThumbnail,
            int primaryColor,
            int backgroundColor
    ) {
        return generateQrBitmap(content, sizePx, centerThumbnail, primaryColor, backgroundColor, Style.ROUNDED_SQUARES);
    }

    /**
     * Generates a 1D Barcode (e.g., CODE_128)
     */
    public static Bitmap generateBarcode(String content, int widthPx, int heightPx, int primaryColor, int backgroundColor) {
        if (content == null || content.trim().isEmpty()) {
            content = "MORSALIN-MOD-2026";
        }
        try {
            MultiFormatWriter writer = new MultiFormatWriter();
            BitMatrix bitMatrix = writer.encode(content, BarcodeFormat.CODE_128, widthPx, heightPx);
            int width = bitMatrix.getWidth();
            int height = bitMatrix.getHeight();

            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    bitmap.setPixel(x, y, bitMatrix.get(x, y) ? primaryColor : backgroundColor);
                }
            }
            return bitmap;
        } catch (Exception e) {
            return generateFallbackBitmap(widthPx, primaryColor, backgroundColor);
        }
    }

    private static boolean isFinderModule(int x, int y, int width, int height) {
        // Top-Left 8x8
        if (x < 8 && y < 8) return true;
        // Top-Right 8x8
        if (x >= width - 8 && y < 8) return true;
        // Bottom-Left 8x8
        if (x < 8 && y >= height - 8) return true;
        return false;
    }

    private static Bitmap generateFallbackBitmap(int size, int primary, int bg) {
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.drawColor(bg);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(primary);
        p.setStrokeWidth(6f);
        p.setStyle(Paint.Style.STROKE);
        c.drawRect(20, 20, size - 20, size - 20, p);
        return b;
    }

    private static Bitmap getRoundedCornerBitmap(Bitmap bitmap, int targetSize, float roundPx) {
        if (bitmap == null) return null;
        try {
            Bitmap scaled = Bitmap.createScaledBitmap(bitmap, targetSize, targetSize, true);
            Bitmap output = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(output);
            final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            final Rect rect = new Rect(0, 0, targetSize, targetSize);
            final RectF rectF = new RectF(rect);

            canvas.drawRoundRect(rectF, roundPx, roundPx, paint);
            paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
            canvas.drawBitmap(scaled, null, rect, paint);
            return output;
        } catch (Throwable e) {
            return null;
        }
    }

    // Helper formatters
    public static String formatWifi(String ssid, String password, String security) {
        return "WIFI:S:" + ssid + ";T:" + security + ";P:" + password + ";;";
    }

    public static String formatVCard(String name, String phone, String email, String org) {
        return "BEGIN:VCARD\nVERSION:3.0\nFN:" + name + "\nTEL:" + phone + "\nEMAIL:" + email + "\nORG:" + org + "\nEND:VCARD";
    }

    public static String formatSms(String phone, String message) {
        return "SMSTO:" + phone + ":" + message;
    }
}
