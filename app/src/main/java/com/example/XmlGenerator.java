package com.example;

import com.example.model.CornersModel;
import com.example.model.GradientModel;
import com.example.model.InsetsModel;
import com.example.model.LayerModel;
import com.example.model.StateModel;
import com.example.model.StrokeModel;

import java.util.List;
import java.util.Map;

public class XmlGenerator {

    private static final String XML_HEADER = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n";
    public static final String BANNER_COMMENT =
            "<!-- ==============================================\n" +
            "= XML Button Designer - Made By Sanny 🇧🇩\n" +
            "============================================== -->\n";
    private static final String NS_ANDROID = "xmlns:android=\"http://schemas.android.com/apk/res/android\"";

    /**
     * Generates a single <shape> XML.
     */
    public static String generateShapeXml(LayerModel layer) {
        StringBuilder sb = new StringBuilder();
        sb.append(XML_HEADER);
        sb.append("<shape ").append(NS_ANDROID).append("\n");
        sb.append("    android:shape=\"").append(layer.getShapeType()).append("\">\n\n");

        appendShapeContent(sb, layer, "    ");

        sb.append("</shape>");
        return sb.toString();
    }

    /**
     * Generates a <layer-list> XML for a list of layers.
     */
    public static String generateLayerListXml(List<LayerModel> layers) {
        StringBuilder sb = new StringBuilder();
        sb.append(XML_HEADER);
        sb.append("<layer-list ").append(NS_ANDROID).append(">\n");

        for (int i = 0; i < layers.size(); i++) {
            LayerModel layer = layers.get(i);
            if (!layer.isEnabled()) continue;

            sb.append("    <item");
            InsetsModel insets = layer.getInsets();
            if (insets != null && insets.hasAnyInset()) {
                if (insets.getLeftDp() != 0) sb.append(" android:left=\"").append(insets.getLeftDp()).append("dp\"");
                if (insets.getTopDp() != 0) sb.append(" android:top=\"").append(insets.getTopDp()).append("dp\"");
                if (insets.getRightDp() != 0) sb.append(" android:right=\"").append(insets.getRightDp()).append("dp\"");
                if (insets.getBottomDp() != 0) sb.append(" android:bottom=\"").append(insets.getBottomDp()).append("dp\"");
            }
            sb.append(">\n");

            sb.append("        <shape android:shape=\"").append(layer.getShapeType()).append("\">\n");
            appendShapeContent(sb, layer, "            ");
            sb.append("        </shape>\n");
            sb.append("    </item>\n");
        }

        sb.append("</layer-list>");
        return sb.toString();
    }

    /**
     * Generates a <selector> XML containing configured states.
     */
    public static String generateSelectorXml(Map<String, StateModel> stateMap) {
        StringBuilder sb = new StringBuilder();
        sb.append(XML_HEADER);
        sb.append(BANNER_COMMENT);
        sb.append("<selector ").append(NS_ANDROID).append(">\n");

        // Specific states must precede the default normal state
        String[] stateKeys = {
            StateModel.STATE_PRESSED,
            StateModel.STATE_CHECKED,
            StateModel.STATE_FOCUSED,
            StateModel.STATE_SELECTED,
            StateModel.STATE_DISABLED
        };

        for (String key : stateKeys) {
            StateModel state = stateMap.get(key);
            if (state != null && state.isActive()) {
                appendSelectorItem(sb, state, getStateAttribute(key));
            }
        }

        // Default Normal State
        StateModel normalState = stateMap.get(StateModel.STATE_NORMAL);
        if (normalState != null && normalState.isActive()) {
            appendSelectorItem(sb, normalState, null);
        }

        sb.append("</selector>");
        return sb.toString();
    }

