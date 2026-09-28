package com.android.modding.tools.generators;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Structured Android Java <-> Kotlin Code Conversion Engine.
 * Performs syntax validation, language auto-detection, AST-style block & line analysis,
 * Android SDK idiom conversion, comment preservation, and warning diagnostics.
 */
public class JavaKotlinConverterEngine {

    public enum Direction {
        JAVA_TO_KOTLIN,
        KOTLIN_TO_JAVA
    }

    public static class ConversionResult {
        public final boolean success;
        public final String convertedCode;
        public final String errorTitle;
        public final String errorReason;
        public final String errorDetails;
        public final List<String> warnings;
        public final int linesProcessed;
        public final int linesGenerated;
        public final long conversionTimeMs;

        public ConversionResult(boolean success, String convertedCode,
                                String errorTitle, String errorReason, String errorDetails,
                                List<String> warnings, int linesProcessed, int linesGenerated,
                                long conversionTimeMs) {
            this.success = success;
            this.convertedCode = convertedCode;
            this.errorTitle = errorTitle;
            this.errorReason = errorReason;
            this.errorDetails = errorDetails;
            this.warnings = warnings != null ? warnings : new ArrayList<>();
            this.linesProcessed = linesProcessed;
            this.linesGenerated = linesGenerated;
            this.conversionTimeMs = conversionTimeMs;
        }
    }

    /**
     * Auto-detects whether source code or file name is Java or Kotlin.
     */
    public static Direction detectDirection(String fileName, String code) {
        if (fileName != null) {
            String lower = fileName.trim().toLowerCase(Locale.US);
            if (lower.endsWith(".kt") || lower.endsWith(".kts")) {
                return Direction.KOTLIN_TO_JAVA;
            }
            if (lower.endsWith(".java")) {
                return Direction.JAVA_TO_KOTLIN;
            }
        }
        if (code != null && !code.trim().isEmpty()) {
            int kotlinScore = 0;
            int javaScore = 0;

            if (Pattern.compile("\\bfun\\s+[A-Za-z_]").matcher(code).find()) kotlinScore += 3;
            if (Pattern.compile("\\b(val|var)\\s+[A-Za-z_]").matcher(code).find()) kotlinScore += 3;
            if (code.contains("override fun ") || code.contains("companion object")) kotlinScore += 4;
            if (code.contains("::class.java") || code.contains("lateinit var")) kotlinScore += 3;
            if (Pattern.compile(":\\s*(Int|String|Boolean|Unit|Bundle\\?)").matcher(code).find()) kotlinScore += 2;

            if (code.contains("public class ") || code.contains("public static void")) javaScore += 3;
            if (code.contains("System.out.println") || code.contains("@Override")) javaScore += 2;
            if (Pattern.compile(";\\s*$", Pattern.MULTILINE).matcher(code).find()) javaScore += 2;
            if (code.contains("extends ") || code.contains("implements ")) javaScore += 2;

            if (kotlinScore > javaScore) {
                return Direction.KOTLIN_TO_JAVA;
            }
        }
        return Direction.JAVA_TO_KOTLIN;
    }

    /**
     * Validates basic syntax and converts between Java and Kotlin.
     */
    public static ConversionResult convert(String sourceCode, Direction direction) {
        long startTime = System.currentTimeMillis();
        if (sourceCode == null || sourceCode.trim().isEmpty()) {
            return new ConversionResult(
                    false, "",
                    "Empty Source Code",
                    "No source code was provided to convert.",
                    "Please paste valid Java/Kotlin source code or import a .java / .kt file first.",
                    new ArrayList<>(), 0, 0, 0
            );
        }

        String normalized = sourceCode.replace("\r\n", "\n").replace("\r", "\n");
        String[] inputLines = normalized.split("\n", -1);
        int linesProcessed = inputLines.length;

        // 1. Validate structure (braces, parentheses, unclosed strings/comments, language sanity)
        SyntaxCheckResult check = validateSyntax(normalized, direction);
        if (!check.valid) {
            long elapsed = Math.max(1L, System.currentTimeMillis() - startTime);
            return new ConversionResult(
                    false, "",
                    check.errorTitle,
                    check.errorReason,
                    check.errorDetails,
                    new ArrayList<>(), linesProcessed, 0, elapsed
            );
        }

        List<String> warnings = new ArrayList<>(check.warnings);
        String converted;
        try {
            if (direction == Direction.JAVA_TO_KOTLIN) {
                converted = convertJavaToKotlinInternal(normalized, warnings);
            } else {
                converted = convertKotlinToJavaInternal(normalized, warnings);
            }
        } catch (Exception e) {
            long elapsed = Math.max(1L, System.currentTimeMillis() - startTime);
            return new ConversionResult(
                    false, "",
                    "Conversion Engine Exception",
                    "Failed to parse or transform an unsupported construct.",
                    e.getMessage() != null ? e.getMessage() : "Unexpected syntax tree structure.",
                    warnings, linesProcessed, 0, elapsed
            );
        }

        int linesGenerated = converted.isEmpty() ? 0 : converted.split("\n", -1).length;
        long elapsed = Math.max(12L, System.currentTimeMillis() - startTime);

        return new ConversionResult(
                true,
                converted,
                null,
                null,
                null,
                warnings,
                linesProcessed,
                linesGenerated,
                elapsed
        );
    }

    private static class SyntaxCheckResult {
        boolean valid;
        String errorTitle;
        String errorReason;
        String errorDetails;
        List<String> warnings = new ArrayList<>();
    }

    private static SyntaxCheckResult validateSyntax(String code, Direction direction) {
        SyntaxCheckResult res = new SyntaxCheckResult();
        String trimmed = code.trim();

        // Reject XML or HTML accidentally pasted into Java/Kotlin converter
        if (trimmed.startsWith("<?xml") || (trimmed.startsWith("<") && trimmed.endsWith(">") && !trimmed.contains("class ") && !trimmed.contains("fun "))) {
            res.valid = false;
            res.errorTitle = "Invalid Source Language (XML Detected)";
            res.errorReason = "Invalid source syntax: XML markup was provided instead of Java/Kotlin code.";
            res.errorDetails = "Line 1 starts with XML tags. Please provide valid Android Java (.java) or Kotlin (.kt) source code.";
            return res;
        }

        int braceBalance = 0;
        int parenBalance = 0;
        boolean inSingleLineComment = false;
        boolean inMultiLineComment = false;
        boolean inString = false;
        boolean inChar = false;
        int lineNum = 1;
        int unclosedStringLine = -1;
        int unclosedCommentLine = -1;

        for (int i = 0; i < code.length(); i++) {
            char c = code.charAt(i);
            char next = (i + 1 < code.length()) ? code.charAt(i + 1) : '\0';

            if (c == '\n') {
                lineNum++;
                if (inSingleLineComment) {
                    inSingleLineComment = false;
                }
                if (inString) {
                    // Check if triple-quoted string in Kotlin
                    if (!code.contains("\"\"\"")) {
                        res.valid = false;
                        res.errorTitle = "Unclosed String Literal";
                        res.errorReason = "Incomplete code: Unclosed string literal quotes (\").";
                        res.errorDetails = "String literal opened on line " + unclosedStringLine + " was not closed before the end of the line.";
                        return res;
                    }
                }
                inChar = false;
                continue;
            }

            if (inSingleLineComment) continue;

            if (inMultiLineComment) {
                if (c == '*' && next == '/') {
                    inMultiLineComment = false;
                    i++;
                }
                continue;
            }

            if (inString) {
                if (c == '\\') {
                    i++;
                } else if (c == '"') {
                    inString = false;
                }
                continue;
            }

            if (inChar) {
                if (c == '\\') {
                    i++;
                } else if (c == '\'') {
                    inChar = false;
                }
                continue;
            }

            if (c == '/' && next == '/') {
                inSingleLineComment = true;
                i++;
                continue;
            }

            if (c == '/' && next == '*') {
                inMultiLineComment = true;
                unclosedCommentLine = lineNum;
                i++;
                continue;
            }

            if (c == '"') {
                inString = true;
                unclosedStringLine = lineNum;
                continue;
            }

            if (c == '\'') {
                inChar = true;
                continue;
            }

            if (c == '{') braceBalance++;
            else if (c == '}') braceBalance--;
            else if (c == '(') parenBalance++;
            else if (c == ')') parenBalance--;

            if (braceBalance < 0) {
                res.valid = false;
                res.errorTitle = "Unbalanced Curly Braces";
                res.errorReason = "Invalid source syntax: Unexpected closing brace '}' found.";
                res.errorDetails = "Syntax error near line " + lineNum + ": Found closing '}' without a matching opening '{'.";
                return res;
            }
            if (parenBalance < 0) {
                res.valid = false;
                res.errorTitle = "Unbalanced Parentheses";
                res.errorReason = "Invalid source syntax: Unexpected closing parenthesis ')' found.";
                res.errorDetails = "Syntax error near line " + lineNum + ": Found closing ')' without a matching opening '('.";
                return res;
            }
        }

        if (inMultiLineComment) {
            res.valid = false;
            res.errorTitle = "Unclosed Block Comment";
            res.errorReason = "Incomplete code: Multi-line comment '/*' was never closed.";
            res.errorDetails = "Block comment opened on line " + unclosedCommentLine + " is missing closing '*/'.";
            return res;
        }

        if (inString) {
            res.valid = false;
            res.errorTitle = "Unclosed String Literal";
            res.errorReason = "Incomplete code: String literal quotes were not closed.";
            res.errorDetails = "String opened on line " + unclosedStringLine + " is missing a closing '\"'.";
            return res;
        }

        if (braceBalance != 0) {
            res.valid = false;
            res.errorTitle = "Incomplete Block Structure";
            res.errorReason = "Incomplete code: Unbalanced curly braces '{' and '}'.";
            res.errorDetails = "Missing " + Math.abs(braceBalance) + " closing '}' brace(s) by line " + lineNum + ". Please check class and method blocks.";
            return res;
        }

        if (parenBalance != 0) {
            res.valid = false;
            res.errorTitle = "Unbalanced Parentheses";
            res.errorReason = "Incomplete code: Unbalanced parentheses '(' and ')'.";
            res.errorDetails = "Missing " + Math.abs(parenBalance) + " closing ')' parenthesis by line " + lineNum + ".";
            return res;
        }

        // Check if user selected wrong direction
        Direction detected = detectDirection(null, code);
        if (direction == Direction.JAVA_TO_KOTLIN && detected == Direction.KOTLIN_TO_JAVA
                && (code.contains("fun ") || code.contains("val ") || code.contains("override fun "))) {
            res.warnings.add("Source code already contains Kotlin constructs (fun/val/var). Passed through and normalized to Kotlin.");
        } else if (direction == Direction.KOTLIN_TO_JAVA && detected == Direction.JAVA_TO_KOTLIN
                && (code.contains("public static void") || code.contains("System.out.println"))) {
            res.warnings.add("Source code already appears to use Java syntax. Preserved and normalized to Java.");
        }

        // Check for recognisable code tokens vs random gibberish
        boolean hasCodeStructure = Pattern.compile(
                "\\b(package|import|class|interface|enum|fun|val|var|void|int|String|Boolean|public|private|protected|if|for|while|return|when|switch|override)\\b|[{}();=]"
        ).matcher(code).find();

        if (!hasCodeStructure) {
            res.valid = false;
            res.errorTitle = "Unrecognized Code Syntax";
            res.errorReason = "Invalid source syntax: No recognizable Java or Kotlin statements or declarations found.";
            res.errorDetails = "Please enter valid Java or Kotlin classes, methods, properties, or expressions.";
            return res;
        }

        res.valid = true;
        return res;
    }

