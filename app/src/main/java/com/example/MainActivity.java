package com.example;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.model.XmlProject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private HistoryManager historyManager;
    private LinearLayout layoutRecentProjects;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        historyManager = new HistoryManager(this);
        layoutRecentProjects = findViewById(R.id.layout_recent_projects);

        initClickListeners();
        loadRecentProjects();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecentProjects();
    }

    private void initClickListeners() {
        // Quick Actions
        findViewById(R.id.btn_home_presets).setOnClickListener(v -> {
            launchWithAnimation(v, new Intent(MainActivity.this, PresetsActivity.class));
        });

        findViewById(R.id.btn_home_history).setOnClickListener(v -> {
            launchWithAnimation(v, new Intent(MainActivity.this, HistoryActivity.class));
        });

        findViewById(R.id.btn_home_import).setOnClickListener(v -> showImportDialog());

        findViewById(R.id.btn_home_settings).setOnClickListener(v -> {
            launchWithAnimation(v, new Intent(MainActivity.this, SettingsActivity.class));
        });

        // Category Cards
        findViewById(R.id.card_cat_3d).setOnClickListener(v -> {
            launchWithAnimation(v, new Intent(MainActivity.this, ThreeDEditorActivity.class));
        });

        findViewById(R.id.card_cat_gradient).setOnClickListener(v -> {
            launchWithAnimation(v, new Intent(MainActivity.this, GradientEditorActivity.class));
        });

        findViewById(R.id.card_cat_normal).setOnClickListener(v -> {
            launchWithAnimation(v, new Intent(MainActivity.this, NormalEditorActivity.class));
        });

        findViewById(R.id.card_cat_layout).setOnClickListener(v -> {
            launchWithAnimation(v, new Intent(MainActivity.this, LayoutXmlEditorActivity.class));
        });

        findViewById(R.id.card_cat_ripple).setOnClickListener(v -> {
            launchWithAnimation(v, new Intent(MainActivity.this, GradientEditorActivity.class));
        });

        findViewById(R.id.card_cat_settings).setOnClickListener(v -> {
            launchWithAnimation(v, new Intent(MainActivity.this, SettingsActivity.class));
        });
    }

    private void launchWithAnimation(View triggerView, Intent intent) {
        if (triggerView != null) {
            triggerView.animate()
                    .scaleX(0.94f)
                    .scaleY(0.94f)
                    .setDuration(80)
                    .withEndAction(() -> {
                        triggerView.animate().scaleX(1.0f).scaleY(1.0f).setDuration(80).start();
                        startActivity(intent);
                        TransitionAnimationManager.applyForward(MainActivity.this);
                    })
                    .start();
        } else {
            startActivity(intent);
            TransitionAnimationManager.applyForward(MainActivity.this);
        }
    }

    private void loadRecentProjects() {
        layoutRecentProjects.removeAllViews();
        List<XmlProject> projects = historyManager.getAllProjects();

        if (projects.isEmpty()) {
            TextView emptyTv = new TextView(this);
            emptyTv.setText("No recent projects. Start generating XML from the categories above!");
            emptyTv.setTextColor(Color.parseColor("#7EA89B"));
            emptyTv.setTextSize(12);
            emptyTv.setPadding(10, 10, 10, 10);
            layoutRecentProjects.addView(emptyTv);
            return;
        }

        int count = Math.min(3, projects.size());
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault());

        for (int i = 0; i < count; i++) {
            XmlProject p = projects.get(i);
            View item = LayoutInflater.from(this).inflate(R.layout.item_history_project, layoutRecentProjects, false);
            TextView tvName = item.findViewById(R.id.tv_project_name);
            TextView tvMeta = item.findViewById(R.id.tv_project_meta);
            TextView tvBadge = item.findViewById(R.id.tv_project_type_badge);
            Button btnOpen = item.findViewById(R.id.btn_item_open);
            Button btnCopy = item.findViewById(R.id.btn_item_copy);
            Button btnShare = item.findViewById(R.id.btn_item_share);
            Button btnDelete = item.findViewById(R.id.btn_item_delete);

            tvName.setText(p.getName());
            tvBadge.setText(p.getType());
            tvMeta.setText(p.getType() + " • " + sdf.format(new Date(p.getTimestamp())));

            btnOpen.setOnClickListener(v -> {
                Intent intent;
                if (XmlProject.TYPE_GRADIENT.equals(p.getType())) {
                    intent = new Intent(MainActivity.this, GradientEditorActivity.class);
                } else if (XmlProject.TYPE_3D.equals(p.getType())) {
                    intent = new Intent(MainActivity.this, ThreeDEditorActivity.class);
                } else if (XmlProject.TYPE_LAYOUT.equals(p.getType())) {
                    intent = new Intent(MainActivity.this, LayoutXmlEditorActivity.class);
                } else {
                    intent = new Intent(MainActivity.this, NormalEditorActivity.class);
                }
                intent.putExtra("EXTRA_IMPORTED_XML", p.getXmlCode());
                launchWithAnimation(v, intent);
            });

            btnCopy.setOnClickListener(v -> {
                android.content.ClipboardManager cm = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                cm.setPrimaryClip(android.content.ClipData.newPlainText("XML", p.getXmlCode()));
                Toast.makeText(MainActivity.this, "Copied XML", Toast.LENGTH_SHORT).show();
            });

            btnShare.setOnClickListener(v -> {
                ShareHelper.shareXmlFile(MainActivity.this, p.getName().replaceAll("[^a-zA-Z0-9_]", "_") + ".xml", p.getXmlCode());
            });

            btnDelete.setOnClickListener(v -> {
                historyManager.deleteProject(p.getId());
                loadRecentProjects();
            });

            layoutRecentProjects.addView(item);
        }
    }

    private void showImportDialog() {
        Dialog dialog = new Dialog(this, R.style.Theme_MyApplication_Dialog);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_import_xml);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout((int) (getResources().getDisplayMetrics().widthPixels * 0.90),
                    LinearLayout.LayoutParams.WRAP_CONTENT);
        }

        EditText etXml = dialog.findViewById(R.id.et_import_xml_input);
        Button btnPaste = dialog.findViewById(R.id.btn_import_paste);
        Button btnCancel = dialog.findViewById(R.id.btn_import_cancel);
        Button btnConfirm = dialog.findViewById(R.id.btn_import_confirm);

        if (btnPaste != null) {
            btnPaste.setOnClickListener(v -> {
                android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                if (clipboard != null && clipboard.hasPrimaryClip() && clipboard.getPrimaryClip() != null
                        && clipboard.getPrimaryClip().getItemCount() > 0) {
                    CharSequence text = clipboard.getPrimaryClip().getItemAt(0).getText();
                    if (text != null && text.length() > 0) {
                        etXml.setText(text.toString());
                        MorsalinToast.show(this, R.drawable.ic_content_copy, "Pasted", "XML code pasted from clipboard!");
                    } else {
                        Toast.makeText(this, "Clipboard is empty.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(this, "Clipboard is empty.", Toast.LENGTH_SHORT).show();
                }
            });
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnConfirm.setOnClickListener(v -> {
            String xml = etXml.getText().toString().trim();
            if (xml.isEmpty()) {
                Toast.makeText(this, "Please paste XML code first.", Toast.LENGTH_SHORT).show();
                return;
            }

            XmlParser.ParseResult result = XmlParser.parseXml(xml);
            if (!result.success) {
                Toast.makeText(this, result.message, Toast.LENGTH_LONG).show();
                return;
            }

            dialog.dismiss();

            // Direct user to appropriate editor with the imported XML
            Intent intent;
            String typeName;
            boolean hasGradient = xml.contains("<gradient");
            boolean isMultiLayer = "layer-list".equals(result.rootTag) || (result.layerList != null && result.layerList.size() > 1);

            if (isMultiLayer) {
                intent = new Intent(MainActivity.this, ThreeDEditorActivity.class);
                typeName = "3D / Multi-Layer XML";
            } else if (hasGradient || ("shape".equals(result.rootTag) && result.singleLayer != null && result.singleLayer.isGradient())) {
                intent = new Intent(MainActivity.this, GradientEditorActivity.class);
                typeName = "Gradient XML";
            } else if ("shape".equals(result.rootTag) || ("selector".equals(result.rootTag) && !hasGradient)) {
                intent = new Intent(MainActivity.this, NormalEditorActivity.class);
                typeName = "Normal Shape XML";
            } else if (xml.contains("<LinearLayout") || xml.contains("<RelativeLayout") || xml.contains("<ConstraintLayout") || xml.contains("<FrameLayout")) {
                intent = new Intent(MainActivity.this, LayoutXmlEditorActivity.class);
                typeName = "Layout XML";
            } else {
                intent = new Intent(MainActivity.this, ThreeDEditorActivity.class);
                typeName = "Custom XML";
            }

            intent.putExtra("EXTRA_IMPORTED_XML", xml);
            MorsalinToast.show(this, R.drawable.ic_content_copy, "XML Detected", "Detected " + typeName + "! Opening for review and editing...");
            startActivity(intent);
            TransitionAnimationManager.applyForward(MainActivity.this);
        });

        dialog.show();
    }
}