    /**
     * Generates a Ripple XML (API 21+)
     */
    public static String generateRippleXml(String rippleColor, LayerModel contentLayer, LayerModel maskLayer) {
        StringBuilder sb = new StringBuilder();
        sb.append(XML_HEADER);
        sb.append("<ripple ").append(NS_ANDROID).append("\n");
        sb.append("    android:color=\"").append(rippleColor != null ? rippleColor : "#4000FFFF").append("\">\n");

        if (maskLayer != null) {
            sb.append("    <!-- Mask to bound the ripple -->\n");
            sb.append("    <item android:id=\"@android:id/mask\">\n");
            sb.append("        <shape android:shape=\"").append(maskLayer.getShapeType()).append("\">\n");
            appendShapeContent(sb, maskLayer, "            ");
            sb.append("        </shape>\n");
            sb.append("    </item>\n");
        }

        if (contentLayer != null) {
            sb.append("    <!-- Background content -->\n");
            sb.append("    <item>\n");
            sb.append("        <shape android:shape=\"").append(contentLayer.getShapeType()).append("\">\n");
            appendShapeContent(sb, contentLayer, "            ");
            sb.append("        </shape>\n");
            sb.append("    </item>\n");
        }

        sb.append("</ripple>");
        return sb.toString();
    }

    private static void appendSelectorItem(StringBuilder sb, StateModel state, String stateAttr) {
        sb.append("    <item");
        if (stateAttr != null) {
            sb.append(" ").append(stateAttr);
        }
        sb.append(">\n");

        List<LayerModel> layers = state.getLayers();
        if (layers.size() == 1) {
            LayerModel single = layers.get(0);
            sb.append("        <shape android:shape=\"").append(single.getShapeType()).append("\">\n");
            appendShapeContent(sb, single, "            ");
            sb.append("        </shape>\n");
        } else {
            sb.append("        <layer-list>\n");
            for (LayerModel layer : layers) {
                if (!layer.isEnabled()) continue;
                sb.append("            <item");
                InsetsModel insets = layer.getInsets();
                if (insets != null && insets.hasAnyInset()) {
                    if (insets.getLeftDp() != 0) sb.append(" android:left=\"").append(insets.getLeftDp()).append("dp\"");
                    if (insets.getTopDp() != 0) sb.append(" android:top=\"").append(insets.getTopDp()).append("dp\"");
                    if (insets.getRightDp() != 0) sb.append(" android:right=\"").append(insets.getRightDp()).append("dp\"");
                    if (insets.getBottomDp() != 0) sb.append(" android:bottom=\"").append(insets.getBottomDp()).append("dp\"");
                }
                sb.append(">\n");
                sb.append("                <shape android:shape=\"").append(layer.getShapeType()).append("\">\n");
                appendShapeContent(sb, layer, "                    ");
                sb.append("                </shape>\n");
                sb.append("            </item>\n");
            }
            sb.append("        </layer-list>\n");
        }

        sb.append("    </item>\n\n");
    }

    private static String getStateAttribute(String stateKey) {
        switch (stateKey) {
            case StateModel.STATE_PRESSED:
                return "android:state_pressed=\"true\"";
            case StateModel.STATE_CHECKED:
                return "android:state_checked=\"true\"";
            case StateModel.STATE_FOCUSED:
                return "android:state_focused=\"true\"";
            case StateModel.STATE_SELECTED:
                return "android:state_selected=\"true\"";
            case StateModel.STATE_DISABLED:
                return "android:state_enabled=\"false\"";
            default:
                return null;
        }
    }

