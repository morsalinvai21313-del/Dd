package com.android.modding.tools.activities;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.android.modding.tools.R;
import com.android.modding.tools.helpers.FastNavigator;
import com.android.modding.tools.helpers.GlobalTouchParticleManager;
import com.android.modding.tools.helpers.MorsalinToast;
import com.android.modding.tools.helpers.QrHistoryManager;
import com.android.modding.tools.helpers.TransitionAnimationManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class QrHistoryActivity extends AppCompatActivity {

    private LinearLayout containerItems;
    private View layoutEmpty;
    private TextView tvCount;
    private EditText etSearch;

    private int currentFilter = 0; // 0=All, 1=Scanned, 2=Generated, 3=Favorites
    private String currentSearchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_history);

        GlobalTouchParticleManager.attach(this);

        initViews();
        loadHistory();
    }

    private void initViews() {
        findViewById(R.id.btn_hist_back).setOnClickListener(v -> {
            finish();
            TransitionAnimationManager.applyBackward(this);
        });

        findViewById(R.id.btn_hist_export).setOnClickListener(v -> exportHistory());

        containerItems = findViewById(R.id.container_history_items);
        layoutEmpty = findViewById(R.id.layout_hist_empty);
        tvCount = findViewById(R.id.tv_hist_count);
        etSearch = findViewById(R.id.et_hist_search);

        findViewById(R.id.btn_hist_clear_all).setOnClickListener(v -> confirmClearAll());

        findViewById(R.id.tab_hist_all).setOnClickListener(v -> { currentFilter = 0; loadHistory(); });
        findViewById(R.id.tab_hist_scanned).setOnClickListener(v -> { currentFilter = 1; loadHistory(); });
        findViewById(R.id.tab_hist_generated).setOnClickListener(v -> { currentFilter = 2; loadHistory(); });
        findViewById(R.id.tab_hist_favorites).setOnClickListener(v -> { currentFilter = 3; loadHistory(); });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s != null ? s.toString().trim().toLowerCase(Locale.ROOT) : "";
                loadHistory();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadHistory() {
        if (containerItems == null) return;
        containerItems.removeAllViews();

        List<QrHistoryManager.QrItem> allItems = QrHistoryManager.getEntries(this);
        List<QrHistoryManager.QrItem> filtered = new ArrayList<>();

        for (QrHistoryManager.QrItem item : allItems) {
            // Filter by tab
            if (currentFilter == 1 && item.isGenerated) continue;
            if (currentFilter == 2 && !item.isGenerated) continue;
            if (currentFilter == 3 && !item.isFavorite) continue;

            // Filter by search query
            if (!currentSearchQuery.isEmpty()) {
                String full = (item.content + " " + item.format + " " + item.type).toLowerCase(Locale.ROOT);
                if (!full.contains(currentSearchQuery)) {
                    continue;
                }
            }
            filtered.add(item);
        }

        tvCount.setText("Showing " + filtered.size() + " items (" + allItems.size() + " total)");

        if (filtered.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            containerItems.addView(layoutEmpty);
            return;
        }

        layoutEmpty.setVisibility(View.GONE);

        for (QrHistoryManager.QrItem item : filtered) {
            containerItems.addView(createHistoryItemCard(item));
        }
    }

    private View createHistoryItemCard(QrHistoryManager.QrItem item) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.morsalin_preview_frame);
        card.setPadding(24, 20, 24, 20);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, 16);
        card.setLayoutParams(lp);

        // Header Row: Badge & Timestamp
        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(android.view.Gravity.CENTER_VERTICAL);

        TextView tvBadge = new TextView(this);
        tvBadge.setText((item.isGenerated ? "CREATED • " : "SCANNED • ") + item.format);
        tvBadge.setTextColor(Color.WHITE);
        tvBadge.setTextSize(11f);
        tvBadge.setTypeface(null, android.graphics.Typeface.BOLD);
        tvBadge.setBackgroundColor(0x3300E5FF);
        tvBadge.setPadding(12, 4, 12, 4);

        TextView tvType = new TextView(this);
        tvType.setText(item.type);
        tvType.setTextColor(Color.WHITE);
        tvType.setTextSize(10.5f);
        tvType.setTypeface(null, android.graphics.Typeface.BOLD);
        tvType.setBackgroundColor(0x3300FF88);
        tvType.setPadding(12, 4, 12, 4);
        LinearLayout.LayoutParams typeLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        typeLp.setMargins(8, 0, 0, 0);
        tvType.setLayoutParams(typeLp);

        TextView tvTime = new TextView(this);
        tvTime.setText(item.formattedTime);
        tvTime.setTextColor(Color.WHITE);
        tvTime.setTextSize(10.5f);
        tvTime.setGravity(android.view.Gravity.END);
        LinearLayout.LayoutParams timeLp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tvTime.setLayoutParams(timeLp);

        headerRow.addView(tvBadge);
        headerRow.addView(tvType);
        headerRow.addView(tvTime);
        card.addView(headerRow);

        // Content Text View (Monospace Green Code Display)
        TextView tvContent = new TextView(this);
        tvContent.setText(item.content);
        tvContent.setTextColor(0xFF00FF88);
        tvContent.setTypeface(android.graphics.Typeface.MONOSPACE);
        tvContent.setTextSize(12.5f);
        tvContent.setMaxLines(3);
        tvContent.setEllipsize(android.text.TextUtils.TruncateAt.END);
        tvContent.setBackgroundResource(R.drawable.morsalin_code_bg);
        tvContent.setPadding(16, 12, 16, 12);
        LinearLayout.LayoutParams contentLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        contentLp.setMargins(0, 12, 0, 12);
        tvContent.setLayoutParams(contentLp);
        card.addView(tvContent);

        // Action Buttons Row: Copy, Share, Star, Re-open, Delete
        LinearLayout actionsRow = new LinearLayout(this);
        actionsRow.setOrientation(LinearLayout.HORIZONTAL);
        actionsRow.setGravity(android.view.Gravity.CENTER_VERTICAL);

        Button btnCopy = new Button(this);
        btnCopy.setText("Copy");
        btnCopy.setTextColor(Color.WHITE);
        btnCopy.setTextSize(11f);
        btnCopy.setBackgroundResource(R.drawable.morsalin_button_bg);
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(0, 75, 1f);
        btnLp.setMargins(0, 0, 6, 0);
        btnCopy.setLayoutParams(btnLp);
        btnCopy.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("QR Data", item.content));
                MorsalinToast.show(this, R.drawable.ic_content_copy, "Copied", "Content copied to clipboard!");
            }
        });

        Button btnShare = new Button(this);
        btnShare.setText("Share");
        btnShare.setTextColor(Color.WHITE);
        btnShare.setTextSize(11f);
        btnShare.setBackgroundResource(R.drawable.morsalin_button_bg);
        LinearLayout.LayoutParams shareLp = new LinearLayout.LayoutParams(0, 75, 1f);
        shareLp.setMargins(0, 0, 6, 0);
        btnShare.setLayoutParams(shareLp);
        btnShare.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, item.content);
            startActivity(Intent.createChooser(intent, "Share QR Content"));
        });

        Button btnFav = new Button(this);
        btnFav.setText(item.isFavorite ? "★ Saved" : "☆ Save");
        btnFav.setTextColor(Color.WHITE);
        btnFav.setTextSize(11f);
        btnFav.setBackgroundResource(R.drawable.morsalin_button_bg);
        LinearLayout.LayoutParams favLp = new LinearLayout.LayoutParams(0, 75, 1f);
        favLp.setMargins(0, 0, 6, 0);
        btnFav.setLayoutParams(favLp);
        btnFav.setOnClickListener(v -> {
            QrHistoryManager.toggleFavorite(this, item.id);
            loadHistory();
        });

        Button btnDelete = new Button(this);
        btnDelete.setText("Del");
        btnDelete.setTextColor(Color.WHITE);
        btnDelete.setTextSize(11f);
        btnDelete.setBackgroundResource(R.drawable.morsalin_button_bg);
        LinearLayout.LayoutParams delLp = new LinearLayout.LayoutParams(0, 75, 0.8f);
        btnDelete.setLayoutParams(delLp);
        btnDelete.setOnClickListener(v -> {
            QrHistoryManager.deleteEntry(this, item.id);
            loadHistory();
        });

        actionsRow.addView(btnCopy);
        actionsRow.addView(btnShare);
        actionsRow.addView(btnFav);
        actionsRow.addView(btnDelete);
        card.addView(actionsRow);

        return card;
    }

    private void confirmClearAll() {
        new AlertDialog.Builder(this)
                .setTitle("Clear All History?")
                .setMessage("Are you sure you want to delete all saved QR scans and generated codes?")
                .setPositiveButton("Clear All", (dialog, which) -> {
                    QrHistoryManager.clearAll(this);
                    loadHistory();
                    MorsalinToast.show(this, R.drawable.ic_delete_trash, "History Cleared", "All QR records removed.");
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void exportHistory() {
        String report = QrHistoryManager.exportHistoryFormatted(this);
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Morsalin QR Scanner History Report");
        shareIntent.putExtra(Intent.EXTRA_TEXT, report);
        startActivity(Intent.createChooser(shareIntent, "Export QR History"));
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        TransitionAnimationManager.applyBackward(this);
    }
}
