package com.footballquiz.app;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.footballquiz.app.data.Achievement;
import com.footballquiz.app.data.ProgressManager;
import com.footballquiz.app.model.GameMode;
import com.footballquiz.app.model.GameResult;
import com.footballquiz.app.util.Anim;
import com.footballquiz.app.util.Ui;

import java.util.ArrayList;

/** Bilan de fin de partie. Les récompenses sont déjà enregistrées par l'écran de jeu. */
public class ResultActivity extends BaseActivity {

    private static final String X_MODE = "mode";
    private static final String X_CORRECT = "correct";
    private static final String X_TOTAL = "total";
    private static final String X_SCORE = "score";
    private static final String X_STREAK = "streak";
    private static final String X_WON = "won";
    private static final String X_REASON = "reason";
    private static final String X_REVEAL = "reveal";
    private static final String X_EXTRA = "extra";
    private static final String X_XP = "xp";
    private static final String X_COINS = "coins";
    private static final String X_LEVEL_BEFORE = "level_before";
    private static final String X_LEVEL_AFTER = "level_after";
    private static final String X_NEW_RECORD = "new_record";
    private static final String X_ACHIEVEMENTS = "achievements";

    public static Intent intent(Context context, GameResult r, ProgressManager.Reward reward,
                                String reason, String revealName, String extraLine) {
        ArrayList<String> ach = new ArrayList<>();
        for (Achievement a : reward.unlocked) ach.add(a.id);
        return new Intent(context, ResultActivity.class)
                .putExtra(X_MODE, r.mode.id)
                .putExtra(X_CORRECT, r.correct)
                .putExtra(X_TOTAL, r.total)
                .putExtra(X_SCORE, r.score)
                .putExtra(X_STREAK, r.bestStreak)
                .putExtra(X_WON, r.won)
                .putExtra(X_REASON, reason)
                .putExtra(X_REVEAL, revealName)
                .putExtra(X_EXTRA, extraLine)
                .putExtra(X_XP, reward.xp)
                .putExtra(X_COINS, reward.coins)
                .putExtra(X_LEVEL_BEFORE, reward.levelBefore)
                .putExtra(X_LEVEL_AFTER, reward.levelAfter)
                .putExtra(X_NEW_RECORD, reward.newRecord)
                .putStringArrayListExtra(X_ACHIEVEMENTS, ach);
    }

    private GameMode mode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        Intent in = getIntent();
        mode = GameMode.fromId(in.getStringExtra(X_MODE));
        if (mode == null) mode = GameMode.MYSTERY;
        int correct = in.getIntExtra(X_CORRECT, 0);
        int total = in.getIntExtra(X_TOTAL, 0);
        int score = in.getIntExtra(X_SCORE, 0);
        int streak = in.getIntExtra(X_STREAK, 0);
        boolean won = in.getBooleanExtra(X_WON, false);
        String reason = in.getStringExtra(X_REASON);
        String reveal = in.getStringExtra(X_REVEAL);
        String extra = in.getStringExtra(X_EXTRA);
        boolean duel = mode == GameMode.DUEL;

        // En-tête
        TextView eyebrow = findViewById(R.id.tvResultEyebrow);
        eyebrow.setText(mode.titleRes);
        eyebrow.setTextColor(Ui.color(this, mode.colorRes));
        int stars = duel ? 3 : starsFor(correct, total, won);
        ((TextView) findViewById(R.id.tvResultTitle)).setText(duel ? R.string.result_title_duel : titleFor(stars));
        ((TextView) findViewById(R.id.tvResultReason)).setText(reason != null ? reason : "");

        // Score central
        TextView tvScore = findViewById(R.id.tvResultScore);
        TextView tvScoreLabel = findViewById(R.id.tvResultScoreLabel);
        if (duel) {
            tvScore.setTextSize(36);
            Anim.countUp(tvScore, score, "%d", 900);
            tvScoreLabel.setText(R.string.result_best_duel_score);
        } else if (mode == GameMode.SPRINT) {
            Anim.countUp(tvScore, correct, "%d", 900);
            tvScoreLabel.setText(R.string.result_sprint_label);
        } else {
            tvScore.setText(getString(R.string.fraction, correct, total));
        }
        Anim.pop(findViewById(R.id.scoreRing));

        // Étoiles
        int[] starIds = {R.id.ivStar1, R.id.ivStar2, R.id.ivStar3};
        View starsRow = findViewById(R.id.stars);
        starsRow.setVisibility(duel ? View.GONE : View.VISIBLE);
        for (int i = 0; i < starIds.length; i++) {
            ImageView star = findViewById(starIds[i]);
            Ui.tint(star, i < stars ? R.color.gold : R.color.surface3);
            if (i < stars) {
                star.setScaleX(0f);
                star.setScaleY(0f);
                star.animate().scaleX(1f).scaleY(1f).setStartDelay(350L + 160L * i).setDuration(300)
                        .setInterpolator(new android.view.animation.OvershootInterpolator(3f)).start();
            }
        }

        if (in.getBooleanExtra(X_NEW_RECORD, false)) {
            View record = findViewById(R.id.tvNewRecord);
            record.setVisibility(View.VISIBLE);
            Anim.pop(record);
        }
        if (extra != null) {
            TextView tvExtra = findViewById(R.id.tvExtra);
            tvExtra.setVisibility(View.VISIBLE);
            tvExtra.setText(extra);
        }