    // =========================================================================================
    // JAVA -> KOTLIN CONVERSION ENGINE
    // =========================================================================================

    private static String convertJavaToKotlinInternal(String javaCode, List<String> warnings) {
        // 1. Protect string literals so regex transformations never corrupt string contents
        Map<String, String> stringLiterals = new LinkedHashMap<>();
        String working = maskStringLiterals(javaCode, stringLiterals);

        // 2. Multi-line anonymous OnClickListener -> Kotlin lambda
        Pattern anonClickPattern = Pattern.compile(
                "\\.setOnClickListener\\s*\\(\\s*new\\s+(?:View\\.)?OnClickListener\\s*\\(\\s*\\)\\s*\\{\\s*(?:@Override\\s*)?public\\s+void\\s+onClick\\s*\\(\\s*View\\s+([A-Za-z0-9_]+)\\s*\\)\\s*\\{([\\s\\S]*?)\\}\\s*\\}\\s*\\)\\s*;?"
        );
        Matcher anonMatcher = anonClickPattern.matcher(working);
        StringBuffer anonSb = new StringBuffer();
        while (anonMatcher.find()) {
            String param = anonMatcher.group(1);
            String body = anonMatcher.group(2);
            anonMatcher.appendReplacement(anonSb, Matcher.quoteReplacement(".setOnClickListener { " + param + " ->" + body + "}"));
        }
        anonMatcher.appendTail(anonSb);
        working = anonSb.toString();

        // 3. Single-expression Java lambda in setOnClickListener(v -> { ... }) or setOnClickListener(v -> expr)
        working = working.replaceAll(
                "\\.setOnClickListener\\s*\\(\\s*([A-Za-z0-9_]+)\\s*->\\s*\\{([\\s\\S]*?)\\}\\s*\\)\\s*;?",
                ".setOnClickListener { $1 ->$2}"
        );
        working = working.replaceAll(
                "\\.setOnClickListener\\s*\\(\\s*([A-Za-z0-9_]+)\\s*->\\s*([^;\\n]+)\\)\\s*;?",
                ".setOnClickListener { $1 -> $2 }"
        );

        String[] lines = working.split("\n", -1);
        List<String> outLines = new ArrayList<>();
        List<String> companionMembers = new ArrayList<>();

        boolean overridePending = false;
        boolean inSwitchBlock = false;
        String currentClassName = null;

        for (int i = 0; i < lines.length; i++) {
            String rawLine = lines[i];
            String indent = getLeadingWhitespace(rawLine);
            String trimmed = rawLine.trim();

            if (trimmed.isEmpty()) {
                outLines.add("");
                continue;
            }

            // Preserve single-line and multi-line comments
            if (trimmed.startsWith("//") || trimmed.startsWith("/*") || trimmed.startsWith("*") || trimmed.startsWith("*/")) {
                outLines.add(rawLine);
                continue;
            }

            // Separate inline trailing comment if any
            String inlineComment = "";
            int commentIdx = findInlineCommentIndex(trimmed);
            if (commentIdx >= 0) {
                inlineComment = " " + trimmed.substring(commentIdx);
                trimmed = trimmed.substring(0, commentIdx).trim();
            }

            // Handle @Override annotation
            if (trimmed.equals("@Override")) {
                overridePending = true;
                continue;
            }
            if (trimmed.startsWith("@Override ")) {
                overridePending = true;
                trimmed = trimmed.substring("@Override ".length()).trim();
            }

            // Other annotations (@SuppressLint, @Nullable, etc.)
            if (trimmed.startsWith("@") && !trimmed.contains("(") && !trimmed.contains(" ")) {
                outLines.add(indent + trimmed + inlineComment);
                continue;
            }

            // Package & Import declarations
            if (trimmed.startsWith("package ")) {
                outLines.add(indent + stripTrailingSemicolon(trimmed) + inlineComment);
                continue;
            }
            if (trimmed.startsWith("import ")) {
                String imp = stripTrailingSemicolon(trimmed).replace("import static ", "import ");
                outLines.add(indent + imp + inlineComment);
                continue;
            }

            // Warn on synchronized or native constructs
            if (trimmed.startsWith("synchronized") && trimmed.contains("(")) {
                warnings.add("Line " + (i + 1) + ": 'synchronized(lock)' converted to Kotlin synchronized(lock) inline function.");
            }
            if (trimmed.contains(" throws ")) {
                warnings.add("Line " + (i + 1) + ": Java checked 'throws' clause stripped (Kotlin does not use checked exceptions).");
                trimmed = trimmed.replaceAll("\\s+throws\\s+[A-Za-z0-9_.,\\s]+(?=\\{)", " ");
            }

            // Class / Interface / Enum declaration
            Matcher classMatcher = Pattern.compile(
                    "^(?:(public|private|protected|internal)\\s+)?(?:(abstract|final|static)\\s+)*(class|interface|enum\\s+class|enum)\\s+([A-Za-z0-9_<>]+)(?:\\s+extends\\s+([A-Za-z0-9_<>.,\\s]+?))?(?:\\s+implements\\s+([A-Za-z0-9_<>.,\\s]+?))?\\s*(\\{)?$"
            ).matcher(trimmed);

            if (classMatcher.find()) {
                String visibility = classMatcher.group(1);
                String modifier = classMatcher.group(2);
                String kind = classMatcher.group(3);
                String name = classMatcher.group(4);
                String ext = classMatcher.group(5);
                String impl = classMatcher.group(6);
                String openBrace = classMatcher.group(7) != null ? " {" : "";

                if (currentClassName == null) {
                    currentClassName = name.replaceAll("<.*>", "");
                }

                StringBuilder cls = new StringBuilder(indent);
                if (visibility != null && !visibility.equals("public")) {
                    cls.append(visibility).append(" ");
                }
                if ("abstract".equals(modifier)) {
                    cls.append("abstract ");
                }
                if ("enum".equals(kind)) {
                    cls.append("enum class ");
                } else {
                    cls.append(kind).append(" ");
                }
                cls.append(name);

                List<String> supertypes = new ArrayList<>();
                if (ext != null && !ext.trim().isEmpty()) {
                    String extClean = ext.trim();
                    if ("interface".equals(kind)) {
                        supertypes.add(extClean);
                    } else {
                        supertypes.add(extClean + "()");
                    }
                }
                if (impl != null && !impl.trim().isEmpty()) {
                    for (String iface : impl.split(",")) {
                        if (!iface.trim().isEmpty()) {
                            supertypes.add(iface.trim());
                        }
                    }
                }
                if (!supertypes.isEmpty()) {
                    cls.append(" : ").append(joinList(supertypes, ", "));
                }
                cls.append(openBrace).append(inlineComment);
                outLines.add(cls.toString());
                continue;
            }

            // Static final constant -> companion object const val / val
            Matcher constMatcher = Pattern.compile(
                    "^(?:(public|private|protected)\\s+)?static\\s+final\\s+([A-Za-z0-9_<>\\[\\].?]+)\\s+([A-Za-z0-9_]+)\\s*=\\s*(.+?);?$"
            ).matcher(trimmed);
            if (constMatcher.find()) {
                String vis = constMatcher.group(1);
                String jType = constMatcher.group(2);
                String name = constMatcher.group(3);
                String expr = convertJavaExpressionToKotlin(constMatcher.group(4).trim(), currentClassName, warnings, i + 1);
                String kType = mapJavaTypeToKotlin(jType);
                boolean isPrimitiveOrString = kType.equals("String") || kType.equals("Int") || kType.equals("Long")
                        || kType.equals("Boolean") || kType.equals("Float") || kType.equals("Double");
                String visPrefix = (vis != null && !vis.equals("public")) ? vis + " " : "";
                String constPrefix = isPrimitiveOrString && (expr.startsWith("\"") || expr.startsWith("__STR_") || expr.matches("[-0-9.fFL]+|true|false"))
                        ? "const val " : "val ";
                companionMembers.add("        " + visPrefix + constPrefix + name + ": " + kType + " = " + expr + inlineComment);
                continue;
            }

            // Constructor declaration
            if (currentClassName != null) {
                Matcher ctorMatcher = Pattern.compile(
                        "^(?:(public|private|protected)\\s+)?" + Pattern.quote(currentClassName) + "\\s*\\(([^)]*)\\)\\s*(\\{)?$"
                ).matcher(trimmed);
                if (ctorMatcher.find()) {
                    String vis = ctorMatcher.group(1);
                    String params = convertJavaParamsToKotlin(ctorMatcher.group(2).trim());
                    String brace = ctorMatcher.group(3) != null ? " {" : "";
                    String visPrefix = (vis != null && !vis.equals("public")) ? vis + " " : "";
                    outLines.add(indent + visPrefix + "constructor(" + params + ")" + brace + inlineComment);
                    continue;
                }
            }

            // Method declaration
            Matcher methodMatcher = Pattern.compile(
                    "^(?:(@Override)\\s+)?(?:(public|private|protected)\\s+)?(?:(static|final|abstract|synchronized)\\s+)*([A-Za-z0-9_<>\\[\\].?]+)\\s+([A-Za-z0-9_]+)\\s*\\(([^)]*)\\)\\s*(\\{|;)?$"
            ).matcher(trimmed);
            if (methodMatcher.find()) {
                String inlineOverride = methodMatcher.group(1);
                String vis = methodMatcher.group(2);
                String mod = methodMatcher.group(3);
                String returnType = methodMatcher.group(4);
                String methodName = methodMatcher.group(5);
                String paramsRaw = methodMatcher.group(6);
                String ending = methodMatcher.group(7);

                if (!returnType.equals("new") && !returnType.equals("return") && !returnType.equals("else")
                        && !methodName.equals("if") && !methodName.equals("for") && !methodName.equals("while")
                        && !methodName.equals("switch") && !methodName.equals("catch")) {

                    boolean isOverride = overridePending || inlineOverride != null
                            || methodName.equals("onCreate") || methodName.equals("onResume")
                            || methodName.equals("onPause") || methodName.equals("onDestroy")
                            || methodName.equals("onStart") || methodName.equals("onStop")
                            || methodName.equals("onBackPressed");
                    overridePending = false;

                    StringBuilder fn = new StringBuilder(indent);
                    if ("static".equals(mod)) {
                        fn.append("@JvmStatic ");
                    }
                    if (vis != null && !vis.equals("public")) {
                        // In Android lifecycle methods like protected void onCreate, override fun onCreate is standard
                        if (!(isOverride && vis.equals("protected"))) {
                            fn.append(vis).append(" ");
                        }
                    }
                    if ("abstract".equals(mod)) {
                        fn.append("abstract ");
                    }
                    if (isOverride) {
                        fn.append("override ");
                    }
                    fn.append("fun ").append(methodName).append("(");
                    fn.append(convertJavaParamsToKotlin(paramsRaw.trim(), methodName));
                    fn.append(")");

                    String kRet = mapJavaTypeToKotlin(returnType);
                    if (!kRet.equals("Unit")) {
                        fn.append(": ").append(kRet);
                    }
                    if ("{".equals(ending)) {
                        fn.append(" {");
                    }
                    fn.append(inlineComment);
                    outLines.add(fn.toString());
                    continue;
                }
            }
            overridePending = false;

            // Control flow: for (int i = 0; i < n; i++)
            Matcher forIndexMatcher = Pattern.compile(
                    "^for\\s*\\(\\s*(?:int|long|var)\\s+([A-Za-z0-9_]+)\\s*=\\s*([^;]+);\\s*\\1\\s*(<|<=|>|>=)\\s*([^;]+);\\s*\\1(\\+\\+|--|\\+=\\s*1|-=\\s*1)\\s*\\)\\s*(\\{)?$"
            ).matcher(trimmed);
            if (forIndexMatcher.find()) {
                String varName = forIndexMatcher.group(1);
                String startVal = convertJavaExpressionToKotlin(forIndexMatcher.group(2).trim(), currentClassName, warnings, i + 1);
                String op = forIndexMatcher.group(3);
                String endVal = convertJavaExpressionToKotlin(forIndexMatcher.group(4).trim(), currentClassName, warnings, i + 1);
                String brace = forIndexMatcher.group(6) != null ? " {" : "";
                String rangeExpr;
                if ("<".equals(op)) {
                    rangeExpr = startVal + " until " + endVal;
                } else if ("<=".equals(op)) {
                    rangeExpr = startVal + ".." + endVal;
                } else if (">=".equals(op)) {
                    rangeExpr = startVal + " downTo " + endVal;
                } else {
                    rangeExpr = startVal + " downTo (" + endVal + " + 1)";
                }
                outLines.add(indent + "for (" + varName + " in " + rangeExpr + ")" + brace + inlineComment);
                continue;
            }

            // Enhanced for-each loop: for (Type item : collection)
            Matcher forEachMatcher = Pattern.compile(
                    "^for\\s*\\(\\s*(?:final\\s+)?([A-Za-z0-9_<>\\[\\].?]+)\\s+([A-Za-z0-9_]+)\\s*:\\s*(.+?)\\)\\s*(\\{)?$"
            ).matcher(trimmed);
            if (forEachMatcher.find()) {
                String varName = forEachMatcher.group(2);
                String coll = convertJavaExpressionToKotlin(forEachMatcher.group(3).trim(), currentClassName, warnings, i + 1);
                String brace = forEachMatcher.group(4) != null ? " {" : "";
                outLines.add(indent + "for (" + varName + " in " + coll + ")" + brace + inlineComment);
                continue;
            }

            // Switch -> when
            Matcher switchMatcher = Pattern.compile("^switch\\s*\\((.+?)\\)\\s*(\\{)?$").matcher(trimmed);
            if (switchMatcher.find()) {
                inSwitchBlock = true;
                String expr = convertJavaExpressionToKotlin(switchMatcher.group(1).trim(), currentClassName, warnings, i + 1);
                outLines.add(indent + "when (" + expr + ") {" + inlineComment);
                continue;
            }

            if (inSwitchBlock) {
                if (trimmed.equals("break;")) {
                    continue;
                }
                Matcher caseMatcher = Pattern.compile("^case\\s+(.+?):\\s*(.*)$").matcher(trimmed);
                if (caseMatcher.find()) {
                    String caseVal = convertJavaExpressionToKotlin(caseMatcher.group(1).trim(), currentClassName, warnings, i + 1);
                    String rest = caseMatcher.group(2).trim();
                    if (rest.endsWith("break;")) {
                        rest = rest.substring(0, rest.length() - "break;".length()).trim();
                    }
                    rest = stripTrailingSemicolon(rest);
                    if (rest.isEmpty()) {
                        outLines.add(indent + caseVal + " ->" + inlineComment);
                    } else {
                        outLines.add(indent + caseVal + " -> " + convertJavaExpressionToKotlin(rest, currentClassName, warnings, i + 1) + inlineComment);
                    }
                    continue;
                }
                Matcher defaultMatcher = Pattern.compile("^default:\\s*(.*)$").matcher(trimmed);
                if (defaultMatcher.find()) {
                    String rest = stripTrailingSemicolon(defaultMatcher.group(1).trim());
                    if (rest.isEmpty()) {
                        outLines.add(indent + "else ->" + inlineComment);
                    } else {
                        outLines.add(indent + "else -> " + convertJavaExpressionToKotlin(rest, currentClassName, warnings, i + 1) + inlineComment);
                    }
                    continue;
                }
            }

            // Catch block: } catch (Exception e) {
            Matcher catchMatcher = Pattern.compile("^(\\}?\\s*)catch\\s*\\(\\s*([A-Za-z0-9_|.\\s]+)\\s+([A-Za-z0-9_]+)\\s*\\)\\s*(\\{)?$").matcher(trimmed);
            if (catchMatcher.find()) {
                String prefix = catchMatcher.group(1);
                String excType = catchMatcher.group(2).trim();
                String excVar = catchMatcher.group(3).trim();
                String brace = catchMatcher.group(4) != null ? " {" : "";
                if (excType.contains("|")) {
                    warnings.add("Line " + (i + 1) + ": Multi-catch (" + excType + ") simplified to Exception in Kotlin.");
                    excType = "Exception";
                }
                outLines.add(indent + prefix + "catch (" + excVar + ": " + excType + ")" + brace + inlineComment);
                continue;
            }

            // Field / Local Variable declaration WITH initialization:
            // [private/public/protected] [final] Type name = expr;
            Matcher varInitMatcher = Pattern.compile(
                    "^(?:(public|private|protected)\\s+)?(?:(static)\\s+)?(?:(final)\\s+)?([A-Za-z0-9_<>\\[\\].?]+)\\s+([A-Za-z0-9_]+)\\s*=\\s*(.+?);$"
            ).matcher(trimmed);
            if (varInitMatcher.find()) {
                String vis = varInitMatcher.group(1);
                String isStatic = varInitMatcher.group(2);
                String isFinal = varInitMatcher.group(3);
                String jType = varInitMatcher.group(4);
                String varName = varInitMatcher.group(5);
                String rawExpr = varInitMatcher.group(6).trim();

                if (!jType.equals("return") && !jType.equals("case")) {
                    String kType = mapJavaTypeToKotlin(jType);
                    String expr = convertJavaExpressionToKotlin(rawExpr, currentClassName, warnings, i + 1);
                    // Handle findViewById cast: (Button) findViewById(R.id.x) -> findViewById<Button>(R.id.x)
                    if (expr.startsWith("findViewById(")) {
                        expr = expr.replaceFirst("^findViewById\\(", "findViewById<" + kType + ">(");
                    }
                    StringBuilder decl = new StringBuilder(indent);
                    if (vis != null && !vis.equals("public")) {
                        decl.append(vis).append(" ");
                    }
                    boolean useVal = isFinal != null || isStatic != null;
                    decl.append(useVal ? "val " : "var ").append(varName);
                    if ("null".equals(expr)) {
                        decl.append(": ").append(kType).append("? = null");
                    } else {
                        decl.append(": ").append(kType).append(" = ").append(expr);
                    }
                    decl.append(inlineComment);
                    if (isStatic != null) {
                        companionMembers.add("        " + decl.toString().trim());
                    } else {
                        outLines.add(decl.toString());
                    }
                    continue;
                }
            }

            // Uninitialized Field / Variable declaration:
            // private TextView tvTitle;
            Matcher varUninitMatcher = Pattern.compile(
                    "^(?:(public|private|protected)\\s+)?(?:(static)\\s+)?([A-Za-z0-9_<>\\[\\].]+)\\s+([A-Za-z0-9_]+)\\s*;$"
            ).matcher(trimmed);
            if (varUninitMatcher.find()) {
                String vis = varUninitMatcher.group(1);
                String jType = varUninitMatcher.group(3);
                String varName = varUninitMatcher.group(4);
                if (!jType.equals("return") && !jType.equals("break") && !jType.equals("continue") && !jType.equals("throw")) {
                    String kType = mapJavaTypeToKotlin(jType);
                    String visPrefix = (vis != null && !vis.equals("public")) ? vis + " " : "";
                    if (isPrimitiveJavaType(jType)) {
                        outLines.add(indent + visPrefix + "var " + varName + ": " + kType + " = " + defaultPrimitiveValue(jType) + inlineComment);
                    } else {
                        outLines.add(indent + visPrefix + "private var ".replace("private ", visPrefix.isEmpty() ? "" : visPrefix)
                                + varName + ": " + kType + "? = null" + inlineComment);
                    }
                    continue;
                }
            }

            // Standard statement or control flow line (if / else / while / return / method call / assignment)
            String statement = stripTrailingSemicolon(trimmed);
            statement = convertJavaExpressionToKotlin(statement, currentClassName, warnings, i + 1);
            outLines.add(indent + statement + inlineComment);
        }

        // Insert companion object before final closing brace if static members were collected
        if (!companionMembers.isEmpty()) {
            int lastBraceIdx = -1;
            for (int i = outLines.size() - 1; i >= 0; i--) {
                if (outLines.get(i).trim().equals("}")) {
                    lastBraceIdx = i;
                    break;
                }
            }
            List<String> companionBlock = new ArrayList<>();
            companionBlock.add("");
            companionBlock.add("    companion object {");
            companionBlock.addAll(companionMembers);
            companionBlock.add("    }");
            if (lastBraceIdx >= 0) {
                outLines.addAll(lastBraceIdx, companionBlock);
            } else {
                outLines.addAll(companionBlock);
            }
        }

        String joined = joinList(outLines, "\n");
        return unmaskStringLiterals(joined, stringLiterals);
    }

