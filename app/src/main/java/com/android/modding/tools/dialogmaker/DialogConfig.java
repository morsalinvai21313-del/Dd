package com.android.modding.tools.dialogmaker;

import org.json.JSONObject;

import java.io.Serializable;

/**
 * Universal Dialog Configuration Model.
 * Supports Simple Smali, Colorful, Profile, Notice, and Custom Mix & Match Dialogs.
 */
public class DialogConfig implements Serializable {

    public static final String TYPE_SIMPLE_SMALI = "Simple Smali Dialog";
    public static final String TYPE_COLORFUL = "Colorful Dialog";
    public static final String TYPE_PROFILE = "Profile Dialog";
    public static final String TYPE_NOTICE = "Notice Dialog";
    public static final String TYPE_CUSTOM = "Custom Dialog";

    public static final String ACTION_DISMISS = "Dismiss Dialog";
    public static final String ACTION_OPEN_URL = "Open Web URL";
    public static final String ACTION_SHOW_TOAST = "Show Toast";
    public static final String ACTION_COPY_TEXT = "Copy Text";

    // Dialog Meta
    public String dialogType = TYPE_CUSTOM;
    public String dialogName = "Custom_Dialog";

    // Shell properties
    public int widthPct = 90; // 70..100%
    public int paddingDp = 18;
    public int elevationDp = 12;
    public int cornerRadiusDp = 18;
    public int borderWidthDp = 2;
    public String bgHex = "#0C2230";
    public String borderHex = "#00E5FF";
    public String btnBgHex = "#122C3D";
    public boolean cancelable = true;
    public String openAnimMode = "Zoom"; // Zoom, Scale, Fade, Slide, Bounce
    public String closeAnimMode = "Fade";

    // Title
    public boolean titleVisible = true;
    public String titleText = "Dialog Title";
    public String titleColorHex = "#00E5FF";
    public int titleSizeSp = 18;
    public boolean titleBold = true;

    // Subtitle / Bio / Badge
    public boolean subtitleVisible = true;
    public String subtitleText = "Version 2.5 Pro";
    public String subtitleColorHex = "#00FF88";
    public int subtitleSizeSp = 13;

    // Message
    public boolean messageVisible = true;
    public String messageText = "This is a customizable Android Dialog built with real DEX and XML.";
    public String messageColorHex = "#FFFFFF";
    public int messageSizeSp = 14;

    // Image / Avatar / Icon
    public boolean hasImage = false;
    public String imageKind = "NONE"; // NONE, ICON, AVATAR, BANNER
    public int iconResIndex = 0; // index in icon options
    public String avatarPreset = "Morsalin Cyber"; // Morsalin Cyber, Morsalin Neon, Sanny DJ, Sanny Modder, Custom
    public String avatarShape = "CIRCLE"; // CIRCLE, ROUNDED, SQUARE
    public String avatarBorderHex = "#00E5FF";
    public int avatarBorderWidthDp = 2;
    public String customImageUri = "";

    // Notice Badge
    public boolean hasNoticeBadge = false;
    public String noticeBadgeText = "IMPORTANT NOTICE";
    public String noticeBadgeBgHex = "#FF1744";
    public String noticeBadgeTextHex = "#FFFFFF";

    // Buttons (1..3)
    public int buttonCount = 2;

    public String btn1Text = "Cancel";
    public String btn1ColorHex = "#FFFFFF";
    public String btn1BgHex = "#122C3D";
    public String btn1Action = ACTION_DISMISS;
    public String btn1Url = "";

    public String btn2Text = "Details";
    public String btn2ColorHex = "#FFFFFF";
    public String btn2BgHex = "#122C3D";
    public String btn2Action = ACTION_OPEN_URL;
    public String btn2Url = "https://t.me/anonymous_modder_king";

    public String btn3Text = "Confirm";
    public String btn3ColorHex = "#00E5FF";
    public String btn3BgHex = "#0C2230";
    public String btn3Action = ACTION_DISMISS;
    public String btn3Url = "";

