package com.amarkeyboard.ime.layout;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public class VoiceBarHelper {

    public enum Action {
        CONFIRM,
        CANCEL
    }

    public interface Listener {
        void onRecordingStart();
        void onRecordingEnd(Action action);
    }

    private final Context context;
    private final Listener listener;

    private FrameLayout overlayPanel;
    private TextView statusText;
    private TextView previewText;
    private TextView cancelBtn;
    private TextView confirmBtn;

    private boolean isRecording = false;
    private float startX = 0f;
    private float startY = 0f;
    private Action currentAction = Action.CONFIRM;

    public VoiceBarHelper(Context context, Listener listener) {
        this.context = context;
        this.listener = listener;
        buildOverlayPanel();
    }

    private void buildOverlayPanel() {
        overlayPanel = new FrameLayout(context);
        overlayPanel.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        overlayPanel.setBackgroundColor(Color.parseColor("#E6EAF0"));
        overlayPanel.setVisibility(View.GONE);
        overlayPanel.setClickable(true);

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        content.setPadding(24, 24, 24, 24);
        FrameLayout.LayoutParams contentParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
        overlayPanel.addView(content, contentParams);

        statusText = new TextView(context);
        statusText.setText("ছেড়ে দিলে লেখা বসবে • বামে স্লাইড করলে বাতিল");
        statusText.setTextColor(Color.parseColor("#374151"));
        statusText.setTextSize(14f);
        statusText.setGravity(Gravity.CENTER);
        content.addView(statusText);

        previewText = new TextView(context);
        previewText.setText("শুনছি...");
        previewText.setTextColor(Color.parseColor("#111827"));
        previewText.setTextSize(18f);
        previewText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        previewParams.topMargin = 20;
        previewParams.bottomMargin = 24;
        content.addView(previewText, previewParams);

        LinearLayout buttonsRow = new LinearLayout(context);
        buttonsRow.setOrientation(LinearLayout.HORIZONTAL);
        buttonsRow.setGravity(Gravity.CENTER);
        content.addView(buttonsRow);

        cancelBtn = makeButton("বাতিল", "#FFFFFF", "#111827");
        confirmBtn = makeButton("বসানো হবে", "#10B981", "#FFFFFF");

        LinearLayout.LayoutParams leftParams = new LinearLayout.LayoutParams(0, 120, 1f);
        leftParams.setMarginEnd(16);
        buttonsRow.addView(cancelBtn, leftParams);

        LinearLayout.LayoutParams rightParams = new LinearLayout.LayoutParams(0, 120, 1f);
        rightParams.setMarginStart(16);
        buttonsRow.addView(confirmBtn, rightParams);
    }

    private TextView makeButton(String label, String bgHex, String textHex) {
        TextView tv = new TextView(context);
        tv.setText(label);
        tv.setTextColor(Color.parseColor(textHex));
        tv.setTextSize(15f);
        tv.setGravity(Gravity.CENTER);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(bgHex));
        bg.setCornerRadius(40f);
        tv.setBackground(bg);
        return tv;
    }

    public View getOverlayView() {
        return overlayPanel;
    }

    public void attachToRoot(ViewGroup rootContainer) {
        if (rootContainer != null && overlayPanel.getParent() == null) {
            rootContainer.addView(overlayPanel);
        }
    }

    public void showPanel() {
        currentAction = Action.CONFIRM;
        previewText.setText("শুনছি...");
        updateActionUI();
        overlayPanel.setVisibility(View.VISIBLE);
    }

    public void hidePanel() {
        isRecording = false;
        overlayPanel.setVisibility(View.GONE);
    }

    public void setPreviewText(String text) {
        if (text != null && !text.trim().isEmpty()) {
            previewText.setText(text);
        }
    }

    public String getPreviewText() {
        CharSequence cs = previewText.getText();
        return cs != null ? cs.toString() : "";
    }

    private void updateActionUI() {
        if (currentAction == Action.CANCEL) {
            statusText.setText("ছেড়ে দিলে বাতিল হবে");
            cancelBtn.setAlpha(1.0f);
            confirmBtn.setAlpha(0.45f);
        } else {
            statusText.setText("ছেড়ে দিলে লেখা বসবে • বামে স্লাইড করলে বাতিল");
            cancelBtn.setAlpha(0.45f);
            confirmBtn.setAlpha(1.0f);
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    public void bindHoldTrigger(View triggerView) {
        if (triggerView == null) return;

        triggerView.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    startX = event.getRawX();
                    startY = event.getRawY();
                    isRecording = true;
                    showPanel();
                    if (listener != null) {
                        listener.onRecordingStart();
                    }
                    return true;

                case MotionEvent.ACTION_MOVE:
                    if (!isRecording) return false;
                    float dx = event.getRawX() - startX;
                    float dy = event.getRawY() - startY;

                    Action next = Action.CONFIRM;
                    if (dx < -70f && Math.abs(dx) > Math.abs(dy)) {
                        next = Action.CANCEL;
                    } else if (dx > 70f || dy < -80f) {
                        next = Action.CONFIRM;
                    }

                    if (next != currentAction) {
                        currentAction = next;
                        updateActionUI();
                    }
                    return true;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (isRecording) {
                        Action finalAction = currentAction;
                        hidePanel();
                        if (listener != null) {
                            listener.onRecordingEnd(finalAction);
                        }
                    }
                    return true;

                default:
                    return false;
            }
        });
    }
}
