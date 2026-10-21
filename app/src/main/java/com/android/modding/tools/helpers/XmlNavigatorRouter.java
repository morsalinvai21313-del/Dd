package com.android.modding.tools.helpers;

import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.android.modding.tools.activities.CodeEditorActivity;
import com.android.modding.tools.activities.GradientEditorActivity;
import com.android.modding.tools.activities.LayoutXmlEditorActivity;
import com.android.modding.tools.activities.NormalEditorActivity;
import com.android.modding.tools.activities.ThreeDEditorActivity;

public class XmlNavigatorRouter {

    public enum DestinationType {
        NORMAL("Normal XML Creator", NormalEditorActivity.class),
        GRADIENT("Gradient XML Creator", GradientEditorActivity.class),
        THREE_D("3D XML Creator", ThreeDEditorActivity.class),
        ADVANCE("Advance XML Creator", LayoutXmlEditorActivity.class),
        RIPPLE("Ripple XML Creator", NormalEditorActivity.class),
        CODE_STUDIO("Code Studio", CodeEditorActivity.class);

        public final String title;
        public final Class<?> activityClass;

        DestinationType(String title, Class<?> activityClass) {
            this.title = title;
            this.activityClass = activityClass;
        }
    }

    public static DestinationType detectDestination(String rawXml) {
        if (rawXml == null || rawXml.trim().isEmpty()) {
            return DestinationType.NORMAL;
        }
        String clean = UniversalXmlRenderer.sanitizeXml(rawXml).trim();
        String lower = clean.toLowerCase();

        // 1. 3D XML:
        // Has explicit 3D markers or 4 layered items with insets/depth
        int itemCount = countMatches(lower, "<item");
        if (lower.contains("3d") || lower.contains("three_d") || lower.contains("layer 4")
                || (lower.contains("<layer-list") && itemCount >= 4)) {
            return DestinationType.THREE_D;
        }

        // 2. Advance XML Creator (Layout / 3-Layered):
        // Has 3 layers (Layer 2 Base, Layer 1 Face, Layer 3 Overlay) or layout tags
        if (lower.contains("advance") || lower.contains("layout_editor") || lower.contains("bottom base")
                || lower.contains("main face") || lower.contains("top overlay")
                || (lower.contains("<layer-list") && itemCount == 3)
                || lower.contains("<linearlayout") || lower.contains("<relativelayout")
                || lower.contains("<framelayout") || lower.contains("<cardview")
                || lower.contains("<constraintlayout") || lower.contains("<scrollview")) {
            return DestinationType.ADVANCE;
        }

        // 3. Ripple XML:
        if (lower.contains("<ripple")) {
            return DestinationType.RIPPLE;
        }

        // 4. Gradient XML:
        if (lower.contains("<gradient")) {
            return DestinationType.GRADIENT;
        }

        // 5. Vector Drawables or generic layout code:
        if (lower.contains("<vector") || lower.contains("<path") || lower.contains("<animated-vector")) {
            return DestinationType.CODE_STUDIO;
        }

        // 6. Normal XML (default shape / selector):
        return DestinationType.NORMAL;
    }

    private static int countMatches(String str, String sub) {
        if (str == null || sub == null || str.isEmpty() || sub.isEmpty()) return 0;
        int count = 0;
        int idx = 0;
        while ((idx = str.indexOf(sub, idx)) != -1) {
            count++;
            idx += sub.length();
        }
        return count;
    }

    public static void openInTargetCreator(Context context, String xml) {
        if (xml == null || xml.trim().isEmpty()) {
            Toast.makeText(context, "Please paste or choose XML code first.", Toast.LENGTH_SHORT).show();
            return;
        }
        String cleanXml = UniversalXmlRenderer.sanitizeXml(xml);
        DestinationType dest = detectDestination(cleanXml);
        openSpecificCreator(context, dest, cleanXml);
    }

    public static void openSpecificCreator(Context context, DestinationType dest, String cleanXml) {
        if (dest == null) dest = DestinationType.NORMAL;
        Intent intent = new Intent(context, dest.activityClass);
        intent.putExtra("EXTRA_IMPORTED_XML", cleanXml);
        if (dest == DestinationType.RIPPLE) {
            intent.putExtra("EXTRA_MODE_RIPPLE", true);
        }
        if (dest == DestinationType.CODE_STUDIO) {
            intent.putExtra("EXTRA_INITIAL_MODE", CodeEditorActivity.MODE_XML);
        }
        if (context instanceof android.app.Activity) {
            FastNavigator.startActivityFast((android.app.Activity) context, intent);
        } else {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        }
    }
}
