package com.example;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.model.CornersModel;
import com.example.model.GradientModel;
import com.example.model.InsetsModel;
import com.example.model.LayerModel;
import com.example.model.StateModel;
import com.example.model.StrokeModel;
import com.example.model.XmlProject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ThreeDEditorActivity extends AppCompatActivity {

    private final Map<String, StateModel> stateMap = new HashMap<>();
    private String currentState = StateModel.STATE_NORMAL;
    private int activeLayerIndex = 0;

    // Sticky Preview Views
    private FrameLayout boxFrameNormal, boxFrameChecked, boxFramePressed;
    private FrameLayout cardNormal, cardChecked, cardPressed;
    private TextView tvPreviewNormalLabel, tvPreviewCheckedLabel, tvPreviewPressedLabel;

    // Tabs
    private Button tabNormal, tabChecked, tabPressed;

    // State Status Row
    private LinearLayout layoutStateStatus;
    private TextView tvStateStatusLabel;
    private Button btnToggleStateActive;

    // Layer Management
    private LinearLayout layoutLayerChips;
    private TextView tvActiveLayerTitle;

    // 2-Color vs 3-Color Buttons
    private Button btnGradient2Colors, btnGradient3Colors;

    // Colors
    private TextView tvStartColorHex, tvCenterColorHex, tvEndColorHex, tvStrokeColorHex;
    private LinearLayout layoutCenterColor;
    private CheckBox cbThreeColor;

    // Gradient Type
    private Button btnTypeLinear, btnTypeRadial, btnTypeSweep;
    private LinearLayout layoutLinearOptions, layoutRadialOptions, layoutRadiusRow;
    private TextView tvAngleVal, tvRadiusVal, tvCenterXVal, tvCenterYVal;
    private SeekBar seekAngle, seekRadius, seekCenterX, seekCenterY;

    // Code & History
    private TextView etGeneratedXml;
    private ScrollView scrollCodeVertical;
    private HorizontalScrollView scrollCodeHorizontal;
    private HistoryManager historyManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_3d_editor);

        historyManager = new HistoryManager(this);

        initDefault3dLayers();
        initViews();
        updateLayerChips();
        updateUiForActiveLayer();
        updateStateFrameSelection();
        updatePreviewAndXml();
    }

    private void initDefault3dLayers() {
        // Normal State (Active by default, with 4 cleanly stacked layers and 0 default stroke)
        StateModel normal = new StateModel(StateModel.STATE_NORMAL);
        normal.setActive(true);
        normal.getLayers().clear();

        LayerModel l1 = new LayerModel("Layer 1");
        l1.setGradient(true);
        l1.getGradient().setStartColor("#FF00FF");
        l1.getGradient().setEndColor("#00FFFF");
        l1.getGradient().setAngle(270);
        l1.getCorners().setCorners(12, 12, 12, 12, false);
        l1.getStroke().setColor("#00000000");
        l1.getStroke().setWidthDp(0); // 0 stroke by default
        normal.getLayers().add(l1);

        LayerModel l2 = new LayerModel("Layer 2");
        l2.setGradient(false);
        l2.setSolidColor("#05120D");
        l2.setInsets(new InsetsModel(2, 2, 2, 2));
        l2.getCorners().setCorners(10, 10, 10, 10, false);
        l2.getStroke().setColor("#00000000");
        l2.getStroke().setWidthDp(0);
        normal.getLayers().add(l2);

        LayerModel l3 = new LayerModel("Layer 3");
        l3.setGradient(true);
        l3.getGradient().setStartColor("#1A3A30");
        l3.getGradient().setEndColor("#0B201A");
        l3.getGradient().setAngle(270);
        l3.setInsets(new InsetsModel(3, 3, 3, 5));
        l3.getCorners().setCorners(8, 8, 8, 8, false);
        l3.getStroke().setColor("#00000000");
        l3.getStroke().setWidthDp(0);
        normal.getLayers().add(l3);

        LayerModel l4 = new LayerModel("Layer 4");
        l4.setGradient(true);
        l4.getGradient().setStartColor("#40FFFFFF");
        l4.getGradient().setEndColor("#00FFFFFF");
        l4.getGradient().setAngle(270);
        l4.setInsets(new InsetsModel(4, 4, 4, 18));
        l4.getCorners().setCorners(7, 7, 2, 2, false);
        l4.getStroke().setColor("#00000000");
        l4.getStroke().setWidthDp(0);
        normal.getLayers().add(l4);

        stateMap.put(StateModel.STATE_NORMAL, normal);

        // Checked State (starts INACTIVE, cloned from normal so user crafts it independently without sudden colors)
        StateModel checked = normal.copy();
        checked.setStateName(StateModel.STATE_CHECKED);
        checked.setActive(false);
        stateMap.put(StateModel.STATE_CHECKED, checked);

        // Pressed State (starts INACTIVE, cloned from normal)
        StateModel pressed = normal.copy();
        pressed.setStateName(StateModel.STATE_PRESSED);
        pressed.setActive(false);
        stateMap.put(StateModel.STATE_PRESSED, pressed);
    }

    private void initViews() {
        findViewById(R.id.btn_back).setOnClickListener(v -> {
            finish();
            TransitionAnimationManager.applyBackward(this);
        });
        findViewById(R.id.btn_reset).setOnClickListener(v -> showResetDialog());

        boxFrameNormal = findViewById(R.id.box_frame_normal);
        boxFrameChecked = findViewById(R.id.box_frame_checked);
        boxFramePressed = findViewById(R.id.box_frame_pressed);

        cardNormal = findViewById(R.id.card_preview_normal);
        cardChecked = findViewById(R.id.card_preview_checked);
        cardPressed = findViewById(R.id.card_preview_pressed);

        tvPreviewNormalLabel = findViewById(R.id.tv_preview_normal_label);
        tvPreviewCheckedLabel = findViewById(R.id.tv_preview_checked_label);
        tvPreviewPressedLabel = findViewById(R.id.tv_preview_pressed_label);

        tabNormal = findViewById(R.id.tab_edit_normal);
        tabChecked = findViewById(R.id.tab_edit_checked);
        tabPressed = findViewById(R.id.tab_edit_pressed);

        layoutStateStatus = findViewById(R.id.layout_state_status);
        tvStateStatusLabel = findViewById(R.id.tv_state_status_label);
        btnToggleStateActive = findViewById(R.id.btn_toggle_state_active);

        layoutLayerChips = findViewById(R.id.layout_layer_chips);
        tvActiveLayerTitle = findViewById(R.id.tv_active_layer_title);

        btnGradient2Colors = findViewById(R.id.btn_gradient_2_colors);
        btnGradient3Colors = findViewById(R.id.btn_gradient_3_colors);

        tvStartColorHex = findViewById(R.id.tv_start_color_hex);
        tvCenterColorHex = findViewById(R.id.tv_center_color_hex);
        tvEndColorHex = findViewById(R.id.tv_end_color_hex);
        tvStrokeColorHex = findViewById(R.id.tv_stroke_color_hex);

        layoutCenterColor = findViewById(R.id.layout_center_color);
        cbThreeColor = findViewById(R.id.cb_three_color_gradient);

        btnTypeLinear = findViewById(R.id.btn_type_linear);
        btnTypeRadial = findViewById(R.id.btn_type_radial);
        btnTypeSweep = findViewById(R.id.btn_type_sweep);

        layoutLinearOptions = findViewById(R.id.layout_linear_options);
        layoutRadialOptions = findViewById(R.id.layout_radial_options);
        layoutRadiusRow = findViewById(R.id.layout_radius_row);

        tvAngleVal = findViewById(R.id.tv_angle_val);
        tvRadiusVal = findViewById(R.id.tv_radius_val);
        tvCenterXVal = findViewById(R.id.tv_center_x_val);
        tvCenterYVal = findViewById(R.id.tv_center_y_val);

        seekAngle = findViewById(R.id.seek_angle);
        seekRadius = findViewById(R.id.seek_radius);
        seekCenterX = findViewById(R.id.seek_center_x);
        seekCenterY = findViewById(R.id.seek_center_y);

        scrollCodeVertical = findViewById(R.id.scroll_code_vertical);
        scrollCodeHorizontal = findViewById(R.id.scroll_code_horizontal);
        etGeneratedXml = findViewById(R.id.et_generated_xml);

        // Enable smooth, isolated scrolling inside the code box
        XmlFormatter.enableCodeBoxScroll(etGeneratedXml, scrollCodeVertical, scrollCodeHorizontal);

        // State Tab and Preview Card Clicks
        tabNormal.setOnClickListener(v -> switchState(StateModel.STATE_NORMAL));
        tabChecked.setOnClickListener(v -> switchState(StateModel.STATE_CHECKED));
        tabPressed.setOnClickListener(v -> switchState(StateModel.STATE_PRESSED));

        cardNormal.setOnClickListener(v -> switchState(StateModel.STATE_NORMAL));
        cardChecked.setOnClickListener(v -> switchState(StateModel.STATE_CHECKED));
        cardPressed.setOnClickListener(v -> switchState(StateModel.STATE_PRESSED));

        // State Activation Toggle
        if (btnToggleStateActive != null) {
            btnToggleStateActive.setOnClickListener(v -> {
                if (StateModel.STATE_NORMAL.equals(currentState)) {
                    MorsalinToast.show(this, R.drawable.ic_content_copy, "Normal State", "Normal state is always active in XML.");
                    return;
                }
                StateModel sm = getCurrentStateModel();
                boolean newActive = !sm.isActive();
                sm.setActive(newActive);
                updateUiForActiveLayer();
                updatePreviewAndXml();
                String msg = newActive ? (currentState.toUpperCase() + " state is now ACTIVE in XML!") :
                        (currentState.toUpperCase() + " state is now INACTIVE (removed from XML).");
                MorsalinToast.show(this, R.drawable.ic_content_copy, "State Updated", msg);
            });
        }

        // Layer Management Buttons
        findViewById(R.id.btn_add_layer).setOnClickListener(v -> {
            ensureCurrentStateActive();
            List<LayerModel> layers = getCurrentStateModel().getLayers();
            LayerModel newLayer = new LayerModel("Layer " + (layers.size() + 1));
            newLayer.setGradient(true);
            newLayer.getGradient().setStartColor("#00FFFF");
            newLayer.getGradient().setEndColor("#FF00AA");
            newLayer.getCorners().setCorners(8, 8, 8, 8, false);
            newLayer.getStroke().setWidthDp(0); // Zero stroke by default!
            newLayer.getStroke().setColor("#00000000");
            layers.add(newLayer);
            activeLayerIndex = layers.size() - 1;
            updateLayerChips();
            updateUiForActiveLayer();
            updatePreviewAndXml();
            MorsalinToast.show(this, R.drawable.ic_content_copy, "Layer Added", "Created Layer " + layers.size());
        });

        findViewById(R.id.btn_move_layer_up).setOnClickListener(v -> {
            List<LayerModel> layers = getCurrentStateModel().getLayers();
            if (activeLayerIndex > 0) {
                ensureCurrentStateActive();
                LayerModel temp = layers.remove(activeLayerIndex);
                layers.add(activeLayerIndex - 1, temp);
                activeLayerIndex--;
                updateLayerChips();
                updateUiForActiveLayer();
                updatePreviewAndXml();
            }
        });

        findViewById(R.id.btn_move_layer_down).setOnClickListener(v -> {
            List<LayerModel> layers = getCurrentStateModel().getLayers();
            if (activeLayerIndex < layers.size() - 1) {
                ensureCurrentStateActive();
                LayerModel temp = layers.remove(activeLayerIndex);
                layers.add(activeLayerIndex + 1, temp);
                activeLayerIndex++;
                updateLayerChips();
                updateUiForActiveLayer();
                updatePreviewAndXml();
            }
        });

        findViewById(R.id.btn_delete_layer).setOnClickListener(v -> {
            List<LayerModel> layers = getCurrentStateModel().getLayers();
            if (layers.size() <= 1) {
                MorsalinToast.show(this, R.drawable.ic_content_copy, "Cannot Delete", "At least one layer is required.");
                return;
            }
            ensureCurrentStateActive();
            layers.remove(activeLayerIndex);
            if (activeLayerIndex >= layers.size()) {
                activeLayerIndex = layers.size() - 1;
            }
            updateLayerChips();
            updateUiForActiveLayer();
            updatePreviewAndXml();
        });

        // 2-Color vs 3-Color Buttons
        if (btnGradient2Colors != null) {
            btnGradient2Colors.setOnClickListener(v -> {
                ensureCurrentStateActive();
                getActiveLayer().getGradient().setUseCenterColor(false);
                updateUiForActiveLayer();
                updatePreviewAndXml();
            });
        }

        if (btnGradient3Colors != null) {
            btnGradient3Colors.setOnClickListener(v -> {
                ensureCurrentStateActive();
                getActiveLayer().getGradient().setUseCenterColor(true);
                updateUiForActiveLayer();
                updatePreviewAndXml();
            });
        }

        // Color Picker Listeners with LIVE preview
        findViewById(R.id.btn_pick_start_color).setOnClickListener(v -> {
            LayerModel layer = getActiveLayer();
            GradientModel g = layer.getGradient();
            String initial = g.getStartColor();
            ColorPickerDialog dialog = new ColorPickerDialog(this, initial,
                    color -> {
                        ensureCurrentStateActive();
                        g.setStartColor(color);
                        updatePreviewAndXml();
                    },
                    color -> {
                        ensureCurrentStateActive();
                        g.setStartColor(color);
                        updateUiForActiveLayer();
                        updatePreviewAndXml();
                    }
            );
            dialog.show();
        });

        findViewById(R.id.btn_pick_center_color).setOnClickListener(v -> {
            LayerModel layer = getActiveLayer();
            GradientModel g = layer.getGradient();
            String initial = g.getCenterColor();
            ColorPickerDialog dialog = new ColorPickerDialog(this, initial,
                    color -> {
                        ensureCurrentStateActive();
                        g.setCenterColor(color);
                        updatePreviewAndXml();
                    },
                    color -> {
                        ensureCurrentStateActive();
                        g.setCenterColor(color);
                        updateUiForActiveLayer();
                        updatePreviewAndXml();
                    }
            );
            dialog.show();
        });

        findViewById(R.id.btn_pick_end_color).setOnClickListener(v -> {
            LayerModel layer = getActiveLayer();
            GradientModel g = layer.getGradient();
            String initial = g.getEndColor();
            ColorPickerDialog dialog = new ColorPickerDialog(this, initial,
                    color -> {
                        ensureCurrentStateActive();
                        g.setEndColor(color);
                        updatePreviewAndXml();
                    },
                    color -> {
                        ensureCurrentStateActive();
                        g.setEndColor(color);
                        updateUiForActiveLayer();
                        updatePreviewAndXml();
                    }
            );
            dialog.show();
        });

        findViewById(R.id.btn_pick_stroke_color).setOnClickListener(v -> {
            LayerModel layer = getActiveLayer();
            StrokeModel s = layer.getStroke();
            String initial = s.getColor();
            ColorPickerDialog dialog = new ColorPickerDialog(this, initial,
                    color -> {
                        ensureCurrentStateActive();
                        s.setColor(color);
                        updatePreviewAndXml();
                    },
                    color -> {
                        ensureCurrentStateActive();
                        s.setColor(color);
                        updateUiForActiveLayer();
                        updatePreviewAndXml();
                    }
            );
            dialog.show();
        });

        // 3-Color Checkbox backup
        if (cbThreeColor != null) {
            cbThreeColor.setOnCheckedChangeListener((buttonView, isChecked) -> {
                ensureCurrentStateActive();
                getActiveLayer().getGradient().setUseCenterColor(isChecked);
                updateUiForActiveLayer();
                updatePreviewAndXml();
            });
        }

        // Gradient Type Buttons
        btnTypeLinear.setOnClickListener(v -> setGradientType(GradientModel.TYPE_LINEAR));
        btnTypeRadial.setOnClickListener(v -> setGradientType(GradientModel.TYPE_RADIAL));
        btnTypeSweep.setOnClickListener(v -> setGradientType(GradientModel.TYPE_SWEEP));

        // Stepper buttons for angle
        findViewById(R.id.btn_angle_minus).setOnClickListener(v -> {
            int newAngle = Math.max(0, seekAngle.getProgress() - 45);
            seekAngle.setProgress(newAngle);
            getActiveLayer().getGradient().setAngle(newAngle);
            tvAngleVal.setText(newAngle + "°");
            updatePreviewAndXml();
        });
        findViewById(R.id.btn_angle_plus).setOnClickListener(v -> {
            int newAngle = Math.min(315, seekAngle.getProgress() + 45);
            seekAngle.setProgress(newAngle);
            getActiveLayer().getGradient().setAngle(newAngle);
            tvAngleVal.setText(newAngle + "°");
            updatePreviewAndXml();
        });

        // Sliders with live preview
        seekAngle.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    int snapped = (Math.round((float) progress / 45)) * 45;
                    getActiveLayer().getGradient().setAngle(snapped);
                    tvAngleVal.setText(snapped + "°");
                    updatePreviewAndXml();
                }
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        seekRadius.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    getActiveLayer().getGradient().setGradientRadiusDp(progress);
                    tvRadiusVal.setText(progress + "dp");
                    updatePreviewAndXml();
                }
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        seekCenterX.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    float val = progress / 100f;
                    getActiveLayer().getGradient().setCenterX(val);
                    tvCenterXVal.setText(String.format(java.util.Locale.US, "%.2f", val));
                    updatePreviewAndXml();
                }
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        seekCenterY.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    float val = progress / 100f;
                    getActiveLayer().getGradient().setCenterY(val);
                    tvCenterYVal.setText(String.format(java.util.Locale.US, "%.2f", val));
                    updatePreviewAndXml();
                }
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Dialogs with LIVE preview
        findViewById(R.id.btn_set_custom_corners).setOnClickListener(v -> {
            LayerModel layer = getActiveLayer();
            CustomCornersDialog dialog = new CustomCornersDialog(this, layer.getCorners(),
                    (tl, tr, bl, br, linked) -> {
                        ensureCurrentStateActive();
                        layer.getCorners().setCorners(tl, tr, bl, br, linked);
                        updatePreviewAndXml();
                    }
            );
            dialog.setLiveListener((tl, tr, bl, br, linked) -> {
                ensureCurrentStateActive();
                layer.getCorners().setCorners(tl, tr, bl, br, linked);
                updatePreviewAndXml();
            });
            dialog.show();
        });

        findViewById(R.id.btn_set_custom_stroke).setOnClickListener(v -> {
            LayerModel layer = getActiveLayer();
            CustomStrokeDialog dialog = new CustomStrokeDialog(this, layer.getStroke(),
                    (widthDp, dashWidthDp, dashGapDp) -> {
                        ensureCurrentStateActive();
                        layer.getStroke().setWidthDp(widthDp);
                        layer.getStroke().setDashWidthDp(dashWidthDp);
                        layer.getStroke().setDashGapDp(dashGapDp);
                        updateUiForActiveLayer();
                        updatePreviewAndXml();
                    }
            );
            dialog.setLiveListener((widthDp, dashWidthDp, dashGapDp) -> {
                ensureCurrentStateActive();
                layer.getStroke().setWidthDp(widthDp);
                layer.getStroke().setDashWidthDp(dashWidthDp);
                layer.getStroke().setDashGapDp(dashGapDp);
                updatePreviewAndXml();
            });
            dialog.show();
        });

        findViewById(R.id.btn_set_custom_insets).setOnClickListener(v -> {
            LayerModel layer = getActiveLayer();
            CustomInsetsDialog dialog = new CustomInsetsDialog(this, layer.getInsets(),
                    (left, top, right, bottom, linked) -> {
                        ensureCurrentStateActive();
                        layer.getInsets().setInsets(left, top, right, bottom, linked);
                        updatePreviewAndXml();
                    }
            );
            dialog.setLiveListener((left, top, right, bottom, linked) -> {
                ensureCurrentStateActive();
                layer.getInsets().setInsets(left, top, right, bottom, linked);
                updatePreviewAndXml();
            });
            dialog.show();
        });

        // Bottom Action Buttons
        findViewById(R.id.btn_copy_code).setOnClickListener(v -> copyXmlToClipboard());
        findViewById(R.id.btn_save_history).setOnClickListener(v -> saveToHistory());
        findViewById(R.id.btn_download_xml).setOnClickListener(v -> downloadXmlFile());
        findViewById(R.id.btn_share_export).setOnClickListener(v -> shareXml());
    }

    private void ensureCurrentStateActive() {
        getCurrentStateModel().setActive(true);
    }

    private void switchState(String stateKey) {
        currentState = stateKey;
        activeLayerIndex = 0;
        // Do NOT automatically activate Checked or Pressed on tab switch!
        updateStateFrameSelection();
        updateLayerChips();
        updateUiForActiveLayer();
        updatePreviewAndXml();
    }

    private void updateStateFrameSelection() {
        boolean isNorm = StateModel.STATE_NORMAL.equals(currentState);
        boolean isChk = StateModel.STATE_CHECKED.equals(currentState);
        boolean isPrs = StateModel.STATE_PRESSED.equals(currentState);

        boxFrameNormal.setBackgroundResource(isNorm ? R.drawable.morsalin_preview_frame : R.drawable.morsalin_preview_frame_inactive);
        boxFrameChecked.setBackgroundResource(isChk ? R.drawable.morsalin_preview_frame : R.drawable.morsalin_preview_frame_inactive);
        boxFramePressed.setBackgroundResource(isPrs ? R.drawable.morsalin_preview_frame : R.drawable.morsalin_preview_frame_inactive);
    }

    private void setGradientType(String type) {
        ensureCurrentStateActive();
        getActiveLayer().getGradient().setType(type);
        updateUiForActiveLayer();
        updatePreviewAndXml();
    }

    private StateModel getCurrentStateModel() {
        StateModel state = stateMap.get(currentState);
        if (state == null) {
            state = new StateModel(currentState);
            stateMap.put(currentState, state);
        }
        return state;
    }

    private LayerModel getActiveLayer() {
        List<LayerModel> layers = getCurrentStateModel().getLayers();
        if (layers.isEmpty()) {
            layers.add(new LayerModel("Layer 1"));
        }
        if (activeLayerIndex >= layers.size()) {
            activeLayerIndex = layers.size() - 1;
        }
        return layers.get(activeLayerIndex);
    }

    private void updateLayerChips() {
        layoutLayerChips.removeAllViews();
        List<LayerModel> layers = getCurrentStateModel().getLayers();

        for (int i = 0; i < layers.size(); i++) {
            final int index = i;
            Button chip = new Button(this);
            chip.setText("Layer " + (i + 1));
            chip.setTextSize(11);
            chip.setTextColor(Color.WHITE);
            chip.setBackgroundResource(R.drawable.morsalin_button_bg);
            chip.setSelected(i == activeLayerIndex);

            int pad = (int) LiveDrawableRenderer.dpToPx(this, 12);
            int margin = (int) LiveDrawableRenderer.dpToPx(this, 4);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    (int) LiveDrawableRenderer.dpToPx(this, 36)
            );
            lp.setMargins(margin, 0, margin, 0);
            chip.setLayoutParams(lp);
            chip.setPadding(pad, 0, pad, 0);

            // Selecting a layer switches editing focus to that layer ONLY!
            chip.setOnClickListener(v -> {
                activeLayerIndex = index;
                updateLayerChips();
                updateUiForActiveLayer();
            });

            layoutLayerChips.addView(chip);
        }
    }

    private void updateUiForActiveLayer() {
        tabNormal.setSelected(StateModel.STATE_NORMAL.equals(currentState));
        tabChecked.setSelected(StateModel.STATE_CHECKED.equals(currentState));
        tabPressed.setSelected(StateModel.STATE_PRESSED.equals(currentState));

        StateModel sm = getCurrentStateModel();
        boolean isNormalState = StateModel.STATE_NORMAL.equals(currentState);

        if (tvStateStatusLabel != null && btnToggleStateActive != null) {
            if (isNormalState) {
                tvStateStatusLabel.setText("State: NORMAL (Base • Always in XML)");
                tvStateStatusLabel.setTextColor(getResources().getColor(R.color.morsalin_cyan));
                btnToggleStateActive.setText("ALWAYS ON");
                btnToggleStateActive.setEnabled(false);
                btnToggleStateActive.setAlpha(0.6f);
            } else {
                btnToggleStateActive.setEnabled(true);
                btnToggleStateActive.setAlpha(1.0f);
                if (sm.isActive()) {
                    tvStateStatusLabel.setText("State: " + currentState.toUpperCase() + " (ACTIVE in XML)");
                    tvStateStatusLabel.setTextColor(getResources().getColor(R.color.morsalin_green));
                    btnToggleStateActive.setText("REMOVE FROM XML");
                    btnToggleStateActive.setTextColor(getResources().getColor(R.color.morsalin_magenta));
                } else {
                    tvStateStatusLabel.setText("State: " + currentState.toUpperCase() + " (INACTIVE • Not in XML)");
                    tvStateStatusLabel.setTextColor(getResources().getColor(R.color.morsalin_text_muted));
                    btnToggleStateActive.setText("ENABLE IN XML");
                    btnToggleStateActive.setTextColor(getResources().getColor(R.color.morsalin_cyan));
                }
            }
        }

        LayerModel layer = getActiveLayer();
        GradientModel g = layer.getGradient();

        tvActiveLayerTitle.setText(currentState.toUpperCase() + " • " + layer.getName() + " (Focus Mode)");
        tvStartColorHex.setText(g.getStartColor());
        tvCenterColorHex.setText(g.getCenterColor());
        tvEndColorHex.setText(g.getEndColor());
        tvStrokeColorHex.setText(layer.getStroke().getWidthDp() > 0 ? layer.getStroke().getColor() : "None (" + layer.getStroke().getWidthDp() + "dp)");

        boolean is3Color = g.isUseCenterColor();
        if (cbThreeColor != null) {
            cbThreeColor.setChecked(is3Color);
        }
        if (btnGradient2Colors != null) {
            btnGradient2Colors.setSelected(!is3Color);
        }
        if (btnGradient3Colors != null) {
            btnGradient3Colors.setSelected(is3Color);
        }
        layoutCenterColor.setVisibility(is3Color ? View.VISIBLE : View.GONE);

        btnTypeLinear.setSelected(GradientModel.TYPE_LINEAR.equals(g.getType()));
        btnTypeRadial.setSelected(GradientModel.TYPE_RADIAL.equals(g.getType()));
        btnTypeSweep.setSelected(GradientModel.TYPE_SWEEP.equals(g.getType()));

        if (GradientModel.TYPE_LINEAR.equals(g.getType())) {
            layoutLinearOptions.setVisibility(View.VISIBLE);
            layoutRadialOptions.setVisibility(View.GONE);
            seekAngle.setProgress(g.getAngle());
            tvAngleVal.setText(g.getAngle() + "°");
        } else if (GradientModel.TYPE_RADIAL.equals(g.getType())) {
            layoutLinearOptions.setVisibility(View.GONE);
            layoutRadialOptions.setVisibility(View.VISIBLE);
            layoutRadiusRow.setVisibility(View.VISIBLE);
            seekRadius.setProgress(g.getGradientRadiusDp());
            tvRadiusVal.setText(g.getGradientRadiusDp() + "dp");
            seekCenterX.setProgress((int) (g.getCenterX() * 100));
            seekCenterY.setProgress((int) (g.getCenterY() * 100));
            tvCenterXVal.setText(String.format(java.util.Locale.US, "%.2f", g.getCenterX()));
            tvCenterYVal.setText(String.format(java.util.Locale.US, "%.2f", g.getCenterY()));
        } else {
            layoutLinearOptions.setVisibility(View.GONE);
            layoutRadialOptions.setVisibility(View.VISIBLE);
            layoutRadiusRow.setVisibility(View.GONE);
            seekCenterX.setProgress((int) (g.getCenterX() * 100));
            seekCenterY.setProgress((int) (g.getCenterY() * 100));
            tvCenterXVal.setText(String.format(java.util.Locale.US, "%.2f", g.getCenterX()));
            tvCenterYVal.setText(String.format(java.util.Locale.US, "%.2f", g.getCenterY()));
        }
    }

    private void updatePreviewAndXml() {
        // Normal State Preview (Always live!)
        StateModel normal = stateMap.get(StateModel.STATE_NORMAL);
        if (normal != null) {
            cardNormal.setBackground(LiveDrawableRenderer.createLayerListDrawable(this, normal.getLayers()));
            tvPreviewNormalLabel.setVisibility(View.GONE);
        }

        // Checked State Preview
        StateModel checked = stateMap.get(StateModel.STATE_CHECKED);
        if (checked != null && checked.isActive()) {
            cardChecked.setBackground(LiveDrawableRenderer.createLayerListDrawable(this, checked.getLayers()));
            tvPreviewCheckedLabel.setVisibility(View.GONE);
        } else {
            cardChecked.setBackgroundResource(R.drawable.morsalin_preview_placeholder);
            tvPreviewCheckedLabel.setText("Checked\n(Not Set)");
            tvPreviewCheckedLabel.setVisibility(View.VISIBLE);
        }

        // Pressed State Preview
        StateModel pressed = stateMap.get(StateModel.STATE_PRESSED);
        if (pressed != null && pressed.isActive()) {
            cardPressed.setBackground(LiveDrawableRenderer.createLayerListDrawable(this, pressed.getLayers()));
            tvPreviewPressedLabel.setVisibility(View.GONE);
        } else {
            cardPressed.setBackgroundResource(R.drawable.morsalin_preview_placeholder);
            tvPreviewPressedLabel.setText("Pressed\n(Not Set)");
            tvPreviewPressedLabel.setVisibility(View.VISIBLE);
        }

        // Generate Selector XML
        String xml = XmlGenerator.generateSelectorXml(stateMap);
        xml = XmlFormatter.formatXml(xml);
        etGeneratedXml.setText(xml);
    }

    private void copyXmlToClipboard() {
        String xml = etGeneratedXml.getText().toString();
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("3D Shape XML", xml);
        cm.setPrimaryClip(clip);
        MorsalinToast.showCopy(this, "3D Shape Selector XML");
    }

    private void saveToHistory() {
        String xml = etGeneratedXml.getText().toString();
        XmlProject project = new XmlProject(
                "3D Shape " + System.currentTimeMillis() % 1000,
                XmlProject.TYPE_3D,
                xml
        );
        historyManager.saveProject(project);
        MorsalinToast.show(this, R.drawable.ic_save, "Saved to History", "Project successfully added to History.");
    }

    private void downloadXmlFile() {
        String xml = etGeneratedXml.getText().toString();
        FileExporter.exportXmlToFile(this, "shape_3d_" + (System.currentTimeMillis() % 1000) + ".xml", xml);
        MorsalinToast.showDownload(this, "shape_3d.xml");
    }

    private void shareXml() {
        String xml = etGeneratedXml.getText().toString();
        ShareHelper.shareXmlText(this, xml, "Share 3D Shape XML");
    }

    private void showResetDialog() {
        MorsalinDialogHelper.showResetDialog(
                this,
                "Reset 3D Shape",
                "Are you sure you want to reset all 3D layers to default settings?",
                () -> {
                    initDefault3dLayers();
                    currentState = StateModel.STATE_NORMAL;
                    activeLayerIndex = 0;
                    updateStateFrameSelection();
                    updateLayerChips();
                    updateUiForActiveLayer();
                    updatePreviewAndXml();
                    MorsalinToast.show(this, R.drawable.ic_refresh, "Shape Reset", "Reset to original defaults.");
                }
        );
    }
}
