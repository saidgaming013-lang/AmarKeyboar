package com.amarkeyboard.ime.core;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.amarkeyboard.ime.layout.VoiceBarHelper;

public class AmarKeyboardService extends InputMethodService {

    private static final String[][] BANGLA_ROWS = {
            {"ঙ", "ত", "চ", "জ", "হ", "গ", "য", "ণ", "দ", "প"},
            {"ো", "ে", "া", "ি", "ী", "ু", "ূ", "ক", "ট", "ম"},
            {"shift", "অ", "ই", "উ", "এ", "ও", "র", "ন", "স", "del"}
    };

    private static final String[][] ENGLISH_ROWS = {
            {"q", "w", "e", "r", "t", "y", "u", "i", "o", "p"},
            {"a", "s", "d", "f", "g", "h", "j", "k", "l"},
            {"shift", "z", "x", "c", "v", "b", "n", "m", "del"}
    };

    private FrameLayout rootContainer;
    private LinearLayout keyboardBody;
    private LinearLayout keysContainer;
    private TextView langToggleBtn;
    private TextView spaceKeyBtn;

    private VoiceInputHelper voiceInputHelper;
    private VoiceBarHelper voiceBarHelper;

    private boolean isBangla = true;
    private boolean isShifted = false;
    private boolean hasPendingVoiceText = false;

