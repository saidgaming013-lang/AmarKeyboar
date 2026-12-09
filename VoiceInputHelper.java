package com.amarkeyboard.ime.core;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import java.util.ArrayList;

public class VoiceInputHelper {
    public interface VoiceCallback {
        void onStatus(String status);
        void onResult(String text);
        void onDone();
    }

    private SpeechRecognizer recognizer;

    public void start(Context ctx, boolean isBangla, VoiceCallback cb) {
        if (!SpeechRecognizer.isRecognitionAvailable(ctx)) {
            cb.onStatus("ভয়েস সাপোর্ট নেই");
            return;
        }
        stop();
        recognizer = SpeechRecognizer.createSpeechRecognizer(ctx);
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, isBangla ? "bn-BD" : "en-US");
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);

        recognizer.setRecognitionListener(new RecognitionListener() {
            public void onReadyForSpeech(Bundle p) { cb.onStatus("এখনই বলুন"); }
            public void onBeginningOfSpeech() { cb.onStatus("শোনা হচ্ছে..."); }
            public void onRmsChanged(float v) {}
            public void onBufferReceived(byte[] b) {}
            public void onEndOfSpeech() { cb.onStatus("প্রসেস হচ্ছে..."); }
            public void onError(int e) { cb.onStatus("আবার চেষ্টা করুন"); cb.onDone(); }
            public void onResults(Bundle r) {
                ArrayList<String> list = r.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (list != null && !list.isEmpty()) cb.onResult(list.get(0) + " ");
                cb.onDone();
            }
            public void onPartialResults(Bundle p) {}
            public void onEvent(int t, Bundle p) {}
        });
        recognizer.startListening(intent);
    }

    public void stop() {
        if (recognizer != null) { recognizer.destroy(); recognizer = null; }
    }
}
