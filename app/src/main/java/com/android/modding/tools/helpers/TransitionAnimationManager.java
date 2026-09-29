package com.android.modding.tools.helpers;

import com.android.modding.tools.R;
import com.android.modding.tools.models.*;
import com.android.modding.tools.generators.*;
import com.android.modding.tools.helpers.*;
import com.android.modding.tools.dialogs.*;
import com.android.modding.tools.activities.*;


import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

public class TransitionAnimationManager {

    private static final String PREF_NAME = "morsalin_anim_prefs";
    private static final String KEY_SELECTED_ANIM = "selected_anim_id";

    public static class AnimItem {
        public final String id;
        public final String name;
        public final String description;
        public final int enterAnim;
        public final int exitAnim;
        public final int popEnterAnim;
        public final int popExitAnim;

        public AnimItem(String id, String name, String description,
                        int enterAnim, int exitAnim, int popEnterAnim, int popExitAnim) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.enterAnim = enterAnim;
            this.exitAnim = exitAnim;
            this.popEnterAnim = popEnterAnim;
            this.popExitAnim = popExitAnim;
        }
    }

    private static final List<AnimItem> ANIM_LIST = new ArrayList<>();

    static {
        ANIM_LIST.add(new AnimItem(
                "anim_slide_horizontal",
                "1. Slide Horizontal (Classic)",
                "Smooth glide from right with slide back to left",
                R.anim.slide_in_right, R.anim.slide_out_left,
                R.anim.slide_in_left, R.anim.slide_out_right
        ));

        ANIM_LIST.add(new AnimItem(
                "anim_slide_vertical",
                "2. Slide Vertical (Modern Rise)",
                "Rising bottom sheet feel with smooth descent",
                R.anim.anim_slide_up_in, R.anim.anim_slide_up_out,
                R.anim.anim_slide_down_in, R.anim.anim_slide_down_out
        ));

        ANIM_LIST.add(new AnimItem(
                "anim_zoom_fade",
                "3. Fluid Zoom & Fade",
                "Cinematic scale-in with soft alpha transition",
                R.anim.anim_zoom_in, R.anim.anim_zoom_out,
                R.anim.anim_zoom_back_in, R.anim.anim_zoom_back_out
        ));

        ANIM_LIST.add(new AnimItem(
                "anim_bounce_pop",
                "4. Bounce & Pop (Playful)",
                "Bouncy spring pop effect with overshoot curve",
                R.anim.anim_bounce_enter, R.anim.anim_bounce_exit,
                R.anim.anim_bounce_back_enter, R.anim.anim_bounce_back_exit
        ));

        ANIM_LIST.add(new AnimItem(
                "anim_flip_card",
                "5. 3D Card Flip Horizontal",
                "Futuristic 3D axis card rotation transition",
                R.anim.anim_flip_enter, R.anim.anim_flip_exit,
                R.anim.anim_flip_back_enter, R.anim.anim_flip_back_exit
        ));

        ANIM_LIST.add(new AnimItem(
                "anim_diagonal",
                "6. Diagonal Glide",
                "Dynamic corner-to-corner angled sweep",
                R.anim.anim_diag_enter, R.anim.anim_diag_exit,
                R.anim.anim_diag_back_enter, R.anim.anim_diag_back_exit
        ));

        ANIM_LIST.add(new AnimItem(
                "anim_expand_center",
                "7. Elastic Center Expand",
                "Scales smoothly from the focal center outward",
                R.anim.anim_expand_enter, R.anim.anim_expand_exit,
                R.anim.anim_expand_back_enter, R.anim.anim_expand_back_exit
        ));

        ANIM_LIST.add(new AnimItem(
                "anim_rotate_fall",
                "8. Rotate & Cascade",
                "Curved pivot tilt rotation with subtle perspective",
                R.anim.anim_rotate_enter, R.anim.anim_rotate_exit,
                R.anim.anim_rotate_back_enter, R.anim.anim_rotate_back_exit
        ));

        ANIM_LIST.add(new AnimItem(
                "anim_shutter",
                "9. Shutter Split",
                "Vertical aperture slit expansion reveal",
                R.anim.anim_shutter_enter, R.anim.anim_shutter_exit,
                R.anim.anim_shutter_back_enter, R.anim.anim_shutter_back_exit
        ));

        ANIM_LIST.add(new AnimItem(
                "anim_cinema_depth",
                "10. Cinema Depth Parallax",
                "Layered depth parallax with multi-scale depth",
                R.anim.anim_cinema_enter, R.anim.anim_cinema_exit,
                R.anim.anim_cinema_back_enter, R.anim.anim_cinema_back_exit
        ));

        ANIM_LIST.add(new AnimItem(
                "anim_vortex_spin",
                "11. Cyber Vortex Spin",
                "Dynamic spiral rotation with neon scale zoom",
                R.anim.anim_vortex_enter, R.anim.anim_vortex_exit,
                R.anim.anim_vortex_back_enter, R.anim.anim_vortex_back_exit
        ));

        ANIM_LIST.add(new AnimItem(
                "anim_warp_drive",
                "12. Quantum Hyper Warp",
                "High-speed hyperspace zoom-through portal effect",
                R.anim.anim_warp_enter, R.anim.anim_warp_exit,
                R.anim.anim_warp_back_enter, R.anim.anim_warp_back_exit
        ));

        ANIM_LIST.add(new AnimItem(
                "anim_vflip_card",
                "13. 3D Vertical Flip",
                "Vertical tumbling card rotation around horizontal axis",
                R.anim.anim_vflip_enter, R.anim.anim_vflip_exit,
                R.anim.anim_vflip_back_enter, R.anim.anim_vflip_back_exit
        ));

        ANIM_LIST.add(new AnimItem(
                "anim_pendulum_swing",
                "14. Pendulum Arc Swing",
                "Top-pivoted gravity swing with smooth overshoot",
                R.anim.anim_pendulum_enter, R.anim.anim_pendulum_exit,
                R.anim.anim_pendulum_back_enter, R.anim.anim_pendulum_back_exit
        ));

        ANIM_LIST.add(new AnimItem(
                "anim_origami_unfold",
                "15. Origami Unfold",
                "Crisp edge-hinged paper unfold with alpha reveal",
                R.anim.anim_origami_enter, R.anim.anim_origami_exit,
                R.anim.anim_origami_back_enter, R.anim.anim_origami_back_exit
        ));

        ANIM_LIST.add(new AnimItem(
                "anim_gravity_drop",
                "16. Gravity Bounce Drop",
                "Sky-drop entrance with playful physics bounce",
                R.anim.anim_gravity_enter, R.anim.anim_gravity_exit,
                R.anim.anim_gravity_back_enter, R.anim.anim_gravity_back_exit
        ));

        ANIM_LIST.add(new AnimItem(
                "anim_hologram_beam",
                "17. Hologram Laser Beam",
                "Sci-fi horizontal beam projection & vertical expand",
                R.anim.anim_hologram_enter, R.anim.anim_hologram_exit,
                R.anim.anim_hologram_back_enter, R.anim.anim_hologram_back_exit
        ));

        ANIM_LIST.add(new AnimItem(
                "anim_boomerang_swoop",
                "18. Boomerang Arc Swoop",
                "Curved diagonal swoop with tilted momentum",
                R.anim.anim_boomerang_enter, R.anim.anim_boomerang_exit,
                R.anim.anim_boomerang_back_enter, R.anim.anim_boomerang_back_exit
        ));

        ANIM_LIST.add(new AnimItem(
                "anim_velvet_dissolve",
                "19. Velvet Silk Dissolve",
                "Ultra-smooth luxury micro-scale cross dissolve",
                R.anim.anim_velvet_enter, R.anim.anim_velvet_exit,
                R.anim.anim_velvet_back_enter, R.anim.anim_velvet_back_exit
        ));

        ANIM_LIST.add(new AnimItem(
                "anim_rocket_boost",
                "20. Rocket Boost Launch",
                "High-velocity vertical propulsion with stretch curve",
                R.anim.anim_rocket_enter, R.anim.anim_rocket_exit,
                R.anim.anim_rocket_back_enter, R.anim.anim_rocket_back_exit
        ));
    }

    public static List<AnimItem> getAnimations() {
        return ANIM_LIST;
    }

    public static AnimItem getSelectedAnimation(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String selectedId = sp.getString(KEY_SELECTED_ANIM, "anim_slide_horizontal");
        for (AnimItem item : ANIM_LIST) {
            if (item.id.equals(selectedId)) {
                return item;
            }
        }
        return ANIM_LIST.get(0);
    }

    public static void setSelectedAnimation(Context context, String animId) {
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_SELECTED_ANIM, animId).apply();
    }

    public static void applyForward(Activity activity) {
        if (activity == null) return;
        try {
            AnimItem item = getSelectedAnimation(activity);
            activity.overridePendingTransition(item.enterAnim, item.exitAnim);
        } catch (Exception ignored) {}
    }

    public static void applyBackward(Activity activity) {
        if (activity == null) return;
        try {
            AnimItem item = getSelectedAnimation(activity);
            activity.overridePendingTransition(item.popEnterAnim, item.popExitAnim);
        } catch (Exception ignored) {}
    }
}
