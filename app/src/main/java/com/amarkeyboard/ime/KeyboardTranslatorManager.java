package com.amarkeyboard.ime.translator;

import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import com.amarkeyboard.ime.core.AmarKeyboardService;
import com.amarkeyboard.ime.layout.KeyboardThemeHelper;
import com.google.mlkit.common.model.DownloadConditions;
import com.google.mlkit.nl.translate.TranslateLanguage;
import com.google.mlkit.nl.translate.Translation;
import com.google.mlkit.nl.translate.Translator;
import com.google.mlkit.nl.translate.TranslatorOptions;
import java.util.LinkedHashMap;
import java.util.Map;

public class KeyboardTranslatorManager {

    private final Context context;
    private final AmarKeyboardService service;
    private final Runnable onBackToKeyboard;
    private final Map<String, String> languages = new LinkedHashMap<>();

    public KeyboardTranslatorManager(Context context, AmarKeyboardService service, Runnable onBackToKeyboard) {
        this.context = context;
        this.service = service;
        this.onBackToKeyboard = onBackToKeyboard;
        initLanguages();
    }

    private void initLanguages() {
        languages.put("বাংলা (Bangla)", TranslateLanguage.BENGALI);
        languages.put("English (ইংরেজি)", TranslateLanguage.ENGLISH);
        languages.put("العربية (আরবি)", TranslateLanguage.ARABIC);
        languages.put("हिन्दी (হিন্দি)", TranslateLanguage.HINDI);
        languages.put("اردو (উর্দু)", TranslateLanguage.URDU);
        languages.put("Español (স্প্যানিশ)", TranslateLanguage.SPANISH);
        languages.put("Français (ফ্রেঞ্চ)", TranslateLanguage.FRENCH);
        languages.put("Deutsch (জার্মান)", TranslateLanguage.GERMAN);
        languages.put("日本語 (জাপানিজ)", TranslateLanguage.JAPANESE);
        languages.put("한국어 (কোরিয়ান)", TranslateLanguage.KOREAN);
        languages.put("中文 (চাইনিজ)", TranslateLanguage.CHINESE);
        languages.put("Русский (রাশিয়ান)", TranslateLanguage.RUSSIAN);
    }

    public View createTranslatorView() {
        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setBackgroundColor(Color.parseColor("#E2E8F0"));
        container.setPadding(12, 10, 12, 14);

        LinearLayout topBar = new LinearLayout(context);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setPadding(0, 0, 0, 8);

        Button backBtn = new Button(context);
        backBtn.setText("⬅️ কীবোর্ডে ফিরুন");
        backBtn.setTextSize(13f);
        backBtn.setAllCaps(false);
        KeyboardThemeHelper.styleSpecialKey(backBtn);
        backBtn.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 90));
        backBtn.setOnClickListener(v -> onBackToKeyboard.run());
        topBar.addView(backBtn);
        container.addView(topBar);

        LinearLayout langRow = new LinearLayout(context);
        langRow.setOrientation(LinearLayout.HORIZONTAL);
        langRow.setPadding(0, 4, 0, 8);

        String[] langNames = languages.keySet().toArray(new String[0]);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_dropdown_item, langNames);

        Spinner fromSpinner = new Spinner(context);
        fromSpinner.setAdapter(adapter);
        fromSpinner.setSelection(0);

        Spinner toSpinner = new Spinner(context);
        toSpinner.setAdapter(adapter);
        toSpinner.setSelection(1);

        LinearLayout.LayoutParams spinParams = new LinearLayout.LayoutParams(0, 95, 1f);
        spinParams.setMargins(4, 0, 4, 0);
        fromSpinner.setLayoutParams(spinParams);
        toSpinner.setLayoutParams(spinParams);
        KeyboardThemeHelper.styleNormalKey(fromSpinner);
        KeyboardThemeHelper.styleNormalKey(toSpinner);

        langRow.addView(fromSpinner);
        langRow.addView(toSpinner);
        container.addView(langRow);

        EditText inputBox = new EditText(context);
        inputBox.setHint("এখানে লিখুন বা পেস্ট করুন...");
        inputBox.setTextSize(15f);
        inputBox.setTextColor(Color.BLACK);
        inputBox.setPadding(16, 16, 16, 16);
        KeyboardThemeHelper.styleNormalKey(inputBox);
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 130);
        inputParams.setMargins(4, 4, 4, 8);
        inputBox.setLayoutParams(inputParams);
        container.addView(inputBox);

        TextView statusText = new TextView(context);
        statusText.setText("অনুবাদ করতে নিচের বাটনে চাপ দিন");
        statusText.setTextColor(Color.DKGRAY);
        statusText.setTextSize(13f);
        statusText.setPadding(8, 4, 8, 8);
        container.addView(statusText);

        Button translateBtn = new Button(context);
        translateBtn.setText("🌐 অনুবাদ করে বসান");
        translateBtn.setTextColor(Color.WHITE);
        translateBtn.setTextSize(14f);
        translateBtn.setAllCaps(false);
        KeyboardThemeHelper.styleActionKey(translateBtn);
        translateBtn.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 100));

        translateBtn.setOnClickListener(v -> {
            String text = inputBox.getText().toString().trim();
            if (text.isEmpty()) {
                statusText.setText("দয়া করে কিছু লিখুন!");
                return;
            }

            String sourceLang = languages.get(fromSpinner.getSelectedItem().toString());
            String targetLang = languages.get(toSpinner.getSelectedItem().toString());

            statusText.setText("অনুবাদ হচ্ছে (প্রথমবার ভাষা ডাউনলোড হতে একটু সময় লাগতে পারে)...");

            TranslatorOptions options = new TranslatorOptions.Builder()
                    .setSourceLanguage(sourceLang)
                    .setTargetLanguage(targetLang)
                    .build();

            Translator translator = Translation.getClient(options);
            DownloadConditions conditions = new DownloadConditions.Builder().build();

            translator.downloadModelIfNeeded(conditions)
                    .addOnSuccessListener(unused -> translator.translate(text)
                            .addOnSuccessListener(translatedText -> {
                                service.commitText(translatedText);
                                statusText.setText("সফল: " + translatedText);
                                inputBox.setText("");
                                translator.close();
                            })
                            .addOnFailureListener(e -> {
                                statusText.setText("অনুবাদ ব্যর্থ হয়েছে: " + e.getMessage());
                                translator.close();
                            }))
                    .addOnFailureListener(e -> {
                        statusText.setText("ভাষা ডাউনলোড ব্যর্থ: ইন্টারনেট সংযোগ চেক করুন।");
                        translator.close();
                    });
        });

        container.addView(translateBtn);
        return container;
    }
                      }
