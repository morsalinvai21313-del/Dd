package com.example;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class XmlValidator {

    private static final Pattern HEX_COLOR_PATTERN = Pattern.compile("^#(?:[0-9a-fA-F]{3,4}|[0-9a-fA-F]{6}|[0-9a-fA-F]{8})$");

    public static class ValidationResult {
        private final boolean valid;
        private final List<String> errors;
        private final List<String> warnings;

        public ValidationResult(boolean valid, List<String> errors, List<String> warnings) {
            this.valid = valid;
            this.errors = errors;
            this.warnings = warnings;
        }

        public boolean isValid() {
            return valid;
        }

        public List<String> getErrors() {
            return errors;
        }

        public List<String> getWarnings() {
            return warnings;
        }

        public String getSummary() {
            StringBuilder sb = new StringBuilder();
            if (!valid) {
                sb.append("Validation Failed:\n");
                for (String err : errors) {
                    sb.append("• ").append(err).append("\n");
                }
            } else {
                sb.append("Valid Android XML!\n");
            }
            if (!warnings.isEmpty()) {
                sb.append("\nWarnings:\n");
                for (String warn : warnings) {
                    sb.append("• ").append(warn).append("\n");
                }
            }
            return sb.toString().trim();
        }
    }

    public static ValidationResult validateXml(String xml) {
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        if (xml == null || xml.trim().isEmpty()) {
            errors.add("XML content is empty.");
            return new ValidationResult(false, errors, warnings);
        }

        String trimmed = xml.trim();

        // Check root tags
        boolean hasRoot = trimmed.contains("<shape") || trimmed.contains("<selector")
                || trimmed.contains("<layer-list") || trimmed.contains("<ripple")
                || trimmed.contains("<LinearLayout") || trimmed.contains("<RelativeLayout")
                || trimmed.contains("<FrameLayout") || trimmed.contains("<ScrollView");

        if (!hasRoot) {
            errors.add("XML does not contain a recognized Android root element (<shape>, <selector>, <layer-list>, <ripple>, etc.).");
        }

        // Check basic tag balance
        if (countOccurrences(trimmed, "<shape") > countOccurrences(trimmed, "</shape>")) {
            if (!trimmed.contains("/>")) {
                warnings.add("Unclosed <shape> tag detected.");
            }
        }
        if (countOccurrences(trimmed, "<selector") != countOccurrences(trimmed, "</selector>")) {
            errors.add("Mismatched <selector> opening and closing tags.");
        }
        if (countOccurrences(trimmed, "<layer-list") != countOccurrences(trimmed, "</layer-list>")) {
            errors.add("Mismatched <layer-list> opening and closing tags.");
        }

        // Check android namespace
        if (!trimmed.contains("xmlns:android=\"http://schemas.android.com/apk/res/android\"")) {
            errors.add("Root element is missing the required android namespace declaration (xmlns:android=...).");
        }

        return new ValidationResult(errors.isEmpty(), errors, warnings);
    }

    public static boolean isValidHexColor(String hex) {
        if (hex == null) return false;
        return HEX_COLOR_PATTERN.matcher(hex.trim()).matches();
    }

    private static int countOccurrences(String str, String find) {
        int count = 0;
        int idx = 0;
        while ((idx = str.indexOf(find, idx)) != -1) {
            count++;
            idx += find.length();
        }
        return count;
    }
}
