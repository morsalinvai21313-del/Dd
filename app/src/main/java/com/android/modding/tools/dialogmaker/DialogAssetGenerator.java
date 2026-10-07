package com.android.modding.tools.dialogmaker;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Generates Modder-Hub compliant, standalone asset files inside the assets/ directory.
 * Generates separate, dedicated, high-resolution PNG asset files for each option:
 * - assets/morsalin_avatar.png (for Profile / Avatar dialogs)
 * - assets/notice_alert_icon.png (for Notice Alert dialogs)
 * - assets/neon_dialog_icon.png (for Colorful Neon dialogs)
 * - assets/dialog_icon.png (for Simple Smali & Custom dialogs)
 * - assets/notice_badge.png / profile_badge.png (for Badges)
 * - assets/fonts/comic_neue.ttf (if custom typography selected)
 * - assets/dialog_config.json (parameter descriptor)
 */
public class DialogAssetGenerator {

    public static class AssetBundle {
        public final Map<String, byte[]> binaryAssets = new LinkedHashMap<>();
        public final Map<String, String> textAssets = new LinkedHashMap<>();
    }

    public static AssetBundle generateAssets(DialogConfig config, Context context) {
        AssetBundle bundle = new AssetBundle();
        if (config == null) return bundle;

        int primaryColor = parseColorSafe(config.borderHex, 0xFF00E5FF);
        int secondaryColor = parseColorSafe(config.bgHex, 0xFF0C2230);

        boolean isProfile = DialogConfig.TYPE_PROFILE.equalsIgnoreCase(config.dialogType)
                || (config.hasImage && "AVATAR".equalsIgnoreCase(config.imageKind));

        // 1. Primary Image / Avatar / Icon Asset - ONLY include if needed by this dialog!
        if (isProfile) {
            String assetName = "morsalin_avatar.png";
            byte[] avatarBytes;
            if (config.hasCustomAvatar && config.customAvatarBytes != null && config.customAvatarBytes.length > 0) {
                avatarBytes = config.customAvatarBytes;
            } else {
                avatarBytes = loadPresetAvatarOrGenerate(context, config.avatarPreset, primaryColor, secondaryColor);
            }
            if (avatarBytes != null && avatarBytes.length > 0) {
                byte[] styledAvatar = applyAvatarBorderAndStyle(context, avatarBytes, config);
                bundle.binaryAssets.put("assets/" + assetName, styledAvatar != null ? styledAvatar : avatarBytes);
            }
        } else if (config.hasImage) {
            String assetName = config.getPrimaryAssetFileName();
            String iconToRender = (config.iconName != null && !config.iconName.isEmpty()) ? config.iconName : "SHIELD";
            byte[] iconBytes = renderIconGraphic(iconToRender, primaryColor, secondaryColor, 200);
            bundle.binaryAssets.put("assets/" + assetName, iconBytes);
        }

        // 2. Dedicated Badge Graphic Asset (ONLY if Notice / Profile Badge is active!)
        if (config.hasNoticeBadge) {
            String badgeName = config.getBadgeAssetFileName();
            if (badgeName != null) {
                int badgeBg = parseColorSafe(config.noticeBadgeBgHex, 0xFFFF1744);
                String badgeTxt = (config.noticeBadgeText != null && !config.noticeBadgeText.isEmpty())
                        ? config.noticeBadgeText : "NOTICE";
                byte[] badgeBytes = renderBadgeGraphic(badgeTxt, badgeBg, 320, 64);
                bundle.binaryAssets.put("assets/" + badgeName, badgeBytes);
            }
        }

        // 3. Comic Neue font asset (ONLY if custom typography selected)
        if ("COMIC_NEUE".equalsIgnoreCase(config.titleFont) || "COMIC_NEUE".equalsIgnoreCase(config.messageFont)) {
            byte[] fontBytes = loadFontAsset(context, "fonts/comic_neue.ttf");
            if (fontBytes != null && fontBytes.length > 0) {
                bundle.binaryAssets.put("assets/fonts/comic_neue.ttf", fontBytes);
            }
        }

        // 4. Standalone JSON Config Descriptor for MT Manager / APK inspection
        bundle.textAssets.put("assets/dialog_config.json", config.toJson());

        return bundle;
    }