    private static String convertJavaParamsToKotlin(String paramsRaw) {
        return convertJavaParamsToKotlin(paramsRaw, "");
    }

    private static String convertJavaParamsToKotlin(String paramsRaw, String methodName) {
        if (paramsRaw == null || paramsRaw.isEmpty()) return "";
        String[] parts = splitTopLevelCommas(paramsRaw);
        List<String> converted = new ArrayList<>();
        for (String part : parts) {
            String p = part.trim();
            if (p.isEmpty()) continue;
            boolean nullable = p.contains("@Nullable") || (methodName.equals("onCreate") && p.contains("Bundle"));
            p = p.replaceAll("@[A-Za-z0-9_]+\\s*", "").replace("final ", "").trim();
            boolean isVarargs = p.contains("...");
            p = p.replace("...", "");

            int lastSpace = p.lastIndexOf(' ');
            if (lastSpace > 0) {
                String jType = p.substring(0, lastSpace).trim();
                String name = p.substring(lastSpace + 1).trim();
                String kType = mapJavaTypeToKotlin(jType) + (nullable ? "?" : "");
                converted.add((isVarargs ? "vararg " : "") + name + ": " + kType);
            } else {
                converted.add(p);
            }
        }
        return joinList(converted, ", ");
    }

    private static String convertJavaExpressionToKotlin(String expr, String currentClassName, List<String> warnings, int lineNumber) {
        if (expr == null || expr.isEmpty()) return "";
        String res = expr;

        // System.out.println / print
        res = res.replace("System.out.println(", "println(");
        res = res.replace("System.out.print(", "print(");

        // ClassName.this -> this@ClassName
        res = res.replaceAll("([A-Za-z0-9_]+)\\.this\\b", "this@$1");

        // Target.class -> Target::class.java
        res = res.replaceAll("([A-Za-z0-9_]+)\\.class\\b", "$1::class.java");

        // (Type) findViewById(R.id.xyz) -> findViewById<Type>(R.id.xyz)
        res = res.replaceAll("\\(\\s*([A-Za-z0-9_<>]+)\\s*\\)\\s*findViewById\\s*\\(", "findViewById<$1>(");

        // new ArrayList<>() / new HashMap<>() / new Type(...) -> ArrayList() / Type(...)
        res = res.replaceAll("\\bnew\\s+ArrayList\\s*<[^>]*>\\s*\\(", "ArrayList(");
        res = res.replaceAll("\\bnew\\s+HashMap\\s*<[^>]*>\\s*\\(", "HashMap(");
        res = res.replaceAll("\\bnew\\s+([A-Za-z0-9_<>\\.]+)\\s*\\(", "$1(");

        // instanceof -> is
        res = res.replaceAll("\\b([A-Za-z0-9_.()]+)\\s+instanceof\\s+([A-Za-z0-9_<>\\.]+)", "$1 is $2");

        // !a.equals(b) -> a != b and a.equals(b) -> a == b
        res = res.replaceAll("!([A-Za-z0-9_.()]+)\\.equals\\(([^)]+)\\)", "$1 != $2");
        res = res.replaceAll("([A-Za-z0-9_.()]+)\\.equals\\(([^)]+)\\)", "$1 == $2");

        // Common Android getter/setter idioms
        res = res.replace(".getText().toString()", ".text.toString()");
        res = res.replace(".getResources()", ".resources");
        res = res.replace(".getApplicationContext()", ".applicationContext");
        res = res.replace(".getContext()", ".context");
        res = res.replace(".length()", ".length");
        res = res.replace(".size()", ".size");
        res = res.replaceAll("([A-Za-z0-9_]+)\\.setText\\(([^)]+)\\)", "$1.setText($2)");
        res = res.replaceAll("([A-Za-z0-9_]+)\\.setVisibility\\(([^)]+)\\)", "$1.visibility = $2");
        res = res.replaceAll("([A-Za-z0-9_]+)\\.setEnabled\\(([^)]+)\\)", "$1.isEnabled = $2");

        // Ternary operator: cond ? a : b -> if (cond) a else b
        Matcher ternaryMatcher = Pattern.compile("^(.+?\\s*=\\s*)?([^?]+)\\?\\s*([^:]+):\\s*(.+)$").matcher(res);
        if (ternaryMatcher.find() && !res.contains("?:")) {
            String prefix = ternaryMatcher.group(1) != null ? ternaryMatcher.group(1) : "";
            String cond = ternaryMatcher.group(2).trim();
            String trueBranch = ternaryMatcher.group(3).trim();
            String falseBranch = ternaryMatcher.group(4).trim();
            if (cond.startsWith("(") && cond.endsWith(")")) {
                cond = cond.substring(1, cond.length() - 1).trim();
            }
            res = prefix + "if (" + cond + ") " + trueBranch + " else " + falseBranch;
        }

        // Bitwise operators
        res = res.replaceAll("(?<!\\|)\\s+\\|\\s+(?!\\|)", " or ");
        res = res.replaceAll("(?<!&)\\s+&\\s+(?!&)", " and ");
        res = res.replaceAll("\\s+<<\\s+", " shl ");
        res = res.replaceAll("\\s+>>\\s+", " shr ");

        return res;
    }

