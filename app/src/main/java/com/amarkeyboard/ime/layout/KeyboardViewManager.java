package com.amarkeyboard.ime.layout;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.amarkeyboard.ime.core.AmarKeyboardService;

public class KeyboardViewManager {

    private final Context context;
    private final AmarKeyboardService service;
    private LinearLayout mainContainer, suggestionBar, keysContainer;
    private boolean isBangla = true, isShift = false;
    private String selectedConsonant = null;
    private final StringBuilder currentWord = new StringBuilder();
    private ToolbarListener toolbarListener;

    public interface ToolbarListener {
        void onEmojiClick();
        void onClipboardClick();
        void onTranslateClick();
        void onVoiceClick();
    }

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
        mainContainer.setBackgroundColor(Color.parseColor("#F5EFE6"));
        mainContainer.setPadding(8, 8, 8, 14);

        LinearLayout top = new LinearLayout(context);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(4, 2, 4, 8);
        top.addView(KeyboardUiHelper.makeCircleBtn(context, "❖", v -> showQuickMenu()));

        suggestionBar = new LinearLayout(context);
        suggestionBar.setOrientation(LinearLayout.HORIZONTAL);
        suggestionBar.setGravity(Gravity.CENTER);
        suggestionBar.setLayoutParams(new LinearLayout.LayoutParams(0, 92, 1f));
        top.addView(suggestionBar);
        top.addView(KeyboardUiHelper.makeCircleBtn(context, "🎤", v -> {
            if (toolbarListener != null) toolbarListener.onVoiceClick();
        }));
        mainContainer.addView(top);

        keysContainer = new LinearLayout(context);
        keysContainer.setOrientation(LinearLayout.VERTICAL);
        mainContainer.addView(keysContainer);

        updateSuggestions();
        renderKeys();
        return mainContainer;
    }

    private void updateSuggestions() {
        suggestionBar.removeAllViews();
        String word = currentWord.toString();
        if (word.isEmpty()) {
            suggestionBar.addView(KeyboardUiHelper.makeMiniTool(context, "😊", v -> { if (toolbarListener != null) toolbarListener.onEmojiClick(); }));
            suggestionBar.addView(KeyboardUiHelper.makeMiniTool(context, "📋", v -> { if (toolbarListener != null) toolbarListener.onClipboardClick(); }));
            suggestionBar.addView(KeyboardUiHelper.makeMiniTool(context, "🌐 অনুবাদ", v -> { if (toolbarListener != null) toolbarListener.onTranslateClick(); }));
        } else {
            for (String s : BanglaLogicHelper.getPredictions(word)) {
                TextView tv = new TextView(context);
                tv.setText(s); tv.setTextSize(17f); tv.setTextColor(Color.parseColor("#2B2520"));
                tv.setGravity(Gravity.CENTER); tv.setLayoutParams(new LinearLayout.LayoutParams(0, -1, 1f));
                tv.setOnClickListener(v -> {
                    for (int j = 0; j < currentWord.length(); j++) service.deleteText();
                    service.commitText(s + " "); currentWord.setLength(0);
                    selectedConsonant = null; updateSuggestions(); renderKeys();
                });
                suggestionBar.addView(tv);
            }
        }
    }

    private void showQuickMenu() {
        String[] opts = {"😊 ইমোজি", "📋 ক্লিপবোর্ড", "🌐 অনুবাদ", "🔄 ভাষা (বাংলা/English)"};
        new AlertDialog.Builder(context).setTitle("AmarKeyboard").setItems(opts, (d, w) -> {
            if (w == 0 && toolbarListener != null) toolbarListener.onEmojiClick();
            else if (w == 1 && toolbarListener != null) toolbarListener.onClipboardClick();
            else if (w == 2 && toolbarListener != null) toolbarListener.onTranslateClick();
            else if (w == 3) { isBangla = !isBangla; selectedConsonant = null; renderKeys(); }
        }).show();
    }

    public void renderKeys() {
        keysContainer.removeAllViews();
        String[][] rows = isBangla ? BanglaLogicHelper.getBanglaRows(selectedConsonant) : BanglaLogicHelper.getEnglishRows();
        for (String[] row : rows) {
            LinearLayout rowLayout = new LinearLayout(context);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            for (String key : row) rowLayout.addView(createKeyButton(key, 1f));
            keysContainer.addView(rowLayout);
        }
        LinearLayout bottom = new LinearLayout(context);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.addView(createKeyButton("🌐", 1.3f));
        bottom.addView(createKeyButton(isBangla ? "বাংলা" : "English", 4.5f));
        bottom.addView(createKeyButton(isBangla ? "।" : ".", 1.2f));
        bottom.addView(createKeyButton("🔍", 1.6f));
        keysContainer.addView(bottom);
    }

    private Button createKeyButton(String label, float weight) {
        Button btn = new Button(context);
        String disp = (!isBangla && isShift && label.length() == 1) ? label.toUpperCase() : label;
        btn.setText(disp); btn.setTextSize(label.length() > 2 ? 16f : 20f);
        btn.setAllCaps(false); btn.setTextColor(Color.parseColor("#2B2520")); btn.setPadding(0, 0, 0, 0);

        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, 120, weight);
        p.setMargins(4, 5, 4, 5); btn.setLayoutParams(p);

        String bgHex = label.equals("🔍") ? "#DFC8A6" : ((label.equals("⇧") || label.equals("⌫")) ? "#E3D7C8" : "#FFFDF9");
        btn.setBackground(KeyboardUiHelper.makeRoundedBg(bgHex, 22f));

        btn.setOnLongClickListener(v -> {
            String[] conj = BanglaLogicHelper.getConjuncts(label);
            if (conj != null) {
                KeyboardUiHelper.showConjunctPopup(context, btn, conj, c -> {
                    service.commitText(c); currentWord.append(c);
                    selectedConsonant = null; updateSuggestions(); renderKeys();
                });
                return true;
            }
            return false;
        });

        btn.setOnClickListener(v -> handleKeyClick(label, disp));
        return btn;
    }

    private void handleKeyClick(String label, String disp) {
        if (label.equals("🌐")) { isBangla = !isBangla; selectedConsonant = null; renderKeys(); }
        else if (label.equals("বাংলা") || label.equals("English")) {
            service.commitText(" "); currentWord.setLength(0); selectedConsonant = null; updateSuggestions(); renderKeys();
        } else if (label.equals("🔍")) {
            currentWord.setLength(0); selectedConsonant = null; service.performEnterOrSearch();
        } else if (label.equals("⇧")) { isShift = !isShift; renderKeys(); }
        else if (label.equals("⌫")) {
            service.deleteText();
            if (currentWord.length() > 0) currentWord.deleteCharAt(currentWord.length() - 1);
            selectedConsonant = null; updateSuggestions(); renderKeys();
        } else {
            if (selectedConsonant != null && disp.startsWith(selectedConsonant) && disp.length() > 1) {
                service.deleteText();
                if (currentWord.length() > 0) currentWord.deleteCharAt(currentWord.length() - 1);
                service.commitText(disp); currentWord.append(disp); selectedConsonant = null;
            } else {
                service.commitText(disp); currentWord.append(disp);
                selectedConsonant = (isBangla && BanglaLogicHelper.isConsonant(disp)) ? disp : null;
            }
            if (isShift) isShift = false;
            updateSuggestions(); renderKeys();
        }
    }
}
