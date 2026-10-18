package com.android.modding.tools.activities;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.android.modding.tools.R;
import com.android.modding.tools.generators.DexToJavaEngine;
import com.android.modding.tools.helpers.ConversionAnimationView;
import com.android.modding.tools.helpers.ConverterAnimationManager;
import com.android.modding.tools.helpers.FastNavigator;
import com.android.modding.tools.helpers.FileExporter;
import com.android.modding.tools.helpers.GeneratedPackageExporter;
import com.android.modding.tools.helpers.GlobalTouchParticleManager;
import com.android.modding.tools.helpers.MorsalinToast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * High-performance DEX / Class to Java Source Code & Dalvik Smali Decompiler Activity.
 */
public class DexToJavaActivity extends AppCompatActivity {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private ScrollView scrollMain;
    private View cardFileInfo;
    private TextView tvFileName;
    private TextView tvFileSize;

    private Button btnSelectFile;
    private Button btnSampleDex;
    private Button btnProcess;


    // Result card
    private View layoutResultCard;
    private TextView tvResultStatus;
    private TextView tvStats;
    private Button btnTabJava;
    private Button btnTabSmali;
    private LinearLayout layoutClassSpinner;
    private Spinner spinnerClasses;
    private TextView tvCodePreview;

    // Action buttons
    private Button btnCopy;
    private Button btnSaveJava;
    private Button btnSaveSmali;
    private Button btnSaveZip;
    private Button btnShare;

    // State
    private byte[] currentFileBytes = null;
    private String currentFileName = "classes.dex";
    private DexToJavaEngine.DecompileResult latestResult = null;
    private boolean isJavaTabSelected = true;
    private String currentSelectedClass = "";

