package com.android.modding.tools.dialogs;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.modding.tools.R;
import com.android.modding.tools.helpers.MorsalinToast;
import com.android.modding.tools.helpers.UniversalXmlRenderer;
import com.android.modding.tools.helpers.XmlNavigatorRouter;
import com.android.modding.tools.helpers.XmlNavigatorRouter.DestinationType;

public class ImportXmlDialogHelper {

    public interface FilePickerTrigger {
        void launchPicker(EditText inputField);
    }

    public static void show(Activity activity, FilePickerTrigger filePickerTrigger) {
        if (activity == null || activity.isFinishing()) return;

        Dialog dialog = new Dialog(activity, R.style.Theme_MyApplication_Dialog);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_import_xml);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            int width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.94);
            dialog.getWindow().setLayout(width, LinearLayout.LayoutParams.WRAP_CONTENT);
        }

        EditText etXml = dialog.findViewById(R.id.et_import_xml_input);
        Button btnPickFile = dialog.findViewById(R.id.btn_import_pick_file);
        Button btnPaste = dialog.findViewById(R.id.btn_import_paste);
        Button btnCancel = dialog.findViewById(R.id.btn_import_cancel);
        Button btnConfirm = dialog.findViewById(R.id.btn_import_confirm);

        TextView tvBadge = dialog.findViewById(R.id.tv_import_preview_badge);
        TextView tvHint = dialog.findViewById(R.id.tv_import_preview_hint);
        FrameLayout frameMiniStage = dialog.findViewById(R.id.frame_import_mini_stage);
        View viewMiniTarget = dialog.findViewById(R.id.view_import_mini_target);
        FrameLayout containerMiniLayout = dialog.findViewById(R.id.container_import_mini_layout);
        TextView tvEmpty = dialog.findViewById(R.id.tv_import_mini_empty);

        Button chip3d = dialog.findViewById(R.id.chip_dest_3d);
        Button chipGradient = dialog.findViewById(R.id.chip_dest_gradient);
        Button chipAdvance = dialog.findViewById(R.id.chip_dest_advance);
        Button chipNormal = dialog.findViewById(R.id.chip_dest_normal);
        Button chipCode = dialog.findViewById(R.id.chip_dest_code);

        final DestinationType[] selectedDest = new DestinationType[]{DestinationType.NORMAL};

        Runnable updateChipStyles = () -> {
            DestinationType cur = selectedDest[0];
            updateChip(chip3d, cur == DestinationType.THREE_D);
            updateChip(chipGradient, cur == DestinationType.GRADIENT);
            updateChip(chipAdvance, cur == DestinationType.ADVANCE);
            updateChip(chipNormal, cur == DestinationType.NORMAL || cur == DestinationType.RIPPLE);
            updateChip(chipCode, cur == DestinationType.CODE_STUDIO);

            if (btnConfirm != null) {
                btnConfirm.setText("🚀 OPEN IN " + cur.title.toUpperCase());
            }
            if (tvHint != null) {
                tvHint.setText("Tap preview to open " + cur.title);
            }
        };

        if (chip3d != null) {
            chip3d.setOnClickListener(v -> {
                selectedDest[0] = DestinationType.THREE_D;
                updateChipStyles.run();
            });
        }
        if (chipGradient != null) {
            chipGradient.setOnClickListener(v -> {
                selectedDest[0] = DestinationType.GRADIENT;
                updateChipStyles.run();
            });
        }
        if (chipAdvance != null) {
            chipAdvance.setOnClickListener(v -> {
                selectedDest[0] = DestinationType.ADVANCE;
                updateChipStyles.run();
            });
        }
        if (chipNormal != null) {
            chipNormal.setOnClickListener(v -> {
                selectedDest[0] = DestinationType.NORMAL;
                updateChipStyles.run();
            });
        }
        if (chipCode != null) {
            chipCode.setOnClickListener(v -> {
                selectedDest[0] = DestinationType.CODE_STUDIO;
                updateChipStyles.run();
            });
        }

        // Real-time mini preview runner
        Runnable updateMiniPreview = () -> {
            String xml = etXml.getText().toString().trim();
            if (xml.isEmpty()) {
                if (tvEmpty != null) tvEmpty.setVisibility(View.VISIBLE);
                if (viewMiniTarget != null) viewMiniTarget.setVisibility(View.GONE);
                if (containerMiniLayout != null) containerMiniLayout.setVisibility(View.GONE);
                if (tvBadge != null) tvBadge.setText("⚡ Target: Select or Paste XML");
                selectedDest[0] = DestinationType.NORMAL;
                updateChipStyles.run();
                return;
            }

            DestinationType detected = XmlNavigatorRouter.detectDestination(xml);
            selectedDest[0] = detected;
            updateChipStyles.run();

            UniversalXmlRenderer.RenderResult res = UniversalXmlRenderer.renderXml(activity, xml);

            if (tvEmpty != null) tvEmpty.setVisibility(View.GONE);
            if (tvBadge != null) {
                tvBadge.setText("✓ Detected: " + detected.title);
            }

            if (res.isDarkGraphic && frameMiniStage != null) {
                frameMiniStage.setBackground(LiveXmlPreviewDialog.createCheckeredDrawable(activity));
            } else if (frameMiniStage != null) {
                frameMiniStage.setBackgroundColor(Color.parseColor("#161D2F"));
            }

            if (res.isLayout && res.layoutView != null) {
                if (viewMiniTarget != null) viewMiniTarget.setVisibility(View.GONE);
                if (containerMiniLayout != null) {
                    containerMiniLayout.setVisibility(View.VISIBLE);
                    containerMiniLayout.removeAllViews();
                    if (res.layoutView.getParent() instanceof android.view.ViewGroup) {
                        ((android.view.ViewGroup) res.layoutView.getParent()).removeView(res.layoutView);
                    }
                    containerMiniLayout.addView(res.layoutView);
                }
            } else {
                if (containerMiniLayout != null) containerMiniLayout.setVisibility(View.GONE);
                if (viewMiniTarget != null) {
                    viewMiniTarget.setVisibility(View.VISIBLE);
                    if (res.drawable != null) {
                        viewMiniTarget.setBackground(res.drawable);
                    }
                }
            }
        };

        etXml.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                updateMiniPreview.run();
            }
        });

        if (btnPickFile != null) {
            btnPickFile.setOnClickListener(v -> {
                if (filePickerTrigger != null) {
                    filePickerTrigger.launchPicker(etXml);
                }
            });
        }

        if (btnPaste != null) {
            btnPaste.setOnClickListener(v -> {
                ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboard != null && clipboard.hasPrimaryClip() && clipboard.getPrimaryClip() != null
                        && clipboard.getPrimaryClip().getItemCount() > 0) {
                    CharSequence text = clipboard.getPrimaryClip().getItemAt(0).getText();
                    if (text != null && text.length() > 0) {
                        String clean = text.toString().trim();
                        if (clean.startsWith("\uFEFF")) clean = clean.substring(1).trim();
                        etXml.setText(clean);
                        updateMiniPreview.run();
                        MorsalinToast.show(activity, R.drawable.ic_content_copy, "Pasted & Rendered", "Target set to " + selectedDest[0].title);
                    } else {
                        Toast.makeText(activity, "Clipboard is empty.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(activity, "Clipboard is empty.", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> dialog.dismiss());
        }

        // Launch directly into target Creator activity
        View.OnClickListener launchTargetCreator = v -> {
            String xml = etXml.getText().toString().trim();
            if (xml.isEmpty()) {
                Toast.makeText(activity, "Please paste or choose XML code first.", Toast.LENGTH_SHORT).show();
                return;
            }
            dialog.dismiss();
            XmlNavigatorRouter.openSpecificCreator(activity, selectedDest[0], xml);
            MorsalinToast.show(activity, R.drawable.ic_code_convert, "Opening " + selectedDest[0].title, "Ready for live preview and editing!");
        };

        if (frameMiniStage != null) {
            frameMiniStage.setOnClickListener(launchTargetCreator);
        }

        if (btnConfirm != null) {
            btnConfirm.setOnClickListener(launchTargetCreator);
        }

        updateChipStyles.run();
        dialog.show();
    }

    private static void updateChip(Button chip, boolean isSelected) {
        if (chip == null) return;
        if (isSelected) {
            chip.setTextColor(Color.parseColor("#00E5FF"));
            chip.setBackgroundResource(R.drawable.morsalin_preview_frame);
        } else {
            chip.setTextColor(Color.parseColor("#B0BEC5"));
            chip.setBackgroundResource(R.drawable.morsalin_button_bg);
        }
    }
}
