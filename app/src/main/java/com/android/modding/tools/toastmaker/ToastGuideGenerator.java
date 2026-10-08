package com.android.modding.tools.toastmaker;

import com.android.modding.tools.dialogmaker.DexValidator;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Generates Authoritative Bilingual (English + বাংলা) GUIDE.smali & GUIDE.txt
 * documentation for MT Manager, APKTool, and NP Manager modding workflow.
 */
public class ToastGuideGenerator {

    public static String generateSmaliGuide(
            ToastConfig config,
            DexValidator.ValidationResult valResult,
            String inlineSmali
    ) {
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
        String name = config.toastName != null ? config.toastName : "Morsalin_Custom_Toast";
        String type = config.toastType != null ? config.toastType : "Custom Toast";

        int dexSize = valResult != null ? valResult.sizeBytes : 0;
        String checksum = valResult != null ? valResult.checksumHex : "N/A";
        String sha1 = valResult != null ? valResult.sha1Hex : "N/A";

        StringBuilder sb = new StringBuilder();
        sb.append("# =====================================================================\n");
        sb.append("# ⚡ MORSALIN XML CREATOR PRO — STANDALONE TOAST DALVIK GUIDE ⚡\n");
        sb.append("# =====================================================================\n");
        sb.append("# TOOL NAME    : ").append(type).append("\n");
        sb.append("# PROJECT NAME : ").append(name).append("\n");
        sb.append("# GENERATED ON : ").append(time).append("\n");
        sb.append("# BINARY FILE  : classes.dex (Dalvik / ART Executable)\n");
        sb.append("# ARCHITECTURE : 100% Programmatic UI (ZERO XML Layouts Required)\n");
        sb.append("# DEX SIZE     : ").append(dexSize).append(" bytes\n");
        sb.append("# ADLER32 CHK  : 0x").append(checksum).append("\n");
        sb.append("# SHA-1 HASH   : ").append(sha1).append("\n");
        sb.append("#\n");
        sb.append("# AUTHOR / DEV : Morsalin (Anonymous Modder King)\n");
        sb.append("# TELEGRAM     : https://t.me/anonymous_modder_king\n");
        sb.append("# =====================================================================\n\n");

        sb.append("# ---------------------------------------------------------------------\n");
        sb.append("# [1] AUTHORITATIVE ONE-LINE SMALI HOOK (এক লাইনে হুক করার নিয়ম)\n");
        sb.append("# ---------------------------------------------------------------------\n");
        sb.append("#\n");
        sb.append("# Target Method: Any Activity -> onCreate(Landroid/os/Bundle;)V\n");
        sb.append("# Placement    : Immediately after 'invoke-super {p0, p1}, L...;->onCreate(Landroid/os/Bundle;)V'\n");
        sb.append("#\n");
        sb.append("# >>> COPY & PASTE THIS EXACT LINE:\n");
        sb.append("invoke-static {p0}, Lcom/morsalin/toast/MorsalinCustomToast;->show(Landroid/content/Context;)V\n\n");

        sb.append("# ---------------------------------------------------------------------\n");
        sb.append("# [2] DYNAMIC MESSAGE HOOK (ঐচ্ছিক: কোড থেকেই ভিন্ন মেসেজ পাস করার নিয়ম)\n");
        sb.append("# ---------------------------------------------------------------------\n");
        sb.append("#\n");
        sb.append("# const-string v0, \"আপনার পছন্দের কাস্টম মেসেজ\"\n");
        sb.append("# invoke-static {p0, v0}, Lcom/morsalin/toast/MorsalinCustomToast;->show(Landroid/content/Context;Ljava/lang/String;)V\n\n");

        sb.append("# =====================================================================\n");
        sb.append("# [3] MT MANAGER & APKTOOL M INTEGRATION GUIDE (বাংলা সংস্করণ)\n");
        sb.append("# =====================================================================\n");
        sb.append("#\n");
        sb.append("# ধাপ ১ (DEX ফাইল APK-তে যুক্ত করা):\n");
        sb.append("#   • জিপ বা ডাউনলোড ফোল্ডার থেকে 'classes.dex' ফাইলটি সংগ্রহ করুন।\n");
        sb.append("#   • আপনার টার্গেট APK টি MT Manager এ ওপেন করুন।\n");
        sb.append("#   • যদি APK এর ভেতর ইতিমধ্যে classes.dex থাকে, তবে এই ফাইলটির নাম\n");
        sb.append("#     'classes2.dex', 'classes3.dex' ইত্যাদি ক্রমানুসারে পরিবর্তন করুন\n");
        sb.append("#     অথবা MT Manager এর 'Dex Merge' বা 'Dex Fix' অপশন ব্যবহার করুন।\n");
        sb.append("#\n");
        sb.append("# ধাপ ২ (Activity smali ফাইল ওপেন করা):\n");
        sb.append("#   • MT Manager এ Dex Editor Plus দিয়ে আপনার অ্যাপের MainActivity\n");
        sb.append("#     বা SplashActivity এর smali ফাইলটি ওপেন করুন।\n");
        sb.append("#\n");
        sb.append("# ধাপ ৩ (onCreate মেথডে কোড বসানো):\n");
        sb.append("#   • 'protected onCreate(Landroid/os/Bundle;)V' মেথডটি খুঁজে বের করুন।\n");
        sb.append("#   • 'invoke-super {p0, p1}, ...;->onCreate(...)V' লাইনের ঠিক নিচে\n");
        sb.append("#     উপরের হুক লাইনটি পেস্ট করে দিন:\n");
        sb.append("#     invoke-static {p0}, Lcom/morsalin/toast/MorsalinCustomToast;->show(Landroid/content/Context;)V\n");
        sb.append("#\n");
        sb.append("# ধাপ ৪ (সেভ ও সাইন করা):\n");
        sb.append("#   • ফাইলটি Save করুন এবং কম্পাইল করে APK Sign করে ইনস্টল করুন।\n");
        sb.append("# =====================================================================\n\n");

        sb.append("# =====================================================================\n");
        sb.append("# [4] ENGLISH TUTORIAL FOR GLOBAL MODDERS\n");
        sb.append("# =====================================================================\n");
        sb.append("# Step 1: Extract 'classes.dex' from this generated package.\n");
        sb.append("# Step 2: Open your target APK in MT Manager or APKTool.\n");
        sb.append("# Step 3: If classes.dex already exists in root of APK, rename this file to\n");
        sb.append("#         classes2.dex (or the next available number) and copy into APK.\n");
        sb.append("# Step 4: Open target Activity smali (e.g., MainActivity.smali).\n");
        sb.append("# Step 5: Locate 'onCreate(Landroid/os/Bundle;)V'.\n");
        sb.append("# Step 6: Paste 'invoke-static {p0}, Lcom/morsalin/toast/MorsalinCustomToast;->show(Landroid/content/Context;)V'\n");
        sb.append("#         immediately below 'invoke-super {p0, p1}, ...;->onCreate(...)V'.\n");
        sb.append("# Step 7: Save smali, compile DEX, sign APK, and run!\n");
        sb.append("# =====================================================================\n\n");

        if (inlineSmali != null && !inlineSmali.trim().isEmpty()) {
            sb.append("# =====================================================================\n");
            sb.append("# [5] ALTERNATIVE: DIRECT IN-LINE SMALI HOOK (ZERO DEX FILES NEEDED)\n");
            sb.append("# (যদি আপনি আলাদা classes.dex ব্যবহার করতে না চান, তবে নিচের কোডটি ব্যবহার করুন)\n");
            sb.append("# =====================================================================\n\n");
            sb.append(inlineSmali.trim()).append("\n\n");
        }

        return sb.toString();
    }
}
