package com.amarkeyboard.ime.layout;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

public class KeyboardThemeHelper {

    public static void styleNormalKey(View view) {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setCornerRadius(18f);
        shape.setColor(Color.WHITE);
        shape.setStroke(1, Color.parseColor("#D1D5DB"));
        view.setBackground(shape);
        view.setElevation(3f);
    }

    public static void styleSpecialKey(View view) {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setCornerRadius(18f);
        shape.setColor(Color.parseColor("#CBD5E1"));
        view.setBackground(shape);
        view.setElevation(2f);
    }

    public static void styleActionKey(View view) {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setCornerRadius(18f);
        shape.setColor(Color.parseColor("#2563EB"));
        view.setBackground(shape);
        view.setElevation(3f);
    }
}
