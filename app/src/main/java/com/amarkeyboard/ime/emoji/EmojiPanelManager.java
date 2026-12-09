package com.amarkeyboard.ime.emoji;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import com.amarkeyboard.ime.core.AmarKeyboardService;
import com.amarkeyboard.ime.layout.KeyboardThemeHelper;

public class EmojiPanelManager {

    private final Context context;
    private final AmarKeyboardService service;
    private final Runnable onBackToKeyboard;

    public EmojiPanelManager(Context context, AmarKeyboardService service, Runnable onBackToKeyboard) {
        this.context = context;
        this.service = service;
        this.onBackToKeyboard = onBackToKeyboard;
    }

    public View createEmojiView() {
        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setBackgroundColor(Color.parseColor("#E2E8F0"));
        container.setPadding(8, 8, 8, 12);

        // উপরের ব্যাক বাটন এবং টাইটেল বার
        LinearLayout topBar = new LinearLayout(context);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setPadding(4, 4, 4, 8);

        Button backBtn = new Button(context);
        backBtn.setText("⬅️ কীবোর্ড");
        backBtn.setTextSize(13f);
        backBtn.setAllCaps(false);
        KeyboardThemeHelper.styleSpecialKey(backBtn);
        backBtn.setOnClickListener(v -> onBackToKeyboard.run());

        Button delBtn = new Button(context);
        delBtn.setText("⌫ মুছুন");
        delBtn.setTextSize(13f);
        delBtn.setAllCaps(false);
        KeyboardThemeHelper.styleSpecialKey(delBtn);
        delBtn.setOnClickListener(v -> service.deleteText());

        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(0, 95, 1f);
        btnParams.setMargins(6, 0, 6, 0);
        backBtn.setLayoutParams(btnParams);
        delBtn.setLayoutParams(btnParams);

        topBar.addView(backBtn);
        topBar.addView(delBtn);
        container.addView(topBar);

        // ইমোজি গ্রিড
        ScrollView scrollView = new ScrollView(context);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 420));

        GridLayout grid = new GridLayout(context);
        grid.setColumnCount(7);

        String[] emojis = {
            "😀", "😃", "😄", "😁", "😆", "😅", "😂",
            "🤣", "😊", "😇", "🙂", "🙃", "😉", "😌",
            "😍", "🥰", "😘", "😗", "😙", "😚", "😋",
            "😛", "😝", "😜", "🤪", "🤨", "🧐", "🤓",
            "😎", "🤩", "🥳", "😏", "😒", "😞", "😔",
            "😟", "😕", "🙁", "😣", "😖", "😫", "😩",
            "🥺", "😢", "😭", "😤", "😠", "😡", "🤬",
            "👍", "👎", "👌", "✌️", "🤞", "🤟", "🤘",
            "👏", "🙌", "👐", "🤲", "🤝", "🙏", "❤️",
            "🧡", "💛", "💚", "💙", "💜", "🖤", "💔",
            "🔥", "✨", "🌟", "💯", "🎉", "🎊", "🇧🇩"
        };

        for (String emoji : emojis) {
            Button btn = new Button(context);
            btn.setText(emoji);
            btn.setTextSize(22f);
            btn.setBackgroundColor(Color.TRANSPARENT);
            btn.setPadding(4, 8, 4, 8);
            btn.setOnClickListener(v -> service.commitText(emoji));
            grid.addView(btn);
        }

        scrollView.addView(grid);
        container.addView(scrollView);
        return container;
    }
}
