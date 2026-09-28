package com.android.modding.tools.dialogs;

import com.android.modding.tools.R;
import com.android.modding.tools.models.*;
import com.android.modding.tools.generators.*;
import com.android.modding.tools.helpers.*;
import com.android.modding.tools.dialogs.*;
import com.android.modding.tools.activities.*;


import android.app.Dialog;
import android.content.Context;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MorsalinDialogHelper {

    public interface OnConfirmedListener {
        void onConfirmed();
    }

    public static void showResetDialog(Context context, String title, String message, OnConfirmedListener listener) {
        if (context == null) return;
        Dialog dialog = new Dialog(context, R.style.Theme_MyApplication_Dialog);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_custom_confirm);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            int width = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.88);
            dialog.getWindow().setLayout(width, LinearLayout.LayoutParams.WRAP_CONTENT);
        }

        ImageView ivIcon = dialog.findViewById(R.id.iv_dialog_icon);
        TextView tvTitle = dialog.findViewById(R.id.tv_dialog_title);
        TextView tvMsg = dialog.findViewById(R.id.tv_dialog_message);
        Button btnCancel = dialog.findViewById(R.id.btn_dialog_cancel);
        Button btnConfirm = dialog.findViewById(R.id.btn_dialog_confirm);

        ivIcon.setImageResource(R.drawable.ic_refresh);
        if (title != null) tvTitle.setText(title);
        if (message != null) tvMsg.setText(message);
        btnConfirm.setText("Reset Now");

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnConfirm.setOnClickListener(v -> {
            dialog.dismiss();
            if (listener != null) {
                listener.onConfirmed();
            }
        });

        dialog.show();
    }
}
