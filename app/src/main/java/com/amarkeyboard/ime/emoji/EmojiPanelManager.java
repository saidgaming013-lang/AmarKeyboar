package com.amarkeyboard.ime.emoji;

import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import com.amarkeyboard.ime.core.AmarKeyboardService;
import com.amarkeyboard.ime.layout.KeyboardThemeHelper;

public class EmojiPanelManager {

    private final Context context;
    private final AmarKeyboardService service;
    private final Runnable onBackToKeyboard;
    private GridLayout emojiGrid;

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

        // উপরের ব্যাক ও ডিলিট বার
        LinearLayout topBar = new LinearLayout(context);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setPadding(4, 4, 4, 6);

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

        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(0, 90, 1f);
        btnParams.setMargins(6, 0, 6, 0);
        backBtn.setLayoutParams(btnParams);
        delBtn.setLayoutParams(btnParams);

        topBar.addView(backBtn);
        topBar.addView(delBtn);
        container.addView(topBar);

        // ক্যাটাগরি ট্যাব বার (যাতে শত শত ইমোজি সহজে পাওয়া যায়)
        HorizontalScrollView tabScroll = new HorizontalScrollView(context);
        LinearLayout tabBar = new LinearLayout(context);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setPadding(2, 4, 2, 8);

        String[][] categories = {
            {"😀 হাসি", "SMILEYS"},
            {"❤️ ভালোবাসা", "HEARTS"},
            {"👍 হাত ও মানুষ", "HANDS"},
            {"🦁 প্রকৃতি", "NATURE"},
            {"🍔 খাবার", "FOOD"},
            {"⚽ খেলা ও ভ্রমণ", "TRAVEL"},
            {"🔥 চিহ্ন", "SYMBOLS"}
        };

