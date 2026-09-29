package com.android.modding.tools.activities;

import com.android.modding.tools.R;
import com.android.modding.tools.models.*;
import com.android.modding.tools.generators.*;
import com.android.modding.tools.helpers.*;
import com.android.modding.tools.dialogs.*;
import com.android.modding.tools.activities.*;


import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;



public class LayoutXmlEditorActivity extends AppCompatActivity {

    private static final String TYPE_BUTTON = "Button";
    private static final String TYPE_TEXTVIEW = "TextView";
    private static final String TYPE_EDITTEXT = "EditText";
    private static final String TYPE_CARD = "androidx.cardview.widget.CardView";
    private static final String TYPE_SWITCH = "Switch";
    private static final String TYPE_PROGRESS = "ProgressBar";

    private String currentViewType = TYPE_BUTTON;
    private String viewId = "btn_submit";
    private String viewText = "Submit Order";
    private String layoutWidth = "match_parent";
    private String layoutHeight = "wrap_content";
    private int paddingDp = 12;
    private int textSizeSp = 16;
    private String textColor = "#FFFFFF";
    private String backgroundColor = "#142A22";

    private FrameLayout containerPreview;
    private EditText etViewId, etViewText;
    private Button btnToggleWidth, btnToggleHeight;
    private SeekBar seekPadding, seekTextSize;
    private TextView tvPaddingLabel, tvTextSizeLabel;
    private TextView tvLayoutTextColorHex, tvLayoutBgColorHex;
    private EditText etGeneratedXml;

