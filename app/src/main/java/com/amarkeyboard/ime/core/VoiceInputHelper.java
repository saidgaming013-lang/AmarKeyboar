package com.amarkeyboard.ime.core;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;

import java.util.ArrayList;

public class VoiceInputHelper {

    public interface VoiceListener {
        void onListeningStarted();
        void onLiveText(String partialText);
        void onFinalText(String finalText);
        void onVoiceError(String message);
    }

    private final Context context;
    private final VoiceListener listener;
    private SpeechRecognizer recognizer;

    public VoiceInputHelper(Context context, VoiceListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void startBanglaVoice(String langCode) {
        stopVoice();

        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            if (listener != null) {
                listener.onVoiceError("ফোনে স্পিচ সার্ভিস পাওয়া যাচ্ছে না");
            }
            return;
        }

        recognizer = SpeechRecognizer.createSpeechRecognizer(context);
        recognizer.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onReadyForSpeech(Bundle params) {
                if (listener != null) {
                    listener.onListeningStarted();
                }
            }

            @Override
            public void onBeginningOfSpeech() {}

            @Override
            public void onRmsChanged(float rmsdB) {}

            @Override
            public void onBufferReceived(byte[] buffer) {}

            @Override
            public void onEndOfSpeech() {}

            @Override
            public void onError(int error) {
                if (listener != null) {
                    listener.onVoiceError("ভয়েস ত্রুটি কোড: " + error);
                }
            }

            @Override
            public void onPartialResults(Bundle partialResults) {
                if (listener != null && partialResults != null) {
                    ArrayList<String> list = partialResults.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (list != null && !list.isEmpty()) {
                        listener.onLiveText(list.get(0));
                    }
                }
            }

            @Override
            public void onResults(Bundle results) {
                if (listener != null && results != null) {
                    ArrayList<String> list = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (list != null && !list.isEmpty()) {
                        listener.onFinalText(list.get(0));
                    }
                }
            }

            @Override
            public void onEvent(int eventType, Bundle params) {}
        });

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, (langCode != null && !langCode.isEmpty()) ? langCode : "bn-BD");
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);

        recognizer.startListening(intent);
    }

    public void stopVoice() {
        if (recognizer != null) {
            try {
                recognizer.stopListening();
                recognizer.destroy();
            } catch (Exception ignored) {}
            recognizer = null;
        }
    }
}
