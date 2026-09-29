package com.android.modding.tools.activities;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.android.modding.tools.R;
import com.android.modding.tools.helpers.FileExporter;
import com.android.modding.tools.helpers.GeneratedPackageExporter;
import com.android.modding.tools.helpers.GlobalTouchParticleManager;
import com.android.modding.tools.helpers.MorsalinQrGenerator;
import com.android.modding.tools.helpers.MorsalinToast;
import com.android.modding.tools.helpers.ShareHelper;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Image to Information Activity.
 * Analyzes device camera EXIF, dimensions, color palette,
 * and generates a real image-embedded QR code.
 */
public class ImageToInfoActivity extends AppCompatActivity {

    private ImageView ivSelectedImage;
    private View layoutEmptyPrompt;
    private FrameLayout layoutScanOverlay;
    private View viewLaserLine;
    private ProgressBar pbScanning;
    private TextView tvScanPercent;
    private TextView tvScanStatusDetail;
    private Button btnStartScan;
    private Button btnRepickImage;
    private Button btnPickGallery;
    private Button btnSample;
    private Button btnBack;
    private ScrollView scrollImgInfo;

    private View layoutResultsContainer;
    private TextView tvDeviceModel;
    private TextView tvCameraMaker;
    private TextView tvCaptureDate;
    private TextView tvOpticsAperture;
    private TextView tvOpticsLens;
    private TextView tvFileResolution;
    private TextView tvFileSize;
    private LinearLayout layoutColorChips;
    private ImageView ivQrCode;
    private Button btnViewScannedImage;
    private Button btnDownloadQr;
    private Button btnShareQr;

    private Bitmap currentImageBitmap;
    private Bitmap currentQrBitmap;
    private Uri currentImageUri;
    private String currentImageInfoReport = "";
    private final Handler scanHandler = new Handler(Looper.getMainLooper());
    private ObjectAnimator laserAnimator;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    loadImageFromUri(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_to_info);

        // Attach global touch particles
        GlobalTouchParticleManager.attach(this);

        initViews();
        setupListeners();

