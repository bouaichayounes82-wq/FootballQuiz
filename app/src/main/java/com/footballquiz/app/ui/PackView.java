package com.footballquiz.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;

import com.footballquiz.app.R;
import com.footballquiz.app.data.PackManager;

import java.util.Locale;

/** Pochette de pack dessinée (aluminium brillant, couleur selon le pack). */
public class PackView extends View {

    public static final float RATIO = 1.5f;

    private PackManager.Pack pack = PackManager.Pack.GOLD;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path path = new Path();
    private Drawable ball;

    public PackView(Context context) {
        this(context, null);
    }

    public PackView(Context context, AttributeSet attrs) {
        super(context, attrs);
        text.setTextAlign(Paint.Align.CENTER);
        ball = context.getDrawable(R.drawable.ic_ball);
    }

    public void setPack(PackManager.Pack pack) {
        this.pack = pack;
        setContentDescription(getContext().getString(pack.nameRes));
        invalidate();
    }

    public static int[] colorsFor(PackManager.Pack pack) {
        switch (pack) {
            case ICON: return new int[]{0xFFFFFFFF, 0xFFE8DAB2, 0xFFB08D3E};
            case ELITE: return new int[]{0xFF6A2BD6, 0xFF1E0E4A, 0xFF0B5E4C};
            case WELCOME: return new int[]{0xFF7CF2C3, 0xFF2EE59D, 0xFF0B7A52};
            default: return new int[]{0xFFFFE9A0, 0xFFE6B743, 0xFF9C6E16};
        }
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int w = MeasureSpec.getSize(widthSpec);
        int h = MeasureSpec.getSize(heightSpec);
        if (MeasureSpec.getMode(heightSpec) == MeasureSpec.EXACTLY && MeasureSpec.getMode(widthSpec) != MeasureSpec.EXACTLY) {
            w = Math.round(h / RATIO);
        }
        setMeasuredDimension(w, Math.round(w * RATIO));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        if (w == 0) return;
        int[] c = colorsFor(pack);
        boolean darkText = pack == PackManager.Pack.ICON || pack == PackManager.Pack.GOLD || pack == PackManager.Pack.WELCOME;
        int ink = darkText ? 0xFF2A1D05 : 0xFFFFFFFF;

        // Pochette avec bords dentelés en haut et en bas
        path.reset();
        float tooth = w / 14f;
        float top = h * 0.035f;
        float bottom = h - h * 0.035f;
        path.moveTo(0, top);
        for (int i = 0; i < 14; i++) {
            path.lineTo(tooth * i + tooth / 2f, 0);
            path.lineTo(tooth * (i + 1), top);
        }
        path.lineTo(w, bottom);
        for (int i = 14; i > 0; i--) {
            path.lineTo(tooth * i - tooth / 2f, h);
            path.lineTo(tooth * (i - 1), bottom);
        }
        path.close();
        paint.setShader(new LinearGradient(0, 0, w, h, c, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawPath(path, paint);

        int save = canvas.save();
        canvas.clipPath(path);
        // Reflets métalliques
        paint.setShader(new LinearGradient(0, 0, w, h * 0.6f,
                new int[]{0x00FFFFFF, 0x66FFFFFF, 0x00FFFFFF, 0x33FFFFFF, 0x00FFFFFF},
                new float[]{0.1f, 0.3f, 0.45f, 0.62f, 0.8f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);
        // Bandes de scellage
        paint.setColor(darkText ? 0x22000000 : 0x33FFFFFF);
        canvas.drawRect(0, h * 0.07f, w, h * 0.1f, paint);
        canvas.drawRect(0, h * 0.9f, w, h * 0.93f, paint);
        canvas.restoreToCount(save);

        // Ballon central dans un cercle
        float cx = w / 2f;
        float cy = h * 0.42f;
        float r = w * 0.27f;
        paint.setColor(darkText ? 0x26000000 : 0x33FFFFFF);
        canvas.drawCircle(cx, cy, r * 1.18f, paint);
        if (ball != null) {
            ball.setBounds((int) (cx - r), (int) (cy - r), (int) (cx + r), (int) (cy + r));
            ball.draw(canvas);
        }

        text.setColor(ink);
        text.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
        text.setTextSize(w * 0.11f);
        String name = getContext().getString(pack.nameRes).toUpperCase(Locale.FRANCE);
        while (text.measureText(name) > w * 0.86f && text.getTextSize() > w * 0.06f) {
            text.setTextSize(text.getTextSize() - w * 0.005f);
        }
        canvas.drawText(name, cx, h * 0.75f, text);
        text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        text.setTextSize(w * 0.06f);
        text.setLetterSpacing(0.2f);
        text.setColor((ink & 0x00FFFFFF) | 0xB0000000);
        canvas.drawText(getContext().getString(R.string.pack_one_card), cx, h * 0.83f, text);
        text.setLetterSpacing(0f);

        rect.set(0, 0, w, h);
    }
}