    private static void appendShapeContent(StringBuilder sb, LayerModel layer, String indent) {
        // 1. Solid or Gradient
        if (layer.isGradient()) {
            GradientModel g = layer.getGradient();
            sb.append(indent).append("<gradient\n");
            sb.append(indent).append("    android:type=\"").append(g.getType()).append("\"\n");
            sb.append(indent).append("    android:startColor=\"").append(g.getStartColor()).append("\"\n");
            if (g.isUseCenterColor() && g.getCenterColor() != null
                    && !g.getCenterColor().isEmpty() && !g.getCenterColor().equals("#00000000")) {
                sb.append(indent).append("    android:centerColor=\"").append(g.getCenterColor()).append("\"\n");
            }
            sb.append(indent).append("    android:endColor=\"").append(g.getEndColor()).append("\"");

            if (GradientModel.TYPE_LINEAR.equals(g.getType())) {
                sb.append("\n").append(indent).append("    android:angle=\"").append(g.getNormalizedAngle()).append("\"");
            } else if (GradientModel.TYPE_RADIAL.equals(g.getType())) {
                sb.append("\n").append(indent).append("    android:gradientRadius=\"").append(g.getGradientRadiusDp()).append("dp\"");
                sb.append("\n").append(indent).append("    android:centerX=\"").append(String.format(java.util.Locale.US, "%.2f", g.getCenterX())).append("\"");
                sb.append("\n").append(indent).append("    android:centerY=\"").append(String.format(java.util.Locale.US, "%.2f", g.getCenterY())).append("\"");
            } else if (GradientModel.TYPE_SWEEP.equals(g.getType())) {
                sb.append("\n").append(indent).append("    android:centerX=\"").append(String.format(java.util.Locale.US, "%.2f", g.getCenterX())).append("\"");
                sb.append("\n").append(indent).append("    android:centerY=\"").append(String.format(java.util.Locale.US, "%.2f", g.getCenterY())).append("\"");
            }
            sb.append(" />\n");
        } else {
            String color = layer.getSolidColor();
            if (color != null && !color.isEmpty() && !color.equals("#00000000")) {
                sb.append(indent).append("<solid android:color=\"").append(color).append("\" />\n");
            }
        }

        // 2. Corners
        CornersModel corners = layer.getCorners();
        if (corners != null) {
            if (corners.areAllCornersEqual() && corners.getTopLeftDp() > 0) {
                sb.append(indent).append("<corners android:radius=\"").append(corners.getTopLeftDp()).append("dp\" />\n");
            } else if (corners.getTopLeftDp() > 0 || corners.getTopRightDp() > 0
                    || corners.getBottomLeftDp() > 0 || corners.getBottomRightDp() > 0) {
                sb.append(indent).append("<corners\n");
                if (corners.getTopLeftDp() > 0) {
                    sb.append(indent).append("    android:topLeftRadius=\"").append(corners.getTopLeftDp()).append("dp\"\n");
                }
                if (corners.getTopRightDp() > 0) {
                    sb.append(indent).append("    android:topRightRadius=\"").append(corners.getTopRightDp()).append("dp\"\n");
                }
                if (corners.getBottomLeftDp() > 0) {
                    sb.append(indent).append("    android:bottomLeftRadius=\"").append(corners.getBottomLeftDp()).append("dp\"\n");
                }
                if (corners.getBottomRightDp() > 0) {
                    sb.append(indent).append("    android:bottomRightRadius=\"").append(corners.getBottomRightDp()).append("dp\"\n");
                }
                // strip trailing newline if needed
                if (sb.charAt(sb.length() - 1) == '\n') {
                    sb.deleteCharAt(sb.length() - 1);
                }
                sb.append(" />\n");
            }
        }

        // 3. Stroke
        StrokeModel stroke = layer.getStroke();
        if (stroke != null && stroke.getWidthDp() > 0) {
            sb.append(indent).append("<stroke\n");
            sb.append(indent).append("    android:width=\"").append(stroke.getWidthDp()).append("dp\"\n");
            sb.append(indent).append("    android:color=\"").append(stroke.getColor()).append("\"");
            if (stroke.getDashWidthDp() > 0) {
                sb.append("\n").append(indent).append("    android:dashWidth=\"").append(stroke.getDashWidthDp()).append("dp\"");
                sb.append("\n").append(indent).append("    android:dashGap=\"").append(stroke.getDashGapDp()).append("dp\"");
            }
            sb.append(" />\n");
        }
    }
}
