package com.android.modding.tools.activities;

import com.android.modding.tools.R;
import com.android.modding.tools.models.*;
import com.android.modding.tools.generators.*;
import com.android.modding.tools.helpers.*;
import com.android.modding.tools.dialogs.*;
import com.android.modding.tools.activities.*;


import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class PresetsActivity extends AppCompatActivity {

    public static class PresetItem {
        public final String title;
        public final String description;
        public final Class<?> targetActivity;
        public final int[] previewColors;
        public final int previewBorder;
        public final String xmlCode;

        public PresetItem(String title, String description, Class<?> targetActivity,
                          int[] previewColors, int previewBorder, String xmlCode) {
            this.title = title;
            this.description = description;
            this.targetActivity = targetActivity;
            this.previewColors = previewColors;
            this.previewBorder = previewBorder;
            this.xmlCode = xmlCode;
        }
    }

    private RecyclerView recyclerView;
    private final List<PresetItem> presetList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_presets);

        GlobalTouchParticleManager.attach(this);

        findViewById(R.id.btn_back).setOnClickListener(v -> {
            finish();
            TransitionAnimationManager.applyBackward(this);
        });
        recyclerView = findViewById(R.id.recycler_presets);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        initPresets();
        recyclerView.setAdapter(new PresetsAdapter(presetList));
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        TransitionAnimationManager.applyBackward(this);
    }

    private void initPresets() {
        presetList.add(new PresetItem(
                "App Profile Background (Default)",
                "Solid #081A24 base with 8dp rounded corners and 1dp #00E5FF cyan border",
                NormalEditorActivity.class,
                new int[]{Color.parseColor("#ff081a24"), Color.parseColor("#ff081a24")},
                Color.parseColor("#ff00e5ff"),
                "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<shape xmlns:android=\"http://schemas.android.com/apk/res/android\" android:shape=\"rectangle\">\n" +
                "    <solid android:color=\"#ff081a24\" />\n" +
                "    <corners android:radius=\"8dp\" />\n" +
                "    <stroke\n" +
                "        android:width=\"1dp\"\n" +
                "        android:color=\"#ff00e5ff\" />\n" +
                "</shape>"
        ));

        presetList.add(new PresetItem(
                "3D Cyber Button Selector (Default)",
                "Full multi-state selector with pressed, checked, and normal 3D layered gradients",
                ThreeDEditorActivity.class,
                new int[]{Color.parseColor("#ff121817"), Color.parseColor("#66000000")},
                Color.parseColor("#ff02ffff"),
                "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<selector xmlns:android=\"http://schemas.android.com/apk/res/android\">\n" +
                "    <item android:state_pressed=\"true\">\n" +
                "        <layer-list>\n" +
                "            <item android:left=\"7dp\" android:top=\"3dp\" android:right=\"7dp\" android:bottom=\"15dp\">\n" +
                "                <shape><gradient android:startColor=\"#41000000\" android:endColor=\"#41000000\" android:angle=\"90\" android:type=\"linear\" /><corners android:radius=\"4dp\" /></shape>\n" +
                "            </item>\n" +
                "            <item android:left=\"0dp\" android:top=\"0dp\" android:right=\"0dp\" android:bottom=\"4dp\">\n" +
                "                <shape><gradient android:startColor=\"#ffffff00\" android:endColor=\"#ff000000\" android:angle=\"270\" android:type=\"linear\" android:centerColor=\"#ffff0000\" /><corners android:radius=\"4dp\" /><stroke android:width=\"1dp\" android:color=\"#ffff0000\" /></shape>\n" +
                "            </item>\n" +
                "        </layer-list>\n" +
                "    </item>\n" +
                "    <item android:state_checked=\"true\">\n" +
                "        <layer-list>\n" +
                "            <item android:left=\"7dp\" android:top=\"3dp\" android:right=\"7dp\" android:bottom=\"15dp\">\n" +
                "                <shape><gradient android:startColor=\"#77ff7900\" android:endColor=\"#4541ffff\" android:angle=\"90\" android:type=\"linear\" /><corners android:radius=\"4dp\" /></shape>\n" +
                "            </item>\n" +
                "            <item android:left=\"0dp\" android:top=\"0dp\" android:right=\"0dp\" android:bottom=\"4dp\">\n" +
                "                <shape><gradient android:startColor=\"#ff00ff00\" android:endColor=\"#ff3e0000\" android:angle=\"90\" android:type=\"linear\" /><corners android:radius=\"4dp\" /><stroke android:width=\"1dp\" android:color=\"#ff00ff00\" /></shape>\n" +
                "            </item>\n" +
                "        </layer-list>\n" +
                "    </item>\n" +
                "    <item>\n" +
                "        <layer-list>\n" +
                "            <item android:left=\"7dp\" android:top=\"3dp\" android:right=\"7dp\" android:bottom=\"15dp\">\n" +
                "                <shape><gradient android:startColor=\"#13ffffff\" android:endColor=\"#13ffffff\" android:angle=\"90\" android:type=\"linear\" /><corners android:radius=\"4dp\" /></shape>\n" +
                "            </item>\n" +
                "            <item android:left=\"0dp\" android:top=\"0dp\" android:right=\"0dp\" android:bottom=\"4dp\">\n" +
                "                <shape><gradient android:startColor=\"#97000000\" android:endColor=\"#ff121817\" android:angle=\"90\" android:type=\"linear\" /><corners android:radius=\"4dp\" /><stroke android:width=\"1dp\" android:color=\"#ff02ffff\" /></shape>\n" +
                "            </item>\n" +
                "        </layer-list>\n" +
                "    </item>\n" +
                "</selector>"
        ));

        presetList.add(new PresetItem(
                "Neon Cyan Cyber Glow",
                "High-tech futuristic cyan glow with deep dark emerald base",
                ThreeDEditorActivity.class,
                new int[]{Color.parseColor("#00FFFF"), Color.parseColor("#052219")},
                Color.parseColor("#00FFFF"),
                "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<shape xmlns:android=\"http://schemas.android.com/apk/res/android\">\n" +
                "    <gradient\n" +
                "        android:type=\"linear\"\n" +
                "        android:startColor=\"#00FFFF\"\n" +
                "        android:endColor=\"#052219\"\n" +
                "        android:angle=\"270\" />\n" +
                "    <corners android:radius=\"8dp\" />\n" +
                "    <stroke android:width=\"2dp\" android:color=\"#00FFFF\" />\n" +
                "</shape>"
        ));

        presetList.add(new PresetItem(
                "Neon Pink / Magenta Laser",
                "Vibrant synthwave pink-to-purple gradient with electric glow",
                GradientEditorActivity.class,
                new int[]{Color.parseColor("#FF007F"), Color.parseColor("#7928CA")},
                Color.parseColor("#FF007F"),
                "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<shape xmlns:android=\"http://schemas.android.com/apk/res/android\">\n" +
                "    <gradient\n" +
                "        android:type=\"linear\"\n" +
                "        android:startColor=\"#FF007F\"\n" +
                "        android:endColor=\"#7928CA\"\n" +
                "        android:angle=\"270\" />\n" +
                "    <corners android:radius=\"12dp\" />\n" +
                "    <stroke android:width=\"2dp\" android:color=\"#FF007F\" />\n" +
                "</shape>"
        ));

        presetList.add(new PresetItem(
                "3D Layered Gaming Button",
                "Multi-layer depth with bottom shadow inset and top glossy sheen",
                ThreeDEditorActivity.class,
                new int[]{Color.parseColor("#00E676"), Color.parseColor("#004D26")},
                Color.parseColor("#00E676"),
                "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<layer-list xmlns:android=\"http://schemas.android.com/apk/res/android\">\n" +
                "    <item>\n" +
                "        <shape android:shape=\"rectangle\">\n" +
                "            <solid android:color=\"#00E676\" />\n" +
                "            <corners android:radius=\"10dp\" />\n" +
                "        </shape>\n" +
                "    </item>\n" +
                "    <item android:bottom=\"4dp\">\n" +
                "        <shape android:shape=\"rectangle\">\n" +
                "            <gradient\n" +
                "                android:startColor=\"#00FF88\"\n" +
                "                android:endColor=\"#004D26\"\n" +
                "                android:angle=\"270\" />\n" +
                "            <corners android:radius=\"10dp\" />\n" +
                "        </shape>\n" +
                "    </item>\n" +
                "</layer-list>"
        ));

        presetList.add(new PresetItem(
                "Dark Emerald Glass",
                "Deep frosted glassmorphic card with subtle neon border",
                NormalEditorActivity.class,
                new int[]{Color.parseColor("#152C24"), Color.parseColor("#0A1C16")},
                Color.parseColor("#00FFFF"),
                "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<shape xmlns:android=\"http://schemas.android.com/apk/res/android\">\n" +
                "    <solid android:color=\"#B3122A22\" />\n" +
                "    <stroke android:width=\"1dp\" android:color=\"#4D00FFFF\" />\n" +
                "    <corners android:radius=\"16dp\" />\n" +
                "</shape>"
        ));

        presetList.add(new PresetItem(
                "Radial Holographic Core",
                "Centered glowing radial gradient for circular badges and avatars",
                GradientEditorActivity.class,
                new int[]{Color.parseColor("#00FFFF"), Color.parseColor("#020B08")},
                Color.parseColor("#00FFFF"),
                "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<shape xmlns:android=\"http://schemas.android.com/apk/res/android\"\n" +
                "    android:shape=\"oval\">\n" +
                "    <gradient\n" +
                "        android:type=\"radial\"\n" +
                "        android:gradientRadius=\"40dp\"\n" +
                "        android:startColor=\"#00FFFF\"\n" +
                "        android:endColor=\"#020B08\"\n" +
                "        android:centerX=\"0.50\"\n" +
                "        android:centerY=\"0.50\" />\n" +
                "    <stroke android:width=\"2dp\" android:color=\"#00FFFF\" />\n" +
                "</shape>"
        ));

        presetList.add(new PresetItem(
                "Dashed Outline Focus Ring",
                "Neon dashed outline ideal for accessibility focus states and drag targets",
                NormalEditorActivity.class,
                new int[]{Color.parseColor("#020B08"), Color.parseColor("#020B08")},
                Color.parseColor("#00FFFF"),
                "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<shape xmlns:android=\"http://schemas.android.com/apk/res/android\">\n" +
                "    <solid android:color=\"#00000000\" />\n" +
                "    <stroke\n" +
                "        android:width=\"2dp\"\n" +
                "        android:color=\"#00FFFF\"\n" +
                "        android:dashWidth=\"8dp\"\n" +
                "        android:dashGap=\"6dp\" />\n" +
                "    <corners android:radius=\"10dp\" />\n" +
                "</shape>"
        ));
    }

    private class PresetsAdapter extends RecyclerView.Adapter<PresetsAdapter.ViewHolder> {
        private final List<PresetItem> items;

        public PresetsAdapter(List<PresetItem> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_preset_card, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            PresetItem item = items.get(position);
            holder.tvTitle.setText(item.title);
            holder.tvDesc.setText(item.description);

            GradientDrawable gd = new GradientDrawable();
            if (item.previewColors.length > 1) {
                gd.setColors(item.previewColors);
                gd.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
            } else {
                gd.setColor(item.previewColors[0]);
            }
            gd.setCornerRadius(LiveDrawableRenderer.dpToPx(PresetsActivity.this, 6));
            gd.setStroke((int) LiveDrawableRenderer.dpToPx(PresetsActivity.this, 1), item.previewBorder);
            holder.previewPreset.setBackground(gd);

            holder.btnLoad.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(PresetsActivity.this, item.targetActivity);
                    intent.putExtra("EXTRA_IMPORTED_XML", item.xmlCode);
                    startActivity(intent);
                    TransitionAnimationManager.applyForward(PresetsActivity.this);
                } catch (Exception ignored) {}
            });

            holder.btnCopy.setOnClickListener(v -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText("Preset XML", item.xmlCode));
                Toast.makeText(PresetsActivity.this, "Copied preset XML to clipboard!", Toast.LENGTH_SHORT).show();
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvDesc;
            FrameLayout previewPreset;
            Button btnLoad, btnCopy;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tv_preset_title);
                tvDesc = itemView.findViewById(R.id.tv_preset_desc);
                previewPreset = itemView.findViewById(R.id.preview_preset);
                btnLoad = itemView.findViewById(R.id.btn_load_preset);
                btnCopy = itemView.findViewById(R.id.btn_copy_preset_xml);
            }
        }
    }
}
