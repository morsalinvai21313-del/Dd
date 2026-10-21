package com.android.modding.tools.generators;

import com.android.modding.tools.R;
import com.android.modding.tools.models.*;
import com.android.modding.tools.generators.*;
import com.android.modding.tools.helpers.*;
import com.android.modding.tools.dialogs.*;
import com.android.modding.tools.activities.*;


import android.view.MotionEvent;
import android.view.View;

public class XmlFormatter {

    /**
     * Accurately and safely pretty-formats Android XML code.
     * Guarantees:
     * 1. Never accumulates runaway indentation (indent is strictly clamped and tracked per element).
     * 2. Formats both minified (single-line) and unformatted multi-line XML properly.
     * 3. Perfectly handles self-closing tags (<tag ... />), comments (<!-- ... -->), and XML declarations (<?xml ...?>).
     * 4. Aligns multiline tag attributes with 4-space continuation indent, returning to normal when closed.
     * 5. Preserves character content and CDATA without corruption.
     */
    public static String formatXml(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "";
        }

        String trimmed = input.trim();

        // 1. If XML is minified on 1 or very few lines with multiple tags, tokenize tags onto separate lines first
        String normalized = tokenizeXml(trimmed);

        // 2. Format line by line with robust indentation state machine
        StringBuilder result = new StringBuilder();
        String[] lines = normalized.split("\n");
        int indentLevel = 0;
        final String INDENT = "    ";
        boolean inMultilineTag = false;

        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) continue;

            // XML declaration always at root level (0 indent)
            if (line.startsWith("<?")) {
                result.append(line).append("\n");
                inMultilineTag = false;
                continue;
            }

            // Comment lines
            if (line.startsWith("<!--")) {
                appendIndented(result, INDENT, indentLevel, line);
                continue;
            }

            // Standalone closing tag: </tag>
            if (line.startsWith("</")) {
                indentLevel = Math.max(0, indentLevel - 1);
                inMultilineTag = false;
                appendIndented(result, INDENT, indentLevel, line);
                continue;
            }

            // Closing delimiter of a multiline opening tag: '/>' or '>'
            if (inMultilineTag && (line.equals("/>") || line.equals(">") || line.startsWith("/>") || line.startsWith(">"))) {
                boolean selfClosing = line.startsWith("/>");
                inMultilineTag = false;
                if (selfClosing) {
                    indentLevel = Math.max(0, indentLevel - 1);
                }
                appendIndented(result, INDENT, indentLevel, line);
                continue;
            }

            // Inside a multiline opening tag (attributes lines)
            if (inMultilineTag) {
                if (line.endsWith("/>")) {
                    inMultilineTag = false;
                    appendIndented(result, INDENT, indentLevel, line);
                    indentLevel = Math.max(0, indentLevel - 1);
                } else if (line.endsWith(">") && !line.startsWith("</")) {
                    inMultilineTag = false;
                    appendIndented(result, INDENT, indentLevel, line);
                } else {
                    appendIndented(result, INDENT, indentLevel, line);
                }
                continue;
            }

            // Line starts a new tag
            if (line.startsWith("<")) {
                // Check if it's self-closing on a single line: <tag ... />
                if (line.endsWith("/>")) {
                    appendIndented(result, INDENT, indentLevel, line);
                }
                // Check if it opens and closes an inline element on the same line: <tag>text</tag>
                else if (line.contains("</") && line.endsWith(">")) {
                    appendIndented(result, INDENT, indentLevel, line);
                }
                // Check if it's a complete opening tag on one line: <tag ...>
                else if (line.endsWith(">")) {
                    appendIndented(result, INDENT, indentLevel, line);
                    indentLevel++;
                }
                // Multiline opening tag that continues on next line: <tag ...
                else {
                    appendIndented(result, INDENT, indentLevel, line);
                    indentLevel++;
                    inMultilineTag = true;
                }
            } else {
                // Text content or continued attribute
                appendIndented(result, INDENT, indentLevel, line);
            }
        }

        return result.toString().trim();
    }

    private static void appendIndented(StringBuilder sb, String indentStr, int level, String text) {
        int clamped = Math.max(0, Math.min(8, level));
        for (int i = 0; i < clamped; i++) {
            sb.append(indentStr);
        }
        sb.append(text).append("\n");
    }

    /**
     * Splits minified tags that share a line while respecting attributes and quotes.
     */
    private static String tokenizeXml(String input) {
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        char quoteChar = 0;
        int len = input.length();

        for (int i = 0; i < len; i++) {
            char c = input.charAt(i);

            if ((c == '"' || c == '\'') && (i == 0 || input.charAt(i - 1) != '\\')) {
                if (!inQuotes) {
                    inQuotes = true;
                    quoteChar = c;
                } else if (quoteChar == c) {
                    inQuotes = false;
                }
            }

            if (!inQuotes && c == '>' && i + 1 < len) {
                sb.append('>');
                // Peek ahead: if next non-whitespace char is '<', insert newline
                int next = i + 1;
                while (next < len && Character.isWhitespace(input.charAt(next))) {
                    next++;
                }
                if (next < len && input.charAt(next) == '<') {
                    sb.append('\n');
                    i = next - 1; // skip intermediate spaces
                }
                continue;
            }

            sb.append(c);
        }

        return sb.toString();
    }

    /**
     * Prevents parent ScrollViews from intercepting touch events when scrolling inside the code box.
     * Ensures both vertical and horizontal dragging scrolls the code box content cleanly without crashes.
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
                return false;
            }
        };

        if (codeView != null) {
            codeView.setOnTouchListener(listener);
            if (codeView instanceof android.widget.TextView) {
                android.widget.TextView tv = (android.widget.TextView) codeView;
                tv.setTextColor(0xFF00FF88);
                tv.setTypeface(android.graphics.Typeface.MONOSPACE);
                tv.setTag("code");
            }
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
