package com.android.modding.tools.activities;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.android.modding.tools.R;
import com.android.modding.tools.helpers.FastNavigator;
import com.android.modding.tools.helpers.GlobalTouchParticleManager;
import com.android.modding.tools.helpers.MorsalinQrGenerator;
import com.android.modding.tools.helpers.MorsalinToast;
import com.android.modding.tools.helpers.QrHistoryManager;
import com.android.modding.tools.helpers.TransitionAnimationManager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

public class QrGeneratorActivity extends AppCompatActivity {

    private EditText etMainInput;
    private EditText etWifiPassword;
    private LinearLayout layoutWifiInputs;
    private LinearLayout layoutQuickPresets;
    private ImageView ivGeneratedQr;
    private TextView tvInputSectionTitle;
    private TextView tvQrStats;

    private Button tabUrl, tabText, tabWifi, tabSmali, tabVCard, tabBarcode;
    private Button btnToggleLogo, btnToggleStyle;

    private int currentType = 0; // 0=URL, 1=Text, 2=WiFi, 3=Smali, 4=vCard, 5=Barcode
    private int selectedColor = 0xFF00E5FF; // Cyan default
    private int selectedBgColor = 0xFF040E17; // Deep dark navy
    private boolean isLogoEnabled = true;
    private MorsalinQrGenerator.Style selectedStyle = MorsalinQrGenerator.Style.ROUNDED_SQUARES;
    private String wifiSecurity = "WPA";

