package com.amarkeyboard.ime.core;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import java.util.ArrayList;

public class VoiceInputHelper {
    public interface VoiceCallback {
        void onStatus(String status);
        void onResult(String text);
        void onStateChanged(boolean listening);
    }

    private SpeechRecognizer recognizer;
    private boolean isRunning = false;
    private boolean isBangla = true;
    private Context appCtx;
    private VoiceCallback callback;

    public boolean isListening() { return isRunning; }

    public void toggle(Context ctx, boolean bangla, VoiceCallback cb) {
        if (isRunning) stop();
        else start(ctx, bangla, cb);
    }

    public void switchLanguage(boolean bangla) {
        this.isBangla = bangla;
        if (isRunning && appCtx != null && callback != null) {
            destroyRecognizer();
            listenOnce();
        }
    }

    public void start(Context ctx, boolean bangla, VoiceCallback cb) {
        if (!SpeechRecognizer.isRecognitionAvailable(ctx)) {
            cb.onStatus("ভয়েস সাপোর্ট নেই");
            return;
        }
        this.appCtx = ctx.getApplicationContext();
        this.isBangla = bangla;
        this.callback = cb;
        this.isRunning = true;
        cb.onStateChanged(true);
        listenOnce();
    }

    private void listenOnce() {
        if (!isRunning || appCtx == null) return;
        destroyRecognizer();
        recognizer = SpeechRecognizer.createSpeechRecognizer(appCtx);
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, isBangla ? "bn-BD" : "en-US");

        recognizer.setRecognitionListener(new RecognitionListener() {
            public void onReadyForSpeech(Bundle p) { callback.onStatus(isBangla ? "এখনই বলুন..." : "Speak now..."); }
            public void onBeginningOfSpeech() { callback.onStatus(isBangla ? "শোনা হচ্ছে..." : "Listening..."); }
            public void onRmsChanged(float v) {}
            public void onBufferReceived(byte[] b) {}
            public void onEndOfSpeech() {}
            public void onError(int e) { restartLoop(); }
            public void onResults(Bundle r) {
                ArrayList<String> list = r.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (list != null && !list.isEmpty()) callback.onResult(list.get(0) + " ");
                restartLoop();
            }
            public void onPartialResults(Bundle p) {}
            public void onEvent(int t, Bundle p) {}
        });
        recognizer.startListening(intent);
    }

    private void restartLoop() {
        if (!isRunning) return;
        new Handler(Looper.getMainLooper()).postDelayed(this::listenOnce, 150);
    }

    private void destroyRecognizer() {
        if (recognizer != null) {
            try { recognizer.destroy(); } catch (Exception ignored) {}
            recognizer = null;
        }
    }

    public void stop() {
        isRunning = false;
        destroyRecognizer();
        if (callback != null) callback.onStateChanged(false);
    }
}
