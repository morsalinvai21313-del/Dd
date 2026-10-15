package com.android.modding.tools.activities;

import com.android.modding.tools.R;
import com.android.modding.tools.helpers.*;
import com.android.modding.tools.dialogs.MorsalinDialogHelper;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class SettingsActivity extends AppCompatActivity {

    public static final String EXTRA_OPEN_TRANSITIONS = "extra_open_transitions";
    public static final String EXTRA_OPEN_CONVERTER_ANIMS = "extra_open_converter_anims";
    public static final String EXTRA_OPEN_ABOUT = "extra_open_about";
    private static final String PREF_SETTINGS = "morsalin_app_settings";
    public static final String KEY_CONVERTER_SPEED = "converter_anim_speed"; // 0=Fast, 1=Normal, 2=Cinematic
    public static final String KEY_XML_INDENT = "xml_indent_spaces"; // 4 or 2

    // Developer Social Links provided by user
    private static final String URL_FACEBOOK = "https://www.facebook.com/share/19bhVG8oJF/";
    private static final String URL_GITHUB = "https://github.com/morsalinvai21313-del/Dd";
    private static final String URL_TELEGRAM_CHANNEL = "https://t.me/anonymous_modder_king";
    private static final String URL_YOUTUBE = "https://www.youtube.com/@apk.modding";

    private static final int SCREEN_MAIN = 0;
    private static final int SCREEN_TRANSITIONS = 1;
    private static final int SCREEN_CONVERTER_ANIMS = 2;
    private static final int SCREEN_ABOUT_DEVELOPER = 3;

    private int currentSubScreen = SCREEN_MAIN;

    private ScrollView scrollSettingsMenu;
    private ScrollView scrollTransitionPicker;
    private ScrollView scrollConverterAnimPicker;
    private ScrollView scrollAboutDeveloper;

    private TextView tvHeaderTitle;
    private TextView tvMenuCurrentTransition;
    private TextView tvMenuCurrentConverterAnim;
    private TextView tvMenuConverterSpeed;
    private TextView tvMenuXmlIndent;
    private TextView tvMenuLightingTextAnim;
    private TextView tvMenuAnimatedDivider;

    // Transition Studio views
    private LinearLayout layoutAnimOptions;
    private TextView tvTransActiveSummary;
    private Button btnTransShuffleOff, btnTransShuffleAll, btnTransShuffleCyber;
    private EditText etCustomTransName;
    private Button btnPickTransForward, btnPickTransBackward, btnSaveCustomTransition;
    private Button btnTransFilterAll, btnTransFilterHacking, btnTransFilterCinematic, btnTransFilterClassic;
    private String currentTransFilter = "ALL";
    private int customForwardIndex = 20; // Default: 21. Cyber Glitch Breach
    private int customBackwardIndex = 16; // Default: 17. Hologram Laser Beam

    // Universal Conversion Visual Animation Studio views
    private LinearLayout layoutConverterAnimOptions;
    private ConversionAnimationView viewSettingsConvPreview;
    private TextView tvConvPreviewTitle, tvConvPreviewBadge;
    private Button btnConvPreviewReplay, btnConvPreviewSwapDir, btnConvPreviewSpeed;
    private Button btnConvShuffleOff, btnConvShuffleAll, btnConvShuffleHacking;
    private EditText etCustomConvName;
    private Button btnPickConvEngine, btnPickConvPalette, btnToggleConvOverdrive, btnSaveCustomConvAnim;
    private Button btnConvFilterAll, btnConvFilterHacking, btnConvFilterCinematic, btnConvFilterCustom;
    private String currentConvFilter = "ALL";
    private boolean previewForwardStream = true;
    private int builderEngineType = ConverterAnimationManager.ENGINE_MATRIX_RAIN;
    private int builderPaletteType = ConverterAnimationManager.PALETTE_CYBER_NEON;
    private boolean builderOverdrive = true;

    // Lazy load flags to eliminate lag when opening Settings
    private boolean transitionListPopulated = false;
    private boolean converterAnimListPopulated = false;

    // About Developer views
    private AnimatedAvatarBorderView viewAvatarSanny;
    private AnimatedAvatarBorderView viewAvatarMorsalin;
    private MovieCreditsTickerView tickerAboutLeft;
    private MovieCreditsTickerView tickerAboutRight;

    private final Handler previewHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        bindViews();
        setupMainMenuListeners();
        setupTransitionStudioListeners();
        setupConverterAnimStudioListeners();
        setupAboutDeveloperScreen();

        refreshMenuSummaries();

        if (getIntent().getBooleanExtra(EXTRA_OPEN_TRANSITIONS, false)) {
            showTransitionPicker(false);
        } else if (getIntent().getBooleanExtra(EXTRA_OPEN_CONVERTER_ANIMS, false)) {
            showConverterAnimPicker(false);
        } else if (getIntent().getBooleanExtra(EXTRA_OPEN_ABOUT, false)) {
            MorsalinDialogHelper.showAboutDialog(this);
        }
    }

    private void bindViews() {
        scrollSettingsMenu = findViewById(R.id.scroll_settings_menu);
        scrollTransitionPicker = findViewById(R.id.scroll_transition_picker);
        scrollConverterAnimPicker = findViewById(R.id.scroll_converter_anim_picker);
        scrollAboutDeveloper = findViewById(R.id.scroll_about_developer);

        tvHeaderTitle = findViewById(R.id.tv_settings_header_title);
        tvMenuCurrentTransition = findViewById(R.id.tv_menu_current_transition);
        tvMenuCurrentConverterAnim = findViewById(R.id.tv_menu_current_converter_anim);
        tvMenuConverterSpeed = findViewById(R.id.tv_menu_converter_speed);
        tvMenuXmlIndent = findViewById(R.id.tv_menu_xml_indent);
        tvMenuLightingTextAnim = findViewById(R.id.tv_menu_lighting_text_anim);
        tvMenuAnimatedDivider = findViewById(R.id.tv_menu_animated_divider);

        // Transition Studio
        layoutAnimOptions = findViewById(R.id.layout_anim_options);
        tvTransActiveSummary = findViewById(R.id.tv_trans_active_summary);
        btnTransShuffleOff = findViewById(R.id.btn_trans_shuffle_off);
        btnTransShuffleAll = findViewById(R.id.btn_trans_shuffle_all);
        btnTransShuffleCyber = findViewById(R.id.btn_trans_shuffle_cyber);
        etCustomTransName = findViewById(R.id.et_custom_trans_name);
        btnPickTransForward = findViewById(R.id.btn_pick_trans_forward);
        btnPickTransBackward = findViewById(R.id.btn_pick_trans_backward);
        btnSaveCustomTransition = findViewById(R.id.btn_save_custom_transition);
        btnTransFilterAll = findViewById(R.id.btn_trans_filter_all);
        btnTransFilterHacking = findViewById(R.id.btn_trans_filter_hacking);
        btnTransFilterCinematic = findViewById(R.id.btn_trans_filter_cinematic);
        btnTransFilterClassic = findViewById(R.id.btn_trans_filter_classic);

        // Conversion Visual Studio
        layoutConverterAnimOptions = findViewById(R.id.layout_converter_anim_options);
        viewSettingsConvPreview = findViewById(R.id.view_settings_conv_preview);
        tvConvPreviewTitle = findViewById(R.id.tv_conv_preview_title);
        tvConvPreviewBadge = findViewById(R.id.tv_conv_preview_badge);
        btnConvPreviewReplay = findViewById(R.id.btn_conv_preview_replay);
        btnConvPreviewSwapDir = findViewById(R.id.btn_conv_preview_swap_dir);
        btnConvPreviewSpeed = findViewById(R.id.btn_conv_preview_speed);
        btnConvShuffleOff = findViewById(R.id.btn_conv_shuffle_off);
        btnConvShuffleAll = findViewById(R.id.btn_conv_shuffle_all);
        btnConvShuffleHacking = findViewById(R.id.btn_conv_shuffle_hacking);
        etCustomConvName = findViewById(R.id.et_custom_conv_name);
        btnPickConvEngine = findViewById(R.id.btn_pick_conv_engine);
        btnPickConvPalette = findViewById(R.id.btn_pick_conv_palette);
        btnToggleConvOverdrive = findViewById(R.id.btn_toggle_conv_overdrive);
        btnSaveCustomConvAnim = findViewById(R.id.btn_save_custom_conv_anim);
        btnConvFilterAll = findViewById(R.id.btn_conv_filter_all);
        btnConvFilterHacking = findViewById(R.id.btn_conv_filter_hacking);
        btnConvFilterCinematic = findViewById(R.id.btn_conv_filter_cinematic);
        btnConvFilterCustom = findViewById(R.id.btn_conv_filter_custom);

        // About Developer
        viewAvatarSanny = findViewById(R.id.view_avatar_sanny);
        viewAvatarMorsalin = findViewById(R.id.view_avatar_morsalin);
        tickerAboutLeft = findViewById(R.id.ticker_about_left);
        tickerAboutRight = findViewById(R.id.ticker_about_right);
    }

    private void setupMainMenuListeners() {
        findViewById(R.id.btn_settings_back).setOnClickListener(v -> handleBackNavigation());

        findViewById(R.id.card_menu_transitions).setOnClickListener(v -> showTransitionPicker(true));

        findViewById(R.id.card_menu_converter_anims).setOnClickListener(v -> showConverterAnimPicker(true));

        findViewById(R.id.card_menu_converter_speed).setOnClickListener(v -> cycleConverterSpeed());

        findViewById(R.id.card_menu_xml_indent).setOnClickListener(v -> {
            SharedPreferences sp = getSharedPreferences(PREF_SETTINGS, MODE_PRIVATE);
            int current = sp.getInt(KEY_XML_INDENT, 4);
            int next = (current == 4) ? 2 : 4;
            sp.edit().putInt(KEY_XML_INDENT, next).apply();
            refreshMenuSummaries();
            MorsalinToast.show(this, R.drawable.ic_cat_layout,
                    "Indentation Updated",
                    "Indentation set to " + next + " spaces.");
        });

        findViewById(R.id.card_menu_lighting_text_anims).setOnClickListener(v -> showLightingTextAnimDialog());
        findViewById(R.id.card_menu_animated_divider).setOnClickListener(v ->
                MorsalinDialogHelper.showAnimatedDividerDialog(this, () -> refreshMenuSummaries()));

        findViewById(R.id.card_menu_reset_defaults).setOnClickListener(v -> {
            TransitionAnimationManager.setSelectedAnimation(this, TransitionAnimationManager.ANIM_NONE);
            TransitionAnimationManager.setTransitionsEnabled(this, false);
            TransitionAnimationManager.setShuffleMode(this, TransitionAnimationManager.SHUFFLE_OFF);
            ConverterAnimationManager.resetToDefault(this);
            GlobalTouchParticleManager.setSavedStyle(this, TouchParticleOverlayView.STYLE_NONE);
            AnimatedDividerManager.setEnabled(this, true);
            AnimatedDividerManager.setSavedStyle(this, AnimatedDividerManager.STYLE_LIGHT_SWEEP_LTR);
            LightingTextAnimationManager.setSavedStyle(this, LightingTextAnimationManager.STYLE_CYBER_NEON);
            LightingTextAnimationManager.setEnabled(this, false);
            ButtonPressAnimationHelper.setSavedStyle(this, ButtonPressAnimationHelper.STYLE_OFF);
            SocialButtonAnimationHelper.setSavedStyle(this, SocialButtonAnimationHelper.STYLE_OFF);
            SocialButtonAnimationHelper.setSavedDuration(this, 120);
            AmbientBackgroundAnimationManager.setSavedStyle(this, AmbientBackgroundAnimationManager.STYLE_NONE);
            AmbientGlowAnimationHelper.setSavedStyle(this, AmbientGlowAnimationHelper.STYLE_OFF);
            StaggeredEntranceAnimationHelper.setSavedStyle(this, StaggeredEntranceAnimationHelper.STYLE_OFF);
            MorsalinTypingTextHelper.setTypingEnabled(this, false);

            SharedPreferences sp = getSharedPreferences(PREF_SETTINGS, MODE_PRIVATE);
            sp.edit().putInt(KEY_CONVERTER_SPEED, 1).putInt(KEY_XML_INDENT, 4).apply();
            refreshMenuSummaries();
            populateTransitionList();
            populateConverterAnimList();
            MorsalinToast.show(this, R.drawable.ic_refresh_reset,
                    "Defaults Restored",
                    "All animations & preferences reset to default.");
        });

        findViewById(R.id.card_menu_about_developer).setOnClickListener(v -> MorsalinDialogHelper.showAboutDialog(this));
    }

    private void setupAboutDeveloperScreen() {
        if (viewAvatarSanny != null) {
            viewAvatarSanny.setAvatarList(
                    new int[]{
                            R.drawable.img_avatar_sanny,
                            R.drawable.avatar_sanny_dj_1790834248190,
                            R.drawable.avatar_sanny_modder_1790834263619
                    },
                    0xFFFFB703, 0xFF00E5FF, 0xFFFF2A85
            );
        }
        if (viewAvatarMorsalin != null) {
            viewAvatarMorsalin.setAvatarList(
                    new int[]{
                            R.drawable.img_avatar_morsalin,
                            R.drawable.avatar_morsalin_cyber_1790834216696,
                            R.drawable.avatar_morsalin_neon_1790834232712
                    },
                    0xFF00E5FF, 0xFFFF2A85, 0xFF00FF9D
            );
        }

        // Left Box Topic: Toolkit Capabilities, Visual Engines & Architecture Credits
        if (tickerAboutLeft != null) {
            tickerAboutLeft.setCreditLines(new String[]{
                    "★ TOOLKIT ARCHITECTURE ★",
                    "• 3D & Normal Drawable Studio",
                    "• Multi-Stop Gradient Engine",
                    "• Interactive Layout XML Builder",
                    "• Universal Conversion Engine",
                    "⚡ 17+ Cinematic Visual Shaders",
                    "• Quantum Core & Matrix Rain",
                    "• AI Neural Cortex & Singularity",
                    "• Eldritch Mandala & Mech HUD",
                    "• Crystal Prism & Supernova",
                    "⚡ 25+ Screen Transitions",
                    "• Custom Mix & Match Studio",
                    "• Zero-Error AST Syntax Verifier",
                    "• Auto-Fix & Nullability Engine",
                    "• Real-Time Live XML Renderer",
                    "• Custom Asset Font System",
                    "• One-Click SAF Export & Share",
                    "━━ENGINEERED FOR PRECISION━━",
                    ""
            });
        }

        // Right Box Topic: Developer Story, Vision & Community Credits
        if (tickerAboutRight != null) {
            tickerAboutRight.setCreditLines(new String[]{
                    "★ DEVELOPER CREDITS ★",
                    "🔥 Sanny — Program Creator",
                    "• Core Systems & Modding Logic",
                    "• UI/UX Architecture & Design",
                    "🔥 Morsalin — Lead Modder",
                    "• Graphic Design & Cyber Theme",
                    "• App Modding & Tool Engineering",
                    "★ OUR MISSION & VISION ★",
                    "• Empower Android Modders",
                    "• 100% Offline High-Speed Tools",
                    "• Next-Gen Hacking Visuals",
                    "• Clean & Professional Workflow",
                    "★ OFFICIAL COMMUNITY ★",
                    "• Telegram: @anonymous_modder_king",
                    "• YouTube: @apk.modding",
                    "• GitHub: morsalinvai21313-del",
                    "• Thank You For Using Our App!",
                    "━━THIS TOOLS BY MORSALIN━━",
                    ""
            });
        }

        findViewById(R.id.btn_about_github).setOnClickListener(v -> openExternalLink(URL_GITHUB));
        findViewById(R.id.btn_about_telegram_channel).setOnClickListener(v -> openExternalLink(URL_TELEGRAM_CHANNEL));
        findViewById(R.id.btn_about_youtube).setOnClickListener(v -> openExternalLink(URL_YOUTUBE));
        findViewById(R.id.btn_about_facebook).setOnClickListener(v -> openExternalLink(URL_FACEBOOK));
    }

    private void openExternalLink(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            MorsalinToast.show(this, R.drawable.ic_content_copy, "Link", url);
        }
    }

    private void cycleConverterSpeed() {
        SharedPreferences sp = getSharedPreferences(PREF_SETTINGS, MODE_PRIVATE);
        int current = sp.getInt(KEY_CONVERTER_SPEED, 1);
        int next = (current + 1) % 3;
        sp.edit().putInt(KEY_CONVERTER_SPEED, next).apply();
        float mult = (next == 0) ? 1.65f : (next == 1 ? 1.0f : 0.65f);
        ConverterAnimationManager.setSavedSpeedMultiplier(this, mult);
        if (viewSettingsConvPreview != null) {
            viewSettingsConvPreview.startParticleAnimation();
        }
        refreshMenuSummaries();
        String label = next == 0 ? "Fast (Turbo)" : (next == 1 ? "Normal (Balanced)" : "Cinematic (Detailed)");
        MorsalinToast.show(this, R.drawable.ic_code_convert,
                "Animation Speed Updated",
                "Conversion speed set to " + label);
    }

    private void triggerTransitionLivePreview(TransitionAnimationManager.AnimItem item) {
        View screenA = findViewById(R.id.view_trans_preview_screen_a);
        View screenB = findViewById(R.id.view_trans_preview_screen_b);
        TextView labelB = findViewById(R.id.tv_trans_preview_screen_b_label);
        TransitionAnimationManager.playLivePreview(this, item, screenA, screenB, labelB);
    }

    // =========================================================================
    // SCREEN TRANSITION STUDIO LOGIC
    // =========================================================================
    private void setupTransitionStudioListeners() {
        updateCustomTransBuilderButtons();

        androidx.appcompat.widget.SwitchCompat switchTransMaster = findViewById(R.id.switch_trans_master_toggle);
        if (switchTransMaster != null) {
            switchTransMaster.setChecked(TransitionAnimationManager.isTransitionsEnabled(this));
            switchTransMaster.setOnCheckedChangeListener((btn, checked) -> {
                TransitionAnimationManager.setTransitionsEnabled(this, checked);
                refreshMenuSummaries();
                populateTransitionList();
                triggerTransitionLivePreview(TransitionAnimationManager.getSelectedAnimation(this));
            });
        }

        Button btnReplayPreview = findViewById(R.id.btn_trans_replay_preview);
        if (btnReplayPreview != null) {
            btnReplayPreview.setOnClickListener(v ->
                    triggerTransitionLivePreview(TransitionAnimationManager.getSelectedAnimation(this)));
        }

        btnTransShuffleOff.setOnClickListener(v -> {
            TransitionAnimationManager.setShuffleMode(this, TransitionAnimationManager.SHUFFLE_OFF);
            refreshMenuSummaries();
            populateTransitionList();
            MorsalinToast.show(this, R.drawable.ic_settings_anim, "Fixed Transition Mode",
                    "Using your selected screen transition.");
        });

        btnTransShuffleAll.setOnClickListener(v -> {
            TransitionAnimationManager.setShuffleMode(this, TransitionAnimationManager.SHUFFLE_ALL);
            refreshMenuSummaries();
            populateTransitionList();
            MorsalinToast.show(this, R.drawable.ic_settings_anim, "Shuffle All Enabled",
                    "Every screen change will play a random transition!");
        });

        btnTransShuffleCyber.setOnClickListener(v -> {
            TransitionAnimationManager.setShuffleMode(this, TransitionAnimationManager.SHUFFLE_CYBER_CINEMA);
            refreshMenuSummaries();
            populateTransitionList();
            MorsalinToast.show(this, R.drawable.ic_settings_anim, "Cyber & Cinema Shuffle",
                    "Randomizing between Hacking & Cinematic transitions!");
        });

        btnPickTransForward.setOnClickListener(v -> showBuiltInTransitionPickerDialog(true));
        btnPickTransBackward.setOnClickListener(v -> showBuiltInTransitionPickerDialog(false));

        btnSaveCustomTransition.setOnClickListener(v -> {
            List<TransitionAnimationManager.AnimItem> builtIns = TransitionAnimationManager.getAnimations();
            TransitionAnimationManager.AnimItem fItem = builtIns.get(customForwardIndex % builtIns.size());
            TransitionAnimationManager.AnimItem bItem = builtIns.get(customBackwardIndex % builtIns.size());
            String customName = etCustomTransName.getText().toString().trim();
            if (customName.isEmpty()) {
                customName = TransitionAnimationManager.stripNumberPrefix(fItem.name).split(" ")[0]
                        + " + " + TransitionAnimationManager.stripNumberPrefix(bItem.name).split(" ")[0];
            }
            TransitionAnimationManager.AnimItem created =
                    TransitionAnimationManager.createCustomTransition(this, customName, fItem.id, bItem.id);
            etCustomTransName.setText("");
            currentTransFilter = "ALL";
            updateTransitionFilterUI();
            refreshMenuSummaries();
            populateTransitionList();
            MorsalinToast.show(this, R.drawable.ic_settings_anim,
                    "Custom Transition Created!",
                    created.name + " is now active across the app.");
        });

        btnTransFilterAll.setOnClickListener(v -> {
            currentTransFilter = "ALL";
            updateTransitionFilterUI();
            populateTransitionList();
        });
        btnTransFilterHacking.setOnClickListener(v -> {
            currentTransFilter = TransitionAnimationManager.CAT_HACKING;
            updateTransitionFilterUI();
            populateTransitionList();
        });
        btnTransFilterCinematic.setOnClickListener(v -> {
            currentTransFilter = TransitionAnimationManager.CAT_CINEMATIC;
            updateTransitionFilterUI();
            populateTransitionList();
        });
        btnTransFilterClassic.setOnClickListener(v -> {
            currentTransFilter = TransitionAnimationManager.CAT_CLASSIC;
            updateTransitionFilterUI();
            populateTransitionList();
        });
    }

    private void showBuiltInTransitionPickerDialog(boolean isForward) {
        List<TransitionAnimationManager.AnimItem> builtIns = TransitionAnimationManager.getAnimations();
        String[] labels = new String[builtIns.size()];
        for (int i = 0; i < builtIns.size(); i++) {
            labels[i] = builtIns.get(i).name;
        }
        new AlertDialog.Builder(this)
                .setTitle(isForward ? "Select Forward Enter Animation" : "Select Back Exit Animation")
                .setItems(labels, (dialog, which) -> {
                    if (isForward) {
                        customForwardIndex = which;
                    } else {
                        customBackwardIndex = which;
                    }
                    updateCustomTransBuilderButtons();
                })
                .show();
    }

    private void updateCustomTransBuilderButtons() {
        List<TransitionAnimationManager.AnimItem> builtIns = TransitionAnimationManager.getAnimations();
        if (builtIns.isEmpty()) return;
        TransitionAnimationManager.AnimItem fItem = builtIns.get(customForwardIndex % builtIns.size());
        TransitionAnimationManager.AnimItem bItem = builtIns.get(customBackwardIndex % builtIns.size());
        btnPickTransForward.setText("Enter: " + TransitionAnimationManager.stripNumberPrefix(fItem.name));
        btnPickTransBackward.setText("Back: " + TransitionAnimationManager.stripNumberPrefix(bItem.name));
    }

    private void updateTransitionFilterUI() {
        styleFilterButton(btnTransFilterAll, "ALL".equals(currentTransFilter), "All");
        styleFilterButton(btnTransFilterHacking, TransitionAnimationManager.CAT_HACKING.equals(currentTransFilter), "💻 Hacking");
        styleFilterButton(btnTransFilterCinematic, TransitionAnimationManager.CAT_CINEMATIC.equals(currentTransFilter), "🎬 Cinema");
        styleFilterButton(btnTransFilterClassic, TransitionAnimationManager.CAT_CLASSIC.equals(currentTransFilter), "⚡ Classic");
    }

    // =========================================================================
    // UNIVERSAL CONVERSION VISUAL ANIMATION STUDIO LOGIC
    // =========================================================================
    private void setupConverterAnimStudioListeners() {
        updateCustomConvBuilderButtons();

        androidx.appcompat.widget.SwitchCompat switchConvMaster = findViewById(R.id.switch_conv_master_toggle);
        if (switchConvMaster != null) {
            switchConvMaster.setChecked(ConverterAnimationManager.isConversionAnimEnabled(this));
            switchConvMaster.setOnCheckedChangeListener((btn, checked) -> {
                ConverterAnimationManager.setConversionAnimEnabled(this, checked);
                if (viewSettingsConvPreview != null) {
                    if (checked) {
                        viewSettingsConvPreview.startParticleAnimation();
                        triggerLiveConverterPreviewSimulation();
                    } else {
                        viewSettingsConvPreview.stopParticleAnimation();
                        viewSettingsConvPreview.invalidate();
                    }
                }
                refreshMenuSummaries();
                MorsalinToast.show(this, R.drawable.ic_code_convert,
                        "Conversion Animations",
                        checked ? "Live 60FPS Conversion HUD Enabled" : "Conversion Animations Disabled");
            });
        }

        btnConvPreviewReplay.setOnClickListener(v -> triggerLiveConverterPreviewSimulation());

        btnConvPreviewSwapDir.setOnClickListener(v -> {
            previewForwardStream = !previewForwardStream;
            viewSettingsConvPreview.setConversionDirection(previewForwardStream);
            triggerLiveConverterPreviewSimulation();
        });

        btnConvPreviewSpeed.setOnClickListener(v -> {
            cycleConverterSpeed();
            triggerLiveConverterPreviewSimulation();
        });

        btnConvShuffleOff.setOnClickListener(v -> {
            ConverterAnimationManager.setShuffleMode(this, ConverterAnimationManager.SHUFFLE_OFF);
            refreshMenuSummaries();
            populateConverterAnimList();
            MorsalinToast.show(this, R.drawable.ic_code_convert, "Fixed Visual Style",
                    "Conversions will play your selected visual animation.");
        });

        btnConvShuffleAll.setOnClickListener(v -> {
            ConverterAnimationManager.setShuffleMode(this, ConverterAnimationManager.SHUFFLE_ALL);
            refreshMenuSummaries();
            populateConverterAnimList();
            MorsalinToast.show(this, R.drawable.ic_code_convert, "Shuffle All Enabled",
                    "Every conversion will play a random visual animation!");
        });

        btnConvShuffleHacking.setOnClickListener(v -> {
            ConverterAnimationManager.setShuffleMode(this, ConverterAnimationManager.SHUFFLE_HACKING);
            refreshMenuSummaries();
            populateConverterAnimList();
            MorsalinToast.show(this, R.drawable.ic_code_convert, "Hacking Shuffle Mode",
                    "Randomizing between Matrix, Red-Team, Cyberdeck & Katana visuals!");
        });

        btnPickConvEngine.setOnClickListener(v -> {
            int total = ConverterAnimationManager.TOTAL_ENGINES;
            String[] engines = new String[total];
            for (int i = 0; i < total; i++) {
                engines[i] = (i + 1) + ". " + ConverterAnimationManager.getEngineShortName(i);
            }
            new AlertDialog.Builder(this)
                    .setTitle("Choose Visual Animation Engine")
                    .setItems(engines, (dialog, which) -> {
                        builderEngineType = which;
                        updateCustomConvBuilderButtons();
                        previewDraftCustomConverterAnim();
                    })
                    .show();
        });

        btnPickConvPalette.setOnClickListener(v -> {
            String[] palettes = new String[6];
            for (int i = 0; i < 6; i++) {
                palettes[i] = ConverterAnimationManager.getPaletteShortName(i);
            }
            new AlertDialog.Builder(this)
                    .setTitle("Choose Neon Color Palette")
                    .setItems(palettes, (dialog, which) -> {
                        builderPaletteType = which;
                        updateCustomConvBuilderButtons();
                        previewDraftCustomConverterAnim();
                    })
                    .show();
        });

        btnToggleConvOverdrive.setOnClickListener(v -> {
            builderOverdrive = !builderOverdrive;
            updateCustomConvBuilderButtons();
            previewDraftCustomConverterAnim();
        });

        btnSaveCustomConvAnim.setOnClickListener(v -> {
            String customName = etCustomConvName.getText().toString().trim();
            if (customName.isEmpty()) {
                customName = ConverterAnimationManager.getEngineShortName(builderEngineType)
                        + " (" + ConverterAnimationManager.getPaletteShortName(builderPaletteType).split(" ")[0] + ")";
            }
            ConverterAnimationManager.ConverterAnimItem created =
                    ConverterAnimationManager.createCustomAnimation(
                            this, customName, builderEngineType, builderPaletteType, builderOverdrive
                    );
            etCustomConvName.setText("");
            currentConvFilter = "ALL";
            updateConverterFilterUI();
            refreshMenuSummaries();
            populateConverterAnimList();
            previewConverterAnimationItem(created);
            MorsalinToast.show(this, R.drawable.ic_code_convert,
                    "Custom Visual Animation Added!",
                    created.name + " is now active for all conversions.");
        });

        btnConvFilterAll.setOnClickListener(v -> {
            currentConvFilter = "ALL";
            updateConverterFilterUI();
            populateConverterAnimList();
        });
        btnConvFilterHacking.setOnClickListener(v -> {
            currentConvFilter = ConverterAnimationManager.CAT_HACKING;
            updateConverterFilterUI();
            populateConverterAnimList();
        });
        btnConvFilterCinematic.setOnClickListener(v -> {
            currentConvFilter = ConverterAnimationManager.CAT_CINEMATIC;
            updateConverterFilterUI();
            populateConverterAnimList();
        });
        btnConvFilterCustom.setOnClickListener(v -> {
            currentConvFilter = ConverterAnimationManager.CAT_CUSTOM;
            updateConverterFilterUI();
            populateConverterAnimList();
        });
    }

    private void updateCustomConvBuilderButtons() {
        btnPickConvEngine.setText("Engine: " + ConverterAnimationManager.getEngineShortName(builderEngineType));
        btnPickConvPalette.setText("Theme: " + ConverterAnimationManager.getPaletteShortName(builderPaletteType));
        btnToggleConvOverdrive.setText(builderOverdrive ? "🔥 Overdrive FX: ON" : "⚡ Overdrive FX: OFF");
        btnToggleConvOverdrive.setTextColor(Color.WHITE);
    }

    private void previewDraftCustomConverterAnim() {
        String draftName = etCustomConvName.getText().toString().trim();
        if (draftName.isEmpty()) {
            draftName = "Custom " + ConverterAnimationManager.getEngineShortName(builderEngineType);
        }
        ConverterAnimationManager.ConverterAnimItem draft = new ConverterAnimationManager.ConverterAnimItem(
                "draft_preview",
                draftName,
                "Live Custom Builder Preview",
                ConverterAnimationManager.CAT_CUSTOM,
                "⚡ " + draftName.toUpperCase() + " ⚡",
                builderEngineType,
                builderPaletteType,
                builderOverdrive,
                true
        );
        previewConverterAnimationItem(draft);
    }

    private void previewConverterAnimationItem(ConverterAnimationManager.ConverterAnimItem item) {
        if (viewSettingsConvPreview == null || item == null) return;
        tvConvPreviewTitle.setText("🎬 " + item.name);
        tvConvPreviewBadge.setText(item.category);
        viewSettingsConvPreview.applyAnimationConfig(item);
        viewSettingsConvPreview.setConversionDirection(previewForwardStream);
        viewSettingsConvPreview.startParticleAnimation();
        triggerLiveConverterPreviewSimulation();
    }

    private void triggerLiveConverterPreviewSimulation() {
        if (viewSettingsConvPreview == null) return;
        previewHandler.removeCallbacksAndMessages(null);

        final String[] stepTitles = {
                "Analyzing Input Stream...",
                "Parsing Structure Tree...",
                "Transforming Data Nodes...",
                "Optimizing Target Output...",
                "Verifying Integrity...",
                "Conversion Complete ✓"
        };
        final int[] stepProgress = {16, 34, 55, 74, 92, 100};

        SharedPreferences sp = getSharedPreferences(PREF_SETTINGS, MODE_PRIVATE);
        int speedPref = sp.getInt(KEY_CONVERTER_SPEED, 1);
        final long stepDelayMs = (speedPref == 0) ? 160L : (speedPref == 1 ? 260L : 390L);

        for (int i = 0; i < stepTitles.length; i++) {
            final int idx = i;
            previewHandler.postDelayed(() -> {
                if (isFinishing() || isDestroyed() || viewSettingsConvPreview == null) return;
                viewSettingsConvPreview.updateState(stepProgress[idx], stepTitles[idx]);
            }, i * stepDelayMs);
        }
    }

    private void updateConverterFilterUI() {
        int totalCount = ConverterAnimationManager.getAllAnimations(this).size();
        styleFilterButton(btnConvFilterAll, "ALL".equals(currentConvFilter), "All (" + totalCount + ")");
        styleFilterButton(btnConvFilterHacking, ConverterAnimationManager.CAT_HACKING.equals(currentConvFilter), "💻 Hacking");
        styleFilterButton(btnConvFilterCinematic, ConverterAnimationManager.CAT_CINEMATIC.equals(currentConvFilter), "🎬 Cinema");
        styleFilterButton(btnConvFilterCustom, ConverterAnimationManager.CAT_CUSTOM.equals(currentConvFilter), "★ Custom");
    }

    private void styleFilterButton(Button btn, boolean active, String baseText) {
        if (btn == null) return;
        btn.setText(active ? "✓ " + baseText : baseText);
        btn.setTextColor(Color.WHITE);
    }

    // =========================================================================
    // SUMMARIES & NAVIGATION
    // =========================================================================
    private void refreshMenuSummaries() {
        TransitionAnimationManager.AnimItem currentAnim = TransitionAnimationManager.getSelectedAnimation(this);
        int transShuffle = TransitionAnimationManager.getShuffleMode(this);

        if (tvMenuCurrentTransition != null) {
            String badge = transShuffle == TransitionAnimationManager.SHUFFLE_ALL
                    ? "Shuffle All ›"
                    : (transShuffle == TransitionAnimationManager.SHUFFLE_CYBER_CINEMA
                    ? "Cyber Shuffle ›"
                    : TransitionAnimationManager.stripNumberPrefix(currentAnim.name));
            tvMenuCurrentTransition.setText(badge);
        }

        if (tvTransActiveSummary != null) {
            String fullTrans = transShuffle == TransitionAnimationManager.SHUFFLE_ALL
                    ? "Mode: 🎲 Auto-Shuffle All (25+ Styles)"
                    : (transShuffle == TransitionAnimationManager.SHUFFLE_CYBER_CINEMA
                    ? "Mode: 🔥 Cyber & Cinematic Shuffle"
                    : "Active: " + currentAnim.name);
            tvTransActiveSummary.setText(fullTrans);
        }

        if (btnTransShuffleOff != null) {
            styleFilterButton(btnTransShuffleOff, transShuffle == TransitionAnimationManager.SHUFFLE_OFF, "Selected");
            styleFilterButton(btnTransShuffleAll, transShuffle == TransitionAnimationManager.SHUFFLE_ALL, "🎲 Shuffle All");
            styleFilterButton(btnTransShuffleCyber, transShuffle == TransitionAnimationManager.SHUFFLE_CYBER_CINEMA, "🔥 Cyber Shuffle");
        }

        ConverterAnimationManager.ConverterAnimItem currentConv = ConverterAnimationManager.getSelectedAnimation(this);
        int convShuffle = ConverterAnimationManager.getShuffleMode(this);

        if (tvMenuCurrentConverterAnim != null) {
            String convBadge = convShuffle == ConverterAnimationManager.SHUFFLE_ALL
                    ? "Shuffle All ›"
                    : (convShuffle == ConverterAnimationManager.SHUFFLE_HACKING
                    ? "Hack Shuffle ›"
                    : TransitionAnimationManager.stripNumberPrefix(currentConv.name));
            tvMenuCurrentConverterAnim.setText(convBadge);
        }

        if (btnConvShuffleOff != null) {
            styleFilterButton(btnConvShuffleOff, convShuffle == ConverterAnimationManager.SHUFFLE_OFF, "Fixed Style");
            styleFilterButton(btnConvShuffleAll, convShuffle == ConverterAnimationManager.SHUFFLE_ALL, "🎲 Shuffle All");
            styleFilterButton(btnConvShuffleHacking, convShuffle == ConverterAnimationManager.SHUFFLE_HACKING, "💻 Shuffle Hack");
        }

        SharedPreferences sp = getSharedPreferences(PREF_SETTINGS, MODE_PRIVATE);
        int speed = sp.getInt(KEY_CONVERTER_SPEED, 1);
        if (tvMenuConverterSpeed != null) {
            String label = speed == 0 ? "Fast" : (speed == 1 ? "Normal" : "Cinematic");
            tvMenuConverterSpeed.setText(label);
        }
        if (btnConvPreviewSpeed != null) {
            String shortSpeed = speed == 0 ? "⚡ Speed: Fast" : (speed == 1 ? "⚖ Speed: Normal" : "🎬 Speed: Cinema");
            btnConvPreviewSpeed.setText(shortSpeed);
        }

        int indent = sp.getInt(KEY_XML_INDENT, 4);
        if (tvMenuXmlIndent != null) {
            tvMenuXmlIndent.setText(indent + " Spaces");
        }

        // Lighting Text Animation status
        if (tvMenuLightingTextAnim != null) {
            boolean lightingOn = LightingTextAnimationManager.isEnabled(this);
            if (!lightingOn) {
                tvMenuLightingTextAnim.setText("OFF ›");
            } else {
                int lStyle = LightingTextAnimationManager.getSavedStyle(this);
                String lName = LightingTextAnimationManager.getStyleName(lStyle)
                        .replaceFirst("^\\d+\\.\\s*", "")
                        .split(" ")[0];
                tvMenuLightingTextAnim.setText(lName + " ›");
            }
        }

        if (tvMenuAnimatedDivider != null) {
            boolean dividerOn = AnimatedDividerManager.isEnabled(this);
            if (!dividerOn) {
                tvMenuAnimatedDivider.setText("OFF ›");
                tvMenuAnimatedDivider.setTextColor(Color.parseColor("#AAAAAA"));
            } else {
                int dStyle = AnimatedDividerManager.getSavedStyle(this);
                String dName = AnimatedDividerManager.getStyleShortName(dStyle);
                tvMenuAnimatedDivider.setText(dName + " ›");
                tvMenuAnimatedDivider.setTextColor(Color.parseColor("#00E5FF"));
            }
        }
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void showLightingTextAnimDialog() {
        MorsalinDialogHelper.showLightingTextDialog(this, () -> refreshMenuSummaries());
    }

    private void hideAllSubScreens() {
        scrollSettingsMenu.setVisibility(View.GONE);
        scrollTransitionPicker.setVisibility(View.GONE);
        scrollConverterAnimPicker.setVisibility(View.GONE);
        scrollAboutDeveloper.setVisibility(View.GONE);
    }

    private void showTransitionPicker(boolean animate) {
        currentSubScreen = SCREEN_TRANSITIONS;
        if (viewSettingsConvPreview != null) {
            viewSettingsConvPreview.stopParticleAnimation();
        }
        tvHeaderTitle.setText("Transition Animations");
        hideAllSubScreens();
        scrollTransitionPicker.setVisibility(View.VISIBLE);
        if (!transitionListPopulated) {
            populateTransitionList();
            transitionListPopulated = true;
        }
        androidx.appcompat.widget.SwitchCompat switchTransMaster = findViewById(R.id.switch_trans_master_toggle);
        if (switchTransMaster != null) {
            switchTransMaster.setChecked(TransitionAnimationManager.isTransitionsEnabled(this));
        }
        scrollTransitionPicker.postDelayed(() ->
                triggerTransitionLivePreview(TransitionAnimationManager.getSelectedAnimation(this)), 120);
        if (animate) {
            scrollTransitionPicker.setAlpha(0f);
            scrollTransitionPicker.setTranslationX(60f);
            scrollTransitionPicker.animate().alpha(1f).translationX(0f).setDuration(220).start();
        }
    }

    private void showConverterAnimPicker(boolean animate) {
        currentSubScreen = SCREEN_CONVERTER_ANIMS;
        tvHeaderTitle.setText("Conversion Animations");
        hideAllSubScreens();
        scrollConverterAnimPicker.setVisibility(View.VISIBLE);
        if (!converterAnimListPopulated) {
            populateConverterAnimList();
            converterAnimListPopulated = true;
        }
        if (animate) {
            scrollConverterAnimPicker.setAlpha(0f);
            scrollConverterAnimPicker.setTranslationX(60f);
            scrollConverterAnimPicker.animate().alpha(1f).translationX(0f).setDuration(220).start();
        }
        ConverterAnimationManager.ConverterAnimItem active = ConverterAnimationManager.getSelectedAnimation(this);
        previewConverterAnimationItem(active);
    }

    private void showAboutDeveloperScreen(boolean animate) {
        currentSubScreen = SCREEN_ABOUT_DEVELOPER;
        if (viewSettingsConvPreview != null) {
            viewSettingsConvPreview.stopParticleAnimation();
        }
        tvHeaderTitle.setText("About Developer");
        hideAllSubScreens();
        scrollAboutDeveloper.setVisibility(View.VISIBLE);
        if (animate) {
            scrollAboutDeveloper.setAlpha(0f);
            scrollAboutDeveloper.setTranslationX(60f);
            scrollAboutDeveloper.animate().alpha(1f).translationX(0f).setDuration(220).start();
        }
    }

    private void showMainSettingsMenu() {
        currentSubScreen = SCREEN_MAIN;
        previewHandler.removeCallbacksAndMessages(null);
        if (viewSettingsConvPreview != null) {
            viewSettingsConvPreview.stopParticleAnimation();
        }
        tvHeaderTitle.setText("Settings");
        refreshMenuSummaries();
        hideAllSubScreens();
        scrollSettingsMenu.setVisibility(View.VISIBLE);
        scrollSettingsMenu.setAlpha(1f);
        scrollSettingsMenu.setTranslationX(0f);
    }

    private void handleBackNavigation() {
        if (currentSubScreen != SCREEN_MAIN) {
            showMainSettingsMenu();
        } else {
            finish();
            TransitionAnimationManager.applyBackward(this);
        }
    }

    // =========================================================================
    // POPULATE LISTS
    // =========================================================================
    private void populateTransitionList() {
        if (layoutAnimOptions == null) return;
        layoutAnimOptions.removeAllViews();
        List<TransitionAnimationManager.AnimItem> items = TransitionAnimationManager.getAllAnimations(this);
        TransitionAnimationManager.AnimItem currentSelected = TransitionAnimationManager.getSelectedAnimation(this);

        LayoutInflater inflater = LayoutInflater.from(this);

        for (TransitionAnimationManager.AnimItem item : items) {
            if (!"ALL".equals(currentTransFilter)) {
                if (!currentTransFilter.equals(item.category) && !item.isCustom) {
                    continue;
                }
            }

            View itemView = inflater.inflate(R.layout.item_anim_option, layoutAnimOptions, false);

            RadioButton rbSelect = itemView.findViewById(R.id.rb_anim_select);
            TextView tvName = itemView.findViewById(R.id.tv_anim_name);
            TextView tvBadge = itemView.findViewById(R.id.tv_anim_category_badge);
            TextView tvDesc = itemView.findViewById(R.id.tv_anim_desc);
            Button btnDelete = itemView.findViewById(R.id.btn_delete_custom_anim);
            Button btnTest = itemView.findViewById(R.id.btn_test_preview);

            tvName.setText(item.name);
            tvDesc.setText(item.description);
            tvBadge.setText(item.category);

            tvBadge.setTextColor(Color.WHITE);

            boolean isCurrent = item.id.equals(currentSelected.id);
            rbSelect.setChecked(isCurrent);

            itemView.setBackgroundResource(R.drawable.morsalin_button_bg);
            tvName.setTextColor(Color.WHITE);

            if (item.isCustom) {
                btnDelete.setVisibility(View.VISIBLE);
                btnDelete.setOnClickListener(v -> {
                    TransitionAnimationManager.deleteCustomTransition(this, item.id);
                    refreshMenuSummaries();
                    populateTransitionList();
                    MorsalinToast.show(this, R.drawable.ic_refresh_reset, "Custom Transition Removed",
                            item.name + " was deleted.");
                });
            } else {
                btnDelete.setVisibility(View.GONE);
            }

            itemView.setTag(item.id);

            View.OnClickListener selectListener = v -> {
                TransitionAnimationManager.setSelectedAnimation(this, item.id);
                TransitionAnimationManager.setShuffleMode(this, TransitionAnimationManager.SHUFFLE_OFF);
                androidx.appcompat.widget.SwitchCompat switchTransMaster = findViewById(R.id.switch_trans_master_toggle);
                if (switchTransMaster != null) {
                    switchTransMaster.setChecked(TransitionAnimationManager.isTransitionsEnabled(this));
                }
                refreshMenuSummaries();
                updateTransitionSelectionInPlace(item.id);
                triggerTransitionLivePreview(item);
                MorsalinToast.show(this, R.drawable.ic_settings_anim,
                        "Transition Activated!",
                        item.name + " is now active.");
            };

            itemView.setOnClickListener(selectListener);

            btnTest.setOnClickListener(v -> {
                TransitionAnimationManager.setSelectedAnimation(this, item.id);
                TransitionAnimationManager.setShuffleMode(this, TransitionAnimationManager.SHUFFLE_OFF);
                Intent testIntent = new Intent(this, SettingsActivity.class);
                testIntent.putExtra(EXTRA_OPEN_TRANSITIONS, true);
                finish();
                overridePendingTransition(0, 0);
                startActivity(testIntent);
                overridePendingTransition(item.enterAnim, item.exitAnim);
            });

            layoutAnimOptions.addView(itemView);
        }
    }

    private void populateConverterAnimList() {
        if (layoutConverterAnimOptions == null) return;
        layoutConverterAnimOptions.removeAllViews();
        List<ConverterAnimationManager.ConverterAnimItem> items = ConverterAnimationManager.getAllAnimations(this);
        ConverterAnimationManager.ConverterAnimItem currentSelected = ConverterAnimationManager.getSelectedAnimation(this);

        LayoutInflater inflater = LayoutInflater.from(this);

        for (ConverterAnimationManager.ConverterAnimItem item : items) {
            if (!"ALL".equals(currentConvFilter)) {
                if (!currentConvFilter.equals(item.category)) {
                    continue;
                }
            }

            View itemView = inflater.inflate(R.layout.item_anim_option, layoutConverterAnimOptions, false);

            RadioButton rbSelect = itemView.findViewById(R.id.rb_anim_select);
            TextView tvName = itemView.findViewById(R.id.tv_anim_name);
            TextView tvBadge = itemView.findViewById(R.id.tv_anim_category_badge);
            TextView tvDesc = itemView.findViewById(R.id.tv_anim_desc);
            Button btnDelete = itemView.findViewById(R.id.btn_delete_custom_anim);
            Button btnTest = itemView.findViewById(R.id.btn_test_preview);

            tvName.setText(item.name);
            tvDesc.setText(item.description);
            tvBadge.setText(item.category);

            tvBadge.setTextColor(Color.WHITE);

            boolean isCurrent = item.id.equals(currentSelected.id);
            rbSelect.setChecked(isCurrent);

            itemView.setBackgroundResource(R.drawable.morsalin_button_bg);
            tvName.setTextColor(Color.WHITE);

            if (item.isCustom) {
                btnDelete.setVisibility(View.VISIBLE);
                btnDelete.setOnClickListener(v -> {
                    ConverterAnimationManager.deleteCustomAnimation(this, item.id);
                    refreshMenuSummaries();
                    populateConverterAnimList();
                    previewConverterAnimationItem(ConverterAnimationManager.getSelectedAnimation(this));
                    MorsalinToast.show(this, R.drawable.ic_refresh_reset, "Custom Animation Deleted",
                            item.name + " was removed.");
                });
            } else {
                btnDelete.setVisibility(View.GONE);
            }

            itemView.setTag(item.id);

            View.OnClickListener selectAndPreviewListener = v -> {
                ConverterAnimationManager.setSelectedAnimation(this, item.id);
                ConverterAnimationManager.setShuffleMode(this, ConverterAnimationManager.SHUFFLE_OFF);
                androidx.appcompat.widget.SwitchCompat switchConvMaster = findViewById(R.id.switch_conv_master_toggle);
                if (switchConvMaster != null && !switchConvMaster.isChecked()) {
                    switchConvMaster.setChecked(true);
                }
                refreshMenuSummaries();
                updateConverterAnimSelectionInPlace(item.id);
                previewConverterAnimationItem(item);
                MorsalinToast.show(this, R.drawable.ic_code_convert,
                        "Conversion Animation Set!",
                        item.name + " is now active.");
            };

            itemView.setOnClickListener(selectAndPreviewListener);

            btnTest.setText("▶ Live");
            btnTest.setOnClickListener(v -> {
                ConverterAnimationManager.setSelectedAnimation(this, item.id);
                ConverterAnimationManager.setShuffleMode(this, ConverterAnimationManager.SHUFFLE_OFF);
                refreshMenuSummaries();
                updateConverterAnimSelectionInPlace(item.id);
                previewConverterAnimationItem(item);
                scrollConverterAnimPicker.smoothScrollTo(0, 0);
            });

            layoutConverterAnimOptions.addView(itemView);
        }
    }

    private void updateTransitionSelectionInPlace(String activeId) {
        if (layoutAnimOptions == null || activeId == null) return;
        int count = layoutAnimOptions.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = layoutAnimOptions.getChildAt(i);
            Object tag = child.getTag();
            if (tag != null) {
                boolean isMatch = tag.equals(activeId);
                RadioButton rb = child.findViewById(R.id.rb_anim_select);
                if (rb != null) {
                    rb.setChecked(isMatch);
                }
            }
        }
    }

    private void updateConverterAnimSelectionInPlace(String activeId) {
        if (layoutConverterAnimOptions == null || activeId == null) return;
        int count = layoutConverterAnimOptions.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = layoutConverterAnimOptions.getChildAt(i);
            Object tag = child.getTag();
            if (tag != null) {
                boolean isMatch = tag.equals(activeId);
                RadioButton rb = child.findViewById(R.id.rb_anim_select);
                if (rb != null) {
                    rb.setChecked(isMatch);
                }
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        previewHandler.removeCallbacksAndMessages(null);
        if (viewSettingsConvPreview != null) {
            viewSettingsConvPreview.stopParticleAnimation();
        }
    }

    @Override
    public void onBackPressed() {
        if (currentSubScreen != SCREEN_MAIN) {
            showMainSettingsMenu();
        } else {
            super.onBackPressed();
            TransitionAnimationManager.applyBackward(this);
        }
    }
}