    private ActivityResultLauncher<String[]> filePickerLauncher;
    private ActivityResultLauncher<String> saveJavaLauncher;
    private ActivityResultLauncher<String> saveSmaliLauncher;
    private ActivityResultLauncher<String> saveZipLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dex_to_java);

        GlobalTouchParticleManager.attach(this);
        initLaunchers();
        initViews();
    }

    private void initLaunchers() {
        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                this::onFileSelected
        );

        saveJavaLauncher = registerForActivityResult(
                new ActivityResultContracts.CreateDocument("text/x-java"),
                uri -> writeContentToUri(uri, com.android.modding.tools.helpers.WatermarkHelper.applyJavaOrKotlinWatermark(getActiveJavaCode(), false))
        );

        saveSmaliLauncher = registerForActivityResult(
                new ActivityResultContracts.CreateDocument("text/plain"),
                uri -> writeContentToUri(uri, com.android.modding.tools.helpers.WatermarkHelper.applySmaliWatermark(getActiveSmaliCode()))
        );

        saveZipLauncher = registerForActivityResult(
                new ActivityResultContracts.CreateDocument("application/zip"),
                uri -> {
                    if (uri != null && latestResult != null && latestResult.zipBytes != null) {
                        try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                            if (os != null) {
                                os.write(latestResult.zipBytes);
                                os.flush();
                                MorsalinToast.show(this, R.drawable.ic_save, "ZIP Saved", "Decompiled bundle exported.");
                            }
                        } catch (Exception e) {
                            MorsalinToast.show(this, R.drawable.ic_close, "Export Failed", e.getMessage());
                        }
                    }
                }
        );
    }

    private void initViews() {
        scrollMain = findViewById(R.id.scroll_d2j_main);
        findViewById(R.id.btn_d2j_back).setOnClickListener(v -> FastNavigator.finishFast(this));
        findViewById(R.id.btn_d2j_reset).setOnClickListener(v -> resetAll());

        cardFileInfo = findViewById(R.id.card_d2j_file_info);
        tvFileName = findViewById(R.id.tv_d2j_filename);
        tvFileSize = findViewById(R.id.tv_d2j_filesize);

        btnSelectFile = findViewById(R.id.btn_d2j_select_file);
        btnSampleDex = findViewById(R.id.btn_d2j_sample);
        btnProcess = findViewById(R.id.btn_d2j_process);


        layoutResultCard = findViewById(R.id.layout_d2j_result_card);
        tvResultStatus = findViewById(R.id.tv_d2j_result_status);
        tvStats = findViewById(R.id.tv_d2j_stats);
        btnTabJava = findViewById(R.id.btn_tab_java);
        btnTabSmali = findViewById(R.id.btn_tab_smali);
        layoutClassSpinner = findViewById(R.id.layout_d2j_class_spinner);
        spinnerClasses = findViewById(R.id.spinner_d2j_classes);
        tvCodePreview = findViewById(R.id.tv_d2j_code_preview);

        btnCopy = findViewById(R.id.btn_d2j_copy);
        btnSaveJava = findViewById(R.id.btn_d2j_save_java);
        btnSaveSmali = findViewById(R.id.btn_d2j_save_smali);
        btnSaveZip = findViewById(R.id.btn_d2j_save_zip);
        btnShare = findViewById(R.id.btn_d2j_share);

        btnSelectFile.setOnClickListener(v -> launchFilePicker());
        btnSampleDex.setOnClickListener(v -> loadSampleDex());
        btnProcess.setOnClickListener(v -> startDecompilation());

        btnTabJava.setOnClickListener(v -> selectTab(true));
        btnTabSmali.setOnClickListener(v -> selectTab(false));

        btnCopy.setOnClickListener(v -> copyActiveCode());
        btnSaveJava.setOnClickListener(v -> downloadJavaDirectly());
        btnSaveSmali.setOnClickListener(v -> downloadSmaliDirectly());
        btnSaveZip.setOnClickListener(v -> downloadZipDirectly());
        btnShare.setOnClickListener(v -> shareActiveCode());
    }

    private void launchFilePicker() {
        try {
            filePickerLauncher.launch(new String[]{"*/*"});
        } catch (Exception e) {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            try {
                startActivityForResult(Intent.createChooser(intent, "Choose DEX File"), 3001);
            } catch (Exception ex) {
                Toast.makeText(this, "No file browser available: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 3001 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            onFileSelected(data.getData());
        }
    }

    private void onFileSelected(Uri uri) {
        if (uri == null) return;
        try (InputStream is = getContentResolver().openInputStream(uri);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            if (is == null) {
                MorsalinToast.show(this, R.drawable.ic_close, "Read Error", "Cannot open stream.");
                return;
            }
            byte[] buf = new byte[8192];
            int read;
            while ((read = is.read(buf)) != -1) {
                baos.write(buf, 0, read);
            }
            currentFileBytes = baos.toByteArray();
            currentFileName = getFileNameFromUri(uri);

            updateFileInfoUI(currentFileName, currentFileBytes.length);
            MorsalinToast.show(this, R.drawable.ic_folder_open, "File Loaded", currentFileName + " (" + formatSize(currentFileBytes.length) + ")");
        } catch (Exception e) {
            MorsalinToast.show(this, R.drawable.ic_close, "Load Failed", e.getMessage());
        }
    }

    private void loadSampleDex() {
        try {
            String[] samples = new String[]{"dex_templates/anim_helper.dex", "dex_templates/custom_dialog.dex", "dex_templates/notif_helper.dex"};
            String chosen = samples[0];
            try (InputStream is = getAssets().open(chosen);
                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                byte[] buf = new byte[8192];
                int read;
                while ((read = is.read(buf)) != -1) {
                    baos.write(buf, 0, read);
                }
                currentFileBytes = baos.toByteArray();
                currentFileName = chosen.substring(chosen.lastIndexOf('/') + 1);
                updateFileInfoUI(currentFileName, currentFileBytes.length);
                MorsalinToast.show(this, R.drawable.ic_code_convert, "Sample Loaded", currentFileName + " (" + formatSize(currentFileBytes.length) + ")");
            }
        } catch (Exception e) {
            MorsalinToast.show(this, R.drawable.ic_close, "Sample Error", e.getMessage());
        }
    }

    private void updateFileInfoUI(String name, int size) {
        cardFileInfo.setVisibility(View.VISIBLE);
        tvFileName.setText(name);
        tvFileSize.setText("Size: " + formatSize(size));
        btnProcess.setEnabled(true);
    }

    private void startDecompilation() {
        if (currentFileBytes == null || currentFileBytes.length == 0) {
            MorsalinToast.show(this, R.drawable.ic_folder_open, "No File", "Please select a DEX file or load sample first.");
            return;
        }

        layoutResultCard.setVisibility(View.GONE);
        btnProcess.setEnabled(false);

        com.android.modding.tools.dialogmaker.FullScreenGenerationOverlayHelper.showAndExecuteDexToJava(
                DexToJavaActivity.this,
                currentFileName,
                listener -> DexToJavaEngine.decompile(
                        DexToJavaActivity.this,
                        currentFileBytes,
                        currentFileName,
                        listener
                ),
                result -> {
                    btnProcess.setEnabled(true);
                    onDecompilationFinished(result);
                }
        );
    }

    private void onDecompilationFinished(DexToJavaEngine.DecompileResult result) {
        latestResult = result;

        if (!result.success) {
            MorsalinToast.show(this, R.drawable.ic_close, "Decompile Failed", result.errorMessage);
            return;
        }

        layoutResultCard.setVisibility(View.VISIBLE);
        tvResultStatus.setText("✓ " + result.totalClasses + " CLASS" + (result.totalClasses > 1 ? "ES" : "") + " READY");
        tvStats.setText(String.format(Locale.US, "Primary: %s • %d Classes • %d Methods • %d Fields",
                result.primaryClassName, result.totalClasses, result.totalMethods, result.totalFields));

        // Setup class selector if multi-class
        setupClassSpinner(result);

        // Display code in active tab
        selectTab(true);

        scrollMain.post(() -> scrollMain.smoothScrollTo(0, layoutResultCard.getTop()));
        MorsalinToast.show(this, R.drawable.ic_save, "Decompiled Successfully", "Generated " + result.totalClasses + " classes.");
    }

    private void setupClassSpinner(DexToJavaEngine.DecompileResult result) {
        if (result.allJavaFiles.size() > 1) {
            layoutClassSpinner.setVisibility(View.VISIBLE);
            List<String> classKeys = new ArrayList<>(result.allJavaFiles.keySet());
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, classKeys);
            spinnerClasses.setAdapter(adapter);

            // Select primary class initially
            for (int i = 0; i < classKeys.size(); i++) {
                if (classKeys.get(i).contains(result.primaryClassName)) {
                    spinnerClasses.setSelection(i);
                    break;
                }
            }

            spinnerClasses.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    currentSelectedClass = classKeys.get(position);
                    updateDisplayedCode();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });
        } else {
            layoutClassSpinner.setVisibility(View.GONE);
            currentSelectedClass = result.allJavaFiles.isEmpty() ? "" : result.allJavaFiles.keySet().iterator().next();
        }
    }

    private void selectTab(boolean isJava) {
        isJavaTabSelected = isJava;
        if (isJava) {
            btnTabJava.setBackgroundResource(R.drawable.tab_selected_bg);
            btnTabJava.setTextColor(Color.WHITE);
            btnTabSmali.setBackgroundResource(R.drawable.tab_unselected_bg);
            btnTabSmali.setTextColor(Color.WHITE);
        } else {
            btnTabSmali.setBackgroundResource(R.drawable.tab_selected_bg);
            btnTabSmali.setTextColor(Color.WHITE);
            btnTabJava.setBackgroundResource(R.drawable.tab_unselected_bg);
            btnTabJava.setTextColor(Color.WHITE);
        }
        updateDisplayedCode();
    }

    private void updateDisplayedCode() {
        if (latestResult == null) return;
        if (isJavaTabSelected) {
            String code = latestResult.allJavaFiles.get(currentSelectedClass);
            if (code == null || code.isEmpty()) code = latestResult.primaryJavaCode;
            tvCodePreview.setText(code);
            tvCodePreview.setTextColor(Color.WHITE);
        } else {
            String smaliKey = currentSelectedClass.replace(".java", ".smali");
            String code = latestResult.allSmaliFiles.get(smaliKey);
            if (code == null) {
                for (Map.Entry<String, String> e : latestResult.allSmaliFiles.entrySet()) {
                    if (e.getKey().endsWith(smaliKey) || smaliKey.endsWith(e.getKey())) {
                        code = e.getValue();
                        break;
                    }
                }
            }
            if (code == null || code.isEmpty()) code = latestResult.primarySmaliCode;
            tvCodePreview.setText(code);
            tvCodePreview.setTextColor(Color.WHITE);
        }
    }

    private String getActiveJavaCode() {
        if (latestResult == null) return "";
        String code = latestResult.allJavaFiles.get(currentSelectedClass);
        return (code != null && !code.isEmpty()) ? code : latestResult.primaryJavaCode;
    }

    private String getActiveSmaliCode() {
        if (latestResult == null) return "";
        String smaliKey = currentSelectedClass.replace(".java", ".smali");
        String code = latestResult.allSmaliFiles.get(smaliKey);
        if (code != null && !code.isEmpty()) return code;
        return latestResult.primarySmaliCode;
    }

    private void copyActiveCode() {
        String code = isJavaTabSelected ? getActiveJavaCode() : getActiveSmaliCode();
        if (code.isEmpty()) return;
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("Decompiled Code", code));
            MorsalinToast.show(this, R.drawable.ic_content_copy, "Copied",
                    (isJavaTabSelected ? "Java" : "Smali") + " code copied (" + code.length() + " chars)");
        }
    }

    private void shareActiveCode() {
        String code = isJavaTabSelected ? getActiveJavaCode() : getActiveSmaliCode();
        if (code.isEmpty()) return;
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_SUBJECT, (isJavaTabSelected ? "Java Source: " : "Smali: ") + currentSelectedClass);
            intent.putExtra(Intent.EXTRA_TEXT, code);
            startActivity(Intent.createChooser(intent, "Share Decompiled Code"));
        } catch (Exception e) {
            MorsalinToast.show(this, R.drawable.ic_close, "Share Failed", e.getMessage());
        }
    }

    private void writeContentToUri(Uri uri, String content) {
        if (uri == null || content == null) return;
        try (OutputStream os = getContentResolver().openOutputStream(uri)) {
            if (os != null) {
                os.write(content.getBytes(StandardCharsets.UTF_8));
                os.flush();
                MorsalinToast.show(this, R.drawable.ic_save, "File Saved", "Export successful.");
            }
        } catch (Exception e) {
            MorsalinToast.show(this, R.drawable.ic_close, "Save Failed", e.getMessage());
        }
    }

    private void downloadJavaDirectly() {
        String code = getActiveJavaCode();
        if (code == null || code.trim().isEmpty()) {
            MorsalinToast.show(this, R.drawable.ic_download, "No Code", "Please decompile a DEX file first.");
            return;
        }
        String fname = (currentSelectedClass == null || currentSelectedClass.isEmpty() ? "Decompiled" : currentSelectedClass);
        if (!fname.endsWith(".java")) fname += ".java";
        String content = com.android.modding.tools.helpers.WatermarkHelper.applyJavaOrKotlinWatermark(code, false);
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        FileExporter.ExportResult res = GeneratedPackageExporter.saveSingleFileToDownloads(
                this, "MorsalinTools/DexToJava", fname, "text/x-java", bytes);
        if (res.success) {
            MorsalinToast.show(this, R.drawable.ic_download, "Java Downloaded Directly", "Saved to " + res.filePath);
        } else {
            MorsalinToast.show(this, R.drawable.ic_close, "Download Failed", res.message);
        }
    }

    private void downloadSmaliDirectly() {
        String code = getActiveSmaliCode();
        if (code == null || code.trim().isEmpty()) {
            MorsalinToast.show(this, R.drawable.ic_download, "No Code", "Please decompile a DEX file first.");
            return;
        }
        String fname = (currentSelectedClass == null || currentSelectedClass.isEmpty() ? "Decompiled" : currentSelectedClass);
        if (!fname.endsWith(".smali")) fname += ".smali";
        String content = com.android.modding.tools.helpers.WatermarkHelper.applySmaliWatermark(code);
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        FileExporter.ExportResult res = GeneratedPackageExporter.saveSingleFileToDownloads(
                this, "MorsalinTools/DexToJava", fname, "text/plain", bytes);
        if (res.success) {
            MorsalinToast.show(this, R.drawable.ic_download, "Smali Downloaded Directly", "Saved to " + res.filePath);
        } else {
            MorsalinToast.show(this, R.drawable.ic_close, "Download Failed", res.message);
        }
    }

    private void downloadZipDirectly() {
        if (latestResult == null || latestResult.zipBytes == null) {
            MorsalinToast.show(this, R.drawable.ic_download, "No ZIP", "Please decompile a DEX file first.");
            return;
        }
        String fname = (currentSelectedClass == null || currentSelectedClass.isEmpty() ? "Decompiled_Sources" : currentSelectedClass) + "_bundle.zip";
        FileExporter.ExportResult res = GeneratedPackageExporter.saveSingleFileToDownloads(
                this, "MorsalinTools/DexToJava", fname, "application/zip", latestResult.zipBytes);
        if (res.success) {
            MorsalinToast.show(this, R.drawable.ic_download, "ZIP Downloaded Directly", "Saved to " + res.filePath);
        } else {
            MorsalinToast.show(this, R.drawable.ic_close, "Download Failed", res.message);
        }
    }

    private void resetAll() {
        currentFileBytes = null;
        currentFileName = "classes.dex";
        latestResult = null;
        currentSelectedClass = "";
        cardFileInfo.setVisibility(View.GONE);
        layoutResultCard.setVisibility(View.GONE);
        btnProcess.setEnabled(true);
        MorsalinToast.show(this, R.drawable.ic_refresh, "Reset Complete", "Ready for new DEX file.");
    }

    private String getFileNameFromUri(Uri uri) {
        if (uri == null) return "classes.dex";
        String displayName = null;
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (nameIndex >= 0) {
                    displayName = cursor.getString(nameIndex);
                }
            }
        } catch (Exception ignored) {}
        if (displayName == null) {
            String path = uri.getPath();
            if (path != null) {
                int cut = path.lastIndexOf('/');
                if (cut != -1) displayName = path.substring(cut + 1);
            }
        }
        return displayName != null ? displayName : "classes.dex";
    }

    private String formatSize(long bytes) {
        if (bytes <= 0) return "0 B";
        if (bytes < 1024) return bytes + " B";
        return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
    }

    @Override
    public void onBackPressed() {
        FastNavigator.finishFast(this);
    }
}
