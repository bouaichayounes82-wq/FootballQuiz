package com.footballquiz.app.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import java.util.Random;

/** Explosion de confettis (particules simples, sans bibliothèque). */
public class ConfettiView extends View {

    private static final int COUNT = 90;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random();
    private final float[] x = new float[COUNT], y = new float[COUNT], vx = new float[COUNT], vy = new float[COUNT];
    private final float[] rot = new float[COUNT], vr = new float[COUNT], size = new float[COUNT];
    private final int[] colors = new int[COUNT];
    private ValueAnimator animator;
    private long lastFrame;

    public ConfettiView(Context context) {
        this(context, null);
    }

    public ConfettiView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void burst(int... palette) {
        if (getWidth() == 0) return;
        float d = getResources().getDisplayMetrics().density;
        for (int i = 0; i < COUNT; i++) {
            x[i] = getWidth() / 2f;
            y[i] = getHeight() * 0.42f;
            double angle = random.nextDouble() * Math.PI * 2;
            float speed = (300 + random.nextFloat() * 700) * d;
            vx[i] = (float) Math.cos(angle) * speed;
            vy[i] = (float) Math.sin(angle) * speed - 300 * d;
            rot[i] = random.nextFloat() * 360;
            vr[i] = (random.nextFloat() - 0.5f) * 720;
            size[i] = (4 + random.nextFloat() * 6) * d;
            colors[i] = palette[random.nextInt(palette.length)];
        }
        if (animator != null) animator.cancel();
        lastFrame = 0;
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(2600);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a -> step(a.getAnimatedFraction()));
        animator.start();
    }

    private void step(float fraction) {
        long now = System.nanoTime();
        float dt = lastFrame == 0 ? 0.016f : Math.min(0.05f, (now - lastFrame) / 1e9f);
        lastFrame = now;
        float gravity = 1400 * getResources().getDisplayMetrics().density;
        for (int i = 0; i < COUNT; i++) {
            vy[i] += gravity * dt;
            vx[i] *= 0.985f;
            x[i] += vx[i] * dt;
            y[i] += vy[i] * dt;
            rot[i] += vr[i] * dt;
        }
        setAlpha(fraction < 0.75f ? 1f : (1f - fraction) / 0.25f);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (animator == null || !animator.isRunning()) return;
        for (int i = 0; i < COUNT; i++) {
            paint.setColor(colors[i]);
            canvas.save();
            canvas.rotate(rot[i], x[i], y[i]);
            canvas.drawRect(x[i] - size[i] / 2, y[i] - size[i] / 4, x[i] + size[i] / 2, y[i] + size[i] / 4, paint);
            canvas.restore();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) animator.cancel();
        super.onDetachedFromWindow();
    }
}
