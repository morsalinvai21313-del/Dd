package com.android.modding.tools.helpers;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Manages persistent storage and querying of Scanned and Generated QR codes & Barcodes.
 */
public class QrHistoryManager {

    private static final String PREF_NAME = "morsalin_qr_history";
    private static final String KEY_ITEMS = "qr_items_json";

    public static class QrItem {
        public String id;
        public String content;
        public String format;
        public String type;
        public long timestamp;
        public String formattedTime;
        public boolean isGenerated;
        public boolean isFavorite;

        public QrItem() {}

        public JSONObject toJson() {
            JSONObject obj = new JSONObject();
            try {
                obj.put("id", id);
                obj.put("content", content);
                obj.put("format", format);
                obj.put("type", type);
                obj.put("timestamp", timestamp);
                obj.put("formattedTime", formattedTime);
                obj.put("isGenerated", isGenerated);
                obj.put("isFavorite", isFavorite);
            } catch (Exception ignored) {}
            return obj;
        }

        public static QrItem fromJson(JSONObject obj) {
            QrItem item = new QrItem();
            try {
                item.id = obj.optString("id", String.valueOf(System.currentTimeMillis()));
                item.content = obj.optString("content", "");
                item.format = obj.optString("format", "QR_CODE");
                item.type = obj.optString("type", "TEXT");
                item.timestamp = obj.optLong("timestamp", System.currentTimeMillis());
                item.formattedTime = obj.optString("formattedTime", "");
                item.isGenerated = obj.optBoolean("isGenerated", false);
                item.isFavorite = obj.optBoolean("isFavorite", false);
            } catch (Exception ignored) {}
            return item;
        }
    }

    public static synchronized void addEntry(Context context, String content, String format, String type, boolean isGenerated) {
        if (context == null || content == null || content.trim().isEmpty()) return;

        List<QrItem> items = getEntries(context);

        // Don't duplicate if identical to the most recent entry within 3 seconds
        if (!items.isEmpty()) {
            QrItem top = items.get(0);
            if (top.content.equals(content) && (System.currentTimeMillis() - top.timestamp) < 3000) {
                return;
            }
        }

        QrItem item = new QrItem();
        item.id = String.valueOf(System.currentTimeMillis());
        item.content = content.trim();
        item.format = format != null ? format : "QR_CODE";
        item.type = detectType(item.content, type);
        item.timestamp = System.currentTimeMillis();
        item.formattedTime = new SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.getDefault()).format(new Date());
        item.isGenerated = isGenerated;
        item.isFavorite = false;

        items.add(0, item);

        // Keep maximum 200 items in history
        if (items.size() > 200) {
            items = items.subList(0, 200);
        }

        saveItems(context, items);
    }

    public static synchronized List<QrItem> getEntries(Context context) {
        List<QrItem> list = new ArrayList<>();
        if (context == null) return list;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String raw = sp.getString(KEY_ITEMS, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                list.add(QrItem.fromJson(arr.getJSONObject(i)));
            }
        } catch (Exception ignored) {}
        return list;
    }

    public static synchronized void deleteEntry(Context context, String id) {
        if (context == null || id == null) return;
        List<QrItem> items = getEntries(context);
        for (int i = 0; i < items.size(); i++) {
            if (id.equals(items.get(i).id)) {
                items.remove(i);
                break;
            }
        }
        saveItems(context, items);
    }

    public static synchronized void toggleFavorite(Context context, String id) {
        if (context == null || id == null) return;
        List<QrItem> items = getEntries(context);
        for (QrItem item : items) {
            if (id.equals(item.id)) {
                item.isFavorite = !item.isFavorite;
                break;
            }
        }
        saveItems(context, items);
    }

    public static synchronized void clearAll(Context context) {
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().remove(KEY_ITEMS).apply();
    }

    public static String exportHistoryFormatted(Context context) {
        List<QrItem> items = getEntries(context);
        StringBuilder sb = new StringBuilder();
        sb.append("=========================================\n");
        sb.append(" MORSALIN QR SCANNER & CREATOR HISTORY\n");
        sb.append(" Total Records: ").append(items.size()).append("\n");
        sb.append(" Export Date: ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date())).append("\n");
        sb.append("=========================================\n\n");

        for (int i = 0; i < items.size(); i++) {
            QrItem item = items.get(i);
            sb.append("[").append(i + 1).append("] ")
              .append(item.isGenerated ? "GENERATED" : "SCANNED")
              .append(" | ").append(item.format)
              .append(" | ").append(item.type)
              .append("\nDate: ").append(item.formattedTime)
              .append("\nData: ").append(item.content)
              .append("\n-----------------------------------------\n");
        }
        return sb.toString();
    }

    public static String detectType(String content, String fallback) {
        if (content == null) return "TEXT";
        String lower = content.toLowerCase(Locale.ROOT).trim();
        if (lower.startsWith("http://") || lower.startsWith("https://") || lower.contains(".com/") || lower.contains(".net/")) {
            return "URL";
        }
        if (lower.startsWith("wifi:")) {
            return "WIFI";
        }
        if (lower.startsWith("begin:vcard")) {
            return "CONTACT";
        }
        if (lower.startsWith(".method") || lower.contains("invoke-virtual") || lower.contains("Ljava/lang/String;") || lower.contains("const-string")) {
            return "SMALI_CODE";
        }
        if (lower.startsWith("smsto:") || lower.startsWith("sms:")) {
            return "SMS";
        }
        if (lower.startsWith("mailto:")) {
            return "EMAIL";
        }
        if (content.length() > 20 && (content.matches("^[A-Za-z0-9+/=]+$") && content.length() % 4 == 0)) {
            return "BASE64";
        }
        return (fallback != null && !fallback.isEmpty()) ? fallback : "TEXT";
    }

    private static void saveItems(Context context, List<QrItem> items) {
        JSONArray arr = new JSONArray();
        for (QrItem item : items) {
            arr.put(item.toJson());
        }
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_ITEMS, arr.toString()).apply();
    }
}
