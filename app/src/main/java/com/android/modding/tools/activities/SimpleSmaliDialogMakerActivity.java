package com.android.modding.tools.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.modding.tools.R;
import com.android.modding.tools.dialogmaker.DexValidator;
import com.android.modding.tools.dialogmaker.DialogConfig;
import com.android.modding.tools.dialogmaker.DialogPackageBuilder;
import com.android.modding.tools.dialogmaker.DialogPreviewHelper;
import com.android.modding.tools.dialogs.ColorPickerDialog;
import com.android.modding.tools.helpers.ButtonPressAnimationHelper;
import com.android.modding.tools.helpers.ConversionAnimationView;
import com.android.modding.tools.helpers.FileExporter;
import com.android.modding.tools.helpers.GeneratedPackageExporter;
import com.android.modding.tools.helpers.GlobalTouchParticleManager;
import com.android.modding.tools.helpers.HistoryManager;
import com.android.modding.tools.helpers.MorsalinToast;
import com.android.modding.tools.helpers.PackageGenerationRunner;
import com.android.modding.tools.helpers.TransitionAnimationManager;
import com.android.modding.tools.models.XmlProject;

public class SimpleSmaliDialogMakerActivity extends AppCompatActivity {

    private DialogConfig config;
    private DialogPackageBuilder.BuildResult lastBuildResult;
    private HistoryManager historyManager;

    // Views
    private LinearLayout cardPreview;
    private TextView tvPreviewTitle, tvPreviewMessage;
    private Button btnPrev1, btnPrevConfirm;
    private EditText etTitle, etMessage, etBtn1Text, etBtnConfirmText, etActionUrl;
    private TextView tvRadiusVal;
    private SeekBar seekRadius;
    private Button btnCount1, btnCount2;
    private Button btnBtn1Action, btnConfirmAction;
    private LinearLayout layoutBtn1Config;

