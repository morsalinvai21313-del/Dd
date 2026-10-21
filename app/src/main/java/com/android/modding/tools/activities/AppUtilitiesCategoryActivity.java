package com.android.modding.tools.activities;

import com.android.modding.tools.R;
import com.android.modding.tools.helpers.GlobalTouchParticleManager;
import com.android.modding.tools.helpers.MorsalinToast;
import com.android.modding.tools.helpers.SocialButtonAnimationHelper;
import com.android.modding.tools.helpers.TransitionAnimationManager;
import com.android.modding.tools.generators.XmlParser;

import android.app.Dialog;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import android.net.Uri;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class AppUtilitiesCategoryActivity extends AppCompatActivity {

    private ActivityResultLauncher<String[]> xmlFilePickerLauncher;
    private EditText activeDialogXmlInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_app_utilities);

        xmlFilePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                this::onXmlFileSelected
        );

        initViews();
    }

    private void initViews() {
        findViewById(R.id.btn_category_back).setOnClickListener(v -> com.android.modding.tools.helpers.FastNavigator.finishFast(this));

        View.OnClickListener openAbout = v -> {
            com.android.modding.tools.dialogs.MorsalinDialogHelper.showAboutDialog(this);
        };

        findViewById(R.id.btn_category_about).setOnClickListener(openAbout);

        // Social micro-animations
        SocialButtonAnimationHelper.bindSocialButtons(findViewById(android.R.id.content), this);

        // 4 Utility actions
        findViewById(R.id.btn_util_history).setOnClickListener(v -> launchTool(HistoryActivity.class));

        findViewById(R.id.btn_util_import).setOnClickListener(v -> showImportDialog());

        findViewById(R.id.btn_util_presets).setOnClickListener(v -> launchTool(PresetsActivity.class));

        findViewById(R.id.btn_util_settings).setOnClickListener(v -> launchTool(SettingsActivity.class));
    }

    private void launchTool(Class<?> activityClass) {
        Intent intent = new Intent(this, activityClass);
        com.android.modding.tools.helpers.FastNavigator.startActivityFast(this, intent);
    }

    private void showImportDialog() {
        com.android.modding.tools.dialogs.ImportXmlDialogHelper.show(this, inputField -> {
            activeDialogXmlInput = inputField;
            try {
                xmlFilePickerLauncher.launch(new String[]{"text/xml", "application/xml", "text/plain", "*/*"});
            } catch (Exception e) {
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.setType("*/*");
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                try {
                    startActivityForResult(Intent.createChooser(intent, "Choose XML File"), 2002);
                } catch (Exception ex) {
                    Toast.makeText(this, "No file browser found: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void onXmlFileSelected(Uri uri) {
        if (uri == null) return;
        try {
            String fileName = getFileNameFromUri(uri);
            StringBuilder sb = new StringBuilder();
            try (InputStream is = getContentResolver().openInputStream(uri);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                boolean first = true;
                while ((line = reader.readLine()) != null) {
                    if (!first) sb.append("\n");
                    sb.append(line);
                    first = false;
                }
            }
            String xmlContent = sb.toString().trim();
            if (xmlContent.startsWith("\uFEFF")) {
                xmlContent = xmlContent.substring(1).trim();
            }
            if (xmlContent.isEmpty()) {
                MorsalinToast.show(this, R.drawable.ic_download, "Empty File", "The selected file is empty.");
                return;
            }
            if (activeDialogXmlInput != null) {
                activeDialogXmlInput.setText(xmlContent);
            }
            MorsalinToast.show(this, R.drawable.ic_folder_open, "XML File Loaded",
                    "Loaded " + fileName + " (" + xmlContent.length() + " chars)");
        } catch (Exception e) {
            MorsalinToast.show(this, R.drawable.ic_download, "Load Failed", "Could not read file: " + e.getMessage());
        }
    }

    private String getFileNameFromUri(Uri uri) {
        if (uri == null) return "selected.xml";
        String displayName = null;
        try (android.database.Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME);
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
        return displayName != null ? displayName : "selected.xml";
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 2002 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            onXmlFileSelected(data.getData());
        }
    }

    @Override
    public void onBackPressed() {
        com.android.modding.tools.helpers.FastNavigator.finishFast(this);
    }
}
