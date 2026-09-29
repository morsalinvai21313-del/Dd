package com.android.modding.tools.activities;

import com.android.modding.tools.R;
import com.android.modding.tools.dialogs.ColorPickerDialog;
import com.android.modding.tools.dialogs.MorsalinDialogHelper;
import com.android.modding.tools.helpers.FileExporter;
import com.android.modding.tools.helpers.GeneratedPackageExporter;
import com.android.modding.tools.helpers.GlobalTouchParticleManager;
import com.android.modding.tools.helpers.HistoryManager;
import com.android.modding.tools.helpers.MorsalinDexGenerator;
import com.android.modding.tools.helpers.MorsalinToast;
import com.android.modding.tools.helpers.PackageGenerationRunner;
import com.android.modding.tools.helpers.SyntaxHighlighter;
import com.android.modding.tools.helpers.TransitionAnimationManager;
import com.android.modding.tools.models.XmlProject;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.BounceInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.util.Arrays;
import java.util.List;

public class AdvancedDialogMakerActivity extends AppCompatActivity {

    private static final String[] ANIM_MODES = {"Zoom", "Scale", "Fade", "Slide", "Bounce"};
    private static final String[] ICON_NAMES = {"SHIELD", "CODE", "SAVE", "REFRESH", "NONE"};
    private static final int[] ICON_RES = {
            R.drawable.ic_about_dev,
            R.drawable.ic_code_convert,
            R.drawable.ic_save,
            R.drawable.ic_refresh,
            0
    };

    private String dlgTitle = "Update Available";
    private String dlgSubtitle = "Version 2.5 Pro Build";
    private String dlgMessage = "Would you like to apply the new configuration now?";
    private int buttonCount = 2;
    private String btn1Text = "Later";
    private String btn2Text = "Details";
    private String btn3Text = "Confirm";
    private String btn1Url = "";
    private String btn2Url = "https://www.youtube.com/@apk.modding";
    private String btn3Url = "https://t.me/anonymous_modder_king";

    private String bgHex = "#0C2230";
    private String borderHex = "#00E5FF";
    private String btnBgHex = "#122C3D";
    private String titleHex = "#00E5FF";
    private String textHex = "#FFFFFF";

    private int cornerRadiusDp = 18;
    private int borderWidthDp = 2;
    private int paddingDp = 18;
    private int elevationDp = 12;
    private int dialogWidthPct = 90;

    private int iconIdx = 0;
    private boolean showBanner = false;
    private Uri galleryImageUri = null;
    private int openAnimIdx = 0;
    private int closeAnimIdx = 2;

    // Preview & UI Views
    private LinearLayout cardLiveDialogPreview;
    private ImageView ivPreviewIcon, ivPreviewBanner;
    private TextView tvPreviewTitle, tvPreviewSubtitle, tvPreviewMessage;
    private Button btnPrev1, btnPrev2, btnPrev3;
    private EditText etTitle, etSubtitle, etMessage, etBtn1, etBtn2, etBtn3;
    private EditText etBtn1Url, etBtn2Url, etBtn3Url;
    private Button btnIconCycle, btnCount1, btnCount2, btnCount3;
    private Button btnOpenAnim, btnCloseAnim;
    private SeekBar seekRadius, seekBorder, seekPadding, seekWidth;
    private TextView tvRadiusVal, tvBorderVal, tvPaddingVal, tvWidthVal;
    private Button tabJava, tabLayout, tabDrawable, tabGuide;
    private TextView tvGeneratedCode;

