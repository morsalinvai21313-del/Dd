package com.android.modding.tools.activities;

import com.android.modding.tools.R;
import com.android.modding.tools.helpers.GlobalTouchParticleManager;
import com.android.modding.tools.helpers.MorsalinToast;
import com.android.modding.tools.helpers.TransitionAnimationManager;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.CRC32;

public class HashCalculatorActivity extends AppCompatActivity {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private boolean isFileMode = false;

    private Button btnModeText, btnModeFile;
    private View cardTextInput, cardFileInput;
    private EditText etInput;
    private TextView tvFileInfo;
    private EditText etVerify;
    private TextView tvVerifyResult;

    private TextView tvHashMd5, tvHashSha1, tvHashSha256, tvHashCrc32;

    private ActivityResultLauncher<String> filePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hash_calculator);

        GlobalTouchParticleManager.attach(this);
        initLauncher();
        initViews();
        recalculateTextHashes();
    }

    private void initLauncher() {
        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        calculateFileHashes(uri);
                    }
                }
        );
    }

    private void initViews() {
        findViewById(R.id.btn_hc_back).setOnClickListener(v -> {
            finish();
            TransitionAnimationManager.applyBackward(this);
        });

        findViewById(R.id.btn_hc_reset).setOnClickListener(v -> clearAll());

        btnModeText = findViewById(R.id.btn_hc_mode_text);
        btnModeFile = findViewById(R.id.btn_hc_mode_file);

        cardTextInput = findViewById(R.id.card_hc_text_input);
        cardFileInput = findViewById(R.id.card_hc_file_input);

        etInput = findViewById(R.id.et_hc_input);
        tvFileInfo = findViewById(R.id.tv_hc_file_info);
        etVerify = findViewById(R.id.et_hc_verify);
        tvVerifyResult = findViewById(R.id.tv_hc_verify_result);

        tvHashMd5 = findViewById(R.id.tv_hash_md5);
        tvHashSha1 = findViewById(R.id.tv_hash_sha1);
        tvHashSha256 = findViewById(R.id.tv_hash_sha256);
        tvHashCrc32 = findViewById(R.id.tv_hash_crc32);

        btnModeText.setOnClickListener(v -> setMode(false));
        btnModeFile.setOnClickListener(v -> setMode(true));

        findViewById(R.id.btn_hc_pick_file).setOnClickListener(v -> {
            try {
                filePickerLauncher.launch("*/*");
            } catch (Exception e) {
                MorsalinToast.show(this, R.drawable.ic_folder_open, "File Picker", "Please select file via system manager.");
            }
        });

        if (etInput != null) {
            etInput.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable s) {
                    if (!isFileMode) recalculateTextHashes();
                }
            });
        }

        if (etVerify != null) {
            etVerify.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable s) {
                    checkHashMatch();
                }
            });
        }

        findViewById(R.id.btn_copy_md5).setOnClickListener(v -> copyHash("MD5", tvHashMd5.getText().toString()));
        findViewById(R.id.btn_copy_sha1).setOnClickListener(v -> copyHash("SHA-1", tvHashSha1.getText().toString()));
        findViewById(R.id.btn_copy_sha256).setOnClickListener(v -> copyHash("SHA-256", tvHashSha256.getText().toString()));
        findViewById(R.id.btn_copy_crc32).setOnClickListener(v -> copyHash("CRC-32", tvHashCrc32.getText().toString()));
    }

    private void setMode(boolean fileMode) {
        isFileMode = fileMode;
        btnModeText.setAlpha(fileMode ? 0.55f : 1.0f);
        btnModeFile.setAlpha(fileMode ? 1.0f : 0.55f);
        cardTextInput.setVisibility(fileMode ? View.GONE : View.VISIBLE);
        cardFileInput.setVisibility(fileMode ? View.VISIBLE : View.GONE);

        if (!fileMode) {
            recalculateTextHashes();
        }
    }

    private void recalculateTextHashes() {
        String s = etInput != null ? etInput.getText().toString() : "";
        byte[] bytes = s.getBytes(StandardCharsets.UTF_8);

        String md5 = hashBytes("MD5", bytes);
        String sha1 = hashBytes("SHA-1", bytes);
        String sha256 = hashBytes("SHA-256", bytes);

        CRC32 crc = new CRC32();
        crc.update(bytes);
        String crc32 = String.format("%08x", crc.getValue());

        tvHashMd5.setText(md5);
        tvHashSha1.setText(sha1);
        tvHashSha256.setText(sha256);
        tvHashCrc32.setText(crc32);

        checkHashMatch();
    }

    private void calculateFileHashes(Uri uri) {
        tvFileInfo.setText("Calculating checksums for file...");
        executor.execute(() -> {
            try {
                String name = "selected_file";
                long size = -1;
                try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                    if (cursor != null && cursor.moveToFirst()) {
                        int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                        int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);
                        if (nameIndex != -1) name = cursor.getString(nameIndex);
                        if (sizeIndex != -1) size = cursor.getLong(sizeIndex);
                    }
                } catch (Exception ignored) {}

                MessageDigest md5Digest = MessageDigest.getInstance("MD5");
                MessageDigest sha1Digest = MessageDigest.getInstance("SHA-1");
                MessageDigest sha256Digest = MessageDigest.getInstance("SHA-256");
                CRC32 crc = new CRC32();

                InputStream is = getContentResolver().openInputStream(uri);
                if (is == null) throw new IllegalStateException("Failed to open file stream.");

                byte[] buffer = new byte[16384];
                int read;
                long totalRead = 0;
                while ((read = is.read(buffer)) != -1) {
                    md5Digest.update(buffer, 0, read);
                    sha1Digest.update(buffer, 0, read);
                    sha256Digest.update(buffer, 0, read);
                    crc.update(buffer, 0, read);
                    totalRead += read;
                }
                is.close();

                final String md5 = bytesToHex(md5Digest.digest());
                final String sha1 = bytesToHex(sha1Digest.digest());
                final String sha256 = bytesToHex(sha256Digest.digest());
                final String crc32 = String.format("%08x", crc.getValue());

                final String finalName = name;
                final String finalInfo = "File: " + finalName + " (" + formatFileSize(totalRead) + ")";

                mainHandler.post(() -> {
                    tvFileInfo.setText(finalInfo);
                    tvHashMd5.setText(md5);
                    tvHashSha1.setText(sha1);
                    tvHashSha256.setText(sha256);
                    tvHashCrc32.setText(crc32);
                    checkHashMatch();
                    MorsalinToast.show(this, R.drawable.ic_crypto_hash, "Hashes Computed", finalName);
                });

            } catch (Exception e) {
                mainHandler.post(() -> {
                    tvFileInfo.setText("Calculation error: " + e.getMessage());
                    MorsalinToast.show(this, R.drawable.ic_refresh_reset, "Hash Error", e.getMessage());
                });
            }
        });
    }

    private void checkHashMatch() {
        if (etVerify == null || tvVerifyResult == null) return;
        String expected = etVerify.getText().toString().trim().toLowerCase();
        if (expected.isEmpty()) {
            tvVerifyResult.setText("Enter or paste hash above to auto-verify");
            return;
        }

        String md5 = tvHashMd5.getText().toString().toLowerCase();
        String sha1 = tvHashSha1.getText().toString().toLowerCase();
        String sha256 = tvHashSha256.getText().toString().toLowerCase();
        String crc32 = tvHashCrc32.getText().toString().toLowerCase();

        if (expected.equals(md5)) {
            tvVerifyResult.setText("✅ MATCH CONFIRMED: Identical to MD5 Checksum");
        } else if (expected.equals(sha1)) {
            tvVerifyResult.setText("✅ MATCH CONFIRMED: Identical to SHA-1 Checksum");
        } else if (expected.equals(sha256)) {
            tvVerifyResult.setText("✅ MATCH CONFIRMED: Identical to SHA-256 Checksum");
        } else if (expected.equals(crc32)) {
            tvVerifyResult.setText("✅ MATCH CONFIRMED: Identical to CRC-32 Checksum");
        } else {
            tvVerifyResult.setText("❌ NO MATCH DETECTED: Hash does not match any current checksum");
        }
    }

    private String hashBytes(String algorithm, byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance(algorithm);
            return bytesToHex(md.digest(data));
        } catch (Exception e) {
            return "Error";
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private void copyHash(String label, String value) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText(label, value));
            MorsalinToast.show(this, R.drawable.ic_content_copy, label + " Copied", value);
        }
    }

    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format(java.util.Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(java.util.Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
    }

    private void clearAll() {
        if (etInput != null) etInput.setText("");
        if (etVerify != null) etVerify.setText("");
        if (tvFileInfo != null) tvFileInfo.setText("No file selected yet.");
        recalculateTextHashes();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        TransitionAnimationManager.applyBackward(this);
    }
}
