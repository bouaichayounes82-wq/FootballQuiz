package com.footballquiz.app.ui;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** Faisceaux lumineux en rotation, derrière une carte ou un pack. */
public class RaysView extends View {

    private static final int RAYS = 14;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path ray = new Path();
    private int color = 0xFF2EE59D;
    private ObjectAnimator spin;

    public RaysView(Context context) {
        this(context, null);
    }

    public RaysView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setColor(int color) {
        this.color = color;
        invalidate();
    }

    public void startSpin(long periodMs) {
        stopSpin();
        spin = ObjectAnimator.ofFloat(this, "rotation", 0f, 360f);
        spin.setDuration(periodMs);
        spin.setRepeatCount(ValueAnimator.INFINITE);
        spin.setInterpolator(new LinearInterpolator());
        spin.start();
    }

    public void stopSpin() {
        if (spin != null) {
            spin.cancel();
            spin = null;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        stopSpin();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float radius = (float) Math.hypot(cx, cy);
        int base = color & 0x00FFFFFF;

        paint.setShader(new RadialGradient(cx, cy, radius, new int[]{base | 0x70000000, base | 0x00000000},
                null, Shader.TileMode.CLAMP));
        for (int i = 0; i < RAYS; i++) {
            double a0 = Math.PI * 2 * i / RAYS;
            double a1 = a0 + Math.PI / RAYS * 0.55;
            ray.reset();
            ray.moveTo(cx, cy);
            ray.lineTo(cx + (float) Math.cos(a0) * radius, cy + (float) Math.sin(a0) * radius);
            ray.lineTo(cx + (float) Math.cos(a1) * radius, cy + (float) Math.sin(a1) * radius);
            ray.close();
            canvas.drawPath(ray, paint);
        }
        paint.setShader(new RadialGradient(cx, cy, radius * 0.45f, new int[]{base | 0x99000000, base | 0x00000000},
                null, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, radius * 0.45f, paint);
        paint.setShader(null);
    }
}
