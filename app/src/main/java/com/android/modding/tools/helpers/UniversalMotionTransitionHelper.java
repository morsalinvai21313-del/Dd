package com.android.modding.tools.helpers;

import android.animation.LayoutTransition;
import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;

/**
 * Universal Motion & Scroll Transition Helper.
 * Adds fluid scroll-linked transitions, container layout animations,
 * and viewport motion physics across all screens in the application.
 */
public class UniversalMotionTransitionHelper {

    public static void attach(final Activity activity) {
        if (activity == null) return;
        try {
            final View content = activity.findViewById(android.R.id.content);
            if (content != null) {
                content.post(() -> setupHierarchyTransitions(content));
            }
        } catch (Throwable ignored) {}
    }

    public static void setupHierarchyTransitions(View root) {
        if (root == null) return;

        if (root instanceof ScrollView) {
            setupScrollViewMotion((ScrollView) root);
        }

        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            try {
                LayoutTransition lt = vg.getLayoutTransition();
                if (lt == null) {
                    lt = new LayoutTransition();
                    lt.enableTransitionType(LayoutTransition.CHANGING);
                    lt.enableTransitionType(LayoutTransition.APPEARING);
                    lt.enableTransitionType(LayoutTransition.DISAPPEARING);
                    lt.setDuration(LayoutTransition.CHANGE_APPEARING, 180);
                    lt.setDuration(LayoutTransition.CHANGE_DISAPPEARING, 180);
                    lt.setDuration(LayoutTransition.APPEARING, 180);
                    lt.setDuration(LayoutTransition.DISAPPEARING, 140);
                    vg.setLayoutTransition(lt);
                }
            } catch (Throwable ignored) {}

            for (int i = 0; i < vg.getChildCount(); i++) {
                setupHierarchyTransitions(vg.getChildAt(i));
            }
        }
    }

    private static void setupScrollViewMotion(final ScrollView sv) {
        if (sv == null) return;

        // Smooth overscroll physics
        sv.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);

        sv.setOnScrollChangeListener((v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            int deltaY = scrollY - oldScrollY;
            if (Math.abs(deltaY) < 1) return;

            // Micro-parallax on child cards inside ScrollView
            if (sv.getChildCount() > 0 && sv.getChildAt(0) instanceof ViewGroup) {
                ViewGroup container = (ViewGroup) sv.getChildAt(0);
                int count = Math.min(container.getChildCount(), 20);
                int svHeight = sv.getHeight();
                if (svHeight <= 0) return;

                for (int i = 0; i < count; i++) {
                    View child = container.getChildAt(i);
                    int topInParent = child.getTop() - scrollY;
                    if (topInParent >= -child.getHeight() && topInParent <= svHeight) {
                        float centerOffset = (topInParent + (child.getHeight() / 2f) - (svHeight / 2f)) / (svHeight / 2f);
                        float targetScale = 1.0f - (Math.abs(centerOffset) * 0.015f);
                        targetScale = Math.max(0.975f, Math.min(1.0f, targetScale));
                        child.setScaleX(targetScale);
                        child.setScaleY(targetScale);
                    }
                }
            }
        });
    }
}
