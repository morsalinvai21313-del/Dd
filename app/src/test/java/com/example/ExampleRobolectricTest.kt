package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.CornersModel
import com.example.model.GradientModel
import com.example.model.LayerModel
import com.example.model.StateModel
import com.example.model.StrokeModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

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
    layerRadial.gradient.gradientRadiusDp = 40
    layerRadial.shapeType = "oval"

    val xmlRadial = XmlGenerator.generateShapeXml(layerRadial)
    val valRadial = XmlValidator.validateXml(xmlRadial)
    assertTrue("Radial gradient XML must be valid: ${valRadial.summary}", valRadial.isValid)
  }

  @Test
  fun `verify selector xml generation with states and fallback`() {
    val stateMap = HashMap<String, StateModel>()

    val normal = StateModel(StateModel.STATE_NORMAL)
    normal.isActive = true
    val normalLayer = normal.layers[0]
    normalLayer.solidColor = "#FF122A22"
    normalLayer.corners.setCorners(6, 6, 6, 6, true)
    stateMap[StateModel.STATE_NORMAL] = normal

    val pressed = StateModel(StateModel.STATE_PRESSED)
    pressed.isActive = true
    val pressedLayer = pressed.layers[0]
    pressedLayer.solidColor = "#FF00FFFF"
    pressedLayer.corners.setCorners(6, 6, 6, 6, true)
    stateMap[StateModel.STATE_PRESSED] = pressed

    val xml = XmlGenerator.generateSelectorXml(stateMap)
    val formatted = XmlFormatter.formatXml(xml)
    val validation = XmlValidator.validateXml(formatted)

    assertTrue("Selector XML must be valid: ${validation.summary}", validation.isValid)
    assertTrue("Pressed state must appear before normal state", xml.indexOf("state_pressed") < xml.lastIndexOf("<item>"))
  }

  @Test
  fun `verify dash width and gap compliance in stroke`() {
    val layer = LayerModel("Dashed")
    layer.stroke.widthDp = 2
    layer.stroke.color = "#00FFFF"
    layer.stroke.dashWidthDp = 8
    layer.stroke.dashGapDp = 6

    val xml = XmlGenerator.generateShapeXml(layer)
    val validation = XmlValidator.validateXml(xml)
    assertTrue("Dashed stroke XML must be valid: ${validation.summary}", validation.isValid)
    assertTrue("Must contain dashGap", xml.contains("android:dashGap=\"6dp\""))
  }

  @Test
  fun `verify color sanitizer handles invalid colors safely`() {
    assertEquals("#FF0000", XmlGenerator.sanitizeColor("FF0000", "#000000"))
    assertEquals("#12345678", XmlGenerator.sanitizeColor("#12345678", "#000000"))
    assertEquals("#000000", XmlGenerator.sanitizeColor("invalid_color", "#000000"))
    assertEquals("#000000", XmlGenerator.sanitizeColor("", "#000000"))
    assertEquals("#000000", XmlGenerator.sanitizeColor(null, "#000000"))
  }
}
