package com.amarkeyboard.ime.clipboard;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.amarkeyboard.ime.core.AmarKeyboardService;
import com.amarkeyboard.ime.layout.KeyboardThemeHelper;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ClipboardManagerHelper {

    private final Context context;
    private final AmarKeyboardService service;
    private final Runnable onBackToKeyboard;
    private final SharedPreferences prefs;
    private final List<String> clipHistory = new ArrayList<>();
    private final Set<String> pinnedItems = new HashSet<>();

    public ClipboardManagerHelper(Context context, AmarKeyboardService service, Runnable onBackToKeyboard) {
        this.context = context;
        this.service = service;
        this.onBackToKeyboard = onBackToKeyboard;
        this.prefs = context.getSharedPreferences("AmarClipboardPrefs", Context.MODE_PRIVATE);
        loadSavedClips();
        setupSystemClipboardListener();
    }

    private void loadSavedClips() {
        Set<String> savedPins = prefs.getStringSet("pinned_clips", new HashSet<>());
        pinnedItems.addAll(savedPins);
        clipHistory.addAll(pinnedItems);
    }

    private void savePinnedClips() {
        prefs.edit().putStringSet("pinned_clips", pinnedItems).apply();
    }

    private void setupSystemClipboardListener() {
        ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.addPrimaryClipChangedListener(() -> {
                ClipData clip = cm.getPrimaryClip();
                if (clip != null && clip.getItemCount() > 0 && clip.getItemAt(0).getText() != null) {
                    String text = clip.getItemAt(0).getText().toString();
                    if (!text.isEmpty() && !clipHistory.contains(text)) {
                        clipHistory.add(0, text);
                    }
                }
            });
        }
    }

    public View createClipboardView() {
        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setBackgroundColor(Color.parseColor("#E2E8F0"));
        container.setPadding(8, 8, 8, 12);

        // উপরের বার
        LinearLayout topBar = new LinearLayout(context);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setPadding(4, 4, 4, 8);

        Button backBtn = new Button(context);
        backBtn.setText("⬅️ কীবোর্ড");
        backBtn.setTextSize(13f);
        backBtn.setAllCaps(false);
        KeyboardThemeHelper.styleSpecialKey(backBtn);
        backBtn.setOnClickListener(v -> onBackToKeyboard.run());

        Button clearBtn = new Button(context);
        clearBtn.setText("🗑️ আনপিন মুছুন");
        clearBtn.setTextSize(13f);
        clearBtn.setAllCaps(false);
        KeyboardThemeHelper.styleSpecialKey(clearBtn);
        clearBtn.setOnClickListener(v -> {
            clipHistory.retainAll(pinnedItems);
            onBackToKeyboard.run();
        });

        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(0, 95, 1f);
        btnParams.setMargins(6, 0, 6, 0);
        backBtn.setLayoutParams(btnParams);
        clearBtn.setLayoutParams(btnParams);

        topBar.addView(backBtn);
        topBar.addView(clearBtn);
        container.addView(topBar);

        // ক্লিপবোর্ড লিস্ট
        ScrollView scrollView = new ScrollView(context);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 420));

        LinearLayout listLayout = new LinearLayout(context);
        listLayout.setOrientation(LinearLayout.VERTICAL);

        if (clipHistory.isEmpty()) {
            TextView emptyText = new TextView(context);
            emptyText.setText("কোনো কপি করা লেখা নেই। কিছু কপি করলে এখানে দেখাবে।");
            emptyText.setTextColor(Color.DKGRAY);
            emptyText.setPadding(16, 32, 16, 32);
            listLayout.addView(emptyText);
        } else {
            for (String item : clipHistory) {
                LinearLayout row = new LinearLayout(context);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(8, 8, 8, 8);
                KeyboardThemeHelper.styleNormalKey(row);
                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                rowParams.setMargins(4, 4, 4, 4);
                row.setLayoutParams(rowParams);

                TextView textView = new TextView(context);
                textView.setText(item);
                textView.setTextColor(Color.BLACK);
                textView.setTextSize(14f);
                textView.setMaxLines(2);
                textView.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                textView.setOnClickListener(v -> service.commitText(item));

                Button pinBtn = new Button(context);
                boolean isPinned = pinnedItems.contains(item);
                pinBtn.setText(isPinned ? "📌" : "📍");
                pinBtn.setBackgroundColor(Color.TRANSPARENT);
                pinBtn.setOnClickListener(v -> {
                    if (pinnedItems.contains(item)) {
                        pinnedItems.remove(item);
                        pinBtn.setText("📍");
                    } else {
                        pinnedItems.add(item);
                        pinBtn.setText("📌");
                    }
                    savePinnedClips();
                });

                row.addView(textView);
                row.addView(pinBtn);
                listLayout.addView(row);
            }
        }

        scrollView.addView(listLayout);
        container.addView(scrollView);
        return container;
    }
}