    public DialogConfig() {
    }

    public static DialogConfig createSimpleSmaliDefault() {
        DialogConfig c = new DialogConfig();
        c.dialogType = TYPE_SIMPLE_SMALI;
        c.dialogName = "Simple_Smali_Dialog";
        c.bgHex = "#0F1A24";
        c.borderHex = "#00E5FF";
        c.btnBgHex = "#162736";
        c.cornerRadiusDp = 14;
        c.borderWidthDp = 2;
        c.paddingDp = 16;
        c.widthPct = 88;
        c.titleVisible = true;
        c.titleText = "Notice";
        c.titleColorHex = "#00E5FF";
        c.subtitleVisible = false;
        c.subtitleText = "";
        c.messageVisible = true;
        c.messageText = "Operation finished successfully. Press OK to proceed.";
        c.messageColorHex = "#E2E8F0";
        c.hasImage = false;
        c.hasNoticeBadge = false;
        c.buttonCount = 2;
        c.btn1Text = "Cancel";
        c.btn1Action = ACTION_DISMISS;
        c.btn1Url = "";
        c.btn2Text = "OK";
        c.btn2Action = ACTION_DISMISS;
        c.btn2Url = "";
        c.btn3Text = "OK";
        c.btn3Action = ACTION_DISMISS;
        c.btn3Url = "";
        return c;
    }

    public static DialogConfig createColorfulDefault() {
        DialogConfig c = new DialogConfig();
        c.dialogType = TYPE_COLORFUL;
        c.dialogName = "Colorful_Neon_Dialog";
        c.bgHex = "#120B24";
        c.borderHex = "#FF007F";
        c.btnBgHex = "#26134B";
        c.cornerRadiusDp = 22;
        c.borderWidthDp = 3;
        c.paddingDp = 20;
        c.elevationDp = 16;
        c.widthPct = 90;
        c.titleVisible = true;
        c.titleText = "Neon Cyber Alert";
        c.titleColorHex = "#00F0FF";
        c.subtitleVisible = true;
        c.subtitleText = "⚡ Ultra Glowing Interface";
        c.subtitleColorHex = "#FF007F";
        c.messageVisible = true;
        c.messageText = "High-voltage gradient styling with dynamic glow borders and fluid animations.";
        c.messageColorHex = "#F1F5F9";
        c.hasImage = true;
        c.imageKind = "ICON";
        c.iconResIndex = 1; // CODE / SHIELD
        c.buttonCount = 2;
        c.btn1Text = "Dismiss";
        c.btn1Action = ACTION_DISMISS;
        c.btn1ColorHex = "#94A3B8";
        c.btn1BgHex = "#1E1435";
        c.btn3Text = "Explore Neon";
        c.btn3Action = ACTION_OPEN_URL;
        c.btn3Url = "https://t.me/anonymous_modder_king";
        c.btn3ColorHex = "#00F0FF";
        c.btn3BgHex = "#2A0845";
        return c;
    }