    private int activeCodeTab = 0;
    private GeneratedPackageExporter.GeneratedPackage latestPackage;
    private HistoryManager historyManager;
    private ActivityResultLauncher<PickVisualMediaRequest> pickMediaLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_advanced_dialog_maker);

        GlobalTouchParticleManager.attach(this);

        historyManager = new HistoryManager(this);

        pickMediaLauncher = registerForActivityResult(
                new ActivityResultContracts.PickVisualMedia(),
                uri -> {
                    if (uri != null) {
                        galleryImageUri = uri;
                        showBanner = true;
                        refreshPreviewAndPackage();
                        MorsalinToast.show(this, R.drawable.ic_save, "Image Selected",
                                "Gallery image added to Dialog preview!");
                    }
                }
        );

        initViews();

        String jsonConfig = getIntent().getStringExtra("EXTRA_JSON_CONFIG");
        if (jsonConfig != null && !jsonConfig.isEmpty()) {
            loadFromJsonConfig(jsonConfig);
        }

        refreshPreviewAndPackage();
    }

    private void initViews() {
        findViewById(R.id.btn_back).setOnClickListener(v -> {
            finish();
            TransitionAnimationManager.applyBackward(this);
        });

        findViewById(R.id.btn_reset).setOnClickListener(v -> {
            MorsalinDialogHelper.showResetDialog(this, "Reset Dialog Maker",
                    "Reset all dialog properties, colors, and buttons to default?", () -> {
                        dlgTitle = "Update Available";
                        dlgSubtitle = "Version 2.5 Pro Build";
                        dlgMessage = "Would you like to apply the new configuration now?";
                        buttonCount = 2;
                        btn1Text = "Later";
                        btn2Text = "Details";
                        btn3Text = "Confirm";
                        btn1Url = "";
                        btn2Url = "https://www.youtube.com/@apk.modding";
                        btn3Url = "https://t.me/anonymous_modder_king";
                        bgHex = "#0C2230";
                        borderHex = "#00E5FF";
                        btnBgHex = "#122C3D";
                        titleHex = "#00E5FF";
                        textHex = "#FFFFFF";
                        cornerRadiusDp = 18;
                        borderWidthDp = 2;
                        paddingDp = 18;
                        elevationDp = 12;
                        dialogWidthPct = 90;
                        iconIdx = 0;
                        showBanner = false;
                        galleryImageUri = null;
                        etTitle.setText(dlgTitle);
                        etSubtitle.setText(dlgSubtitle);
                        etMessage.setText(dlgMessage);
                        etBtn1.setText(btn1Text);
                        etBtn2.setText(btn2Text);
                        etBtn3.setText(btn3Text);
                        etBtn1Url.setText(btn1Url);
                        etBtn2Url.setText(btn2Url);
                        etBtn3Url.setText(btn3Url);
                        seekRadius.setProgress(18);
                        seekBorder.setProgress(2);
                        seekPadding.setProgress(10);
                        seekWidth.setProgress(20);
                        refreshPreviewAndPackage();
                    });
        });

        cardLiveDialogPreview = findViewById(R.id.card_live_dialog_preview);
        ivPreviewIcon = findViewById(R.id.iv_dlg_preview_icon);
        ivPreviewBanner = findViewById(R.id.iv_dlg_preview_banner);
        tvPreviewTitle = findViewById(R.id.tv_dlg_preview_title);
        tvPreviewSubtitle = findViewById(R.id.tv_dlg_preview_subtitle);
        tvPreviewMessage = findViewById(R.id.tv_dlg_preview_message);
        btnPrev1 = findViewById(R.id.btn_dlg_prev_1);
        btnPrev2 = findViewById(R.id.btn_dlg_prev_2);
        btnPrev3 = findViewById(R.id.btn_dlg_prev_3);

        findViewById(R.id.btn_dlg_test_popup).setOnClickListener(v -> showLiveInteractiveDialog());
        findViewById(R.id.btn_dlg_anim_preview).setOnClickListener(v -> playPreviewAnimation(cardLiveDialogPreview, ANIM_MODES[openAnimIdx], true));

        btnPrev1.setOnClickListener(v -> handleDialogButtonAction(btn1Text, btn1Url, null));
        btnPrev2.setOnClickListener(v -> handleDialogButtonAction(btn2Text, btn2Url, null));
        btnPrev3.setOnClickListener(v -> handleDialogButtonAction(btn3Text, btn3Url, null));

        etTitle = findViewById(R.id.et_dlg_title);
        etSubtitle = findViewById(R.id.et_dlg_subtitle);
        etMessage = findViewById(R.id.et_dlg_message);
        etBtn1 = findViewById(R.id.et_dlg_btn1);
        etBtn2 = findViewById(R.id.et_dlg_btn2);
        etBtn3 = findViewById(R.id.et_dlg_btn3);
        etBtn1Url = findViewById(R.id.et_dlg_btn1_url);
        etBtn2Url = findViewById(R.id.et_dlg_btn2_url);
        etBtn3Url = findViewById(R.id.et_dlg_btn3_url);

        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                dlgTitle = etTitle.getText().toString();
                dlgSubtitle = etSubtitle.getText().toString();
                dlgMessage = etMessage.getText().toString();
                btn1Text = etBtn1.getText().toString();
                btn2Text = etBtn2.getText().toString();
                btn3Text = etBtn3.getText().toString();
                btn1Url = etBtn1Url.getText().toString().trim();
                btn2Url = etBtn2Url.getText().toString().trim();
                btn3Url = etBtn3Url.getText().toString().trim();
                refreshPreviewAndPackage();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        etTitle.addTextChangedListener(watcher);
        etSubtitle.addTextChangedListener(watcher);
        etMessage.addTextChangedListener(watcher);
        etBtn1.addTextChangedListener(watcher);
        etBtn2.addTextChangedListener(watcher);
        etBtn3.addTextChangedListener(watcher);
        etBtn1Url.addTextChangedListener(watcher);
        etBtn2Url.addTextChangedListener(watcher);
        etBtn3Url.addTextChangedListener(watcher);

        findViewById(R.id.btn_dlg_url_tg).setOnClickListener(v -> etBtn3Url.setText("https://t.me/anonymous_modder_king"));
        findViewById(R.id.btn_dlg_url_yt).setOnClickListener(v -> etBtn3Url.setText("https://www.youtube.com/@apk.modding"));
        findViewById(R.id.btn_dlg_url_fb).setOnClickListener(v -> etBtn3Url.setText("https://www.facebook.com/share/19bhVG8oJF/"));
        findViewById(R.id.btn_dlg_url_clear).setOnClickListener(v -> {
            etBtn1Url.setText("");
            etBtn2Url.setText("");
            etBtn3Url.setText("");
        });

        btnIconCycle = findViewById(R.id.btn_dlg_icon_cycle);
        btnIconCycle.setOnClickListener(v -> {
            iconIdx = (iconIdx + 1) % ICON_NAMES.length;
            btnIconCycle.setText("ICON: " + ICON_NAMES[iconIdx]);
            refreshPreviewAndPackage();
        });

        findViewById(R.id.btn_dlg_pick_gallery).setOnClickListener(v -> {
            try {
                pickMediaLauncher.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build());
            } catch (Exception e) {
                showBanner = true;
                refreshPreviewAndPackage();
            }
        });

        findViewById(R.id.btn_dlg_clear_image).setOnClickListener(v -> {
            showBanner = !showBanner;
            if (!showBanner) galleryImageUri = null;
            refreshPreviewAndPackage();
        });

        btnCount1 = findViewById(R.id.btn_dlg_count_1);
        btnCount2 = findViewById(R.id.btn_dlg_count_2);
        btnCount3 = findViewById(R.id.btn_dlg_count_3);

        btnCount1.setOnClickListener(v -> { buttonCount = 1; refreshPreviewAndPackage(); });
        btnCount2.setOnClickListener(v -> { buttonCount = 2; refreshPreviewAndPackage(); });
        btnCount3.setOnClickListener(v -> { buttonCount = 3; refreshPreviewAndPackage(); });

        seekRadius = findViewById(R.id.seek_dlg_radius);
        seekBorder = findViewById(R.id.seek_dlg_border);
        seekPadding = findViewById(R.id.seek_dlg_padding);
        seekWidth = findViewById(R.id.seek_dlg_width);

        tvRadiusVal = findViewById(R.id.tv_dlg_radius_val);
        tvBorderVal = findViewById(R.id.tv_dlg_border_val);
        tvPaddingVal = findViewById(R.id.tv_dlg_padding_val);
        tvWidthVal = findViewById(R.id.tv_dlg_width_val);

        SeekBar.OnSeekBarChangeListener seekListener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                cornerRadiusDp = seekRadius.getProgress();
                borderWidthDp = seekBorder.getProgress();
                paddingDp = 8 + seekPadding.getProgress();
                elevationDp = 4 + (seekPadding.getProgress() / 2);
                dialogWidthPct = 70 + seekWidth.getProgress();

                tvRadiusVal.setText(cornerRadiusDp + " dp");
                tvBorderVal.setText(borderWidthDp + " dp");
                tvPaddingVal.setText(paddingDp + "dp • Elev " + elevationDp + "dp");
                tvWidthVal.setText(dialogWidthPct + "%");
                if (fromUser) {
                    refreshPreviewAndPackage();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        };

        seekRadius.setOnSeekBarChangeListener(seekListener);
        seekBorder.setOnSeekBarChangeListener(seekListener);
        seekPadding.setOnSeekBarChangeListener(seekListener);
        seekWidth.setOnSeekBarChangeListener(seekListener);

        findViewById(R.id.btn_dlg_bg_color).setOnClickListener(v -> {
            new ColorPickerDialog(this, bgHex, hex -> { bgHex = hex; refreshPreviewAndPackage(); },
                    hex -> { bgHex = hex; refreshPreviewAndPackage(); }).show();
        });

        findViewById(R.id.btn_dlg_border_color).setOnClickListener(v -> {
            new ColorPickerDialog(this, borderHex, hex -> { borderHex = hex; refreshPreviewAndPackage(); },
                    hex -> { borderHex = hex; refreshPreviewAndPackage(); }).show();
        });

        findViewById(R.id.btn_dlg_btn_color).setOnClickListener(v -> {
            new ColorPickerDialog(this, btnBgHex, hex -> { btnBgHex = hex; refreshPreviewAndPackage(); },
                    hex -> { btnBgHex = hex; refreshPreviewAndPackage(); }).show();
        });

        findViewById(R.id.btn_dlg_title_color).setOnClickListener(v -> {
            new ColorPickerDialog(this, titleHex, hex -> { titleHex = hex; refreshPreviewAndPackage(); },
                    hex -> { titleHex = hex; refreshPreviewAndPackage(); }).show();
        });

        findViewById(R.id.btn_dlg_text_color).setOnClickListener(v -> {
            new ColorPickerDialog(this, textHex, hex -> { textHex = hex; refreshPreviewAndPackage(); },
                    hex -> { textHex = hex; refreshPreviewAndPackage(); }).show();
        });

        btnOpenAnim = findViewById(R.id.btn_dlg_open_anim);
        btnCloseAnim = findViewById(R.id.btn_dlg_close_anim);

        btnOpenAnim.setOnClickListener(v -> {
            openAnimIdx = (openAnimIdx + 1) % ANIM_MODES.length;
            btnOpenAnim.setText("OPEN: " + ANIM_MODES[openAnimIdx].toUpperCase());
            refreshPreviewAndPackage();
            playPreviewAnimation(cardLiveDialogPreview, ANIM_MODES[openAnimIdx], true);
        });

        btnCloseAnim.setOnClickListener(v -> {
            closeAnimIdx = (closeAnimIdx + 1) % ANIM_MODES.length;
            btnCloseAnim.setText("CLOSE: " + ANIM_MODES[closeAnimIdx].toUpperCase());
            refreshPreviewAndPackage();
        });

        android.widget.ScrollView scrollView = findViewById(R.id.scroll_dialog_maker);
        View panelGenAnim = findViewById(R.id.layout_pkg_anim_panel);
        com.android.modding.tools.helpers.ConversionAnimationView genAnimView = findViewById(R.id.view_pkg_conversion_anim);
        TextView tvGenBadge = findViewById(R.id.tv_pkg_anim_badge);
        TextView tvGenStatus = findViewById(R.id.tv_pkg_anim_status);
        View panelDownloadReady = findViewById(R.id.layout_pkg_ready_panel);
        Button btnGeneratePackage = findViewById(R.id.btn_generate_package);
        Button btnDownloadDex = findViewById(R.id.btn_download_dex);
        Button btnDownloadZip = findViewById(R.id.btn_download_xml);

        btnGeneratePackage.setOnClickListener(v -> {
            refreshPreviewAndPackage();
            PackageGenerationRunner.runGeneratePipeline(
                    scrollView,
                    panelGenAnim,
                    genAnimView,
                    tvGenBadge,
                    tvGenStatus,
                    panelDownloadReady,
                    "DIALOG UI",
                    "CLASSES.DEX",
                    () -> {
                        refreshPreviewAndPackage();
                        MorsalinToast.show(this, R.drawable.ic_download, "Package Ready",
                                "classes.dex and ZIP ready to download!");
                    }
            );
        });

        if (btnDownloadDex != null) {
            btnDownloadDex.setOnClickListener(v -> {
                if (latestPackage != null && latestPackage.getDexBinary() != null) {
                    byte[] dexBytes = latestPackage.getDexBinary();
                    FileExporter.ExportResult res = GeneratedPackageExporter.saveSingleFileToDownloads(
                            this, "MorsalinXML/" + latestPackage.projectFolderName,
                            "classes.dex", "application/octet-stream", dexBytes);
                    MorsalinToast.show(this, R.drawable.ic_download,
                            res.success ? "classes.dex Downloaded" : "Export Error", res.message);
                } else {
                    MorsalinToast.show(this, R.drawable.ic_download, "Generating...", "Please tap Generate first!");
                }
            });
        }

        if (btnDownloadZip != null) {
            btnDownloadZip.setOnClickListener(v -> {
                if (latestPackage != null) {
                    FileExporter.ExportResult res = GeneratedPackageExporter.exportPackageAsZip(this, latestPackage);
                    GeneratedPackageExporter.exportAllPackageFiles(this, latestPackage);
                    MorsalinToast.show(this, R.drawable.ic_download,
                            res.success ? "ZIP Package Downloaded" : "Export Error",
                            res.success ? "Saved to Downloads/MorsalinXML/" + latestPackage.projectFolderName + ".zip" : res.message);
                } else {
                    MorsalinToast.show(this, R.drawable.ic_download, "Generating...", "Please tap Generate first!");
                }
            });
        }

        findViewById(R.id.btn_save_history).setOnClickListener(v -> {
            String name = "Dialog_" + (dlgTitle.isEmpty() ? "Custom" : dlgTitle.replaceAll("\\s+", "_"));
            XmlProject proj = new XmlProject(name, XmlProject.TYPE_DIALOG,
                    latestPackage != null ? latestPackage.files.get("res/layout/dialog_morsalin_custom.xml") : "", buildJsonConfig());
            historyManager.saveProject(proj);
            MorsalinToast.show(this, R.drawable.ic_save, "Saved to History",
                    "Dialog project saved to History!");
        });

        findViewById(R.id.btn_share_export).setOnClickListener(v -> {
            if (latestPackage != null) {
                GeneratedPackageExporter.showShareDialog(
                        this, latestPackage, "classes.dex", getCurrentTabContent());
            }
        });
    }

    private void handleDialogButtonAction(String btnLabel, String url, Dialog dialogToDismiss) {
        if (url != null && !url.trim().isEmpty()) {
            String target = url.trim();
            if (!target.startsWith("http://") && !target.startsWith("https://")
                    && !target.startsWith("tg://") && !target.startsWith("mailto:")) {
                target = "https://" + target;
            }
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(target));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            } catch (Exception e) {
                MorsalinToast.show(this, R.drawable.ic_code_convert, "Opening Link",
                        "Link: " + target);
            }
        } else {
            MorsalinToast.show(this, R.drawable.ic_about_dev, btnLabel,
                    "Button clicked (No link set — closes dialog)");
        }
        if (dialogToDismiss != null && dialogToDismiss.isShowing()) {
            dialogToDismiss.dismiss();
        }
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private int parseColorSafe(String hex, int fallback) {
        try {
            return Color.parseColor(hex);
        } catch (Exception e) {
            return fallback;
        }
    }

    private GradientDrawable buildDialogDrawable() {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(parseColorSafe(bgHex, Color.parseColor("#0C2230")));
        gd.setCornerRadius(dpToPx(cornerRadiusDp));
        gd.setStroke(dpToPx(borderWidthDp), parseColorSafe(borderHex, Color.CYAN));
        return gd;
    }

    private GradientDrawable buildButtonDrawable() {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(parseColorSafe(btnBgHex, Color.parseColor("#122C3D")));
        gd.setCornerRadius(dpToPx(Math.max(6, cornerRadiusDp / 2)));
        gd.setStroke(dpToPx(1), parseColorSafe(borderHex, Color.CYAN));
        return gd;
    }

    private void refreshPreviewAndPackage() {
        int cyan = getResources().getColor(R.color.morsalin_cyan);
        btnCount1.setTextColor(buttonCount == 1 ? cyan : Color.WHITE);
        btnCount2.setTextColor(buttonCount == 2 ? cyan : Color.WHITE);
        btnCount3.setTextColor(buttonCount == 3 ? cyan : Color.WHITE);

        cardLiveDialogPreview.setBackground(buildDialogDrawable());
        int padPx = dpToPx(Math.max(8, paddingDp - 4));
        cardLiveDialogPreview.setPadding(padPx, padPx, padPx, padPx);
        cardLiveDialogPreview.setElevation(dpToPx(elevationDp));

        if (ICON_RES[iconIdx] == 0) {
            ivPreviewIcon.setVisibility(View.GONE);
        } else {
            ivPreviewIcon.setVisibility(View.VISIBLE);
            ivPreviewIcon.setImageResource(ICON_RES[iconIdx]);
            ivPreviewIcon.setColorFilter(parseColorSafe(titleHex, Color.CYAN));
        }

        if (showBanner) {
            ivPreviewBanner.setVisibility(View.VISIBLE);
            if (galleryImageUri != null) {
                ivPreviewBanner.setImageURI(galleryImageUri);
            } else {
                ivPreviewBanner.setImageResource(R.drawable.img_avatar_morsalin);
            }
        } else {
            ivPreviewBanner.setVisibility(View.GONE);
        }

        tvPreviewTitle.setText(dlgTitle);
        tvPreviewTitle.setTextColor(parseColorSafe(titleHex, Color.CYAN));

        if (dlgSubtitle == null || dlgSubtitle.trim().isEmpty()) {
            tvPreviewSubtitle.setVisibility(View.GONE);
        } else {
            tvPreviewSubtitle.setVisibility(View.VISIBLE);
            tvPreviewSubtitle.setText(dlgSubtitle);
        }

        tvPreviewMessage.setText(dlgMessage);
        tvPreviewMessage.setTextColor(parseColorSafe(textHex, Color.WHITE));

        btnPrev1.setBackground(buildButtonDrawable());
        btnPrev2.setBackground(buildButtonDrawable());
        btnPrev3.setBackground(buildButtonDrawable());

        btnPrev1.setTextColor(parseColorSafe(textHex, Color.WHITE));
        btnPrev2.setTextColor(parseColorSafe(textHex, Color.WHITE));
        btnPrev3.setTextColor(parseColorSafe(titleHex, Color.CYAN));

        btnPrev1.setText(btn1Text);
        btnPrev2.setText(btn2Text);
        btnPrev3.setText(btn3Text);

        btnPrev1.setVisibility(buttonCount >= 2 ? View.VISIBLE : View.GONE);
        btnPrev2.setVisibility(buttonCount == 3 ? View.VISIBLE : View.GONE);
        btnPrev3.setVisibility(View.VISIBLE);

        // Build complete package (classes.dex + XML + Dedicated Dialog Maker Guide)
        byte[] dexBytes = MorsalinDexGenerator.buildCustomDialogDex(
                this,
                dlgTitle, dlgSubtitle, dlgMessage,
                buttonCount, btn1Text, btn2Text, btn3Text,
                btn1Url, btn2Url, btn3Url,
                bgHex, borderHex, btnBgHex, titleHex, textHex,
                cornerRadiusDp, borderWidthDp, paddingDp, dialogWidthPct,
                ANIM_MODES[openAnimIdx]
        );
        String layoutXml = generateDialogLayoutXml();
        String drawableXml = generateDialogDrawableXml();
        String openAnimXml = generateOpenAnimXml();

        GeneratedPackageExporter.GeneratedPackage pkg =
                new GeneratedPackageExporter.GeneratedPackage("Morsalin_Dialog_Package", "Advanced Dialog Maker");
        pkg.addDexBinary(dexBytes);
        pkg.addFile("java/com/morsalin/xmlcreator/MorsalinCustomDialog.java", generateDialogJavaCode());
        pkg.addFile("smali/com/morsalin/xmlcreator/MorsalinCustomDialog.smali", generateDialogSmaliCode());
        pkg.addFile("res/layout/dialog_morsalin_custom.xml", layoutXml);
        pkg.addFile("res/drawable/bg_morsalin_dialog.xml", drawableXml);
        pkg.addFile("res/anim/dialog_open_anim.xml", openAnimXml);

        String guide = GeneratedPackageExporter.buildDialogMakerGuide(
                dlgTitle,
                buttonCount,
                btn1Text, btn1Url,
                btn2Text, btn2Url,
                btn3Text, btn3Url,
                ANIM_MODES[openAnimIdx]
        );
        pkg.setGuideContent("DIALOG_GUIDE.txt", guide);
        latestPackage = pkg;
        displayActiveTabCode();
    }

    private void playPreviewAnimation(View view, String mode, boolean isOpening) {
        if (view == null) return;
        if ("Fade".equals(mode)) {
            ObjectAnimator oa = ObjectAnimator.ofFloat(view, View.ALPHA, isOpening ? 0.1f : 1f, isOpening ? 1f : 0.1f);
            oa.setDuration(360);
            oa.start();
        } else if ("Slide".equals(mode)) {
            ObjectAnimator oa = ObjectAnimator.ofFloat(view, View.TRANSLATION_Y, isOpening ? 90f : 0f, isOpening ? 0f : 90f);
            oa.setDuration(380);
            oa.setInterpolator(new OvershootInterpolator(1.2f));
            oa.start();
        } else if ("Bounce".equals(mode)) {
            PropertyValuesHolder pvhX = PropertyValuesHolder.ofFloat(View.SCALE_X, 0.5f, 1.08f, 0.95f, 1f);
            PropertyValuesHolder pvhY = PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.5f, 1.08f, 0.95f, 1f);
            ObjectAnimator oa = ObjectAnimator.ofPropertyValuesHolder(view, pvhX, pvhY);
            oa.setDuration(520);
            oa.setInterpolator(new BounceInterpolator());
            oa.start();
        } else {
            PropertyValuesHolder pvhX = PropertyValuesHolder.ofFloat(View.SCALE_X, isOpening ? 0.25f : 1f, isOpening ? 1f : 0.25f);
            PropertyValuesHolder pvhY = PropertyValuesHolder.ofFloat(View.SCALE_Y, isOpening ? 0.25f : 1f, isOpening ? 1f : 0.25f);
            PropertyValuesHolder pvhA = PropertyValuesHolder.ofFloat(View.ALPHA, isOpening ? 0.2f : 1f, isOpening ? 1f : 0f);
            ObjectAnimator oa = ObjectAnimator.ofPropertyValuesHolder(view, pvhX, pvhY, pvhA);
            oa.setDuration(360);
            oa.setInterpolator(new OvershootInterpolator(1.4f));
            oa.start();
        }
    }

    private void showLiveInteractiveDialog() {
        Dialog dialog = new Dialog(this, R.style.Theme_MyApplication_Dialog);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = dpToPx(paddingDp);
        root.setPadding(pad, pad, pad, pad);
        root.setBackground(buildDialogDrawable());

        if (ICON_RES[iconIdx] != 0) {
            ImageView icon = new ImageView(this);
            icon.setImageResource(ICON_RES[iconIdx]);
            icon.setColorFilter(parseColorSafe(titleHex, Color.CYAN));
            LinearLayout.LayoutParams lpIcon = new LinearLayout.LayoutParams(dpToPx(40), dpToPx(40));
            root.addView(icon, lpIcon);
        }

        TextView tvT = new TextView(this);
        tvT.setText(dlgTitle);
        tvT.setTextSize(18f);
        tvT.setTextColor(parseColorSafe(titleHex, Color.CYAN));
        tvT.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpT = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpT.topMargin = dpToPx(8);
        root.addView(tvT, lpT);

        if (dlgSubtitle != null && !dlgSubtitle.trim().isEmpty()) {
            TextView tvS = new TextView(this);
            tvS.setText(dlgSubtitle);
            tvS.setTextSize(12f);
            tvS.setTextColor(getResources().getColor(R.color.morsalin_green));
            tvS.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams lpS = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpS.topMargin = dpToPx(3);
            root.addView(tvS, lpS);
        }

        if (showBanner) {
            ImageView banner = new ImageView(this);
            banner.setScaleType(ImageView.ScaleType.CENTER_CROP);
            if (galleryImageUri != null) {
                banner.setImageURI(galleryImageUri);
            } else {
                banner.setImageResource(R.drawable.img_avatar_morsalin);
            }
            LinearLayout.LayoutParams lpB = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(96));
            lpB.topMargin = dpToPx(10);
            root.addView(banner, lpB);
        }

        TextView tvM = new TextView(this);
        tvM.setText(dlgMessage);
        tvM.setTextSize(14f);
        tvM.setTextColor(parseColorSafe(textHex, Color.WHITE));
        tvM.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpM = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpM.topMargin = dpToPx(10);
        root.addView(tvM, lpM);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lpRow = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(42));
        lpRow.topMargin = dpToPx(16);

        View.OnClickListener closeWithAnim = v -> {
            playPreviewAnimation(root, ANIM_MODES[closeAnimIdx], false);
            root.postDelayed(dialog::dismiss, 280);
        };

        if (buttonCount >= 2) {
            Button b1 = new Button(this);
            b1.setText(btn1Text);
            b1.setTextSize(12f);
            b1.setTextColor(parseColorSafe(textHex, Color.WHITE));
            b1.setBackground(buildButtonDrawable());
            LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            lp1.rightMargin = dpToPx(4);
            b1.setOnClickListener(v -> {
                playPreviewAnimation(root, ANIM_MODES[closeAnimIdx], false);
                root.postDelayed(() -> handleDialogButtonAction(btn1Text, btn1Url, dialog), 260);
            });
            btnRow.addView(b1, lp1);
        }
        if (buttonCount == 3) {
            Button b2 = new Button(this);
            b2.setText(btn2Text);
            b2.setTextSize(12f);
            b2.setTextColor(parseColorSafe(textHex, Color.WHITE));
            b2.setBackground(buildButtonDrawable());
            LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            lp2.leftMargin = dpToPx(2);
            lp2.rightMargin = dpToPx(2);
            b2.setOnClickListener(v -> {
                playPreviewAnimation(root, ANIM_MODES[closeAnimIdx], false);
                root.postDelayed(() -> handleDialogButtonAction(btn2Text, btn2Url, dialog), 260);
            });
            btnRow.addView(b2, lp2);
        }
        Button b3 = new Button(this);
        b3.setText(btn3Text);
        b3.setTextSize(12f);
        b3.setTextColor(parseColorSafe(titleHex, Color.CYAN));
        b3.setBackground(buildButtonDrawable());
        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        if (buttonCount >= 2) lp3.leftMargin = dpToPx(4);
        b3.setOnClickListener(v -> {
            playPreviewAnimation(root, ANIM_MODES[closeAnimIdx], false);
            root.postDelayed(() -> handleDialogButtonAction(btn3Text, btn3Url, dialog), 260);
        });
        btnRow.addView(b3, lp3);

        root.addView(btnRow, lpRow);
        dialog.setContentView(root);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            int w = (int) (getResources().getDisplayMetrics().widthPixels * (dialogWidthPct / 100f));
            dialog.getWindow().setLayout(w, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        dialog.show();
        playPreviewAnimation(root, ANIM_MODES[openAnimIdx], true);
    }

    private void switchCodeTab(int idx) {
        activeCodeTab = idx;
    }

    private void displayActiveTabCode() {
        // Package files are prepared in memory for direct download without cluttering the UI
    }

    private String getCurrentTabFileName() {
        if (activeCodeTab == 0) return "classes.dex";
        if (activeCodeTab == 1) return "dialog_morsalin_custom.xml";
        if (activeCodeTab == 2) return "bg_morsalin_dialog.xml";
        return "GUIDE.txt";
    }

    private String getCurrentTabContent() {
        if (latestPackage == null) return "";
        if (activeCodeTab == 0) {
            byte[] dex = latestPackage.getDexBinary();
            return MorsalinDexGenerator.getDexBinaryReport(
                    dex,
                    "Lcom/morsalin/xmlcreator/MorsalinCustomDialog;",
                    "invoke-static {p0}, Lcom/morsalin/xmlcreator/MorsalinCustomDialog;->show(Landroid/content/Context;)V",
                    "Title: " + dlgTitle + " | Buttons: " + buttonCount + " | Main Link: " + btn3Url
            );
        }
        if (activeCodeTab == 1) return latestPackage.files.get("res/layout/dialog_morsalin_custom.xml");
        if (activeCodeTab == 2) return latestPackage.files.get("res/drawable/bg_morsalin_dialog.xml");
        return latestPackage.guideContent;
    }

    private String generateDialogDrawableXml() {
        return "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n"
                + "<!-- Generated by Morsalin XML Creator - Advanced Dialog Maker -->\n"
                + "<shape xmlns:android=\"http://schemas.android.com/apk/res/android\"\n"
                + "    android:shape=\"rectangle\">\n"
                + "    <solid android:color=\"" + bgHex + "\" />\n"
                + "    <corners android:radius=\"" + cornerRadiusDp + "dp\" />\n"
                + "    <stroke\n"
                + "        android:width=\"" + borderWidthDp + "dp\"\n"
                + "        android:color=\"" + borderHex + "\" />\n"
                + "    <padding\n"
                + "        android:left=\"" + paddingDp + "dp\"\n"
                + "        android:top=\"" + paddingDp + "dp\"\n"
                + "        android:right=\"" + paddingDp + "dp\"\n"
                + "        android:bottom=\"" + paddingDp + "dp\" />\n"
                + "</shape>";
    }

    private String generateOpenAnimXml() {
        return "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n"
                + "<set xmlns:android=\"http://schemas.android.com/apk/res/android\"\n"
                + "    android:duration=\"350\"\n"
                + "    android:interpolator=\"@android:anim/overshoot_interpolator\">\n"
                + "    <scale\n"
                + "        android:fromXScale=\"0.4\"\n"
                + "        android:toXScale=\"1.0\"\n"
                + "        android:fromYScale=\"0.4\"\n"
                + "        android:toYScale=\"1.0\"\n"
                + "        android:pivotX=\"50%\"\n"
                + "        android:pivotY=\"50%\" />\n"
                + "    <alpha\n"
                + "        android:fromAlpha=\"0.0\"\n"
                + "        android:toAlpha=\"1.0\" />\n"
                + "</set>";
    }

    private String generateDialogLayoutXml() {
        return "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n"
                + "<!-- Generated by Morsalin XML Creator - Advanced Dialog Maker -->\n"
                + "<LinearLayout xmlns:android=\"http://schemas.android.com/apk/res/android\"\n"
                + "    android:id=\"@+id/dialog_root\"\n"
                + "    android:layout_width=\"match_parent\"\n"
                + "    android:layout_height=\"wrap_content\"\n"
                + "    android:background=\"@drawable/bg_morsalin_dialog\"\n"
                + "    android:elevation=\"" + elevationDp + "dp\"\n"
                + "    android:gravity=\"center_horizontal\"\n"
                + "    android:orientation=\"vertical\"\n"
                + "    android:padding=\"" + paddingDp + "dp\">\n\n"
                + "    <TextView\n"
                + "        android:id=\"@+id/tv_dialog_title\"\n"
                + "        android:layout_width=\"match_parent\"\n"
                + "        android:layout_height=\"wrap_content\"\n"
                + "        android:gravity=\"center\"\n"
                + "        android:text=\"" + dlgTitle.replace("\"", "&quot;") + "\"\n"
                + "        android:textColor=\"" + titleHex + "\"\n"
                + "        android:textSize=\"18sp\"\n"
                + "        android:textStyle=\"bold\" />\n\n"
                + "    <TextView\n"
                + "        android:id=\"@+id/tv_dialog_subtitle\"\n"
                + "        android:layout_width=\"match_parent\"\n"
                + "        android:layout_height=\"wrap_content\"\n"
                + "        android:layout_marginTop=\"4dp\"\n"
                + "        android:gravity=\"center\"\n"
                + "        android:text=\"" + dlgSubtitle.replace("\"", "&quot;") + "\"\n"
                + "        android:textColor=\"#00FF88\"\n"
                + "        android:textSize=\"12sp\" />\n\n"
                + "    <TextView\n"
                + "        android:id=\"@+id/tv_dialog_message\"\n"
                + "        android:layout_width=\"match_parent\"\n"
                + "        android:layout_height=\"wrap_content\"\n"
                + "        android:layout_marginTop=\"10dp\"\n"
                + "        android:gravity=\"center\"\n"
                + "        android:text=\"" + dlgMessage.replace("\"", "&quot;") + "\"\n"
                + "        android:textColor=\"" + textHex + "\"\n"
                + "        android:textSize=\"14sp\" />\n\n"
                + "    <LinearLayout\n"
                + "        android:layout_width=\"match_parent\"\n"
                + "        android:layout_height=\"44dp\"\n"
                + "        android:layout_marginTop=\"16dp\"\n"
                + "        android:orientation=\"horizontal\">\n"
                + (buttonCount >= 2 ?
                "        <Button\n"
                + "            android:id=\"@+id/btn_dialog_1\"\n"
                + "            android:layout_width=\"0dp\"\n"
                + "            android:layout_height=\"match_parent\"\n"
                + "            android:layout_weight=\"1\"\n"
                + "            android:text=\"" + btn1Text.replace("\"", "&quot;") + "\"\n"
                + "            android:textColor=\"" + textHex + "\" />\n" : "")
                + (buttonCount == 3 ?
                "        <Button\n"
                + "            android:id=\"@+id/btn_dialog_2\"\n"
                + "            android:layout_width=\"0dp\"\n"
                + "            android:layout_height=\"match_parent\"\n"
                + "            android:layout_weight=\"1\"\n"
                + "            android:text=\"" + btn2Text.replace("\"", "&quot;") + "\"\n"
                + "            android:textColor=\"" + textHex + "\" />\n" : "")
                + "        <Button\n"
                + "            android:id=\"@+id/btn_dialog_confirm\"\n"
                + "            android:layout_width=\"0dp\"\n"
                + "            android:layout_height=\"match_parent\"\n"
                + "            android:layout_weight=\"1\"\n"
                + "            android:text=\"" + btn3Text.replace("\"", "&quot;") + "\"\n"
                + "            android:textColor=\"" + titleHex + "\" />\n"
                + "    </LinearLayout>\n"
                + "</LinearLayout>";
    }

    private String generateDialogSmaliCode() {
        String safeTitle = dlgTitle.replace("\\", "\\\\").replace("\"", "\\\"");
        String safeSub = dlgSubtitle.replace("\\", "\\\\").replace("\"", "\\\"");
        String safeMsg = dlgMessage.replace("\\", "\\\\").replace("\"", "\\\"");
        String safeBtn1 = btn1Text.replace("\\", "\\\\").replace("\"", "\\\"");
        String safeBtn2 = btn2Text.replace("\\", "\\\\").replace("\"", "\\\"");
        String safeBtn3 = btn3Text.replace("\\", "\\\\").replace("\"", "\\\"");

        int radiusPx = Math.max(4, cornerRadiusDp * 3);
        int btnRadiusPx = Math.max(4, (cornerRadiusDp / 2) * 3);
        int strokePx = Math.max(1, borderWidthDp * 3);
        int padPx = Math.max(16, paddingDp * 3);
        String radiusFloatHex = String.format(java.util.Locale.US, "0x%08x", Float.floatToRawIntBits((float) radiusPx));
        String btnRadiusFloatHex = String.format(java.util.Locale.US, "0x%08x", Float.floatToRawIntBits((float) btnRadiusPx));

        StringBuilder sb = new StringBuilder();
        sb.append(".class public Lcom/morsalin/xmlcreator/MorsalinCustomDialog;\n");
        sb.append(".super Ljava/lang/Object;\n");
        sb.append(".source \"MorsalinCustomDialog.java\"\n\n");
        sb.append("# interfaces\n");
        sb.append(".implements Landroid/view/View$OnClickListener;\n\n");
        sb.append("# ====================================================================\n");
        sb.append("# Generated by Morsalin XML Creator — Advanced Dialog Maker\n");
        sb.append("# Package : com.morsalin.xmlcreator\n");
        sb.append("#\n");
        sb.append("# HOW TO CALL IN MainActivity.smali (inside onCreate before return-void):\n");
        sb.append("# invoke-static {p0}, Lcom/morsalin/xmlcreator/MorsalinCustomDialog;->show(Landroid/content/Context;)V\n");
        sb.append("# ====================================================================\n\n");

        sb.append("# instance fields\n");
        sb.append(".field private final dialog:Landroid/app/Dialog;\n\n");

        sb.append(".method public constructor <init>(Landroid/app/Dialog;)V\n");
        sb.append("    .locals 0\n\n");
        sb.append("    invoke-direct {p0}, Ljava/lang/Object;-><init>()V\n");
        sb.append("    iput-object p1, p0, Lcom/morsalin/xmlcreator/MorsalinCustomDialog;->dialog:Landroid/app/Dialog;\n");
        sb.append("    return-void\n");
        sb.append(".end method\n\n");

        sb.append(".method public onClick(Landroid/view/View;)V\n");
        sb.append("    .locals 1\n\n");
        sb.append("    iget-object v0, p0, Lcom/morsalin/xmlcreator/MorsalinCustomDialog;->dialog:Landroid/app/Dialog;\n");
        sb.append("    if-eqz v0, :cond_end\n");
        sb.append("    invoke-virtual {v0}, Landroid/app/Dialog;->dismiss()V\n");
        sb.append("    :cond_end\n");
        sb.append("    return-void\n");
        sb.append(".end method\n\n");

        sb.append(".method public static show(Landroid/content/Context;)V\n");
        sb.append("    .locals 9\n\n");
        sb.append("    if-nez p0, :cond_start\n");
        sb.append("    return-void\n\n");
        sb.append("    :cond_start\n");
        sb.append("    new-instance v0, Landroid/app/Dialog;\n");
        sb.append("    invoke-direct {v0, p0}, Landroid/app/Dialog;-><init>(Landroid/content/Context;)V\n");
        sb.append("    const/4 v1, 0x1\n");
        sb.append("    invoke-virtual {v0, v1}, Landroid/app/Dialog;->requestWindowFeature(I)Z\n\n");

        sb.append("    # Click listener instance to dismiss dialog on button click\n");
        sb.append("    new-instance v1, Lcom/morsalin/xmlcreator/MorsalinCustomDialog;\n");
        sb.append("    invoke-direct {v1, v0}, Lcom/morsalin/xmlcreator/MorsalinCustomDialog;-><init>(Landroid/app/Dialog;)V\n\n");

        sb.append("    # Root LinearLayout container\n");
        sb.append("    new-instance v2, Landroid/widget/LinearLayout;\n");
        sb.append("    invoke-direct {v2, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V\n");
        sb.append("    const/4 v3, 0x1\n");
        sb.append("    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->setOrientation(I)V\n");
        sb.append("    invoke-virtual {v2, v3}, Landroid/widget/LinearLayout;->setGravity(I)V\n");
        sb.append("    const/16 v3, 0x").append(Integer.toHexString(padPx)).append("\n");
        sb.append("    invoke-virtual {v2, v3, v3, v3, v3}, Landroid/widget/LinearLayout;->setPadding(IIII)V\n\n");

        sb.append("    # Dialog Background GradientDrawable\n");
        sb.append("    new-instance v3, Landroid/graphics/drawable/GradientDrawable;\n");
        sb.append("    invoke-direct {v3}, Landroid/graphics/drawable/GradientDrawable;-><init>()V\n");
        sb.append("    const-string v4, \"").append(bgHex).append("\"\n");
        sb.append("    invoke-static {v4}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I\n");
        sb.append("    move-result v4\n");
        sb.append("    invoke-virtual {v3, v4}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V\n");
        sb.append("    const v4, ").append(radiusFloatHex).append("\n");
        sb.append("    invoke-virtual {v3, v4}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V\n");
        sb.append("    const/16 v4, 0x").append(Integer.toHexString(strokePx)).append("\n");
        sb.append("    const-string v5, \"").append(borderHex).append("\"\n");
        sb.append("    invoke-static {v5}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I\n");
        sb.append("    move-result v5\n");
        sb.append("    invoke-virtual {v3, v4, v5}, Landroid/graphics/drawable/GradientDrawable;->setStroke(II)V\n");
        sb.append("    invoke-virtual {v2, v3}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V\n\n");

        sb.append("    # Title TextView\n");
        sb.append("    new-instance v3, Landroid/widget/TextView;\n");
        sb.append("    invoke-direct {v3, p0}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V\n");
        sb.append("    const-string v4, \"").append(safeTitle).append("\"\n");
        sb.append("    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V\n");
        sb.append("    const/high16 v4, 0x41900000\n");
        sb.append("    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setTextSize(F)V\n");
        sb.append("    const-string v4, \"").append(titleHex).append("\"\n");
        sb.append("    invoke-static {v4}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I\n");
        sb.append("    move-result v4\n");
        sb.append("    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setTextColor(I)V\n");
        sb.append("    const/16 v4, 0x11\n");
        sb.append("    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setGravity(I)V\n");
        sb.append("    invoke-virtual {v2, v3}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V\n\n");

        if (dlgSubtitle != null && !dlgSubtitle.trim().isEmpty()) {
            sb.append("    # Subtitle TextView\n");
            sb.append("    new-instance v3, Landroid/widget/TextView;\n");
            sb.append("    invoke-direct {v3, p0}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V\n");
            sb.append("    const-string v4, \"").append(safeSub).append("\"\n");
            sb.append("    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V\n");
            sb.append("    const/high16 v4, 0x41400000\n");
            sb.append("    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setTextSize(F)V\n");
            sb.append("    const-string v4, \"#00FF88\"\n");
            sb.append("    invoke-static {v4}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I\n");
            sb.append("    move-result v4\n");
            sb.append("    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setTextColor(I)V\n");
            sb.append("    const/16 v4, 0x11\n");
            sb.append("    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setGravity(I)V\n");
            sb.append("    invoke-virtual {v2, v3}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V\n\n");
        }

        sb.append("    # Message TextView\n");
        sb.append("    new-instance v3, Landroid/widget/TextView;\n");
        sb.append("    invoke-direct {v3, p0}, Landroid/widget/TextView;-><init>(Landroid/content/Context;)V\n");
        sb.append("    const-string v4, \"").append(safeMsg).append("\"\n");
        sb.append("    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V\n");
        sb.append("    const/high16 v4, 0x41600000\n");
        sb.append("    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setTextSize(F)V\n");
        sb.append("    const-string v4, \"").append(textHex).append("\"\n");
        sb.append("    invoke-static {v4}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I\n");
        sb.append("    move-result v4\n");
        sb.append("    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setTextColor(I)V\n");
        sb.append("    const/16 v4, 0x11\n");
        sb.append("    invoke-virtual {v3, v4}, Landroid/widget/TextView;->setGravity(I)V\n");
        sb.append("    const/16 v4, 0x18\n");
        sb.append("    const/4 v5, 0x0\n");
        sb.append("    invoke-virtual {v3, v5, v4, v5, v4}, Landroid/widget/TextView;->setPadding(IIII)V\n");
        sb.append("    invoke-virtual {v2, v3}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V\n\n");

        sb.append("    # Horizontal Button Row\n");
        sb.append("    new-instance v3, Landroid/widget/LinearLayout;\n");
        sb.append("    invoke-direct {v3, p0}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V\n");
        sb.append("    const/4 v4, 0x0\n");
        sb.append("    invoke-virtual {v3, v4}, Landroid/widget/LinearLayout;->setOrientation(I)V\n");
        sb.append("    new-instance v4, Landroid/widget/LinearLayout$LayoutParams;\n");
        sb.append("    const/4 v5, -0x2\n");
        sb.append("    const/high16 v6, 0x3f800000\n");
        sb.append("    const/4 v7, 0x0\n");
        sb.append("    invoke-direct {v4, v7, v5, v6}, Landroid/widget/LinearLayout$LayoutParams;-><init>(IIF)V\n");
        sb.append("    const/16 v5, 0x8\n");
        sb.append("    invoke-virtual {v4, v5, v5, v5, v5}, Landroid/widget/LinearLayout$LayoutParams;->setMargins(IIII)V\n\n");

        if (buttonCount >= 2) {
            sb.append("    # Button 1\n");
            sb.append("    new-instance v5, Landroid/widget/Button;\n");
            sb.append("    invoke-direct {v5, p0}, Landroid/widget/Button;-><init>(Landroid/content/Context;)V\n");
            sb.append("    const-string v6, \"").append(safeBtn1).append("\"\n");
            sb.append("    invoke-virtual {v5, v6}, Landroid/widget/Button;->setText(Ljava/lang/CharSequence;)V\n");
            sb.append("    const-string v6, \"").append(textHex).append("\"\n");
            sb.append("    invoke-static {v6}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I\n");
            sb.append("    move-result v6\n");
            sb.append("    invoke-virtual {v5, v6}, Landroid/widget/Button;->setTextColor(I)V\n");
            sb.append("    new-instance v6, Landroid/graphics/drawable/GradientDrawable;\n");
            sb.append("    invoke-direct {v6}, Landroid/graphics/drawable/GradientDrawable;-><init>()V\n");
            sb.append("    const-string v7, \"").append(btnBgHex).append("\"\n");
            sb.append("    invoke-static {v7}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I\n");
            sb.append("    move-result v7\n");
            sb.append("    invoke-virtual {v6, v7}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V\n");
            sb.append("    const v7, ").append(btnRadiusFloatHex).append("\n");
            sb.append("    invoke-virtual {v6, v7}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V\n");
            sb.append("    invoke-virtual {v5, v6}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V\n");
            sb.append("    invoke-virtual {v5, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V\n");
            sb.append("    invoke-virtual {v3, v5, v4}, Landroid/view/ViewGroup;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V\n\n");
        }

        if (buttonCount == 3) {
            sb.append("    # Button 2\n");
            sb.append("    new-instance v5, Landroid/widget/Button;\n");
            sb.append("    invoke-direct {v5, p0}, Landroid/widget/Button;-><init>(Landroid/content/Context;)V\n");
            sb.append("    const-string v6, \"").append(safeBtn2).append("\"\n");
            sb.append("    invoke-virtual {v5, v6}, Landroid/widget/Button;->setText(Ljava/lang/CharSequence;)V\n");
            sb.append("    const-string v6, \"").append(textHex).append("\"\n");
            sb.append("    invoke-static {v6}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I\n");
            sb.append("    move-result v6\n");
            sb.append("    invoke-virtual {v5, v6}, Landroid/widget/Button;->setTextColor(I)V\n");
            sb.append("    new-instance v6, Landroid/graphics/drawable/GradientDrawable;\n");
            sb.append("    invoke-direct {v6}, Landroid/graphics/drawable/GradientDrawable;-><init>()V\n");
            sb.append("    const-string v7, \"").append(btnBgHex).append("\"\n");
            sb.append("    invoke-static {v7}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I\n");
            sb.append("    move-result v7\n");
            sb.append("    invoke-virtual {v6, v7}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V\n");
            sb.append("    const v7, ").append(btnRadiusFloatHex).append("\n");
            sb.append("    invoke-virtual {v6, v7}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V\n");
            sb.append("    invoke-virtual {v5, v6}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V\n");
            sb.append("    invoke-virtual {v5, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V\n");
            sb.append("    invoke-virtual {v3, v5, v4}, Landroid/view/ViewGroup;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V\n\n");
        }

        sb.append("    # Confirm Button\n");
        sb.append("    new-instance v5, Landroid/widget/Button;\n");
        sb.append("    invoke-direct {v5, p0}, Landroid/widget/Button;-><init>(Landroid/content/Context;)V\n");
        sb.append("    const-string v6, \"").append(safeBtn3).append("\"\n");
        sb.append("    invoke-virtual {v5, v6}, Landroid/widget/Button;->setText(Ljava/lang/CharSequence;)V\n");
        sb.append("    const-string v6, \"").append(titleHex).append("\"\n");
        sb.append("    invoke-static {v6}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I\n");
        sb.append("    move-result v6\n");
        sb.append("    invoke-virtual {v5, v6}, Landroid/widget/Button;->setTextColor(I)V\n");
        sb.append("    new-instance v6, Landroid/graphics/drawable/GradientDrawable;\n");
        sb.append("    invoke-direct {v6}, Landroid/graphics/drawable/GradientDrawable;-><init>()V\n");
        sb.append("    const-string v7, \"").append(btnBgHex).append("\"\n");
        sb.append("    invoke-static {v7}, Landroid/graphics/Color;->parseColor(Ljava/lang/String;)I\n");
        sb.append("    move-result v7\n");
        sb.append("    invoke-virtual {v6, v7}, Landroid/graphics/drawable/GradientDrawable;->setColor(I)V\n");
        sb.append("    const v7, ").append(btnRadiusFloatHex).append("\n");
        sb.append("    invoke-virtual {v6, v7}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V\n");
        sb.append("    invoke-virtual {v5, v6}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V\n");
        sb.append("    invoke-virtual {v5, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V\n");
        sb.append("    invoke-virtual {v3, v5, v4}, Landroid/view/ViewGroup;->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V\n\n");

        sb.append("    invoke-virtual {v2, v3}, Landroid/view/ViewGroup;->addView(Landroid/view/View;)V\n");
        sb.append("    invoke-virtual {v0, v2}, Landroid/app/Dialog;->setContentView(Landroid/view/View;)V\n\n");

        sb.append("    invoke-virtual {v0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;\n");
        sb.append("    move-result-object v3\n");
        sb.append("    if-eqz v3, :cond_show\n");
        sb.append("    const v4, 0x106000d\n");
        sb.append("    invoke-virtual {v3, v4}, Landroid/view/Window;->setBackgroundDrawableResource(I)V\n\n");

        sb.append("    :cond_show\n");
        sb.append("    invoke-virtual {v0}, Landroid/app/Dialog;->show()V\n\n");

        sb.append("    # Opening Animation (").append(ANIM_MODES[openAnimIdx]).append(")\n");
        sb.append("    const/4 v3, 0x2\n");
        sb.append("    new-array v3, v3, [F\n");
        sb.append("    const/4 v4, 0x0\n");
        sb.append("    const v5, 0x3eb33333\n");
        sb.append("    aput v5, v3, v4\n");
        sb.append("    const/4 v4, 0x1\n");
        sb.append("    const/high16 v5, 0x3f800000\n");
        sb.append("    aput v5, v3, v4\n");
        sb.append("    const-string v4, \"scaleX\"\n");
        sb.append("    invoke-static {v2, v4, v3}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;\n");
        sb.append("    move-result-object v4\n");
        sb.append("    const-wide/16 v5, 0x168\n");
        sb.append("    invoke-virtual {v4, v5, v6}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;\n");
        sb.append("    invoke-virtual {v4}, Landroid/animation/ObjectAnimator;->start()V\n");
        sb.append("    const-string v4, \"scaleY\"\n");
        sb.append("    invoke-static {v2, v4, v3}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Ljava/lang/String;[F)Landroid/animation/ObjectAnimator;\n");
        sb.append("    move-result-object v4\n");
        sb.append("    invoke-virtual {v4, v5, v6}, Landroid/animation/ObjectAnimator;->setDuration(J)Landroid/animation/ObjectAnimator;\n");
        sb.append("    invoke-virtual {v4}, Landroid/animation/ObjectAnimator;->start()V\n");
        sb.append("    return-void\n");
        sb.append(".end method\n");
        return sb.toString();
    }

    private String generateDialogJavaCode() {
        return "package com.morsalin.xmlcreator;\n\n"
                + "import android.animation.ObjectAnimator;\n"
                + "import android.animation.PropertyValuesHolder;\n"
                + "import android.app.Dialog;\n"
                + "import android.content.Context;\n"
                + "import android.graphics.Color;\n"
                + "import android.graphics.drawable.GradientDrawable;\n"
                + "import android.view.Gravity;\n"
                + "import android.view.View;\n"
                + "import android.view.ViewGroup;\n"
                + "import android.view.Window;\n"
                + "import android.view.animation.OvershootInterpolator;\n"
                + "import android.widget.Button;\n"
                + "import android.widget.LinearLayout;\n"
                + "import android.widget.TextView;\n\n"
                + "/**\n"
                + " * Generated by Morsalin XML Creator — Advanced Dialog Maker\n"
                + " * Opening Animation: " + ANIM_MODES[openAnimIdx] + " | Closing Animation: " + ANIM_MODES[closeAnimIdx] + "\n"
                + " */\n"
                + "public class MorsalinCustomDialog {\n\n"
                + "    public static void show(Context context) {\n"
                + "        Dialog dialog = new Dialog(context);\n"
                + "        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);\n\n"
                + "        float density = context.getResources().getDisplayMetrics().density;\n"
                + "        int pad = Math.round(" + paddingDp + " * density);\n\n"
                + "        LinearLayout root = new LinearLayout(context);\n"
                + "        root.setOrientation(LinearLayout.VERTICAL);\n"
                + "        root.setGravity(Gravity.CENTER_HORIZONTAL);\n"
                + "        root.setPadding(pad, pad, pad, pad);\n\n"
                + "        GradientDrawable bg = new GradientDrawable();\n"
                + "        bg.setColor(Color.parseColor(\"" + bgHex + "\"));\n"
                + "        bg.setCornerRadius(" + cornerRadiusDp + " * density);\n"
                + "        bg.setStroke(Math.round(" + borderWidthDp + " * density), Color.parseColor(\"" + borderHex + "\"));\n"
                + "        root.setBackground(bg);\n\n"
                + "        TextView tvTitle = new TextView(context);\n"
                + "        tvTitle.setText(\"" + dlgTitle.replace("\"", "\\\"") + "\");\n"
                + "        tvTitle.setTextSize(18f);\n"
                + "        tvTitle.setTextColor(Color.parseColor(\"" + titleHex + "\"));\n"
                + "        tvTitle.setGravity(Gravity.CENTER);\n"
                + "        root.addView(tvTitle);\n\n"
                + "        TextView tvMsg = new TextView(context);\n"
                + "        tvMsg.setText(\"" + dlgMessage.replace("\"", "\\\"") + "\");\n"
                + "        tvMsg.setTextSize(14f);\n"
                + "        tvMsg.setTextColor(Color.parseColor(\"" + textHex + "\"));\n"
                + "        tvMsg.setGravity(Gravity.CENTER);\n"
                + "        root.addView(tvMsg);\n\n"
                + "        Button btnConfirm = new Button(context);\n"
                + "        btnConfirm.setText(\"" + btn3Text.replace("\"", "\\\"") + "\");\n"
                + "        btnConfirm.setTextColor(Color.parseColor(\"" + titleHex + "\"));\n"
                + "        btnConfirm.setOnClickListener(v -> dialog.dismiss());\n"
                + "        root.addView(btnConfirm);\n\n"
                + "        dialog.setContentView(root);\n"
                + "        if (dialog.getWindow() != null) {\n"
                + "            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);\n"
                + "            int w = (int) (context.getResources().getDisplayMetrics().widthPixels * " + (dialogWidthPct / 100f) + "f);\n"
                + "            dialog.getWindow().setLayout(w, ViewGroup.LayoutParams.WRAP_CONTENT);\n"
                + "        }\n"
                + "        dialog.show();\n\n"
                + "        // Opening Animation (" + ANIM_MODES[openAnimIdx] + ")\n"
                + "        ObjectAnimator.ofPropertyValuesHolder(root,\n"
                + "                PropertyValuesHolder.ofFloat(View.SCALE_X, 0.35f, 1f),\n"
                + "                PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.35f, 1f),\n"
                + "                PropertyValuesHolder.ofFloat(View.ALPHA, 0f, 1f))\n"
                + "                .setDuration(350).start();\n"
                + "    }\n"
                + "}\n";
    }

    private String buildJsonConfig() {
        try {
            JSONObject obj = new JSONObject();
            obj.put("dlgTitle", dlgTitle);
            obj.put("dlgSubtitle", dlgSubtitle);
            obj.put("dlgMessage", dlgMessage);
            obj.put("buttonCount", buttonCount);
            obj.put("btn1Text", btn1Text);
            obj.put("btn2Text", btn2Text);
            obj.put("btn3Text", btn3Text);
            obj.put("btn1Url", btn1Url);
            obj.put("btn2Url", btn2Url);
            obj.put("btn3Url", btn3Url);
            obj.put("bgHex", bgHex);
            obj.put("borderHex", borderHex);
            obj.put("btnBgHex", btnBgHex);
            obj.put("titleHex", titleHex);
            obj.put("textHex", textHex);
            obj.put("cornerRadiusDp", cornerRadiusDp);
            obj.put("borderWidthDp", borderWidthDp);
            obj.put("paddingDp", paddingDp);
            obj.put("dialogWidthPct", dialogWidthPct);
            obj.put("openAnimIdx", openAnimIdx);
            obj.put("closeAnimIdx", closeAnimIdx);
            return obj.toString();
        } catch (Exception e) {
            return "";
        }
    }

    private void loadFromJsonConfig(String json) {
        try {
            JSONObject obj = new JSONObject(json);
            dlgTitle = obj.optString("dlgTitle", dlgTitle);
            dlgSubtitle = obj.optString("dlgSubtitle", dlgSubtitle);
            dlgMessage = obj.optString("dlgMessage", dlgMessage);
            buttonCount = obj.optInt("buttonCount", 2);
            btn1Text = obj.optString("btn1Text", btn1Text);
            btn2Text = obj.optString("btn2Text", btn2Text);
            btn3Text = obj.optString("btn3Text", btn3Text);
            btn1Url = obj.optString("btn1Url", btn1Url);
            btn2Url = obj.optString("btn2Url", btn2Url);
            btn3Url = obj.optString("btn3Url", btn3Url);
            bgHex = obj.optString("bgHex", bgHex);
            borderHex = obj.optString("borderHex", borderHex);
            btnBgHex = obj.optString("btnBgHex", btnBgHex);
            titleHex = obj.optString("titleHex", titleHex);
            textHex = obj.optString("textHex", textHex);
            cornerRadiusDp = obj.optInt("cornerRadiusDp", 18);
            borderWidthDp = obj.optInt("borderWidthDp", 2);
            paddingDp = obj.optInt("paddingDp", 18);
            dialogWidthPct = obj.optInt("dialogWidthPct", 90);
            openAnimIdx = obj.optInt("openAnimIdx", 0);
            closeAnimIdx = obj.optInt("closeAnimIdx", 2);

            etTitle.setText(dlgTitle);
            etSubtitle.setText(dlgSubtitle);
            etMessage.setText(dlgMessage);
            etBtn1.setText(btn1Text);
            etBtn2.setText(btn2Text);
            etBtn3.setText(btn3Text);
            etBtn1Url.setText(btn1Url);
            etBtn2Url.setText(btn2Url);
            etBtn3Url.setText(btn3Url);
            seekRadius.setProgress(cornerRadiusDp);
            seekBorder.setProgress(borderWidthDp);
            seekPadding.setProgress(Math.max(0, paddingDp - 8));
            seekWidth.setProgress(Math.max(0, dialogWidthPct - 70));
        } catch (Exception ignored) {}
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        TransitionAnimationManager.applyBackward(this);
    }
}
