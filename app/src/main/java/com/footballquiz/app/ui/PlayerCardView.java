package com.footballquiz.app.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import com.footballquiz.app.data.CardRepository;
import com.footballquiz.app.model.CardTier;
import com.footballquiz.app.model.Player;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Carte de joueur dessinée entièrement en code (aucune image requise) :
 * écusson, dégradé selon le niveau, note, poste, drapeau, club, buste au maillot du club,
 * nom et six statistiques, avec un reflet lumineux animable.
 *
 * Photo facultative : si une ressource {@code res/drawable-nodpi/player_<id>.png|jpg|webp}
 * existe (ex. player_p01.png), elle remplace le buste.
 */
public class PlayerCardView extends View {

    public static final float RATIO = 1.42f;

    private static final Map<String, Integer> PHOTO_IDS = new HashMap<>();

    private Player player;
    private boolean unlocked = true;
    private CardTier tier = CardTier.GOLD;
    private int[] ratings;
    private String[] labels;
    private Bitmap photo;

    private float shine = -1f;
    private ValueAnimator shineAnimator;

    private final Path shape = new Path();
    private final Path inner = new Path();
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emoji = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path tmp = new Path();

    private final Typeface black = Typeface.create("sans-serif-black", Typeface.NORMAL);
    private final Typeface medium = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    private final Typeface condensed = Typeface.create("sans-serif-condensed", Typeface.BOLD);

    public PlayerCardView(Context context) {
        this(context, null);
    }

