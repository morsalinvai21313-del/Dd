package com.example;

import android.view.MotionEvent;
import android.view.View;

public class XmlFormatter {

    /**
     * Pretty formats and indents XML cleanly with 4 spaces per nesting level.
     */
    public static String formatXml(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "";
        }

        StringBuilder result = new StringBuilder();
        String[] lines = input.split("\n");
        int indentLevel = 0;
        final String INDENT = "    ";

        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }

            // If line starts with closing tag </
            if (line.startsWith("</")) {
                indentLevel = Math.max(0, indentLevel - 1);
            }

            for (int i = 0; i < indentLevel; i++) {
                result.append(INDENT);
            }
            result.append(line).append("\n");

            // If line starts with opening tag <... and does not end with /> or </...
            if (line.startsWith("<") && !line.startsWith("<?") && !line.startsWith("<!--")
                    && !line.startsWith("</") && !line.endsWith("/>") && !line.contains("</")) {
                indentLevel++;
            }
        }

        return result.toString().trim();
    }

    /**
     * Prevents parent ScrollViews from intercepting touch events when scrolling inside the code box.
     * Ensures both vertical and horizontal dragging scrolls the code box content directly.
     */
    public static void enableCodeBoxScroll(final View codeView, final View verticalScroll, final View horizontalScroll) {
        View.OnTouchListener listener = new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                    android.view.ViewParent parent = v.getParent();
                    while (parent != null) {
                        parent.requestDisallowInterceptTouchEvent(true);
                        parent = parent.getParent();
                    }
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    android.view.ViewParent parent = v.getParent();
                    while (parent != null) {
                        parent.requestDisallowInterceptTouchEvent(false);
                        parent = parent.getParent();
                    }
                }

                if (v == codeView && verticalScroll != null) {
                    verticalScroll.dispatchTouchEvent(event);
                    return true;
                }
                return false;
            }
        };

        if (codeView != null) {
            codeView.setClickable(true);
            codeView.setOnTouchListener(listener);
        }
        if (verticalScroll != null) {
            verticalScroll.setOnTouchListener(listener);
        }
        if (horizontalScroll != null) {
            horizontalScroll.setOnTouchListener(listener);
        }
    }

    public static void enableCodeBoxScroll(final View codeView) {
        if (codeView == null) return;
        View parent1 = (codeView.getParent() instanceof View) ? (View) codeView.getParent() : null;
        View parent2 = (parent1 != null && parent1.getParent() instanceof View) ? (View) parent1.getParent() : null;
        enableCodeBoxScroll(codeView, parent1, parent2);
    }
}
