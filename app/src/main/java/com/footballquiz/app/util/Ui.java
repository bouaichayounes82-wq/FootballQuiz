package com.footballquiz.app.util;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;

import java.text.NumberFormat;
import java.util.Locale;

/** Utilitaires d'interface. */
public final class Ui {

    private Ui() {
    }

    public static int dp(Context c, float value) {
        return Math.round(value * c.getResources().getDisplayMetrics().density);
    }

    public static int color(Context c, int res) {
        return c.getColor(res);
    }

    /** Teinte le fond d'une vue (forme blanche) avec une couleur de ressource. */
    public static void tintBackground(View v, int colorRes) {
        Drawable bg = v.getBackground();
        if (bg != null) {
            bg = bg.mutate();
            bg.setTintList(ColorStateList.valueOf(color(v.getContext(), colorRes)));
            v.setBackground(bg);
        }
    }

    public static void tint(ImageView v, int colorRes) {
        v.setImageTintList(ColorStateList.valueOf(color(v.getContext(), colorRes)));
    }

    public static String number(int value) {
        return NumberFormat.getIntegerInstance(Locale.FRANCE).format(value);
    }

    public static String time(int seconds) {
        int s = Math.max(0, seconds);
        return String.format(Locale.ROOT, "%02d:%02d", s / 60, s % 60);
    }

    public static String initials(String name) {
        if (name == null || name.trim().isEmpty()) return "?";
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) {
            return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase(Locale.ROOT);
        }
        return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(Locale.ROOT);
    }
}