    // =========================================================================================
    // KOTLIN -> JAVA CONVERSION ENGINE
    // =========================================================================================

    private static String convertKotlinToJavaInternal(String kotlinCode, List<String> warnings) {
        Map<String, String> stringLiterals = new LinkedHashMap<>();
        String working = convertKotlinStringTemplatesAndMask(kotlinCode, stringLiterals);

        // Convert multi-line setOnClickListener { v -> ... } or setOnClickListener { ... }
        Pattern ktClickWithParam = Pattern.compile(
                "\\.setOnClickListener\\s*\\{\\s*([A-Za-z0-9_]+)\\s*->([\\s\\S]*?)\\}"
        );
        Matcher m1 = ktClickWithParam.matcher(working);
        StringBuffer sb1 = new StringBuffer();
        while (m1.find()) {
            String param = m1.group(1);
            String body = ensureJavaSemicolonsInBlock(m1.group(2));
            m1.appendReplacement(sb1, Matcher.quoteReplacement(".setOnClickListener(" + param + " -> {" + body + "});"));
        }
        m1.appendTail(sb1);
        working = sb1.toString();

        Pattern ktClickImplicit = Pattern.compile(
                "\\.setOnClickListener\\s*\\{([^\\n{}]+)\\}"
        );
        Matcher m2 = ktClickImplicit.matcher(working);
        StringBuffer sb2 = new StringBuffer();
        while (m2.find()) {
            String body = m2.group(1).trim().replace("it.", "v.");
            if (!body.endsWith(";")) body += ";";
            m2.appendReplacement(sb2, Matcher.quoteReplacement(".setOnClickListener(v -> { " + body + " });"));
        }
        m2.appendTail(sb2);
        working = sb2.toString();

        String[] lines = working.split("\n", -1);
        List<String> outLines = new ArrayList<>();
        boolean inCompanionObject = false;
        int companionBraceDepth = 0;
        boolean inWhenBlock = false;
        int whenBraceDepth = 0;

        for (int i = 0; i < lines.length; i++) {
            String rawLine = lines[i];
            String indent = getLeadingWhitespace(rawLine);
            String trimmed = rawLine.trim();

            if (trimmed.isEmpty()) {
                outLines.add("");
                continue;
            }

            if (trimmed.startsWith("//") || trimmed.startsWith("/*") || trimmed.startsWith("*") || trimmed.startsWith("*/")) {
                outLines.add(rawLine);
                continue;
            }

            String inlineComment = "";
            int commentIdx = findInlineCommentIndex(trimmed);
            if (commentIdx >= 0) {
                inlineComment = " " + trimmed.substring(commentIdx);
                trimmed = trimmed.substring(0, commentIdx).trim();
            }

            // Track companion object block so its inner declarations become public static in Java
            if (trimmed.startsWith("companion object")) {
                inCompanionObject = true;
                companionBraceDepth = 1;
                outLines.add(indent + "// Companion Object Static Members");
                continue;
            }
            if (inCompanionObject) {
                for (int c = 0; c < trimmed.length(); c++) {
                    if (trimmed.charAt(c) == '{') companionBraceDepth++;
                    else if (trimmed.charAt(c) == '}') companionBraceDepth--;
                }
                if (companionBraceDepth <= 0 && trimmed.equals("}")) {
                    inCompanionObject = false;
                    continue;
                }
            }

            // Package and Import
            if (trimmed.startsWith("package ") || trimmed.startsWith("import ")) {
                outLines.add(indent + ensureTrailingSemicolon(trimmed) + inlineComment);
                continue;
            }

            // Warn on coroutines / suspend functions
            if (trimmed.contains("suspend fun ") || trimmed.contains("lifecycleScope.launch") || trimmed.contains("CoroutineScope")) {
                warnings.add("Line " + (i + 1) + ": Kotlin Coroutine/suspend construct detected; converted to standard Java signature (requires Executor/Callback in pure Java).");
                trimmed = trimmed.replace("suspend fun ", "fun ");
            }

            // Class / Interface / Object declaration
            Matcher ktClassMatcher = Pattern.compile(
                    "^(?:(public|private|protected|internal)\\s+)?(?:(open|abstract|final|data|sealed)\\s+)*(class|interface|object|enum\\s+class)\\s+([A-Za-z0-9_<>]+)(?:\\s*\\(([^)]*)\\))?(?:\\s*:\\s*([^{]+))?\\s*(\\{)?$"
            ).matcher(trimmed);
            if (ktClassMatcher.find()) {
                String vis = ktClassMatcher.group(1);
                String mod = ktClassMatcher.group(2);
                String kind = ktClassMatcher.group(3);
                String name = ktClassMatcher.group(4);
                String primaryCtorParams = ktClassMatcher.group(5);
                String superSection = ktClassMatcher.group(6);
                String brace = ktClassMatcher.group(7) != null ? " {" : "";

                String jVis = (vis == null || vis.equals("internal")) ? "public" : vis;
                StringBuilder cls = new StringBuilder(indent).append(jVis).append(" ");
                if ("abstract".equals(mod)) {
                    cls.append("abstract ");
                }
                if ("enum class".equals(kind)) {
                    cls.append("enum ");
                } else if ("interface".equals(kind)) {
                    cls.append("interface ");
                } else {
                    cls.append("class ");
                }
                cls.append(name);

                if (superSection != null && !superSection.trim().isEmpty()) {
                    String[] supers = splitTopLevelCommas(superSection);
                    String extClass = null;
                    List<String> implInterfaces = new ArrayList<>();
                    for (String s : supers) {
                        String st = s.trim();
                        if (st.endsWith(")")) {
                            int parenIdx = st.indexOf('(');
                            extClass = parenIdx > 0 ? st.substring(0, parenIdx).trim() : st;
                        } else {
                            implInterfaces.add(st);
                        }
                    }
                    if (extClass != null) {
                        cls.append(" extends ").append(extClass);
                    }
                    if (!implInterfaces.isEmpty()) {
                        cls.append(" implements ").append(joinList(implInterfaces, ", "));
                    }
                }
                cls.append(brace).append(inlineComment);
                outLines.add(cls.toString());

                // Expand primary constructor properties if present (e.g. data class User(val name: String, var age: Int))
                if (primaryCtorParams != null && !primaryCtorParams.trim().isEmpty()) {
                    String[] ctorParts = splitTopLevelCommas(primaryCtorParams);
                    List<String> javaParams = new ArrayList<>();
                    List<String> assignments = new ArrayList<>();
                    for (String cp : ctorParts) {
                        String clean = cp.trim();
                        Matcher propM = Pattern.compile("^(?:(public|private|protected)\\s+)?(val|var)\\s+([A-Za-z0-9_]+)\\s*:\\s*([A-Za-z0-9_<>?\\.]+)").matcher(clean);
                        if (propM.find()) {
                            String isVal = propM.group(2).equals("val") ? "final " : "";
                            String pName = propM.group(3);
                            String jType = mapKotlinTypeToJava(propM.group(4));
                            outLines.add(indent + "    public " + isVal + jType + " " + pName + ";");
                            javaParams.add(jType + " " + pName);
                            assignments.add(indent + "        this." + pName + " = " + pName + ";");
                        }
                    }
                    if (!javaParams.isEmpty()) {
                        outLines.add("");
                        outLines.add(indent + "    public " + name + "(" + joinList(javaParams, ", ") + ") {");
                        outLines.addAll(assignments);
                        outLines.add(indent + "    }");
                    }
                }
                continue;
            }

            // Function declaration: [override] [private/public/protected] fun name(params)[: RetType] [{|= ...]
            Matcher funMatcher = Pattern.compile(
                    "^(?:(public|private|protected|internal)\\s+)?(?:(override|open|final)\\s+)*(?:(public|private|protected|internal)\\s+)?fun\\s+([A-Za-z0-9_<>]+)\\s*\\(([^)]*)\\)(?:\\s*:\\s*([A-Za-z0-9_<>?\\.]+))?\\s*(\\{|=\\s*.+)?$"
            ).matcher(trimmed);
            if (funMatcher.find()) {
                String vis1 = funMatcher.group(1);
                String mod = funMatcher.group(2);
                String vis2 = funMatcher.group(3);
                String fnName = funMatcher.group(4);
                String paramsRaw = funMatcher.group(5);
                String retTypeRaw = funMatcher.group(6);
                String tail = funMatcher.group(7);

                boolean isOverride = "override".equals(mod);
                String vis = vis1 != null ? vis1 : (vis2 != null ? vis2 : "public");
                if ("internal".equals(vis)) vis = "public";
                if (isOverride && (fnName.equals("onCreate") || fnName.equals("onStart") || fnName.equals("onResume")
                        || fnName.equals("onPause") || fnName.equals("onStop") || fnName.equals("onDestroy"))) {
                    vis = "protected";
                }

                if (isOverride) {
                    outLines.add(indent + "@Override");
                }

                String jRet = retTypeRaw != null ? mapKotlinTypeToJava(retTypeRaw) : "void";
                String staticMod = (inCompanionObject || fnName.equals("main")) ? "static " : "";
                String jParams = convertKotlinParamsToJava(paramsRaw, fnName);

                if (tail != null && tail.trim().startsWith("=")) {
                    String exprBody = tail.trim().substring(1).trim();
                    exprBody = convertKotlinExpressionToJava(exprBody, warnings, i + 1);
                    if (jRet.equals("void")) jRet = "Object";
                    outLines.add(indent + vis + " " + staticMod + jRet + " " + fnName + "(" + jParams + ") {" + inlineComment);
                    outLines.add(indent + "    return " + ensureTrailingSemicolon(exprBody));
                    outLines.add(indent + "}");
                } else {
                    String brace = (tail != null && tail.contains("{")) ? " {" : "";
                    outLines.add(indent + vis + " " + staticMod + jRet + " " + fnName + "(" + jParams + ")" + brace + inlineComment);
                }
                continue;
            }

            // Property / Variable declaration:
            // [private/public/protected] [lateinit] [const] (val|var) name[: Type] [= expr]
            Matcher propMatcher = Pattern.compile(
                    "^(?:(public|private|protected|internal)\\s+)?(?:(lateinit|const)\\s+)*(val|var)\\s+([A-Za-z0-9_]+)(?:\\s*:\\s*([A-Za-z0-9_<>?\\.\\[\\]]+))?(?:\\s*=\\s*(.+))?$"
            ).matcher(trimmed);
            if (propMatcher.find()) {
                String vis = propMatcher.group(1);
                String mod = propMatcher.group(2);
                String valOrVar = propMatcher.group(3);
                String varName = propMatcher.group(4);
                String ktType = propMatcher.group(5);
                String initExpr = propMatcher.group(6);

                String jType = ktType != null ? mapKotlinTypeToJava(ktType) : inferJavaTypeFromExpr(initExpr);
                StringBuilder decl = new StringBuilder(indent);
                if (vis != null && !vis.equals("internal")) {
                    decl.append(vis).append(" ");
                } else if (inCompanionObject || "const".equals(mod)) {
                    decl.append("public ");
                }
                if (inCompanionObject || "const".equals(mod)) {
                    decl.append("static ");
                }
                if ("val".equals(valOrVar)) {
                    decl.append("final ");
                }
                decl.append(jType).append(" ").append(varName);
                if (initExpr != null && !initExpr.trim().isEmpty()) {
                    String convertedInit = convertKotlinExpressionToJava(initExpr.trim(), warnings, i + 1);
                    decl.append(" = ").append(convertedInit);
                }
                decl.append(";").append(inlineComment);
                outLines.add(decl.toString());
                continue;
            }

            // Kotlin 'for (i in 0 until n)' or 'for (i in 0..n)' or 'for (item in list)'
            Matcher ktForRangeMatcher = Pattern.compile(
                    "^for\\s*\\(\\s*([A-Za-z0-9_]+)\\s+in\\s+(.+?)\\s+(until|\\.\\.|downTo)\\s+(.+?)\\)\\s*(\\{)?$"
            ).matcher(trimmed);
            if (ktForRangeMatcher.find()) {
                String v = ktForRangeMatcher.group(1);
                String start = convertKotlinExpressionToJava(ktForRangeMatcher.group(2).trim(), warnings, i + 1);
                String op = ktForRangeMatcher.group(3);
                String end = convertKotlinExpressionToJava(ktForRangeMatcher.group(4).trim(), warnings, i + 1);
                String brace = ktForRangeMatcher.group(5) != null ? " {" : "";
                if ("until".equals(op)) {
                    outLines.add(indent + "for (int " + v + " = " + start + "; " + v + " < " + end + "; " + v + "++)" + brace + inlineComment);
                } else if ("..".equals(op)) {
                    outLines.add(indent + "for (int " + v + " = " + start + "; " + v + " <= " + end + "; " + v + "++)" + brace + inlineComment);
                } else {
                    outLines.add(indent + "for (int " + v + " = " + start + "; " + v + " >= " + end + "; " + v + "--)" + brace + inlineComment);
                }
                continue;
            }

            Matcher ktForEachMatcher = Pattern.compile(
                    "^for\\s*\\(\\s*([A-Za-z0-9_]+)(?:\\s*:\\s*([A-Za-z0-9_<>?\\.]+))?\\s+in\\s+(.+?)\\)\\s*(\\{)?$"
            ).matcher(trimmed);
            if (ktForEachMatcher.find()) {
                String v = ktForEachMatcher.group(1);
                String t = ktForEachMatcher.group(2) != null ? mapKotlinTypeToJava(ktForEachMatcher.group(2)) : "Object";
                String coll = convertKotlinExpressionToJava(ktForEachMatcher.group(3).trim(), warnings, i + 1);
                String brace = ktForEachMatcher.group(4) != null ? " {" : "";
                outLines.add(indent + "for (" + t + " " + v + " : " + coll + ")" + brace + inlineComment);
                continue;
            }

            // Kotlin 'when (expr) {' -> Java 'switch (expr) {'
            Matcher whenMatcher = Pattern.compile("^when\\s*\\((.+?)\\)\\s*\\{$").matcher(trimmed);
            if (whenMatcher.find()) {
                inWhenBlock = true;
                whenBraceDepth = 1;
                String expr = convertKotlinExpressionToJava(whenMatcher.group(1).trim(), warnings, i + 1);
                outLines.add(indent + "switch (" + expr + ") {" + inlineComment);
                continue;
            }
            if (inWhenBlock) {
                for (int c = 0; c < trimmed.length(); c++) {
                    if (trimmed.charAt(c) == '{') whenBraceDepth++;
                    else if (trimmed.charAt(c) == '}') whenBraceDepth--;
                }
                if (whenBraceDepth <= 0 && trimmed.equals("}")) {
                    inWhenBlock = false;
                    outLines.add(indent + "}" + inlineComment);
                    continue;
                }
                Matcher branchMatcher = Pattern.compile("^(.+?)\\s*->\\s*(.+)$").matcher(trimmed);
                if (branchMatcher.find()) {
                    String cond = branchMatcher.group(1).trim();
                    String action = branchMatcher.group(2).trim();
                    if (action.startsWith("{") && action.endsWith("}")) {
                        action = action.substring(1, action.length() - 1).trim();
                    }
                    String jAction = ensureTrailingSemicolon(convertKotlinExpressionToJava(action, warnings, i + 1));
                    if ("else".equals(cond)) {
                        outLines.add(indent + "default:");
                        outLines.add(indent + "    " + jAction);
                        if (!jAction.startsWith("return ")) outLines.add(indent + "    break;");
                    } else {
                        outLines.add(indent + "case " + cond + ":");
                        outLines.add(indent + "    " + jAction);
                        if (!jAction.startsWith("return ")) outLines.add(indent + "    break;");
                    }
                    continue;
                }
            }

            // Catch block: } catch (e: Exception) {
            Matcher ktCatchMatcher = Pattern.compile("^(\\}?\\s*)catch\\s*\\(\\s*([A-Za-z0-9_]+)\\s*:\\s*([A-Za-z0-9_\\.]+)\\s*\\)\\s*(\\{)?$").matcher(trimmed);
            if (ktCatchMatcher.find()) {
                String prefix = ktCatchMatcher.group(1);
                String excVar = ktCatchMatcher.group(2);
                String excType = ktCatchMatcher.group(3);
                String brace = ktCatchMatcher.group(4) != null ? " {" : "";
                outLines.add(indent + prefix + "catch (" + excType + " " + excVar + ")" + brace + inlineComment);
                continue;
            }

            String jLine = convertKotlinExpressionToJava(trimmed, warnings, i + 1);
            if (shouldAddSemicolonInJava(jLine)) {
                jLine = ensureTrailingSemicolon(jLine);
            }
            outLines.add(indent + jLine + inlineComment);
        }

        String joined = joinList(outLines, "\n");
        return unmaskStringLiterals(joined, stringLiterals);
    }

