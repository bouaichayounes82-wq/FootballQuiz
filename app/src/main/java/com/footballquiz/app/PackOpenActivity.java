package com.footballquiz.app;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

import com.footballquiz.app.data.CardRepository;
import com.footballquiz.app.data.PackManager;
import com.footballquiz.app.data.PlayerRepository;
import com.footballquiz.app.model.CardTier;
import com.footballquiz.app.model.Player;
import com.footballquiz.app.ui.ConfettiView;
import com.footballquiz.app.ui.PackView;
import com.footballquiz.app.ui.PlayerCardView;
import com.footballquiz.app.ui.RaysView;
import com.footballquiz.app.util.Anim;
import com.footballquiz.app.util.Ui;

/**
 * Ouverture d'un pack, façon « walkout » : le pack tremble, flash lumineux,
 * puis révélation progressive (drapeau, poste, club) pour les cartes Élite et Icône,
 * et enfin la carte qui se retourne sous les confettis.
 * La carte est déjà enregistrée : cet écran ne fait que la mettre en scène.
 */
public class PackOpenActivity extends BaseActivity {

    public static final String EXTRA_PACK = "pack";
    public static final String EXTRA_PLAYER = "player";
    public static final String EXTRA_DUPLICATE = "duplicate";
    public static final String EXTRA_REFUND = "refund";

    private enum Stage { SEALED, OPENING, WALKOUT, REVEALED }

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Stage stage = Stage.SEALED;
    private Player player;
    private CardTier tier;
    private boolean duplicate;
    private int refund;

    private PackView pack;
    private PlayerCardView card;
    private RaysView rays;
    private ConfettiView confetti;
    private TextView tvWalkout, tvName, tvStatus, tvTapHint;
    private View flash, actions;
    private ObjectAnimator idleShake;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        player = PlayerRepository.findById(getIntent().getStringExtra(EXTRA_PLAYER));
        PackManager.Pack packType = PackManager.Pack.fromId(getIntent().getStringExtra(EXTRA_PACK));
        if (player == null || packType == null) {
            finish();
            return;
        }
        setContentView(R.layout.activity_pack_open);
        tier = CardRepository.tier(player);
        duplicate = getIntent().getBooleanExtra(EXTRA_DUPLICATE, false);
        refund = getIntent().getIntExtra(EXTRA_REFUND, 0);

        pack = findViewById(R.id.pack);
        card = findViewById(R.id.card);
        rays = findViewById(R.id.rays);
        confetti = findViewById(R.id.confetti);
        tvWalkout = findViewById(R.id.tvWalkout);
        tvName = findViewById(R.id.tvRevealName);
        tvStatus = findViewById(R.id.tvRevealStatus);
        tvTapHint = findViewById(R.id.tvTapHint);
        flash = findViewById(R.id.flash);
        actions = findViewById(R.id.actions);

        pack.setPack(packType);
        card.setPlayer(player, true);
        card.setCameraDistance(12000 * getResources().getDisplayMetrics().density);
        rays.setColor(tierColor());

        findViewById(R.id.root).setOnClickListener(v -> onTap());
        pack.setOnClickListener(v -> onTap());
        findViewById(R.id.btnClose).setOnClickListener(v -> finish());
        findViewById(R.id.btnBackToPacks).setOnClickListener(v -> finish());
        findViewById(R.id.btnSeeCard).setOnClickListener(v ->
                replaceWith(new Intent(this, CardDetailActivity.class)
                        .putExtra(CardDetailActivity.EXTRA_PLAYER, player.id)));

