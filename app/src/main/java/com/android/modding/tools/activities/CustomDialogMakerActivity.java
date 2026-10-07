package com.android.modding.tools.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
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

public class CustomDialogMakerActivity extends AppCompatActivity {

    private static final String[] ANIM_MODES = {"Zoom", "Scale", "Fade", "Slide", "Bounce"};
    private static final String[] ICON_NAMES = {"SHIELD", "CODE", "SAVE", "REFRESH", "NONE"};

    private DialogConfig config;
    private DialogPackageBuilder.BuildResult lastBuildResult;
    private HistoryManager historyManager;

    private int animIdx = 0;
    private int iconIdx = 0;

    // Views
    private LinearLayout cardPreview;
    private ImageView ivPreviewIcon;
    private TextView tvPreviewTitle, tvPreviewSubtitle, tvPreviewMessage;
    private Button btnPrev1, btnPrev2, btnPrevConfirm;

    private EditText etTitle, etSubtitle, etMessage;
    private Button btnCount1, btnCount2, btnCount3;
    private LinearLayout layoutBtn1, layoutBtn2;
    private EditText etBtn1Text, etBtn1Url, etBtn2Text, etBtn2Url, etBtnConfirmText, etBtnConfirmUrl;

    private TextView tvRadiusVal, tvWidthVal;
    private SeekBar seekRadius, seekWidth;
    private Button btnAnimOpen, btnToggleIcon;

