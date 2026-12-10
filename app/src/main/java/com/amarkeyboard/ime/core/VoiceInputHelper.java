package com.amarkeyboard.ime.core;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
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

        try {
            if (SpeechRecognizer.isRecognitionAvailable(context)) {
                recognizer = SpeechRecognizer.createSpeechRecognizer(context);
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    && SpeechRecognizer.isOnDeviceRecognitionAvailable(context)) {
                recognizer = SpeechRecognizer.createOnDeviceSpeechRecognizer(context);
            }
        } catch (Exception e) {
            recognizer = null;
        }

        if (recognizer == null) {
            if (listener != null) {
                listener.onVoiceError("ফোনে Google/Speech সার্ভিস ইনস্টল বা চালু নেই");
            }
            return;
        }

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
                    listener.onVoiceError(getErrorMessage(error));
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

        try {
            recognizer.startListening(intent);
        } catch (Exception e) {
            if (listener != null) {
                listener.onVoiceError("ভয়েস চালু করা যায়নি: " + e.getMessage());
            }
        }
    }

    private String getErrorMessage(int error) {
        switch (error) {
            case SpeechRecognizer.ERROR_AUDIO:
                return "অডিও রেকর্ড সমস্যা";
            case SpeechRecognizer.ERROR_CLIENT:
                return "ক্লায়েন্ট ত্রুটি";
            case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS:
                return "মাইক্রোফোন অনুমতি দিন";
            case SpeechRecognizer.ERROR_NETWORK:
            case SpeechRecognizer.ERROR_NETWORK_TIMEOUT:
                return "ইন্টারনেট সংযোগ চেক করুন";
            case SpeechRecognizer.ERROR_NO_MATCH:
                return "কথা স্পষ্ট বোঝা যায়নি";
            case SpeechRecognizer.ERROR_RECOGNIZER_BUSY:
                return "স্পিচ সার্ভিস ব্যস্ত";
            case SpeechRecognizer.ERROR_SERVER:
                return "সার্ভার ত্রুটি";
            case SpeechRecognizer.ERROR_SPEECH_TIMEOUT:
                return "কোনো কথা শোনা যায়নি";
            default:
                return "ভয়েস ত্রুটি কোড: " + error;
        }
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