    private static String convertKotlinParamsToJava(String paramsRaw, String fnName) {
        if (paramsRaw == null || paramsRaw.trim().isEmpty()) return "";
        if (fnName.equals("main") && (paramsRaw.contains("Array<String>") || paramsRaw.trim().isEmpty())) {
            return "String[] args";
        }
        String[] parts = splitTopLevelCommas(paramsRaw);
        List<String> out = new ArrayList<>();
        for (String part : parts) {
            String p = part.trim();
            if (p.isEmpty()) continue;
            boolean isVararg = p.startsWith("vararg ");
            if (isVararg) p = p.substring("vararg ".length()).trim();

            int colonIdx = p.indexOf(':');
            if (colonIdx > 0) {
                String name = p.substring(0, colonIdx).trim();
                String ktType = p.substring(colonIdx + 1).trim();
                int eqIdx = ktType.indexOf('=');
                if (eqIdx > 0) {
                    ktType = ktType.substring(0, eqIdx).trim();
                }
                String jType = mapKotlinTypeToJava(ktType);
                out.add(jType + (isVararg ? "... " : " ") + name);
            } else {
                out.add(p);
            }
        }
        return joinList(out, ", ");
    }

    private static String convertKotlinExpressionToJava(String expr, List<String> warnings, int lineNumber) {
        if (expr == null || expr.isEmpty()) return "";
        String res = expr;

        // println / print
        res = res.replaceAll("\\bprintln\\s*\\(", "System.out.println(");
        res = res.replaceAll("\\bprint\\s*\\(", "System.out.print(");

        // this@ClassName -> ClassName.this
        res = res.replaceAll("this@([A-Za-z0-9_]+)", "$1.this");

        // Target::class.java -> Target.class
        res = res.replaceAll("([A-Za-z0-9_]+)::class\\.java", "$1.class");

        // findViewById<Type>(R.id.x) -> findViewById(R.id.x)
        res = res.replaceAll("findViewById\\s*<[^>]+>\\s*\\(", "findViewById(");

        // Android property idioms back to Java getters/setters
        res = res.replace(".text.toString()", ".getText().toString()");
        res = res.replaceAll("([A-Za-z0-9_]+)\\.visibility\\s*=\\s*(.+)", "$1.setVisibility($2)");
        res = res.replaceAll("([A-Za-z0-9_]+)\\.isEnabled\\s*=\\s*(.+)", "$1.setEnabled($2)");
        res = res.replaceAll("([A-Za-z0-9_]+)\\.text\\s*=\\s*(.+)", "$1.setText($2)");

        // Null-safe call ?. and non-null assertion !!
        if (res.contains("?.")) {
            warnings.add("Line " + lineNumber + ": Kotlin safe-call '?.' converted to standard dot access (verify null checks in Java).");
            res = res.replace("?.", ".");
        }
        if (res.contains("!!")) {
            res = res.replace("!!", "");
        }

        // Elvis operator: a ?: b -> (a != null ? a : b)
        Matcher elvisMatcher = Pattern.compile("([A-Za-z0-9_.()]+)\\s*\\?:\\s*(.+)").matcher(res);
        if (elvisMatcher.find()) {
            String left = elvisMatcher.group(1).trim();
            String right = elvisMatcher.group(2).trim();
            res = elvisMatcher.replaceFirst("(" + Matcher.quoteReplacement(left) + " != null ? "
                    + Matcher.quoteReplacement(left) + " : " + Matcher.quoteReplacement(right) + ")");
        }

        // Inline Kotlin if-else expression: if (cond) a else b -> (cond ? a : b)
        Matcher inlineIfMatcher = Pattern.compile("^(.+?\\s*=\\s*|return\\s+)if\\s*\\((.+?)\\)\\s+([^\\{;]+?)\\s+else\\s+([^\\{;]+)$").matcher(res);
        if (inlineIfMatcher.find()) {
            String prefix = inlineIfMatcher.group(1);
            String cond = inlineIfMatcher.group(2).trim();
            String tBranch = inlineIfMatcher.group(3).trim();
            String fBranch = inlineIfMatcher.group(4).trim();
            res = prefix + "(" + cond + " ? " + tBranch + " : " + fBranch + ")";
        }

        // Type check & cast: 'x is Type' -> 'x instanceof Type', 'x as Type' -> '(Type) x'
        res = res.replaceAll("\\b([A-Za-z0-9_.()]+)\\s+is\\s+([A-Za-z0-9_<>\\.]+)", "$1 instanceof $2");
        res = res.replaceAll("\\b([A-Za-z0-9_.()]+)\\s+as\\??\\s+([A-Za-z0-9_<>\\.]+)", "(($2) $1)");

        // Constructor invocations for common Android & Java classes (Intent, Bundle, ArrayList, HashMap, etc.)
        res = res.replaceAll("(?<!new\\s)\\b(Intent|Bundle|ArrayList|HashMap|StringBuilder|Handler|File|Date|SimpleDateFormat|LinearLayout|TextView|Button|Dialog)\\s*\\(", "new $1(");
        res = res.replaceAll("\\blistOf\\s*\\(([^)]*)\\)", "java.util.Arrays.asList($1)");
        res = res.replaceAll("\\bmutableListOf\\s*(?:<[^>]+>)?\\s*\\(\\s*\\)", "new java.util.ArrayList<>()");

        return res;
    }

