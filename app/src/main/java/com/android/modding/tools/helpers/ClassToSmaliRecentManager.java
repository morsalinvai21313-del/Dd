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
 * Dedicated Local Recent Exports Manager for Class → Smali Exporter.
 * Operates independently to preserve the existing global project history intact.
 */
public class ClassToSmaliRecentManager {

    private static final String PREF_NAME = "morsalin_class_smali_recents_prefs";
    private static final String KEY_ITEMS = "key_class_smali_items";
    private static final int MAX_ITEMS = 30;

    public static class RecentSmaliItem {
        public String id;
        public String fileName;
        public String formattedSize;
        public String timestamp;
        public String smaliContent;
        public String className;

        public RecentSmaliItem(String id, String fileName, String formattedSize,
                               String timestamp, String smaliContent, String className) {
            this.id = id;
            this.fileName = fileName;
            this.formattedSize = formattedSize;
            this.timestamp = timestamp;
            this.smaliContent = smaliContent;
            this.className = className;
        }

        public JSONObject toJson() {
            try {
                JSONObject obj = new JSONObject();
                obj.put("id", id);
                obj.put("fileName", fileName);
                obj.put("formattedSize", formattedSize);
                obj.put("timestamp", timestamp);
                obj.put("smaliContent", smaliContent);
                obj.put("className", className);
                return obj;
            } catch (Exception e) {
                return new JSONObject();
            }
        }

        public static RecentSmaliItem fromJson(JSONObject obj) {
            if (obj == null) return null;
            return new RecentSmaliItem(
                    obj.optString("id", String.valueOf(System.currentTimeMillis())),
                    obj.optString("fileName", "Output.smali"),
                    obj.optString("formattedSize", "0 KB"),
                    obj.optString("timestamp", "Just now"),
                    obj.optString("smaliContent", ""),
                    obj.optString("className", "UnknownClass")
            );
        }
    }

    public static void addRecent(Context context, String fileName, String formattedSize,
                                 String smaliContent, String className) {
        if (context == null || fileName == null || smaliContent == null) return;
        List<RecentSmaliItem> list = getRecents(context);

        String id = String.valueOf(System.currentTimeMillis());
        String timeStr = new SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(new Date());

        // Remove if duplicate name already exists at top
        list.removeIf(item -> fileName.equalsIgnoreCase(item.fileName));

        list.add(0, new RecentSmaliItem(id, fileName, formattedSize, timeStr, smaliContent, className));

        while (list.size() > MAX_ITEMS) {
            list.remove(list.size() - 1);
        }

        saveList(context, list);
    }

    public static List<RecentSmaliItem> getRecents(Context context) {
        List<RecentSmaliItem> list = new ArrayList<>();
        if (context == null) return list;

        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String raw = sp.getString(KEY_ITEMS, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                RecentSmaliItem item = RecentSmaliItem.fromJson(arr.getJSONObject(i));
                if (item != null) {
                    list.add(item);
                }
            }
        } catch (Exception ignored) {}
        return list;
    }

    public static void deleteRecent(Context context, String id) {
        if (context == null || id == null) return;
        List<RecentSmaliItem> list = getRecents(context);
        boolean changed = list.removeIf(item -> id.equals(item.id));
        if (changed) {
            saveList(context, list);
        }
    }

    private static void saveList(Context context, List<RecentSmaliItem> list) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        JSONArray arr = new JSONArray();
        for (RecentSmaliItem item : list) {
            arr.put(item.toJson());
        }
        sp.edit().putString(KEY_ITEMS, arr.toString()).apply();
    }
}