        // Pack qui flotte et vibre légèrement en attendant le toucher.
        pack.setTranslationY(Ui.dp(this, 40));
        pack.setAlpha(0f);
        pack.animate().translationY(0).alpha(1f).setDuration(500).start();
        idleShake = ObjectAnimator.ofFloat(pack, "rotation", -2.5f, 2.5f);
        idleShake.setDuration(700);
        idleShake.setRepeatMode(ValueAnimator.REVERSE);
        idleShake.setRepeatCount(ValueAnimator.INFINITE);
        idleShake.start();
        pulse(tvTapHint);
    }

    private int tierColor() {
        switch (tier) {
            case ICON: return 0xFFF2E6C4;
            case ELITE: return 0xFF2EE59D;
            default: return 0xFFE6BE55;
        }
    }

    private void onTap() {
        switch (stage) {
            case SEALED:
                openPack();
                break;
            case WALKOUT:
                handler.removeCallbacksAndMessages(null);
                revealCard();
                break;
            default:
                break;
        }
    }

    private void openPack() {
        stage = Stage.OPENING;
        if (tvTapHint.getTag() instanceof ValueAnimator) ((ValueAnimator) tvTapHint.getTag()).cancel();
        tvTapHint.animate().alpha(0f).setDuration(200).start();
        idleShake.cancel();
        fx.tap();

        // Tremblement intense puis flash
        ObjectAnimator shake = ObjectAnimator.ofFloat(pack, "rotation", 0, -7, 7, -9, 9, -11, 11, -6, 6, 0);
        shake.setDuration(800);
        shake.start();
        pack.animate().scaleX(1.12f).scaleY(1.12f).setDuration(800).start();

        handler.postDelayed(() -> {
            flash.animate().alpha(1f).setDuration(120).withEndAction(() -> {
                pack.setVisibility(View.GONE);
                rays.setAlpha(1f);
                rays.startSpin(tier == CardTier.GOLD ? 18000 : 9000);
                flash.animate().alpha(0f).setDuration(450).start();
            }).start();
            fx.success();
        }, 820);

        if (tier == CardTier.GOLD) {
            handler.postDelayed(this::revealCard, 1150);
        } else {
            handler.postDelayed(this::startWalkout, 1300);
        }
    }

    /** Révélation progressive, comme une entrée de joueur dans le stade. */
    private void startWalkout() {
        stage = Stage.WALKOUT;
        tvTapHint.setText(R.string.pack_tap_to_skip);
        tvTapHint.animate().alpha(0.7f).setDuration(300).start();

        String flagText = CardRepository.flag(player);
        String clubText = tier == CardTier.ICON ? getString(R.string.tier_icon) : CardRepository.clubCode(player.club);
        String[] beats = {
                flagText.isEmpty() ? player.nationality : flagText,
                CardRepository.positionCode(player),
                clubText
        };
        float[] sizes = {110, 76, tier == CardTier.ICON ? 48 : 72};
        for (int i = 0; i < beats.length; i++) {
            final int k = i;
            handler.postDelayed(() -> showBeat(beats[k], sizes[k]), 1050L * i);
        }
        handler.postDelayed(this::revealCard, 1050L * beats.length);
    }

    private void showBeat(String text, float sizeSp) {
        tvWalkout.setVisibility(View.VISIBLE);
        tvWalkout.setText(text);
        tvWalkout.setTextSize(sizeSp);
        tvWalkout.setTextColor(tierColor());
        tvWalkout.setAlpha(0f);
        tvWalkout.setScaleX(1.8f);
        tvWalkout.setScaleY(1.8f);
        tvWalkout.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(380)
                .setInterpolator(new OvershootInterpolator(1.5f)).start();
        handler.postDelayed(() -> tvWalkout.animate().alpha(0f).setDuration(220).start(), 780);
        fx.tick();
    }

    private void revealCard() {
        if (stage == Stage.REVEALED) return;
        stage = Stage.REVEALED;
        tvWalkout.setVisibility(View.GONE);
        pack.setVisibility(View.GONE);
        if (rays.getAlpha() < 1f) {
            rays.setAlpha(1f);
            rays.startSpin(12000);
        }
        tvTapHint.animate().alpha(0f).setDuration(150).start();

        card.setVisibility(View.VISIBLE);
        card.setScaleX(0.3f);
        card.setScaleY(0.3f);
        card.setRotationY(-90f);
        card.animate().scaleX(1f).scaleY(1f).rotationY(0f).setDuration(700)
                .setInterpolator(new OvershootInterpolator(1.2f))
                .withEndAction(() -> card.startShineLoop(2600)).start();

        if (tier != CardTier.GOLD || !duplicate) {
            handler.postDelayed(() -> confetti.burst(tierColor(), 0xFFFFFFFF, 0xFF2EE59D, 0xFFFFC24B, 0xFFA084FF), 250);
        }
        fx.correct();

        tvName.setText(player.name);
        if (duplicate) {
            tvStatus.setText(getString(R.string.pack_duplicate, refund));
            tvStatus.setBackgroundResource(R.drawable.bg_chip_gold);
            tvStatus.setTextColor(Ui.color(this, R.color.gold));
        } else {
            tvStatus.setText(R.string.pack_new_card);
            tvStatus.setBackgroundResource(R.drawable.bg_chip_accent);
            tvStatus.setTextColor(Ui.color(this, R.color.accent));
        }
        handler.postDelayed(() -> {
            Anim.enter(tvName, 0);
            tvName.setVisibility(View.VISIBLE);
            Anim.enter(tvStatus, 120);
            tvStatus.setVisibility(View.VISIBLE);
            Anim.enter(actions, 260);
            actions.setVisibility(View.VISIBLE);
        }, 650);
    }

    private void pulse(View v) {
        ObjectAnimator a = ObjectAnimator.ofFloat(v, "alpha", 1f, 0.35f);
        a.setDuration(800);
        a.setRepeatMode(ValueAnimator.REVERSE);
        a.setRepeatCount(ValueAnimator.INFINITE);
        a.setInterpolator(new AccelerateInterpolator());
        a.start();
        v.setTag(a);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (stage == Stage.OPENING || stage == Stage.WALKOUT) {
            handler.removeCallbacksAndMessages(null);
            revealCard();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (idleShake != null) idleShake.cancel();
        if (tvTapHint != null && tvTapHint.getTag() instanceof ValueAnimator) {
            ((ValueAnimator) tvTapHint.getTag()).cancel();
        }
        if (rays != null) rays.stopSpin();
        super.onDestroy();
    }
}
