package com.amarkeyboard.ime.core;

import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

public class KeyboardActionHandler {

    // সার্চ বারে লিখলে সার্চ হবে, মেসেজে সেন্ড হবে এবং সাধারণ বক্সে নতুন লাইন হবে
    public static void handleEnterAction(InputConnection ic, EditorInfo editorInfo) {
        if (ic == null) return;

        if (editorInfo != null) {
            int action = editorInfo.imeOptions & EditorInfo.IME_MASK_ACTION;
            switch (action) {
                case EditorInfo.IME_ACTION_SEARCH:
                    ic.performEditorAction(EditorInfo.IME_ACTION_SEARCH);
                    return;
                case EditorInfo.IME_ACTION_GO:
                    ic.performEditorAction(EditorInfo.IME_ACTION_GO);
                    return;
                case EditorInfo.IME_ACTION_SEND:
                    ic.performEditorAction(EditorInfo.IME_ACTION_SEND);
                    return;
                case EditorInfo.IME_ACTION_NEXT:
                    ic.performEditorAction(EditorInfo.IME_ACTION_NEXT);
                    return;
                case EditorInfo.IME_ACTION_DONE:
                    ic.performEditorAction(EditorInfo.IME_ACTION_DONE);
                    return;
            }
        }

        ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
        ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
    }
}
