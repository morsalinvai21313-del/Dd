package com.android.modding.tools.generators

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class DexToJavaEngineTest {

    @Test
    fun testDecompileSimpleClass() {
        val src = """
            package com.test;
            public class CalculationHelper {
                public static final String TAG = "CalcHelper";
                private int counter = 0;

                public CalculationHelper() {
                    this.counter = 10;
                }

                public int calculate(int a, int b) {
                    return a + b;
                }
            }
        """.trimIndent()

        // 1. Compile Java to DEX using toolchain
        val compileRes = JavaToSmaliToolchain.compile(null, src, "CalculationHelper.java", null)
        assertTrue("Compilation to DEX should succeed: " + compileRes.errorMessage, compileRes.success)
        assertNotNull("DEX bytes must not be null", compileRes.dexBytes)

        // 2. Decompile DEX to Java & Smali using DexToJavaEngine
        val decompileRes = DexToJavaEngine.decompile(null, compileRes.dexBytes, "classes.dex", null)
        assertTrue("Decompilation should succeed: " + decompileRes.errorMessage, decompileRes.success)
        assertEquals("CalculationHelper", decompileRes.primaryClassName)
        assertEquals("com.test", decompileRes.primaryPackageName)

        // Verify Java code generated
        val javaCode = decompileRes.primaryJavaCode
        assertTrue("Java code should contain package", javaCode.contains("package com.test;"))
        assertTrue("Java code should contain class definition", javaCode.contains("class CalculationHelper"))
        assertTrue("Java code should contain fields", javaCode.contains("counter"))
        assertTrue("Java code should contain methods", javaCode.contains("calculate"))

        // Verify Smali code generated
        val smaliCode = decompileRes.primarySmaliCode
        assertTrue("Smali code should contain class header", smaliCode.contains(".class public Lcom/test/CalculationHelper;"))
        assertTrue("Smali code should contain calculate method", smaliCode.contains(".method public calculate(II)I"))

        // Verify ZIP archive produced
        assertNotNull("Zip archive should be generated", decompileRes.zipBytes)
        assertTrue("Zip archive should have non-zero bytes", decompileRes.zipBytes.isNotEmpty())
    }

    @Test
    fun testDecompileLargeComplexClass() {
        val src = """
            package com.morsalin.tools;

            public class AdvancedDataProcessor {
                public static final String VERSION = "2.5.0";
                public static final int MAX_LIMIT = 5000;
                private String processorName;
                private boolean isActive = true;
                private double currentScore = 98.75;

                public AdvancedDataProcessor(String name) {
                    this.processorName = name;
                    this.isActive = true;
                }

                public String processData(String input, int repeatCount) {
                    if (input == null || input.isEmpty()) {
                        return "EMPTY_INPUT";
                    }
                    String result = "";
                    for (int i = 0; i < repeatCount; i++) {
                        result += input + "_" + i;
                    }
                    return result;
                }

                public int calculateChecksum(int[] items) {
                    if (items == null) return 0;
                    int sum = 0;
                    for (int item : items) {
                        sum += (item * 31);
                    }
                    return sum;
                }

                public boolean evaluateState(int code) {
                    if (code > 100) {
                        return true;
                    } else if (code < 0) {
                        return false;
                    }
                    return isActive;
                }

                public static String getAppBanner() {
                    return "=== Morsalin Pro Tools System ===";
                }
            }
        """.trimIndent()

        // 1. Compile Java to DEX
        val compileRes = JavaToSmaliToolchain.compile(null, src, "AdvancedDataProcessor.java", null)
        assertTrue("Compilation to DEX should succeed: " + compileRes.errorMessage, compileRes.success)

        // 2. Decompile DEX to Java & Smali
        val decompileRes = DexToJavaEngine.decompile(null, compileRes.dexBytes, "classes.dex", null)
        assertTrue("Decompile of complex class should succeed: " + decompileRes.errorMessage, decompileRes.success)
        assertEquals("AdvancedDataProcessor", decompileRes.primaryClassName)
        assertEquals("com.morsalin.tools", decompileRes.primaryPackageName)

        val javaCode = decompileRes.primaryJavaCode
        assertTrue(javaCode.contains("class AdvancedDataProcessor"))
        assertTrue(javaCode.contains("VERSION"))
        assertTrue(javaCode.contains("processData"))
        assertTrue(javaCode.contains("calculateChecksum"))
        assertTrue(javaCode.contains("evaluateState"))

        val smaliCode = decompileRes.primarySmaliCode
        assertTrue(smaliCode.contains("Lcom/morsalin/tools/AdvancedDataProcessor;"))
        assertTrue(smaliCode.contains(".method public processData"))
        assertTrue(smaliCode.contains(".method public calculateChecksum"))

        assertTrue("Should have multiple methods", decompileRes.totalMethods >= 4)
        assertTrue("Should have multiple fields", decompileRes.totalFields >= 3)
    }

    @Test
    fun testDecompileAssetDexFiles() {
        val dexFile = File("src/main/assets/dex_templates/anim_helper.dex")
        if (!dexFile.exists()) {
            val altDex = File("app/src/main/assets/dex_templates/anim_helper.dex")
            if (altDex.exists()) {
                val bytes = altDex.readBytes()
                val decompileRes = DexToJavaEngine.decompile(null, bytes, "anim_helper.dex", null)
                assertTrue("Decompile of asset DEX should succeed", decompileRes.success)
                assertTrue(decompileRes.totalClasses >= 1)
                assertNotNull(decompileRes.primaryJavaCode)
                assertNotNull(decompileRes.primarySmaliCode)
            }
            return
        }

        val bytes = dexFile.readBytes()
        val decompileRes = DexToJavaEngine.decompile(null, bytes, "anim_helper.dex", null)
        assertTrue("Decompile of asset DEX should succeed", decompileRes.success)
        assertTrue(decompileRes.totalClasses >= 1)
        assertNotNull(decompileRes.primaryJavaCode)
        assertNotNull(decompileRes.primarySmaliCode)
    }
}
