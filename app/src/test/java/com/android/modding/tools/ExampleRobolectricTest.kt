package com.android.modding.tools

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.android.modding.tools.models.CornersModel
import com.android.modding.tools.models.GradientModel
import com.android.modding.tools.models.LayerModel
import com.android.modding.tools.models.StateModel
import com.android.modding.tools.models.StrokeModel
import com.android.modding.tools.generators.XmlGenerator
import com.android.modding.tools.generators.XmlFormatter
import com.android.modding.tools.generators.XmlValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.LinkedHashMap

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Morsalin XML Creator", appName)
  }

  @Test
  fun `verify shape xml generation and validation`() {
    val layer = LayerModel("TestLayer")
    layer.setSolidColor("#FF081A24")
    layer.corners.setCorners(8, 8, 8, 8, true)
    layer.stroke.widthDp = 2
    layer.stroke.color = "#FF00E5FF"

    val xml = XmlGenerator.generateShapeXml(layer)
    val formatted = XmlFormatter.formatXml(xml)
    val validation = XmlValidator.validateXml(formatted)

    assertTrue("Shape XML should be valid: ${validation.summary}", validation.isValid)
  }

  @Test
  fun `verify linear and radial gradient xml generation and validation`() {
    val layerLinear = LayerModel("Linear")
    layerLinear.isGradient = true
    layerLinear.gradient.type = GradientModel.TYPE_LINEAR
    layerLinear.gradient.startColor = "#FF00FFFF"
    layerLinear.gradient.endColor = "#FF052219"
    layerLinear.gradient.angle = 270

    val xmlLinear = XmlGenerator.generateShapeXml(layerLinear)
    val valLinear = XmlValidator.validateXml(xmlLinear)
    assertTrue("Linear gradient XML must be valid: ${valLinear.summary}", valLinear.isValid)

    val layerRadial = LayerModel("Radial")
    layerRadial.isGradient = true
    layerRadial.gradient.type = GradientModel.TYPE_RADIAL
    layerRadial.gradient.startColor = "#00FFFF"
    layerRadial.gradient.endColor = "#020B08"
    layerRadial.gradient.gradientRadiusDp = 50

    val xmlRadial = XmlGenerator.generateShapeXml(layerRadial)
    val valRadial = XmlValidator.validateXml(xmlRadial)
    assertTrue("Radial gradient XML must be valid: ${valRadial.summary}", valRadial.isValid)
    assertTrue("Radial XML must include positive gradientRadius", xmlRadial.contains("android:gradientRadius=\"50dp\""))
  }

  @Test
  fun `verify selector xml generation with states and fallback`() {
    val normal = StateModel(StateModel.STATE_NORMAL)
    normal.layers[0].setSolidColor("#FF00FFE6")

    val pressed = StateModel(StateModel.STATE_PRESSED)
    pressed.layers[0].setSolidColor("#FF005544")

    val checked = StateModel(StateModel.STATE_CHECKED)
    checked.layers[0].setSolidColor("#FF00B39E")

    val map = LinkedHashMap<String, StateModel>()
    map[StateModel.STATE_NORMAL] = normal
    map[StateModel.STATE_PRESSED] = pressed
    map[StateModel.STATE_CHECKED] = checked

    val selectorXml = XmlGenerator.generateSelectorXml(map)
    val validation = XmlValidator.validateXml(selectorXml)

    assertTrue("Generated selector XML must be strictly valid: ${validation.summary}", validation.isValid)
    assertTrue("Selector must have item", selectorXml.contains("<item"))
    assertTrue("Selector must have state_pressed", selectorXml.contains("android:state_pressed=\"true\""))
  }

  @Test
  fun `verify dash width and gap compliance in stroke`() {
    val layer = LayerModel("Dashed")
    layer.stroke.widthDp = 2
    layer.stroke.color = "#FF00E5FF"
    layer.stroke.dashWidthDp = 4
    layer.stroke.dashGapDp = 3

    val xml = XmlGenerator.generateShapeXml(layer)
    assertTrue(xml.contains("android:dashWidth=\"4dp\""))
    assertTrue(xml.contains("android:dashGap=\"3dp\""))
    val validation = XmlValidator.validateXml(xml)
    assertTrue(validation.isValid)
  }

  @Test
  fun `verify color sanitizer handles invalid colors safely`() {
    val safeColor = XmlGenerator.sanitizeColor("", "#00000000")
    assertEquals("#00000000", safeColor)

    val fixedHex = XmlGenerator.sanitizeColor("00FFE6", "#00000000")
    assertEquals("#00FFE6", fixedHex)

    val validHex = XmlGenerator.sanitizeColor("#FF00FFE6", "#00000000")
    assertEquals("#FF00FFE6", validHex)
  }

  @Test
  fun `verify converter animation manager contains 10 built in engines`() {
    val items = com.android.modding.tools.helpers.ConverterAnimationManager.getBuiltInAnimations()
    assertEquals(10, items.size)
    assertEquals(10, com.android.modding.tools.helpers.ConverterAnimationManager.TOTAL_ENGINES)
    val context = ApplicationProvider.getApplicationContext<Context>()
    val active = com.android.modding.tools.helpers.ConverterAnimationManager.getSelectedAnimation(context)
    assertNotNull(active)
  }

  @Test
  fun `verify all 10 converter animation engines can be applied and configured`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val animView = com.android.modding.tools.helpers.ConversionAnimationView(context)
    val items = com.android.modding.tools.helpers.ConverterAnimationManager.getBuiltInAnimations()
    assertEquals(10, items.size)
    for (item in items) {
      animView.applyAnimationConfig(item)
      animView.updateState(50, "Testing " + item.name)
      assertNotNull(animView.activeStyleTitle)
    }
  }

  @Test
  fun `verify ClassToSmaliProcessor handles invalid data gracefully without crashing`() {
    val res1 = com.android.modding.tools.helpers.ClassToSmaliProcessor.convertClassToSmali(null, "Test.class")
    assertFalse(res1.success)
    assertNotNull(res1.errorMessage)

    val randomBytes = byteArrayOf(0x01, 0x02, 0x03, 0x04, 0x05, 0x06)
    val res2 = com.android.modding.tools.helpers.ClassToSmaliProcessor.convertClassToSmali(randomBytes, "Corrupt.class")
    assertFalse(res2.success)
    assertTrue(res2.errorMessage.contains("Invalid Class File"))
  }

  @Test
  fun `verify ClassToSmaliRecentManager storage operations`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.android.modding.tools.helpers.ClassToSmaliRecentManager.addRecent(
      context,
      "SampleTest.smali",
      "12.4 KB",
      ".class public LSampleTest;\n.super Ljava/lang/Object;",
      "SampleTest"
    )

    val recents = com.android.modding.tools.helpers.ClassToSmaliRecentManager.getRecents(context)
    assertTrue(recents.isNotEmpty())
    val top = recents[0]
    assertEquals("SampleTest.smali", top.fileName)
    assertEquals("12.4 KB", top.formattedSize)

    com.android.modding.tools.helpers.ClassToSmaliRecentManager.deleteRecent(context, top.id)
    val updated = com.android.modding.tools.helpers.ClassToSmaliRecentManager.getRecents(context)
    assertTrue(updated.none { it.id == top.id })
  }

  @Test
  fun `verify DialogConfig defaults and serialization`() {
    val simple = com.android.modding.tools.dialogmaker.DialogConfig.createSimpleSmaliDefault()
    assertNotNull(simple)
    assertEquals(com.android.modding.tools.dialogmaker.DialogConfig.TYPE_SIMPLE_SMALI, simple.dialogType)
    assertEquals(2, simple.buttonCount)

    val colorful = com.android.modding.tools.dialogmaker.DialogConfig.createColorfulDefault()
    assertEquals(com.android.modding.tools.dialogmaker.DialogConfig.TYPE_COLORFUL, colorful.dialogType)
    assertTrue(colorful.hasImage)
    assertEquals("ICON", colorful.imageKind)

    val profile = com.android.modding.tools.dialogmaker.DialogConfig.createProfileDefault()
    assertEquals(com.android.modding.tools.dialogmaker.DialogConfig.TYPE_PROFILE, profile.dialogType)
    assertTrue(profile.hasImage)
    assertEquals("AVATAR", profile.imageKind)

    val notice = com.android.modding.tools.dialogmaker.DialogConfig.createNoticeDefault()
    assertEquals(com.android.modding.tools.dialogmaker.DialogConfig.TYPE_NOTICE, notice.dialogType)
    assertTrue(notice.hasNoticeBadge)

    val custom = com.android.modding.tools.dialogmaker.DialogConfig.createCustomDefault()
    assertEquals(com.android.modding.tools.dialogmaker.DialogConfig.TYPE_CUSTOM, custom.dialogType)

    val json = custom.toJson()
    val restored = com.android.modding.tools.dialogmaker.DialogConfig.fromJson(json)
    assertNotNull(restored)
    assertEquals(custom.titleText, restored.titleText)
    assertEquals(custom.dialogType, restored.dialogType)
  }

  @Test
  fun `verify XmlMinimizer produces minimal valid XML without bloat`() {
    val config = com.android.modding.tools.dialogmaker.DialogConfig.createSimpleSmaliDefault()
    val bundle = com.android.modding.tools.dialogmaker.XmlMinimizer.generateRequiredXmls(config)
    assertTrue(bundle.isValid)
    assertNotNull(bundle.files)
    // Pure code dialog only generates dialog_bg.xml and minimal dialog_layout.xml
    assertTrue(bundle.files.containsKey("res/drawable/bg_morsalin_dialog.xml"))
    val bgXml = bundle.files["res/drawable/bg_morsalin_dialog.xml"]!!
    assertTrue(bgXml.contains("<shape"))
    assertTrue(bgXml.contains("android:shape=\"rectangle\""))
  }

  @Test
  fun `verify DexValidator rejects corrupt or invalid binaries`() {
    val emptyResult = com.android.modding.tools.dialogmaker.DexValidator.validate(ByteArray(0), null)
    assertFalse(emptyResult.isValid)
    assertTrue(emptyResult.errorMessage.lowercase().contains("empty"))

    val corruptBytes = byteArrayOf(0x00, 0x01, 0x02, 0x03, 0x04)
    val corruptResult = com.android.modding.tools.dialogmaker.DexValidator.validate(corruptBytes, null)
    assertFalse(corruptResult.isValid)
  }

  @Test
  fun `verify DialogPackageBuilder builds real DEX and clean package`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val config = com.android.modding.tools.dialogmaker.DialogConfig.createSimpleSmaliDefault()
    config.titleText = "Test Alert"
    config.messageText = "Testing Dex compilation pipeline"

    val result = com.android.modding.tools.dialogmaker.DialogPackageBuilder.buildDialogPackage(context, config)
    assertTrue("Dialog package build should succeed: ${result.errorMessage}", result.success)
    assertNotNull(result.dexBytes)
    assertTrue(result.dexBytes.size > 112)
    assertNotNull(result.dexValidation)
    assertTrue("DEX validation should pass", result.dexValidation.isValid)
    assertTrue(result.dexValidation.classCount > 0)
    assertNotNull(result.guideContent)
    assertTrue(result.guideContent.contains("REAL DALVIK SMALI HOOK FOR ONCREATE"))
    assertTrue(result.guideContent.contains("ডেভলপার বাই মোরসালিন খান"))
    assertNotNull(result.generatedPackage)

    // Ensure package contains strictly SINGLE classes.dex binary
    assertNotNull(result.generatedPackage.getDexBinary())
    assertTrue(result.generatedPackage.binaryFiles.containsKey("classes.dex"))
    assertFalse(result.generatedPackage.binaryFiles.containsKey("classes_rename.dex"))

    // Ensure package contains hook.smali and NO XML files
    assertTrue(result.generatedPackage.files.containsKey("hook.smali"))
    val smaliHook = result.generatedPackage.files["hook.smali"]!!
    assertTrue(smaliHook.contains("MorsalinCustomDialog;->show"))

    // Ensure package contains assets/ folder icon file and zero unnecessary text files
    assertTrue(result.generatedPackage.binaryFiles.containsKey("assets/dialog_icon.png"))
    assertFalse(result.generatedPackage.files.containsKey("assets/dialog_config.json"))

    // Verify ZIP bytes packaging succeeds with all entries
    val zipBytes = com.android.modding.tools.helpers.GeneratedPackageExporter.buildZipBytes(result.generatedPackage)
    assertNotNull(zipBytes)
    assertTrue(zipBytes.size > 200)
  }

  @Test
  fun `verify UniversalXmlRenderer renders vector drawables with or without namespaces`() {
    val context = ApplicationProvider.getApplicationContext<Context>()

    // Vector without explicit xmlns:android
    val rawVector = """
      <vector android:width="48dp" android:height="48dp" android:viewportWidth="48" android:viewportHeight="48">
        <group android:rotation="45" android:pivotX="24" android:pivotY="24">
          <path android:fillColor="#00E5FF" android:pathData="M 10 10 L 38 10 L 38 38 L 10 38 Z" />
        </group>
      </vector>
    """.trimIndent()

    val res = com.android.modding.tools.helpers.UniversalXmlRenderer.renderXml(context, rawVector)
    assertTrue("Vector should render successfully: ${res.message}", res.success)
    assertEquals("vector", res.rootTag.lowercase())
    assertNotNull("Drawable should not be null", res.drawable)
    assertEquals(48, res.intrinsicWidthDp)
    assertEquals(48, res.intrinsicHeightDp)
    assertEquals(1, res.pathCount)
  }

  @Test
  fun `verify UniversalXmlRenderer handles UTF8 BOM and renders gradient shape with corners`() {
    val context = ApplicationProvider.getApplicationContext<Context>()

    // Shape with UTF-8 BOM and individual corners
    val shapeWithBom = "\uFEFF<shape xmlns:android=\"http://schemas.android.com/apk/res/android\" android:shape=\"rectangle\">\n" +
            "  <gradient android:startColor=\"#FF007F\" android:endColor=\"#00E5FF\" android:angle=\"90\" android:type=\"linear\" />\n" +
            "  <corners android:radius=\"12dp\" android:topLeftRadius=\"24dp\" />\n" +
            "  <stroke android:width=\"2dp\" android:color=\"#FFFFFF\" android:dashWidth=\"6dp\" android:dashGap=\"4dp\" />\n" +
            "</shape>"

    val res = com.android.modding.tools.helpers.UniversalXmlRenderer.renderXml(context, shapeWithBom)
    assertTrue("Shape with BOM must render cleanly: ${res.message}", res.success)
    assertEquals("shape", res.rootTag.lowercase())
    assertNotNull(res.drawable)
  }

  @Test
  fun `verify UniversalXmlRenderer renders layer list and selector drawables`() {
    val context = ApplicationProvider.getApplicationContext<Context>()

    // Layer-list
    val layerListXml = """
      <layer-list xmlns:android="http://schemas.android.com/apk/res/android">
        <item android:top="6dp">
          <shape android:shape="rectangle">
            <solid android:color="#FF000000" />
            <corners android:radius="8dp" />
          </shape>
        </item>
        <item android:bottom="6dp">
          <shape android:shape="rectangle">
            <solid android:color="#FF00E5FF" />
            <corners android:radius="8dp" />
          </shape>
        </item>
      </layer-list>
    """.trimIndent()

    val resLayer = com.android.modding.tools.helpers.UniversalXmlRenderer.renderXml(context, layerListXml)
    assertTrue("Layer-list should succeed: ${resLayer.message}", resLayer.success)
    assertEquals("layer-list", resLayer.rootTag.lowercase())
    assertEquals(2, resLayer.layerCount)
    assertNotNull(resLayer.drawable)

    // Selector
    val selectorXml = """
      <selector xmlns:android="http://schemas.android.com/apk/res/android">
        <item android:state_pressed="true">
          <shape android:shape="rectangle">
            <solid android:color="#FFFF0055" />
          </shape>
        </item>
        <item>
          <shape android:shape="rectangle">
            <solid android:color="#FF00E5FF" />
          </shape>
        </item>
      </selector>
    """.trimIndent()

    val resSelector = com.android.modding.tools.helpers.UniversalXmlRenderer.renderXml(context, selectorXml)
    assertTrue("Selector should succeed: ${resSelector.message}", resSelector.success)
    assertEquals("selector", resSelector.rootTag.lowercase())
    assertNotNull(resSelector.drawable)
    assertTrue(resSelector.stateDrawables.containsKey("Pressed"))
    assertTrue(resSelector.stateDrawables.containsKey("Default"))
  }

  @Test
  fun `verify UniversalXmlRenderer renders real Android Layout XML`() {
    val context = ApplicationProvider.getApplicationContext<Context>()

    val layoutXml = """
      <LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">
        <TextView
          android:layout_width="wrap_content"
          android:layout_height="wrap_content"
          android:text="Test Title"
          android:textColor="#FFFFFF" />
        <Button
          android:layout_width="match_parent"
          android:layout_height="wrap_content"
          android:text="Action Button" />
      </LinearLayout>
    """.trimIndent()

    val res = com.android.modding.tools.helpers.UniversalXmlRenderer.renderXml(context, layoutXml)
    assertTrue("Layout XML should succeed: ${res.message}", res.success)
    assertTrue("Should be identified as layout", res.isLayout)
    assertNotNull("layoutView should not be null", res.layoutView)
  }
}


