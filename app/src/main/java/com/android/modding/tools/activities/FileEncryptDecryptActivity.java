package com.android.modding.tools.activities;

import com.android.modding.tools.R;
import com.android.modding.tools.helpers.ConversionAnimationView;
import com.android.modding.tools.helpers.FileExporter;
import com.android.modding.tools.helpers.GeneratedPackageExporter;
import com.android.modding.tools.helpers.GlobalTouchParticleManager;
import com.android.modding.tools.helpers.MorsalinToast;
import com.android.modding.tools.helpers.TransitionAnimationManager;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class FileEncryptDecryptActivity extends AppCompatActivity {

    private static final byte[] MENC_MAGIC = new byte[]{'M', 'E', 'N', 'C', 0x01};

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private View cardFileInfo;
    private TextView tvFileName;
    private TextView tvFileMeta;
    private EditText etKey;

    private LinearLayout layoutAnimPanel;
    private TextView tvAnimStatus;
    private ConversionAnimationView viewAnim;

    private View cardResult;
    private TextView tvResultBadge;
    private TextView tvResultInfo;

    private byte[] loadedBytes = null;
    private String loadedFileName = "payload.bin";

    private byte[] resultBytes = null;
    private String resultFileName = "output.menc";

    private ActivityResultLauncher<String> filePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_file_encrypt_decrypt);

        GlobalTouchParticleManager.attach(this);
        initLauncher();
        initViews();
    }

    private void initLauncher() {
        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        handlePickedUri(uri);
                    }
                }
        );
    }

    private void initViews() {
        findViewById(R.id.btn_fed_back).setOnClickListener(v -> {
            finish();
            TransitionAnimationManager.applyBackward(this);
        });

        findViewById(R.id.btn_fed_reset).setOnClickListener(v -> clearAll());

        findViewById(R.id.btn_fed_pick_file).setOnClickListener(v -> {
            try {
                filePickerLauncher.launch("*/*");
            } catch (Exception e) {
                MorsalinToast.show(this, R.drawable.ic_folder_open, "File Picker", "Please select file via system manager.");
            }
        });

        cardFileInfo = findViewById(R.id.card_fed_file_info);
        tvFileName = findViewById(R.id.tv_fed_file_name);
        tvFileMeta = findViewById(R.id.tv_fed_file_meta);
        etKey = findViewById(R.id.et_fed_key);

        Button btnRandKey = findViewById(R.id.btn_fed_rand_key);
        if (btnRandKey != null) {
            btnRandKey.setOnClickListener(v -> generateRandomKey());
        }

        findViewById(R.id.btn_fed_encrypt).setOnClickListener(v -> processFileCrypto(true));
        findViewById(R.id.btn_fed_decrypt).setOnClickListener(v -> processFileCrypto(false));

        layoutAnimPanel = findViewById(R.id.layout_fed_anim_panel);
        tvAnimStatus = findViewById(R.id.tv_fed_anim_status);
        viewAnim = findViewById(R.id.view_fed_anim);

        cardResult = findViewById(R.id.card_fed_result);
        tvResultBadge = findViewById(R.id.tv_fed_result_badge);
        tvResultInfo = findViewById(R.id.tv_fed_result_info);

        findViewById(R.id.btn_fed_save).setOnClickListener(v -> saveResult());
        findViewById(R.id.btn_fed_share).setOnClickListener(v -> shareResult());
    }

    private void generateRandomKey() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%&*";
        StringBuilder sb = new StringBuilder();
        Random rnd = new SecureRandom();
        for (int i = 0; i < 16; i++) {
            sb.append(chars.charAt(rnd.nextInt(chars.length())));
        }
        String key = sb.toString();
        etKey.setText(key);
        MorsalinToast.show(this, R.drawable.ic_crypto_key, "Random Key Generated", "Secure 16-character key set!");
    }

    private void handlePickedUri(Uri uri) {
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

                InputStream is = getContentResolver().openInputStream(uri);
                if (is == null) throw new IllegalStateException("Cannot read file stream.");

                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                byte[] temp = new byte[8192];
                int read;
                while ((read = is.read(temp)) != -1) {
                    buffer.write(temp, 0, read);
                }
                is.close();

                loadedBytes = buffer.toByteArray();
                loadedFileName = name;
                final String finalName = name;
                final long finalSize = loadedBytes.length;

                boolean isEnc = isMencPayload(loadedBytes);

                mainHandler.post(() -> {
                    cardFileInfo.setVisibility(View.VISIBLE);
                    tvFileName.setText(finalName);
                    tvFileMeta.setText("Size: " + formatFileSize(finalSize) + " • "
                            + (isEnc ? "🔒 Morsalin Encrypted Container (.menc)" : "📄 Plain Binary File"));
                    MorsalinToast.show(this, R.drawable.ic_folder_open, "File Loaded",
                            finalName + " (" + formatFileSize(finalSize) + ")");
                });

            } catch (Exception e) {
                mainHandler.post(() -> MorsalinToast.show(this, R.drawable.ic_refresh_reset, "Load Failed", e.getMessage()));
            }
        });
    }

    private boolean isMencPayload(byte[] bytes) {
        if (bytes == null || bytes.length < MENC_MAGIC.length) return false;
        for (int i = 0; i < MENC_MAGIC.length; i++) {
            if (bytes[i] != MENC_MAGIC[i]) return false;
        }
        return true;
    }

    private void processFileCrypto(boolean encrypt) {
        if (loadedBytes == null || loadedBytes.length == 0) {
            MorsalinToast.show(this, R.drawable.ic_folder_open, "No File", "Please choose a file to process first.");
            return;
        }

        String key = etKey.getText().toString();
        if (key.isEmpty()) key = "Morsalin2026";

        layoutAnimPanel.setVisibility(View.VISIBLE);
        cardResult.setVisibility(View.GONE);
        tvAnimStatus.setText(encrypt ? "Encrypting file with AES-256..." : "Decrypting file payload...");

        final String finalKey = key;
        executor.execute(() -> {
            try {
                if (encrypt) {
                    resultBytes = encryptFile(loadedBytes, finalKey, loadedFileName);
                    resultFileName = loadedFileName + ".menc";
                } else {
                    DecryptedFile df = decryptFile(loadedBytes, finalKey);
                    resultBytes = df.data;
                    resultFileName = df.originalName;
                }

                mainHandler.post(() -> {
                    layoutAnimPanel.setVisibility(View.GONE);
                    cardResult.setVisibility(View.VISIBLE);
                    tvResultBadge.setText(encrypt ? "RESULT: ENCRYPTED (.menc)" : "RESULT: DECRYPTED FILE");
                    tvResultBadge.setTextColor(Color.WHITE);
                    tvResultInfo.setText("File: " + resultFileName + " • Size: " + formatFileSize(resultBytes.length));

                    MorsalinToast.show(this, R.drawable.ic_code_convert,
                            encrypt ? "File Encrypted!" : "File Decrypted!",
                            resultFileName + " ready to save or share.");
                });

            } catch (Exception e) {
                mainHandler.post(() -> {
                    layoutAnimPanel.setVisibility(View.GONE);
                    String msg = e.getMessage();
                    if (msg == null || msg.contains("bad padding") || msg.contains("WRONG_FINAL_BLOCK_LENGTH")) {
                        msg = "Incorrect security key or corrupted .menc container.";
                    }
                    MorsalinToast.show(this, R.drawable.ic_refresh_reset,
                            (encrypt ? "Encryption Failed" : "Decryption Failed"), msg);
                });
            }
        });
    }

    private byte[] encryptFile(byte[] plainData, String keyStr, String originalName) throws Exception {
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] keyBytes = sha.digest(keyStr.getBytes(StandardCharsets.UTF_8));
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");

        byte[] iv = new byte[16];
        new SecureRandom().nextBytes(iv);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);

        byte[] nameBytes = originalName.getBytes(StandardCharsets.UTF_8);
        byte[] encCipher = cipher.doFinal(plainData);

        // Layout: [MAGIC 5B][NAME_LEN 2B][ORIGINAL_NAME][IV 16B][CIPHER_BYTES]
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(MENC_MAGIC);
        out.write((nameBytes.length >> 8) & 0xFF);
        out.write(nameBytes.length & 0xFF);
        out.write(nameBytes);
        out.write(iv);
        out.write(encCipher);

        return out.toByteArray();
    }

    private static class DecryptedFile {
        String originalName;
        byte[] data;
    }

    private DecryptedFile decryptFile(byte[] mencBytes, String keyStr) throws Exception {
        if (!isMencPayload(mencBytes)) {
            // Raw fallback AES decryption without MENC header
            return decryptRawFallback(mencBytes, keyStr);
        }

        int offset = MENC_MAGIC.length;
        if (mencBytes.length < offset + 2) throw new IllegalArgumentException("Container corrupted.");

        int nameLen = ((mencBytes[offset] & 0xFF) << 8) | (mencBytes[offset + 1] & 0xFF);
        offset += 2;

        if (mencBytes.length < offset + nameLen + 16) throw new IllegalArgumentException("Container corrupted.");
        String originalName = new String(mencBytes, offset, nameLen, StandardCharsets.UTF_8);
        offset += nameLen;

        byte[] iv = Arrays.copyOfRange(mencBytes, offset, offset + 16);
        offset += 16;

        byte[] cipherBytes = Arrays.copyOfRange(mencBytes, offset, mencBytes.length);

        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] keyBytes = sha.digest(keyStr.getBytes(StandardCharsets.UTF_8));
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
        byte[] plainBytes = cipher.doFinal(cipherBytes);

        DecryptedFile df = new DecryptedFile();
        df.originalName = originalName.isEmpty() ? "decrypted_file.bin" : originalName;
        df.data = plainBytes;
        return df;
    }

    private DecryptedFile decryptRawFallback(byte[] cipherBytes, String keyStr) throws Exception {
        if (cipherBytes.length < 17) throw new IllegalArgumentException("Payload too short for AES payload.");

        byte[] iv = Arrays.copyOfRange(cipherBytes, 0, 16);
        byte[] body = Arrays.copyOfRange(cipherBytes, 16, cipherBytes.length);

        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] keyBytes = sha.digest(keyStr.getBytes(StandardCharsets.UTF_8));
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
        byte[] plainBytes = cipher.doFinal(body);

        DecryptedFile df = new DecryptedFile();
        df.originalName = loadedFileName.endsWith(".menc")
                ? loadedFileName.substring(0, loadedFileName.length() - 5) : "decrypted_" + loadedFileName;
        df.data = plainBytes;
        return df;
    }

    private void saveResult() {
        if (resultBytes == null || resultBytes.length == 0) return;
        FileExporter.ExportResult res = GeneratedPackageExporter.saveSingleFileToDownloads(
                this, "MorsalinXML/Encrypted", resultFileName, "application/octet-stream", resultBytes);
        MorsalinToast.show(this, R.drawable.ic_download,
                res.success ? "File Saved" : "Save Warning", res.message);
    }

    private void shareResult() {
        if (resultBytes == null || resultBytes.length == 0) return;
        try {
            File cacheDir = new File(getCacheDir(), "shared_crypto");
            if (!cacheDir.exists()) cacheDir.mkdirs();
            File shareFile = new File(cacheDir, resultFileName);
            try (FileOutputStream fos = new FileOutputStream(shareFile)) {
                fos.write(resultBytes);
            }
            Uri contentUri = androidx.core.content.FileProvider.getUriForFile(
                    this, getPackageName() + ".fileprovider", shareFile);

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/octet-stream");
            shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(shareIntent, "Share Crypto File via"));
        } catch (Exception e) {
            MorsalinToast.show(this, R.drawable.ic_share, "Share Failed", e.getMessage());
        }
    }

    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format(java.util.Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(java.util.Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
    }

    private void clearAll() {
        loadedBytes = null;
        resultBytes = null;
        cardFileInfo.setVisibility(View.GONE);
        cardResult.setVisibility(View.GONE);
        layoutAnimPanel.setVisibility(View.GONE);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        TransitionAnimationManager.applyBackward(this);
    }
}