    public static DialogConfig createProfileDefault() {
        DialogConfig c = new DialogConfig();
        c.dialogType = TYPE_PROFILE;
        c.dialogName = "Profile_Card_Dialog";
        c.bgHex = "#0A1926";
        c.borderHex = "#00FFB2";
        c.btnBgHex = "#112638";
        c.cornerRadiusDp = 20;
        c.borderWidthDp = 2;
        c.paddingDp = 20;
        c.widthPct = 90;
        c.hasImage = true;
        c.imageKind = "AVATAR";
        c.avatarPreset = "Morsalin Cyber";
        c.avatarShape = "CIRCLE";
        c.avatarBorderHex = "#00FFB2";
        c.avatarBorderWidthDp = 3;
        c.hasNoticeBadge = true;
        c.noticeBadgeText = "👑 VIP MODDER";
        c.noticeBadgeBgHex = "#00FFB2";
        c.noticeBadgeTextHex = "#0A1926";
        c.titleVisible = true;
        c.titleText = "Anonymous Modder";
        c.titleColorHex = "#FFFFFF";
        c.subtitleVisible = true;
        c.subtitleText = "Android Security & Reverse Engineer";
        c.subtitleColorHex = "#00FFB2";
        c.messageVisible = true;
        c.messageText = "Follow official Telegram and Facebook channels for the latest APK modding tools and XML creators.";
        c.messageColorHex = "#CBD5E1";
        c.buttonCount = 3;
        c.btn1Text = "Close";
        c.btn1Action = ACTION_DISMISS;
        c.btn2Text = "Facebook";
        c.btn2Action = ACTION_OPEN_URL;
        c.btn2Url = "https://www.facebook.com/share/19bhVG8oJF/";
        c.btn3Text = "Telegram";
        c.btn3Action = ACTION_OPEN_URL;
        c.btn3Url = "https://t.me/anonymous_modder_king";
        c.btn3ColorHex = "#00FFB2";
        return c;
    }

    public static DialogConfig createNoticeDefault() {
        DialogConfig c = new DialogConfig();
        c.dialogType = TYPE_NOTICE;
        c.dialogName = "Notice_Alert_Dialog";
        c.bgHex = "#1A1708";
        c.borderHex = "#FFB703";
        c.btnBgHex = "#2E2608";
        c.cornerRadiusDp = 18;
        c.borderWidthDp = 2;
        c.paddingDp = 18;
        c.widthPct = 92;
        c.hasImage = true;
        c.imageKind = "ICON";
        c.iconResIndex = 0;
        c.hasNoticeBadge = true;
        c.noticeBadgeText = "🚨 CRITICAL UPDATE";
        c.noticeBadgeBgHex = "#FFB703";
        c.noticeBadgeTextHex = "#1A1708";
        c.titleVisible = true;
        c.titleText = "Security Update Available";
        c.titleColorHex = "#FFB703";
        c.subtitleVisible = true;
        c.subtitleText = "Build 3.4.0 • 100% Patch Applied";
        c.subtitleColorHex = "#FFD166";
        c.messageVisible = true;
        c.messageText = "A critical stability patch is ready to install. Please update your environment to ensure uninterrupted modding capabilities.";
        c.messageColorHex = "#FFFFFF";
        c.buttonCount = 2;
        c.btn1Text = "Remind Later";
        c.btn1Action = ACTION_DISMISS;
        c.btn3Text = "Update Now";
        c.btn3Action = ACTION_OPEN_URL;
        c.btn3Url = "https://t.me/anonymous_modder_king";
        c.btn3ColorHex = "#FFB703";
        return c;
    }

    public static DialogConfig createCustomDefault() {
        DialogConfig c = new DialogConfig();
        c.dialogType = TYPE_CUSTOM;
        c.dialogName = "Mix_And_Match_Dialog";
        c.bgHex = "#0C2230";
        c.borderHex = "#00E5FF";
        c.btnBgHex = "#122C3D";
        c.cornerRadiusDp = 18;
        c.borderWidthDp = 2;
        c.paddingDp = 18;
        c.elevationDp = 12;
        c.widthPct = 90;
        c.hasImage = true;
        c.imageKind = "ICON";
        c.iconResIndex = 0;
        c.titleVisible = true;
        c.titleText = "Update Available";
        c.titleColorHex = "#00E5FF";
        c.subtitleVisible = true;
        c.subtitleText = "Version 2.5 Pro Build";
        c.subtitleColorHex = "#00FF88";
        c.messageVisible = true;
        c.messageText = "Would you like to apply the new configuration now?";
        c.messageColorHex = "#FFFFFF";
        c.buttonCount = 2;
        c.btn1Text = "Later";
        c.btn1Action = ACTION_DISMISS;
        c.btn2Text = "Details";
        c.btn2Action = ACTION_OPEN_URL;
        c.btn2Url = "https://www.youtube.com/@apk.modding";
        c.btn3Text = "Confirm";
        c.btn3Action = ACTION_OPEN_URL;
        c.btn3Url = "https://t.me/anonymous_modder_king";
        c.btn3ColorHex = "#00E5FF";
        return c;
    }