    private HistoryManager historyManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_layout_editor);

        GlobalTouchParticleManager.attach(this);

        historyManager = new HistoryManager(this);

        initViews();
        String importedXml = getIntent().getStringExtra("EXTRA_IMPORTED_XML");
        if (importedXml != null && !importedXml.trim().isEmpty()) {
            etGeneratedXml.setText(importedXml.trim());
        } else {
            updatePreviewAndXml();
        }
    }

    private void initViews() {
        findViewById(R.id.btn_back).setOnClickListener(v -> {
            finish();
            TransitionAnimationManager.applyBackward(this);
        });
        findViewById(R.id.btn_reset).setOnClickListener(v -> {
            MorsalinDialogHelper.showResetDialog(
                    this,
                    "Reset Layout XML",
                    "Are you sure you want to reset layout parameters to default?",
                    () -> {
                        resetLayout();
                        MorsalinToast.showReset(this, "Layout configuration reset to default.");
                    }
            );
        });

        containerPreview = findViewById(R.id.container_layout_preview);
        etViewId = findViewById(R.id.et_view_id);
        etViewText = findViewById(R.id.et_view_text);

        btnToggleWidth = findViewById(R.id.btn_toggle_width);
        btnToggleHeight = findViewById(R.id.btn_toggle_height);

        seekPadding = findViewById(R.id.seek_layout_padding);
        seekTextSize = findViewById(R.id.seek_layout_text_size);

        tvPaddingLabel = findViewById(R.id.tv_padding_label);
        tvTextSizeLabel = findViewById(R.id.tv_text_size_label);
        tvLayoutTextColorHex = findViewById(R.id.tv_layout_text_color_hex);
        tvLayoutBgColorHex = findViewById(R.id.tv_layout_bg_color_hex);
        etGeneratedXml = findViewById(R.id.et_generated_xml);

        // Enable smooth scrolling inside the code box
        XmlFormatter.enableCodeBoxScroll(etGeneratedXml);

        // View Type Buttons
        findViewById(R.id.btn_view_button).setOnClickListener(v -> setViewType(TYPE_BUTTON, "btn_action", "Click Me"));
        findViewById(R.id.btn_view_textview).setOnClickListener(v -> setViewType(TYPE_TEXTVIEW, "tv_title", "Welcome to Android"));
        findViewById(R.id.btn_view_edittext).setOnClickListener(v -> setViewType(TYPE_EDITTEXT, "et_username", "Enter text..."));
        findViewById(R.id.btn_view_card).setOnClickListener(v -> setViewType(TYPE_CARD, "card_item", "Card Content"));
        findViewById(R.id.btn_view_switch).setOnClickListener(v -> setViewType(TYPE_SWITCH, "switch_enable", "Dark Mode"));
        findViewById(R.id.btn_view_progress).setOnClickListener(v -> setViewType(TYPE_PROGRESS, "progress_bar", ""));

        // Width & Height Toggles
        btnToggleWidth.setOnClickListener(v -> {
            layoutWidth = "match_parent".equals(layoutWidth) ? "wrap_content" : "match_parent";
            btnToggleWidth.setText(layoutWidth);
            updatePreviewAndXml();
        });

        btnToggleHeight.setOnClickListener(v -> {
            layoutHeight = "wrap_content".equals(layoutHeight) ? "match_parent" : "wrap_content";
            btnToggleHeight.setText(layoutHeight);
            updatePreviewAndXml();
        });

        // Text Watchers
        etViewId.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                viewId = s.toString().trim();
                updatePreviewAndXml();
            }
        });

        etViewText.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                viewText = s.toString();
                updatePreviewAndXml();
            }
        });

        // Sliders
        seekPadding.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int p, boolean b) {
                paddingDp = p;
                tvPaddingLabel.setText("Padding: " + p + "dp");
                updatePreviewAndXml();
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });

        seekTextSize.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int p, boolean b) {
                textSizeSp = Math.max(8, p);
                tvTextSizeLabel.setText("Text Size: " + textSizeSp + "sp");
                updatePreviewAndXml();
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });

        // Color Pickers with live preview
        findViewById(R.id.btn_layout_text_color).setOnClickListener(v -> {
            String initial = textColor;
            ColorPickerDialog dialog = new ColorPickerDialog(this, initial,
                    color -> {
                        textColor = color;
                        updatePreviewAndXml();
                    },
                    color -> {
                        textColor = color;
                        updatePreviewAndXml();
                    }
            );
            dialog.show();
        });

        findViewById(R.id.btn_layout_bg_color).setOnClickListener(v -> {
            String initial = backgroundColor;
            ColorPickerDialog dialog = new ColorPickerDialog(this, initial,
                    color -> {
                        backgroundColor = color;
                        updatePreviewAndXml();
                    },
                    color -> {
                        backgroundColor = color;
                        updatePreviewAndXml();
                    }
            );
            dialog.show();
        });

        // Actions
        findViewById(R.id.btn_copy_code).setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("Layout XML", etGeneratedXml.getText().toString()));
            Toast.makeText(this, "Layout XML copied!", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btn_save_history).setOnClickListener(v -> showSaveDialog());
        findViewById(R.id.btn_download_xml).setOnClickListener(v -> {
            FileExporter.ExportResult r = FileExporter.exportXmlToFile(this, "MS MORSALIN_BG.xml", etGeneratedXml.getText().toString());
            Toast.makeText(this, r.message, Toast.LENGTH_LONG).show();
        });
        findViewById(R.id.btn_share_export).setOnClickListener(v -> {
            ShareHelper.shareXmlFile(this, "MS MORSALIN_BG.xml", etGeneratedXml.getText().toString());
        });
    }

    private void setViewType(String type, String defaultId, String defaultText) {
        currentViewType = type;
        viewId = defaultId;
        viewText = defaultText;
        etViewId.setText(viewId);
        etViewText.setText(viewText);
        updatePreviewAndXml();
    }

    private void updatePreviewAndXml() {
        if (tvLayoutTextColorHex != null) {
            tvLayoutTextColorHex.setBackgroundResource(R.drawable.morsalin_code_bg);
            tvLayoutTextColorHex.setText(textColor != null ? textColor : "#FFFFFF");
            tvLayoutTextColorHex.setTextColor(getColor(R.color.morsalin_cyan));
        }
        if (tvLayoutBgColorHex != null) {
            tvLayoutBgColorHex.setBackgroundResource(R.drawable.morsalin_code_bg);
            tvLayoutBgColorHex.setText(backgroundColor != null ? backgroundColor : "#142A22");
            tvLayoutBgColorHex.setTextColor(getColor(R.color.morsalin_cyan));
        }
        containerPreview.removeAllViews();
        int padPx = (int) LiveDrawableRenderer.dpToPx(this, paddingDp);
        int parsedTextColor = LiveDrawableRenderer.parseColorSafe(textColor, Color.WHITE);
        int parsedBgColor = LiveDrawableRenderer.parseColorSafe(backgroundColor, Color.TRANSPARENT);

        View previewView;
        int widthParam = "match_parent".equals(layoutWidth) ? ViewGroup.LayoutParams.MATCH_PARENT : ViewGroup.LayoutParams.WRAP_CONTENT;
        int heightParam = "match_parent".equals(layoutHeight) ? ViewGroup.LayoutParams.MATCH_PARENT : ViewGroup.LayoutParams.WRAP_CONTENT;

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(widthParam, heightParam);
        lp.gravity = Gravity.CENTER;

        if (TYPE_BUTTON.equals(currentViewType)) {
            Button btn = new Button(this);
            btn.setText(viewText);
            btn.setTextSize(textSizeSp);
            btn.setTextColor(parsedTextColor);
            btn.setBackgroundResource(R.drawable.morsalin_button_bg);
            btn.setPadding(padPx, padPx / 2, padPx, padPx / 2);
            previewView = btn;
        } else if (TYPE_EDITTEXT.equals(currentViewType)) {
            EditText et = new EditText(this);
            et.setHint(viewText);
            et.setTextSize(textSizeSp);
            et.setTextColor(parsedTextColor);
            et.setHintTextColor(Color.GRAY);
            et.setBackgroundResource(R.drawable.morsalin_code_bg);
            et.setPadding(padPx, padPx, padPx, padPx);
            previewView = et;
        } else if (TYPE_CARD.equals(currentViewType)) {
            TextView card = new TextView(this);
            card.setText(viewText);
            card.setTextSize(textSizeSp);
            card.setTextColor(parsedTextColor);
            card.setBackgroundResource(R.drawable.morsalin_bg);
            card.setPadding(padPx, padPx, padPx, padPx);
            previewView = card;
        } else if (TYPE_SWITCH.equals(currentViewType)) {
            Switch sw = new Switch(this);
            sw.setText(viewText);
            sw.setTextSize(textSizeSp);
            sw.setTextColor(parsedTextColor);
            previewView = sw;
        } else if (TYPE_PROGRESS.equals(currentViewType)) {
            ProgressBar pb = new ProgressBar(this);
            previewView = pb;
        } else {
            TextView tv = new TextView(this);
            tv.setText(viewText);
            tv.setTextSize(textSizeSp);
            tv.setTextColor(parsedTextColor);
            tv.setBackgroundColor(parsedBgColor);
            tv.setPadding(padPx, padPx, padPx, padPx);
            previewView = tv;
        }

        previewView.setLayoutParams(lp);
        containerPreview.addView(previewView);

        // Generate Real Layout XML
        String xml = generateLayoutXml();
        etGeneratedXml.setText(xml);
    }

    private String escapeXml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private String sanitizeIdentifier(String id) {
        if (id == null || id.trim().isEmpty()) return "view_item";
        String clean = id.trim().replaceAll("[^a-zA-Z0-9_]", "_");
        if (clean.matches("^[0-9].*")) {
            clean = "id_" + clean;
        }
        return clean;
    }

    private String generateLayoutXml() {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n");
        sb.append("<LinearLayout xmlns:android=\"http://schemas.android.com/apk/res/android\"\n");
        sb.append("    android:layout_width=\"match_parent\"\n");
        sb.append("    android:layout_height=\"match_parent\"\n");
        sb.append("    android:orientation=\"vertical\"\n");
        sb.append("    android:gravity=\"center\"\n");
        sb.append("    android:padding=\"16dp\">\n\n");

        String safeId = sanitizeIdentifier(viewId);
        String safeText = escapeXml(viewText);

        sb.append("    <").append(currentViewType).append("\n");
        sb.append("        android:id=\"@+id/").append(safeId).append("\"\n");
        sb.append("        android:layout_width=\"").append(layoutWidth).append("\"\n");
        sb.append("        android:layout_height=\"").append(layoutHeight).append("\"\n");

        if (!TYPE_PROGRESS.equals(currentViewType)) {
            sb.append("        android:text=\"").append(safeText).append("\"\n");
            sb.append("        android:textSize=\"").append(textSizeSp).append("sp\"\n");
            sb.append("        android:textColor=\"").append(XmlGenerator.sanitizeColor(textColor, "#FFFFFF")).append("\"\n");
        }

        if (paddingDp > 0) {
            sb.append("        android:padding=\"").append(paddingDp).append("dp\"\n");
        }

        if (!"#00000000".equals(backgroundColor) && !TYPE_BUTTON.equals(currentViewType)) {
            sb.append("        android:background=\"").append(XmlGenerator.sanitizeColor(backgroundColor, "#142A22")).append("\"\n");
        }

        sb.append("        android:gravity=\"center\" />\n\n");
        sb.append("</LinearLayout>");
        return sb.toString();
    }

    private void showSaveDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Save Layout Project");
        final EditText input = new EditText(this);
        input.setText("Layout " + viewId);
        input.setTextColor(Color.WHITE);
        builder.setView(input);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String name = input.getText().toString().trim();
            if (name.isEmpty()) name = "Untitled Layout";
            XmlProject project = new XmlProject(name, XmlProject.TYPE_LAYOUT, etGeneratedXml.getText().toString(), "");
            historyManager.saveProject(project);
            MorsalinToast.showSave(this, "Project '" + name + "' saved to History!");
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void resetLayout() {
        setViewType(TYPE_BUTTON, "btn_submit", "Submit");
        layoutWidth = "match_parent";
        layoutHeight = "wrap_content";
        paddingDp = 12;
        textSizeSp = 16;
        btnToggleWidth.setText(layoutWidth);
        btnToggleHeight.setText(layoutHeight);
        seekPadding.setProgress(paddingDp);
        seekTextSize.setProgress(textSizeSp);
        updatePreviewAndXml();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        TransitionAnimationManager.applyBackward(this);
    }

    private abstract static class SimpleTextWatcher implements TextWatcher {
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
    }
}
