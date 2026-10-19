package com.android.modding.tools.activities;

import com.android.modding.tools.R;
import com.android.modding.tools.helpers.FileExporter;
import com.android.modding.tools.helpers.GeneratedPackageExporter;
import com.android.modding.tools.helpers.GlobalTouchParticleManager;
import com.android.modding.tools.helpers.MorsalinToast;
import com.android.modding.tools.helpers.TransitionAnimationManager;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.View;
import android.net.Uri;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Random;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.DESedeKeySpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class TextEncryptDecryptActivity extends AppCompatActivity {

    public static final int ALGO_AES = 0;
    public static final int ALGO_DES = 1;
    public static final int ALGO_3DES = 2;
    public static final int ALGO_XOR = 3;
    public static final int ALGO_BASE64 = 4;
    public static final int ALGO_HEX = 5;
    public static final int ALGO_BINARY = 6;
    public static final int ALGO_ROT13 = 7;
    public static final int ALGO_URL = 8;
    public static final int ALGO_HASH = 9;

    private int currentAlgo = ALGO_AES;

    private EditText etInput;
    private TextView tvInputCounter;
    private EditText etKey;
    private TextView tvKeyLabel;
    private ImageButton btnToggleKeyVis;
    private boolean isKeyVisible = false;

    private Button btnAlgoAes, btnAlgoDes, btnAlgo3Des, btnAlgoXor;
    private Button btnAlgoBase64, btnAlgoHex, btnAlgoBinary, btnAlgoRot13, btnAlgoUrl, btnAlgoHash;

    private View cardResult;
    private TextView tvResultBadge;
    private TextView tvResultStats;
    private EditText etOutput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_text_encrypt_decrypt);

        GlobalTouchParticleManager.attach(this);
        initViews();
        updateAlgoButtons();

        String initialText = getIntent().getStringExtra("EXTRA_INPUT_TEXT");
        if (initialText != null && !initialText.isEmpty() && etInput != null) {
            etInput.setText(initialText);
        }
    }

    private void initViews() {
        findViewById(R.id.btn_ted_back).setOnClickListener(v -> {
            finish();
            TransitionAnimationManager.applyBackward(this);
        });

        findViewById(R.id.btn_ted_reset).setOnClickListener(v -> clearAll());

        etInput = findViewById(R.id.et_ted_input);
        tvInputCounter = findViewById(R.id.tv_ted_input_counter);
        etKey = findViewById(R.id.et_ted_key);
        tvKeyLabel = findViewById(R.id.tv_ted_key_label);
        btnToggleKeyVis = findViewById(R.id.btn_ted_toggle_key_vis);

        if (etInput != null) {
            etInput.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable s) {
                    updateInputCounter();
                }
            });
        }

        // Paste button
        Button btnPaste = findViewById(R.id.btn_ted_paste);
        if (btnPaste != null) {
            btnPaste.setOnClickListener(v -> pasteFromClipboard());
        }

        // Sample button
        Button btnSample = findViewById(R.id.btn_ted_sample_text);
        if (btnSample != null) {
            btnSample.setOnClickListener(v -> loadSampleText());
        }

        // Swap button
        Button btnSwap = findViewById(R.id.btn_ted_swap);
        if (btnSwap != null) {
            btnSwap.setOnClickListener(v -> swapInputOutput());
        }

        // Random Key button
        Button btnRandKey = findViewById(R.id.btn_ted_rand_key);
        if (btnRandKey != null) {
            btnRandKey.setOnClickListener(v -> generateRandomKey());
        }

        // Key visibility toggle
        if (btnToggleKeyVis != null) {
            btnToggleKeyVis.setOnClickListener(v -> toggleKeyVisibility());
        }

        // Algorithm buttons
        btnAlgoAes = findViewById(R.id.btn_algo_aes);
        btnAlgoDes = findViewById(R.id.btn_algo_des);
        btnAlgo3Des = findViewById(R.id.btn_algo_3des);
        btnAlgoXor = findViewById(R.id.btn_algo_xor);
        btnAlgoBase64 = findViewById(R.id.btn_algo_base64);
        btnAlgoHex = findViewById(R.id.btn_algo_hex);
        btnAlgoBinary = findViewById(R.id.btn_algo_binary);
        btnAlgoRot13 = findViewById(R.id.btn_algo_rot13);
        btnAlgoUrl = findViewById(R.id.btn_algo_url);
        btnAlgoHash = findViewById(R.id.btn_algo_hash);

        btnAlgoAes.setOnClickListener(v -> selectAlgo(ALGO_AES));
        btnAlgoDes.setOnClickListener(v -> selectAlgo(ALGO_DES));
        btnAlgo3Des.setOnClickListener(v -> selectAlgo(ALGO_3DES));
        btnAlgoXor.setOnClickListener(v -> selectAlgo(ALGO_XOR));
        btnAlgoBase64.setOnClickListener(v -> selectAlgo(ALGO_BASE64));
        btnAlgoHex.setOnClickListener(v -> selectAlgo(ALGO_HEX));
        btnAlgoBinary.setOnClickListener(v -> selectAlgo(ALGO_BINARY));
        btnAlgoRot13.setOnClickListener(v -> selectAlgo(ALGO_ROT13));
        btnAlgoUrl.setOnClickListener(v -> selectAlgo(ALGO_URL));
        btnAlgoHash.setOnClickListener(v -> selectAlgo(ALGO_HASH));

        findViewById(R.id.btn_ted_encrypt).setOnClickListener(v -> processCrypto(true));
        findViewById(R.id.btn_ted_decrypt).setOnClickListener(v -> processCrypto(false));

        cardResult = findViewById(R.id.card_ted_result);
        tvResultBadge = findViewById(R.id.tv_ted_result_badge);
        tvResultStats = findViewById(R.id.tv_ted_result_stats);
        etOutput = findViewById(R.id.et_ted_output);

        findViewById(R.id.btn_ted_copy).setOnClickListener(v -> copyResult());
        findViewById(R.id.btn_ted_share).setOnClickListener(v -> shareResult());
        findViewById(R.id.btn_ted_save).setOnClickListener(v -> saveResult());
    }

    private void updateInputCounter() {
        if (etInput == null || tvInputCounter == null) return;
        String s = etInput.getText().toString();
        byte[] b = s.getBytes(StandardCharsets.UTF_8);
        tvInputCounter.setText(s.length() + " chars • " + b.length + " bytes");
    }

    private void selectAlgo(int algo) {
        currentAlgo = algo;
        updateAlgoButtons();
        if (currentAlgo == ALGO_BASE64 || currentAlgo == ALGO_HEX || currentAlgo == ALGO_BINARY
                || currentAlgo == ALGO_ROT13 || currentAlgo == ALGO_URL || currentAlgo == ALGO_HASH) {
            tvKeyLabel.setText("KEY NOT REQUIRED FOR THIS ALGORITHM");
            etKey.setAlpha(0.4f);
            etKey.setEnabled(false);
        } else {
            tvKeyLabel.setText("SECURITY KEY / SECRET PASSPHRASE");
            etKey.setAlpha(1.0f);
            etKey.setEnabled(true);
        }
    }

    private void updateAlgoButtons() {
        styleAlgoBtn(btnAlgoAes, currentAlgo == ALGO_AES);
        styleAlgoBtn(btnAlgoDes, currentAlgo == ALGO_DES);
        styleAlgoBtn(btnAlgo3Des, currentAlgo == ALGO_3DES);
        styleAlgoBtn(btnAlgoXor, currentAlgo == ALGO_XOR);
        styleAlgoBtn(btnAlgoBase64, currentAlgo == ALGO_BASE64);
        styleAlgoBtn(btnAlgoHex, currentAlgo == ALGO_HEX);
        styleAlgoBtn(btnAlgoBinary, currentAlgo == ALGO_BINARY);
        styleAlgoBtn(btnAlgoRot13, currentAlgo == ALGO_ROT13);
        styleAlgoBtn(btnAlgoUrl, currentAlgo == ALGO_URL);
        styleAlgoBtn(btnAlgoHash, currentAlgo == ALGO_HASH);
    }

    private void styleAlgoBtn(Button btn, boolean selected) {
        if (btn == null) return;
        btn.setBackgroundResource(R.drawable.morsalin_button_bg);
        btn.setTextColor(Color.WHITE);
        btn.setAlpha(selected ? 1.0f : 0.55f);
    }

    private void toggleKeyVisibility() {
        isKeyVisible = !isKeyVisible;
        if (etKey != null) {
            if (isKeyVisible) {
                etKey.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            } else {
                etKey.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            }
            etKey.setSelection(etKey.getText().length());
        }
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

    private void pasteFromClipboard() {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
            CharSequence text = cm.getPrimaryClip().getItemAt(0).getText();
            if (text != null && text.length() > 0) {
                etInput.setText(text);
                MorsalinToast.show(this, R.drawable.ic_content_copy, "Pasted", "Payload loaded from clipboard!");
                return;
            }
        }
        MorsalinToast.show(this, R.drawable.ic_refresh_reset, "Clipboard Empty", "No text found in clipboard.");
    }

    private void swapInputOutput() {
        if (etOutput == null || etInput == null) return;
        String out = etOutput.getText().toString();
        if (out.isEmpty()) {
            MorsalinToast.show(this, R.drawable.ic_swap, "Nothing to Swap", "Please run encryption/decryption first.");
            return;
        }
        etInput.setText(out);
        MorsalinToast.show(this, R.drawable.ic_swap, "Swapped ⇄", "Output moved to input for instant test!");
    }

    private void processCrypto(boolean encrypt) {
        String text = etInput.getText().toString();
        if (text.isEmpty()) {
            MorsalinToast.show(this, R.drawable.ic_code_convert, "Empty Input", "Please enter text payload first.");
            return;
        }

        String key = etKey.getText().toString();
        if (key.isEmpty()) key = "Morsalin2026";

        try {
            String result;
            String algoName;

            switch (currentAlgo) {
                case ALGO_AES:
                    algoName = "AES-256";
                    result = encrypt ? encryptAes(text, key) : decryptAes(text, key);
                    break;
                case ALGO_DES:
                    algoName = "DES";
                    result = encrypt ? encryptDes(text, key) : decryptDes(text, key);
                    break;
                case ALGO_3DES:
                    algoName = "Triple-DES";
                    result = encrypt ? encrypt3Des(text, key) : decrypt3Des(text, key);
                    break;
                case ALGO_XOR:
                    algoName = "XOR";
                    result = xorCipher(text, key);
                    break;
                case ALGO_BASE64:
                    algoName = "Base64";
                    result = encrypt ? Base64.encodeToString(text.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP)
                            : new String(Base64.decode(text.trim(), Base64.DEFAULT), StandardCharsets.UTF_8);
                    break;
                case ALGO_HEX:
                    algoName = "Hex";
                    result = encrypt ? bytesToHex(text.getBytes(StandardCharsets.UTF_8))
                            : new String(hexToBytes(text.trim()), StandardCharsets.UTF_8);
                    break;
                case ALGO_BINARY:
                    algoName = "Binary (8-bit)";
                    result = encrypt ? textToBinary(text) : binaryToText(text);
                    break;
                case ALGO_ROT13:
                    algoName = "ROT-13";
                    result = rot13(text);
                    break;
                case ALGO_URL:
                    algoName = "URL Encode";
                    result = encrypt ? URLEncoder.encode(text, "UTF-8") : URLDecoder.decode(text, "UTF-8");
                    break;
                case ALGO_HASH:
                default:
                    algoName = "Hashes";
                    if (!encrypt) {
                        MorsalinToast.show(this, R.drawable.ic_crypto_hash, "One-Way Hash", "Cryptographic hashes cannot be decrypted.");
                        return;
                    }
                    result = generateAllHashes(text);
                    break;
            }

            cardResult.setVisibility(View.VISIBLE);
            tvResultBadge.setText(encrypt ? "RESULT: ENCRYPTED" : "RESULT: DECRYPTED");
            tvResultBadge.setTextColor(Color.WHITE);
            tvResultStats.setText(algoName + " • " + result.length() + " chars • " + result.getBytes(StandardCharsets.UTF_8).length + " B");
            etOutput.setText(result);

            MorsalinToast.show(this, R.drawable.ic_code_convert,
                    encrypt ? "Encrypted Successfully!" : "Decrypted Successfully!",
                    algoName + " processing completed.");

        } catch (Exception e) {
            String errorMsg = e.getMessage();
            if (errorMsg != null && (errorMsg.contains("WRONG_FINAL_BLOCK_LENGTH") || errorMsg.contains("bad padding") || errorMsg.contains("Pad block corrupted"))) {
                errorMsg = "Incorrect security key or corrupt encrypted payload.";
            } else if (errorMsg != null && errorMsg.contains("bad base-64")) {
                errorMsg = "Input is not valid Base64 encoded text.";
            } else if (errorMsg == null || errorMsg.isEmpty()) {
                errorMsg = "Check passphrase key & matching algorithm.";
            }
            MorsalinToast.show(this, R.drawable.ic_refresh_reset,
                    (encrypt ? "Encryption Failed" : "Decryption Failed"), errorMsg);
        }
    }

    private void loadSampleText() {
        if (etInput == null) return;
        String sample = "Hello World! Confidential security payload built with Morsalin XML Creator 2026.";
        etInput.setText(sample);
        if (etKey != null && etKey.getText().toString().isEmpty()) {
            etKey.setText("Morsalin2026");
        }
        MorsalinToast.show(this, R.drawable.ic_cat_layout, "Sample Loaded", "Sample text ready to test!");
    }

    // ==========================================
    // CRYPTO ALGORITHMS IMPLEMENTATION
    // ==========================================

    private String encryptAes(String plainText, String keyStr) throws Exception {
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] keyBytes = sha.digest(keyStr.getBytes(StandardCharsets.UTF_8));
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");

        byte[] iv = new byte[16];
        new SecureRandom().nextBytes(iv);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);
        byte[] cipherBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

        byte[] combined = new byte[iv.length + cipherBytes.length];
        System.arraycopy(iv, 0, combined, 0, iv.length);
        System.arraycopy(cipherBytes, 0, combined, iv.length, cipherBytes.length);

        return Base64.encodeToString(combined, Base64.NO_WRAP);
    }

    private String decryptAes(String cipherText, String keyStr) throws Exception {
        byte[] combined = Base64.decode(cipherText.trim(), Base64.DEFAULT);
        if (combined.length < 17) throw new IllegalArgumentException("Invalid encrypted payload.");

        byte[] iv = Arrays.copyOfRange(combined, 0, 16);
        byte[] cipherBytes = Arrays.copyOfRange(combined, 16, combined.length);

        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] keyBytes = sha.digest(keyStr.getBytes(StandardCharsets.UTF_8));
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
        byte[] plainBytes = cipher.doFinal(cipherBytes);

        return new String(plainBytes, StandardCharsets.UTF_8);
    }

    private String encryptDes(String plainText, String keyStr) throws Exception {
        byte[] keyBytes = Arrays.copyOf(MessageDigest.getInstance("MD5").digest(keyStr.getBytes(StandardCharsets.UTF_8)), 8);
        DESKeySpec keySpec = new DESKeySpec(keyBytes);
        SecretKey key = SecretKeyFactory.getInstance("DES").generateSecret(keySpec);
        Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] enc = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        return Base64.encodeToString(enc, Base64.NO_WRAP);
    }

    private String decryptDes(String cipherText, String keyStr) throws Exception {
        byte[] keyBytes = Arrays.copyOf(MessageDigest.getInstance("MD5").digest(keyStr.getBytes(StandardCharsets.UTF_8)), 8);
        DESKeySpec keySpec = new DESKeySpec(keyBytes);
        SecretKey key = SecretKeyFactory.getInstance("DES").generateSecret(keySpec);
        Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] dec = cipher.doFinal(Base64.decode(cipherText.trim(), Base64.DEFAULT));
        return new String(dec, StandardCharsets.UTF_8);
    }

    private String encrypt3Des(String plainText, String keyStr) throws Exception {
        byte[] sha = MessageDigest.getInstance("SHA-256").digest(keyStr.getBytes(StandardCharsets.UTF_8));
        byte[] keyBytes = Arrays.copyOf(sha, 24);
        DESedeKeySpec keySpec = new DESedeKeySpec(keyBytes);
        SecretKey key = SecretKeyFactory.getInstance("DESede").generateSecret(keySpec);
        Cipher cipher = Cipher.getInstance("DESede/ECB/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] enc = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        return Base64.encodeToString(enc, Base64.NO_WRAP);
    }

    private String decrypt3Des(String cipherText, String keyStr) throws Exception {
        byte[] sha = MessageDigest.getInstance("SHA-256").digest(keyStr.getBytes(StandardCharsets.UTF_8));
        byte[] keyBytes = Arrays.copyOf(sha, 24);
        DESedeKeySpec keySpec = new DESedeKeySpec(keyBytes);
        SecretKey key = SecretKeyFactory.getInstance("DESede").generateSecret(keySpec);
        Cipher cipher = Cipher.getInstance("DESede/ECB/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] dec = cipher.doFinal(Base64.decode(cipherText.trim(), Base64.DEFAULT));
        return new String(dec, StandardCharsets.UTF_8);
    }

    private String xorCipher(String text, String key) {
        StringBuilder sb = new StringBuilder();
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        byte[] textBytes = text.getBytes(StandardCharsets.UTF_8);
        for (int i = 0; i < textBytes.length; i++) {
            sb.append((char) (textBytes[i] ^ keyBytes[i % keyBytes.length]));
        }
        return sb.toString();
    }

    private String textToBinary(String text) {
        StringBuilder sb = new StringBuilder();
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        for (byte b : bytes) {
            String bin = Integer.toBinaryString((b & 0xFF) + 0x100).substring(1);
            sb.append(bin).append(" ");
        }
        return sb.toString().trim();
    }

    private String binaryToText(String binary) {
        String[] tokens = binary.trim().split("\\s+");
        byte[] bytes = new byte[tokens.length];
        for (int i = 0; i < tokens.length; i++) {
            bytes[i] = (byte) Integer.parseInt(tokens[i], 2);
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private String rot13(String input) {
        StringBuilder sb = new StringBuilder();
        for (char c : input.toCharArray()) {
            if (c >= 'a' && c <= 'z') {
                c = (char) ('a' + (c - 'a' + 13) % 26);
            } else if (c >= 'A' && c <= 'Z') {
                c = (char) ('A' + (c - 'A' + 13) % 26);
            }
            sb.append(c);
        }
        return sb.toString();
    }

    private String generateAllHashes(String text) {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        StringBuilder sb = new StringBuilder();
        sb.append("MD5:\n").append(hashBytes("MD5", bytes)).append("\n\n");
        sb.append("SHA-1:\n").append(hashBytes("SHA-1", bytes)).append("\n\n");
        sb.append("SHA-256:\n").append(hashBytes("SHA-256", bytes)).append("\n\n");
        sb.append("SHA-512:\n").append(hashBytes("SHA-512", bytes));
        return sb.toString();
    }

    private String hashBytes(String algorithm, byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance(algorithm);
            byte[] digest = md.digest(data);
            return bytesToHex(digest);
        } catch (Exception e) {
            return "Error calculating " + algorithm;
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private byte[] hexToBytes(String hex) {
        String clean = hex.replaceAll("\\s+", "");
        int len = clean.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(clean.charAt(i), 16) << 4)
                    + Character.digit(clean.charAt(i + 1), 16));
        }
        return data;
    }

    private void copyResult() {
        String out = etOutput.getText().toString();
        if (out.isEmpty()) return;
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("crypto_result", out));
            MorsalinToast.show(this, R.drawable.ic_content_copy, "Copied", "Result copied to clipboard!");
        }
    }

    private void shareResult() {
        String out = etOutput.getText().toString();
        if (out.isEmpty()) return;
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, out);
        startActivity(Intent.createChooser(intent, "Share Result"));
    }

    private void saveResult() {
        String out = etOutput.getText().toString();
        if (out.isEmpty()) return;
        String fileName = "Crypto_" + System.currentTimeMillis() + ".txt";
        FileExporter.ExportResult res = GeneratedPackageExporter.saveSingleFileToDownloads(
                this, "MorsalinXML/Encrypted", fileName, "text/plain", out.getBytes(StandardCharsets.UTF_8));
        MorsalinToast.show(this, R.drawable.ic_download,
                res.success ? "File Saved" : "Save Warning", res.message);
    }

    private void clearAll() {
        etInput.setText("");
        etOutput.setText("");
        cardResult.setVisibility(View.GONE);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        TransitionAnimationManager.applyBackward(this);
    }
}