    // Export Panels
    private ScrollView scrollView;
    private View layoutAnimPanel, layoutReadyPanel;
    private ConversionAnimationView animView;
    private TextView tvAnimBadge, tvAnimStatus, tvDexReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_custom_dialog_maker);

        GlobalTouchParticleManager.attach(this);
        historyManager = new HistoryManager(this);
        config = DialogConfig.createCustomDefault();

        initViews();
        refreshPreview();
    }

    private void initViews() {
        findViewById(R.id.btn_back).setOnClickListener(v -> {
            finish();
            TransitionAnimationManager.applyBackward(this);
        });

        findViewById(R.id.btn_reset).setOnClickListener(v -> {
            config = DialogConfig.createCustomDefault();
            updateInputsFromConfig();
            refreshPreview();
            MorsalinToast.show(this, R.drawable.ic_refresh, "Reset", "Default Custom Mix & Match configuration loaded.");
        });

        findViewById(R.id.btn_test_dialog).setOnClickListener(v -> {
            DialogPreviewHelper.showInteractiveTestDialog(this, config);
        });

        cardPreview = findViewById(R.id.card_live_dialog_preview);
        ivPreviewIcon = findViewById(R.id.iv_preview_icon);
        tvPreviewTitle = findViewById(R.id.tv_preview_title);
        tvPreviewSubtitle = findViewById(R.id.tv_preview_subtitle);
        tvPreviewMessage = findViewById(R.id.tv_preview_message);
        btnPrev1 = findViewById(R.id.btn_prev_1);
        btnPrev2 = findViewById(R.id.btn_prev_2);
        btnPrevConfirm = findViewById(R.id.btn_prev_confirm);

        etTitle = findViewById(R.id.et_title);
        etSubtitle = findViewById(R.id.et_subtitle);
        etMessage = findViewById(R.id.et_message);

        btnCount1 = findViewById(R.id.btn_count_1);
        btnCount2 = findViewById(R.id.btn_count_2);
        btnCount3 = findViewById(R.id.btn_count_3);

        layoutBtn1 = findViewById(R.id.layout_btn1);
        layoutBtn2 = findViewById(R.id.layout_btn2);
        etBtn1Text = findViewById(R.id.et_btn1_text);
        etBtn1Url = findViewById(R.id.et_btn1_url);
        etBtn2Text = findViewById(R.id.et_btn2_text);
        etBtn2Url = findViewById(R.id.et_btn2_url);
        etBtnConfirmText = findViewById(R.id.et_btn_confirm_text);
        etBtnConfirmUrl = findViewById(R.id.et_btn_confirm_url);

        tvRadiusVal = findViewById(R.id.tv_radius_val);
        tvWidthVal = findViewById(R.id.tv_width_val);
        seekRadius = findViewById(R.id.seek_radius);
        seekWidth = findViewById(R.id.seek_width);

        btnAnimOpen = findViewById(R.id.btn_anim_open);
        btnToggleIcon = findViewById(R.id.btn_toggle_icon);

        scrollView = findViewById(R.id.scroll_custom);
        layoutAnimPanel = findViewById(R.id.layout_pkg_anim_panel);
        layoutReadyPanel = findViewById(R.id.layout_pkg_ready_panel);
        animView = findViewById(R.id.view_pkg_conversion_anim);
        tvAnimBadge = findViewById(R.id.tv_pkg_anim_badge);
        tvAnimStatus = findViewById(R.id.tv_pkg_anim_status);
        tvDexReport = findViewById(R.id.tv_dex_report);

        // Text Watchers
        TextWatcher tw = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int count, int after) {
                config.titleText = etTitle.getText().toString();
                config.subtitleText = etSubtitle.getText().toString();
                config.messageText = etMessage.getText().toString();
                config.btn1Text = etBtn1Text.getText().toString();
                config.btn1Url = etBtn1Url.getText().toString();
                config.btn2Text = etBtn2Text.getText().toString();
                config.btn2Url = etBtn2Url.getText().toString();
                config.btn3Text = etBtnConfirmText.getText().toString();
                config.btn3Url = etBtnConfirmUrl.getText().toString();
                refreshPreview();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        };
        etTitle.addTextChangedListener(tw);
        etSubtitle.addTextChangedListener(tw);
        etMessage.addTextChangedListener(tw);
        etBtn1Text.addTextChangedListener(tw);
        etBtn1Url.addTextChangedListener(tw);
        etBtn2Text.addTextChangedListener(tw);
        etBtn2Url.addTextChangedListener(tw);
        etBtnConfirmText.addTextChangedListener(tw);
        etBtnConfirmUrl.addTextChangedListener(tw);

        // Button Counts
        btnCount1.setOnClickListener(v -> { config.buttonCount = 1; refreshPreview(); });
        btnCount2.setOnClickListener(v -> { config.buttonCount = 2; refreshPreview(); });
        btnCount3.setOnClickListener(v -> { config.buttonCount = 3; refreshPreview(); });

        // Animation Mode Toggle
        btnAnimOpen.setOnClickListener(v -> {
            animIdx = (animIdx + 1) % ANIM_MODES.length;
            config.openAnimMode = ANIM_MODES[animIdx];
            btnAnimOpen.setText("OPEN: " + ANIM_MODES[animIdx].toUpperCase());
            DialogPreviewHelper.playOpeningAnimation(cardPreview, config.openAnimMode);
        });

        // Icon Toggle
        btnToggleIcon.setOnClickListener(v -> {
            iconIdx = (iconIdx + 1) % ICON_NAMES.length;
            config.iconResIndex = iconIdx;
            config.hasImage = iconIdx < (ICON_NAMES.length - 1);
            btnToggleIcon.setText("ICON: " + ICON_NAMES[iconIdx]);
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

        findViewById(R.id.btn_color_btn).setOnClickListener(v -> {
            new ColorPickerDialog(this, config.btnBgHex, hex -> { config.btnBgHex = hex; refreshPreview(); },
                    hex -> { config.btnBgHex = hex; refreshPreview(); }).show();
        });

        // Sliders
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

        seekWidth.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                config.widthPct = 70 + progress;
                tvWidthVal.setText(config.widthPct + " %");
                if (fromUser) refreshPreview();
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Build
        findViewById(R.id.btn_generate_package).setOnClickListener(v -> executeBuildPipeline());

        // Downloads
        findViewById(R.id.btn_download_dex).setOnClickListener(v -> downloadDex());
        findViewById(R.id.btn_download_guide).setOnClickListener(v -> downloadGuide());
        findViewById(R.id.btn_download_xml).setOnClickListener(v -> downloadXml());
        findViewById(R.id.btn_download_all).setOnClickListener(v -> downloadAllZip());

        findViewById(R.id.btn_save_history).setOnClickListener(v -> saveToHistory());
        findViewById(R.id.btn_share_export).setOnClickListener(v -> shareHook());
    }

    private void updateInputsFromConfig() {
        etTitle.setText(config.titleText);
        etSubtitle.setText(config.subtitleText);
        etMessage.setText(config.messageText);
        etBtn1Text.setText(config.btn1Text);
        etBtn1Url.setText(config.btn1Url);
        etBtn2Text.setText(config.btn2Text);
        etBtn2Url.setText(config.btn2Url);
        etBtnConfirmText.setText(config.btn3Text);
        etBtnConfirmUrl.setText(config.btn3Url);
        seekRadius.setProgress(config.cornerRadiusDp);
        seekWidth.setProgress(Math.max(0, config.widthPct - 70));
        tvRadiusVal.setText(config.cornerRadiusDp + " dp");
        tvWidthVal.setText(config.widthPct + " %");
    }

    private void refreshPreview() {
        int cyan = getResources().getColor(R.color.morsalin_cyan);
        btnCount1.setTextColor(config.buttonCount == 1 ? cyan : Color.WHITE);
        btnCount2.setTextColor(config.buttonCount == 2 ? cyan : Color.WHITE);
        btnCount3.setTextColor(config.buttonCount == 3 ? cyan : Color.WHITE);

        layoutBtn1.setVisibility(config.buttonCount >= 2 ? View.VISIBLE : View.GONE);
        layoutBtn2.setVisibility(config.buttonCount == 3 ? View.VISIBLE : View.GONE);

        cardPreview.setBackground(DialogPreviewHelper.buildDialogDrawable(config, this));

        if (config.hasImage && config.iconResIndex < (DialogPreviewHelper.ICON_RES.length - 1)) {
            ivPreviewIcon.setVisibility(View.VISIBLE);
            ivPreviewIcon.setImageResource(DialogPreviewHelper.ICON_RES[config.iconResIndex]);
            ivPreviewIcon.setColorFilter(DialogPreviewHelper.parseColorSafe(config.borderHex, Color.CYAN));
        } else {
            ivPreviewIcon.setVisibility(View.GONE);
        }

        tvPreviewTitle.setText(config.titleText);
        tvPreviewTitle.setTextColor(DialogPreviewHelper.parseColorSafe(config.titleColorHex, Color.CYAN));

        if (config.subtitleText != null && !config.subtitleText.trim().isEmpty()) {
            tvPreviewSubtitle.setVisibility(View.VISIBLE);
            tvPreviewSubtitle.setText(config.subtitleText);
        } else {
            tvPreviewSubtitle.setVisibility(View.GONE);
        }

        tvPreviewMessage.setText(config.messageText);

        btnPrev1.setVisibility(config.buttonCount >= 2 ? View.VISIBLE : View.GONE);
        btnPrev1.setText(config.btn1Text);
        btnPrev1.setBackground(DialogPreviewHelper.buildButtonDrawable(config, config.btnBgHex, this));

        btnPrev2.setVisibility(config.buttonCount == 3 ? View.VISIBLE : View.GONE);
        btnPrev2.setText(config.btn2Text);
        btnPrev2.setBackground(DialogPreviewHelper.buildButtonDrawable(config, config.btnBgHex, this));

        btnPrevConfirm.setText(config.btn3Text);
        btnPrevConfirm.setBackground(DialogPreviewHelper.buildButtonDrawable(config, config.btnBgHex, this));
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
                "CUSTOM DIALOG",
                "CLASSES.DEX",
                () -> {
                    lastBuildResult = DialogPackageBuilder.buildDialogPackage(this, config);
                    if (lastBuildResult.success) {
                        DexValidator.ValidationResult vr = lastBuildResult.dexValidation;
                        String report = "⚡ DALVIK EXECUTABLE: classes.dex (100% VERIFIED)\n"
                                + "• Size: " + vr.sizeBytes + " bytes | Adler32: 0x" + vr.checksumHex + "\n"
                                + "• SHA-1: " + vr.sha1Hex.substring(0, Math.min(16, vr.sha1Hex.length())) + "...\n"
                                + "• Hook: invoke-static {p0}, Lcom/morsalin/xmlcreator/MorsalinCustomDialog;->show(Landroid/content/Context;)V";
                        tvDexReport.setText(report);
                        MorsalinToast.show(this, R.drawable.ic_download, "Build Succeeded",
                                "Custom Dialog DEX and XML ready!");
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
        String name = "Custom_" + (config.titleText.isEmpty() ? "Dialog" : config.titleText.replaceAll("\\s+", "_"));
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