    public PlayerCardView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PlayerCardView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        stroke.setStyle(Paint.Style.STROKE);
        text.setTextAlign(Paint.Align.CENTER);
        emoji.setTextAlign(Paint.Align.CENTER);
    }

    public void setPlayer(Player player, boolean unlocked) {
        this.player = player;
        this.unlocked = unlocked;
        this.tier = player == null ? CardTier.GOLD : CardRepository.tier(player);
        this.ratings = player == null ? null : CardRepository.ratings(player);
        this.labels = player == null ? null : CardRepository.statLabels(player);
        this.photo = unlocked && player != null ? loadPhoto(player) : null;
        setContentDescription(player == null || !unlocked ? "Carte verrouillée"
                : player.name + ", note " + ratings[0]);
        updateShaders();
        invalidate();
    }

    public Player getPlayer() {
        return player;
    }

    // ------------------------------------------------------------------ Reflet

    /** Position du reflet : de 0 (gauche) à 1 (droite) ; négatif = pas de reflet. */
    public void setShine(float value) {
        shine = value;
        invalidate();
    }

    public void startShineLoop(long periodMs) {
        stopShine();
        shineAnimator = ValueAnimator.ofFloat(-0.2f, 1.6f);
        shineAnimator.setDuration(periodMs);
        shineAnimator.setRepeatCount(ValueAnimator.INFINITE);
        shineAnimator.setInterpolator(new LinearInterpolator());
        shineAnimator.addUpdateListener(a -> setShine((float) a.getAnimatedValue()));
        shineAnimator.start();
    }

    public void sweepOnce() {
        stopShine();
        shineAnimator = ValueAnimator.ofFloat(-0.2f, 1.3f);
        shineAnimator.setDuration(900);
        shineAnimator.addUpdateListener(a -> setShine((float) a.getAnimatedValue()));
        shineAnimator.start();
    }

    public void stopShine() {
        if (shineAnimator != null) {
            shineAnimator.cancel();
            shineAnimator = null;
        }
        shine = -1f;
    }

    @Override
    protected void onDetachedFromWindow() {
        stopShine();
        super.onDetachedFromWindow();
    }

    // ------------------------------------------------------------- Dimensions

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int w = MeasureSpec.getSize(widthSpec);
        int h = MeasureSpec.getSize(heightSpec);
        int wMode = MeasureSpec.getMode(widthSpec);
        if (wMode == MeasureSpec.UNSPECIFIED || (MeasureSpec.getMode(heightSpec) == MeasureSpec.EXACTLY
                && wMode != MeasureSpec.EXACTLY && h > 0)) {
            w = Math.round(h / RATIO);
        }
        setMeasuredDimension(w, Math.round(w * RATIO));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        buildShape(w, h);
        updateShaders();
    }

    private void buildShape(float w, float h) {
        shape.reset();
        shape.moveTo(0.5f * w, 0);
        shape.quadTo(0.66f * w, 0.022f * h, 0.90f * w, 0.03f * h);
        shape.quadTo(w, 0.035f * h, w, 0.10f * h);
        shape.lineTo(w, 0.84f * h);
        shape.quadTo(w, 0.895f * h, 0.93f * w, 0.915f * h);
        shape.lineTo(0.60f * w, 0.985f * h);
        shape.quadTo(0.5f * w, h, 0.40f * w, 0.985f * h);
        shape.lineTo(0.07f * w, 0.915f * h);
        shape.quadTo(0, 0.895f * h, 0, 0.84f * h);
        shape.lineTo(0, 0.10f * h);
        shape.quadTo(0, 0.035f * h, 0.10f * w, 0.03f * h);
        shape.quadTo(0.34f * w, 0.022f * h, 0.5f * w, 0);
        shape.close();

        Matrix m = new Matrix();
        m.setScale(0.93f, 0.95f, w / 2f, h / 2f);
        shape.transform(m, inner);
    }

    private int[] palette() {
        if (!unlocked || player == null) return new int[]{0xFF1F2A3D, 0xFF121A28, 0xFF0B111C};
        switch (tier) {
            case ICON: return new int[]{0xFFFFFFFF, 0xFFEFE4C8, 0xFFC4A868};
            case ELITE: return new int[]{0xFF3A1478, 0xFF150C33, 0xFF07302B};
            default: return new int[]{0xFFFCEBA4, 0xFFE6BE55, 0xFFAD7F22};
        }
    }

    private int textColor() {
        if (!unlocked || player == null) return 0xFF6B7A92;
        switch (tier) {
            case ICON: return 0xFF2E2412;
            case ELITE: return 0xFFFFFFFF;
            default: return 0xFF3A2806;
        }
    }

    private int accentColor() {
        if (!unlocked || player == null) return 0xFF33476A;
        switch (tier) {
            case ICON: return 0xFFB08D3E;
            case ELITE: return 0xFF2EE59D;
            default: return 0xFF8A6317;
        }
    }

    private void updateShaders() {
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0) return;
        int[] c = palette();
        fill.setShader(new LinearGradient(0, 0, w, h, c, new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
    }

    // ------------------------------------------------------------------ Dessin

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        if (w == 0 || h == 0) return;

        canvas.drawPath(shape, fill);

        int save = canvas.save();
        canvas.clipPath(shape);
        drawDecor(canvas, w, h);
        if (player == null || !unlocked) {
            drawLocked(canvas, w, h);
        } else {
            drawPortrait(canvas, w, h);
            drawHeader(canvas, w, h);
            drawNameAndStats(canvas, w, h);
        }
        drawShine(canvas, w, h);
        canvas.restoreToCount(save);

        // Bordures
        stroke.setStrokeWidth(w * 0.012f);
        stroke.setColor(withAlpha(accentColor(), 200));
        canvas.drawPath(shape, stroke);
        stroke.setStrokeWidth(w * 0.006f);
        stroke.setColor(withAlpha(tier == CardTier.ELITE && unlocked ? 0xFF2EE59D : 0xFFFFFFFF, 110));
        canvas.drawPath(inner, stroke);
    }

    private void drawDecor(Canvas canvas, float w, float h) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        if (!unlocked || player == null) return;
        if (tier == CardTier.ELITE) {
            // Traits néon diagonaux
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(w * 0.008f);
            for (int i = 0; i < 6; i++) {
                float x = w * (0.1f + i * 0.22f);
                paint.setColor(i % 2 == 0 ? 0x332EE59D : 0x22A084FF);
                canvas.drawLine(x, 0, x - w * 0.6f, h * 0.6f, paint);
            }
            paint.setStyle(Paint.Style.FILL);
        } else {
            // Rayures douces
            paint.setColor(tier == CardTier.ICON ? 0x14B08D3E : 0x1FFFFFFF);
            for (int i = -2; i < 8; i++) {
                float x = w * i * 0.18f;
                tmp.reset();
                tmp.moveTo(x, 0);
                tmp.lineTo(x + w * 0.07f, 0);
                tmp.lineTo(x + w * 0.07f - w * 0.5f, h);
                tmp.lineTo(x - w * 0.5f, h);
                tmp.close();
                canvas.drawPath(tmp, paint);
            }
        }
        // Halo derrière le buste
        int glow = tier == CardTier.ELITE ? 0x552EE59D : 0x66FFFFFF;
        paint.setShader(new RadialGradient(w * 0.64f, h * 0.3f, w * 0.42f, glow, 0x00FFFFFF, Shader.TileMode.CLAMP));
        canvas.drawCircle(w * 0.64f, h * 0.3f, w * 0.42f, paint);
        paint.setShader(null);
    }

    private void drawHeader(Canvas canvas, float w, float h) {
        float cx = w * 0.205f;
        text.setColor(textColor());
        text.setTypeface(black);
        text.setTextSize(w * 0.17f);
        canvas.drawText(String.valueOf(ratings[0]), cx, h * 0.205f, text);

        text.setTypeface(medium);
        text.setTextSize(w * 0.072f);
        text.setLetterSpacing(0.04f);
        canvas.drawText(CardRepository.positionCode(player), cx, h * 0.268f, text);
        text.setLetterSpacing(0f);

        paint.setColor(withAlpha(textColor(), 90));
        canvas.drawRect(cx - w * 0.07f, h * 0.287f, cx + w * 0.07f, h * 0.287f + w * 0.006f, paint);

        String flag = CardRepository.flag(player);
        if (!flag.isEmpty()) {
            emoji.setTextSize(w * 0.095f);
            canvas.drawText(flag, cx, h * 0.36f, emoji);
        }

        String club = tier == CardTier.ICON ? "★" : CardRepository.clubCode(player.club);
        text.setTypeface(black);
        text.setTextSize(w * (club.length() > 2 ? 0.052f : 0.06f));
        float tw = Math.max(text.measureText(club), w * 0.07f) + w * 0.05f;
        rect.set(cx - tw / 2f, h * 0.385f, cx + tw / 2f, h * 0.43f);
        paint.setColor(withAlpha(textColor(), tier == CardTier.ELITE ? 40 : 34));
        canvas.drawRoundRect(rect, w * 0.025f, w * 0.025f, paint);
        canvas.drawText(club, cx, rect.centerY() - (text.ascent() + text.descent()) / 2f, text);
    }

    private void drawPortrait(Canvas canvas, float w, float h) {
        RectF area = new RectF(w * 0.30f, h * 0.065f, w * 0.96f, h * 0.585f);
        if (photo != null) {
            int save = canvas.save();
            tmp.reset();
            tmp.addRoundRect(area, w * 0.04f, w * 0.04f, Path.Direction.CW);
            canvas.clipPath(tmp);
            Rect src = centerCrop(photo.getWidth(), photo.getHeight(), area.width() / area.height());
            canvas.drawBitmap(photo, src, area, paint);
            canvas.restoreToCount(save);
            return;
        }
        drawBust(canvas, area, w);
    }

    /** Buste stylisé (façon statue) portant le maillot du club. */
    private void drawBust(Canvas canvas, RectF a, float w) {
        float rw = a.width();
        float rh = a.height();
        float cx = a.centerX();
        float hy = a.top + rh * 0.38f;
        float hr = rw * 0.205f;
        float sy = a.top + rh * 0.76f;
        int[] kit = CardRepository.kit(player);

        int[] tone;
        switch (tier) {
            case ICON: tone = new int[]{0xFFF6EED8, 0xFFC9B07A}; break;
            case ELITE: tone = new int[]{0xFF8A6AD8, 0xFF2E1F63}; break;
            default: tone = new int[]{0xFFF3DC98, 0xFFB98C2E}; break;
        }

        // Corps / maillot
        Path body = new Path();
        body.moveTo(a.left + rw * 0.02f, a.bottom);
        body.lineTo(a.left + rw * 0.02f, sy + rh * 0.16f);
        body.cubicTo(a.left + rw * 0.02f, sy + rh * 0.02f, a.left + rw * 0.2f, sy - rh * 0.02f,
                cx - rw * 0.15f, sy - rh * 0.05f);
        body.lineTo(cx + rw * 0.15f, sy - rh * 0.05f);
        body.cubicTo(a.right - rw * 0.2f, sy - rh * 0.02f, a.right - rw * 0.02f, sy + rh * 0.02f,
                a.right - rw * 0.02f, sy + rh * 0.16f);
        body.lineTo(a.right - rw * 0.02f, a.bottom);
        body.close();

        // Cou
        paint.setShader(new LinearGradient(0, hy, 0, sy, tone[0], tone[1], Shader.TileMode.CLAMP));
        rect.set(cx - rw * 0.105f, hy + hr * 0.4f, cx + rw * 0.105f, sy + rh * 0.02f);
        canvas.drawRoundRect(rect, rw * 0.03f, rw * 0.03f, paint);

        paint.setShader(new LinearGradient(a.left, sy, a.right, a.bottom, lighten(kit[0], 0.12f), darken(kit[0], 0.25f),
                Shader.TileMode.CLAMP));
        canvas.drawPath(body, paint);
        paint.setShader(null);

        int save = canvas.save();
        canvas.clipPath(body);
        if (kit[2] == 1) {
            paint.setColor(kit[1]);
            float stripe = rw * 0.09f;
            for (float x = cx - stripe * 0.5f - stripe * 4; x < a.right; x += stripe * 2) {
                canvas.drawRect(x, sy - rh * 0.1f, x + stripe, a.bottom + rh * 0.1f, paint);
            }
        } else if (kit[2] == 2) {
            paint.setColor(0xFFF4F4F4);
            canvas.drawRect(cx - rw * 0.11f, sy - rh * 0.1f, cx + rw * 0.11f, a.bottom + rh, paint);
            paint.setColor(kit[1]);
            canvas.drawRect(cx - rw * 0.08f, sy - rh * 0.1f, cx + rw * 0.08f, a.bottom + rh, paint);
        }
        // Ombre de volume sur les côtés
        paint.setShader(new LinearGradient(a.left, 0, a.right, 0,
                new int[]{0x55000000, 0x00000000, 0x00000000, 0x55000000}, new float[]{0f, 0.3f, 0.7f, 1f},
                Shader.TileMode.CLAMP));
        canvas.drawRect(a.left, sy - rh * 0.1f, a.right, a.bottom + rh, paint);
        paint.setShader(null);
        canvas.restoreToCount(save);

        // Col en V
        stroke.setColor(kit[1]);
        stroke.setStrokeWidth(rw * 0.035f);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        tmp.reset();
        tmp.moveTo(cx - rw * 0.12f, sy - rh * 0.045f);
        tmp.lineTo(cx, sy + rh * 0.07f);
        tmp.lineTo(cx + rw * 0.12f, sy - rh * 0.045f);
        canvas.drawPath(tmp, stroke);

        // Initiales sur la poitrine
        text.setTypeface(black);
        text.setTextSize(rw * 0.1f);
        text.setColor(withAlpha(kit[2] == 2 ? 0xFFFFFFFF : kit[1], 220));
        canvas.drawText(player.initials, cx + rw * 0.24f, sy + rh * 0.2f, text);

        // Tête
        paint.setShader(new RadialGradient(cx - hr * 0.35f, hy - hr * 0.4f, hr * 1.4f, tone[0], tone[1],
                Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, hy, hr, paint);
        paint.setShader(null);
        // Coiffure stylisée (calotte plus sombre)
        paint.setColor(darken(tone[1], 0.35f));
        rect.set(cx - hr * 1.06f, hy - hr * 1.1f, cx + hr * 1.06f, hy + hr * 0.7f);
        canvas.drawArc(rect, 180, 180, true, paint);
        paint.setShader(new RadialGradient(cx - hr * 0.3f, hy + hr * 0.05f, hr * 1.2f, tone[0], tone[1],
                Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, hy + hr * 0.24f, hr * 0.8f, paint);
        paint.setShader(null);
        // Reflet sur la tête
        stroke.setColor(0x66FFFFFF);
        stroke.setStrokeWidth(rw * 0.018f);
        rect.set(cx - hr * 0.75f, hy - hr * 0.75f, cx + hr * 0.75f, hy + hr * 0.75f);
        canvas.drawArc(rect, 200, 70, false, stroke);
        stroke.setStrokeCap(Paint.Cap.BUTT);
    }

    private void drawNameAndStats(Canvas canvas, float w, float h) {
        int color = textColor();
        // Nom (réduit automatiquement pour tenir sur la carte)
        String name = player.name.toUpperCase(Locale.FRANCE);
        text.setTypeface(black);
        text.setColor(color);
        float size = w * 0.092f;
        text.setTextSize(size);
        while (text.measureText(name) > w * 0.82f && size > w * 0.06f) {
            size -= w * 0.004f;
            text.setTextSize(size);
        }
        if (text.measureText(name) > w * 0.82f) {
            String[] parts = name.split(" ");
            name = parts[parts.length - 1];
        }
        canvas.drawText(name, w / 2f, h * 0.652f, text);

        paint.setColor(withAlpha(color, 70));
        canvas.drawRect(w * 0.14f, h * 0.67f, w * 0.86f, h * 0.67f + w * 0.005f, paint);
        canvas.drawRect(w * 0.5f - w * 0.003f, h * 0.70f, w * 0.5f + w * 0.003f, h * 0.875f, paint);

        float[] cols = {w * 0.31f, w * 0.71f};
        float[] rows = {h * 0.735f, h * 0.795f, h * 0.855f};
        for (int i = 0; i < 6; i++) {
            float x = cols[i / 3];
            float y = rows[i % 3];
            text.setTextAlign(Paint.Align.RIGHT);
            text.setTypeface(black);
            text.setTextSize(w * 0.074f);
            text.setColor(color);
            canvas.drawText(String.valueOf(ratings[i + 1]), x - w * 0.015f, y, text);
            text.setTextAlign(Paint.Align.LEFT);
            text.setTypeface(condensed);
            text.setTextSize(w * 0.062f);
            text.setColor(withAlpha(color, 200));
            canvas.drawText(labels[i], x + w * 0.01f, y, text);
        }
        text.setTextAlign(Paint.Align.CENTER);

        text.setTypeface(medium);
        text.setTextSize(w * 0.04f);
        text.setLetterSpacing(0.25f);
        text.setColor(withAlpha(accentColor(), 230));
        canvas.drawText(getContext().getString(tier.labelRes), w / 2f, h * 0.935f, text);
        text.setLetterSpacing(0f);
    }

    private void drawLocked(Canvas canvas, float w, float h) {
        int color = textColor();
        text.setColor(color);
        text.setTypeface(black);
        text.setTextSize(w * 0.17f);
        canvas.drawText("??", w * 0.205f, h * 0.205f, text);
        if (player != null) {
            text.setTypeface(medium);
            text.setTextSize(w * 0.072f);
            canvas.drawText(CardRepository.positionCode(player), w * 0.205f, h * 0.268f, text);
        }
        // Silhouette
        float cx = w * 0.63f;
        paint.setColor(0xFF1A2436);
        canvas.drawCircle(cx, h * 0.25f, w * 0.13f, paint);
        tmp.reset();
        tmp.moveTo(w * 0.32f, h * 0.6f);
        tmp.cubicTo(w * 0.32f, h * 0.42f, w * 0.45f, h * 0.4f, cx, h * 0.4f);
        tmp.cubicTo(w * 0.81f, h * 0.4f, w * 0.94f, h * 0.42f, w * 0.94f, h * 0.6f);
        tmp.close();
        canvas.drawPath(tmp, paint);
        text.setTextSize(w * 0.16f);
        text.setColor(0xFF33476A);
        canvas.drawText("?", cx, h * 0.3f, text);

        text.setTextSize(w * 0.085f);
        text.setColor(color);
        canvas.drawText("? ? ?", w / 2f, h * 0.68f, text);
        // Cadenas
        float lx = w / 2f;
        float ly = h * 0.79f;
        float lw = w * 0.11f;
        stroke.setColor(color);
        stroke.setStrokeWidth(w * 0.018f);
        rect.set(lx - lw * 0.32f, ly - lw * 0.75f, lx + lw * 0.32f, ly - lw * 0.05f);
        canvas.drawArc(rect, 180, 180, false, stroke);
        paint.setColor(color);
        rect.set(lx - lw / 2f, ly - lw * 0.4f, lx + lw / 2f, ly + lw * 0.35f);
        canvas.drawRoundRect(rect, w * 0.012f, w * 0.012f, paint);
    }

    private void drawShine(Canvas canvas, float w, float h) {
        if (shine < -0.15f) return;
        float x = -w * 0.6f + shine * w * 1.8f;
        paint.setShader(new LinearGradient(x, 0, x + w * 0.45f, h * 0.35f,
                new int[]{0x00FFFFFF, 0x80FFFFFF, 0x00FFFFFF}, new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, paint);
        paint.setShader(null);
    }

    // ------------------------------------------------------------------ Outils

    private Bitmap loadPhoto(Player p) {
        Integer id = PHOTO_IDS.get(p.id);
        if (id == null) {
            id = getResources().getIdentifier("player_" + p.id, "drawable", getContext().getPackageName());
            PHOTO_IDS.put(p.id, id);
        }
        if (id == 0) return null;
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = 2;
            return BitmapFactory.decodeResource(getResources(), id, opts);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static Rect centerCrop(int bw, int bh, float targetRatio) {
        float ratio = bw / (float) bh;
        if (ratio > targetRatio) {
            int nw = Math.round(bh * targetRatio);
            int left = (bw - nw) / 2;
            return new Rect(left, 0, left + nw, bh);
        }
        int nh = Math.round(bw / targetRatio);
        return new Rect(0, 0, bw, Math.min(bh, nh)); // garde le haut (visage)
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    private static int darken(int color, float f) {
        int r = (int) (((color >> 16) & 0xFF) * (1 - f));
        int g = (int) (((color >> 8) & 0xFF) * (1 - f));
        int b = (int) ((color & 0xFF) * (1 - f));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static int lighten(int color, float f) {
        int r = (int) (((color >> 16) & 0xFF) + (255 - ((color >> 16) & 0xFF)) * f);
        int g = (int) (((color >> 8) & 0xFF) + (255 - ((color >> 8) & 0xFF)) * f);
        int b = (int) ((color & 0xFF) + (255 - (color & 0xFF)) * f);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
}
