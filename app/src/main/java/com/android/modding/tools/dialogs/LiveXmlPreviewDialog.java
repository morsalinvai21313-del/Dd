package com.android.modding.tools.dialogs;

import com.android.modding.tools.R;
import com.android.modding.tools.activities.CodeEditorActivity;
import com.android.modding.tools.activities.GradientEditorActivity;
import com.android.modding.tools.activities.LayoutXmlEditorActivity;
import com.android.modding.tools.activities.NormalEditorActivity;
import com.android.modding.tools.activities.ThreeDEditorActivity;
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
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Map;

/**
 * High-Fidelity Dialog for displaying real live previews of any Android XML code.
 * Ensures the user's code is NEVER corrupted or stripped.
 */
public class LiveXmlPreviewDialog {

    public static void show(Activity activity, String xmlCode) {
        if (activity == null || activity.isFinishing()) return;
        if (xmlCode == null || xmlCode.trim().isEmpty()) {
            Toast.makeText(activity, "XML code is empty.", Toast.LENGTH_SHORT).show();
            return;
        }

        final String cleanXml = xmlCode.trim();
        Dialog dialog = new Dialog(activity, R.style.Theme_MyApplication_Dialog);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_live_xml_preview);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            int width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.94);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        ImageView ivIcon = dialog.findViewById(R.id.iv_preview_type_icon);
        TextView tvTitle = dialog.findViewById(R.id.tv_dialog_preview_title);
        TextView tvBadge = dialog.findViewById(R.id.tv_dialog_preview_badge);
        FrameLayout frameStage = dialog.findViewById(R.id.frame_preview_stage);
        FrameLayout containerDrawable = dialog.findViewById(R.id.container_drawable_display);
        View viewTarget = dialog.findViewById(R.id.view_live_xml_target);
        FrameLayout containerLayout = dialog.findViewById(R.id.container_layout_display);
        TextView tvInteractiveHint = dialog.findViewById(R.id.tv_interactive_hint);
        TextView tvSpecs = dialog.findViewById(R.id.tv_preview_specs);

        Button btnStageDark = dialog.findViewById(R.id.btn_stage_dark);
        Button btnStageBlack = dialog.findViewById(R.id.btn_stage_black);
        Button btnStageWhite = dialog.findViewById(R.id.btn_stage_white);
        Button btnStageGrid = dialog.findViewById(R.id.btn_stage_grid);

        Button btnCopy = dialog.findViewById(R.id.btn_action_copy_clean);
        Button btnOpenCode = dialog.findViewById(R.id.btn_action_open_code_studio);
        Button btnOpenVisual = dialog.findViewById(R.id.btn_action_open_visual_designer);

        // 1. Render XML with Universal Engine
        UniversalXmlRenderer.RenderResult result = UniversalXmlRenderer.renderXml(activity, cleanXml);

        tvBadge.setText("Detected: " + result.detectedCategory);
        if ("vector".equalsIgnoreCase(result.rootTag)) {
            ivIcon.setImageResource(R.drawable.ic_brush);
            tvTitle.setText("Vector Graphic Live Preview");
        } else if ("shape".equalsIgnoreCase(result.rootTag)) {
            ivIcon.setImageResource(R.drawable.ic_cat_drawable);
            tvTitle.setText("Shape Drawable Live Preview");
        } else if ("selector".equalsIgnoreCase(result.rootTag)) {
            ivIcon.setImageResource(R.drawable.ic_touch_ripple);
            tvTitle.setText("Interactive Selector Preview");
        } else if ("layer-list".equalsIgnoreCase(result.rootTag)) {
            ivIcon.setImageResource(R.drawable.ic_cat_3d);
            tvTitle.setText("Layer-List 3D Stack Preview");
        } else if (result.isLayout) {
            ivIcon.setImageResource(R.drawable.ic_cat_layout);
            tvTitle.setText("Layout XML Real-Time Preview");
        }

        // 2. Setup Stage Display
        if (result.isLayout && result.layoutView != null) {
            containerDrawable.setVisibility(View.GONE);
            containerLayout.setVisibility(View.VISIBLE);
            containerLayout.removeAllViews();
            containerLayout.addView(result.layoutView);
            tvInteractiveHint.setVisibility(View.GONE);
        } else {
            containerDrawable.setVisibility(View.VISIBLE);
            containerLayout.setVisibility(View.GONE);

            Drawable d = result.drawable;
            if (d != null) {
                viewTarget.setBackground(d);
            }

            // Adjust Target Size based on intrinsic dimensions
            int targetW = (int) UniversalXmlRenderer.dpToPx(activity, result.intrinsicWidthDp > 0 ? Math.min(220, result.intrinsicWidthDp) : 160);
            int targetH = (int) UniversalXmlRenderer.dpToPx(activity, result.intrinsicHeightDp > 0 ? Math.min(180, result.intrinsicHeightDp) : 110);
            ViewGroup.LayoutParams lp = viewTarget.getLayoutParams();
            if (lp != null) {
                lp.width = targetW;
                lp.height = targetH;
                viewTarget.setLayoutParams(lp);
            }

            // Selector Touch Interactivity
            if ("selector".equalsIgnoreCase(result.rootTag) || (d instanceof StateListDrawable)) {
                tvInteractiveHint.setVisibility(View.VISIBLE);
                viewTarget.setOnTouchListener((v, event) -> {
                    if (event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                        viewTarget.setPressed(true);
                    } else if (event.getAction() == android.view.MotionEvent.ACTION_UP || event.getAction() == android.view.MotionEvent.ACTION_CANCEL) {
                        viewTarget.setPressed(false);
                    }
                    return false;
                });
                viewTarget.setOnClickListener(v -> {
                    viewTarget.setSelected(!viewTarget.isSelected());
                });

                // Populate Selector State Filter Pills
                View scrollStates = dialog.findViewById(R.id.scroll_selector_states);
                LinearLayout containerStates = dialog.findViewById(R.id.container_selector_states);
                if (result.stateDrawables != null && !result.stateDrawables.isEmpty() && containerStates != null) {
                    if (scrollStates != null) scrollStates.setVisibility(View.VISIBLE);
                    containerStates.removeAllViews();

                    Button btnLive = createPillButton(activity, "⚡ Live Touch", true);
                    btnLive.setOnClickListener(v -> {
                        updatePillSelection(containerStates, btnLive);
                        viewTarget.setBackground(result.drawable);
                        tvInteractiveHint.setText("👆 Tap & hold preview to test Pressed / Checked states");
                    });
                    containerStates.addView(btnLive);

                    for (Map.Entry<String, Drawable> entry : result.stateDrawables.entrySet()) {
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
            }
        }

        // 3. Build Detailed Specs Text
        StringBuilder sb = new StringBuilder();
        sb.append("• Root Tag: <").append(result.rootTag).append(">\n");
        sb.append("• Engine Status: ").append(result.message).append("\n");
        for (String detail : result.details) {
            sb.append("• ").append(detail).append("\n");
        }
        tvSpecs.setText(sb.toString().trim());

        // 4. Background Switchers
        btnStageDark.setOnClickListener(v -> frameStage.setBackgroundColor(Color.parseColor("#121826")));
        btnStageBlack.setOnClickListener(v -> frameStage.setBackgroundColor(Color.parseColor("#000000")));
        btnStageWhite.setOnClickListener(v -> frameStage.setBackgroundColor(Color.parseColor("#FFFFFF")));
        btnStageGrid.setOnClickListener(v -> frameStage.setBackground(createCheckeredDrawable(activity)));

        // 5. Actions
        btnCopy.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("XML Code", cleanXml));
                MorsalinToast.show(activity, R.drawable.ic_content_copy, "XML Copied!", "Exact code copied without modifications.");
            }
        });

        btnOpenCode.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(activity, CodeEditorActivity.class);
            intent.putExtra("EXTRA_IMPORTED_XML", cleanXml);
            activity.startActivity(intent);
            TransitionAnimationManager.applyForward(activity);
        });

        btnOpenVisual.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent;
            boolean hasGradient = cleanXml.contains("<gradient");
            boolean isMultiLayer = "layer-list".equalsIgnoreCase(result.rootTag) || result.layerCount > 1;

            if (isMultiLayer) {
                intent = new Intent(activity, ThreeDEditorActivity.class);
            } else if (hasGradient) {
                intent = new Intent(activity, GradientEditorActivity.class);
            } else if ("shape".equalsIgnoreCase(result.rootTag) || "selector".equalsIgnoreCase(result.rootTag)) {
                intent = new Intent(activity, NormalEditorActivity.class);
            } else if (result.isLayout) {
                intent = new Intent(activity, LayoutXmlEditorActivity.class);
            } else {
                // If it's a vector or complex XML that has no direct shape designer, open Code Studio with live review
                intent = new Intent(activity, CodeEditorActivity.class);
            }

            intent.putExtra("EXTRA_IMPORTED_XML", cleanXml);
            activity.startActivity(intent);
            TransitionAnimationManager.applyForward(activity);
        });

        dialog.findViewById(R.id.btn_dialog_preview_close).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private static Drawable createCheckeredDrawable(Context context) {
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
        applyPillStyle(btn, selected);
        return btn;
    }

    private static void updatePillSelection(LinearLayout container, Button selectedBtn) {
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (child instanceof Button) {
                applyPillStyle((Button) child, child == selectedBtn);
            }
        }
    }

    private static void applyPillStyle(Button btn, boolean selected) {
        btn.setSelected(selected);
        btn.setBackgroundResource(R.drawable.morsalin_button_bg);
        if (selected) {
            btn.setTextColor(Color.parseColor("#00E5FF"));
        } else {
            btn.setTextColor(Color.parseColor("#B0BEC5"));
        }
    }
}
