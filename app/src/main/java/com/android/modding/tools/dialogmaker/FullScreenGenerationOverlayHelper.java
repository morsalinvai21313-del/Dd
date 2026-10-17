package com.android.modding.tools.dialogmaker;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.android.modding.tools.R;
import com.android.modding.tools.helpers.ConversionAnimationView;
import com.android.modding.tools.helpers.ConverterAnimationManager;

import java.util.concurrent.atomic.AtomicBoolean;

import com.android.modding.tools.toastmaker.ToastConfig;
import com.android.modding.tools.toastmaker.ToastPackageBuilder;

/**
 * Full-Screen High-Tech Animated Compilation Overlay.
 * Appears prominently on screen during Dialog & Toast Dalvik compilation,
 * displaying a 60fps Stark HUD / holographic canvas, live 5-stage progress,
 * and seamlessly dismisses when compilation completes at 100%.
 */
public class FullScreenGenerationOverlayHelper {

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    public interface BuildTask {
        DialogPackageBuilder.BuildResult execute();
    }

    public interface OnBuildCompleteListener {
        void onComplete(DialogPackageBuilder.BuildResult result);
    }

    public interface ToastBuildTask {
        ToastPackageBuilder.BuildResult execute();
    }

    public interface OnToastBuildCompleteListener {
        void onComplete(ToastPackageBuilder.BuildResult result);
    }

