package com.android.modding.tools.dialogs;

import com.android.modding.tools.R;
import com.android.modding.tools.activities.CodeEditorActivity;
import com.android.modding.tools.activities.GradientEditorActivity;
import com.android.modding.tools.activities.NormalEditorActivity;
import com.android.modding.tools.activities.ThreeDEditorActivity;
import com.android.modding.tools.generators.XmlFormatter;
import com.android.modding.tools.helpers.MorsalinToast;
import com.android.modding.tools.helpers.TransitionAnimationManager;
import com.android.modding.tools.helpers.UniversalXmlRenderer;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Map;

/**
 * High-Fidelity Dialog for displaying real live previews of any Android XML code.
 * Features:
 * - Dual Tabs: 👁 Live Preview & ✏️ In-Place Edit & Update XML
 * - Real-time re-rendering on the fly without losing or corrupting attributes
 * - Size Presets: Auto, Button, Card, Icon, Fill
 * - Stage Background Switchers: Dark, Black, White, Checkerboard Grid
 * - Interactive Selector state tester & isolated state inspector pills
 * - Callback for syncing updated XML back to import dialog or code editor
 */
public class LiveXmlPreviewDialog {

    public interface OnXmlUpdatedListener {
        void onXmlUpdated(String updatedXml);
    }

    private static String currentXmlCode = "";
    private static String originalLoadedXml = "";
    private static UniversalXmlRenderer.RenderResult currentResult = null;

    public static void show(Activity activity, String xmlCode) {
        show(activity, xmlCode, null);
    }

