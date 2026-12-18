package com.android.modding.tools.generators;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.android.modding.tools.helpers.ClassToSmaliProcessor;

import org.junit.Test;

/**
 * Regression tests for the converter hardening pass:
 * literals/comments must survive every regex pass, one-line methods
 * must convert, and invalid binaries must fail explicitly instead of
 * producing placeholder output.
 */
public class ConverterRegressionTest {

    @Test
    public void javaToKotlinProtectsStringsAndComments() {
        String java = "package com.test;\n"
                + "public class Demo {\n"
                + "    // public void fake() { val x = 1; }\n"
                + "    private String msg = \"Hello $name public void fun\";\n"
                + "    public String greet(String name) {\n"
                + "        return \"Score: \" + name + \"pts\";\n"
                + "    }\n"
                + "    public int add(int a, int b) { return a + b; }\n"
                + "}\n";
        JavaKotlinConverterEngine.ConversionResult result = JavaKotlinConverterEngine.convert(
                java, JavaKotlinConverterEngine.Direction.JAVA_TO_KOTLIN);
        assertTrue(result.success);
        assertTrue(result.convertedCode.contains("// public void fake()"));
        assertTrue(result.convertedCode.contains("\\$name"));
        assertTrue(result.convertedCode.contains("${name}pts"));
        assertTrue(result.convertedCode.contains("fun add(a: Int, b: Int): Int"));
        assertFalse(result.convertedCode.contains("public int add"));
    }

    @Test
    public void postProcessorDoesNotRewriteLiteralsOrComments() {
        String kotlin = "class Demo {\n"
                + "    private var msg: String = \"public void val x = null\"\n"
                + "    // private void comment fun\n"
                + "    fun greet(): String { return msg }\n"
                + "}\n";
        ConversionPostProcessor.RepairAndValidationReport report =
                ConversionPostProcessor.validateAndRepairKotlin(
                        kotlin, ConversionPostProcessor.QualityMode.BALANCED);
        assertTrue(report.repairedCode.contains("\"public void val x = null\""));
        assertTrue(report.repairedCode.contains("// private void comment fun"));
    }

    @Test
    public void invalidBinaryFailsExplicitly() {
        ClassToSmaliProcessor.ConversionResult result =
                ClassToSmaliProcessor.convertClassToSmali(new byte[]{1, 2, 3, 4, 5, 6}, "Corrupt.class");
        assertFalse(result.success);
        assertTrue(result.errorMessage.contains("Invalid Class File"));
    }
}
