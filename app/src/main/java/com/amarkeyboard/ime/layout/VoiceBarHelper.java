package com.amarkeyboard.ime.layout;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class VoiceBarHelper {

    public interface LangSwitchListener {
        void onSwitch(boolean isBangla);
    }

    public static void buildVoiceBar(Context ctx, LinearLayout bar, String status, boolean isBangla, LangSwitchListener listener) {
        bar.removeAllViews();

        TextView tv = new TextView(ctx);
        tv.setText(status);
        tv.setTextSize(15f);
        tv.setTextColor(Color.parseColor("#2B2520"));
        tv.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        tv.setPadding(12, 0, 4, 0);
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, -1, 1.5f));
        bar.addView(tv);

        bar.addView(makeChip(ctx, "বাংলা", isBangla, v -> listener.onSwitch(true)));
        bar.addView(makeChip(ctx, "EN", !isBangla, v -> listener.onSwitch(false)));
    }

    private static Button makeChip(Context ctx, String text, boolean active, View.OnClickListener l) {
        Button b = new Button(ctx);
        b.setText(text);
        b.setTextSize(12f);
        b.setAllCaps(false);
        b.setPadding(6, 0, 6, 0);
        b.setTextColor(active ? Color.WHITE : Color.parseColor("#2B2520"));
        b.setBackground(KeyboardUiHelper.makeRoundedBg(active ? "#3E362E" : "#E6DCCF", 18f));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, 68, 0.85f);
        p.setMargins(4, 10, 4, 10);
        b.setLayoutParams(p);
        b.setOnClickListener(l);
        return b;
    }
}