    private Bitmap currentGeneratedBitmap = null;
    private String lastGeneratedContent = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_generator);

        GlobalTouchParticleManager.attach(this);

        initViews();
        selectType(0); // Default to URL
        generateCurrent();
    }

    private void initViews() {
        findViewById(R.id.btn_gen_back).setOnClickListener(v -> {
            finish();
            TransitionAnimationManager.applyBackward(this);
        });

        findViewById(R.id.btn_gen_history).setOnClickListener(v -> {
            FastNavigator.startActivityFast(this, new Intent(this, QrHistoryActivity.class));
        });

        etMainInput = findViewById(R.id.et_gen_main_input);
        etWifiPassword = findViewById(R.id.et_wifi_password);
        layoutWifiInputs = findViewById(R.id.layout_wifi_inputs);
        layoutQuickPresets = findViewById(R.id.layout_quick_presets);
        ivGeneratedQr = findViewById(R.id.iv_generated_qr);
        tvInputSectionTitle = findViewById(R.id.tv_input_section_title);
        tvQrStats = findViewById(R.id.tv_qr_stats);

        tabUrl = findViewById(R.id.tab_type_url);
        tabText = findViewById(R.id.tab_type_text);
        tabWifi = findViewById(R.id.tab_type_wifi);
        tabSmali = findViewById(R.id.tab_type_smali);
        tabVCard = findViewById(R.id.tab_type_vcard);
        tabBarcode = findViewById(R.id.tab_type_barcode);

        tabUrl.setOnClickListener(v -> selectType(0));
        tabText.setOnClickListener(v -> selectType(1));
        tabWifi.setOnClickListener(v -> selectType(2));
        tabSmali.setOnClickListener(v -> selectType(3));
        tabVCard.setOnClickListener(v -> selectType(4));
        tabBarcode.setOnClickListener(v -> selectType(5));

        findViewById(R.id.btn_gen_paste).setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
                CharSequence text = cm.getPrimaryClip().getItemAt(0).getText();
                if (text != null) {
                    etMainInput.setText(text);
                    MorsalinToast.show(this, R.drawable.ic_content_copy, "Pasted", "Clipboard content loaded!");
                }
            }
        });

        findViewById(R.id.btn_gen_clear).setOnClickListener(v -> {
            etMainInput.setText("");
            if (etWifiPassword != null) etWifiPassword.setText("");
        });

        // WiFi Security Buttons
        findViewById(R.id.btn_wifi_sec_wpa).setOnClickListener(v -> {
            wifiSecurity = "WPA";
            Toast.makeText(this, "Security: WPA/WPA2", Toast.LENGTH_SHORT).show();
        });
        findViewById(R.id.btn_wifi_sec_wep).setOnClickListener(v -> {
            wifiSecurity = "WEP";
            Toast.makeText(this, "Security: WEP", Toast.LENGTH_SHORT).show();
        });
        findViewById(R.id.btn_wifi_sec_open).setOnClickListener(v -> {
            wifiSecurity = "nopass";
            Toast.makeText(this, "Security: Open (No Password)", Toast.LENGTH_SHORT).show();
        });

        // Quick Presets
        findViewById(R.id.btn_preset_telegram).setOnClickListener(v -> {
            etMainInput.setText("https://t.me/anonymous_modder_king");
            generateCurrent();
        });

        findViewById(R.id.btn_preset_smali_toast).setOnClickListener(v -> {
            selectType(3);
            etMainInput.setText("const-string v0, \"[Morsalin Mod Active]\"\nconst/4 v1, 0x1\ninvoke-static {p0, v0, v1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;\nmove-result-object v0\ninvoke-virtual {v0}, Landroid/widget/Toast;->show()V");
            generateCurrent();
        });

        findViewById(R.id.btn_preset_base64).setOnClickListener(v -> {
            selectType(1);
            String input = etMainInput.getText().toString();
            if (input.isEmpty()) input = "Morsalin Cyber Mod 2026";
            String b64 = android.util.Base64.encodeToString(input.getBytes(), android.util.Base64.NO_WRAP);
            etMainInput.setText(b64);
            generateCurrent();
        });

        // Colors
        findViewById(R.id.btn_color_cyan).setOnClickListener(v -> { selectedColor = 0xFF00E5FF; generateCurrent(); });
        findViewById(R.id.btn_color_emerald).setOnClickListener(v -> { selectedColor = 0xFF00FF88; generateCurrent(); });
        findViewById(R.id.btn_color_crimson).setOnClickListener(v -> { selectedColor = 0xFFFF1744; generateCurrent(); });
        findViewById(R.id.btn_color_gold).setOnClickListener(v -> { selectedColor = 0xFFFFD700; generateCurrent(); });
        findViewById(R.id.btn_color_white).setOnClickListener(v -> { selectedColor = 0xFFFFFFFF; generateCurrent(); });

        // Logo toggle
        btnToggleLogo = findViewById(R.id.btn_toggle_logo);
        btnToggleLogo.setOnClickListener(v -> {
            isLogoEnabled = !isLogoEnabled;
            btnToggleLogo.setText(isLogoEnabled ? "Center Logo: ON" : "Center Logo: OFF");
            generateCurrent();
        });

        // Style toggle
        btnToggleStyle = findViewById(R.id.btn_toggle_style);
        btnToggleStyle.setOnClickListener(v -> {
            if (selectedStyle == MorsalinQrGenerator.Style.ROUNDED_SQUARES) {
                selectedStyle = MorsalinQrGenerator.Style.CYBER_DOTS;
                btnToggleStyle.setText("Style: Dots");
            } else if (selectedStyle == MorsalinQrGenerator.Style.CYBER_DOTS) {
                selectedStyle = MorsalinQrGenerator.Style.CLASSIC_BLOCKS;
                btnToggleStyle.setText("Style: Classic");
            } else {
                selectedStyle = MorsalinQrGenerator.Style.ROUNDED_SQUARES;
                btnToggleStyle.setText("Style: Rounded");
            }
            generateCurrent();
        });

        // Generate button
        findViewById(R.id.btn_generate_qr_code).setOnClickListener(v -> generateCurrent());

        // Action buttons
        findViewById(R.id.btn_save_qr_image).setOnClickListener(v -> saveQrImage());
        findViewById(R.id.btn_share_qr_image).setOnClickListener(v -> shareQrImage());
        findViewById(R.id.btn_test_in_scanner).setOnClickListener(v -> testInScanner());
    }

    private void selectType(int type) {
        currentType = type;
        layoutWifiInputs.setVisibility(type == 2 ? View.VISIBLE : View.GONE);
        layoutQuickPresets.setVisibility(type == 5 ? View.GONE : View.VISIBLE);

        switch (type) {
            case 0:
                tvInputSectionTitle.setText("WEBSITE URL");
                etMainInput.setHint("https://t.me/anonymous_modder_king");
                if (etMainInput.getText().toString().isEmpty()) {
                    etMainInput.setText("https://t.me/anonymous_modder_king");
                }
                break;
            case 1:
                tvInputSectionTitle.setText("PLAIN TEXT OR NOTE");
                etMainInput.setHint("Type any message or note...");
                if (etMainInput.getText().toString().isEmpty()) {
                    etMainInput.setText("Morsalin XML Creator & Modding Tools 2026");
                }
                break;
            case 2:
                tvInputSectionTitle.setText("WIFI NETWORK SSID");
                etMainInput.setHint("WiFi Network Name (SSID)");
                if (etMainInput.getText().toString().isEmpty()) {
                    etMainInput.setText("CyberLab_5G");
                }
                break;
            case 3:
                tvInputSectionTitle.setText("SMALI CODE PAYLOAD");
                etMainInput.setHint(".method public static show()V\n...\n.end method");
                if (etMainInput.getText().toString().isEmpty()) {
                    etMainInput.setText("const-string v0, \"[Morsalin Mod Active]\"\ninvoke-static {p0, v0, 1}, Landroid/widget/Toast;->makeText(...)");
                }
                break;
            case 4:
                tvInputSectionTitle.setText("CONTACT / VCARD INFO");
                etMainInput.setHint("Name: Morsalin\nPhone: +8801700000000\nEmail: morsalin@dev.io");
                if (etMainInput.getText().toString().isEmpty()) {
                    etMainInput.setText("Morsalin Developer\n+8801700000000\nmorsalin@developer.bd");
                }
                break;
            case 5:
                tvInputSectionTitle.setText("1D BARCODE DATA");
                etMainInput.setHint("Enter alphanumeric barcode data (e.g. MOD-2026-X)");
                if (etMainInput.getText().toString().isEmpty()) {
                    etMainInput.setText("MORSALIN-MOD-2026");
                }
                break;
        }
    }

    private void generateCurrent() {
        String input = etMainInput.getText().toString().trim();
        String payload = input;

        if (currentType == 2) { // WiFi
            String pass = etWifiPassword != null ? etWifiPassword.getText().toString().trim() : "";
            payload = MorsalinQrGenerator.formatWifi(input, pass, wifiSecurity);
        } else if (currentType == 4) { // vCard
            String[] lines = input.split("\n");
            String name = lines.length > 0 ? lines[0] : "Contact";
            String phone = lines.length > 1 ? lines[1] : "";
            String email = lines.length > 2 ? lines[2] : "";
            payload = MorsalinQrGenerator.formatVCard(name, phone, email, "Morsalin Modding Team");
        }

        if (payload.isEmpty()) {
            payload = "https://t.me/anonymous_modder_king";
        }

        lastGeneratedContent = payload;

        Bitmap logo = null;
        if (isLogoEnabled && currentType != 5) {
            try {
                logo = BitmapFactory.decodeResource(getResources(), R.drawable.ic_launcher_foreground);
            } catch (Exception ignored) {}
        }

        if (currentType == 5) { // 1D Barcode
            currentGeneratedBitmap = MorsalinQrGenerator.generateBarcode(payload, 600, 200, selectedColor, selectedBgColor);
            tvQrStats.setText("CODE-128 BARCODE • " + payload.length() + " CHARS");
        } else {
            currentGeneratedBitmap = MorsalinQrGenerator.generateQrBitmap(
                    payload, 512, logo, selectedColor, selectedBgColor, selectedStyle
            );
            tvQrStats.setText("512x512 PX • LEVEL H • SCANNABLE");
        }

        if (currentGeneratedBitmap != null) {
            ivGeneratedQr.setImageBitmap(currentGeneratedBitmap);
            // Save to history
            QrHistoryManager.addEntry(this, payload, currentType == 5 ? "CODE_128" : "QR_CODE", getTypeName(currentType), true);
        }
    }

    private String getTypeName(int type) {
        switch (type) {
            case 0: return "URL";
            case 1: return "TEXT";
            case 2: return "WIFI";
            case 3: return "SMALI_CODE";
            case 4: return "CONTACT";
            case 5: return "BARCODE";
            default: return "QR_CODE";
        }
    }

    private void saveQrImage() {
        if (currentGeneratedBitmap == null) {
            Toast.makeText(this, "No QR generated to save.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            String filename = "QR_" + System.currentTimeMillis() + ".png";
            OutputStream fos;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, filename);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "image/png");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/MorsalinQR");
                Uri imageUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                fos = getContentResolver().openOutputStream(imageUri);
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "MorsalinQR");
                if (!dir.exists()) dir.mkdirs();
                File file = new File(dir, filename);
                fos = new FileOutputStream(file);
            }

            if (fos != null) {
                currentGeneratedBitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
                fos.close();
                MorsalinToast.show(this, R.drawable.ic_save, "QR Saved", "Image saved to Pictures/MorsalinQR!");
            }
        } catch (Exception e) {
            Toast.makeText(this, "Could not save image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void shareQrImage() {
        if (currentGeneratedBitmap == null) return;
        try {
            File cachePath = new File(getCacheDir(), "images");
            if (!cachePath.exists()) cachePath.mkdirs();
            File file = new File(cachePath, "shared_qr.png");
            FileOutputStream stream = new FileOutputStream(file);
            currentGeneratedBitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
            stream.close();

            Uri contentUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
            if (contentUri != null) {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                shareIntent.setDataAndType(contentUri, getContentResolver().getType(contentUri));
                shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
                shareIntent.setType("image/png");
                startActivity(Intent.createChooser(shareIntent, "Share QR Code"));
            }
        } catch (Exception e) {
            Toast.makeText(this, "Could not share image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void testInScanner() {
        if (lastGeneratedContent == null || lastGeneratedContent.isEmpty()) return;
        Intent intent = new Intent(this, QrScannerActivity.class);
        intent.putExtra("EXTRA_TEST_PAYLOAD", lastGeneratedContent);
        FastNavigator.startActivityFast(this, intent);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        TransitionAnimationManager.applyBackward(this);
    }
}