    @Override
    public View onCreateInputView() {
        rootContainer = new FrameLayout(this);
        rootContainer.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        rootContainer.setBackgroundColor(Color.parseColor("#1B1E23"));

        keyboardBody = new LinearLayout(this);
        keyboardBody.setOrientation(LinearLayout.VERTICAL);
        keyboardBody.setPadding(8, 8, 8, 12);
        keyboardBody.setBackgroundColor(Color.parseColor("#1B1E23"));
        rootContainer.addView(keyboardBody, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // Gboard-স্টাইল উপরের টুলবার
        keyboardBody.addView(buildTopToolbar());

        // কী-বোর্ডের মূল সারিগুলো
        keysContainer = new LinearLayout(this);
        keysContainer.setOrientation(LinearLayout.VERTICAL);
        keyboardBody.addView(keysContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // নিচের সারি (ভয়েস হোল্ড বাটন, ভাষা বদল, স্পেসবার, এন্টার)
        keyboardBody.addView(buildBottomRow());

        setupVoiceSystem();
        rebuildLetterKeys();

        return rootContainer;
    }

    private View buildTopToolbar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(6, 4, 6, 10);

        TextView badge = makeKeyButton("G-Style", "#2A2F37", "#E8EAED", 12f, 84);
        badge.setOnClickListener(v -> {
            isBangla = !isBangla;
            updateLangLabel();
            rebuildLetterKeys();
        });
        bar.addView(badge);

        TextView title = new TextView(this);
        title.setText(isBangla ? "বাংলা কিবোর্ড" : "English Keyboard");
        title.setTextColor(Color.parseColor("#9AA0A6"));
        title.setTextSize(13f);
        title.setPadding(14, 0, 0, 0);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        );
        bar.addView(title, titleLp);

        TextView clearBtn = makeKeyButton("ক্লিয়ার", "#2A2F37", "#F28B82", 12f, 84);
        clearBtn.setOnClickListener(v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) {
                ic.deleteSurroundingText(1000, 1000);
            }
        });
        bar.addView(clearBtn);

        return bar;
    }

    private void rebuildLetterKeys() {
        keysContainer.removeAllViews();
        String[][] rows = isBangla ? BANGLA_ROWS : ENGLISH_ROWS;

        for (String[] row : rows) {
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            rowLayout.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            rowLp.bottomMargin = 8;
            keysContainer.addView(rowLayout, rowLp);

            for (String key : row) {
                if ("shift".equals(key)) {
                    TextView shiftBtn = makeKeyButton(
                            isShifted ? "⇧*" : "⇧",
                            isShifted ? "#4285F4" : "#2C313A",
                            "#FFFFFF",
                            16f,
                            0
                    );
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, 112, 1.3f);
                    lp.setMarginEnd(6);
                    shiftBtn.setOnClickListener(v -> {
                        isShifted = !isShifted;
                        rebuildLetterKeys();
                    });
                    rowLayout.addView(shiftBtn, lp);
                } else if ("del".equals(key)) {
                    TextView delBtn = makeKeyButton("⌫", "#2C313A", "#FFFFFF", 16f, 0);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, 112, 1.3f);
                    lp.setMarginStart(6);
                    delBtn.setOnClickListener(v -> sendBackspace());
                    rowLayout.addView(delBtn, lp);
                } else {
                    String label = (!isBangla && isShifted) ? key.toUpperCase() : key;
                    TextView keyBtn = makeKeyButton(label, "#363B44", "#E8EAED", 18f, 0);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, 112, 1f);
                    lp.setMarginStart(3);
                    lp.setMarginEnd(3);
                    keyBtn.setOnClickListener(v -> {
                        commitString(label);
                        if (isShifted && !isBangla) {
                            isShifted = false;
                            rebuildLetterKeys();
                        }
                    });
                    rowLayout.addView(keyBtn, lp);
                }
            }
        }
    }

    private View buildBottomRow() {
        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        bottom.setPadding(2, 2, 2, 0);

        // Hold & Slide ভয়েস বাটন
        TextView voiceHoldBtn = makeKeyButton("🎤 Hold", "#0F9D58", "#FFFFFF", 13f, 0);
        LinearLayout.LayoutParams voiceLp = new LinearLayout.LayoutParams(0, 116, 1.5f);
        voiceLp.setMarginEnd(8);
        bottom.addView(voiceHoldBtn, voiceLp);

        langToggleBtn = makeKeyButton("", "#2C313A", "#E8EAED", 13f, 0);
        updateLangLabel();
        LinearLayout.LayoutParams langLp = new LinearLayout.LayoutParams(0, 116, 1.3f);
        langLp.setMarginEnd(8);
        langToggleBtn.setOnClickListener(v -> {
            isBangla = !isBangla;
            updateLangLabel();
            rebuildLetterKeys();
        });
        bottom.addView(langToggleBtn, langLp);

        spaceKeyBtn = makeKeyButton("বাংলা • Space", "#363B44", "#E8EAED", 14f, 0);
        updateLangLabel();
        LinearLayout.LayoutParams spaceLp = new LinearLayout.LayoutParams(0, 116, 3.6f);
        spaceLp.setMarginEnd(8);
        spaceKeyBtn.setOnClickListener(v -> commitString(" "));
        bottom.addView(spaceKeyBtn, spaceLp);

        TextView enterBtn = makeKeyButton("↵", "#4285F4", "#FFFFFF", 18f, 0);
        LinearLayout.LayoutParams enterLp = new LinearLayout.LayoutParams(0, 116, 1.4f);
        enterBtn.setOnClickListener(v -> sendEnterOrSearch());
        bottom.addView(enterBtn, enterLp);

        // ভয়েস জেসচার যুক্ত করা
        if (voiceBarHelper == null) {
            initHelpers();
        }
        voiceBarHelper.attachHoldGesture(voiceHoldBtn);

        return bottom;
    }

    private void initHelpers() {
        voiceInputHelper = new VoiceInputHelper(this, new VoiceInputHelper.VoiceListener() {
            @Override
            public void onListeningStarted() {
                hasPendingVoiceText = false;
                if (voiceBarHelper != null) {
                    voiceBarHelper.updateLiveText(isBangla ? "বাংলায় কথা বলুন..." : "Speak now...");
                }
            }

            @Override
            public void onLiveText(String partialText) {
                if (!TextUtils.isEmpty(partialText)) {
                    hasPendingVoiceText = true;
                    if (voiceBarHelper != null) {
                        voiceBarHelper.updateLiveText(partialText);
                    }
                }
            }

            @Override
            public void onFinalText(String finalText) {
                if (!TextUtils.isEmpty(finalText)) {
                    hasPendingVoiceText = true;
                    if (voiceBarHelper != null) {
                        voiceBarHelper.updateLiveText(finalText);
                    }
                }
            }

            @Override
            public void onVoiceError(String message) {
                if (voiceBarHelper != null) {
                    voiceBarHelper.updateLiveText(message);
                }
            }
        });

        voiceBarHelper = new VoiceBarHelper(this, new VoiceBarHelper.VoicePanelListener() {
            @Override
            public void onVoiceHoldStart() {
                String lang = isBangla ? "bn-BD" : "en-US";
                voiceInputHelper.startBanglaVoice(lang);
            }

            @Override
            public void onVoiceHoldRelease(VoiceBarHelper.Action action) {
                voiceInputHelper.stopVoice();
                if (action == VoiceBarHelper.Action.CONFIRM && hasPendingVoiceText) {
                    String spoken = voiceBarHelper.getCurrentText();
                    if (!TextUtils.isEmpty(spoken) && !"কথা বলুন...".equals(spoken)) {
                        commitString(spoken + " ");
                    }
                }
                hasPendingVoiceText = false;
            }
        });
    }

    private void setupVoiceSystem() {
        if (voiceBarHelper == null) {
            initHelpers();
        }
        voiceBarHelper.attachTo(rootContainer);
    }

    private void updateLangLabel() {
        if (langToggleBtn != null) {
            langToggleBtn.setText(isBangla ? "EN" : "বাং");
        }
        if (spaceKeyBtn != null) {
            spaceKeyBtn.setText(isBangla ? "বাংলা স্পেস" : "English Space");
        }
    }

    private TextView makeKeyButton(String text, String bgHex, String textHex, float textSize, int fixedWidthPx) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.parseColor(textHex));
        tv.setTextSize(textSize);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(8, 8, 8, 8);

        if (fixedWidthPx > 0) {
            tv.setLayoutParams(new LinearLayout.LayoutParams(fixedWidthPx, 88));
        }

        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(bgHex));
        gd.setCornerRadius(24f);
        tv.setBackground(gd);

        return tv;
    }

    private void commitString(String text) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null && text != null) {
            ic.commitText(text, 1);
        }
    }

    private void sendBackspace() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            CharSequence selected = ic.getSelectedText(0);
            if (!TextUtils.isEmpty(selected)) {
                ic.commitText("", 1);
            } else {
                ic.deleteSurroundingText(1, 0);
            }
        }
    }

    private void sendEnterOrSearch() {
        InputConnection ic = getCurrentInputConnection();
        EditorInfo info = getCurrentInputEditorInfo();
        if (ic == null) return;

        if (info != null && (info.imeOptions & EditorInfo.IME_MASK_ACTION) != EditorInfo.IME_ACTION_NONE) {
            ic.performEditorAction(info.imeOptions & EditorInfo.IME_MASK_ACTION);
        } else {
            commitString("\n");
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (voiceInputHelper != null) {
            voiceInputHelper.stopVoice();
        }
        if (voiceBarHelper != null) {
            voiceBarHelper.hideVoiceOverlay();
        }
    }
}