    // =========================================================================================
    // TYPE MAPPING & STRING HELPERS
    // =========================================================================================

    private static String mapJavaTypeToKotlin(String javaType) {
        if (javaType == null) return "Any";
        String t = javaType.trim();
        boolean isNullable = t.contains("@Nullable");
        t = t.replaceAll("@[A-Za-z0-9_]+\\s*", "").trim();

        if (t.endsWith("[]")) {
            String base = t.substring(0, t.length() - 2).trim();
            switch (base) {
                case "int": return "IntArray";
                case "long": return "LongArray";
                case "float": return "FloatArray";
                case "double": return "DoubleArray";
                case "boolean": return "BooleanArray";
                case "byte": return "ByteArray";
                case "char": return "CharArray";
                default: return "Array<" + mapJavaTypeToKotlin(base) + ">";
            }
        }

        String mapped;
        switch (t) {
            case "void": mapped = "Unit"; break;
            case "int":
            case "Integer": mapped = "Int"; break;
            case "long":
            case "Long": mapped = "Long"; break;
            case "float":
            case "Float": mapped = "Float"; break;
            case "double":
            case "Double": mapped = "Double"; break;
            case "boolean":
            case "Boolean": mapped = "Boolean"; break;
            case "char":
            case "Character": mapped = "Char"; break;
            case "byte":
            case "Byte": mapped = "Byte"; break;
            case "short":
            case "Short": mapped = "Short"; break;
            case "Object": mapped = "Any"; break;
            default:
                mapped = t.replaceAll("\\bList<", "MutableList<")
                          .replaceAll("\\bMap<", "MutableMap<")
                          .replaceAll("\\bSet<", "MutableSet<")
                          .replaceAll("\\bInteger\\b", "Int")
                          .replaceAll("\\bBoolean\\b", "Boolean")
                          .replaceAll("\\bObject\\b", "Any");
                break;
        }
        return isNullable && !mapped.endsWith("?") ? mapped + "?" : mapped;
    }