        for (String[] cat : categories) {
            Button tabBtn = new Button(context);
            tabBtn.setText(cat[0]);
            tabBtn.setTextSize(12f);
            tabBtn.setAllCaps(false);
            tabBtn.setTextColor(Color.parseColor("#1E293B"));
            KeyboardThemeHelper.styleNormalKey(tabBtn);
            LinearLayout.LayoutParams tabParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, 85);
            tabParams.setMargins(4, 0, 4, 0);
            tabBtn.setLayoutParams(tabParams);
            tabBtn.setOnClickListener(v -> loadCategory(cat[1]));
            tabBar.addView(tabBtn);
        }

        tabScroll.addView(tabBar);
        container.addView(tabScroll);

        // ইমোজি গ্রিড
        ScrollView scrollView = new ScrollView(context);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 380));

        emojiGrid = new GridLayout(context);
        emojiGrid.setColumnCount(7);
        scrollView.addView(emojiGrid);
        container.addView(scrollView);

        loadCategory("SMILEYS");
        return container;
    }

    private void loadCategory(String category) {
        emojiGrid.removeAllViews();
        String[] list = getEmojisByCategory(category);

        for (String emoji : list) {
            Button btn = new Button(context);
            btn.setText(emoji);
            btn.setTextSize(22f);
            btn.setBackgroundColor(Color.TRANSPARENT);
            btn.setPadding(4, 8, 4, 8);
            btn.setOnClickListener(v -> service.commitText(emoji));
            emojiGrid.addView(btn);
        }
    }

    private String[] getEmojisByCategory(String category) {
        switch (category) {
            case "HEARTS":
                return new String[]{
                    "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍", "🤎", "💔",
                    "❣️", "💕", "💞", "💓", "💗", "💖", "💘", "💝", "💟", "😍",
                    "🥰", "😘", "😗", "😙", "😚", "😻", "😽", "💑", "👩‍❤️‍👨", "👨‍❤️‍👨",
                    "👩‍❤️‍👩", "💏", "🌹", "🥀", "🌷", "💐", "💍", "💎", "💌", "🫶"
                };
            case "HANDS":
                return new String[]{
                    "👍", "👎", "👊", "✊", "🤛", "🤜", "🤞", "✌️", "🤟", "🤘",
                    "👌", "🤌", "🤏", "👈", "👉", "👆", "👇", "☝️", "✋", "🤚",
                    "🖐️", "🖖", "👋", "🤙", "💪", "🦾", "🖕", "✍️", "🙏", "🦶",
                    "👏", "🙌", "👐", "🤲", "🤝", "🫂", "🙇", "💁", "🙅", "🙆",
                    "🙋", "🤦", "🤷", "👮", "👷", "💂", "🕵️", "👩‍⚕️", "👨‍⚕️", "👑"
                };
            case "NATURE":
                return new String[]{
                    "🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼", "🐨", "🐯",
                    "🦁", "🐮", "🐷", "🐸", "🐵", "🙈", "🙉", "🙊", "🐒", "🐔",
                    "🐧", "🐦", "🐤", "🦆", "🦅", "🦉", "🦇", "🐺", "🐗", "🐴",
                    "🦄", "🐝", "🐛", "🦋", "🐌", "🐞", "🐜", "🦟", "🐢", "🐍",
                    "🌸", "🌺", "🌻", "🌼", "🌱", "🌲", "🌳", "🌴", "🌵", "🍀",
                    "☀️", "🌤️", "⛅", "🌧️", "⛈️", "🌩️", "❄️", "🌈", "🌊", "🌙"
                };
            case "FOOD":
                return new String[]{
                    "🍏", "🍎", "🍐", "🍊", "🍋", "🍌", "🍉", "🍇", "🍓", "🫐",
                    "🍈", "🍒", "🍑", "🥭", "🍍", "🥥", "🥝", "🍅", "🍆", "🥑",
                    "🥦", "🥬", "🥒", "🌶️", "🌽", "🥕", "🥔", "🍠", "🥐", "🥯",
                    "🍞", "🥖", "🧀", "🥚", "🍳", "🥞", "🧇", "🥓", "🥩", "🍗",
                    "🍖", "🌭", "🍔", "🍟", "🍕", "🥪", "🌮", "🌯", "🥗", "🍜",
                    "🍝", "🍛", "🍣", "🍤", "🍦", "🍩", "🍪", "🎂", "🍰", "☕", "🍵"
                };
            case "TRAVEL":
                return new String[]{
                    "🚗", "🚕", "🚙", "🚌", "🚎", "🏎️", "🚓", "🚑", "🚒", "🚐",
                    "🚚", "🚛", "🚜", "🏍️", "🛵", "🚲", "🛴", "🚨", "🚔", "🚍",
                    "✈️", "🛫", "🛬", "🚀", "🛸", "🚁", "🛶", "⛵", "🚤", "🛳️",
                    "⚽", "🏀", "🏈", "⚾", "🎾", "🏐", "🏉", "🎱", "🏓", "🏸",
                    "🏏", "🏑", "🥊", "🥋", "⛳", "🎣", "🎯", "🎮", "🎲", "🏆",
                    "🥇", "🥈", "🥉", "🏅", "🎪", "🎭", "🎨", "🎬", "🎤", "🎧"
                };
            case "SYMBOLS":
                return new String[]{
                    "🔥", "✨", "🌟", "💫", "💥", "💢", "💦", "💧", "💤", "💨",
                    "💯", "✅", "❌", "⭕", "🛑", "⛔", "📛", "🚫", "⚠️", "🚸",
                    "♻️", "✳️", "❇️", "💹", "🌐", "💠", "Ⓜ️", "🌀", "💤", "🏧",
                    "🚾", "♿", "🅿️", "🈳", "🈂️", "🛂", "🛃", "🛄", "🛅", "🚹",
                    "🚺", "🚼", "🚻", "🚮", "🎦", "📶", "🈁", "🔣", "ℹ️", "🔤",
                    "🇧🇩", "🇸🇦", "🇮🇳", "🇺🇸", "🇬🇧", "🇨🇦", "🇦🇺", "🇯🇵", "🇰🇷", "🇵🇰"
                };
            default: // SMILEYS
                return new String[]{
                    "😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😂", "🙂", "🙃",
                    "😉", "😊", "😇", "🥰", "😍", "🤩", "😘", "😗", "☺️", "😚",
                    "😙", "🥲", "😋", "😛", "😜", "🤪", "😝", "🤑", "🤗", "🤭",
                    "🤫", "🤔", "🤐", "🤨", "😐", "😑", "😶", "😏", "😒", "🙄",
                    "😬", "🤥", "😌", "😔", "😪", "🤤", "😴", "😷", "🤒", "🤕",
                    "🤢", "🤮", "🤧", "🥵", "🥶", "🥴", "😵", "🤯", "🤠", "🥳",
                    "🥸", "😎", "🤓", "🧐", "😕", "😟", "🙁", "☹️", "😮", "😯",
                    "😲", "😳", "🥺", "😦", "😧", "😨", "😰", "😥", "😢", "😭",
                    "😱", "😖", "😣", "😞", "😓", "😩", "😫", "🥱", "😤", "😡",
                    "😠", "🤬", "😈", "👿", "💀", "☠️", "💩", "🤡", "👹", "👺"
                };
        }
    }
}
