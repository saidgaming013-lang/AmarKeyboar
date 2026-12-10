package com.amarkeyboard.ime.layout;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public class VoiceBarHelper {

    public enum VoiceAction {
        CONFIRM,
        CANCEL
    }

    public interface VoicePanelListener {
        void onVoiceHoldStart();
        void onVoiceHoldRelease(VoiceAction action);
    }

    public interface LanguageToggleCallback {
        void onLanguageChanged(boolean isBangla);
    }

    private final Context context;
    private final VoicePanelListener listener;

    private FrameLayout overlayView;
    private TextView hintText;
    private TextView liveResultText;
    private WaveformDotsView waveformView;
    private TextView leftActionBtn;
    private TextView rightActionBtn;

    private boolean isHolding = false;
    private float downX = 0f;
    private float downY = 0f;
    private VoiceAction selectedAction = VoiceAction.CONFIRM;

    public VoiceBarHelper(Context context, VoicePanelListener listener) {
        this.context = context;
        this.listener = listener;
        initView();
    }

    // KeyboardViewManager থেকে যে মেথডটি ডাকা হয় সেটি এখানে যুক্ত করা হলো
    public static View buildVoiceBar(
            Context context,
            LinearLayout suggestionBar,
            String voiceStatus,
            boolean isVoiceBangla,
            LanguageToggleCallback callback
    ) {
        LinearLayout bar = new LinearLayout(context);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(12, 8, 12, 8);
        bar.setBackgroundColor(Color.parseColor("#2A2F37"));

        TextView statusTv = new TextView(context);
        statusTv.setText(voiceStatus != null ? voiceStatus : "ভয়েস মোড");
        statusTv.setTextColor(Color.parseColor("#E8EAED"));
        statusTv.setTextSize(13f);
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        );
        bar.addView(statusTv, statusLp);

        TextView langBtn = new TextView(context);
        langBtn.setText(isVoiceBangla ? "বাংলা" : "English");
        langBtn.setTextColor(Color.parseColor("#FFFFFF"));
        langBtn.setTextSize(12.5f);
        langBtn.setGravity(Gravity.CENTER);
        langBtn.setPadding(20, 10, 20, 10);

        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor("#0F9D58"));
        gd.setCornerRadius(24f);
        langBtn.setBackground(gd);

        final boolean[] currentBangla = {isVoiceBangla};
        langBtn.setOnClickListener(v -> {
            currentBangla[0] = !currentBangla[0];
            langBtn.setText(currentBangla[0] ? "বাংলা" : "English");
            if (callback != null) {
                callback.onLanguageChanged(currentBangla[0]);
            }
        });

        bar.addView(langBtn);
        return bar;
    }

    private void initView() {
        overlayView = new FrameLayout(context);
        overlayView.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        overlayView.setBackgroundColor(Color.parseColor("#E8EEF5"));
        overlayView.setVisibility(View.GONE);
        overlayView.setClickable(true);

        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setGravity(Gravity.CENTER);
        container.setPadding(24, 20, 24, 20);
        overlayView.addView(container, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        hintText = new TextView(context);
        hintText.setText("ছেড়ে দিলে লেখা বসবে • বামে স্লাইড করলে বাতিল");
        hintText.setTextColor(Color.parseColor("#4B5563"));
        hintText.setTextSize(13.5f);
        hintText.setGravity(Gravity.CENTER);
        container.addView(hintText);

        liveResultText = new TextView(context);
        liveResultText.setText("কথা বলুন...");
        liveResultText.setTextColor(Color.parseColor("#111827"));
        liveResultText.setTextSize(17f);
        liveResultText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams liveParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        liveParams.topMargin = 10;
        liveParams.bottomMargin = 10;
        container.addView(liveResultText, liveParams);

        waveformView = new WaveformDotsView(context);
        LinearLayout.LayoutParams waveParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                90
        );
        waveParams.bottomMargin = 14;
        container.addView(waveformView, waveParams);

        LinearLayout bottomRow = new LinearLayout(context);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.setGravity(Gravity.CENTER);
        container.addView(bottomRow);

        leftActionBtn = createPill("বাতিল", "#FFFFFF", "#1F2937");
        rightActionBtn = createPill("বসানো হবে", "#0F9D58", "#FFFFFF");

        LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(0, 110, 1f);
        leftLp.setMarginEnd(14);
        bottomRow.addView(leftActionBtn, leftLp);

        LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(0, 110, 1f);
        rightLp.setMarginStart(14);
        bottomRow.addView(rightActionBtn, rightLp);
    }

    private TextView createPill(String text, String bgHex, String textHex) {
        TextView btn = new TextView(context);
        btn.setText(text);
        btn.setTextColor(Color.parseColor(textHex));
        btn.setTextSize(15f);
        btn.setGravity(Gravity.CENTER);

        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(bgHex));
        gd.setCornerRadius(45f);
        btn.setBackground(gd);
        return btn;
    }

    public View getView() {
        return overlayView;
    }

    public void attachTo(ViewGroup root) {
        if (root != null && overlayView.getParent() == null) {
            root.addView(overlayView);
        }
    }

    public void showVoiceOverlay() {
        selectedAction = VoiceAction.CONFIRM;
        liveResultText.setText("কথা বলুন...");
        updateActionState();
        overlayView.setVisibility(View.VISIBLE);
        waveformView.setActive(true);
    }

    public void hideVoiceOverlay() {
        isHolding = false;
        waveformView.setActive(false);
        overlayView.setVisibility(View.GONE);
    }

    public void updateLiveText(String text) {
        if (text != null && !text.trim().isEmpty()) {
            liveResultText.setText(text);
        }
    }

    public String getCurrentText() {
        CharSequence cs = liveResultText.getText();
        return cs != null ? cs.toString() : "";
    }

    private void updateActionState() {
        if (selectedAction == VoiceAction.CANCEL) {
            hintText.setText("ছেড়ে দিলে বাতিল হবে");
            leftActionBtn.setAlpha(1.0f);
            rightActionBtn.setAlpha(0.4f);
        } else {
            hintText.setText("ছেড়ে দিলে লেখা বসবে • বামে স্লাইড করলে বাতিল");
            leftActionBtn.setAlpha(0.4f);
            rightActionBtn.setAlpha(1.0f);
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    public void attachHoldGesture(View button) {
        if (button == null) return;

        button.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = event.getRawX();
                    downY = event.getRawY();
                    isHolding = true;
                    showVoiceOverlay();
                    if (listener != null) {
                        listener.onVoiceHoldStart();
                    }
                    return true;

                case MotionEvent.ACTION_MOVE:
                    if (!isHolding) return false;
                    float dx = event.getRawX() - downX;
                    float dy = event.getRawY() - downY;

                    VoiceAction nextAction = VoiceAction.CONFIRM;
                    if (dx < -70f && Math.abs(dx) > Math.abs(dy)) {
                        nextAction = VoiceAction.CANCEL;
                    } else if (dx > 70f || dy < -80f) {
                        nextAction = VoiceAction.CONFIRM;
                    }

                    if (nextAction != selectedAction) {
                        selectedAction = nextAction;
                        updateActionState();
                    }
                    return true;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (isHolding) {
                        VoiceAction finalAction = selectedAction;
                        hideVoiceOverlay();
                        if (listener != null) {
                            listener.onVoiceHoldRelease(finalAction);
                        }
                    }
                    return true;

                default:
                    return false;
            }
        });
    }

    private static class WaveformDotsView extends View {
        private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean active = false;
        private float phase = 0f;

        WaveformDotsView(Context context) {
            super(context);
            dotPaint.setColor(Color.parseColor("#0F9D58"));
        }

        void setActive(boolean active) {
            this.active = active;
            if (active) {
                postInvalidateOnAnimation();
            } else {
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int count = 9;
            float spacing = getWidth() / (float) (count + 1);
            float centerY = getHeight() / 2f;

            for (int i = 1; i <= count; i++) {
                float cx = spacing * i;
                float radius = active
                        ? 8f + (float) Math.abs(Math.sin(phase + i * 0.7f)) * 12f
                        : 7f;
                canvas.drawCircle(cx, centerY, radius, dotPaint);
            }

            if (active) {
                phase += 0.25f;
                postInvalidateOnAnimation();
            }
        }
    }
}
