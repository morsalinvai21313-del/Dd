package com.android.modding.tools.dialogmaker;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Universal Security, Anti-Tamper, and Time-Trigger Evaluator.
 * Handles intelligent activation conditions for injected Dalvik Dialogs.
 */
public class DialogTriggerEvaluator {

    public static class TriggerResult {
        public final boolean isTriggered;
        public final String title;
        public final String details;
        public final String badgeLabel;

        public TriggerResult(boolean isTriggered, String title, String details, String badgeLabel) {
            this.isTriggered = isTriggered;
            this.title = title;
            this.details = details;
            this.badgeLabel = badgeLabel;
        }
    }

    public static String getBadgeLabel(DialogConfig config) {
        if (config == null || DialogConfig.TRIGGER_ALWAYS.equalsIgnoreCase(config.triggerMode)) {
            return "⚡ Immediate Launch";
        }
        if (DialogConfig.TRIGGER_ANTI_TAMPER_ROOT.equalsIgnoreCase(config.triggerMode)) {
            return "🛡️ On Root Detected";
        }
        if (DialogConfig.TRIGGER_ANTI_TAMPER_SIGNATURE.equalsIgnoreCase(config.triggerMode)) {
            return "🔐 On Re-Sign / Mod";
        }
        if (DialogConfig.TRIGGER_ANTI_TAMPER_ALL.equalsIgnoreCase(config.triggerMode)) {
            return "🚨 On Any Security Breach";
        }
        if (DialogConfig.TRIGGER_AFTER_DAYS.equalsIgnoreCase(config.triggerMode)) {
            return "⏱️ " + config.triggerDaysDelay + " Days After Install";
        }
        if (DialogConfig.TRIGGER_LAUNCH_COUNT.equalsIgnoreCase(config.triggerMode)) {
            return "🔢 On " + config.triggerLaunchTarget + getOrdinal(config.triggerLaunchTarget) + " Launch";
        }
        if (DialogConfig.TRIGGER_SCHEDULED_DATE.equalsIgnoreCase(config.triggerMode)) {
            return "📅 After " + config.triggerScheduledDate;
        }
        return "⚡ Immediate Launch";
    }

    public static String getModeDisplayName(String mode) {
        if (mode == null || DialogConfig.TRIGGER_ALWAYS.equalsIgnoreCase(mode)) {
            return "Always on Launch (Immediate)";
        }
        if (DialogConfig.TRIGGER_ANTI_TAMPER_ALL.equalsIgnoreCase(mode)) {
            return "Security Alert (Root + Re-Sign + Frida/Xposed)";
        }
        if (DialogConfig.TRIGGER_ANTI_TAMPER_ROOT.equalsIgnoreCase(mode)) {
            return "Security Alert (Root SU Only)";
        }
        if (DialogConfig.TRIGGER_ANTI_TAMPER_SIGNATURE.equalsIgnoreCase(mode)) {
            return "Security Alert (Signature Mismatch Only)";
        }
        if (DialogConfig.TRIGGER_AFTER_DAYS.equalsIgnoreCase(mode)) {
            return "Delayed Launch (After X Days)";
        }
        if (DialogConfig.TRIGGER_LAUNCH_COUNT.equalsIgnoreCase(mode)) {
            return "Delayed Launch (After X Opens)";
        }
        if (DialogConfig.TRIGGER_SCHEDULED_DATE.equalsIgnoreCase(mode)) {
            return "Scheduled Launch (On/After Date)";
        }
        return "Immediate Launch";
    }

    private static String getOrdinal(int n) {
        if (n % 100 >= 11 && n % 100 <= 13) return "th";
        switch (n % 10) {
            case 1: return "st";
            case 2: return "nd";
            case 3: return "rd";
            default: return "th";
        }
    }

