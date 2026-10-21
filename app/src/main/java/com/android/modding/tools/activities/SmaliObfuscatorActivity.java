package com.android.modding.tools.activities;

import com.android.modding.tools.R;
import com.android.modding.tools.helpers.GlobalTouchParticleManager;
import com.android.modding.tools.helpers.MorsalinToast;
import com.android.modding.tools.helpers.TransitionAnimationManager;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import java.nio.charset.StandardCharsets;

public class SmaliObfuscatorActivity extends AppCompatActivity {

    private EditText etInput;
    private EditText etKey;
    private EditText etSmaliCode;
    private EditText etJavaCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_smali_obfuscator);

        GlobalTouchParticleManager.attach(this);
        initViews();
        generateObfuscatedSmali();
    }

    private void initViews() {
        findViewById(R.id.btn_so_back).setOnClickListener(v -> {
            finish();
            TransitionAnimationManager.applyBackward(this);
        });

        findViewById(R.id.btn_so_reset).setOnClickListener(v -> clearAll());

        etInput = findViewById(R.id.et_so_input);
        etKey = findViewById(R.id.et_so_key);
        etSmaliCode = findViewById(R.id.et_so_smali_code);
        etSmaliCode.setTextColor(0xFF00FF88);
        etSmaliCode.setTypeface(android.graphics.Typeface.MONOSPACE);
        etSmaliCode.setTag("code");
        etJavaCode = findViewById(R.id.et_so_java_code);
        etJavaCode.setTextColor(0xFF00FF88);
        etJavaCode.setTypeface(android.graphics.Typeface.MONOSPACE);
        etJavaCode.setTag("code");

        findViewById(R.id.btn_so_generate).setOnClickListener(v -> generateObfuscatedSmali());
        findViewById(R.id.btn_so_copy_smali).setOnClickListener(v -> copyText("Smali Obfuscated Code", etSmaliCode.getText().toString()));
        findViewById(R.id.btn_so_copy_java).setOnClickListener(v -> copyText("Java Decryptor Code", etJavaCode.getText().toString()));
    }

    private void generateObfuscatedSmali() {
        String input = etInput.getText().toString();
        if (input.isEmpty()) {
            input = "https://api.morsalin.com/verify_user";
            etInput.setText(input);
        }

        String key = etKey.getText().toString();
        if (key.isEmpty()) {
            key = "MorsalinSecurity";
            etKey.setText(key);
        }

        byte[] textBytes = input.getBytes(StandardCharsets.UTF_8);
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        byte[] encBytes = new byte[textBytes.length];

        for (int i = 0; i < textBytes.length; i++) {
            encBytes[i] = (byte) (textBytes[i] ^ keyBytes[i % keyBytes.length]);
        }

        // Build Smali Code
        StringBuilder smali = new StringBuilder();
        smali.append("# ====================================================\n");
        smali.append("# MORSALIN SMALI STRING OBFUSCATOR v2.5\n");
        smali.append("# PROTECTS: \"").append(input.replace("\"", "\\\"")).append("\"\n");
        smali.append("# ====================================================\n\n");

        smali.append("# 1. INVOCATION CALL (Paste in target method):\n");
        smali.append("    const-string v0, \"").append(bytesToHex(encBytes)).append("\"\n");
        smali.append("    const-string v1, \"").append(key).append("\"\n");
        smali.append("    invoke-static {v0, v1}, Lcom/morsalin/security/Obfuscator;->decryptHexXor(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;\n");
        smali.append("    move-result-object v0 # decrypted plain string in v0\n\n");

        smali.append("# 2. REUSABLE HELPER METHOD (Paste inside any helper class):\n");
        smali.append(".method public static decryptHexXor(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;\n");
        smali.append("    .registers 8\n");
        smali.append("    .param p0, \"hex\"    # Ljava/lang/String;\n");
        smali.append("    .param p1, \"key\"    # Ljava/lang/String;\n\n");
        smali.append("    invoke-virtual {p0}, Ljava/lang/String;->length()I\n");
        smali.append("    move-result v0\n");
        smali.append("    div-int/lit8 v1, v0, 0x2\n");
        smali.append("    new-array v2, v1, [B\n");
        smali.append("    const-string v3, \"UTF-8\"\n");
        smali.append("    invoke-static {v3}, Ljava/nio/charset/Charset;->forName(Ljava/lang/String;)Ljava/nio/charset/Charset;\n");
        smali.append("    move-result-object v3\n");
        smali.append("    invoke-virtual {p1, v3}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B\n");
        smali.append("    move-result-object v3\n");
        smali.append("    const/4 v4, 0x0\n");
        smali.append(":loop\n");
        smali.append("    if-ge v4, v1, :done\n");
        smali.append("    mul-int/lit8 v5, v4, 0x2\n");
        smali.append("    add-int/lit8 v6, v5, 0x2\n");
        smali.append("    invoke-virtual {p0, v5, v6}, Ljava/lang/String;->substring(II)Ljava/lang/String;\n");
        smali.append("    move-result-object v5\n");
        smali.append("    const/16 v6, 0x10\n");
        smali.append("    invoke-static {v5, v6}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;I)I\n");
        smali.append("    move-result v5\n");
        smali.append("    array-length v6, v3\n");
        smali.append("    rem-int v6, v4, v6\n");
        smali.append("    aget-byte v6, v3, v6\n");
        smali.append("    xor-int/2addr v5, v6\n");
        smali.append("    int-to-byte v5, v5\n");
        smali.append("    aput-byte v5, v2, v4\n");
        smali.append("    add-int/lit8 v4, v4, 0x1\n");
        smali.append("    goto :loop\n");
        smali.append(":done\n");
        smali.append("    new-instance v0, Ljava/lang/String;\n");
        smali.append("    sget-object v1, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;\n");
        smali.append("    invoke-direct {v0, v2, v1}, Ljava/lang/String;-><init>([BLjava/nio/charset/Charset;)V\n");
        smali.append("    return-object v0\n");
        smali.append(".end method\n");

        etSmaliCode.setText(smali.toString());
        etSmaliCode.setTextColor(0xFF00FF88);

        // Build Java Code
        StringBuilder java = new StringBuilder();
        java.append("// --- Java / Kotlin Decryptor Method ---\n");
        java.append("public static String decrypt(String hex, String key) {\n");
        java.append("    byte[] keyB = key.getBytes(java.nio.charset.StandardCharsets.UTF_8);\n");
        java.append("    byte[] out = new byte[hex.length() / 2];\n");
        java.append("    for (int i = 0; i < out.length; i++) {\n");
        java.append("        int b = Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);\n");
        java.append("        out[i] = (byte) (b ^ keyB[i % keyB.length]);\n");
        java.append("    }\n");
        java.append("    return new String(out, java.nio.charset.StandardCharsets.UTF_8);\n");
        java.append("}\n\n");
        java.append("// Usage:\n");
        java.append("String decrypted = decrypt(\"").append(bytesToHex(encBytes)).append("\", \"").append(key).append("\");");

        etJavaCode.setText(java.toString());
        etJavaCode.setTextColor(0xFF00FF88);
        MorsalinToast.show(this, R.drawable.ic_cat_code, "Smali Code Ready", "XOR encrypted payload & Smali hook generated!");
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private void copyText(String label, String code) {
        if (code.isEmpty()) return;
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText(label, code));
            MorsalinToast.show(this, R.drawable.ic_content_copy, "Copied", label + " copied to clipboard!");
        }
    }

    private void clearAll() {
        if (etInput != null) etInput.setText("");
        if (etSmaliCode != null) etSmaliCode.setText("");
        if (etJavaCode != null) etJavaCode.setText("");
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        TransitionAnimationManager.applyBackward(this);
    }
}