    public String toJson() {
        try {
            JSONObject o = new JSONObject();
            o.put("dialogType", dialogType);
            o.put("dialogName", dialogName);
            o.put("widthPct", widthPct);
            o.put("paddingDp", paddingDp);
            o.put("elevationDp", elevationDp);
            o.put("cornerRadiusDp", cornerRadiusDp);
            o.put("borderWidthDp", borderWidthDp);
            o.put("bgHex", bgHex);
            o.put("borderHex", borderHex);
            o.put("btnBgHex", btnBgHex);
            o.put("cancelable", cancelable);
            o.put("openAnimMode", openAnimMode);
            o.put("closeAnimMode", closeAnimMode);
            o.put("titleVisible", titleVisible);
            o.put("titleText", titleText);
            o.put("titleColorHex", titleColorHex);
            o.put("titleSizeSp", titleSizeSp);
            o.put("titleBold", titleBold);
            o.put("subtitleVisible", subtitleVisible);
            o.put("subtitleText", subtitleText);
            o.put("subtitleColorHex", subtitleColorHex);
            o.put("subtitleSizeSp", subtitleSizeSp);
            o.put("messageVisible", messageVisible);
            o.put("messageText", messageText);
            o.put("messageColorHex", messageColorHex);
            o.put("messageSizeSp", messageSizeSp);
            o.put("hasImage", hasImage);
            o.put("imageKind", imageKind);
            o.put("iconResIndex", iconResIndex);
            o.put("avatarPreset", avatarPreset);
            o.put("avatarShape", avatarShape);
            o.put("avatarBorderHex", avatarBorderHex);
            o.put("avatarBorderWidthDp", avatarBorderWidthDp);
            o.put("customImageUri", customImageUri);
            o.put("hasNoticeBadge", hasNoticeBadge);
            o.put("noticeBadgeText", noticeBadgeText);
            o.put("noticeBadgeBgHex", noticeBadgeBgHex);
            o.put("noticeBadgeTextHex", noticeBadgeTextHex);
            o.put("buttonCount", buttonCount);
            o.put("btn1Text", btn1Text);
            o.put("btn1ColorHex", btn1ColorHex);
            o.put("btn1BgHex", btn1BgHex);
            o.put("btn1Action", btn1Action);
            o.put("btn1Url", btn1Url);
            o.put("btn2Text", btn2Text);
            o.put("btn2ColorHex", btn2ColorHex);
            o.put("btn2BgHex", btn2BgHex);
            o.put("btn2Action", btn2Action);
            o.put("btn2Url", btn2Url);
            o.put("btn3Text", btn3Text);
            o.put("btn3ColorHex", btn3ColorHex);
            o.put("btn3BgHex", btn3BgHex);
            o.put("btn3Action", btn3Action);
            o.put("btn3Url", btn3Url);
            return o.toString();
        } catch (Exception e) {
            return "{}";
        }
    }

