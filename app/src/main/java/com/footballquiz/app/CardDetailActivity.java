package com.footballquiz.app;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.footballquiz.app.data.CardRepository;
import com.footballquiz.app.data.PlayerRepository;
import com.footballquiz.app.model.CardTier;
import com.footballquiz.app.model.Clue;
import com.footballquiz.app.model.Player;
import com.footballquiz.app.ui.PlayerCardView;
import com.footballquiz.app.ui.RaysView;
import com.footballquiz.app.util.Anim;
import com.footballquiz.app.util.Ui;
import com.footballquiz.app.util.Views;

/** Fiche d'une carte : grande carte inclinable au toucher, statistiques détaillées et parcours. */
public class CardDetailActivity extends BaseActivity {

    public static final String EXTRA_PLAYER = "player_id";

    private static final String[] FIELD_NAMES = {"Vitesse", "Tir", "Passe", "Dribble", "Défense", "Physique"};
    private static final String[] KEEPER_NAMES = {"Plongeon", "Arrêts", "Dégagement", "Réflexes", "Vitesse", "Placement"};

    private PlayerCardView card;
    private RaysView rays;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Player p = PlayerRepository.findById(getIntent().getStringExtra(EXTRA_PLAYER));
        if (p == null || !progress.isCollected(p.id)) {
            finish();
            return;
        }
        setContentView(R.layout.activity_card_detail);
        bindBack(R.id.btnBack);

        CardTier tier = CardRepository.tier(p);
        int[] ratings = CardRepository.ratings(p);

        TextView tvTier = findViewById(R.id.tvTier);
        tvTier.setText(getString(R.string.card_tier_line, getString(tier.labelRes)));
        tvTier.setTextColor(Ui.color(this, tier.colorRes));

        card = findViewById(R.id.card);
        card.setPlayer(p, true);
        rays = findViewById(R.id.rays);
        rays.setColor(Ui.color(this, tier.colorRes));
        setupTilt();

        ((TextView) findViewById(R.id.tvName)).setText(p.name);
        ((TextView) findViewById(R.id.tvSub)).setText(getString(R.string.card_sub,
                CardRepository.flag(p), p.nationality, p.position, p.club));
        ((TextView) findViewById(R.id.tvOverall)).setText(getString(R.string.card_overall, ratings[0]));

        LinearLayout bars = findViewById(R.id.statBars);
        String[] names = CardRepository.isKeeper(p) ? KEEPER_NAMES : FIELD_NAMES;
        for (int i = 0; i < 6; i++) {
            View row = LayoutInflater.from(this).inflate(R.layout.item_stat_bar, bars, false);
            ((TextView) row.findViewById(R.id.tvStatName)).setText(names[i]);
            ((TextView) row.findViewById(R.id.tvStatNumber)).setText(String.valueOf(ratings[i + 1]));
            ProgressBar bar = row.findViewById(R.id.barStat);
            int v = ratings[i + 1];
            bar.setProgressDrawable(getDrawable(v >= 85 ? R.drawable.progress_bar
                    : v >= 70 ? R.drawable.progress_bar_gold : R.drawable.progress_bar_danger));
            bar.setProgress(0);
            final int target = v;
            bar.postDelayed(() -> animateBar(bar, target), 300 + 70L * i);
            bars.addView(row);
        }

        LinearLayout info = findViewById(R.id.cardInfo);
        Views.addClue(info, new Clue(R.drawable.ic_search, getString(R.string.clue_former_clubs), p.formerClubsText()));
        Views.addClue(info, new Clue(R.drawable.ic_calendar, getString(R.string.clue_birth), String.valueOf(p.birthYear)));
        Views.addClue(info, new Clue(R.drawable.ic_lightbulb, getString(R.string.clue_hint), p.hint));

        findViewById(R.id.btnShare).setOnClickListener(v -> {
            Intent send = new Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, getString(R.string.share_card, p.name, ratings[0], getString(tier.labelRes)));
            super.startActivity(Intent.createChooser(send, getString(R.string.action_share)));
        });

        card.setScaleX(0.6f);
        card.setScaleY(0.6f);
        card.setAlpha(0f);
        card.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(450)
                .setInterpolator(new OvershootInterpolator(1.6f)).start();
        Anim.enter(findViewById(R.id.cardStats), 200);
        Anim.enter(findViewById(R.id.cardInfo), 280);
    }

    private void animateBar(ProgressBar bar, int target) {
        android.animation.ObjectAnimator.ofInt(bar, "progress", 0, target).setDuration(600).start();
    }

    /** Inclinaison 3D de la carte selon la position du doigt. */
    @SuppressLint("ClickableViewAccessibility")
    private void setupTilt() {
        card.setCameraDistance(12000 * getResources().getDisplayMetrics().density);
        card.setOnTouchListener((v, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                case MotionEvent.ACTION_MOVE:
                    float dx = (e.getX() / v.getWidth()) - 0.5f;
                    float dy = (e.getY() / v.getHeight()) - 0.5f;
                    v.setRotationY(dx * 28f);
                    v.setRotationX(-dy * 22f);
                    card.setShine(0.5f + dx);
                    return true;
                default:
                    v.animate().rotationX(0f).rotationY(0f).setDuration(380)
                            .setInterpolator(new OvershootInterpolator(2f)).start();
                    card.sweepOnce();
                    return true;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (rays != null) rays.startSpin(26000);
        if (card != null) card.startShineLoop(3200);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (rays != null) rays.stopSpin();
        if (card != null) card.stopShine();
    }
}