    private static byte[] renderIconGraphic(String iconName, int primaryColor, int secondaryColor, int size) {
        try {
            Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);

            // Outer rounded rect card background with gradient
            Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            bgPaint.setShader(new LinearGradient(0, 0, size, size, secondaryColor, 0xFF08141E, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(new RectF(4, 4, size - 4, size - 4), size * 0.22f, size * 0.22f, bgPaint);

            // Neon stroke border
            Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(size * 0.04f);
            borderPaint.setColor(primaryColor);
            canvas.drawRoundRect(new RectF(4, 4, size - 4, size - 4), size * 0.22f, size * 0.22f, borderPaint);

            // Draw crisp vector icon shape
            Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            iconPaint.setColor(primaryColor);
            iconPaint.setStyle(Paint.Style.FILL_AND_STROKE);

            String icon = (iconName != null) ? iconName.toUpperCase() : "SHIELD";

            if ("CODE".equals(icon)) {
                // Draw Code brackets < / >
                Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                textPaint.setColor(primaryColor);
                textPaint.setTextSize(size * 0.42f);
                textPaint.setFakeBoldText(true);
                textPaint.setTextAlign(Paint.Align.CENTER);
                float y = (size / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f);
                canvas.drawText("</>", size / 2f, y, textPaint);
            } else if ("SAVE".equals(icon)) {
                // Draw Floppy Disk / Save emblem
                float m = size * 0.28f;
                float w = size - m * 2;
                canvas.drawRoundRect(new RectF(m, m, size - m, size - m), 8, 8, iconPaint);
                Paint cut = new Paint(Paint.ANTI_ALIAS_FLAG);
                cut.setColor(secondaryColor);
                canvas.drawRect(m + w * 0.2f, m, size - m - w * 0.2f, m + w * 0.35f, cut);
            } else if ("STAR".equals(icon)) {
                // Draw 5-point Star
                drawStar(canvas, size / 2f, size / 2f, size * 0.32f, size * 0.16f, iconPaint);
            } else if ("HEART".equals(icon)) {
                // Draw Heart
                drawHeart(canvas, size / 2f, size / 2f, size * 0.3f, iconPaint);
            } else if ("WARNING".equals(icon) || "ALERT".equals(icon)) {
                drawWarningTriangle(canvas, size / 2f, size / 2f, size * 0.34f, iconPaint, secondaryColor);
            } else if ("BELL".equals(icon)) {
                drawBell(canvas, size / 2f, size / 2f, size * 0.32f, iconPaint);
            } else if ("CHECK".equals(icon)) {
                drawCheck(canvas, size / 2f, size / 2f, size * 0.32f, iconPaint);
            } else if ("TROPHY".equals(icon)) {
                drawTrophy(canvas, size / 2f, size / 2f, size * 0.32f, iconPaint);
            } else if ("INFO".equals(icon)) {
                drawInfo(canvas, size / 2f, size / 2f, size * 0.32f, iconPaint);
            } else if ("USER".equals(icon) || "PROFILE".equals(icon)) {
                drawUser(canvas, size / 2f, size / 2f, size * 0.32f, iconPaint);
            } else if ("REFRESH".equals(icon)) {
                drawRefresh(canvas, size / 2f, size / 2f, size * 0.3f, iconPaint);
            } else {
                // Default: Shield
                drawShield(canvas, size / 2f, size / 2f, size * 0.34f, iconPaint);
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);
            return baos.toByteArray();
        } catch (Throwable t) {
            return getFallbackPngBytes();
        }
    }

    private static void drawShield(Canvas canvas, float cx, float cy, float r, Paint paint) {
        Path p = new Path();
        p.moveTo(cx, cy - r);
        p.lineTo(cx + r, cy - r * 0.4f);
        p.cubicTo(cx + r, cy + r * 0.4f, cx + r * 0.5f, cy + r, cx, cy + r * 1.05f);
        p.cubicTo(cx - r * 0.5f, cy + r, cx - r, cy + r * 0.4f, cx - r, cy - r * 0.4f);
        p.close();
        canvas.drawPath(p, paint);
    }

    private static void drawStar(Canvas canvas, float cx, float cy, float outerR, float innerR, Paint paint) {
        Path p = new Path();
        double step = Math.PI / 5;
        for (int i = 0; i < 10; i++) {
            double r = (i % 2 == 0) ? outerR : innerR;
            double angle = i * step - Math.PI / 2;
            float x = (float) (cx + r * Math.cos(angle));
            float y = (float) (cy + r * Math.sin(angle));
            if (i == 0) p.moveTo(x, y);
            else p.lineTo(x, y);
        }
        p.close();
        canvas.drawPath(p, paint);
    }

    private static void drawHeart(Canvas canvas, float cx, float cy, float r, Paint paint) {
        Path p = new Path();
        p.moveTo(cx, cy - r * 0.3f);
        p.cubicTo(cx, cy - r, cx - r, cy - r, cx - r, cy - r * 0.1f);
        p.cubicTo(cx - r, cy + r * 0.5f, cx, cy + r * 0.9f, cx, cy + r);
        p.cubicTo(cx, cy + r * 0.9f, cx + r, cy + r * 0.5f, cx + r, cy - r * 0.1f);
        p.cubicTo(cx + r, cy - r, cx, cy - r, cx, cy - r * 0.3f);
        p.close();
        canvas.drawPath(p, paint);
    }

    private static void drawWarningTriangle(Canvas canvas, float cx, float cy, float r, Paint paint, int bg) {
        Path p = new Path();
        p.moveTo(cx, cy - r);
        p.lineTo(cx + r, cy + r * 0.9f);
        p.lineTo(cx - r, cy + r * 0.9f);
        p.close();
        canvas.drawPath(p, paint);

        Paint mark = new Paint(Paint.ANTI_ALIAS_FLAG);
        mark.setColor(bg);
        mark.setStrokeWidth(r * 0.22f);
        mark.setStrokeCap(Paint.Cap.ROUND);
        canvas.drawLine(cx, cy - r * 0.35f, cx, cy + r * 0.25f, mark);
        canvas.drawCircle(cx, cy + r * 0.62f, r * 0.12f, mark);
    }

    private static void drawBell(Canvas canvas, float cx, float cy, float r, Paint paint) {
        Path p = new Path();
        p.moveTo(cx, cy - r * 0.8f);
        p.cubicTo(cx + r * 0.5f, cy - r * 0.8f, cx + r * 0.7f, cy, cx + r * 0.8f, cy + r * 0.5f);
        p.lineTo(cx - r * 0.8f, cy + r * 0.5f);
        p.cubicTo(cx - r * 0.7f, cy, cx - r * 0.5f, cy - r * 0.8f, cx, cy - r * 0.8f);
        p.close();
        canvas.drawPath(p, paint);
        canvas.drawCircle(cx, cy + r * 0.7f, r * 0.2f, paint);
        canvas.drawCircle(cx, cy - r * 0.9f, r * 0.12f, paint);
    }

    private static void drawCheck(Canvas canvas, float cx, float cy, float r, Paint paint) {
        Paint line = new Paint(paint);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(r * 0.3f);
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setStrokeJoin(Paint.Join.ROUND);
        Path p = new Path();
        p.moveTo(cx - r * 0.7f, cy);
        p.lineTo(cx - r * 0.15f, cy + r * 0.55f);
        p.lineTo(cx + r * 0.8f, cy - r * 0.6f);
        canvas.drawPath(p, line);
    }

    private static void drawTrophy(Canvas canvas, float cx, float cy, float r, Paint paint) {
        Path p = new Path();
        p.moveTo(cx - r * 0.6f, cy - r * 0.8f);
        p.lineTo(cx + r * 0.6f, cy - r * 0.8f);
        p.cubicTo(cx + r * 0.6f, cy + r * 0.1f, cx + r * 0.2f, cy + r * 0.4f, cx, cy + r * 0.4f);
        p.cubicTo(cx - r * 0.2f, cy + r * 0.4f, cx - r * 0.6f, cy + r * 0.1f, cx - r * 0.6f, cy - r * 0.8f);
        p.close();
        canvas.drawPath(p, paint);
        canvas.drawRect(cx - r * 0.15f, cy + r * 0.4f, cx + r * 0.15f, cy + r * 0.7f, paint);
        canvas.drawRect(cx - r * 0.5f, cy + r * 0.7f, cx + r * 0.5f, cy + r * 0.9f, paint);
    }

    private static void drawInfo(Canvas canvas, float cx, float cy, float r, Paint paint) {
        Paint ring = new Paint(paint);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(r * 0.22f);
        canvas.drawCircle(cx, cy, r * 0.8f, ring);
        canvas.drawCircle(cx, cy - r * 0.35f, r * 0.14f, paint);
        canvas.drawRect(cx - r * 0.1f, cy - r * 0.1f, cx + r * 0.1f, cy + r * 0.45f, paint);
    }

    private static void drawUser(Canvas canvas, float cx, float cy, float r, Paint paint) {
        canvas.drawCircle(cx, cy - r * 0.35f, r * 0.38f, paint);
        RectF oval = new RectF(cx - r * 0.8f, cy + r * 0.1f, cx + r * 0.8f, cy + r * 1.1f);
        canvas.drawArc(oval, 180, 180, true, paint);
    }

    private static void drawRefresh(Canvas canvas, float cx, float cy, float r, Paint paint) {
        Paint ring = new Paint(paint);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(r * 0.25f);
        ring.setStrokeCap(Paint.Cap.ROUND);
        RectF oval = new RectF(cx - r * 0.75f, cy - r * 0.75f, cx + r * 0.75f, cy + r * 0.75f);
        canvas.drawArc(oval, 45, 270, false, ring);

        Path arrow = new Path();
        arrow.moveTo(cx + r * 0.75f, cy - r * 0.2f);
        arrow.lineTo(cx + r * 0.75f, cy + r * 0.3f);
        arrow.lineTo(cx + r * 0.25f, cy);
        arrow.close();
        canvas.drawPath(arrow, paint);
    }

    private static byte[] renderBadgeGraphic(String text, int bgColor, int width, int height) {
        try {
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);

            Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            bgPaint.setColor(bgColor);
            canvas.drawRoundRect(new RectF(2, 2, width - 2, height - 2), height / 2f, height / 2f, bgPaint);

            Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            textPaint.setColor(Color.WHITE);
            textPaint.setTextSize(height * 0.46f);
            textPaint.setFakeBoldText(true);
            textPaint.setTextAlign(Paint.Align.CENTER);

            float y = (height / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f);
            String safeText = (text != null && !text.trim().isEmpty()) ? text.trim() : "NOTICE";
            canvas.drawText(safeText, width / 2f, y, textPaint);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);
            return baos.toByteArray();
        } catch (Throwable t) {
            return getFallbackPngBytes();
        }
    }

    private static byte[] loadPresetAvatarOrGenerate(Context context, String preset, int primary, int secondary) {
        if (context != null) {
            int resId = 0;
            if ("Morsalin Neon".equalsIgnoreCase(preset)) {
                resId = com.android.modding.tools.R.drawable.avatar_morsalin_neon_1790834232712;
            } else if ("Sanny DJ".equalsIgnoreCase(preset)) {
                resId = com.android.modding.tools.R.drawable.avatar_sanny_dj_1790834248190;
            } else if ("Sanny Modder".equalsIgnoreCase(preset)) {
                resId = com.android.modding.tools.R.drawable.avatar_sanny_modder_1790834263619;
            } else {
                resId = com.android.modding.tools.R.drawable.avatar_morsalin_cyber_1790834216696;
            }

            try (InputStream is = context.getResources().openRawResource(resId);
                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = is.read(buf)) != -1) {
                    baos.write(buf, 0, n);
                }
                byte[] data = baos.toByteArray();
                if (data.length > 100) return data;
            } catch (Throwable ignored) {}
        }
        return renderIconGraphic("SHIELD", primary, secondary, 160);
    }

    private static byte[] loadFontAsset(Context context, String assetPath) {
        if (context == null) return null;
        try (InputStream is = context.getAssets().open(assetPath);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            return baos.toByteArray();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static byte[] getFallbackPngBytes() {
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

    private static byte[] applyAvatarBorderAndStyle(Context context, byte[] rawBytes, DialogConfig config) {
        try {
            if (rawBytes == null || rawBytes.length == 0) return rawBytes;
            Bitmap src = android.graphics.BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.length);
            if (src == null) return rawBytes;

            int sizePx = Math.max(120, Math.min(360, config.avatarSizeDp * 3));
            Bitmap output = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(output);

            int strokePx = Math.max(0, config.avatarBorderWidthDp * 3);
            int strokeColor = parseColorSafe(config.avatarBorderHex, 0xFF00E5FF);

            float halfStroke = strokePx / 2f;
            RectF innerRect = new RectF(strokePx, strokePx, sizePx - strokePx, sizePx - strokePx);
            RectF borderRect = new RectF(halfStroke, halfStroke, sizePx - halfStroke, sizePx - halfStroke);

            Bitmap scaledSrc = Bitmap.createScaledBitmap(src, (int) Math.max(1, innerRect.width()), (int) Math.max(1, innerRect.height()), true);
            android.graphics.BitmapShader shader = new android.graphics.BitmapShader(scaledSrc, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            android.graphics.Matrix matrix = new android.graphics.Matrix();
            matrix.setTranslate(innerRect.left, innerRect.top);
            shader.setLocalMatrix(matrix);

            Paint imgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            imgPaint.setShader(shader);

            boolean isCircle = "CIRCLE".equalsIgnoreCase(config.avatarShape);
            boolean isRounded = "ROUNDED".equalsIgnoreCase(config.avatarShape);
            float cornerRadius = isCircle ? sizePx / 2f : (isRounded ? sizePx * 0.22f : 0f);

            if (isCircle) {
                canvas.drawCircle(sizePx / 2f, sizePx / 2f, (sizePx - strokePx * 2) / 2f, imgPaint);
            } else if (isRounded) {
                canvas.drawRoundRect(innerRect, cornerRadius, cornerRadius, imgPaint);
            } else {
                canvas.drawRect(innerRect, imgPaint);
            }

            if (strokePx > 0) {
                Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                borderPaint.setStyle(Paint.Style.STROKE);
                borderPaint.setStrokeWidth(strokePx);
                borderPaint.setColor(strokeColor);

                if ("DOTTED".equalsIgnoreCase(config.avatarBorderStyle)) {
                    borderPaint.setStrokeCap(Paint.Cap.ROUND);
                    borderPaint.setPathEffect(new android.graphics.DashPathEffect(new float[]{strokePx * 0.4f, strokePx * 2.2f}, 0));
                } else if ("DASHED".equalsIgnoreCase(config.avatarBorderStyle)) {
                    borderPaint.setPathEffect(new android.graphics.DashPathEffect(new float[]{strokePx * 3.2f, strokePx * 2.0f}, 0));
                } else if ("GLOW".equalsIgnoreCase(config.avatarBorderStyle)) {
                    borderPaint.setShadowLayer(strokePx * 2.5f, 0, 0, strokeColor);
                }

                if (isCircle) {
                    canvas.drawCircle(sizePx / 2f, sizePx / 2f, (sizePx - strokePx) / 2f, borderPaint);
                } else if (isRounded) {
                    canvas.drawRoundRect(borderRect, cornerRadius, cornerRadius, borderPaint);
                } else {
                    canvas.drawRect(borderRect, borderPaint);
                }
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            output.compress(Bitmap.CompressFormat.PNG, 100, baos);
            return baos.toByteArray();
        } catch (Throwable t) {
            return rawBytes;
        }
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
