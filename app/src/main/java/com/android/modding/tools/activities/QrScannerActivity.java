package com.android.modding.tools.activities;

import android.Manifest;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.Camera;
import androidx.camera.core.CameraControl;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;

import com.android.modding.tools.R;
import com.android.modding.tools.helpers.FastNavigator;
import com.android.modding.tools.helpers.GlobalTouchParticleManager;
import com.android.modding.tools.helpers.MorsalinQrGenerator;
import com.android.modding.tools.helpers.MorsalinToast;
import com.android.modding.tools.helpers.QrHistoryManager;
import com.android.modding.tools.helpers.TransitionAnimationManager;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.PlanarYUVLuminanceSource;
import com.google.zxing.RGBLuminanceSource;
import com.google.zxing.Result;
import com.google.zxing.common.HybridBinarizer;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class QrScannerActivity extends AppCompatActivity {

    private PreviewView cameraPreviewView;
    private View viewLaserLine;
    private View layoutPermissionDenied;
    private View layoutCameraBackdrop;
    private ProgressBar pbCameraLoading;
    private TextView tvCameraStatus;
    private TextView tvHudLensMode;
    private TextView tvHudZoomLevel;

    private Button btnTorch;
    private Button btnFlipCamera;
    private Button btnZoomToggle;
    private Button btnBatchMode;

    private View cardResult;
    private TextView tvResultType;
    private EditText etResultContent;
    private Button btnActionOpen;
    private Button btnActionWifi;
    private Button btnActionEditor;
    private Button btnActionDecrypt;
    private Button btnActionCopy;
    private Button btnActionShare;
    private Button btnScanAgain;

    private ProcessCameraProvider cameraProvider;
    private Camera camera;
    private boolean isTorchOn = false;
    private int lensFacing = CameraSelector.LENS_FACING_BACK;
    private boolean isScanningPaused = false;
    private boolean isBatchMode = false;
    private int currentZoomStep = 0; // 0=1.0x, 1=2.0x, 2=3.0x
    private float[] zoomLevels = {0.0f, 0.4f, 0.75f};

    private boolean isCameraStarting = false;
    private boolean isCameraBound = false;
    private ExecutorService cameraExecutor;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    if (layoutPermissionDenied != null) layoutPermissionDenied.setVisibility(View.GONE);
                    startCamera();
                } else {
                    if (layoutPermissionDenied != null) layoutPermissionDenied.setVisibility(View.VISIBLE);
                }
            });

    private final ActivityResultLauncher<String> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    decodeImageUri(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_scanner);

        GlobalTouchParticleManager.attach(this);
        cameraExecutor = Executors.newSingleThreadExecutor();

        initViews();
        startLaserAnimation();
        checkAndRequestCamera();

        // Check if opened with a test payload from QrGeneratorActivity
        String testPayload = getIntent().getStringExtra("EXTRA_TEST_PAYLOAD");
        if (testPayload != null && !testPayload.isEmpty()) {
            onCodeDetected(testPayload, "TEST_QR");
        }
    }

    private void initViews() {
        findViewById(R.id.btn_qr_back).setOnClickListener(v -> {
            finish();
            TransitionAnimationManager.applyBackward(this);
        });

        // Top navigation buttons
        Button btnOpenGenerator = findViewById(R.id.btn_qr_open_generator);
        if (btnOpenGenerator != null) {
            btnOpenGenerator.setOnClickListener(v -> {
                FastNavigator.startActivityFast(this, new Intent(this, QrGeneratorActivity.class));
            });
        }

        Button btnOpenHistory = findViewById(R.id.btn_qr_open_history);
        if (btnOpenHistory != null) {
            btnOpenHistory.setOnClickListener(v -> {
                FastNavigator.startActivityFast(this, new Intent(this, QrHistoryActivity.class));
            });
        }

        cameraPreviewView = findViewById(R.id.camera_preview_view);
        if (cameraPreviewView != null) {
            cameraPreviewView.setScaleType(PreviewView.ScaleType.FILL_CENTER);
            // Monitor camera stream state to smoothly reveal camera frames
            cameraPreviewView.getPreviewStreamState().observe(this, state -> {
                if (state == PreviewView.StreamState.STREAMING) {
                    if (layoutCameraBackdrop != null) {
                        layoutCameraBackdrop.animate().alpha(0f).setDuration(200).withEndAction(() -> {
                            layoutCameraBackdrop.setVisibility(View.GONE);
                        }).start();
                    }
                }
            });
        }

        viewLaserLine = findViewById(R.id.view_qr_laser_line);
        layoutCameraBackdrop = findViewById(R.id.layout_camera_backdrop);
        pbCameraLoading = findViewById(R.id.pb_camera_loading);
        tvCameraStatus = findViewById(R.id.tv_camera_status);
        tvHudLensMode = findViewById(R.id.tv_hud_lens_mode);
        tvHudZoomLevel = findViewById(R.id.tv_hud_zoom_level);

        layoutPermissionDenied = findViewById(R.id.layout_camera_permission_denied);
        Button btnGrantPermission = findViewById(R.id.btn_grant_camera_permission);
        if (btnGrantPermission != null) {
            btnGrantPermission.setOnClickListener(v -> checkAndRequestCamera());
        }

        btnTorch = findViewById(R.id.btn_qr_torch);
        btnFlipCamera = findViewById(R.id.btn_qr_flip_camera);
        btnZoomToggle = findViewById(R.id.btn_qr_zoom_toggle);
        btnBatchMode = findViewById(R.id.btn_qr_batch_mode);

        btnTorch.setOnClickListener(v -> toggleTorch());
        btnFlipCamera.setOnClickListener(v -> flipCamera());
        btnZoomToggle.setOnClickListener(v -> cycleZoom());
        btnBatchMode.setOnClickListener(v -> toggleBatchMode());

        findViewById(R.id.btn_qr_scan_gallery).setOnClickListener(v -> galleryLauncher.launch("image/*"));
        findViewById(R.id.btn_qr_open_studio_card).setOnClickListener(v -> {
            FastNavigator.startActivityFast(this, new Intent(this, QrGeneratorActivity.class));
        });
        findViewById(R.id.btn_qr_sample_code).setOnClickListener(v -> showSampleQrDialog());
        findViewById(R.id.btn_qr_history_card).setOnClickListener(v -> {
            FastNavigator.startActivityFast(this, new Intent(this, QrHistoryActivity.class));
        });

        // Result Card Views
        cardResult = findViewById(R.id.card_qr_result);
        tvResultType = findViewById(R.id.tv_qr_result_type);
        etResultContent = findViewById(R.id.et_qr_result_content);
        btnScanAgain = findViewById(R.id.btn_qr_scan_again);
        btnActionOpen = findViewById(R.id.btn_qr_action_open);
        btnActionWifi = findViewById(R.id.btn_qr_action_wifi);
        btnActionEditor = findViewById(R.id.btn_qr_action_editor);
        btnActionDecrypt = findViewById(R.id.btn_qr_action_decrypt);
        btnActionCopy = findViewById(R.id.btn_qr_action_copy);
        btnActionShare = findViewById(R.id.btn_qr_action_share);

        btnScanAgain.setOnClickListener(v -> resumeScanning());

        btnActionCopy.setOnClickListener(v -> {
            String text = etResultContent.getText().toString();
            if (!text.isEmpty()) {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard != null) {
                    clipboard.setPrimaryClip(ClipData.newPlainText("QR Code", text));
                    MorsalinToast.show(this, R.drawable.ic_content_copy, "Copied", "Content copied to clipboard!");
                }
            }
        });

        btnActionShare.setOnClickListener(v -> {
            String text = etResultContent.getText().toString();
            if (!text.isEmpty()) {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_TEXT, text);
                startActivity(Intent.createChooser(shareIntent, "Share QR Content"));
            }
        });

        btnActionOpen.setOnClickListener(v -> {
            String text = etResultContent.getText().toString().trim();
            if (!text.isEmpty()) {
                if (!text.startsWith("http://") && !text.startsWith("https://")) {
                    text = "https://" + text;
                }
                try {
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(text));
                    startActivity(browserIntent);
                } catch (Exception e) {
                    Toast.makeText(this, "Cannot open URL: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnActionWifi.setOnClickListener(v -> showWifiDetailsDialog(etResultContent.getText().toString()));

        btnActionEditor.setOnClickListener(v -> {
            String text = etResultContent.getText().toString();
            Intent intent = new Intent(this, CodeEditorActivity.class);
            intent.putExtra("EXTRA_IMPORTED_XML", text);
            FastNavigator.startActivityFast(this, intent);
        });

        btnActionDecrypt.setOnClickListener(v -> {
            String text = etResultContent.getText().toString();
            Intent intent = new Intent(this, TextEncryptDecryptActivity.class);
            intent.putExtra("EXTRA_INPUT_TEXT", text);
            FastNavigator.startActivityFast(this, intent);
        });
    }

    private void startLaserAnimation() {
        if (viewLaserLine != null) {
            TranslateAnimation animation = new TranslateAnimation(
                    Animation.RELATIVE_TO_PARENT, 0.0f,
                    Animation.RELATIVE_TO_PARENT, 0.0f,
                    Animation.RELATIVE_TO_PARENT, 0.0f,
                    Animation.RELATIVE_TO_PARENT, 0.95f
            );
            animation.setDuration(2200);
            animation.setRepeatCount(Animation.INFINITE);
            animation.setRepeatMode(Animation.REVERSE);
            animation.setInterpolator(new LinearInterpolator());
            viewLaserLine.startAnimation(animation);
        }
    }

    private void checkAndRequestCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            if (layoutPermissionDenied != null) layoutPermissionDenied.setVisibility(View.GONE);
            startCamera();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void startCamera() {
        if (isCameraStarting || cameraPreviewView == null) return;
        isCameraStarting = true;

        if (layoutCameraBackdrop != null) {
            layoutCameraBackdrop.setVisibility(View.VISIBLE);
            layoutCameraBackdrop.setAlpha(1f);
        }
        if (tvCameraStatus != null) {
            tvCameraStatus.setText("Connecting Live Lens...");
        }

        cameraPreviewView.post(() -> {
            ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                    ProcessCameraProvider.getInstance(QrScannerActivity.this);
            cameraProviderFuture.addListener(() -> {
                isCameraStarting = false;
                try {
                    cameraProvider = cameraProviderFuture.get();
                    bindCameraUseCases();
                } catch (ExecutionException | InterruptedException e) {
                    if (tvCameraStatus != null) {
                        tvCameraStatus.setText("Camera Unavailable (Hardware Error)");
                    }
                    if (pbCameraLoading != null) pbCameraLoading.setVisibility(View.GONE);
                }
            }, ContextCompat.getMainExecutor(QrScannerActivity.this));
        });
    }

    private void bindCameraUseCases() {
        if (cameraProvider == null || cameraPreviewView == null) return;

        try {
            cameraProvider.unbindAll();
        } catch (Exception ignored) {}

        CameraSelector cameraSelector;
        try {
            CameraSelector preferred = (lensFacing == CameraSelector.LENS_FACING_FRONT)
                    ? CameraSelector.DEFAULT_FRONT_CAMERA
                    : CameraSelector.DEFAULT_BACK_CAMERA;
            if (cameraProvider.hasCamera(preferred)) {
                cameraSelector = preferred;
            } else {
                CameraSelector other = (lensFacing == CameraSelector.LENS_FACING_FRONT)
                        ? CameraSelector.DEFAULT_BACK_CAMERA
                        : CameraSelector.DEFAULT_FRONT_CAMERA;
                if (cameraProvider.hasCamera(other)) {
                    cameraSelector = other;
                    lensFacing = (lensFacing == CameraSelector.LENS_FACING_FRONT)
                            ? CameraSelector.LENS_FACING_BACK
                            : CameraSelector.LENS_FACING_FRONT;
                } else {
                    cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;
                }
            }
        } catch (Exception e) {
            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;
        }

        if (tvHudLensMode != null) {
            tvHudLensMode.setText(lensFacing == CameraSelector.LENS_FACING_FRONT ? "LENS: FRONT" : "LENS: BACK");
        }

        Preview preview = new Preview.Builder().build();
        preview.setSurfaceProvider(cameraPreviewView.getSurfaceProvider());

        ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build();

        imageAnalysis.setAnalyzer(cameraExecutor, this::analyzeImageProxy);

        try {
            camera = cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);
            isCameraBound = true;
        } catch (Exception e) {
            isCameraBound = false;
            if (tvCameraStatus != null) {
                tvCameraStatus.setText("Virtual Mode Active (No Live Camera Feed)");
            }
            if (pbCameraLoading != null) pbCameraLoading.setVisibility(View.GONE);
        }
    }

    private void analyzeImageProxy(@NonNull ImageProxy image) {
        if (isScanningPaused && !isBatchMode) {
            image.close();
            return;
        }

        try {
            ByteBuffer buffer = image.getPlanes()[0].getBuffer();
            byte[] bytes = new byte[buffer.remaining()];
            buffer.get(bytes);

            int width = image.getWidth();
            int height = image.getHeight();
            int rotation = image.getImageInfo().getRotationDegrees();

            byte[] finalBytes = bytes;
            int finalW = width;
            int finalH = height;

            if (rotation == 90) {
                finalBytes = rotateY90(bytes, width, height);
                finalW = height;
                finalH = width;
            } else if (rotation == 270) {
                finalBytes = rotateY270(bytes, width, height);
                finalW = height;
                finalH = width;
            } else if (rotation == 180) {
                finalBytes = rotateY180(bytes, width, height);
            }

            PlanarYUVLuminanceSource source = new PlanarYUVLuminanceSource(
                    finalBytes, finalW, finalH, 0, 0, finalW, finalH, false);
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));

            MultiFormatReader reader = new MultiFormatReader();
            Result result = null;
            try {
                result = reader.decodeWithState(bitmap);
            } catch (Exception e) {
                if (finalBytes != bytes) {
                    PlanarYUVLuminanceSource rawSource = new PlanarYUVLuminanceSource(
                            bytes, width, height, 0, 0, width, height, false);
                    result = reader.decodeWithState(new BinaryBitmap(new HybridBinarizer(rawSource)));
                }
            }

            if (result != null && result.getText() != null && !result.getText().isEmpty()) {
                final Result finalResult = result;
                runOnUiThread(() -> onCodeDetected(finalResult.getText(), finalResult.getBarcodeFormat().toString()));
            }
        } catch (Exception ignored) {
            // Frame does not contain valid barcode
        } finally {
            image.close();
        }
    }

    private byte[] rotateY90(byte[] data, int width, int height) {
        byte[] y = new byte[width * height];
        int i = 0;
        for (int x = 0; x < width; x++) {
            for (int r = height - 1; r >= 0; r--) {
                y[i++] = data[r * width + x];
            }
        }
        return y;
    }

    private byte[] rotateY270(byte[] data, int width, int height) {
        byte[] y = new byte[width * height];
        int i = 0;
        for (int x = width - 1; x >= 0; x--) {
            for (int r = 0; r < height; r++) {
                y[i++] = data[r * width + x];
            }
        }
        return y;
    }

    private byte[] rotateY180(byte[] data, int width, int height) {
        byte[] y = new byte[width * height];
        int total = width * height;
        for (int i = 0; i < total; i++) {
            y[i] = data[total - 1 - i];
        }
        return y;
    }

    private void onCodeDetected(String text, String format) {
        if (isScanningPaused && !isBatchMode) return;

        vibrateScanSuccess();

        // Save to History automatically
        String detectedType = QrHistoryManager.detectType(text, "QR_CODE");
        QrHistoryManager.addEntry(this, text, format, detectedType, false);

        if (!isBatchMode) {
            isScanningPaused = true;
        }

        if (cardResult != null) {
            cardResult.setVisibility(View.VISIBLE);
            cardResult.setAlpha(0f);
            cardResult.animate().alpha(1f).setDuration(220).start();
        }

        if (tvResultType != null) {
            tvResultType.setText("DETECTED (" + format + " • " + detectedType + ")");
        }
        if (etResultContent != null) {
            etResultContent.setText(text);
        }

        // Configure Smart Action Buttons based on type
        boolean isUrl = "URL".equals(detectedType);
        boolean isWifi = "WIFI".equals(detectedType);
        boolean isCode = "SMALI_CODE".equals(detectedType);
        boolean isEncrypted = "BASE64".equals(detectedType);

        if (btnActionOpen != null) btnActionOpen.setVisibility(isUrl ? View.VISIBLE : View.GONE);
        if (btnActionWifi != null) btnActionWifi.setVisibility(isWifi ? View.VISIBLE : View.GONE);
        if (btnActionEditor != null) btnActionEditor.setVisibility(isCode ? View.VISIBLE : View.GONE);
        if (btnActionDecrypt != null) btnActionDecrypt.setVisibility(isEncrypted ? View.VISIBLE : View.GONE);

        MorsalinToast.show(this, R.drawable.ic_qr_code, "Decoded: " + format,
                isBatchMode ? "Batch logged to history!" : "Scanned successfully!");
    }

    private void resumeScanning() {
        isScanningPaused = false;
        if (cardResult != null) {
            cardResult.setVisibility(View.GONE);
        }
    }

    private void toggleTorch() {
        if (camera != null && camera.getCameraInfo().hasFlashUnit()) {
            CameraControl control = camera.getCameraControl();
            isTorchOn = !isTorchOn;
            control.enableTorch(isTorchOn);
            btnTorch.setText(isTorchOn ? "Flash: ON" : "Flash");
        } else {
            Toast.makeText(this, "Flashlight unavailable", Toast.LENGTH_SHORT).show();
        }
    }

    private void flipCamera() {
        lensFacing = (lensFacing == CameraSelector.LENS_FACING_BACK)
                ? CameraSelector.LENS_FACING_FRONT
                : CameraSelector.LENS_FACING_BACK;
        bindCameraUseCases();
    }

    private void cycleZoom() {
        if (camera == null) return;
        currentZoomStep = (currentZoomStep + 1) % zoomLevels.length;
        float zoom = zoomLevels[currentZoomStep];
        camera.getCameraControl().setLinearZoom(zoom);

        String label = (currentZoomStep == 0) ? "1.0x" : (currentZoomStep == 1 ? "2.0x" : "3.0x");
        if (tvHudZoomLevel != null) tvHudZoomLevel.setText("ZOOM: " + label);
        if (btnZoomToggle != null) btnZoomToggle.setText("Zoom: " + label);
    }

    private void toggleBatchMode() {
        isBatchMode = !isBatchMode;
        if (btnBatchMode != null) {
            btnBatchMode.setText(isBatchMode ? "Batch: ON" : "Batch: OFF");
        }
        MorsalinToast.show(this, R.drawable.ic_settings_anim, "Batch Scanner",
                isBatchMode ? "Continuous scan mode active (auto-logs to history)" : "Single scan mode active");
    }

    private void vibrateScanSuccess() {
        try {
            Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (v != null && v.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v.vibrate(VibrationEffect.createOneShot(80, VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    v.vibrate(80);
                }
            }
        } catch (Throwable ignored) {}
    }

    private void showWifiDetailsDialog(String wifiRaw) {
        String ssid = "";
        String pass = "";
        String sec = "WPA/WPA2";

        try {
            if (wifiRaw.contains("S:")) {
                ssid = wifiRaw.substring(wifiRaw.indexOf("S:") + 2);
                if (ssid.contains(";")) ssid = ssid.substring(0, ssid.indexOf(";"));
            }
            if (wifiRaw.contains("P:")) {
                pass = wifiRaw.substring(wifiRaw.indexOf("P:") + 2);
                if (pass.contains(";")) pass = pass.substring(0, pass.indexOf(";"));
            }
            if (wifiRaw.contains("T:")) {
                sec = wifiRaw.substring(wifiRaw.indexOf("T:") + 2);
                if (sec.contains(";")) sec = sec.substring(0, sec.indexOf(";"));
            }
        } catch (Exception ignored) {}

        final String finalPass = pass;
        new AlertDialog.Builder(this)
                .setTitle("WiFi Network Decoded")
                .setMessage("SSID: " + ssid + "\nPassword: " + pass + "\nSecurity: " + sec)
                .setPositiveButton("Copy Password", (dialog, which) -> {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("WiFi Password", finalPass));
                        MorsalinToast.show(this, R.drawable.ic_content_copy, "Password Copied", "WiFi password copied!");
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void showSampleQrDialog() {
        String[] samples = {
                "🌐 Telegram Modding Channel URL",
                "📶 CyberLab 5G WiFi Network",
                "⚡ Smali Bytecode Toast Payload",
                "🔒 Base64 Encrypted Token",
                "📇 Developer Contact (vCard)"
        };

        new AlertDialog.Builder(this)
                .setTitle("Select Sample QR to Test")
                .setItems(samples, (dialog, which) -> {
                    String payload = "";
                    switch (which) {
                        case 0:
                            payload = "https://t.me/anonymous_modder_king";
                            break;
                        case 1:
                            payload = "WIFI:S:CyberLab_5G;T:WPA;P:MorsalinRoot2026;;";
                            break;
                        case 2:
                            payload = "const-string v0, \"[Morsalin Mod Active]\"\ninvoke-static {p0, v0, 1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;\nmove-result-object v0\ninvoke-virtual {v0}, Landroid/widget/Toast;->show()V";
                            break;
                        case 3:
                            payload = "TW9yc2FsaW4gQ3liZXIgTW9kZGluZyBLaW5nIDIwMjYgLSBTZWN1cmUgVG9rZW4=";
                            break;
                        case 4:
                            payload = "BEGIN:VCARD\nVERSION:3.0\nFN:Morsalin King\nTEL:+8801700000000\nEMAIL:morsalin@dev.bd\nORG:Morsalin Modding Team\nEND:VCARD";
                            break;
                    }
                    decodeSamplePayload(payload, samples[which]);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void decodeSamplePayload(String payload, String label) {
        try {
            Bitmap sampleBitmap = MorsalinQrGenerator.generateQrBitmap(
                    payload, 512, null, 0xFF00E5FF, 0xFF040E17
            );
            decodeBitmap(sampleBitmap, label);
        } catch (Exception e) {
            onCodeDetected(payload, "SAMPLE_QR");
        }
    }

    private void decodeBitmap(Bitmap bitmap, String sourceLabel) {
        if (bitmap == null) {
            Toast.makeText(this, "Failed to decode image.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            int[] pixels = new int[width * height];
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height);

            RGBLuminanceSource source = new RGBLuminanceSource(width, height, pixels);
            BinaryBitmap binaryBitmap = new BinaryBitmap(new HybridBinarizer(source));

            MultiFormatReader reader = new MultiFormatReader();
            Result result = reader.decode(binaryBitmap);

            if (result != null && result.getText() != null) {
                MorsalinToast.show(this, R.drawable.ic_qr_code, "Decoded: " + sourceLabel, "QR extracted!");
                onCodeDetected(result.getText(), result.getBarcodeFormat().toString());
            } else {
                Toast.makeText(this, "No QR or barcode found in " + sourceLabel, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Scan error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void decodeImageUri(Uri uri) {
        try (InputStream is = getContentResolver().openInputStream(uri)) {
            Bitmap bitmap = BitmapFactory.decodeStream(is);
            decodeBitmap(bitmap, "Gallery Image");
        } catch (Exception e) {
            Toast.makeText(this, "Error reading image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            if (layoutPermissionDenied != null) layoutPermissionDenied.setVisibility(View.GONE);
            if (!isCameraBound && !isCameraStarting) {
                startCamera();
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (cameraProvider != null) {
            try {
                cameraProvider.unbindAll();
                isCameraBound = false;
            } catch (Exception ignored) {}
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cameraExecutor != null) {
            cameraExecutor.shutdown();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        TransitionAnimationManager.applyBackward(this);
    }
}
