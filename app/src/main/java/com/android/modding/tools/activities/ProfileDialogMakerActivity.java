package com.android.modding.tools.activities;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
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

public class ProfileDialogMakerActivity extends AppCompatActivity {

    private DialogConfig config;
    private DialogPackageBuilder.BuildResult lastBuildResult;
    private HistoryManager historyManager;

    // Views
    private LinearLayout cardPreview;
    private TextView tvPreviewBadge, tvPreviewTitle, tvPreviewSubtitle, tvPreviewMessage;
    private ImageView ivPreviewAvatar;
    private Button btnPrev1, btnPrev2, btnPrevConfirm;

    private EditText etBadge, etTitle, etSubtitle, etMessage;
    private EditText etBtn2Label, etBtn3Label, etUrlTelegram, etUrlFacebook;

    // Export Panels
    private ScrollView scrollView;
    private View layoutAnimPanel, layoutReadyPanel;
    private ConversionAnimationView animView;
    private TextView tvAnimBadge, tvAnimStatus, tvDexReport;

    private final ActivityResultLauncher<PickVisualMediaRequest> photoPicker =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    config.customImageUri = uri.toString();
                    config.avatarPreset = "Custom";
                    ivPreviewAvatar.setImageURI(uri);
                    refreshPreview();
                    MorsalinToast.show(this, R.drawable.ic_save, "Avatar Selected", "Custom avatar loaded from device.");
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_dialog);

        GlobalTouchParticleManager.attach(this);
        historyManager = new HistoryManager(this);
        config = DialogConfig.createProfileDefault();

        initViews();
        refreshPreview();
    }

    private void initViews() {
        findViewById(R.id.btn_back).setOnClickListener(v -> {
            finish();
            TransitionAnimationManager.applyBackward(this);
        });

        findViewById(R.id.btn_reset).setOnClickListener(v -> {
            config = DialogConfig.createProfileDefault();
            updateInputsFromConfig();
            refreshPreview();
            MorsalinToast.show(this, R.drawable.ic_refresh, "Reset", "Profile Card defaults restored.");
        });

        findViewById(R.id.btn_test_dialog).setOnClickListener(v -> {
            DialogPreviewHelper.showInteractiveTestDialog(this, config);
        });

        cardPreview = findViewById(R.id.card_live_dialog_preview);
        tvPreviewBadge = findViewById(R.id.tv_preview_badge);
        ivPreviewAvatar = findViewById(R.id.iv_preview_avatar);
        tvPreviewTitle = findViewById(R.id.tv_preview_title);
        tvPreviewSubtitle = findViewById(R.id.tv_preview_subtitle);
        tvPreviewMessage = findViewById(R.id.tv_preview_message);
        btnPrev1 = findViewById(R.id.btn_prev_1);
        btnPrev2 = findViewById(R.id.btn_prev_2);
        btnPrevConfirm = findViewById(R.id.btn_prev_confirm);

        etBadge = findViewById(R.id.et_badge);
        etTitle = findViewById(R.id.et_title);
        etSubtitle = findViewById(R.id.et_subtitle);
        etMessage = findViewById(R.id.et_message);
        etBtn2Label = findViewById(R.id.et_btn2_label);
        etBtn3Label = findViewById(R.id.et_btn3_label);
        etUrlTelegram = findViewById(R.id.et_url_telegram);
        etUrlFacebook = findViewById(R.id.et_url_facebook);

        scrollView = findViewById(R.id.scroll_profile);
        layoutAnimPanel = findViewById(R.id.layout_pkg_anim_panel);
        layoutReadyPanel = findViewById(R.id.layout_pkg_ready_panel);
        animView = findViewById(R.id.view_pkg_conversion_anim);
        tvAnimBadge = findViewById(R.id.tv_pkg_anim_badge);
        tvAnimStatus = findViewById(R.id.tv_pkg_anim_status);
        tvDexReport = findViewById(R.id.tv_dex_report);

        // Avatar Selectors
        findViewById(R.id.btn_avatar_cyber).setOnClickListener(v -> {
            config.avatarPreset = "Morsalin Cyber";
            config.customImageUri = "";
            ivPreviewAvatar.setImageResource(R.drawable.avatar_morsalin_cyber_1790834216696);
            refreshPreview();
        });

        findViewById(R.id.btn_avatar_neon).setOnClickListener(v -> {
            config.avatarPreset = "Morsalin Neon";
            config.customImageUri = "";
            ivPreviewAvatar.setImageResource(R.drawable.avatar_morsalin_neon_1790834232712);
            refreshPreview();
        });

        findViewById(R.id.btn_avatar_sanny).setOnClickListener(v -> {
            config.avatarPreset = "Sanny DJ";
            config.customImageUri = "";
            ivPreviewAvatar.setImageResource(R.drawable.avatar_sanny_dj_1790834248190);
            refreshPreview();
        });

        findViewById(R.id.btn_avatar_custom).setOnClickListener(v -> {
            photoPicker.launch(new PickVisualMediaRequest.Builder()
                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                    .build());
        });

        // Text Watchers
        TextWatcher tw = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int count, int after) {
                config.noticeBadgeText = etBadge.getText().toString();
                config.titleText = etTitle.getText().toString();
                config.subtitleText = etSubtitle.getText().toString();
                config.messageText = etMessage.getText().toString();
                config.btn2Text = etBtn2Label.getText().toString();
                config.btn3Text = etBtn3Label.getText().toString();
                config.btn2Url = etUrlFacebook.getText().toString();
                config.btn3Url = etUrlTelegram.getText().toString();
                refreshPreview();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        };
        etBadge.addTextChangedListener(tw);
        etTitle.addTextChangedListener(tw);
        etSubtitle.addTextChangedListener(tw);
        etMessage.addTextChangedListener(tw);
        etBtn2Label.addTextChangedListener(tw);
        etBtn3Label.addTextChangedListener(tw);
        etUrlTelegram.addTextChangedListener(tw);
        etUrlFacebook.addTextChangedListener(tw);

        // Color Pickers
        findViewById(R.id.btn_pick_bg).setOnClickListener(v -> {
            new ColorPickerDialog(this, config.bgHex, hex -> { config.bgHex = hex; refreshPreview(); },
                    hex -> { config.bgHex = hex; refreshPreview(); }).show();
        });

        findViewById(R.id.btn_pick_accent).setOnClickListener(v -> {
            new ColorPickerDialog(this, config.borderHex, hex -> {
                config.borderHex = hex;
                config.noticeBadgeBgHex = hex;
                config.subtitleColorHex = hex;
                config.btn3ColorHex = hex;
                refreshPreview();
            }, hex -> {}).show();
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
        etBadge.setText(config.noticeBadgeText);
        etTitle.setText(config.titleText);
        etSubtitle.setText(config.subtitleText);
        etMessage.setText(config.messageText);
        etBtn2Label.setText(config.btn2Text);
        etBtn3Label.setText(config.btn3Text);
        etUrlTelegram.setText(config.btn3Url);
        etUrlFacebook.setText(config.btn2Url);
    }

    private void refreshPreview() {
        cardPreview.setBackground(DialogPreviewHelper.buildDialogDrawable(config, this));
        tvPreviewBadge.setText(config.noticeBadgeText);
        tvPreviewBadge.setTextColor(DialogPreviewHelper.parseColorSafe(config.borderHex, 0xFF00FFB2));

        tvPreviewTitle.setText(config.titleText);
        tvPreviewSubtitle.setText(config.subtitleText);
        tvPreviewSubtitle.setTextColor(DialogPreviewHelper.parseColorSafe(config.subtitleColorHex, 0xFF00FFB2));

        tvPreviewMessage.setText(config.messageText);

        btnPrev1.setText(config.btn1Text);
        btnPrev1.setBackground(DialogPreviewHelper.buildButtonDrawable(config, config.btn1BgHex, this));

        btnPrev2.setText(config.btn2Text);
        btnPrev2.setBackground(DialogPreviewHelper.buildButtonDrawable(config, config.btn2BgHex, this));

        btnPrevConfirm.setText(config.btn3Text);
        btnPrevConfirm.setBackground(DialogPreviewHelper.buildButtonDrawable(config, config.btnBgHex, this));
        btnPrevConfirm.setTextColor(DialogPreviewHelper.parseColorSafe(config.borderHex, 0xFF00FFB2));
    }

    private void executeBuildPipeline() {
        PackageGenerationRunner.runGeneratePipeline(
                scrollView,
                layoutAnimPanel,
                animView,
                tvAnimBadge,
                tvAnimStatus,
                layoutReadyPanel,
                "PROFILE CARD",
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
                                "Profile Card DEX and XML ready!");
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
        String name = "Profile_" + (config.titleText.isEmpty() ? "Card" : config.titleText.replaceAll("\\s+", "_"));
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