    public static void show(Activity activity, String xmlCode, OnXmlUpdatedListener listener) {
        if (activity == null || activity.isFinishing()) return;
        if (xmlCode == null || xmlCode.trim().isEmpty()) {
            Toast.makeText(activity, "XML code is empty.", Toast.LENGTH_SHORT).show();
            return;
        }

        currentXmlCode = xmlCode.trim();
        originalLoadedXml = currentXmlCode;

        Dialog dialog = new Dialog(activity, R.style.Theme_MyApplication_Dialog);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_live_xml_preview);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            int width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.94);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        // Header Views
        ImageView ivIcon = dialog.findViewById(R.id.iv_preview_type_icon);
        TextView tvTitle = dialog.findViewById(R.id.tv_dialog_preview_title);
        TextView tvBadge = dialog.findViewById(R.id.tv_dialog_preview_badge);
        View btnClose = dialog.findViewById(R.id.btn_dialog_preview_close);

        // Tab Views
        Button btnTabPreview = dialog.findViewById(R.id.btn_tab_preview);
        Button btnTabEdit = dialog.findViewById(R.id.btn_tab_edit);
        View layoutTabPreview = dialog.findViewById(R.id.layout_tab_preview);
        View layoutTabEdit = dialog.findViewById(R.id.layout_tab_edit);

        // Stage Views
        FrameLayout frameStage = dialog.findViewById(R.id.frame_preview_stage);
        FrameLayout containerDrawable = dialog.findViewById(R.id.container_drawable_display);
        View viewTarget = dialog.findViewById(R.id.view_live_xml_target);
        FrameLayout containerLayout = dialog.findViewById(R.id.container_layout_display);
        TextView tvInteractiveHint = dialog.findViewById(R.id.tv_interactive_hint);
        TextView tvSpecs = dialog.findViewById(R.id.tv_preview_specs);

        // State filter bar
        View scrollStates = dialog.findViewById(R.id.scroll_selector_states);
        LinearLayout containerStates = dialog.findViewById(R.id.container_selector_states);

        // Stage background switchers
        Button btnStageDark = dialog.findViewById(R.id.btn_stage_dark);
        Button btnStageBlack = dialog.findViewById(R.id.btn_stage_black);
        Button btnStageWhite = dialog.findViewById(R.id.btn_stage_white);
        Button btnStageGrid = dialog.findViewById(R.id.btn_stage_grid);

        // Size presets
        Button btnSizeAuto = dialog.findViewById(R.id.btn_size_auto);
        Button btnSizeButton = dialog.findViewById(R.id.btn_size_button);
        Button btnSizeCard = dialog.findViewById(R.id.btn_size_card);
        Button btnSizeIcon = dialog.findViewById(R.id.btn_size_icon);
        Button btnSizeFill = dialog.findViewById(R.id.btn_size_fill);

        // Edit Tab Views
        EditText etLiveCode = dialog.findViewById(R.id.et_live_xml_code);
        if (etLiveCode != null) {
            etLiveCode.setTextColor(0xFF00FF88);
            etLiveCode.setTypeface(android.graphics.Typeface.MONOSPACE);
            etLiveCode.setTag("code");
        }
        Button btnEditFormat = dialog.findViewById(R.id.btn_edit_format);
        Button btnEditClear = dialog.findViewById(R.id.btn_edit_clear);
        Button btnEditRevert = dialog.findViewById(R.id.btn_edit_revert);
        Button btnEditApply = dialog.findViewById(R.id.btn_edit_apply_update);

        // Bottom persistent actions
        Button btnCopy = dialog.findViewById(R.id.btn_action_copy_clean);
        Button btnOpenCode = dialog.findViewById(R.id.btn_action_open_code_studio);
        Button btnOpenVisual = dialog.findViewById(R.id.btn_action_open_visual_designer);

        if (etLiveCode != null) {
            etLiveCode.setText(currentXmlCode);
            etLiveCode.setTextColor(0xFF00FF88);
        }

        // 1. Initial Render & Display Setup
        renderAndUpdateStage(activity, ivIcon, tvTitle, tvBadge, containerDrawable,
                viewTarget, containerLayout, tvInteractiveHint, scrollStates,
                containerStates, tvSpecs, frameStage, currentXmlCode);

        // 2. Tab Navigation
        btnTabPreview.setOnClickListener(v -> {
            layoutTabPreview.setVisibility(View.VISIBLE);
            layoutTabEdit.setVisibility(View.GONE);
            btnTabPreview.setTextColor(Color.WHITE);
            btnTabEdit.setTextColor(Color.WHITE);
        });

        btnTabEdit.setOnClickListener(v -> {
            layoutTabPreview.setVisibility(View.GONE);
            layoutTabEdit.setVisibility(View.VISIBLE);
            btnTabPreview.setTextColor(Color.WHITE);
            btnTabEdit.setTextColor(Color.WHITE);
            etLiveCode.setText(currentXmlCode);
        });

        // 3. In-Place Edit Actions
        btnEditFormat.setOnClickListener(v -> {
            String unformatted = etLiveCode.getText().toString();
            String formatted = XmlFormatter.formatXml(unformatted);
            etLiveCode.setText(formatted);
            MorsalinToast.show(activity, R.drawable.ic_code_convert, "XML Formatted", "Proper tags & indentation applied.");
        });

        btnEditClear.setOnClickListener(v -> {
            etLiveCode.setText("");
        });

        btnEditRevert.setOnClickListener(v -> {
            etLiveCode.setText(originalLoadedXml);
            MorsalinToast.show(activity, R.drawable.ic_refresh_reset, "Reverted", "Restored initial loaded XML.");
        });

        btnEditApply.setOnClickListener(v -> {
            String updated = etLiveCode.getText().toString().trim();
            if (updated.isEmpty()) {
                Toast.makeText(activity, "XML code cannot be empty.", Toast.LENGTH_SHORT).show();
                return;
            }
            currentXmlCode = updated;
            renderAndUpdateStage(activity, ivIcon, tvTitle, tvBadge, containerDrawable,
                    viewTarget, containerLayout, tvInteractiveHint, scrollStates,
                    containerStates, tvSpecs, frameStage, currentXmlCode);

            // Notify callback if caller wants updated XML
            if (listener != null) {
                listener.onXmlUpdated(currentXmlCode);
            }

            // Switch back to preview tab to see results immediately
            layoutTabPreview.setVisibility(View.VISIBLE);
            layoutTabEdit.setVisibility(View.GONE);
            btnTabPreview.setTextColor(Color.WHITE);
            btnTabEdit.setTextColor(Color.WHITE);

            MorsalinToast.show(activity, R.drawable.ic_visibility, "Preview Updated!",
                    "Rendered " + currentResult.detectedCategory);
        });

        // 4. Background Switchers
        btnStageDark.setOnClickListener(v -> frameStage.setBackgroundColor(Color.parseColor("#121826")));
        btnStageBlack.setOnClickListener(v -> frameStage.setBackgroundColor(Color.parseColor("#000000")));
        btnStageWhite.setOnClickListener(v -> frameStage.setBackgroundColor(Color.parseColor("#FFFFFF")));
        btnStageGrid.setOnClickListener(v -> frameStage.setBackground(createCheckeredDrawable(activity)));

        // 5. Size Presets Wiring
        btnSizeAuto.setOnClickListener(v -> {
            updateSizePillSelection(new Button[]{btnSizeAuto, btnSizeButton, btnSizeCard, btnSizeIcon, btnSizeFill}, btnSizeAuto);
            int targetW;
            int targetH;
            if (currentResult != null && "vector".equalsIgnoreCase(currentResult.rootTag)) {
                int size = (int) UniversalXmlRenderer.dpToPx(activity, 140);
                targetW = size;
                targetH = size;
            } else {
                targetW = (int) UniversalXmlRenderer.dpToPx(activity,
                        (currentResult != null && currentResult.intrinsicWidthDp > 0) ? Math.min(240, currentResult.intrinsicWidthDp) : 160);
                targetH = (int) UniversalXmlRenderer.dpToPx(activity,
                        (currentResult != null && currentResult.intrinsicHeightDp > 0) ? Math.min(180, currentResult.intrinsicHeightDp) : 110);
            }
            applyViewDimensions(viewTarget, targetW, targetH);
        });

        btnSizeButton.setOnClickListener(v -> {
            updateSizePillSelection(new Button[]{btnSizeAuto, btnSizeButton, btnSizeCard, btnSizeIcon, btnSizeFill}, btnSizeButton);
            int w = (int) UniversalXmlRenderer.dpToPx(activity, 240);
            int h = (int) UniversalXmlRenderer.dpToPx(activity, 48);
            applyViewDimensions(viewTarget, w, h);
        });

        btnSizeCard.setOnClickListener(v -> {
            updateSizePillSelection(new Button[]{btnSizeAuto, btnSizeButton, btnSizeCard, btnSizeIcon, btnSizeFill}, btnSizeCard);
            int w = (int) UniversalXmlRenderer.dpToPx(activity, 260);
            int h = (int) UniversalXmlRenderer.dpToPx(activity, 150);
            applyViewDimensions(viewTarget, w, h);
        });

        btnSizeIcon.setOnClickListener(v -> {
            updateSizePillSelection(new Button[]{btnSizeAuto, btnSizeButton, btnSizeCard, btnSizeIcon, btnSizeFill}, btnSizeIcon);
            int size = (int) UniversalXmlRenderer.dpToPx(activity, 100);
            applyViewDimensions(viewTarget, size, size);
        });

        btnSizeFill.setOnClickListener(v -> {
            updateSizePillSelection(new Button[]{btnSizeAuto, btnSizeButton, btnSizeCard, btnSizeIcon, btnSizeFill}, btnSizeFill);
            int w = ViewGroup.LayoutParams.MATCH_PARENT;
            int h = (int) UniversalXmlRenderer.dpToPx(activity, 170);
            applyViewDimensions(viewTarget, w, h);
        });

        // 6. Navigation Actions
        btnCopy.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("XML Code", currentXmlCode));
                MorsalinToast.show(activity, R.drawable.ic_content_copy, "XML Copied!", "Exact code copied without modifications.");
            }
        });

        btnOpenCode.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(activity, CodeEditorActivity.class);
            intent.putExtra("EXTRA_IMPORTED_XML", currentXmlCode);
            activity.startActivity(intent);
            TransitionAnimationManager.applyForward(activity);
        });

        btnOpenVisual.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent;
            boolean hasGradient = currentXmlCode.contains("<gradient");
            boolean isMultiLayer = (currentResult != null && "layer-list".equalsIgnoreCase(currentResult.rootTag))
                    || (currentResult != null && currentResult.layerCount > 1);

            if (currentResult != null && (currentResult.isLayout || "vector".equalsIgnoreCase(currentResult.rootTag))) {
                intent = new Intent(activity, CodeEditorActivity.class);
            } else if (isMultiLayer) {
                intent = new Intent(activity, ThreeDEditorActivity.class);
            } else if (hasGradient) {
                intent = new Intent(activity, GradientEditorActivity.class);
            } else {
                intent = new Intent(activity, NormalEditorActivity.class);
            }

            intent.putExtra("EXTRA_IMPORTED_XML", currentXmlCode);
            activity.startActivity(intent);
            TransitionAnimationManager.applyForward(activity);
        });

        btnClose.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private static void renderAndUpdateStage(Activity activity, ImageView ivIcon, TextView tvTitle,
                                             TextView tvBadge, FrameLayout containerDrawable,
                                             View viewTarget, FrameLayout containerLayout,
                                             TextView tvInteractiveHint, View scrollStates,
                                             LinearLayout containerStates, TextView tvSpecs,
                                             FrameLayout frameStage, String xmlToRender) {
        currentResult = UniversalXmlRenderer.renderXml(activity, xmlToRender);

        tvBadge.setText("Detected: " + currentResult.detectedCategory);
        if ("vector".equalsIgnoreCase(currentResult.rootTag)) {
            ivIcon.setImageResource(R.drawable.ic_brush);
            tvTitle.setText("Vector Graphic Live Preview");

            // Auto-contrast background for dark vector icons
            if (currentResult.isDarkGraphic && frameStage != null) {
                frameStage.setBackground(createCheckeredDrawable(activity));
            }
        } else if ("shape".equalsIgnoreCase(currentResult.rootTag)) {
            ivIcon.setImageResource(R.drawable.ic_cat_drawable);
            tvTitle.setText("Shape Drawable Live Preview");
        } else if ("selector".equalsIgnoreCase(currentResult.rootTag)) {
            ivIcon.setImageResource(R.drawable.ic_touch_ripple);
            tvTitle.setText("Interactive Selector Preview");
        } else if ("layer-list".equalsIgnoreCase(currentResult.rootTag)) {
            ivIcon.setImageResource(R.drawable.ic_cat_3d);
            tvTitle.setText("Layer-List 3D Stack Preview");
        } else if ("ripple".equalsIgnoreCase(currentResult.rootTag)) {
            ivIcon.setImageResource(R.drawable.ic_touch_ripple);
            tvTitle.setText("Ripple Effect Live Preview");
        } else if ("animation-list".equalsIgnoreCase(currentResult.rootTag)) {
            ivIcon.setImageResource(R.drawable.ic_settings_anim);
            tvTitle.setText("Animation List Live Preview");
        } else if (currentResult.isLayout) {
            ivIcon.setImageResource(R.drawable.ic_cat_layout);
            tvTitle.setText("Layout XML Real-Time Preview");
        }

        if (currentResult.isLayout && currentResult.layoutView != null) {
            containerDrawable.setVisibility(View.GONE);
            containerLayout.setVisibility(View.VISIBLE);
            containerLayout.removeAllViews();

            // Make sure layoutView has no previous parent
            if (currentResult.layoutView.getParent() instanceof ViewGroup) {
                ((ViewGroup) currentResult.layoutView.getParent()).removeView(currentResult.layoutView);
            }

            if (currentResult.layoutView instanceof android.widget.ScrollView || currentResult.layoutView instanceof android.widget.HorizontalScrollView) {
                containerLayout.addView(currentResult.layoutView);
            } else {
                android.widget.ScrollView sv = new android.widget.ScrollView(activity);
                sv.setLayoutParams(new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                sv.setFillViewport(true);
                sv.addView(currentResult.layoutView);
                containerLayout.addView(sv);
            }

            tvInteractiveHint.setVisibility(View.GONE);
            if (scrollStates != null) scrollStates.setVisibility(View.GONE);
        } else {
            containerDrawable.setVisibility(View.VISIBLE);
            containerLayout.setVisibility(View.GONE);

            Drawable d = currentResult.drawable;
            if (d != null) {
                viewTarget.setBackground(d);
            }

            // Adjust Target Size based on intrinsic dimensions and type
            int targetW;
            int targetH;
            if ("vector".equalsIgnoreCase(currentResult.rootTag)) {
                int size = (int) UniversalXmlRenderer.dpToPx(activity, 140);
                targetW = size;
                targetH = size;
            } else {
                targetW = (int) UniversalXmlRenderer.dpToPx(activity,
                        currentResult.intrinsicWidthDp > 0 ? Math.min(240, currentResult.intrinsicWidthDp) : 160);
                targetH = (int) UniversalXmlRenderer.dpToPx(activity,
                        currentResult.intrinsicHeightDp > 0 ? Math.min(180, currentResult.intrinsicHeightDp) : 110);
            }
            applyViewDimensions(viewTarget, targetW, targetH);

            // Selector Touch Interactivity
            if ("selector".equalsIgnoreCase(currentResult.rootTag) || (d instanceof StateListDrawable)) {
                tvInteractiveHint.setVisibility(View.VISIBLE);
                viewTarget.setOnTouchListener((v, event) -> {
                    if (event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                        viewTarget.setPressed(true);
                    } else if (event.getAction() == android.view.MotionEvent.ACTION_UP
                            || event.getAction() == android.view.MotionEvent.ACTION_CANCEL) {
                        viewTarget.setPressed(false);
                    }
                    return false;
                });
                viewTarget.setOnClickListener(v -> {
                    viewTarget.setSelected(!viewTarget.isSelected());
                });

                // Populate Selector State Filter Pills
                if (currentResult.stateDrawables != null && !currentResult.stateDrawables.isEmpty() && containerStates != null) {
                    if (scrollStates != null) scrollStates.setVisibility(View.VISIBLE);
                    containerStates.removeAllViews();

                    Button btnLive = createPillButton(activity, "⚡ Live Touch", true);
                    btnLive.setOnClickListener(v -> {
                        updatePillSelection(containerStates, btnLive);
                        viewTarget.setBackground(currentResult.drawable);
                        tvInteractiveHint.setText("👆 Tap & hold preview to test Pressed / Checked states");
                    });
                    containerStates.addView(btnLive);

                    for (Map.Entry<String, Drawable> entry : currentResult.stateDrawables.entrySet()) {
                        String sName = entry.getKey();
                        Drawable sDrawable = entry.getValue();
                        Button pill = createPillButton(activity, sName, false);
                        pill.setOnClickListener(v -> {
                            updatePillSelection(containerStates, pill);
                            viewTarget.setBackground(sDrawable);
                            tvInteractiveHint.setText("Showing isolated state: " + sName);
                        });
                        containerStates.addView(pill);
                    }
                }
            } else {
                tvInteractiveHint.setVisibility(View.GONE);
                if (scrollStates != null) scrollStates.setVisibility(View.GONE);
            }
        }

        // Build Detailed Specs Text
        StringBuilder sb = new StringBuilder();
        sb.append("• Root Tag: <").append(currentResult.rootTag).append(">\n");
        sb.append("• Engine Status: ").append(currentResult.message).append("\n");
        for (String detail : currentResult.details) {
            sb.append("• ").append(detail).append("\n");
        }
        tvSpecs.setText(sb.toString().trim());
    }

    private static void applyViewDimensions(View v, int w, int h) {
        if (v == null) return;
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp != null) {
            lp.width = w;
            lp.height = h;
            v.setLayoutParams(lp);
        }
    }

    private static void updateSizePillSelection(Button[] buttons, Button selected) {
        for (Button b : buttons) {
            if (b != null) {
                b.setTextColor(b == selected ? Color.parseColor("#00E5FF") : Color.WHITE);
            }
        }
    }

    public static Drawable createCheckeredDrawable(Context context) {
        int size = (int) UniversalXmlRenderer.dpToPx(context, 16);
        Bitmap bitmap = Bitmap.createBitmap(size * 2, size * 2, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        Paint p1 = new Paint();
        p1.setColor(Color.parseColor("#1C2438"));
        Paint p2 = new Paint();
        p2.setColor(Color.parseColor("#121826"));

        canvas.drawRect(0, 0, size, size, p1);
        canvas.drawRect(size, 0, size * 2, size, p2);
        canvas.drawRect(0, size, size, size * 2, p2);
        canvas.drawRect(size, size, size * 2, size * 2, p1);

        BitmapDrawable bd = new BitmapDrawable(context.getResources(), bitmap);
        bd.setTileModeXY(Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
        return bd;
    }

    private static Button createPillButton(Context context, String text, boolean selected) {
        Button btn = new Button(context);
        btn.setText(text);
        btn.setTextSize(10.5f);
        btn.setPadding((int) UniversalXmlRenderer.dpToPx(context, 10), 0, (int) UniversalXmlRenderer.dpToPx(context, 10), 0);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                (int) UniversalXmlRenderer.dpToPx(context, 28)
        );
        lp.setMarginEnd((int) UniversalXmlRenderer.dpToPx(context, 6));
        btn.setLayoutParams(lp);
        btn.setBackgroundResource(R.drawable.morsalin_button_bg);
        btn.setTextColor(selected ? Color.parseColor("#00E5FF") : Color.WHITE);
        return btn;
    }

    private static void updatePillSelection(ViewGroup container, Button active) {
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (child instanceof Button) {
                ((Button) child).setTextColor(child == active ? Color.parseColor("#00E5FF") : Color.WHITE);
            }
        }
    }
}