    // Build & Export
    private ScrollView scrollView;
    private View layoutAnimPanel, layoutReadyPanel;
    private ConversionAnimationView animView;
    private TextView tvAnimBadge, tvAnimStatus, tvDexReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_smali_dialog);

        GlobalTouchParticleManager.attach(this);
        historyManager = new HistoryManager(this);
        config = DialogConfig.createSimpleSmaliDefault();

        initViews();
        refreshPreview();
    }

    private void initViews() {
        findViewById(R.id.btn_back).setOnClickListener(v -> {
            finish();
            TransitionAnimationManager.applyBackward(this);
        });

        findViewById(R.id.btn_reset).setOnClickListener(v -> {
            config = DialogConfig.createSimpleSmaliDefault();
            updateInputsFromConfig();
            refreshPreview();
            MorsalinToast.show(this, R.drawable.ic_refresh, "Reset", "Default Simple Smali configuration loaded.");
        });

        findViewById(R.id.btn_test_dialog).setOnClickListener(v -> {
            DialogPreviewHelper.showInteractiveTestDialog(this, config);
        });

        cardPreview = findViewById(R.id.card_live_dialog_preview);
        tvPreviewTitle = findViewById(R.id.tv_preview_title);
        tvPreviewMessage = findViewById(R.id.tv_preview_message);
        btnPrev1 = findViewById(R.id.btn_prev_1);
        btnPrevConfirm = findViewById(R.id.btn_prev_confirm);

        etTitle = findViewById(R.id.et_title);
        etMessage = findViewById(R.id.et_message);
        etBtn1Text = findViewById(R.id.et_btn1_text);
        etBtnConfirmText = findViewById(R.id.et_btn_confirm_text);
        etActionUrl = findViewById(R.id.et_action_url);

        tvRadiusVal = findViewById(R.id.tv_radius_val);
        seekRadius = findViewById(R.id.seek_radius);
        btnCount1 = findViewById(R.id.btn_count_1);
        btnCount2 = findViewById(R.id.btn_count_2);
        btnBtn1Action = findViewById(R.id.btn_btn1_action_toggle);
        btnConfirmAction = findViewById(R.id.btn_btn_confirm_action_toggle);
        layoutBtn1Config = findViewById(R.id.layout_btn1_config);

        scrollView = findViewById(R.id.scroll_simple_smali);
        layoutAnimPanel = findViewById(R.id.layout_pkg_anim_panel);
        layoutReadyPanel = findViewById(R.id.layout_pkg_ready_panel);
        animView = findViewById(R.id.view_pkg_conversion_anim);
        tvAnimBadge = findViewById(R.id.tv_pkg_anim_badge);
        tvAnimStatus = findViewById(R.id.tv_pkg_anim_status);
        tvDexReport = findViewById(R.id.tv_dex_report);

        // Presets
        findViewById(R.id.btn_preset_alert).setOnClickListener(v -> {
            config.titleText = "Warning Alert";
            config.messageText = "An unauthorized modification attempt was detected. Re-verify package integrity.";
            config.buttonCount = 1;
            config.btn3Text = "Acknowledge";
            updateInputsFromConfig();
            refreshPreview();
        });

        findViewById(R.id.btn_preset_confirm).setOnClickListener(v -> {
            config.titleText = "Exit Application?";
            config.messageText = "Are you sure you want to exit and save your current modding state?";
            config.buttonCount = 2;
            config.btn1Text = "Cancel";
            config.btn3Text = "Exit";
            updateInputsFromConfig();
            refreshPreview();
        });

        findViewById(R.id.btn_preset_link).setOnClickListener(v -> {
            config.titleText = "Channel Link";
            config.messageText = "Join our official Telegram community for instant updates and release alerts.";
            config.buttonCount = 2;
            config.btn1Text = "Later";
            config.btn3Text = "Join Telegram";
            config.btn3Action = DialogConfig.ACTION_OPEN_URL;
            config.btn3Url = "https://t.me/anonymous_modder_king";
            updateInputsFromConfig();
            refreshPreview();
        });

        // Text Watchers
        TextWatcher tw = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int count, int after) {
                config.titleText = etTitle.getText().toString();
                config.messageText = etMessage.getText().toString();
                config.btn1Text = etBtn1Text.getText().toString();
                config.btn3Text = etBtnConfirmText.getText().toString();
                config.btn3Url = etActionUrl.getText().toString();
                refreshPreview();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        };
        etTitle.addTextChangedListener(tw);
        etMessage.addTextChangedListener(tw);
        etBtn1Text.addTextChangedListener(tw);
        etBtnConfirmText.addTextChangedListener(tw);
        etActionUrl.addTextChangedListener(tw);

        // Button Count Toggles
        btnCount1.setOnClickListener(v -> {
            config.buttonCount = 1;
            refreshPreview();
        });
        btnCount2.setOnClickListener(v -> {
            config.buttonCount = 2;
            refreshPreview();
        });

        // Action Toggles
        btnConfirmAction.setOnClickListener(v -> {
            if (DialogConfig.ACTION_DISMISS.equals(config.btn3Action)) {
                config.btn3Action = DialogConfig.ACTION_OPEN_URL;
                btnConfirmAction.setText("Open URL");
                etActionUrl.setVisibility(View.VISIBLE);
                if (config.btn3Url == null || config.btn3Url.isEmpty()) {
                    config.btn3Url = "https://t.me/anonymous_modder_king";
                    etActionUrl.setText(config.btn3Url);
                }
            } else {
                config.btn3Action = DialogConfig.ACTION_DISMISS;
                btnConfirmAction.setText("Dismiss");
                etActionUrl.setVisibility(View.GONE);
            }
            refreshPreview();
        });

        // Color Pickers
        findViewById(R.id.btn_color_bg).setOnClickListener(v -> {
            new ColorPickerDialog(this, config.bgHex, hex -> { config.bgHex = hex; refreshPreview(); },
                    hex -> { config.bgHex = hex; refreshPreview(); }).show();
        });

        findViewById(R.id.btn_color_border).setOnClickListener(v -> {
            new ColorPickerDialog(this, config.borderHex, hex -> { config.borderHex = hex; refreshPreview(); },
                    hex -> { config.borderHex = hex; refreshPreview(); }).show();
        });

        findViewById(R.id.btn_color_title).setOnClickListener(v -> {
            new ColorPickerDialog(this, config.titleColorHex, hex -> { config.titleColorHex = hex; refreshPreview(); },
                    hex -> { config.titleColorHex = hex; refreshPreview(); }).show();
        });

        // Corner Radius Slider
        seekRadius.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                config.cornerRadiusDp = progress;
                tvRadiusVal.setText(progress + " dp");
                if (fromUser) refreshPreview();
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Generate / Build Pipeline
        findViewById(R.id.btn_generate_package).setOnClickListener(v -> executeBuildPipeline());

        // Download Buttons
        findViewById(R.id.btn_download_dex).setOnClickListener(v -> downloadDex());
        findViewById(R.id.btn_download_guide).setOnClickListener(v -> downloadGuide());
        findViewById(R.id.btn_download_xml).setOnClickListener(v -> downloadXml());
        findViewById(R.id.btn_download_all).setOnClickListener(v -> downloadAllZip());

        // Save & Share
        findViewById(R.id.btn_save_history).setOnClickListener(v -> saveToHistory());
        findViewById(R.id.btn_share_export).setOnClickListener(v -> shareHook());
    }

    private void updateInputsFromConfig() {
        etTitle.setText(config.titleText);
        etMessage.setText(config.messageText);
        etBtn1Text.setText(config.btn1Text);
        etBtnConfirmText.setText(config.btn3Text);
        seekRadius.setProgress(config.cornerRadiusDp);
        tvRadiusVal.setText(config.cornerRadiusDp + " dp");
        if (DialogConfig.ACTION_OPEN_URL.equals(config.btn3Action)) {
            etActionUrl.setVisibility(View.VISIBLE);
            etActionUrl.setText(config.btn3Url);
            btnConfirmAction.setText("Open URL");
        } else {
            etActionUrl.setVisibility(View.GONE);
            btnConfirmAction.setText("Dismiss");
        }
    }

    private void refreshPreview() {
        int cyan = getResources().getColor(R.color.morsalin_cyan);
        btnCount1.setTextColor(config.buttonCount == 1 ? cyan : Color.WHITE);
        btnCount2.setTextColor(config.buttonCount == 2 ? cyan : Color.WHITE);
        layoutBtn1Config.setVisibility(config.buttonCount >= 2 ? View.VISIBLE : View.GONE);

        cardPreview.setBackground(DialogPreviewHelper.buildDialogDrawable(config, this));
        tvPreviewTitle.setText(config.titleText);
        tvPreviewTitle.setTextColor(DialogPreviewHelper.parseColorSafe(config.titleColorHex, Color.CYAN));
        tvPreviewMessage.setText(config.messageText);
        tvPreviewMessage.setTextColor(DialogPreviewHelper.parseColorSafe(config.messageColorHex, Color.WHITE));

        btnPrev1.setVisibility(config.buttonCount >= 2 ? View.VISIBLE : View.GONE);
        btnPrev1.setText(config.btn1Text);
        btnPrev1.setBackground(DialogPreviewHelper.buildButtonDrawable(config, config.btn1BgHex, this));

        btnPrevConfirm.setText(config.btn3Text);
        btnPrevConfirm.setBackground(DialogPreviewHelper.buildButtonDrawable(config, config.btn3BgHex, this));
        btnPrevConfirm.setTextColor(DialogPreviewHelper.parseColorSafe(config.titleColorHex, Color.CYAN));
    }

    private void executeBuildPipeline() {
        PackageGenerationRunner.runGeneratePipeline(
                scrollView,
                layoutAnimPanel,
                animView,
                tvAnimBadge,
                tvAnimStatus,
                layoutReadyPanel,
                "SMALI DIALOG",
                "CLASSES.DEX",
                () -> {
                    lastBuildResult = DialogPackageBuilder.buildDialogPackage(this, config);
                    if (lastBuildResult.success) {
                        DexValidator.ValidationResult vr = lastBuildResult.dexValidation;
                        String report = "⚡ DALVIK EXECUTABLE: classes.dex (100% VERIFIED)\n"
                                + "• Size: " + vr.sizeBytes + " bytes | Adler32: 0x" + vr.checksumHex + "\n"
                                + "• SHA-1: " + vr.sha1Hex.substring(0, Math.min(16, vr.sha1Hex.length())) + "...\n"
                                + "• 1-Line Hook: invoke-static {p0}, Lcom/morsalin/xmlcreator/MorsalinCustomDialog;->show(Landroid/content/Context;)V";
                        tvDexReport.setText(report);
                        MorsalinToast.show(this, R.drawable.ic_download, "Build Succeeded",
                                "classes.dex and minimal XML ready!");
                    } else {
                        tvDexReport.setText("❌ BUILD ERROR: " + lastBuildResult.errorMessage);
                        MorsalinToast.show(this, R.drawable.ic_refresh, "Build Failed", lastBuildResult.errorMessage);
                    }
                }
        );
    }

    private void downloadDex() {
        if (lastBuildResult != null && lastBuildResult.success && lastBuildResult.dexBytes != null) {
            String folder = "MorsalinXML/" + lastBuildResult.generatedPackage.projectFolderName;
            GeneratedPackageExporter.saveSingleFileToDownloads(
                    this, folder, "classes.dex", "application/octet-stream", lastBuildResult.dexBytes);
            FileExporter.ExportResult res = GeneratedPackageExporter.saveSingleFileToDownloads(
                    this, folder, "classes_rename.dex", "application/octet-stream", lastBuildResult.dexBytes);
            MorsalinToast.show(this, R.drawable.ic_download,
                    res.success ? "classes.dex & classes_rename.dex Downloaded" : "Download Failed", res.message);
        } else {
            MorsalinToast.show(this, R.drawable.ic_refresh, "Not Ready", "Please tap BUILD first!");
        }
    }

    private void downloadGuide() {
        if (lastBuildResult != null && lastBuildResult.success && lastBuildResult.guideContent != null) {
            String folder = "MorsalinXML/" + lastBuildResult.generatedPackage.projectFolderName;
            GeneratedPackageExporter.saveSingleFileToDownloads(
                    this, folder, "GUIDE.txt", "text/plain", lastBuildResult.guideContent.getBytes());
            if (lastBuildResult.readMeSmali != null) {
                GeneratedPackageExporter.saveSingleFileToDownloads(
                        this, folder, "ReadMe.smali", "text/plain", lastBuildResult.readMeSmali.getBytes());
            }
            MorsalinToast.show(this, R.drawable.ic_download,
                    "GUIDE.txt & ReadMe.smali Downloaded", "Saved to Downloads/" + folder);
        } else {
            MorsalinToast.show(this, R.drawable.ic_refresh, "Not Ready", "Please tap BUILD first!");
        }
    }

    private void downloadXml() {
        if (lastBuildResult != null && lastBuildResult.success && lastBuildResult.xmlFiles != null) {
            String layoutXml = lastBuildResult.xmlFiles.get("res/layout/dialog_morsalin_custom.xml");
            if (layoutXml != null) {
                FileExporter.ExportResult res = GeneratedPackageExporter.saveSingleFileToDownloads(
                        this, "MorsalinXML/" + lastBuildResult.generatedPackage.projectFolderName,
                        "dialog_morsalin_custom.xml", "application/xml", layoutXml.getBytes());
                MorsalinToast.show(this, R.drawable.ic_download,
                        res.success ? "dialog_morsalin_custom.xml Downloaded" : "Download Failed", res.message);
            }
        } else {
            MorsalinToast.show(this, R.drawable.ic_refresh, "Not Ready", "Please tap BUILD first!");
        }
    }

    private void downloadAllZip() {
        if (lastBuildResult != null && lastBuildResult.success && lastBuildResult.generatedPackage != null) {
            FileExporter.ExportResult res = GeneratedPackageExporter.exportPackageAsZip(
                    this, lastBuildResult.generatedPackage);
            MorsalinToast.show(this, R.drawable.ic_download,
                    res.success ? "ZIP Package Downloaded" : "Download Failed",
                    res.success ? "Saved to Downloads/MorsalinXML/" + lastBuildResult.generatedPackage.projectFolderName + ".zip" : res.message);
        } else {
            MorsalinToast.show(this, R.drawable.ic_refresh, "Not Ready", "Please tap BUILD first!");
        }
    }

    private void saveToHistory() {
        String name = "SimpleSmali_" + (config.titleText.isEmpty() ? "Dialog" : config.titleText.replaceAll("\\s+", "_"));
        XmlProject proj = new XmlProject(name, XmlProject.TYPE_DIALOG,
                lastBuildResult != null && lastBuildResult.xmlFiles != null ?
                        lastBuildResult.xmlFiles.get("res/layout/dialog_morsalin_custom.xml") : "", config.toJson());
        historyManager.saveProject(proj);
        MorsalinToast.show(this, R.drawable.ic_save, "Saved to History", "Dialog saved to History!");
    }

    private void shareHook() {
        String hook = lastBuildResult != null && lastBuildResult.readMeSmali != null ?
                lastBuildResult.readMeSmali :
                "invoke-static {p0}, Lcom/morsalin/xmlcreator/MorsalinCustomDialog;->show(Landroid/content/Context;)V";
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, "Morsalin Dialog Smali Hook (ReadMe.smali)");
        send.putExtra(Intent.EXTRA_TEXT, hook);
        startActivity(Intent.createChooser(send, "Share Smali Hook"));
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        TransitionAnimationManager.applyBackward(this);
    }
}
