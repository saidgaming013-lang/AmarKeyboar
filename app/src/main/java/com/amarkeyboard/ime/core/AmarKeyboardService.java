package com.amarkeyboard.ime.core;

import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;
import com.amarkeyboard.ime.clipboard.ClipboardManagerHelper;
import com.amarkeyboard.ime.emoji.EmojiPanelManager;
import com.amarkeyboard.ime.layout.KeyboardViewManager;
import com.amarkeyboard.ime.translator.KeyboardTranslatorManager;

public class AmarKeyboardService extends InputMethodService {

    private FrameLayout rootContainer;
    private KeyboardViewManager keyboardViewManager;
    private EmojiPanelManager emojiPanelManager;
    private ClipboardManagerHelper clipboardManagerHelper;
    private KeyboardTranslatorManager translatorManager;
    private VoiceInputHelper voiceHelper;

    @Override
    public View onCreateInputView() {
        rootContainer = new FrameLayout(this);
        keyboardViewManager = new KeyboardViewManager(this, this);
        emojiPanelManager = new EmojiPanelManager(this, this, this::showMainKeyboard);
        clipboardManagerHelper = new ClipboardManagerHelper(this, this, this::showMainKeyboard);
        translatorManager = new KeyboardTranslatorManager(this, this, this::showMainKeyboard);
        voiceHelper = new VoiceInputHelper();

        keyboardViewManager.setToolbarListener(new KeyboardViewManager.ToolbarListener() {
            @Override
            public void onEmojiClick() {
                voiceHelper.stop();
                rootContainer.removeAllViews();
                rootContainer.addView(emojiPanelManager.createEmojiView());
            }

            @Override
            public void onClipboardClick() {
                voiceHelper.stop();
                rootContainer.removeAllViews();
                rootContainer.addView(clipboardManagerHelper.createClipboardView());
            }

            @Override
            public void onTranslateClick() {
                voiceHelper.stop();
                rootContainer.removeAllViews();
                rootContainer.addView(translatorManager.createTranslatorView());
            }

            @Override
            public void onVoiceToggle(boolean bangla) {
                voiceHelper.toggle(AmarKeyboardService.this, bangla, new VoiceInputHelper.VoiceCallback() {
                    @Override
                    public void onStatus(String status) {
                        keyboardViewManager.setVoiceState(true, status);
                    }

                    @Override
                    public void onResult(String text) {
                        commitText(text);
                    }

                    @Override
                    public void onStateChanged(boolean listening) {
                        keyboardViewManager.setVoiceState(listening, listening ? (bangla ? "এখনই বলুন..." : "Speak now...") : null);
                    }
                });
            }

            @Override
            public void onVoiceLangChange(boolean bangla) {
                voiceHelper.switchLanguage(bangla);
            }
        });

        showMainKeyboard();
        return rootContainer;
    }

    private void showMainKeyboard() {
        rootContainer.removeAllViews();
        rootContainer.addView(keyboardViewManager.createKeyboardView());
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        if (rootContainer != null && keyboardViewManager != null) showMainKeyboard();
    }

    @Override
    public void onFinishInputView(boolean finishingInput) {
        if (voiceHelper != null) voiceHelper.stop();
        super.onFinishInputView(finishingInput);
    }

    public void commitText(String text) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(text, 1);
    }

    public void deleteText() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.deleteSurroundingText(1, 0);
    }

    public void performEnterOrSearch() {
        KeyboardActionHandler.handleEnterAction(getCurrentInputConnection(), getCurrentInputEditorInfo());
    }
}