    public static DialogConfig fromJson(String json) {
        DialogConfig c = new DialogConfig();
        if (json == null || json.trim().isEmpty()) return c;
        try {
            JSONObject o = new JSONObject(json);
            c.dialogType = o.optString("dialogType", c.dialogType);
            c.dialogName = o.optString("dialogName", c.dialogName);
            c.widthPct = o.optInt("widthPct", c.widthPct);
            c.paddingDp = o.optInt("paddingDp", c.paddingDp);
            c.elevationDp = o.optInt("elevationDp", c.elevationDp);
            c.cornerRadiusDp = o.optInt("cornerRadiusDp", c.cornerRadiusDp);
            c.borderWidthDp = o.optInt("borderWidthDp", c.borderWidthDp);
            c.bgHex = o.optString("bgHex", c.bgHex);
            c.borderHex = o.optString("borderHex", c.borderHex);
            c.btnBgHex = o.optString("btnBgHex", c.btnBgHex);
            c.cancelable = o.optBoolean("cancelable", c.cancelable);
            c.openAnimMode = o.optString("openAnimMode", c.openAnimMode);
            c.closeAnimMode = o.optString("closeAnimMode", c.closeAnimMode);
            c.titleVisible = o.optBoolean("titleVisible", c.titleVisible);
            c.titleText = o.optString("titleText", c.titleText);
            c.titleColorHex = o.optString("titleColorHex", c.titleColorHex);
            c.titleSizeSp = o.optInt("titleSizeSp", c.titleSizeSp);
            c.titleBold = o.optBoolean("titleBold", c.titleBold);
            c.subtitleVisible = o.optBoolean("subtitleVisible", c.subtitleVisible);
            c.subtitleText = o.optString("subtitleText", c.subtitleText);
            c.subtitleColorHex = o.optString("subtitleColorHex", c.subtitleColorHex);
            c.subtitleSizeSp = o.optInt("subtitleSizeSp", c.subtitleSizeSp);
            c.messageVisible = o.optBoolean("messageVisible", c.messageVisible);
            c.messageText = o.optString("messageText", c.messageText);
            c.messageColorHex = o.optString("messageColorHex", c.messageColorHex);
            c.messageSizeSp = o.optInt("messageSizeSp", c.messageSizeSp);
            c.hasImage = o.optBoolean("hasImage", c.hasImage);
            c.imageKind = o.optString("imageKind", c.imageKind);
            c.iconResIndex = o.optInt("iconResIndex", c.iconResIndex);
            c.avatarPreset = o.optString("avatarPreset", c.avatarPreset);
            c.avatarShape = o.optString("avatarShape", c.avatarShape);
            c.avatarBorderHex = o.optString("avatarBorderHex", c.avatarBorderHex);
            c.avatarBorderWidthDp = o.optInt("avatarBorderWidthDp", c.avatarBorderWidthDp);
            c.customImageUri = o.optString("customImageUri", c.customImageUri);
            c.hasNoticeBadge = o.optBoolean("hasNoticeBadge", c.hasNoticeBadge);
            c.noticeBadgeText = o.optString("noticeBadgeText", c.noticeBadgeText);
            c.noticeBadgeBgHex = o.optString("noticeBadgeBgHex", c.noticeBadgeBgHex);
            c.noticeBadgeTextHex = o.optString("noticeBadgeTextHex", c.noticeBadgeTextHex);
            c.buttonCount = o.optInt("buttonCount", c.buttonCount);
            c.btn1Text = o.optString("btn1Text", c.btn1Text);
            c.btn1ColorHex = o.optString("btn1ColorHex", c.btn1ColorHex);
            c.btn1BgHex = o.optString("btn1BgHex", c.btn1BgHex);
            c.btn1Action = o.optString("btn1Action", c.btn1Action);
            c.btn1Url = o.optString("btn1Url", c.btn1Url);
            c.btn2Text = o.optString("btn2Text", c.btn2Text);
            c.btn2ColorHex = o.optString("btn2ColorHex", c.btn2ColorHex);
            c.btn2BgHex = o.optString("btn2BgHex", c.btn2BgHex);
            c.btn2Action = o.optString("btn2Action", c.btn2Action);
            c.btn2Url = o.optString("btn2Url", c.btn2Url);
            c.btn3Text = o.optString("btn3Text", c.btn3Text);
            c.btn3ColorHex = o.optString("btn3ColorHex", c.btn3ColorHex);
            c.btn3BgHex = o.optString("btn3BgHex", c.btn3BgHex);
            c.btn3Action = o.optString("btn3Action", c.btn3Action);
            c.btn3Url = o.optString("btn3Url", c.btn3Url);
        } catch (Exception ignored) {}
        return c;
    }
}