    /**
     * Evaluates whether the dialog condition triggers right now on the active device.
     */
    public static TriggerResult evaluateForTesting(Context context, DialogConfig config) {
        if (config == null || DialogConfig.TRIGGER_ALWAYS.equalsIgnoreCase(config.triggerMode)) {
            return new TriggerResult(true, "Immediate Trigger",
                    "Condition: Always on launch.\nResult: Dialog appears immediately every time the target app opens.",
                    "⚡ Immediate");
        }

        if (DialogConfig.TRIGGER_ANTI_TAMPER_ROOT.equalsIgnoreCase(config.triggerMode)) {
            boolean rooted = isDeviceRooted();
            String details = "Condition: Only trigger if device is Rooted / SU detected.\n" +
                    "Current Device Status: " + (rooted ? "⚠️ ROOT DETECTED" : "✅ Clean (Non-Rooted)") + "\n" +
                    (rooted ? "Result: Security Dialog will TRIGGER and block the modder!"
                            : "Result: Dialog will stay HIDDEN for regular users. Only modders on rooted devices will see it.");
            return new TriggerResult(rooted, rooted ? "Security Breach (Root)" : "Secure State (Clean)",
                    details, "🛡️ Root Only");
        }

        if (DialogConfig.TRIGGER_ANTI_TAMPER_SIGNATURE.equalsIgnoreCase(config.triggerMode)) {
            boolean tampered = isSignatureModified(context, config.triggerExpectedSignature);
            String details = "Condition: Only trigger if APK is decompiled, re-signed, or cloned.\n" +
                    "Current Device Status: " + (tampered ? "⚠️ RE-SIGNED / CLONED BUILD" : "✅ Original Signature Verified") + "\n" +
                    (tampered ? "Result: Security alert will TRIGGER to protect app integrity!"
                            : "Result: Dialog stays HIDDEN. Only triggers when someone alters the APK.");
            return new TriggerResult(tampered, tampered ? "Signature Tamper Detected" : "Signature Intact",
                    details, "🔐 Re-Sign Only");
        }

        if (DialogConfig.TRIGGER_ANTI_TAMPER_ALL.equalsIgnoreCase(config.triggerMode)) {
            boolean rooted = isDeviceRooted();
            boolean frida = isFridaOrHookDetected();
            boolean tampered = isSignatureModified(context, config.triggerExpectedSignature);
            boolean breach = rooted || frida || tampered;
            StringBuilder sb = new StringBuilder();
            sb.append("Condition: Root + Signature Tamper + Frida/Xposed Hooks.\n");
            sb.append("• Root Binary: ").append(rooted ? "⚠️ DETECTED" : "✅ Clean").append("\n");
            sb.append("• Hook / Frida: ").append(frida ? "⚠️ DETECTED" : "✅ Clean").append("\n");
            sb.append("• Signature Check: ").append(tampered ? "⚠️ MODIFIED" : "✅ Valid").append("\n");
            sb.append(breach ? "Result: CRITICAL SECURITY ALERT WILL TRIGGER!"
                    : "Result: Dialog stays HIDDEN. App runs normally without nuisance.");
            return new TriggerResult(breach, breach ? "Security Breach Detected" : "Security Shield Active",
                    sb.toString(), "🚨 Anti-Tamper Shield");
        }

        if (DialogConfig.TRIGGER_AFTER_DAYS.equalsIgnoreCase(config.triggerMode)) {
            long now = System.currentTimeMillis();
            long targetMs = config.triggerDaysDelay * 86400000L;
            SharedPreferences sp = context.getSharedPreferences("morsalin_dialog_triggers", Context.MODE_PRIVATE);
            String key = "install_time_" + config.dialogType;
            long installTime = sp.getLong(key, 0);
            if (installTime == 0) {
                installTime = now;
                sp.edit().putLong(key, installTime).apply();
            }
            long elapsed = now - installTime;
            boolean expired = elapsed >= targetMs;
            long daysPassed = elapsed / 86400000L;
            long hoursPassed = (elapsed % 86400000L) / 3600000L;
            String details = "Condition: Show update dialog " + config.triggerDaysDelay + " days after installation.\n" +
                    "• Configured Delay: " + config.triggerDaysDelay + " days (" + (config.triggerDaysDelay * 24) + " hours)\n" +
                    "• Elapsed Time: " + daysPassed + " days, " + hoursPassed + " hours\n" +
                    (expired ? "Result: Delay period has PASSED. Dialog will TRIGGER!"
                            : "Result: Still in trial/delay period. Dialog will stay HIDDEN until " + config.triggerDaysDelay + " days pass.");
            return new TriggerResult(expired, expired ? "Time Delay Reached" : "Time Delay Pending",
                    details, "⏱️ " + config.triggerDaysDelay + "d Delay");
        }

        if (DialogConfig.TRIGGER_LAUNCH_COUNT.equalsIgnoreCase(config.triggerMode)) {
            SharedPreferences sp = context.getSharedPreferences("morsalin_dialog_triggers", Context.MODE_PRIVATE);
            String key = "launch_cnt_" + config.dialogType;
            int count = sp.getInt(key, 1);
            boolean triggered = count >= config.triggerLaunchTarget;
            String details = "Condition: Show dialog on the " + config.triggerLaunchTarget + getOrdinal(config.triggerLaunchTarget) + " app launch.\n" +
                    "• Target Launches: " + config.triggerLaunchTarget + "\n" +
                    "• Current Simulated Launch: " + count + "\n" +
                    (triggered ? "Result: Target launch reached. Dialog will TRIGGER!"
                            : "Result: Not reached yet. Dialog remains HIDDEN until launch #" + config.triggerLaunchTarget + ".");
            return new TriggerResult(triggered, triggered ? "Launch Milestone Met" : "Launches Pending",
                    details, "🔢 " + config.triggerLaunchTarget + " Launches");
        }

        if (DialogConfig.TRIGGER_SCHEDULED_DATE.equalsIgnoreCase(config.triggerMode)) {
            boolean passed = isDatePassed(config.triggerScheduledDate);
            String details = "Condition: Show update notice on or after " + config.triggerScheduledDate + ".\n" +
                    "• Target Expiry Date: " + config.triggerScheduledDate + "\n" +
                    "• Current Device Date: " + new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()) + "\n" +
                    (passed ? "Result: Scheduled date has ARRIVED. Dialog will TRIGGER!"
                            : "Result: Scheduled date is in the future. Dialog stays HIDDEN until " + config.triggerScheduledDate + ".");
            return new TriggerResult(passed, passed ? "Date Reached" : "Future Date Pending",
                    details, "📅 " + config.triggerScheduledDate);
        }

