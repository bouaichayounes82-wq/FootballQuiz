package com.footballquiz.app.util;

import android.content.Context;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;

import com.footballquiz.app.data.ProgressManager;

/**
 * Retours sonores et haptiques légers, sans fichier audio :
 * ToneGenerator pour le son, Vibrator pour l'haptique.
 * Respecte les réglages de l'utilisateur.
 */
public final class Fx {

    private final ProgressManager progress;
    private final Vibrator vibrator;
    private ToneGenerator tone;

    public Fx(Context context, ProgressManager progress) {
        this.progress = progress;
        this.vibrator = (Vibrator) context.getApplicationContext().getSystemService(Context.VIBRATOR_SERVICE);
    }

    public void correct() {
        play(ToneGenerator.TONE_PROP_ACK, 160);
        vibrate(25);
    }

    public void wrong() {
        play(ToneGenerator.TONE_PROP_NACK, 220);
        vibrate(140);
    }

    public void tick() {
        play(ToneGenerator.TONE_PROP_BEEP, 60);
    }

    public void success() {
        play(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 300);
        vibrate(60);
    }

    public void tap() {
        vibrate(10);
    }

    private void play(int toneType, int durationMs) {
        if (!progress.isSoundEnabled()) return;
        try {
            if (tone == null) {
                tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 70);
            }
            tone.startTone(toneType, durationMs);
        } catch (RuntimeException ignored) {
            // Certains appareils refusent la création du générateur : le jeu continue sans son.
            tone = null;
        }
    }

    @SuppressWarnings("deprecation")
    private void vibrate(long ms) {
        if (!progress.isVibrationEnabled() || vibrator == null || !vibrator.hasVibrator()) return;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(ms);
            }
        } catch (RuntimeException ignored) {
            // Vibration indisponible : sans conséquence.
        }
    }

    public void release() {
        if (tone != null) {
            tone.release();
            tone = null;
        }
    }
}
