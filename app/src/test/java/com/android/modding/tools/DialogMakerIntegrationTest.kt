package com.android.modding.tools

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.android.modding.tools.dialogmaker.DexValidator
import com.android.modding.tools.dialogmaker.DialogConfig
import com.android.modding.tools.dialogmaker.DialogPackageBuilder
import com.android.modding.tools.dialogmaker.GuideGenerator
import com.android.modding.tools.dialogmaker.XmlMinimizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DialogMakerIntegrationTest {

    @Test
    fun `verify all 5 dialog presets configuration and json roundtrip`() {
        val simple = DialogConfig.createSimpleSmaliDefault()
        assertEquals(DialogConfig.TYPE_SIMPLE_SMALI, simple.dialogType)
        val jsonSimple = simple.toJson()
        val parsedSimple = DialogConfig.fromJson(jsonSimple)
        assertEquals(simple.titleText, parsedSimple.titleText)
        assertEquals(simple.buttonCount, parsedSimple.buttonCount)

        val colorful = DialogConfig.createColorfulDefault()
        assertEquals(DialogConfig.TYPE_COLORFUL, colorful.dialogType)
        assertTrue(colorful.hasImage)

        val profile = DialogConfig.createProfileDefault()
        assertEquals(DialogConfig.TYPE_PROFILE, profile.dialogType)
        assertEquals("AVATAR", profile.imageKind)
        assertTrue(profile.hasNoticeBadge)

        val notice = DialogConfig.createNoticeDefault()
        assertEquals(DialogConfig.TYPE_NOTICE, notice.dialogType)
        assertTrue(notice.hasNoticeBadge)

        val custom = DialogConfig.createCustomDefault()
        assertEquals(DialogConfig.TYPE_CUSTOM, custom.dialogType)
    }

    @Test
    fun `verify xml minimizer produces strictly minimal and valid xml files`() {
        val config = DialogConfig.createCustomDefault()
        val bundle = XmlMinimizer.generateRequiredXmls(config)

        assertTrue("XML Bundle must be valid: ${bundle.errorMessage}", bundle.isValid)
        // Strictly only 2 XML files: layout and drawable
        assertEquals(2, bundle.files.size)
        assertTrue(bundle.files.containsKey("res/layout/dialog_morsalin_custom.xml"))
        assertTrue(bundle.files.containsKey("res/drawable/bg_morsalin_dialog.xml"))

        val layoutContent = bundle.files["res/layout/dialog_morsalin_custom.xml"]!!
        assertTrue(layoutContent.contains("android:id=\"@+id/dialog_root\""))
        assertTrue(layoutContent.contains("android:background=\"@drawable/bg_morsalin_dialog\""))

        val bgContent = bundle.files["res/drawable/bg_morsalin_dialog.xml"]!!
        assertTrue(bgContent.contains("<shape xmlns:android=\"http://schemas.android.com/apk/res/android\""))
    }

    @Test
    fun `verify dialog package builder compiles real dex and passes dex validation`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val config = DialogConfig.createSimpleSmaliDefault()

        val buildResult = DialogPackageBuilder.buildDialogPackage(context, config)

        assertTrue("Build must succeed: ${buildResult.errorMessage}", buildResult.success)
        assertNotNull(buildResult.dexBytes)
        assertTrue("DEX size must be greater than 112 bytes", buildResult.dexBytes.size > 112)

        // Verify DEX validation results
        val dexVal = buildResult.dexValidation
        assertNotNull(dexVal)
        assertTrue("Dex validator must pass: ${dexVal.errorMessage}", dexVal.isValid)
        assertTrue(dexVal.classCount > 0)
        assertNotNull(dexVal.checksumHex)
        assertNotNull(dexVal.sha1Hex)

        // Verify Guide file
        assertNotNull(buildResult.guideContent)
        assertTrue(buildResult.guideContent.contains("MORSALIN ADVANCED DIALOG MAKER"))
        assertTrue(buildResult.guideContent.contains("Lcom/morsalin/xmlcreator/MorsalinCustomDialog;->show"))

        // Verify package contains classes.dex & classes_rename.dex in binaryFiles, ReadMe.smali, GUIDE.txt, XMLs, and assets/ folder
        val pkg = buildResult.generatedPackage
        assertNotNull(pkg)
        assertNotNull(pkg.getDexBinary())
        assertTrue(pkg.binaryFiles.containsKey("classes.dex"))
        assertTrue(pkg.binaryFiles.containsKey("classes_rename.dex"))
        assertTrue(pkg.binaryFiles.containsKey("assets/morsalin_dialog_data.dat"))
        assertTrue(pkg.binaryFiles.containsKey("assets/morsalin_dialog_icon.png"))
        assertTrue(pkg.binaryFiles.containsKey("assets/morsalin_dialog_title.png"))

        assertTrue(pkg.files.containsKey("GUIDE.txt"))
        assertTrue(pkg.files.containsKey("ReadMe.smali"))
        assertTrue(pkg.files.containsKey("assets/morsalin_dialog_config.json"))
        assertTrue(pkg.files.containsKey("res/layout/dialog_morsalin_custom.xml"))
        assertTrue(pkg.files.containsKey("res/drawable/bg_morsalin_dialog.xml"))
    }

    @Test
    fun `verify guide generator includes all required sections`() {
        val config = DialogConfig.createProfileDefault()
        val dexResult = DexValidator.ValidationResult(
            true, 5000, "12345678",
            "abcdef1234567890abcdef1234567890abcdef12", 1, 6,
            "Lcom/morsalin/xmlcreator/MorsalinCustomDialog;", null
        )
        val xmlBundle = XmlMinimizer.generateRequiredXmls(config)
        val guide = GuideGenerator.generateGuide(config, dexResult, xmlBundle.files)

        assertTrue(guide.contains("DIALOG INFORMATION"))
        assertTrue(guide.contains("GENERATED FILES"))
        assertTrue(guide.contains("CONFIGURATION"))
        assertTrue(guide.contains("DEX INFORMATION"))
        assertTrue(guide.contains("SMALI INFORMATION"))
        assertTrue(guide.contains("MAIN ENTRY POINT"))
        assertTrue(guide.contains("INTEGRATION GUIDE"))
        assertTrue(guide.contains("XML GUIDE"))
        assertTrue(guide.contains("HOOK / INTEGRATION POINT"))
        assertTrue(guide.contains("TROUBLESHOOTING"))
        assertTrue(guide.contains("IMPORTANT NOTICE"))
    }
}