    public static void showAndExecute(
            Activity activity,
            String optionName,
            DialogConfig config,
            BuildTask buildTask,
            OnBuildCompleteListener listener
    ) {
        if (activity == null || activity.isFinishing()) return;

        Dialog dialog = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_fullscreen_generation);
        dialog.setCancelable(false);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.argb(250, 3, 11, 18)));
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
            window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN);
        }

        TextView tvBadge = dialog.findViewById(R.id.tv_gen_badge);
        TextView tvTitle = dialog.findViewById(R.id.tv_gen_target_title);
        TextView tvSubtitle = dialog.findViewById(R.id.tv_gen_subtitle);
        ConversionAnimationView animView = dialog.findViewById(R.id.gen_anim_view);
        TextView tvStageCounter = dialog.findViewById(R.id.tv_gen_stage_counter);
        TextView tvPercentage = dialog.findViewById(R.id.tv_gen_percentage);
        ProgressBar progressBar = dialog.findViewById(R.id.progress_bar_gen);
        TextView tvStatus = dialog.findViewById(R.id.tv_gen_status);
        View layoutSuccess = dialog.findViewById(R.id.layout_gen_success);
        TextView tvSpecs = dialog.findViewById(R.id.tv_gen_specs);

        String cleanTitle = optionName != null && !optionName.trim().isEmpty() ? optionName : "Dialog Package";
        if (tvTitle != null) {
            tvTitle.setText("⚡ " + cleanTitle.toUpperCase());
        }
        if (tvSubtitle != null) {
            tvSubtitle.setText("Compiling Pure Dalvik classes.dex • ZERO-XML Architecture");
        }

        // Configure animation HUD using user's selected animation from Settings
        if (animView != null) {
            animView.loadSelectedFromPrefs();
            animView.setLanguages(config != null && config.dialogType != null ? config.dialogType.toUpperCase() : "DIALOG", "CLASSES.DEX");
            animView.updateState(12, "Initializing Dalvik Compiler...");
            animView.startAnimationLoop();
            if (tvBadge != null) {
                String styleTitle = animView.getActiveStyleTitle();
                if (styleTitle != null && !styleTitle.isEmpty()) {
                    tvBadge.setText("⚡ " + styleTitle.toUpperCase());
                }
            }
        }

        dialog.show();

        final String[] stages = new String[]{
                "Analyzing layouts & dimensions...",
                "Generating Java bytecode...",
                "Compiling classes.dex with D8...",
                "Verifying checksums & headers...",
                "Packaging standalone bundle..."
        };

        final AtomicBoolean buildFinished = new AtomicBoolean(false);
        final AtomicBoolean animFinished = new AtomicBoolean(false);
        final DialogPackageBuilder.BuildResult[] resultHolder = new DialogPackageBuilder.BuildResult[1];

        // Background compilation thread
        new Thread(() -> {
            try {
                if (buildTask != null) {
                    resultHolder[0] = buildTask.execute();
                }
            } catch (Throwable t) {
                resultHolder[0] = DialogPackageBuilder.BuildResult.failure("Compilation error: " + t.getMessage());
            }
            buildFinished.set(true);

            MAIN_HANDLER.post(() -> {
                if (animFinished.get()) {
                    finishAndDismiss(dialog, animView, layoutSuccess, resultHolder[0], listener);
                }
            });
        }).start();

        // Stage 1
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("ANALYZING");
            if (tvPercentage != null) tvPercentage.setText("20%");
            if (progressBar != null) progressBar.setProgress(20);
            if (tvStatus != null) tvStatus.setText(stages[0]);
            if (animView != null) animView.updateState(20, stages[0]);
        }, 150);

        // Stage 2
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("BYTECODE");
            if (tvPercentage != null) tvPercentage.setText("45%");
            if (progressBar != null) progressBar.setProgress(45);
            if (tvStatus != null) tvStatus.setText(stages[1]);
            if (animView != null) animView.updateState(45, stages[1]);
        }, 450);

        // Stage 3
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("COMPILING D8");
            if (tvPercentage != null) tvPercentage.setText("70%");
            if (progressBar != null) progressBar.setProgress(70);
            if (tvStatus != null) tvStatus.setText(stages[2]);
            if (animView != null) animView.updateState(70, stages[2]);
        }, 850);

        // Stage 4
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("VERIFYING");
            if (tvPercentage != null) tvPercentage.setText("90%");
            if (progressBar != null) progressBar.setProgress(90);
            if (tvStatus != null) tvStatus.setText(stages[3]);
            if (animView != null) animView.updateState(90, stages[3]);
        }, 1250);

        // Stage 5 (100% Completed)
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("COMPLETED");
            if (tvPercentage != null) tvPercentage.setText("100%");
            if (progressBar != null) progressBar.setProgress(100);
            if (tvStatus != null) tvStatus.setText(stages[4]);
            if (animView != null) animView.updateState(100, "Complete!");

            animFinished.set(true);

            if (buildFinished.get()) {
                finishAndDismiss(dialog, animView, layoutSuccess, resultHolder[0], listener);
            }
        }, 1600);
    }

    private static void finishAndDismiss(
            Dialog dialog,
            ConversionAnimationView animView,
            View layoutSuccess,
            DialogPackageBuilder.BuildResult result,
            OnBuildCompleteListener listener
    ) {
        if (layoutSuccess != null) {
            layoutSuccess.setVisibility(View.VISIBLE);
            layoutSuccess.setAlpha(0f);
            layoutSuccess.animate().alpha(1f).setDuration(200).start();
        }

        MAIN_HANDLER.postDelayed(() -> {
            try {
                if (animView != null) {
                    animView.stopAnimationLoop();
                }
                if (dialog.isShowing()) {
                    dialog.dismiss();
                }
            } catch (Throwable ignored) {}

            if (listener != null) {
                listener.onComplete(result);
            }
        }, 400);
    }

    public static void showAndExecuteToast(
            Activity activity,
            String optionName,
            ToastConfig config,
            ToastBuildTask buildTask,
            OnToastBuildCompleteListener listener
    ) {
        if (activity == null || activity.isFinishing()) return;

        Dialog dialog = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_fullscreen_generation);
        dialog.setCancelable(false);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.argb(250, 3, 11, 18)));
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
            window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN);
        }

        TextView tvBadge = dialog.findViewById(R.id.tv_gen_badge);
        TextView tvTitle = dialog.findViewById(R.id.tv_gen_target_title);
        TextView tvSubtitle = dialog.findViewById(R.id.tv_gen_subtitle);
        ConversionAnimationView animView = dialog.findViewById(R.id.gen_anim_view);
        TextView tvStageCounter = dialog.findViewById(R.id.tv_gen_stage_counter);
        TextView tvPercentage = dialog.findViewById(R.id.tv_gen_percentage);
        ProgressBar progressBar = dialog.findViewById(R.id.progress_bar_gen);
        TextView tvStatus = dialog.findViewById(R.id.tv_gen_status);
        View layoutSuccess = dialog.findViewById(R.id.layout_gen_success);
        TextView tvSpecs = dialog.findViewById(R.id.tv_gen_specs);

        String cleanTitle = optionName != null && !optionName.trim().isEmpty() ? optionName : "Toast Package";
        if (tvBadge != null) {
            tvBadge.setText("⚡ MORSALIN ENGINE");
        }
        if (tvTitle != null) {
            tvTitle.setText(cleanTitle.toUpperCase());
        }
        if (tvSubtitle != null) {
            tvSubtitle.setText("Compiling Standalone Dalvik classes.dex");
        }

        // Configure animation HUD using user's selected animation from Settings
        if (animView != null) {
            animView.loadSelectedFromPrefs();
            animView.setLanguages(config != null && config.toastType != null ? config.toastType.toUpperCase() : "TOAST", "CLASSES.DEX");
            animView.updateState(15, "Compiling...");
            animView.startAnimationLoop();
            if (tvBadge != null) {
                String styleTitle = animView.getActiveStyleTitle();
                if (styleTitle != null && !styleTitle.isEmpty()) {
                    tvBadge.setText(styleTitle.toUpperCase());
                }
            }
        }

        dialog.show();

        final String[] stages = new String[]{
                "Analyzing View Properties & Styles...",
                "Generating Bytecode & Listeners...",
                "Compiling classes.dex via D8...",
                "Verifying Checksums & Integrity...",
                "Bundling Standalone Package..."
        };

        final AtomicBoolean buildFinished = new AtomicBoolean(false);
        final AtomicBoolean animFinished = new AtomicBoolean(false);
        final ToastPackageBuilder.BuildResult[] resultHolder = new ToastPackageBuilder.BuildResult[1];

        // Background compilation thread
        new Thread(() -> {
            try {
                if (buildTask != null) {
                    resultHolder[0] = buildTask.execute();
                }
            } catch (Throwable t) {
                resultHolder[0] = ToastPackageBuilder.BuildResult.failure("Compilation error: " + t.getMessage());
            }
            buildFinished.set(true);

            MAIN_HANDLER.post(() -> {
                if (animFinished.get()) {
                    finishAndDismissToast(dialog, animView, layoutSuccess, resultHolder[0], listener);
                }
            });
        }).start();

        // Stage 1
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("STEP 1/5");
            if (tvPercentage != null) tvPercentage.setText("20%");
            if (progressBar != null) progressBar.setProgress(20);
            if (tvStatus != null) tvStatus.setText(stages[0]);
            if (animView != null) animView.updateState(20, stages[0]);
        }, 150);

        // Stage 2
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("STEP 2/5");
            if (tvPercentage != null) tvPercentage.setText("45%");
            if (progressBar != null) progressBar.setProgress(45);
            if (tvStatus != null) tvStatus.setText(stages[1]);
            if (animView != null) animView.updateState(45, stages[1]);
        }, 500);

        // Stage 3
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("STEP 3/5");
            if (tvPercentage != null) tvPercentage.setText("70%");
            if (progressBar != null) progressBar.setProgress(70);
            if (tvStatus != null) tvStatus.setText(stages[2]);
            if (animView != null) animView.updateState(70, stages[2]);
        }, 850);

        // Stage 4
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("STEP 4/5");
            if (tvPercentage != null) tvPercentage.setText("90%");
            if (progressBar != null) progressBar.setProgress(90);
            if (tvStatus != null) tvStatus.setText(stages[3]);
            if (animView != null) animView.updateState(90, stages[3]);
        }, 1250);

        // Stage 5 (100% Completed)
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("READY");
            if (tvPercentage != null) tvPercentage.setText("100%");
            if (progressBar != null) progressBar.setProgress(100);
            if (tvStatus != null) tvStatus.setText("Package Ready!");
            if (animView != null) animView.updateState(100, "Done");

            animFinished.set(true);

            if (buildFinished.get()) {
                finishAndDismissToast(dialog, animView, layoutSuccess, resultHolder[0], listener);
            }
        }, 1600);
    }

    private static void finishAndDismissToast(
            Dialog dialog,
            ConversionAnimationView animView,
            View layoutSuccess,
            ToastPackageBuilder.BuildResult result,
            OnToastBuildCompleteListener listener
    ) {
        if (layoutSuccess != null) {
            layoutSuccess.setVisibility(View.VISIBLE);
            layoutSuccess.setAlpha(0f);
            layoutSuccess.animate().alpha(1f).setDuration(200).start();
        }

        MAIN_HANDLER.postDelayed(() -> {
            try {
                if (animView != null) {
                    animView.stopAnimationLoop();
                }
                if (dialog.isShowing()) {
                    dialog.dismiss();
                }
            } catch (Throwable ignored) {}

            if (listener != null) {
                listener.onComplete(result);
            }
        }, 400);
    }

    public interface ClassToSmaliTask {
        com.android.modding.tools.helpers.ClassToSmaliProcessor.ConversionResult execute(
                com.android.modding.tools.generators.JavaToSmaliToolchain.ProgressListener listener);
    }

    public interface OnClassToSmaliCompleteListener {
        void onComplete(com.android.modding.tools.helpers.ClassToSmaliProcessor.ConversionResult result);
    }

    public static void showAndExecuteClassToSmali(
            Activity activity,
            String sourceName,
            ClassToSmaliTask task,
            OnClassToSmaliCompleteListener listener
    ) {
        if (activity == null || activity.isFinishing()) return;

        Dialog dialog = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_fullscreen_generation);
        dialog.setCancelable(false);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.argb(250, 3, 11, 18)));
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
            window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN);
        }

        TextView tvBadge = dialog.findViewById(R.id.tv_gen_badge);
        TextView tvTitle = dialog.findViewById(R.id.tv_gen_target_title);
        TextView tvSubtitle = dialog.findViewById(R.id.tv_gen_subtitle);
        ConversionAnimationView animView = dialog.findViewById(R.id.gen_anim_view);
        TextView tvStageCounter = dialog.findViewById(R.id.tv_gen_stage_counter);
        TextView tvPercentage = dialog.findViewById(R.id.tv_gen_percentage);
        ProgressBar progressBar = dialog.findViewById(R.id.progress_bar_gen);
        TextView tvStatus = dialog.findViewById(R.id.tv_gen_status);
        View layoutSuccess = dialog.findViewById(R.id.layout_gen_success);
        TextView tvSpecs = dialog.findViewById(R.id.tv_gen_specs);

        String cleanTitle = sourceName != null && !sourceName.trim().isEmpty() ? sourceName : "Java to Smali";
        if (tvBadge != null) {
            tvBadge.setText("⚡ DALVIK / SMALI MATRIX ⚡");
        }
        if (tvTitle != null) {
            tvTitle.setText("⚡ " + cleanTitle.toUpperCase());
        }
        if (tvSubtitle != null) {
            tvSubtitle.setText("Compiling Java to Dalvik Bytecode • Baksmali Disassembler");
        }

        if (animView != null) {
            animView.loadSelectedFromPrefs();
            animView.setLanguages("JAVA", "SMALI");
            animView.updateState(15, "Initializing compilation workspace...");
            animView.startAnimationLoop();
            if (tvBadge != null) {
                String styleTitle = animView.getActiveStyleTitle();
                if (styleTitle != null && !styleTitle.isEmpty()) {
                    tvBadge.setText("⚡ " + styleTitle.toUpperCase());
                }
            }
        }

        dialog.show();

        final String[] stages = new String[]{
                "Stage 1/5 • Parsing Java Syntax & Classes Architecture...",
                "Stage 2/5 • Generating Dalvik Virtual Machine Bytecode...",
                "Stage 3/5 • Compiling DEX Binary via Google D8 Compiler...",
                "Stage 4/5 • Running Baksmali Disassembler Engine...",
                "Stage 5/5 • Formatting & Validating Smali Instructions..."
        };

        final AtomicBoolean buildFinished = new AtomicBoolean(false);
        final AtomicBoolean animFinished = new AtomicBoolean(false);
        final com.android.modding.tools.helpers.ClassToSmaliProcessor.ConversionResult[] resultHolder =
                new com.android.modding.tools.helpers.ClassToSmaliProcessor.ConversionResult[1];

        // Background compilation task
        new Thread(() -> {
            try {
                if (task != null) {
                    resultHolder[0] = task.execute(null);
                }
            } catch (Throwable t) {
                resultHolder[0] = com.android.modding.tools.helpers.ClassToSmaliProcessor.ConversionResult.failure(
                        "Conversion Failed", t.getMessage(), null);
            }
            buildFinished.set(true);
            MAIN_HANDLER.post(() -> {
                if (animFinished.get()) {
                    finishAndDismissClassToSmali(dialog, animView, layoutSuccess, resultHolder[0], listener);
                }
            });
        }).start();

        // Stage 1
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("STAGE 1/5");
            if (tvPercentage != null) tvPercentage.setText("20%");
            if (progressBar != null) progressBar.setProgress(20);
            if (tvStatus != null) tvStatus.setText(stages[0]);
            if (animView != null) animView.updateState(20, stages[0]);
        }, 150);

        // Stage 2
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("STAGE 2/5");
            if (tvPercentage != null) tvPercentage.setText("45%");
            if (progressBar != null) progressBar.setProgress(45);
            if (tvStatus != null) tvStatus.setText(stages[1]);
            if (animView != null) animView.updateState(45, stages[1]);
        }, 500);

        // Stage 3
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("STAGE 3/5");
            if (tvPercentage != null) tvPercentage.setText("70%");
            if (progressBar != null) progressBar.setProgress(70);
            if (tvStatus != null) tvStatus.setText(stages[2]);
            if (animView != null) animView.updateState(70, stages[2]);
        }, 850);

        // Stage 4
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("STAGE 4/5");
            if (tvPercentage != null) tvPercentage.setText("90%");
            if (progressBar != null) progressBar.setProgress(90);
            if (tvStatus != null) tvStatus.setText(stages[3]);
            if (animView != null) animView.updateState(90, stages[3]);
        }, 1250);

        // Stage 5 (100% Completed)
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("STAGE 5/5");
            if (tvPercentage != null) tvPercentage.setText("100%");
            if (progressBar != null) progressBar.setProgress(100);
            if (tvStatus != null) tvStatus.setText(stages[4]);
            if (animView != null) animView.updateState(100, "✓ Complete: Smali & DEX Ready!");
            animFinished.set(true);
            if (buildFinished.get()) {
                finishAndDismissClassToSmali(dialog, animView, layoutSuccess, resultHolder[0], listener);
            }
        }, 1600);
    }

    private static void finishAndDismissClassToSmali(
            Dialog dialog,
            ConversionAnimationView animView,
            View layoutSuccess,
            com.android.modding.tools.helpers.ClassToSmaliProcessor.ConversionResult result,
            OnClassToSmaliCompleteListener listener
    ) {
        if (layoutSuccess != null) {
            layoutSuccess.setVisibility(View.VISIBLE);
            layoutSuccess.setAlpha(0f);
            layoutSuccess.animate().alpha(1f).setDuration(200).start();
        }
        MAIN_HANDLER.postDelayed(() -> {
            try {
                if (animView != null) {
                    animView.stopAnimationLoop();
                }
                if (dialog.isShowing()) {
                    dialog.dismiss();
                }
            } catch (Throwable ignored) {}
            if (listener != null) {
                listener.onComplete(result);
            }
        }, 400);
    }

    public interface DexToJavaTask {
        com.android.modding.tools.generators.DexToJavaEngine.DecompileResult execute(
                com.android.modding.tools.generators.DexToJavaEngine.ProgressListener listener);
    }

    public interface OnDexToJavaCompleteListener {
        void onComplete(com.android.modding.tools.generators.DexToJavaEngine.DecompileResult result);
    }

    public static void showAndExecuteDexToJava(
            Activity activity,
            String sourceName,
            DexToJavaTask task,
            OnDexToJavaCompleteListener listener
    ) {
        if (activity == null || activity.isFinishing()) return;

        Dialog dialog = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_fullscreen_generation);
        dialog.setCancelable(false);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.argb(250, 3, 11, 18)));
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
            window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN);
        }

        TextView tvBadge = dialog.findViewById(R.id.tv_gen_badge);
        TextView tvTitle = dialog.findViewById(R.id.tv_gen_target_title);
        TextView tvSubtitle = dialog.findViewById(R.id.tv_gen_subtitle);
        ConversionAnimationView animView = dialog.findViewById(R.id.gen_anim_view);
        TextView tvStageCounter = dialog.findViewById(R.id.tv_gen_stage_counter);
        TextView tvPercentage = dialog.findViewById(R.id.tv_gen_percentage);
        ProgressBar progressBar = dialog.findViewById(R.id.progress_bar_gen);
        TextView tvStatus = dialog.findViewById(R.id.tv_gen_status);
        View layoutSuccess = dialog.findViewById(R.id.layout_gen_success);

        String cleanTitle = sourceName != null && !sourceName.trim().isEmpty() ? sourceName : "classes.dex";
        if (tvBadge != null) {
            tvBadge.setText("⚡ DALVIK DECOMPILER");
        }
        if (tvTitle != null) {
            tvTitle.setText(cleanTitle.toUpperCase());
        }
        if (tvSubtitle != null) {
            tvSubtitle.setText("Decompiling DEX Bytecode • Java & Smali Source");
        }

        if (animView != null) {
            animView.loadSelectedFromPrefs();
            animView.setLanguages("DEX", "JAVA");
            animView.updateState(15, "Initializing decompiler engine...");
            animView.startAnimationLoop();
            if (tvBadge != null) {
                String styleTitle = animView.getActiveStyleTitle();
                if (styleTitle != null && !styleTitle.isEmpty()) {
                    tvBadge.setText(styleTitle.toUpperCase());
                }
            }
        }

        dialog.show();

        final String[] stages = new String[]{
                "Analyzing DEX Bytecode & Class Headers...",
                "Disassembling Dalvik Instructions...",
                "Reconstructing Java Syntax Trees...",
                "Formatting Methods & Field Signatures...",
                "Finalizing Java Source Code & Smali..."
        };

        final AtomicBoolean buildFinished = new AtomicBoolean(false);
        final AtomicBoolean animFinished = new AtomicBoolean(false);
        final com.android.modding.tools.generators.DexToJavaEngine.DecompileResult[] resultHolder =
                new com.android.modding.tools.generators.DexToJavaEngine.DecompileResult[1];

        new Thread(() -> {
            try {
                if (task != null) {
                    resultHolder[0] = task.execute((percent, stageDescription) -> {
                        MAIN_HANDLER.post(() -> {
                            if (tvStatus != null) tvStatus.setText(stageDescription);
                        });
                    });
                }
            } catch (Throwable t) {
                resultHolder[0] = com.android.modding.tools.generators.DexToJavaEngine.DecompileResult.failure("Decompilation error: " + t.getMessage());
            }
            buildFinished.set(true);
            MAIN_HANDLER.post(() -> {
                if (animFinished.get()) {
                    finishAndDismissDexToJava(dialog, animView, layoutSuccess, resultHolder[0], listener);
                }
            });
        }).start();

        // Stage 1
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("STAGE 1/5");
            if (tvPercentage != null) tvPercentage.setText("20%");
            if (progressBar != null) progressBar.setProgress(20);
            if (tvStatus != null) tvStatus.setText(stages[0]);
            if (animView != null) animView.updateState(20, stages[0]);
        }, 150);

        // Stage 2
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("STAGE 2/5");
            if (tvPercentage != null) tvPercentage.setText("45%");
            if (progressBar != null) progressBar.setProgress(45);
            if (tvStatus != null) tvStatus.setText(stages[1]);
            if (animView != null) animView.updateState(45, stages[1]);
        }, 500);

        // Stage 3
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("STAGE 3/5");
            if (tvPercentage != null) tvPercentage.setText("70%");
            if (progressBar != null) progressBar.setProgress(70);
            if (tvStatus != null) tvStatus.setText(stages[2]);
            if (animView != null) animView.updateState(70, stages[2]);
        }, 850);

        // Stage 4
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("STAGE 4/5");
            if (tvPercentage != null) tvPercentage.setText("90%");
            if (progressBar != null) progressBar.setProgress(90);
            if (tvStatus != null) tvStatus.setText(stages[3]);
            if (animView != null) animView.updateState(90, stages[3]);
        }, 1250);

        // Stage 5
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("STAGE 5/5");
            if (tvPercentage != null) tvPercentage.setText("100%");
            if (progressBar != null) progressBar.setProgress(100);
            if (tvStatus != null) tvStatus.setText(stages[4]);
            if (animView != null) animView.updateState(100, "✓ Complete: Java & Smali Ready!");
            animFinished.set(true);
            if (buildFinished.get()) {
                finishAndDismissDexToJava(dialog, animView, layoutSuccess, resultHolder[0], listener);
            }
        }, 1600);
    }

    private static void finishAndDismissDexToJava(
            Dialog dialog,
            ConversionAnimationView animView,
            View layoutSuccess,
            com.android.modding.tools.generators.DexToJavaEngine.DecompileResult result,
            OnDexToJavaCompleteListener listener
    ) {
        if (layoutSuccess != null) {
            layoutSuccess.setVisibility(View.VISIBLE);
            layoutSuccess.setAlpha(0f);
            layoutSuccess.animate().alpha(1f).setDuration(200).start();
        }
        MAIN_HANDLER.postDelayed(() -> {
            try {
                if (animView != null) {
                    animView.stopAnimationLoop();
                }
                if (dialog.isShowing()) {
                    dialog.dismiss();
                }
            } catch (Throwable ignored) {}
            if (listener != null) {
                listener.onComplete(result);
            }
        }, 400);
    }

    public interface JavaKotlinTask {
        com.android.modding.tools.generators.JavaKotlinConverterEngine.ConversionResult execute();
    }

    public interface OnJavaKotlinCompleteListener {
        void onComplete(com.android.modding.tools.generators.JavaKotlinConverterEngine.ConversionResult result);
    }

    public static void showAndExecuteJavaKotlin(
            Activity activity,
            String srcLang,
            String dstLang,
            JavaKotlinTask task,
            OnJavaKotlinCompleteListener listener
    ) {
        if (activity == null || activity.isFinishing()) return;

        Dialog dialog = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_fullscreen_generation);
        dialog.setCancelable(false);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.argb(250, 3, 11, 18)));
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
            window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN);
        }

        TextView tvBadge = dialog.findViewById(R.id.tv_gen_badge);
        TextView tvTitle = dialog.findViewById(R.id.tv_gen_target_title);
        TextView tvSubtitle = dialog.findViewById(R.id.tv_gen_subtitle);
        ConversionAnimationView animView = dialog.findViewById(R.id.gen_anim_view);
        TextView tvStageCounter = dialog.findViewById(R.id.tv_gen_stage_counter);
        TextView tvPercentage = dialog.findViewById(R.id.tv_gen_percentage);
        ProgressBar progressBar = dialog.findViewById(R.id.progress_bar_gen);
        TextView tvStatus = dialog.findViewById(R.id.tv_gen_status);
        View layoutSuccess = dialog.findViewById(R.id.layout_gen_success);

        if (tvBadge != null) {
            tvBadge.setText("⚡ CODE CONVERTER");
        }
        if (tvTitle != null) {
            tvTitle.setText(srcLang.toUpperCase() + " ↔ " + dstLang.toUpperCase());
        }
        if (tvSubtitle != null) {
            tvSubtitle.setText("Transforming Syntax • AST Validation");
        }

        if (animView != null) {
            animView.loadSelectedFromPrefs();
            animView.setLanguages(srcLang.toUpperCase(), dstLang.toUpperCase());
            animView.updateState(15, "Parsing code structure...");
            animView.startAnimationLoop();
            if (tvBadge != null) {
                String styleTitle = animView.getActiveStyleTitle();
                if (styleTitle != null && !styleTitle.isEmpty()) {
                    tvBadge.setText(styleTitle.toUpperCase());
                }
            }
        }

        dialog.show();

        final String[] stages = new String[]{
                "Analyzing Source Syntax & Classes...",
                "Building Abstract Syntax Tree (AST)...",
                "Converting Language Constructs...",
                "Optimizing Idiomatic Expressions...",
                "Validating Output Code Structure..."
        };

        final AtomicBoolean buildFinished = new AtomicBoolean(false);
        final AtomicBoolean animFinished = new AtomicBoolean(false);
        final com.android.modding.tools.generators.JavaKotlinConverterEngine.ConversionResult[] resultHolder =
                new com.android.modding.tools.generators.JavaKotlinConverterEngine.ConversionResult[1];

        new Thread(() -> {
            try {
                if (task != null) {
                    resultHolder[0] = task.execute();
                }
            } catch (Throwable t) {
                resultHolder[0] = new com.android.modding.tools.generators.JavaKotlinConverterEngine.ConversionResult(
                        false, "", "Conversion Error", t.getMessage(), "Exception: " + t.toString(),
                        new java.util.ArrayList<>(), 0, 0, 0L
                );
            }
            buildFinished.set(true);
            MAIN_HANDLER.post(() -> {
                if (animFinished.get()) {
                    finishAndDismissJavaKotlin(dialog, animView, layoutSuccess, resultHolder[0], listener);
                }
            });
        }).start();

        // Stage 1
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("STAGE 1/5");
            if (tvPercentage != null) tvPercentage.setText("20%");
            if (progressBar != null) progressBar.setProgress(20);
            if (tvStatus != null) tvStatus.setText(stages[0]);
            if (animView != null) animView.updateState(20, stages[0]);
        }, 150);

        // Stage 2
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("STAGE 2/5");
            if (tvPercentage != null) tvPercentage.setText("45%");
            if (progressBar != null) progressBar.setProgress(45);
            if (tvStatus != null) tvStatus.setText(stages[1]);
            if (animView != null) animView.updateState(45, stages[1]);
        }, 500);

        // Stage 3
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("STAGE 3/5");
            if (tvPercentage != null) tvPercentage.setText("70%");
            if (progressBar != null) progressBar.setProgress(70);
            if (tvStatus != null) tvStatus.setText(stages[2]);
            if (animView != null) animView.updateState(70, stages[2]);
        }, 850);

        // Stage 4
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("STAGE 4/5");
            if (tvPercentage != null) tvPercentage.setText("90%");
            if (progressBar != null) progressBar.setProgress(90);
            if (tvStatus != null) tvStatus.setText(stages[3]);
            if (animView != null) animView.updateState(90, stages[3]);
        }, 1250);

        // Stage 5
        MAIN_HANDLER.postDelayed(() -> {
            if (!dialog.isShowing()) return;
            if (tvStageCounter != null) tvStageCounter.setText("STAGE 5/5");
            if (tvPercentage != null) tvPercentage.setText("100%");
            if (progressBar != null) progressBar.setProgress(100);
            if (tvStatus != null) tvStatus.setText(stages[4]);
            if (animView != null) animView.updateState(100, "✓ Complete: Code Converted!");
            animFinished.set(true);
            if (buildFinished.get()) {
                finishAndDismissJavaKotlin(dialog, animView, layoutSuccess, resultHolder[0], listener);
            }
        }, 1600);
    }

    private static void finishAndDismissJavaKotlin(
            Dialog dialog,
            ConversionAnimationView animView,
            View layoutSuccess,
            com.android.modding.tools.generators.JavaKotlinConverterEngine.ConversionResult result,
            OnJavaKotlinCompleteListener listener
    ) {
        if (layoutSuccess != null) {
            layoutSuccess.setVisibility(View.VISIBLE);
            layoutSuccess.setAlpha(0f);
            layoutSuccess.animate().alpha(1f).setDuration(200).start();
        }
        MAIN_HANDLER.postDelayed(() -> {
            try {
                if (animView != null) {
                    animView.stopAnimationLoop();
                }
                if (dialog.isShowing()) {
                    dialog.dismiss();
                }
            } catch (Throwable ignored) {}
            if (listener != null) {
                listener.onComplete(result);
            }
        }, 400);
    }
}