        // Tuiles de statistiques
        LinearLayout statsRow = findViewById(R.id.statsRow);
        if (duel) {
            statsRow.setVisibility(View.GONE);
        } else {
            addStat(statsRow, R.drawable.ic_target, R.color.accent, Ui.number(score), R.string.stat_points);
            addStat(statsRow, R.drawable.ic_fire, R.color.gold, String.valueOf(streak), R.string.stat_best_streak);
            int accuracy = total == 0 ? 0 : Math.round(correct * 100f / total);
            addStat(statsRow, R.drawable.ic_check, R.color.info, getString(R.string.percent, accuracy), R.string.stat_accuracy);
        }

        // Récompenses
        int xp = in.getIntExtra(X_XP, 0);
        int coins = in.getIntExtra(X_COINS, 0);
        Anim.countUp(findViewById(R.id.tvRewardXp), xp, "+%d XP", 900);
        Anim.countUp(findViewById(R.id.tvRewardCoins), coins, "+%d", 900);

        ProgressBar bar = findViewById(R.id.progressLevel);
        bar.setMax(ProgressManager.XP_PER_LEVEL);
        bar.setProgress(progress.getXpInLevel());
        ((TextView) findViewById(R.id.tvLevelInfo)).setText(getString(R.string.result_level_info,
                progress.getLevel(), progress.getXpInLevel(), ProgressManager.XP_PER_LEVEL));
        int before = in.getIntExtra(X_LEVEL_BEFORE, 1);
        int after = in.getIntExtra(X_LEVEL_AFTER, 1);
        if (after > before) {
            TextView levelUp = findViewById(R.id.tvLevelUp);
            levelUp.setText(getString(R.string.result_level_up, after));
            levelUp.setVisibility(View.VISIBLE);
            Anim.pop(levelUp);
        }

        // Joueur révélé
        if (reveal != null) {
            findViewById(R.id.cardReveal).setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.tvRevealName)).setText(reveal);
            ((TextView) findViewById(R.id.tvRevealInitials)).setText(Ui.initials(reveal));
        }

        // Succès débloqués
        ArrayList<String> ach = in.getStringArrayListExtra(X_ACHIEVEMENTS);
        if (ach != null && !ach.isEmpty()) {
            findViewById(R.id.cardAchievements).setVisibility(View.VISIBLE);
            LinearLayout list = findViewById(R.id.achievementsList);
            for (String id : ach) {
                Achievement a = Achievement.fromId(id);
                if (a != null) ProfileActivity.addAchievementRow(this, list, a, true);
            }
        }

        // Actions
        findViewById(R.id.btnAgain).setOnClickListener(v ->
                replaceWith(GameModeActivity.intentFor(this, mode)));
        findViewById(R.id.btnHome).setOnClickListener(v -> goHome());
        findViewById(R.id.btnShare).setOnClickListener(v -> share(correct, total, score));

        int[] cards = {R.id.statsRow, R.id.cardRewards, R.id.cardReveal, R.id.cardAchievements};
        for (int i = 0; i < cards.length; i++) Anim.enter(findViewById(cards[i]), 200L + 80L * i);
    }

    private int starsFor(int correct, int total, boolean won) {
        if (mode == GameMode.SPRINT) {
            if (correct >= 20) return 3;
            if (correct >= 15) return 2;
            return correct >= 10 ? 1 : 0;
        }
        if (total <= 0) return 0;
        float ratio = correct / (float) total;
        if (won && ratio >= 0.95f) return 3;
        if (ratio >= 0.7f) return 2;
        return ratio >= 0.4f ? 1 : 0;
    }

    private int titleFor(int stars) {
        switch (stars) {
            case 3: return R.string.result_title_3;
            case 2: return R.string.result_title_2;
            case 1: return R.string.result_title_1;
            default: return R.string.result_title_0;
        }
    }

    private void addStat(LinearLayout row, int icon, int color, String value, int label) {
        View tile = LayoutInflater.from(this).inflate(R.layout.item_stat, row, false);
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) tile.getLayoutParams();
        if (row.getChildCount() > 0) lp.setMarginStart(Ui.dp(this, 10));
        ImageView iv = tile.findViewById(R.id.ivStatIcon);
        iv.setImageResource(icon);
        Ui.tint(iv, color);
        ((TextView) tile.findViewById(R.id.tvStatValue)).setText(value);
        ((TextView) tile.findViewById(R.id.tvStatLabel)).setText(label);
        row.addView(tile, lp);
    }

    private void share(int correct, int total, int score) {
        String text;
        if (mode == GameMode.DUEL) {
            text = getString(R.string.share_duel, getIntent().getStringExtra(X_REASON));
        } else if (mode == GameMode.SPRINT) {
            text = getString(R.string.share_sprint, correct);
        } else {
            text = getString(R.string.share_text, getString(mode.titleRes), correct, total, Ui.number(score));
        }
        Intent send = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, text);
        super.startActivity(Intent.createChooser(send, getString(R.string.action_share)));
    }

    private void goHome() {
        Intent home = new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        super.startActivity(home);
        finish();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        goHome();
    }
}
