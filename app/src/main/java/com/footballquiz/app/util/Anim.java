package com.footballquiz.app.util;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

import java.util.Locale;

/** Petites animations réutilisables. */
public final class Anim {

    private Anim() {
    }

    public static void shake(View v) {
        ObjectAnimator a = ObjectAnimator.ofFloat(v, "translationX", 0, 18, -18, 12, -12, 6, -6, 0);
        a.setDuration(420);
        a.start();
    }

    public static void pop(View v) {
        v.setScaleX(0.85f);
        v.setScaleY(0.85f);
        v.animate().scaleX(1f).scaleY(1f).setDuration(320)
                .setInterpolator(new OvershootInterpolator(2.2f)).start();
    }

    public static void pulse(View v) {
        v.animate().scaleX(1.12f).scaleY(1.12f).setDuration(120).withEndAction(() ->
                v.animate().scaleX(1f).scaleY(1f).setDuration(160).start()).start();
    }

    public static void enter(View v, long delayMs) {
        v.setAlpha(0f);
        v.setTranslationY(Ui.dp(v.getContext(), 18));
        v.animate().alpha(1f).translationY(0f).setStartDelay(delayMs).setDuration(380)
                .setInterpolator(new DecelerateInterpolator(1.6f)).start();
    }

    public static void fadeIn(View v) {
        v.setAlpha(0f);
        v.setVisibility(View.VISIBLE);
        v.animate().alpha(1f).setDuration(220).start();
    }

    /** Compteur animé : 0 → valeur. */
    public static void countUp(TextView tv, int to, String format, long durationMs) {
        ValueAnimator anim = ValueAnimator.ofInt(0, to);
        anim.setDuration(durationMs);
        anim.setInterpolator(new DecelerateInterpolator());
        anim.addUpdateListener(a ->
                tv.setText(String.format(Locale.FRANCE, format, (int) a.getAnimatedValue())));
        anim.start();
    }
}
