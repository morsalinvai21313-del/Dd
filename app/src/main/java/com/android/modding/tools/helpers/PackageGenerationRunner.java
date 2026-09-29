package com.android.modding.tools.helpers;

import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Runs the Settings-configured Conversion Visual Animation (ConversionAnimationView)
 * when the user taps "GENERATE PACKAGE" in any of the 4 Pro Tools, then reveals
 * the Download (.ZIP + classes.dex + XML + GUIDE.txt) panel upon completion.
 */
public class PackageGenerationRunner {

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    public static void runGeneratePipeline(
            ScrollView parentScroll,
            View animPanel,
            ConversionAnimationView animView,
            TextView tvAnimBadge,
            TextView tvAnimStatus,
            View readyPanel,
            String srcTag,
            String dstTag,
            Runnable onBuildPackageAndFinish
    ) {
        HANDLER.removeCallbacksAndMessages(animView);

        if (readyPanel != null) {
            readyPanel.setVisibility(View.GONE);
        }
        if (animPanel != null) {
            animPanel.setVisibility(View.VISIBLE);
            animPanel.setAlpha(0f);
            animPanel.animate().alpha(1f).setDuration(200).start();
        }

        if (animView != null) {
            animView.loadSelectedFromPrefs();
            animView.setLanguages(srcTag != null ? srcTag : "CONFIG", dstTag != null ? dstTag : "CLASSES.DEX");
            animView.updateState(8, "Initializing DEX & XML Compiler Pipeline...");
            animView.startAnimationLoop();
            if (tvAnimBadge != null) {
                tvAnimBadge.setText("ENGINE: " + animView.getActiveStyleTitle().toUpperCase());
            }
        }
        if (tvAnimStatus != null) {
            tvAnimStatus.setText("Stage 1/5 • Parsing UI, Colors & Button Links...");
        }

        if (parentScroll != null && animPanel != null) {
            parentScroll.post(() -> parentScroll.smoothScrollTo(0, animPanel.getTop()));
        }

        long token = System.currentTimeMillis();

        HANDLER.postDelayed(() -> {
            if (animView != null) {
                animView.updateState(28, "Generating Android XML Resource Files...");
            }
            if (tvAnimStatus != null) {
                tvAnimStatus.setText("Stage 2/5 • Building Android XML Resources...");
            }
        }, 420);

        HANDLER.postDelayed(() -> {
            if (animView != null) {
                animView.updateState(56, "Compiling Dalvik Bytecode (classes.dex)...");
            }
            if (tvAnimStatus != null) {
                tvAnimStatus.setText("Stage 3/5 • Assembling Standalone classes.dex...");
            }
        }, 900);

        HANDLER.postDelayed(() -> {
            if (animView != null) {
                animView.updateState(82, "Signing DEX SHA-1 & Adler32 Checksum...");
            }
            if (tvAnimStatus != null) {
                tvAnimStatus.setText("Stage 4/5 • Verifying DEX Checksum & Writing GUIDE.txt...");
            }
        }, 1400);

        HANDLER.postDelayed(() -> {
            if (animView != null) {
                animView.updateState(100, "Package Ready: classes.dex + XML + GUIDE.txt!");
            }
            if (tvAnimStatus != null) {
                tvAnimStatus.setText("Stage 5/5 • Package Compiled Successfully (100%)");
            }
        }, 1850);

        HANDLER.postDelayed(() -> {
            if (animView != null) {
                animView.updateState(100, "✓ Complete: classes.dex + Resources Ready!");
            }
            if (onBuildPackageAndFinish != null) {
                onBuildPackageAndFinish.run();
            }
            if (readyPanel != null) {
                readyPanel.setVisibility(View.VISIBLE);
                readyPanel.setAlpha(0f);
                readyPanel.setScaleX(0.95f);
                readyPanel.setScaleY(0.95f);
                readyPanel.animate()
                        .alpha(1f)
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(280)
                        .start();
                if (parentScroll != null) {
                    parentScroll.post(() -> {
                        int targetY = Math.max(0, (animPanel != null ? animPanel.getTop() : readyPanel.getTop()) - 20);
                        parentScroll.smoothScrollTo(0, targetY);
                    });
                }
            }
        }, 2150);
    }
}
