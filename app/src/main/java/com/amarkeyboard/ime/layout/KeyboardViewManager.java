package com.amarkeyboard.ime.layout;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import com.amarkeyboard.ime.core.AmarKeyboardService;

public class KeyboardViewManager {

    private final Context context;
    private final AmarKeyboardService service;
    private LinearLayout mainContainer;
    private LinearLayout keysContainer;
    private boolean isBangla = false;
    private boolean isShift = false;

    public interface ToolbarListener {
        void onEmojiClick();
        void onClipboardClick();
        void onTranslateClick();
    }

    private ToolbarListener toolbarListener;

    public KeyboardViewManager(Context context, AmarKeyboardService service) {
        this.context = context;
        this.service = service;
    }

    public void setToolbarListener(ToolbarListener listener) {
        this.toolbarListener = listener;
    }

    public View createKeyboardView() {
        mainContainer = new LinearLayout(context);
        mainContainer.setOrientation(LinearLayout.VERTICAL);
        mainContainer.setBackgroundColor(Color.parseColor("#E2E8F0"));
        mainContainer.setPadding(8, 8, 8, 12);

        mainContainer.addView(createToolbar());

        keysContainer = new LinearLayout(context);
        keysContainer.setOrientation(LinearLayout.VERTICAL);
        mainContainer.addView(keysContainer);

        renderKeys();
        return mainContainer;
    }

    private View createToolbar() {
        LinearLayout toolbar = new LinearLayout(context);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER);
        toolbar.setPadding(4, 4, 4, 10);

        toolbar.addView(createToolButton("😊 ইমোজি", v -> {
            if (toolbarListener != null) toolbarListener.onEmojiClick();
        }));
        toolbar.addView(createToolButton("📋 ক্লিপবোর্ড", v -> {
            if (toolbarListener != null) toolbarListener.onClipboardClick();
        }));
        toolbar.addView(createToolButton("🌐 অনুবাদ", v -> {
            if (toolbarListener != null) toolbarListener.onTranslateClick();
        }));
        toolbar.addView(createToolButton("🔄 ভাষা", v -> {
            isBangla = !isBangla;
            renderKeys();
        }));

        return toolbar;
    }

    private Button createToolButton(String title, View.OnClickListener listener) {
        Button btn = new Button(context);
        btn.setText(title);
        btn.setTextSize(12f);
        btn.setAllCaps(false);
        btn.setTextColor(Color.parseColor("#1E293B"));
        KeyboardThemeHelper.styleNormalKey(btn);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, 95, 1f);
        params.setMargins(4, 0, 4, 0);
        btn.setLayoutParams(params);
        btn.setOnClickListener(listener);
        return btn;
    }

    public void renderKeys() {
        keysContainer.removeAllViews();
        String[][] rows = isBangla ? getBanglaRows() : getEnglishRows();

        for (String[] row : rows) {
            LinearLayout rowLayout = new LinearLayout(context);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            rowLayout.setGravity(Gravity.CENTER);

            for (String key : row) {
                rowLayout.addView(createKeyButton(key));
            }
            keysContainer.addView(rowLayout);
        }

        keysContainer.addView(createBottomRow());
    }

    private Button createKeyButton(String label) {
        Button btn = new Button(context);
        String display = (!isBangla && isShift && label.length() == 1) ? label.toUpperCase() : label;
        btn.setText(display);
        btn.setTextSize(17f);
        btn.setAllCaps(false);
        btn.setTextColor(Color.BLACK);
        btn.setPadding(0, 0, 0, 0);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, 115, 1f);
        params.setMargins(4, 5, 4, 5);
        btn.setLayoutParams(params);

        if (label.equals("⇧") || label.equals("⌫")) {
            KeyboardThemeHelper.styleSpecialKey(btn);
        } else {
            KeyboardThemeHelper.styleNormalKey(btn);
        }

        btn.setOnClickListener(v -> {
            if (label.equals("⇧")) {
                isShift = !isShift;
                renderKeys();
            } else if (label.equals("⌫")) {
                service.deleteText();
            } else {
                service.commitText(display);
                if (isShift) {
                    isShift = false;
                    renderKeys();
                }
            }
        });
        return btn;
    }

    private LinearLayout createBottomRow() {
        LinearLayout bottomRow = new LinearLayout(context);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);

        Button commaBtn = createKeyButton(",");
        commaBtn.setLayoutParams(new LinearLayout.LayoutParams(0, 115, 1.2f));
        ((LinearLayout.LayoutParams) commaBtn.getLayoutParams()).setMargins(4, 5, 4, 5);

        Button spaceBtn = new Button(context);
        spaceBtn.setText(isBangla ? "বাংলা স্পেস" : "English Space");
        spaceBtn.setTextSize(14f);
        spaceBtn.setAllCaps(false);
        spaceBtn.setTextColor(Color.DKGRAY);
        KeyboardThemeHelper.styleNormalKey(spaceBtn);
        LinearLayout.LayoutParams spaceParams = new LinearLayout.LayoutParams(0, 115, 4.5f);
        spaceParams.setMargins(4, 5, 4, 5);
        spaceBtn.setLayoutParams(spaceParams);
        spaceBtn.setOnClickListener(v -> service.commitText(" "));

        Button dotBtn = createKeyButton(".");
        dotBtn.setLayoutParams(new LinearLayout.LayoutParams(0, 115, 1.2f));
        ((LinearLayout.LayoutParams) dotBtn.getLayoutParams()).setMargins(4, 5, 4, 5);

        Button enterBtn = new Button(context);
        enterBtn.setText("🔍 / ↵");
        enterBtn.setTextSize(15f);
        enterBtn.setTextColor(Color.WHITE);
        KeyboardThemeHelper.styleActionKey(enterBtn);
        LinearLayout.LayoutParams enterParams = new LinearLayout.LayoutParams(0, 115, 1.8f);
        enterParams.setMargins(4, 5, 4, 5);
        enterBtn.setLayoutParams(enterParams);
        enterBtn.setOnClickListener(v -> service.performEnterOrSearch());

        bottomRow.addView(commaBtn);
        bottomRow.addView(spaceBtn);
        bottomRow.addView(dotBtn);
        bottomRow.addView(enterBtn);
        return bottomRow;
    }

    private String[][] getEnglishRows() {
        return new String[][]{
            {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0"},
            {"q", "w", "e", "r", "t", "y", "u", "i", "o", "p"},
            {"a", "s", "d", "f", "g", "h", "j", "k", "l"},
            {"⇧", "z", "x", "c", "v", "b", "n", "m", "⌫"}
        };
    }

    private String[][] getBanglaRows() {
        return new String[][]{
            {"১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯", "০"},
            {"া", "ি", "ী", "ু", "ূ", "ে", "ৈ", "ো", "ৌ", "্"},
            {"ক", "খ", "গ", "ঘ", "চ", "ছ", "জ", "ঝ", "ট", "ঠ"},
            {"ত", "থ", "দ", "ধ", "ন", "প", "ফ", "ব", "ভ", "ম"},
            {"য", "র", "ল", "শ", "ষ", "স", "হ", "অ", "আ", "⌫"}
        };
    }
}