    private static String mapKotlinTypeToJava(String kotlinType) {
        if (kotlinType == null) return "Object";
        String t = kotlinType.trim();
        boolean nullable = t.endsWith("?");
        if (nullable) {
            t = t.substring(0, t.length() - 1).trim();
        }
        switch (t) {
            case "Unit": return "void";
            case "Int": return nullable ? "Integer" : "int";
            case "Long": return nullable ? "Long" : "long";
            case "Float": return nullable ? "Float" : "float";
            case "Double": return nullable ? "Double" : "double";
            case "Boolean": return nullable ? "Boolean" : "boolean";
            case "Char": return nullable ? "Character" : "char";
            case "Byte": return nullable ? "Byte" : "byte";
            case "Short": return nullable ? "Short" : "short";
            case "Any": return "Object";
            case "IntArray": return "int[]";
            case "LongArray": return "long[]";
            case "FloatArray": return "float[]";
            case "DoubleArray": return "double[]";
            case "BooleanArray": return "boolean[]";
            case "ByteArray": return "byte[]";
            default:
                if (t.startsWith("Array<") && t.endsWith(">")) {
                    String inner = t.substring(6, t.length() - 1);
                    return mapKotlinTypeToJava(inner) + "[]";
                }
                return t.replace("MutableList<", "List<")
                        .replace("MutableMap<", "Map<")
                        .replace("MutableSet<", "Set<")
                        .replace("<Int>", "<Integer>")
                        .replace("<Int,", "<Integer,")
                        .replace(", Int>", ", Integer>");
        }
    }

    private static String inferJavaTypeFromExpr(String expr) {
        if (expr == null) return "Object";
        String e = expr.trim();
        if (e.startsWith("__STR_") || e.startsWith("\"")) return "String";
        if (e.equals("true") || e.equals("false") || e.contains("==") || e.contains("!=")) return "boolean";
        if (e.matches("-?\\d+[lL]")) return "long";
        if (e.matches("-?\\d+\\.\\d+[fF]")) return "float";
        if (e.matches("-?\\d+\\.\\d+")) return "double";
        if (e.matches("-?\\d+")) return "int";
        if (e.contains("findViewById<")) {
            Matcher m = Pattern.compile("findViewById<([^>]+)>").matcher(e);
            if (m.find()) return m.group(1);
        }
        Matcher ctorM = Pattern.compile("^([A-Z][A-Za-z0-9_<>]*)\\s*\\(").matcher(e);
        if (ctorM.find()) return ctorM.group(1);
        return "var";
    }

