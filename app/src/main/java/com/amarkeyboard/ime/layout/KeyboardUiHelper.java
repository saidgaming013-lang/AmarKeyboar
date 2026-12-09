package com.amarkeyboard.ime.layout;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.PopupWindow;

public class KeyboardUiHelper {

    public interface OnSelectListener {
        void onSelect(String text);
    }

    public static GradientDrawable makeRoundedBg(String hexColor, float radius) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(radius);
        bg.setColor(Color.parseColor(hexColor));
        return bg;
    }

    public static Button makeCircleBtn(Context ctx, String icon, View.OnClickListener l) {
        Button btn = new Button(ctx);
        btn.setText(icon);
        btn.setTextSize(17f);
        btn.setTextColor(Color.parseColor("#3E362E"));
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(Color.parseColor("#EAE0D5"));
        btn.setBackground(bg);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(86, 86);
        p.setMargins(4, 0, 4, 0);
        btn.setLayoutParams(p);
        btn.setOnClickListener(l);
        return btn;
    }

    public static Button makeMiniTool(Context ctx, String label, View.OnClickListener l) {
        Button btn = new Button(ctx);
        btn.setText(label);
        btn.setTextSize(13f);
        btn.setAllCaps(false);
        btn.setTextColor(Color.parseColor("#3E362E"));
        btn.setBackgroundColor(Color.TRANSPARENT);
        btn.setLayoutParams(new LinearLayout.LayoutParams(0, -1, 1f));
        btn.setOnClickListener(l);
        return btn;
    }

    public static void showConjunctPopup(Context ctx, View anchor, String[] conjuncts, OnSelectListener listener) {
        LinearLayout popLayout = new LinearLayout(ctx);
        popLayout.setOrientation(LinearLayout.HORIZONTAL);
        popLayout.setPadding(10, 10, 10, 10);
        GradientDrawable bg = makeRoundedBg("#FFFFFF", 22f);
        bg.setStroke(2, Color.parseColor("#D6C7B2"));
        popLayout.setBackground(bg);

        PopupWindow popup = new PopupWindow(popLayout, -2, -2, true);
        popup.setElevation(10f);

        for (String c : conjuncts) {
            Button b = new Button(ctx);
            b.setText(c);
            b.setTextSize(20f);
            b.setTextColor(Color.BLACK);
            b.setBackgroundColor(Color.TRANSPARENT);
            b.setLayoutParams(new LinearLayout.LayoutParams(100, 100));
            b.setOnClickListener(v -> {
                listener.onSelect(c);
                popup.dismiss();
            });
            popLayout.addView(b);
        }
        popup.showAsDropDown(anchor, -40, -230);
    }
}
