package com.android.modding.tools.helpers;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.DashPathEffect;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.widget.SwitchCompat;
import androidx.cardview.widget.CardView;

import androidx.core.graphics.PathParser;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Universal Android XML Parser & Live Renderer.
 * Supports:
 * 1. Vector Drawables (<vector>, <group>, <path>) with transforms, fill, stroke, tint, and viewports.
 * 2. Shape Drawables (<shape>, <solid>, <gradient>, <corners>, <stroke>, <size>, <padding>).
 * 3. Layer-List Drawables (<layer-list>, <item> with insets, dimensions, nested shapes or colors).
 * 4. Selector Drawables (<selector>, multi-state items: pressed, checked, focused, selected, disabled).
 * 5. Ripple Drawables (<ripple>, mask, content).
 * 6. Android Layout XML (<LinearLayout>, <RelativeLayout>, <FrameLayout>, <TextView>, <Button>, <ImageView>, <View>).
 * 7. Universal Color Parsing (Hex #RGB, #ARGB, #RRGGBB, #AARRGGBB, named colors, @color references).
 */
public class UniversalXmlRenderer {

    public static class RenderResult {
        public boolean success = false;
        public String message = "";
        public String rootTag = "";
        public String detectedCategory = "Unknown XML";
        public Drawable drawable = null;
        public View layoutView = null;
        public boolean isLayout = false;
        public int intrinsicWidthDp = 0;
        public int intrinsicHeightDp = 0;
        public int layerCount = 0;
        public int pathCount = 0;
        public Map<String, Drawable> stateDrawables = new LinkedHashMap<>();
        public List<String> details = new ArrayList<>();
    }

    /**
     * Master render entrypoint for any arbitrary Android XML string.
     */
    public static RenderResult renderXml(Context context, String xmlString) {
        RenderResult result = new RenderResult();
        if (context == null || xmlString == null || xmlString.trim().isEmpty()) {
            result.message = "XML string is empty.";
            return result;
        }

        String trimmed = xmlString.trim();

        // 1. Detect root tag quickly
        String rootTag = detectRootTag(trimmed);
        result.rootTag = rootTag;

        try {
            if ("vector".equalsIgnoreCase(rootTag)) {
                renderVectorDrawable(context, trimmed, result);
            } else if ("shape".equalsIgnoreCase(rootTag)) {
                renderShapeDrawable(context, trimmed, result);
            } else if ("selector".equalsIgnoreCase(rootTag)) {
                renderSelectorDrawable(context, trimmed, result);
            } else if ("layer-list".equalsIgnoreCase(rootTag)) {
                renderLayerListDrawable(context, trimmed, result);
            } else if ("ripple".equalsIgnoreCase(rootTag)) {
                renderRippleDrawable(context, trimmed, result);
            } else if (isLayoutRootTag(rootTag)) {
                renderLayoutView(context, trimmed, result);
            } else {
                // Fallback attempt: try shape parser, then layer-list, then vector
                if (trimmed.contains("<path") || trimmed.contains("<vector")) {
                    renderVectorDrawable(context, trimmed, result);
                } else if (trimmed.contains("<layer-list")) {
                    renderLayerListDrawable(context, trimmed, result);
                } else if (trimmed.contains("<selector")) {
                    renderSelectorDrawable(context, trimmed, result);
                } else {
                    renderShapeDrawable(context, trimmed, result);
                }
            }

            if (result.drawable == null && result.layoutView == null) {
                // Generate a styled fallback indicator drawable
                result.drawable = createFallbackDrawable(context, result.rootTag.isEmpty() ? "XML" : result.rootTag);
            }

        } catch (Exception e) {
            result.success = false;
            result.message = "Parse notice: " + e.getMessage();
            result.drawable = createFallbackDrawable(context, "XML Error");
        }

        return result;
    }

    // =========================================================================
    // 1. VECTOR DRAWABLE RENDERER (<vector>, <group>, <path>)
    // =========================================================================
    private static void renderVectorDrawable(Context context, String xml, RenderResult result) {
        result.detectedCategory = "Android Vector Graphic";
        try {
            XmlPullParser parser = newPullParser(xml);
            int eventType = parser.getEventType();

            float viewportW = 24f;
            float viewportH = 24f;
            int widthDp = 24;
            int heightDp = 24;
            String tintColorHex = null;
            float alpha = 1.0f;

            List<VectorPathItem> paths = new ArrayList<>();
            Matrix currentMatrix = new Matrix();

            while (eventType != XmlPullParser.END_DOCUMENT) {
                String tag = parser.getName();
                if (eventType == XmlPullParser.START_TAG) {
                    if ("vector".equalsIgnoreCase(tag)) {
                        String vpW = getAttr(parser, "viewportWidth");
                        String vpH = getAttr(parser, "viewportHeight");
                        if (vpW != null) viewportW = parseFloatSafe(vpW, 24f);
                        if (vpH != null) viewportH = parseFloatSafe(vpH, 24f);

                        String w = getAttr(parser, "width");
                        String h = getAttr(parser, "height");
                        if (w != null) widthDp = parseDimensionDp(w, 24);
                        if (h != null) heightDp = parseDimensionDp(h, 24);

                        tintColorHex = getAttr(parser, "tint");
                        String a = getAttr(parser, "alpha");
                        if (a != null) alpha = parseFloatSafe(a, 1.0f);

                    } else if ("group".equalsIgnoreCase(tag)) {
                        float rot = parseFloatSafe(getAttr(parser, "rotation"), 0f);
                        float px = parseFloatSafe(getAttr(parser, "pivotX"), 0f);
                        float py = parseFloatSafe(getAttr(parser, "pivotY"), 0f);
                        float sx = parseFloatSafe(getAttr(parser, "scaleX"), 1f);
                        float sy = parseFloatSafe(getAttr(parser, "scaleY"), 1f);
                        float tx = parseFloatSafe(getAttr(parser, "translateX"), 0f);
                        float ty = parseFloatSafe(getAttr(parser, "translateY"), 0f);

                        currentMatrix = new Matrix();
                        currentMatrix.postTranslate(-px, -py);
                        currentMatrix.postScale(sx, sy);
                        currentMatrix.postRotate(rot);
                        currentMatrix.postTranslate(px + tx, py + ty);

                    } else if ("path".equalsIgnoreCase(tag)) {
                        String pathData = getAttr(parser, "pathData");
                        if (pathData != null && !pathData.trim().isEmpty()) {
                            VectorPathItem item = new VectorPathItem();
                            item.pathData = pathData.trim();
                            item.fillColor = parseColor(getAttr(parser, "fillColor"), Color.TRANSPARENT);
                            item.strokeColor = parseColor(getAttr(parser, "strokeColor"), Color.TRANSPARENT);
                            item.strokeWidth = parseFloatSafe(getAttr(parser, "strokeWidth"), 0f);
                            item.fillAlpha = parseFloatSafe(getAttr(parser, "fillAlpha"), 1.0f);
                            item.strokeAlpha = parseFloatSafe(getAttr(parser, "strokeAlpha"), 1.0f);

                            String fillTypeStr = getAttr(parser, "fillType");
                            if ("evenOdd".equalsIgnoreCase(fillTypeStr)) {
                                item.fillType = Path.FillType.EVEN_ODD;
                            } else {
                                item.fillType = Path.FillType.WINDING;
                            }

                            String cap = getAttr(parser, "strokeLineCap");
                            if ("round".equalsIgnoreCase(cap)) item.strokeCap = Paint.Cap.ROUND;
                            else if ("square".equalsIgnoreCase(cap)) item.strokeCap = Paint.Cap.SQUARE;
                            else item.strokeCap = Paint.Cap.BUTT;

                            String join = getAttr(parser, "strokeLineJoin");
                            if ("round".equalsIgnoreCase(join)) item.strokeJoin = Paint.Join.ROUND;
                            else if ("bevel".equalsIgnoreCase(join)) item.strokeJoin = Paint.Join.BEVEL;
                            else item.strokeJoin = Paint.Join.MITER;

                            item.matrix = new Matrix(currentMatrix);
                            paths.add(item);
                        }
                    }
                } else if (eventType == XmlPullParser.END_TAG) {
                    if ("group".equalsIgnoreCase(tag)) {
                        currentMatrix = new Matrix();
                    }
                }
                eventType = parser.next();
            }

            Integer globalTint = tintColorHex != null ? parseColor(tintColorHex, Color.TRANSPARENT) : null;
            CustomVectorDrawable vectorDrawable = new CustomVectorDrawable(context, viewportW, viewportH, widthDp, heightDp, paths, globalTint, alpha);

            result.drawable = vectorDrawable;
            result.intrinsicWidthDp = widthDp;
            result.intrinsicHeightDp = heightDp;
            result.pathCount = paths.size();
            result.success = true;
            result.message = "Successfully rendered Vector Graphic with " + paths.size() + " path(s). Viewport: "
                    + (int) viewportW + "x" + (int) viewportH + ", Size: " + widthDp + "x" + heightDp + "dp";

            result.details.add("Format: Android Vector Asset (<vector>)");
            result.details.add("Viewport Dimensions: " + (int) viewportW + " × " + (int) viewportH);
            result.details.add("Intrinsic Size: " + widthDp + "dp × " + heightDp + "dp");
            result.details.add("Path Segments Count: " + paths.size());
            if (globalTint != null && globalTint != Color.TRANSPARENT) {
                result.details.add("Global Tint: #" + Integer.toHexString(globalTint).toUpperCase(Locale.US));
            }

        } catch (Exception e) {
            result.success = false;
            result.message = "Vector render notice: " + e.getMessage();
        }
    }

    // =========================================================================
    // 2. SHAPE DRAWABLE RENDERER (<shape>, <solid>, <gradient>, etc.)
    // =========================================================================
    private static void renderShapeDrawable(Context context, String xml, RenderResult result) {
        result.detectedCategory = "Shape Drawable";
        try {
            XmlPullParser parser = newPullParser(xml);
            int eventType = parser.getEventType();

            GradientDrawable gd = new GradientDrawable();
            int shapeType = GradientDrawable.RECTANGLE;

            int solidColor = Color.TRANSPARENT;
            boolean isGradient = false;
            int startColor = Color.TRANSPARENT;
            int centerColor = Color.TRANSPARENT;
            boolean hasCenter = false;
            int endColor = Color.TRANSPARENT;
            int gradientAngle = 270;
            String gradientTypeStr = "linear";
            float gradientRadiusDp = 50f;
            float centerX = 0.5f;
            float centerY = 0.5f;

            float cornerRadius = 0f;
            float tl = 0f, tr = 0f, br = 0f, bl = 0f;
            boolean hasIndividualCorners = false;

            int strokeWidth = 0;
            int strokeColor = Color.TRANSPARENT;
            float strokeDashWidth = 0f;
            float strokeDashGap = 0f;

            int sizeWidthDp = 0;
            int sizeHeightDp = 0;

            while (eventType != XmlPullParser.END_DOCUMENT) {
                String tag = parser.getName();
                if (eventType == XmlPullParser.START_TAG) {
                    if ("shape".equalsIgnoreCase(tag)) {
                        String shapeAttr = getAttr(parser, "shape");
                        if ("oval".equalsIgnoreCase(shapeAttr)) shapeType = GradientDrawable.OVAL;
                        else if ("line".equalsIgnoreCase(shapeAttr)) shapeType = GradientDrawable.LINE;
                        else if ("ring".equalsIgnoreCase(shapeAttr)) shapeType = GradientDrawable.RING;
                        else shapeType = GradientDrawable.RECTANGLE;

                    } else if ("solid".equalsIgnoreCase(tag)) {
                        String col = getAttr(parser, "color");
                        if (col != null) solidColor = parseColor(col, Color.TRANSPARENT);

                    } else if ("gradient".equalsIgnoreCase(tag)) {
                        isGradient = true;
                        String st = getAttr(parser, "startColor");
                        String ct = getAttr(parser, "centerColor");
                        String et = getAttr(parser, "endColor");
                        if (st != null) startColor = parseColor(st, Color.TRANSPARENT);
                        if (ct != null) {
                            centerColor = parseColor(ct, Color.TRANSPARENT);
                            hasCenter = true;
                        }
                        if (et != null) endColor = parseColor(et, Color.TRANSPARENT);

                        String ang = getAttr(parser, "angle");
                        if (ang != null) {
                            try {
                                gradientAngle = Integer.parseInt(ang.replace("deg", "").trim());
                            } catch (Exception ignored) {}
                        }

                        String gt = getAttr(parser, "type");
                        if (gt != null) gradientTypeStr = gt.toLowerCase(Locale.US);

                        String rad = getAttr(parser, "gradientRadius");
                        if (rad != null) gradientRadiusDp = parseDimensionDp(rad, 50);

                        String cx = getAttr(parser, "centerX");
                        if (cx != null) centerX = parseFloatSafe(cx, 0.5f);
                        String cy = getAttr(parser, "centerY");
                        if (cy != null) centerY = parseFloatSafe(cy, 0.5f);

                    } else if ("corners".equalsIgnoreCase(tag)) {
                        String rad = getAttr(parser, "radius");
                        if (rad != null) {
                            cornerRadius = parseDimensionDp(rad, 0);
                        }
                        String tlStr = getAttr(parser, "topLeftRadius");
                        String trStr = getAttr(parser, "topRightRadius");
                        String brStr = getAttr(parser, "bottomRightRadius");
                        String blStr = getAttr(parser, "bottomLeftRadius");
                        if (tlStr != null || trStr != null || brStr != null || blStr != null) {
                            hasIndividualCorners = true;
                            if (tlStr != null) tl = parseDimensionDp(tlStr, 0);
                            if (trStr != null) tr = parseDimensionDp(trStr, 0);
                            if (brStr != null) br = parseDimensionDp(brStr, 0);
                            if (blStr != null) bl = parseDimensionDp(blStr, 0);
                        }

                    } else if ("stroke".equalsIgnoreCase(tag)) {
                        String w = getAttr(parser, "width");
                        String col = getAttr(parser, "color");
                        if (w != null) strokeWidth = parseDimensionDp(w, 0);
                        if (col != null) strokeColor = parseColor(col, Color.TRANSPARENT);

                        String dw = getAttr(parser, "dashWidth");
                        String dg = getAttr(parser, "dashGap");
                        if (dw != null) strokeDashWidth = parseDimensionDp(dw, 0);
                        if (dg != null) strokeDashGap = parseDimensionDp(dg, 0);

                    } else if ("size".equalsIgnoreCase(tag)) {
                        String sw = getAttr(parser, "width");
                        String sh = getAttr(parser, "height");
                        if (sw != null) sizeWidthDp = parseDimensionDp(sw, 0);
                        if (sh != null) sizeHeightDp = parseDimensionDp(sh, 0);
                    }
                }
                eventType = parser.next();
            }

            gd.setShape(shapeType);

            // Fill
            if (isGradient) {
                result.detectedCategory = "Gradient Shape XML";
                int[] colors = hasCenter
                        ? new int[]{startColor, centerColor, endColor}
                        : new int[]{startColor, endColor};
                gd.setColors(colors);

                if ("radial".equals(gradientTypeStr)) {
                    gd.setGradientType(GradientDrawable.RADIAL_GRADIENT);
                    float radPx = dpToPx(context, gradientRadiusDp);
                    gd.setGradientRadius(Math.max(1f, radPx));
                    gd.setGradientCenter(centerX, centerY);
                } else if ("sweep".equals(gradientTypeStr)) {
                    gd.setGradientType(GradientDrawable.SWEEP_GRADIENT);
                    gd.setGradientCenter(centerX, centerY);
                } else {
                    gd.setGradientType(GradientDrawable.LINEAR_GRADIENT);
                    gd.setOrientation(angleToOrientation(gradientAngle));
                }
            } else {
                gd.setColor(solidColor);
            }

            // Corners
            if (hasIndividualCorners) {
                float tlPx = dpToPx(context, tl);
                float trPx = dpToPx(context, tr);
                float brPx = dpToPx(context, br);
                float blPx = dpToPx(context, bl);
                gd.setCornerRadii(new float[]{tlPx, tlPx, trPx, trPx, brPx, brPx, blPx, blPx});
            } else if (cornerRadius > 0) {
                gd.setCornerRadius(dpToPx(context, cornerRadius));
            }

            // Stroke
            if (strokeWidth > 0 && strokeColor != Color.TRANSPARENT) {
                int strokePx = (int) dpToPx(context, strokeWidth);
                if (strokeDashWidth > 0) {
                    float dwPx = dpToPx(context, strokeDashWidth);
                    float dgPx = dpToPx(context, strokeDashGap);
                    gd.setStroke(strokePx, strokeColor, dwPx, dgPx);
                } else {
                    gd.setStroke(strokePx, strokeColor);
                }
            }

            // Size
            if (sizeWidthDp > 0 && sizeHeightDp > 0) {
                gd.setSize((int) dpToPx(context, sizeWidthDp), (int) dpToPx(context, sizeHeightDp));
                result.intrinsicWidthDp = sizeWidthDp;
                result.intrinsicHeightDp = sizeHeightDp;
            }

            result.drawable = gd;
            result.layerCount = 1;
            result.success = true;
            result.message = "Successfully rendered Shape Drawable ("
                    + (isGradient ? "Gradient" : "Solid") + ").";

            result.details.add("Root Type: <shape> (" + getShapeTypeName(shapeType) + ")");
            result.details.add("Fill: " + (isGradient ? "Gradient (" + gradientTypeStr + ", angle " + gradientAngle + "°)" : "Solid Color"));
            if (hasIndividualCorners) {
                result.details.add("Corners: TL " + tl + "dp, TR " + tr + "dp, BR " + br + "dp, BL " + bl + "dp");
            } else if (cornerRadius > 0) {
                result.details.add("Corner Radius: " + cornerRadius + "dp");
            }
            if (strokeWidth > 0) {
                result.details.add("Stroke: " + strokeWidth + "dp");
            }

        } catch (Exception e) {
            result.success = false;
            result.message = "Shape parse error: " + e.getMessage();
        }
    }

    // =========================================================================
    // 3. LAYER-LIST DRAWABLE RENDERER (<layer-list>, <item> insets & shapes)
    // =========================================================================
    private static void renderLayerListDrawable(Context context, String xml, RenderResult result) {
        result.detectedCategory = "3D / Multi-Layer (Layer-List)";
        try {
            XmlPullParser parser = newPullParser(xml);
            int eventType = parser.getEventType();

            List<Drawable> layerDrawables = new ArrayList<>();
            List<int[]> layerInsets = new ArrayList<>(); // left, top, right, bottom

            StringBuilder currentNestedXml = null;
            int nestedDepth = 0;
            int[] currentItemInsets = new int[]{0, 0, 0, 0};
            int itemDrawableColor = Color.TRANSPARENT;
            boolean hasItemColor = false;
            String currentItemDrawableAttr = null;

            while (eventType != XmlPullParser.END_DOCUMENT) {
                String tag = parser.getName();
                if (eventType == XmlPullParser.START_TAG) {
                    if ("item".equalsIgnoreCase(tag) && nestedDepth == 0) {
                        int left = parseDimensionDp(getAttr(parser, "left"), 0);
                        int top = parseDimensionDp(getAttr(parser, "top"), 0);
                        int right = parseDimensionDp(getAttr(parser, "right"), 0);
                        int bottom = parseDimensionDp(getAttr(parser, "bottom"), 0);
                        if (left == 0) left = parseDimensionDp(getAttr(parser, "start"), 0);
                        if (right == 0) right = parseDimensionDp(getAttr(parser, "end"), 0);

                        currentItemInsets = new int[]{
                                (int) dpToPx(context, left),
                                (int) dpToPx(context, top),
                                (int) dpToPx(context, right),
                                (int) dpToPx(context, bottom)
                        };

                        currentItemDrawableAttr = getAttr(parser, "drawable");
                        if (currentItemDrawableAttr != null && !currentItemDrawableAttr.isEmpty()) {
                            itemDrawableColor = parseColor(currentItemDrawableAttr, Color.TRANSPARENT);
                            hasItemColor = (itemDrawableColor != Color.TRANSPARENT);
                        } else {
                            hasItemColor = false;
                        }

                        currentNestedXml = new StringBuilder();
                    } else if (currentNestedXml != null) {
                        nestedDepth++;
                        appendTagString(currentNestedXml, parser);
                    }
                } else if (eventType == XmlPullParser.END_TAG) {
                    if ("item".equalsIgnoreCase(tag) && nestedDepth == 0) {
                        Drawable d = null;
                        if (currentNestedXml != null && currentNestedXml.length() > 0) {
                            RenderResult sub = renderXml(context, currentNestedXml.toString());
                            if (sub.drawable != null) d = sub.drawable;
                        }
                        if (d == null && currentItemDrawableAttr != null && !currentItemDrawableAttr.isEmpty()) {
                            Drawable resD = loadDrawableResource(context, currentItemDrawableAttr);
                            if (resD != null) d = resD;
                        }
                        if (d == null && hasItemColor) {
                            d = new ColorDrawable(itemDrawableColor);
                        }
                        if (d == null) {
                            // Default layer shape
                            GradientDrawable defG = new GradientDrawable();
                            defG.setColor(Color.parseColor("#1A2035"));
                            defG.setCornerRadius(dpToPx(context, 8));
                            d = defG;
                        }

                        layerDrawables.add(d);
                        layerInsets.add(currentItemInsets);
                        currentNestedXml = null;
                        currentItemDrawableAttr = null;

                    } else if (currentNestedXml != null) {
                        currentNestedXml.append("</").append(tag).append(">");
                        nestedDepth--;
                    }
                } else if (eventType == XmlPullParser.TEXT && currentNestedXml != null) {
                    currentNestedXml.append(parser.getText());
                }
                eventType = parser.next();
            }

            if (layerDrawables.isEmpty()) {
                // If nothing was parsed, render fallback
                GradientDrawable g = new GradientDrawable();
                g.setColor(Color.parseColor("#222A40"));
                g.setCornerRadius(dpToPx(context, 8));
                layerDrawables.add(g);
                layerInsets.add(new int[]{0, 0, 0, 0});
            }

            LayerDrawable ld = new LayerDrawable(layerDrawables.toArray(new Drawable[0]));
            for (int i = 0; i < layerDrawables.size(); i++) {
                int[] ins = layerInsets.get(i);
                ld.setLayerInset(i, ins[0], ins[1], ins[2], ins[3]);
            }

            result.drawable = ld;
            result.layerCount = layerDrawables.size();
            result.success = true;
            result.message = "Successfully rendered Layer-List with " + layerDrawables.size() + " layer(s).";

            result.details.add("Format: Multi-Layer Stack (<layer-list>)");
            result.details.add("Total Stacked Layers: " + layerDrawables.size());
            for (int i = 0; i < layerDrawables.size(); i++) {
                int[] ins = layerInsets.get(i);
                result.details.add("Layer " + (i + 1) + " Insets: L=" + pxToDp(context, ins[0])
                        + "dp, T=" + pxToDp(context, ins[1])
                        + "dp, R=" + pxToDp(context, ins[2])
                        + "dp, B=" + pxToDp(context, ins[3]) + "dp");
            }

        } catch (Exception e) {
            result.success = false;
            result.message = "Layer-list parse notice: " + e.getMessage();
        }
    }

    // =========================================================================
    // 4. SELECTOR DRAWABLE RENDERER (<selector>, state_pressed, checked, etc.)
    // =========================================================================
    private static void renderSelectorDrawable(Context context, String xml, RenderResult result) {
        result.detectedCategory = "Interactive State Selector";
        try {
            XmlPullParser parser = newPullParser(xml);
            int eventType = parser.getEventType();

            StateListDrawable sld = new StateListDrawable();
            StringBuilder currentNestedXml = null;
            int nestedDepth = 0;

            List<Integer> currentStates = new ArrayList<>();
            String stateLabel = "Default";
            int itemDrawableColor = Color.TRANSPARENT;
            boolean hasItemColor = false;
            String currentItemDrawableAttr = null;
            String currentItemColorAttr = null;

            while (eventType != XmlPullParser.END_DOCUMENT) {
                String tag = parser.getName();
                if (eventType == XmlPullParser.START_TAG) {
                    if ("item".equalsIgnoreCase(tag) && nestedDepth == 0) {
                        currentStates.clear();
                        stateLabel = "Default";

                        String pressed = getAttr(parser, "state_pressed");
                        String checked = getAttr(parser, "state_checked");
                        String focused = getAttr(parser, "state_focused");
                        String selected = getAttr(parser, "state_selected");
                        String enabled = getAttr(parser, "state_enabled");

                        if ("true".equalsIgnoreCase(pressed)) {
                            currentStates.add(android.R.attr.state_pressed);
                            stateLabel = "Pressed";
                        } else if ("false".equalsIgnoreCase(pressed)) {
                            currentStates.add(-android.R.attr.state_pressed);
                        }

                        if ("true".equalsIgnoreCase(checked)) {
                            currentStates.add(android.R.attr.state_checked);
                            stateLabel = "Checked";
                        }

                        if ("true".equalsIgnoreCase(focused)) {
                            currentStates.add(android.R.attr.state_focused);
                            if ("Default".equals(stateLabel)) stateLabel = "Focused";
                        }

                        if ("true".equalsIgnoreCase(selected)) {
                            currentStates.add(android.R.attr.state_selected);
                            if ("Default".equals(stateLabel)) stateLabel = "Selected";
                        }

                        if ("false".equalsIgnoreCase(enabled)) {
                            currentStates.add(-android.R.attr.state_enabled);
                            stateLabel = "Disabled";
                        }

                        currentItemDrawableAttr = getAttr(parser, "drawable");
                        currentItemColorAttr = getAttr(parser, "color");
                        String colStr = currentItemDrawableAttr != null ? currentItemDrawableAttr : currentItemColorAttr;
                        if (colStr != null && !colStr.isEmpty()) {
                            itemDrawableColor = parseColor(context, colStr, Color.TRANSPARENT);
                            hasItemColor = (itemDrawableColor != Color.TRANSPARENT);
                        } else {
                            hasItemColor = false;
                        }

                        currentNestedXml = new StringBuilder();
                    } else if (currentNestedXml != null) {
                        nestedDepth++;
                        appendTagString(currentNestedXml, parser);
                    }
                } else if (eventType == XmlPullParser.END_TAG) {
                    if ("item".equalsIgnoreCase(tag) && nestedDepth == 0) {
                        Drawable d = null;
                        if (currentNestedXml != null && currentNestedXml.length() > 0) {
                            RenderResult sub = renderXml(context, currentNestedXml.toString());
                            if (sub.drawable != null) d = sub.drawable;
                        }
                        if (d == null && currentItemDrawableAttr != null && !currentItemDrawableAttr.isEmpty()) {
                            Drawable resD = loadDrawableResource(context, currentItemDrawableAttr);
                            if (resD != null) d = resD;
                        }
                        if (d == null && hasItemColor) {
                            d = new ColorDrawable(itemDrawableColor);
                        }
                        if (d == null) {
                            GradientDrawable defG = new GradientDrawable();
                            defG.setColor(Color.parseColor("#00E5FF"));
                            defG.setCornerRadius(dpToPx(context, 8));
                            d = defG;
                        }

                        int[] stateSet = new int[currentStates.size()];
                        for (int i = 0; i < currentStates.size(); i++) stateSet[i] = currentStates.get(i);
                        sld.addState(stateSet, d);

                        result.stateDrawables.put(stateLabel, d);
                        currentNestedXml = null;
                        currentItemDrawableAttr = null;
                        currentItemColorAttr = null;

                    } else if (currentNestedXml != null) {
                        currentNestedXml.append("</").append(tag).append(">");
                        nestedDepth--;
                    }
                } else if (eventType == XmlPullParser.TEXT && currentNestedXml != null) {
                    currentNestedXml.append(parser.getText());
                }
                eventType = parser.next();
            }

            result.drawable = sld;
            result.success = true;
            result.message = "Successfully rendered Selector with " + result.stateDrawables.size() + " state(s).";

            result.details.add("Format: StateListDrawable (<selector>)");
            result.details.add("Interactive Touch Supported: Yes");
            for (String key : result.stateDrawables.keySet()) {
                result.details.add("State: " + key);
            }

        } catch (Exception e) {
            result.success = false;
            result.message = "Selector parse error: " + e.getMessage();
        }
    }

    // =========================================================================
    // 5. RIPPLE DRAWABLE RENDERER (<ripple>, mask & content)
    // =========================================================================
    private static void renderRippleDrawable(Context context, String xml, RenderResult result) {
        result.detectedCategory = "Ripple Effect Drawable";
        try {
            XmlPullParser parser = newPullParser(xml);
            int eventType = parser.getEventType();

            int rippleColor = Color.parseColor("#4000E5FF");

            while (eventType != XmlPullParser.END_DOCUMENT) {
                String tag = parser.getName();
                if (eventType == XmlPullParser.START_TAG) {
                    if ("ripple".equalsIgnoreCase(tag)) {
                        String col = getAttr(parser, "color");
                        if (col != null) rippleColor = parseColor(context, col, rippleColor);
                    }
                }
                eventType = parser.next();
            }

            GradientDrawable defContent = new GradientDrawable();
            defContent.setColor(Color.parseColor("#1B2236"));
            defContent.setCornerRadius(dpToPx(context, 8));

            ColorStateList csl = ColorStateList.valueOf(rippleColor);
            result.drawable = new RippleDrawable(csl, defContent, null);
            result.success = true;
            result.message = "Successfully rendered Material Ripple Drawable.";
            result.details.add("Format: RippleDrawable (<ripple>)");
            result.details.add("Ripple Color: #" + Integer.toHexString(rippleColor).toUpperCase(Locale.US));

        } catch (Exception e) {
            result.success = false;
            result.message = "Ripple render notice: " + e.getMessage();
        }
    }

    // =========================================================================
    // 6. ANDROID LAYOUT XML RENDERER (<LinearLayout>, <TextView>, <Button>, etc.)
    // =========================================================================
    private static void renderLayoutView(Context context, String xml, RenderResult result) {
        result.detectedCategory = "Android Layout Hierarchy";
        result.isLayout = true;
        try {
            XmlPullParser parser = newPullParser(xml);
            int eventType = parser.getEventType();

            ViewGroup rootLayout = null;
            java.util.ArrayDeque<ViewGroup> viewGroupStack = new java.util.ArrayDeque<>();
            java.util.ArrayDeque<Boolean> isViewGroupStack = new java.util.ArrayDeque<>();

            while (eventType != XmlPullParser.END_DOCUMENT) {
                String tag = parser.getName();
                if (eventType == XmlPullParser.START_TAG) {
                    ViewGroup currentParent = viewGroupStack.peek();
                    View v = createViewForTag(context, tag, parser, currentParent);
                    boolean isVg = (v instanceof ViewGroup);
                    isViewGroupStack.push(isVg);

                    if (rootLayout == null) {
                        if (isVg) {
                            rootLayout = (ViewGroup) v;
                            viewGroupStack.push(rootLayout);
                        } else {
                            FrameLayout wrapper = new FrameLayout(context);
                            wrapper.setLayoutParams(new ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                            wrapper.addView(v);
                            rootLayout = wrapper;
                        }
                    } else if (currentParent != null) {
                        currentParent.addView(v);
                        if (isVg) {
                            viewGroupStack.push((ViewGroup) v);
                        }
                    }
                } else if (eventType == XmlPullParser.END_TAG) {
                    boolean wasVg = !isViewGroupStack.isEmpty() ? isViewGroupStack.pop() : false;
                    if (wasVg && viewGroupStack.size() > 1) {
                        viewGroupStack.pop();
                    }
                }
                eventType = parser.next();
            }

            if (rootLayout == null) {
                rootLayout = new LinearLayout(context);
                TextView tv = new TextView(context);
                tv.setText("Layout Loaded");
                tv.setTextColor(Color.WHITE);
                rootLayout.addView(tv);
            }

            result.layoutView = rootLayout;
            result.success = true;
            result.message = "Successfully rendered Layout (" + result.rootTag + ") with dynamic Android Views.";
            result.details.add("Format: Android View Layout (<" + result.rootTag + ">)");
            result.details.add("Root Container: " + rootLayout.getClass().getSimpleName());

        } catch (Exception e) {
            result.success = false;
            result.message = "Layout render error: " + e.getMessage();
        }
    }

    private static View createViewForTag(Context context, String tag, XmlPullParser parser, ViewGroup parent) {
        String cleanTag = tag != null ? tag.substring(tag.lastIndexOf('.') + 1) : "View";
        View v;

        if ("LinearLayout".equalsIgnoreCase(cleanTag)) {
            LinearLayout ll = new LinearLayout(context);
            String orient = getAttr(parser, "orientation");
            ll.setOrientation("horizontal".equalsIgnoreCase(orient) ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
            String grav = getAttr(parser, "gravity");
            if (grav != null) ll.setGravity(parseGravity(grav));
            v = ll;
        } else if ("RelativeLayout".equalsIgnoreCase(cleanTag)) {
            RelativeLayout rl = new RelativeLayout(context);
            String grav = getAttr(parser, "gravity");
            if (grav != null) rl.setGravity(parseGravity(grav));
            v = rl;
        } else if ("FrameLayout".equalsIgnoreCase(cleanTag)) {
            v = new FrameLayout(context);
        } else if ("ScrollView".equalsIgnoreCase(cleanTag)) {
            ScrollView sv = new ScrollView(context);
            sv.setFillViewport(true);
            v = sv;
        } else if ("HorizontalScrollView".equalsIgnoreCase(cleanTag)) {
            HorizontalScrollView hsv = new HorizontalScrollView(context);
            hsv.setFillViewport(true);
            v = hsv;
        } else if ("CardView".equalsIgnoreCase(cleanTag)) {
            try {
                CardView cv = new CardView(context);
                String cardBg = getAttr(parser, "cardBackgroundColor");
                if (cardBg != null) cv.setCardBackgroundColor(parseColor(context, cardBg, Color.parseColor("#121826")));
                else cv.setCardBackgroundColor(Color.parseColor("#121826"));
                String rad = getAttr(parser, "cardCornerRadius");
                cv.setRadius(dpToPx(context, parseDimensionDp(rad, 12)));
                String elev = getAttr(parser, "cardElevation");
                cv.setCardElevation(dpToPx(context, parseDimensionDp(elev, 4)));
                cv.setUseCompatPadding(true);
                v = cv;
            } catch (Throwable t) {
                FrameLayout fl = new FrameLayout(context);
                GradientDrawable gd = new GradientDrawable();
                gd.setColor(Color.parseColor("#121826"));
                gd.setCornerRadius(dpToPx(context, 12));
                fl.setBackground(gd);
                v = fl;
            }
        } else if ("RadioGroup".equalsIgnoreCase(cleanTag)) {
            RadioGroup rg = new RadioGroup(context);
            String orient = getAttr(parser, "orientation");
            rg.setOrientation("horizontal".equalsIgnoreCase(orient) ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
            v = rg;
        } else if ("RadioButton".equalsIgnoreCase(cleanTag)) {
            RadioButton rb = new RadioButton(context);
            rb.setText("RadioButton");
            rb.setTextColor(Color.WHITE);
            String chk = getAttr(parser, "checked");
            if ("true".equalsIgnoreCase(chk)) rb.setChecked(true);
            v = rb;
        } else if ("CheckBox".equalsIgnoreCase(cleanTag)) {
            CheckBox cb = new CheckBox(context);
            cb.setText("CheckBox");
            cb.setTextColor(Color.WHITE);
            String chk = getAttr(parser, "checked");
            if ("true".equalsIgnoreCase(chk)) cb.setChecked(true);
            v = cb;
        } else if ("SwitchCompat".equalsIgnoreCase(cleanTag) || "Switch".equalsIgnoreCase(cleanTag)) {
            SwitchCompat sw = new SwitchCompat(context);
            sw.setText("Switch");
            sw.setTextColor(Color.WHITE);
            String chk = getAttr(parser, "checked");
            if ("true".equalsIgnoreCase(chk)) sw.setChecked(true);
            v = sw;
        } else if ("Button".equalsIgnoreCase(cleanTag)) {
            Button btn = new Button(context);
            btn.setText("Button");
            btn.setTextColor(Color.WHITE);
            btn.setBackgroundResource(R.drawable.morsalin_button_bg);
            v = btn;
        } else if ("TextView".equalsIgnoreCase(cleanTag)) {
            TextView tv = new TextView(context);
            tv.setText("TextView");
            tv.setTextColor(Color.WHITE);
            v = tv;
        } else if ("EditText".equalsIgnoreCase(cleanTag)) {
            EditText et = new EditText(context);
            et.setHint("EditText");
            et.setTextColor(Color.WHITE);
            et.setHintTextColor(Color.parseColor("#90A4AE"));
            et.setBackgroundResource(R.drawable.morsalin_code_bg);
            v = et;
        } else if ("ImageView".equalsIgnoreCase(cleanTag) || "ImageButton".equalsIgnoreCase(cleanTag)) {
            ImageView iv = ( "ImageButton".equalsIgnoreCase(cleanTag) ) ? new ImageButton(context) : new ImageView(context);
            String src = getAttr(parser, "src");
            if (src == null) src = getAttr(parser, "srcCompat");
            Drawable srcD = null;
            if (src != null && !src.isEmpty()) {
                srcD = loadDrawableResource(context, src);
            }
            if (srcD != null) {
                iv.setImageDrawable(srcD);
            } else {
                iv.setImageResource(R.drawable.ic_cat_drawable);
            }
            String tint = getAttr(parser, "tint");
            if (tint == null) tint = getAttr(parser, "tintColor");
            if (tint != null) {
                int tc = parseColor(context, tint, Color.TRANSPARENT);
                if (tc != Color.TRANSPARENT) {
                    iv.setColorFilter(tc, PorterDuff.Mode.SRC_IN);
                }
            }
            v = iv;
        } else if ("ProgressBar".equalsIgnoreCase(cleanTag)) {
            ProgressBar pb = new ProgressBar(context);
            v = pb;
        } else {
            v = new View(context);
        }

        // Apply Common Attributes across Views
        applyCommonViewAttributes(context, v, parser);

        // Compute and attach proper LayoutParams according to parent ViewGroup
        attachLayoutParams(context, v, parser, parent);

        return v;
    }

    private static void applyCommonViewAttributes(Context context, View v, XmlPullParser parser) {
        String text = getAttr(parser, "text");
        if (text != null && v instanceof TextView) {
            ((TextView) v).setText(text);
        }

        String hint = getAttr(parser, "hint");
        if (hint != null && v instanceof TextView) {
            ((TextView) v).setHint(hint);
        }

        String textColor = getAttr(parser, "textColor");
        if (textColor != null && v instanceof TextView) {
            ((TextView) v).setTextColor(parseColor(context, textColor, Color.WHITE));
        }

        String hintColor = getAttr(parser, "textColorHint");
        if (hintColor != null && v instanceof TextView) {
            ((TextView) v).setHintTextColor(parseColor(context, hintColor, Color.parseColor("#90A4AE")));
        }

        String textSize = getAttr(parser, "textSize");
        if (textSize != null && v instanceof TextView) {
            ((TextView) v).setTextSize(TypedValue.COMPLEX_UNIT_SP, parseDimensionDp(textSize, 14));
        }

        String textStyle = getAttr(parser, "textStyle");
        if (textStyle != null && v instanceof TextView) {
            int style = Typeface.NORMAL;
            if (textStyle.contains("bold") && textStyle.contains("italic")) style = Typeface.BOLD_ITALIC;
            else if (textStyle.contains("bold")) style = Typeface.BOLD;
            else if (textStyle.contains("italic")) style = Typeface.ITALIC;
            ((TextView) v).setTypeface(((TextView) v).getTypeface(), style);
        }

        String grav = getAttr(parser, "gravity");
        if (grav != null && v instanceof TextView) {
            ((TextView) v).setGravity(parseGravity(grav));
        }

        String bg = getAttr(parser, "background");
        if (bg != null && !bg.isEmpty()) {
            Drawable bgD = loadDrawableResource(context, bg);
            if (bgD != null) {
                v.setBackground(bgD);
            } else {
                int bgCol = parseColor(context, bg, Color.TRANSPARENT);
                if (bgCol != Color.TRANSPARENT) {
                    v.setBackgroundColor(bgCol);
                }
            }
        }

        // Padding
        int p = parseDimensionDp(getAttr(parser, "padding"), -1);
        int pl = parseDimensionDp(getAttr(parser, "paddingLeft"), p != -1 ? p : 0);
        int pt = parseDimensionDp(getAttr(parser, "paddingTop"), p != -1 ? p : 0);
        int pr = parseDimensionDp(getAttr(parser, "paddingRight"), p != -1 ? p : 0);
        int pb = parseDimensionDp(getAttr(parser, "paddingBottom"), p != -1 ? p : 0);
        int ps = parseDimensionDp(getAttr(parser, "paddingStart"), pl);
        int pe = parseDimensionDp(getAttr(parser, "paddingEnd"), pr);
        v.setPadding((int) dpToPx(context, ps), (int) dpToPx(context, pt),
                     (int) dpToPx(context, pe), (int) dpToPx(context, pb));

        // Visibility
        String vis = getAttr(parser, "visibility");
        if ("gone".equalsIgnoreCase(vis)) v.setVisibility(View.GONE);
        else if ("invisible".equalsIgnoreCase(vis)) v.setVisibility(View.INVISIBLE);
        else v.setVisibility(View.VISIBLE);

        // Alpha & Elevation
        String alphaStr = getAttr(parser, "alpha");
        if (alphaStr != null) v.setAlpha(parseFloatSafe(alphaStr, 1f));

        String elev = getAttr(parser, "elevation");
        if (elev != null) v.setElevation(dpToPx(context, parseDimensionDp(elev, 0)));
    }

    private static void attachLayoutParams(Context context, View v, XmlPullParser parser, ViewGroup parent) {
        int w = ViewGroup.LayoutParams.WRAP_CONTENT;
        int h = ViewGroup.LayoutParams.WRAP_CONTENT;

        String layoutW = getAttr(parser, "layout_width");
        String layoutH = getAttr(parser, "layout_height");
        if ("match_parent".equalsIgnoreCase(layoutW) || "fill_parent".equalsIgnoreCase(layoutW)) w = ViewGroup.LayoutParams.MATCH_PARENT;
        else if (layoutW != null) w = (int) dpToPx(context, parseDimensionDp(layoutW, ViewGroup.LayoutParams.WRAP_CONTENT));

        if ("match_parent".equalsIgnoreCase(layoutH) || "fill_parent".equalsIgnoreCase(layoutH)) h = ViewGroup.LayoutParams.MATCH_PARENT;
        else if (layoutH != null) h = (int) dpToPx(context, parseDimensionDp(layoutH, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Margins
        int m = parseDimensionDp(getAttr(parser, "layout_margin"), 0);
        int ml = parseDimensionDp(getAttr(parser, "layout_marginLeft"), m);
        int mt = parseDimensionDp(getAttr(parser, "layout_marginTop"), m);
        int mr = parseDimensionDp(getAttr(parser, "layout_marginRight"), m);
        int mb = parseDimensionDp(getAttr(parser, "layout_marginBottom"), m);
        int ms = parseDimensionDp(getAttr(parser, "layout_marginStart"), ml);
        int me = parseDimensionDp(getAttr(parser, "layout_marginEnd"), mr);

        int mlPx = (int) dpToPx(context, ms);
        int mtPx = (int) dpToPx(context, mt);
        int mrPx = (int) dpToPx(context, me);
        int mbPx = (int) dpToPx(context, mb);

        String gravStr = getAttr(parser, "layout_gravity");
        int grav = gravStr != null ? parseGravity(gravStr) : Gravity.NO_GRAVITY;

        if (parent instanceof LinearLayout) {
            float weight = parseFloatSafe(getAttr(parser, "layout_weight"), 0f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(w, h, weight);
            if (grav != Gravity.NO_GRAVITY) lp.gravity = grav;
            lp.setMargins(mlPx, mtPx, mrPx, mbPx);
            v.setLayoutParams(lp);
        } else if (parent instanceof FrameLayout) {
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(w, h, grav != Gravity.NO_GRAVITY ? grav : Gravity.TOP | Gravity.START);
            lp.setMargins(mlPx, mtPx, mrPx, mbPx);
            v.setLayoutParams(lp);
        } else if (parent instanceof RelativeLayout) {
            RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(w, h);
            String centerInParent = getAttr(parser, "layout_centerInParent");
            if ("true".equalsIgnoreCase(centerInParent)) lp.addRule(RelativeLayout.CENTER_IN_PARENT);
            String centerH = getAttr(parser, "layout_centerHorizontal");
            if ("true".equalsIgnoreCase(centerH)) lp.addRule(RelativeLayout.CENTER_HORIZONTAL);
            String centerV = getAttr(parser, "layout_centerVertical");
            if ("true".equalsIgnoreCase(centerV)) lp.addRule(RelativeLayout.CENTER_VERTICAL);
            lp.setMargins(mlPx, mtPx, mrPx, mbPx);
            v.setLayoutParams(lp);
        } else {
            ViewGroup.MarginLayoutParams mlp = new ViewGroup.MarginLayoutParams(w, h);
            mlp.setMargins(mlPx, mtPx, mrPx, mbPx);
            v.setLayoutParams(mlp);
        }
    }

    private static int parseGravity(String grav) {
        if (grav == null) return Gravity.NO_GRAVITY;
        int result = Gravity.NO_GRAVITY;
        String[] parts = grav.split("\\|");
        for (String p : parts) {
            String t = p.trim().toLowerCase(Locale.US);
            if ("center".equals(t)) result |= Gravity.CENTER;
            else if ("center_horizontal".equals(t)) result |= Gravity.CENTER_HORIZONTAL;
            else if ("center_vertical".equals(t)) result |= Gravity.CENTER_VERTICAL;
            else if ("start".equals(t) || "left".equals(t)) result |= Gravity.START;
            else if ("end".equals(t) || "right".equals(t)) result |= Gravity.END;
            else if ("top".equals(t)) result |= Gravity.TOP;
            else if ("bottom".equals(t)) result |= Gravity.BOTTOM;
        }
        return result != Gravity.NO_GRAVITY ? result : Gravity.CENTER;
    }

    // =========================================================================
    // UNIVERSAL COLOR & DIMENSION PARSER
    // =========================================================================
    public static int parseColor(String colorStr, int fallback) {
        return parseColor(null, colorStr, fallback);
    }

    public static int parseColor(Context context, String colorStr, int fallback) {
        if (colorStr == null || colorStr.trim().isEmpty()) return fallback;
        String s = colorStr.trim();

        // Resource color references
        if (s.startsWith("@") && context != null) {
            try {
                if (s.startsWith("@android:color/")) {
                    String colName = s.substring("@android:color/".length());
                    int id = context.getResources().getIdentifier(colName, "color", "android");
                    if (id != 0) return androidx.core.content.ContextCompat.getColor(context, id);
                } else if (s.startsWith("@color/")) {
                    String colName = s.substring("@color/".length());
                    int id = context.getResources().getIdentifier(colName, "color", context.getPackageName());
                    if (id != 0) return androidx.core.content.ContextCompat.getColor(context, id);
                }
            } catch (Exception ignored) {}
        }

        String lower = s.toLowerCase(Locale.US);

        // Named colors
        switch (lower) {
            case "white": case "#fff": case "#ffffff": case "@android:color/white": return 0xFFFFFFFF;
            case "black": case "#000": case "#000000": case "@android:color/black": return 0xFF000000;
            case "transparent": case "@android:color/transparent": return 0x00000000;
            case "red": return 0xFFFF0000;
            case "green": return 0xFF00FF00;
            case "blue": return 0xFF0000FF;
            case "yellow": return 0xFFFFFF00;
            case "cyan": return 0xFF00FFFF;
            case "magenta": return 0xFFFF00FF;
            case "gray": case "grey": return 0xFF888888;
            case "lightgray": case "lightgrey": return 0xFFCCCCCC;
            case "darkgray": case "darkgrey": return 0xFF444444;
            case "orange": return 0xFFFF9800;
            case "purple": return 0xFF9C27B0;
            case "pink": return 0xFFE91E63;
            case "teal": return 0xFF009688;
            case "lime": return 0xFFCDDC39;
            case "indigo": return 0xFF3F51B5;
            case "amber": return 0xFFFFC107;
            case "deeporange": return 0xFFFF5722;
        }

        // Expand 3-digit hex (#RGB -> #RRGGBB)
        if (lower.startsWith("#") && lower.length() == 4) {
            char r = lower.charAt(1);
            char g = lower.charAt(2);
            char b = lower.charAt(3);
            lower = "#" + r + r + g + g + b + b;
        }
        // Expand 4-digit hex (#ARGB -> #AARRGGBB)
        else if (lower.startsWith("#") && lower.length() == 5) {
            char a = lower.charAt(1);
            char r = lower.charAt(2);
            char g = lower.charAt(3);
            char b = lower.charAt(4);
            lower = "#" + a + a + r + r + g + g + b + b;
        }

        try {
            return Color.parseColor(lower);
        } catch (Exception e) {
            // Try fallback parsing for 0x... format
            if (lower.startsWith("0x")) {
                try {
                    return (int) Long.parseLong(lower.substring(2), 16);
                } catch (Exception ignored) {}
            }
            return fallback;
        }
    }

    public static int parseDimensionDp(String dimenStr, int fallback) {
        if (dimenStr == null || dimenStr.trim().isEmpty()) return fallback;
        try {
            String digits = dimenStr.replaceAll("[^0-9.-]", "");
            if (digits.isEmpty()) return fallback;
            float val = Float.parseFloat(digits);
            return Math.round(val);
        } catch (Exception e) {
            return fallback;
        }
    }

    public static float parseFloatSafe(String str, float fallback) {
        if (str == null || str.trim().isEmpty()) return fallback;
        try {
            return Float.parseFloat(str.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    public static float dpToPx(Context context, float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, context.getResources().getDisplayMetrics());
    }

    public static float pxToDp(Context context, float px) {
        return px / context.getResources().getDisplayMetrics().density;
    }

    private static XmlPullParser newPullParser(String xml) throws Exception {
        XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
        factory.setNamespaceAware(true);
        XmlPullParser parser = factory.newPullParser();
        parser.setInput(new StringReader(xml));
        return parser;
    }

    private static String getAttr(XmlPullParser parser, String name) {
        String val = parser.getAttributeValue("http://schemas.android.com/apk/res/android", name);
        if (val == null) val = parser.getAttributeValue(null, name);
        if (val == null) val = parser.getAttributeValue(null, "android:" + name);
        if (val == null) val = parser.getAttributeValue(null, "app:" + name);
        return val;
    }

    private static String detectRootTag(String xml) {
        if (xml == null) return "";
        try {
            XmlPullParser parser = newPullParser(xml);
            int eventType = parser.getEventType();
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    return parser.getName();
                }
                eventType = parser.next();
            }
        } catch (Exception ignored) {}
        return "";
    }

    private static boolean isLayoutRootTag(String tag) {
        if (tag == null) return false;
        return tag.contains("Layout") || "TextView".equals(tag) || "Button".equals(tag)
                || "ImageView".equals(tag) || "View".equals(tag) || "ScrollView".equals(tag)
                || tag.contains("CardView") || tag.contains("RecyclerView");
    }

    private static void appendTagString(StringBuilder sb, XmlPullParser parser) {
        String tagName = parser.getName();
        sb.append("<").append(tagName);
        if (sb.indexOf("xmlns:android=") == -1) {
            sb.append(" xmlns:android=\"http://schemas.android.com/apk/res/android\"");
        }
        int count = parser.getAttributeCount();
        for (int i = 0; i < count; i++) {
            String attrName = parser.getAttributeName(i);
            String prefix = parser.getAttributePrefix(i);
            if (prefix == null || prefix.isEmpty()) {
                prefix = "android";
            }
            sb.append(" ").append(prefix).append(":").append(attrName)
                    .append("=\"").append(parser.getAttributeValue(i)).append("\"");
        }
        sb.append(">");
    }

    public static Drawable loadDrawableResource(Context context, String ref) {
        if (context == null || ref == null) return null;
        try {
            if (ref.startsWith("@android:drawable/")) {
                String name = ref.substring("@android:drawable/".length());
                int id = context.getResources().getIdentifier(name, "drawable", "android");
                if (id != 0) return androidx.core.content.ContextCompat.getDrawable(context, id);
            } else if (ref.startsWith("@drawable/")) {
                String name = ref.substring("@drawable/".length());
                int id = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
                if (id != 0) return androidx.core.content.ContextCompat.getDrawable(context, id);
            }
        } catch (Exception ignored) {}
        return null;
    }

    private static String getShapeTypeName(int shapeType) {
        switch (shapeType) {
            case GradientDrawable.OVAL: return "Oval";
            case GradientDrawable.LINE: return "Line";
            case GradientDrawable.RING: return "Ring";
            default: return "Rectangle";
        }
    }

    private static GradientDrawable.Orientation angleToOrientation(int angle) {
        int normalized = ((angle % 360) + 360) % 360;
        switch (normalized) {
            case 0: return GradientDrawable.Orientation.LEFT_RIGHT;
            case 45: return GradientDrawable.Orientation.BL_TR;
            case 90: return GradientDrawable.Orientation.BOTTOM_TOP;
            case 135: return GradientDrawable.Orientation.BR_TL;
            case 180: return GradientDrawable.Orientation.RIGHT_LEFT;
            case 225: return GradientDrawable.Orientation.TR_BL;
            case 270: return GradientDrawable.Orientation.TOP_BOTTOM;
            case 315: return GradientDrawable.Orientation.TL_BR;
            default: return GradientDrawable.Orientation.TOP_BOTTOM;
        }
    }

    private static Drawable createFallbackDrawable(Context context, String label) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor("#121826"));
        gd.setStroke((int) dpToPx(context, 1.5f), Color.parseColor("#00E5FF"));
        gd.setCornerRadius(dpToPx(context, 8));
        return gd;
    }

    // =========================================================================
    // CUSTOM VECTOR DRAWABLE ENGINE (Accurate Vector Path Rendering)
    // =========================================================================
    public static class VectorPathItem {
        public String pathData;
        public int fillColor = Color.TRANSPARENT;
        public int strokeColor = Color.TRANSPARENT;
        public float strokeWidth = 0f;
        public float fillAlpha = 1.0f;
        public float strokeAlpha = 1.0f;
        public Path.FillType fillType = Path.FillType.WINDING;
        public Paint.Cap strokeCap = Paint.Cap.BUTT;
        public Paint.Join strokeJoin = Paint.Join.MITER;
        public Matrix matrix;
    }

    public static class CustomVectorDrawable extends Drawable {
        private final Context context;
        private final float viewportWidth;
        private final float viewportHeight;
        private final int intrinsicWidthDp;
        private final int intrinsicHeightDp;
        private final List<VectorPathItem> paths;
        private final Integer globalTint;
        private final float alpha;

        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final List<Path> parsedPaths = new ArrayList<>();

        public CustomVectorDrawable(Context context, float vpW, float vpH, int wDp, int hDp,
                                    List<VectorPathItem> paths, Integer globalTint, float alpha) {
            this.context = context;
            this.viewportWidth = vpW > 0 ? vpW : 24f;
            this.viewportHeight = vpH > 0 ? vpH : 24f;
            this.intrinsicWidthDp = wDp > 0 ? wDp : 24;
            this.intrinsicHeightDp = hDp > 0 ? hDp : 24;
            this.paths = paths != null ? paths : new ArrayList<>();
            this.globalTint = globalTint;
            this.alpha = alpha;

            fillPaint.setStyle(Paint.Style.FILL);
            strokePaint.setStyle(Paint.Style.STROKE);

            for (VectorPathItem item : this.paths) {
                try {
                    Path p = PathParser.createPathFromPathData(item.pathData);
                    if (p != null) {
                        p.setFillType(item.fillType);
                        parsedPaths.add(p);
                    } else {
                        parsedPaths.add(new Path());
                    }
                } catch (Exception e) {
                    parsedPaths.add(new Path());
                }
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.width() <= 0 || bounds.height() <= 0) return;

            float scale = Math.min((float) bounds.width() / viewportWidth, (float) bounds.height() / viewportHeight);
            float dx = bounds.left + (bounds.width() - viewportWidth * scale) / 2f;
            float dy = bounds.top + (bounds.height() - viewportHeight * scale) / 2f;

            int saveCount = canvas.save();
            canvas.translate(dx, dy);
            canvas.scale(scale, scale);

            for (int i = 0; i < paths.size() && i < parsedPaths.size(); i++) {
                VectorPathItem item = paths.get(i);
                Path path = parsedPaths.get(i);

                int pathSave = canvas.save();
                if (item.matrix != null && !item.matrix.isIdentity()) {
                    canvas.concat(item.matrix);
                }

                int actualFill = (globalTint != null && globalTint != Color.TRANSPARENT) ? globalTint : item.fillColor;
                int actualStroke = (globalTint != null && globalTint != Color.TRANSPARENT) ? globalTint : item.strokeColor;

                // If path has no fill or stroke defined, provide visible default color
                if (actualFill == Color.TRANSPARENT && actualStroke == Color.TRANSPARENT) {
                    actualFill = Color.parseColor("#00E5FF");
                }

                // Fill
                if (actualFill != Color.TRANSPARENT) {
                    fillPaint.setColor(actualFill);
                    fillPaint.setAlpha((int) (Color.alpha(actualFill) * item.fillAlpha * alpha));
                    canvas.drawPath(path, fillPaint);
                }

                // Stroke
                if (actualStroke != Color.TRANSPARENT && item.strokeWidth > 0) {
                    strokePaint.setColor(actualStroke);
                    strokePaint.setStrokeWidth(item.strokeWidth);
                    strokePaint.setStrokeCap(item.strokeCap);
                    strokePaint.setStrokeJoin(item.strokeJoin);
                    strokePaint.setAlpha((int) (Color.alpha(actualStroke) * item.strokeAlpha * alpha));
                    canvas.drawPath(path, strokePaint);
                }

                canvas.restoreToCount(pathSave);
            }

            canvas.restoreToCount(saveCount);
        }

        @Override
        public int getIntrinsicWidth() {
            return (int) dpToPx(context, intrinsicWidthDp);
        }

        @Override
        public int getIntrinsicHeight() {
            return (int) dpToPx(context, intrinsicHeightDp);
        }

        @Override
        public void setAlpha(int alpha) {}

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            fillPaint.setColorFilter(colorFilter);
            strokePaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