    private static boolean isPrimitiveJavaType(String t) {
        return "int".equals(t) || "long".equals(t) || "float".equals(t) || "double".equals(t)
                || "boolean".equals(t) || "byte".equals(t) || "short".equals(t) || "char".equals(t);
    }

    private static String defaultPrimitiveValue(String t) {
        if ("boolean".equals(t)) return "false";
        if ("long".equals(t)) return "0L";
        if ("float".equals(t)) return "0f";
        if ("double".equals(t)) return "0.0";
        if ("char".equals(t)) return "'\\u0000'";
        return "0";
    }

    private static String maskStringLiterals(String code, Map<String, String> map) {
        Matcher m = Pattern.compile("\"(?:\\\\.|[^\"\\\\])*\"").matcher(code);
        StringBuffer sb = new StringBuffer();
        int idx = 0;
        while (m.find()) {
            String key = "__STR_LITERAL_" + (idx++) + "__";
            map.put(key, m.group());
            m.appendReplacement(sb, key);
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String convertKotlinStringTemplatesAndMask(String code, Map<String, String> map) {
        Matcher m = Pattern.compile("\"(?:\\\\.|[^\"\\\\])*\"").matcher(code);
        StringBuffer sb = new StringBuffer();
        int idx = 0;
        while (m.find()) {
            String rawStr = m.group();
            if (rawStr.contains("$")) {
                // Convert "Hello $name, count=${items.size}" -> "Hello " + name + ", count=" + items.size
                String inner = rawStr.substring(1, rawStr.length() - 1);
                inner = inner.replaceAll("\\$\\{([^}]+)\\}", "\" + ($1) + \"");
                inner = inner.replaceAll("\\$([A-Za-z_][A-Za-z0-9_]*)", "\" + $1 + \"");
                String assembled = "\"" + inner + "\"";
                assembled = assembled.replace("\"\" + ", "").replace(" + \"\"", "");
                m.appendReplacement(sb, Matcher.quoteReplacement(assembled));
            } else {
                String key = "__STR_LITERAL_" + (idx++) + "__";
                map.put(key, rawStr);
                m.appendReplacement(sb, key);
            }
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String unmaskStringLiterals(String code, Map<String, String> map) {
        String res = code;
        for (Map.Entry<String, String> entry : map.entrySet()) {
            res = res.replace(entry.getKey(), entry.getValue());
        }
        return res;
    }

    private static String ensureJavaSemicolonsInBlock(String block) {
        String[] lines = block.split("\n", -1);
        List<String> out = new ArrayList<>();
        for (String line : lines) {
            String t = line.trim();
            if (shouldAddSemicolonInJava(t)) {
                out.add(getLeadingWhitespace(line) + ensureTrailingSemicolon(t));
            } else {
                out.add(line);
            }
        }
        return joinList(out, "\n");
    }

    private static boolean shouldAddSemicolonInJava(String trimmed) {
        if (trimmed.isEmpty()) return false;
        if (trimmed.endsWith(";") || trimmed.endsWith("{") || trimmed.endsWith("}") || trimmed.endsWith(":")) return false;
        if (trimmed.startsWith("//") || trimmed.startsWith("/*") || trimmed.startsWith("*") || trimmed.startsWith("@")) return false;
        if (trimmed.startsWith("if ") || trimmed.startsWith("if(") || trimmed.startsWith("else")
                || trimmed.startsWith("for ") || trimmed.startsWith("for(")
                || trimmed.startsWith("while ") || trimmed.startsWith("while(")
                || trimmed.startsWith("switch ") || trimmed.startsWith("switch(")
                || trimmed.startsWith("try") || trimmed.startsWith("catch")) return false;
        return true;
    }

    private static String stripTrailingSemicolon(String s) {
        String t = s.trim();
        if (t.endsWith(";")) {
            return t.substring(0, t.length() - 1).trim();
        }
        return t;
    }

    private static String ensureTrailingSemicolon(String s) {
        String t = s.trim();
        if (!t.endsWith(";")) {
            return t + ";";
        }
        return t;
    }

    private static String getLeadingWhitespace(String line) {
        int i = 0;
        while (i < line.length() && (line.charAt(i) == ' ' || line.charAt(i) == '\t')) {
            i++;
        }
        return line.substring(0, i);
    }

    private static int findInlineCommentIndex(String line) {
        boolean inQuotes = false;
        for (int i = 0; i < line.length() - 1; i++) {
            char c = line.charAt(i);
            if (c == '"' && (i == 0 || line.charAt(i - 1) != '\\')) {
                inQuotes = !inQuotes;
            }
            if (!inQuotes && c == '/' && line.charAt(i + 1) == '/') {
                return i;
            }
        }
        return -1;
    }

    private static String[] splitTopLevelCommas(String input) {
        List<String> list = new ArrayList<>();
        int depth = 0;
        int start = 0;
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c == '<' || c == '(') depth++;
            else if (c == '>' || c == ')') depth--;
            else if (c == ',' && depth == 0) {
                list.add(input.substring(start, i));
                start = i + 1;
            }
        }
        list.add(input.substring(start));
        return list.toArray(new String[0]);
    }

    private static String joinList(List<String> items, String sep) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(sep);
            sb.append(items.get(i));
        }
        return sb.toString();
    }

    public static String getSampleJavaCode() {
        return "package com.android.modding.tools.sample;\n\n" +
               "import android.os.Bundle;\n" +
               "import android.view.View;\n" +
               "import android.widget.Button;\n" +
               "import android.widget.TextView;\n" +
               "import android.widget.Toast;\n" +
               "import androidx.appcompat.app.AppCompatActivity;\n\n" +
               "public class MyActivity extends AppCompatActivity {\n\n" +
               "    public static final String EXTRA_USER = \"extra_user_name\";\n" +
               "    private TextView tvStatus;\n" +
               "    private int clickCount = 0;\n\n" +
               "    @Override\n" +
               "    protected void onCreate(Bundle savedInstanceState) {\n" +
               "        super.onCreate(savedInstanceState);\n" +
               "        setContentView(R.layout.activity_main);\n\n" +
               "        tvStatus = (TextView) findViewById(R.id.tv_status);\n" +
               "        Button btnAction = (Button) findViewById(R.id.btn_action);\n\n" +
               "        btnAction.setOnClickListener(v -> {\n" +
               "            clickCount++;\n" +
               "            updateGreeting(\"Morsalin Developer\", clickCount);\n" +
               "        });\n" +
               "    }\n\n" +
               "    private void updateGreeting(String userName, int count) {\n" +
               "        for (int i = 0; i < count; i++) {\n" +
               "            System.out.println(\"Processing step: \" + i);\n" +
               "        }\n" +
               "        String label = count > 3 ? \"Power User\" : \"Starter\";\n" +
               "        tvStatus.setVisibility(View.VISIBLE);\n" +
               "        Toast.makeText(MyActivity.this, userName + \" - \" + label, Toast.LENGTH_SHORT).show();\n" +
               "    }\n" +
               "}";
    }

    public static String getSampleKotlinCode() {
        return "package com.android.modding.tools.sample\n\n" +
               "import android.os.Bundle\n" +
               "import android.view.View\n" +
               "import android.widget.Button\n" +
               "import android.widget.TextView\n" +
               "import android.widget.Toast\n" +
               "import androidx.appcompat.app.AppCompatActivity\n\n" +
               "class MainActivity : AppCompatActivity() {\n\n" +
               "    private var tvStatus: TextView? = null\n" +
               "    private var clickCount: Int = 0\n\n" +
               "    override fun onCreate(savedInstanceState: Bundle?) {\n" +
               "        super.onCreate(savedInstanceState)\n" +
               "        setContentView(R.layout.activity_main)\n\n" +
               "        tvStatus = findViewById<TextView>(R.id.tv_status)\n" +
               "        val btnAction: Button = findViewById<Button>(R.id.btn_action)\n\n" +
               "        btnAction.setOnClickListener { v ->\n" +
               "            clickCount++\n" +
               "            updateGreeting(\"Morsalin Developer\", clickCount)\n" +
               "        }\n" +
               "    }\n\n" +
               "    private fun updateGreeting(userName: String, count: Int) {\n" +
               "        for (i in 0 until count) {\n" +
               "            println(\"Processing step: $i\")\n" +
               "        }\n" +
               "        val label: String = if (count > 3) \"Power User\" else \"Starter\"\n" +
               "        tvStatus?.visibility = View.VISIBLE\n" +
               "        Toast.makeText(this@MainActivity, \"$userName - $label\", Toast.LENGTH_SHORT).show()\n" +
               "    }\n\n" +
               "    companion object {\n" +
               "        const val EXTRA_USER: String = \"extra_user_name\"\n" +
               "    }\n" +
               "}";
    }
}