        return new TriggerResult(true, "Ready", "Dialog will show.", "⚡ Active");
    }

    public static boolean isDeviceRooted() {
        String[] paths = {
                "/system/app/Superuser.apk",
                "/sbin/su",
                "/system/bin/su",
                "/system/xbin/su",
                "/data/local/xbin/su",
                "/data/local/bin/su",
                "/system/sd/xbin/su",
                "/system/bin/failsafe/su",
                "/data/local/su",
                "/su/bin/su"
        };
        for (String path : paths) {
            try {
                if (new File(path).exists()) return true;
            } catch (Throwable ignored) {}
        }
        try {
            String buildTags = Build.TAGS;
            if (buildTags != null && buildTags.contains("test-keys")) {
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static boolean isFridaOrHookDetected() {
        try {
            File maps = new File("/proc/self/maps");
            if (maps.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(maps));
                String line;
                while ((line = reader.readLine()) != null) {
                    String lower = line.toLowerCase(Locale.US);
                    if (lower.contains("frida") || lower.contains("xposed") || lower.contains("substrate")) {
                        reader.close();
                        return true;
                    }
                }
                reader.close();
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static boolean isSignatureModified(Context context, String expectedHash) {
        if (context == null) return false;
        try {
            PackageManager pm = context.getPackageManager();
            PackageInfo pi = pm.getPackageInfo(context.getPackageName(), PackageManager.GET_SIGNATURES);
            if (pi.signatures != null && pi.signatures.length > 0) {
                Signature sig = pi.signatures[0];
                int sigHash = sig.hashCode();
                if (expectedHash != null && !expectedHash.trim().isEmpty()) {
                    try {
                        int exp = Integer.parseInt(expectedHash.trim());
                        return sigHash != exp;
                    } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static boolean isDatePassed(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) return true;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date target = sdf.parse(dateStr.trim());
            if (target != null) {
                return System.currentTimeMillis() >= target.getTime();
            }
        } catch (Throwable ignored) {}
        return true;
    }
}