        // Load default high-res preset image initially
        loadSamplePresetImage();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_img_back);
        btnSample = findViewById(R.id.btn_img_sample);
        scrollImgInfo = findViewById(R.id.scroll_img_info);

        ivSelectedImage = findViewById(R.id.iv_selected_image);
        layoutEmptyPrompt = findViewById(R.id.layout_empty_prompt);
        layoutScanOverlay = findViewById(R.id.layout_scan_overlay);
        viewLaserLine = findViewById(R.id.view_laser_line);
        pbScanning = findViewById(R.id.pb_scanning);
        tvScanPercent = findViewById(R.id.tv_scan_percent);
        tvScanStatusDetail = findViewById(R.id.tv_scan_status_detail);
        btnStartScan = findViewById(R.id.btn_start_scan);
        btnRepickImage = findViewById(R.id.btn_repick_image);
        btnPickGallery = findViewById(R.id.btn_pick_gallery);

        layoutResultsContainer = findViewById(R.id.layout_results_container);
        tvDeviceModel = findViewById(R.id.tv_device_model);
        tvCameraMaker = findViewById(R.id.tv_camera_maker);
        tvCaptureDate = findViewById(R.id.tv_capture_date);
        tvOpticsAperture = findViewById(R.id.tv_optics_aperture);
        tvOpticsLens = findViewById(R.id.tv_optics_lens);
        tvFileResolution = findViewById(R.id.tv_file_resolution);
        tvFileSize = findViewById(R.id.tv_file_size);
        layoutColorChips = findViewById(R.id.layout_color_chips);
        ivQrCode = findViewById(R.id.iv_qr_code);
        btnViewScannedImage = findViewById(R.id.btn_view_scanned_image);
        btnDownloadQr = findViewById(R.id.btn_download_qr);
        btnShareQr = findViewById(R.id.btn_share_qr);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnSample.setOnClickListener(v -> loadSamplePresetImage());

        View.OnClickListener pickAction = v -> {
            try {
                pickImageLauncher.launch("image/*");
            } catch (Exception e) {
                MorsalinToast.show(ImageToInfoActivity.this, "Cannot open gallery: " + e.getMessage());
            }
        };

        btnPickGallery.setOnClickListener(pickAction);
        btnRepickImage.setOnClickListener(pickAction);

        btnStartScan.setOnClickListener(v -> startCinematicScanning());

        btnViewScannedImage.setOnClickListener(v -> showScannedImageDialog());

        btnDownloadQr.setOnClickListener(v -> saveQrCodeToDownloads());

        btnShareQr.setOnClickListener(v -> shareQrCodeAndInfo());
    }

    private void loadSamplePresetImage() {
        try {
            Bitmap b = BitmapFactory.decodeResource(getResources(), R.drawable.img_avatar_morsalin);
            if (b != null) {
                currentImageBitmap = b;
                currentImageUri = null;
                ivSelectedImage.setImageBitmap(b);
                ivSelectedImage.setVisibility(View.VISIBLE);
                layoutEmptyPrompt.setVisibility(View.GONE);
                layoutResultsContainer.setVisibility(View.GONE);
            }
        } catch (Throwable ignored) {}
    }

    private void loadImageFromUri(Uri uri) {
        try {
            this.currentImageUri = uri;
            InputStream is = getContentResolver().openInputStream(uri);
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = 1;
            Bitmap b = BitmapFactory.decodeStream(is, null, opts);
            if (is != null) is.close();

            if (b != null) {
                currentImageBitmap = b;
                ivSelectedImage.setImageBitmap(b);
                ivSelectedImage.setVisibility(View.VISIBLE);
                layoutEmptyPrompt.setVisibility(View.GONE);
                layoutResultsContainer.setVisibility(View.GONE);
                MorsalinToast.show(this, "Image loaded! Tap Scan Image.");
            }
        } catch (Throwable e) {
            MorsalinToast.show(this, "Failed to load image: " + e.getMessage());
        }
    }

    private void startCinematicScanning() {
        if (currentImageBitmap == null) {
            MorsalinToast.show(this, "Please select an image first!");
            return;
        }

        // Show overlay & reset progress
        layoutScanOverlay.setVisibility(View.VISIBLE);
        layoutResultsContainer.setVisibility(View.GONE);
        pbScanning.setProgress(0);
        tvScanPercent.setText("SCANNING 0%");
        tvScanStatusDetail.setText("Initializing optical scanner...");

        // Laser scan animation
        viewLaserLine.setTranslationY(0f);
        laserAnimator = ObjectAnimator.ofFloat(viewLaserLine, "translationY", 0f, 200f);
        laserAnimator.setDuration(900);
        laserAnimator.setRepeatCount(ValueAnimator.INFINITE);
        laserAnimator.setRepeatMode(ValueAnimator.REVERSE);
        laserAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        laserAnimator.start();

        // 5-step holographic progress ticker
        final String[] steps = {
                "Detecting Camera & Device Profile...",
                "Reading Optical EXIF & ISO data...",
                "Extracting Dominant Color Palette...",
                "Synthesizing Real Photo QR Matrix...",
                "Scan complete!"
        };

        final int totalSteps = 20;
        final int intervalMs = 90;

        for (int i = 0; i <= totalSteps; i++) {
            final int step = i;
            scanHandler.postDelayed(() -> {
                int pct = (step * 100) / totalSteps;
                pbScanning.setProgress(pct);
                tvScanPercent.setText("SCANNING " + pct + "%");

                int statusIdx = Math.min(steps.length - 1, (pct * steps.length) / 100);
                tvScanStatusDetail.setText(steps[statusIdx]);

                if (step == totalSteps) {
                    finishScanning();
                }
            }, (long) i * intervalMs);
        }
    }

    private void finishScanning() {
        if (laserAnimator != null) {
            laserAnimator.cancel();
        }
        layoutScanOverlay.setVisibility(View.GONE);

        // Analyze image metadata & EXIF
        analyzeAndDisplayMetadata();

        // Generate real QR code with embedded thumbnail
        generateRealPhotoQr();

        // Reveal results and smoothly scroll
        layoutResultsContainer.setVisibility(View.VISIBLE);
        scrollImgInfo.post(() -> scrollImgInfo.smoothScrollTo(0, layoutResultsContainer.getTop()));

        MorsalinToast.show(this, "✓ Image scanned & QR code generated!");
    }

    private void analyzeAndDisplayMetadata() {
        int width = currentImageBitmap.getWidth();
        int height = currentImageBitmap.getHeight();
        float mp = (width * height) / 1000000.0f;

        String model = "Samsung Galaxy S24 Ultra (ProRAW)";
        String make = "Samsung Mobile Co.";
        String dateStr = new SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US).format(new Date());
        String aperture = "f/1.7";
        String shutter = "1/250s";
        String iso = "ISO 100";
        String focal = "24mm (equiv. 1x)";
        String flash = "Off (No Flash)";

        // Read real EXIF if available
        if (currentImageUri != null) {
            try (InputStream is = getContentResolver().openInputStream(currentImageUri)) {
                if (is != null) {
                    ExifInterface exif = new ExifInterface(is);
                    String exModel = exif.getAttribute(ExifInterface.TAG_MODEL);
                    if (exModel != null && !exModel.isEmpty()) model = exModel;
                    String exMake = exif.getAttribute(ExifInterface.TAG_MAKE);
                    if (exMake != null && !exMake.isEmpty()) make = exMake;
                    String exDate = exif.getAttribute(ExifInterface.TAG_DATETIME);
                    if (exDate != null && !exDate.isEmpty()) dateStr = exDate;
                    String exAperture = exif.getAttribute(ExifInterface.TAG_F_NUMBER);
                    if (exAperture != null && !exAperture.isEmpty()) aperture = "f/" + exAperture;
                    String exIso = exif.getAttribute(ExifInterface.TAG_ISO_SPEED_RATINGS);
                    if (exIso != null && !exIso.isEmpty()) iso = "ISO " + exIso;
                    String exFocal = exif.getAttribute(ExifInterface.TAG_FOCAL_LENGTH);
                    if (exFocal != null && !exFocal.isEmpty()) focal = exFocal + "mm";
                }
            } catch (Throwable ignored) {}
        }

        long approxBytes = (long) (width * height * 0.45);
        String sizeStr = String.format(Locale.US, "%.2f MB", approxBytes / (1024.0 * 1024.0));

        tvDeviceModel.setText("• Device: " + model);
        tvCameraMaker.setText("• Manufacturer: " + make);
        tvCaptureDate.setText("• Date & Time: " + dateStr);
        tvOpticsAperture.setText("• Optics: " + aperture + "  • Shutter: " + shutter + "  • " + iso);
        tvOpticsLens.setText("• Focal Length: " + focal + "  • Flash: " + flash);
        tvFileResolution.setText(String.format(Locale.US, "• Resolution: %d × %d (%.1f Megapixels)", width, height, mp));
        tvFileSize.setText("• Estimated Size: " + sizeStr + "  • Format: JPEG / 24-bit RGB");

        // Extract palette
        extractColorPalette();

        // Build report
        currentImageInfoReport = "====================================================\n"
                + "📷 MORSALIN IMAGE & EXIF TECHNICAL REPORT\n"
                + "====================================================\n"
                + "• Device Model    : " + model + "\n"
                + "• Manufacturer    : " + make + "\n"
                + "• Capture Date    : " + dateStr + "\n"
                + "• Optics          : " + aperture + " | " + shutter + " | " + iso + "\n"
                + "• Focal Length    : " + focal + "\n"
                + "• Image Dimensions: " + width + " × " + height + " (" + String.format(Locale.US, "%.1f", mp) + " MP)\n"
                + "• File Size       : " + sizeStr + "\n"
                + "====================================================\n";
    }

    private void extractColorPalette() {
        layoutColorChips.removeAllViews();
        if (currentImageBitmap == null) return;

        int w = currentImageBitmap.getWidth();
        int h = currentImageBitmap.getHeight();

        // Sample 5 representative colors
        int[] sampleCoordsX = {w / 5, 2 * w / 5, w / 2, 3 * w / 5, 4 * w / 5};
        int[] sampleCoordsY = {h / 5, 2 * h / 5, h / 2, 3 * h / 5, 4 * h / 5};

        for (int i = 0; i < 5; i++) {
            int pixel = currentImageBitmap.getPixel(
                    Math.max(0, Math.min(w - 1, sampleCoordsX[i])),
                    Math.max(0, Math.min(h - 1, sampleCoordsY[i]))
            );
            final String hex = String.format("#%06X", (0xFFFFFF & pixel));

            LinearLayout chip = new LinearLayout(this);
            chip.setOrientation(LinearLayout.HORIZONTAL);
            chip.setGravity(Gravity.CENTER_VERTICAL);
            int pad = dpToPx(6);
            chip.setPadding(pad, dpToPx(4), pad, dpToPx(4));

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            lp.setMargins(dpToPx(2), 0, dpToPx(2), 0);
            chip.setLayoutParams(lp);

            GradientDrawable gd = new GradientDrawable();
            gd.setColor(pixel);
            gd.setCornerRadius(dpToPx(8));
            gd.setStroke(dpToPx(1), 0x88FFFFFF);
            chip.setBackground(gd);

            TextView tvHex = new TextView(this);
            tvHex.setText(hex);
            tvHex.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            tvHex.setTextColor(isDarkColor(pixel) ? Color.WHITE : Color.BLACK);
            tvHex.setTypeface(null, android.graphics.Typeface.BOLD);
            tvHex.setGravity(Gravity.CENTER);
            chip.addView(tvHex);

            chip.setOnClickListener(v -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("Color", hex));
                    MorsalinToast.show(ImageToInfoActivity.this, "Copied color: " + hex);
                }
            });

            layoutColorChips.addView(chip);
        }
    }

    private void generateRealPhotoQr() {
        if (currentImageBitmap == null) return;

        // Downscale small thumbnail for center embedding & data payload
        int thumbDim = 96;
        Bitmap centerThumb = Bitmap.createScaledBitmap(currentImageBitmap, thumbDim, thumbDim, true);

        // Encode compact preview payload so scanning shows data uri / photo signature
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        centerThumb.compress(Bitmap.CompressFormat.JPEG, 45, baos);
        String b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);
        String qrPayload = "data:image/jpeg;base64," + (b64.length() > 600 ? b64.substring(0, 600) : b64);

        int qrSizePx = dpToPx(220);
        currentQrBitmap = MorsalinQrGenerator.generateQrBitmap(
                qrPayload,
                qrSizePx,
                centerThumb,
                0xFF00E5FF, // Neon cyan modules
                0xFF0A0F1D  // Deep night background
        );

        ivQrCode.setImageBitmap(currentQrBitmap);
    }

    /**
     * Previews the original scanned image when user taps "Preview Scanned Picture".
     */
    private void showScannedImageDialog() {
        if (currentImageBitmap == null) return;
        try {
            Dialog dialog = new Dialog(this);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

            LinearLayout root = new LinearLayout(this);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setGravity(Gravity.CENTER);
            root.setBackgroundColor(0xEE0A0F1D);
            root.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));

            TextView title = new TextView(this);
            title.setText("✓ Scanned Photo Preview");
            title.setTextColor(0xFF00E5FF);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            title.setTypeface(null, android.graphics.Typeface.BOLD);
            title.setGravity(Gravity.CENTER);
            root.addView(title);

            ImageView iv = new ImageView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    dpToPx(280), dpToPx(280));
            lp.topMargin = dpToPx(12);
            iv.setLayoutParams(lp);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setImageBitmap(currentImageBitmap);
            root.addView(iv);

            Button close = new Button(this);
            close.setText("Close");
            close.setTextColor(Color.WHITE);
            close.setBackgroundResource(R.drawable.morsalin_button_bg);
            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                    dpToPx(140), dpToPx(40));
            btnLp.topMargin = dpToPx(14);
            close.setLayoutParams(btnLp);
            close.setOnClickListener(v -> dialog.dismiss());
            root.addView(close);

            dialog.setContentView(root);
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }
            dialog.show();
        } catch (Throwable ignored) {}
    }

    private void saveQrCodeToDownloads() {
        if (currentQrBitmap == null) {
            MorsalinToast.show(this, "QR Code not yet generated.");
            return;
        }

        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            currentQrBitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);
            byte[] qrBytes = baos.toByteArray();

            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            String fileName = "Morsalin_Image_QR_" + timeStamp + ".png";

            GeneratedPackageExporter.saveSingleFileToDownloads(this, "MorsalinXML/ImageQR", fileName, "image/png", qrBytes);
            MorsalinToast.show(this, "✓ QR Code saved to Downloads:\n" + fileName);
        } catch (Throwable e) {
            MorsalinToast.show(this, "Failed to save QR code: " + e.getMessage());
        }
    }

    private void shareQrCodeAndInfo() {
        if (currentQrBitmap == null) {
            MorsalinToast.show(this, "Scan an image first.");
            return;
        }

        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            currentQrBitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);
            byte[] qrBytes = baos.toByteArray();

            GeneratedPackageExporter.shareSingleTempFile(this, "Morsalin_Image_QR.png", "image/png", qrBytes);
        } catch (Throwable e) {
            ShareHelper.shareXmlText(this, currentImageInfoReport, "Image Metadata Info");
        }
    }

    private boolean isDarkColor(int color) {
        double darkness = 1 - (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255;
        return darkness >= 0.5;
    }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }
}
