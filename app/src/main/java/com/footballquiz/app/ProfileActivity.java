package com.footballquiz.app;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.footballquiz.app.data.Achievement;
import com.footballquiz.app.data.PlayerRepository;
import com.footballquiz.app.data.ProgressManager;
import com.footballquiz.app.model.GameMode;
import com.footballquiz.app.util.Anim;
import com.footballquiz.app.util.Ui;

import java.util.Set;

/** Profil : identité, statistiques, records par mode et succès. */
public class ProfileActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);
        bindBack(R.id.btnBack);
        ((TextView) findViewById(R.id.tvScreenEyebrow)).setText(R.string.profile_eyebrow);
        ((TextView) findViewById(R.id.tvScreenTitle)).setText(R.string.profile_title);
        findViewById(R.id.btnEditName).setOnClickListener(v -> editName());
        findViewById(R.id.tvName).setOnClickListener(v -> editName());
        render();
        Anim.enter(findViewById(R.id.cardIdentity), 0);
        Anim.enter(findViewById(R.id.statsGrid), 80);
    }

    private void render() {
        String name = progress.getUsername();
        ((TextView) findViewById(R.id.tvAvatar)).setText(Ui.initials(name));
        ((TextView) findViewById(R.id.tvName)).setText(name);
        ((TextView) findViewById(R.id.tvRank)).setText(getString(R.string.profile_rank_level,
                getString(progress.getRankRes()), progress.getLevel()));
        ProgressBar bar = findViewById(R.id.progressLevel);
        bar.setMax(ProgressManager.XP_PER_LEVEL);
        bar.setProgress(progress.getXpInLevel());
        ((TextView) findViewById(R.id.tvLevelInfo)).setText(getString(R.string.profile_level_info,
                Ui.number(progress.getXp()), progress.getXpToNextLevel(), progress.getLevel() + 1));

        renderStats();
        renderRecords();
        renderAchievements();
    }

    private void renderStats() {
        LinearLayout grid = findViewById(R.id.statsGrid);
        grid.removeAllViews();
        String[][] values = {
                {Ui.number(progress.getPlayed()), getString(R.string.stat_games)},
                {Ui.number(progress.getWins()), getString(R.string.stat_wins)},
                {getString(R.string.percent, progress.getAccuracyPercent()), getString(R.string.stat_accuracy)},
                {String.valueOf(progress.getBestStreak()), getString(R.string.stat_best_streak)},
                {getString(R.string.fraction, progress.getCollectionCount(), PlayerRepository.getPlayerCount()),
                        getString(R.string.stat_collection)},
                {Ui.number(progress.getCoins()), getString(R.string.stat_coins)},
        };
        int[] icons = {R.drawable.ic_play, R.drawable.ic_trophy, R.drawable.ic_target,
                R.drawable.ic_fire, R.drawable.ic_grid, R.drawable.ic_star};
        int[] colors = {R.color.info, R.color.gold, R.color.accent, R.color.orange, R.color.purple, R.color.gold};

        LinearLayout row = null;
        for (int i = 0; i < values.length; i++) {
            if (i % 3 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (i > 0) rp.topMargin = Ui.dp(this, 10);
                grid.addView(row, rp);
            }
            View tile = LayoutInflater.from(this).inflate(R.layout.item_stat, row, false);
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) tile.getLayoutParams();
            if (i % 3 != 0) lp.setMarginStart(Ui.dp(this, 10));
            ImageView icon = tile.findViewById(R.id.ivStatIcon);
            icon.setImageResource(icons[i]);
            Ui.tint(icon, colors[i]);
            TextView value = tile.findViewById(R.id.tvStatValue);
            value.setText(values[i][0]);
            value.setTextSize(19);
            ((TextView) tile.findViewById(R.id.tvStatLabel)).setText(values[i][1]);
            row.addView(tile, lp);
        }
    }

    private void renderRecords() {
        LinearLayout list = findViewById(R.id.recordsList);
        list.removeAllViews();
        for (GameMode mode : GameMode.values()) {
            if (!mode.hasRecord()) continue;
            View row = LayoutInflater.from(this).inflate(R.layout.item_record, list, false);
            ImageView icon = row.findViewById(R.id.ivRecordIcon);
            icon.setImageResource(mode.iconRes);
            Ui.tint(icon, mode.colorRes);
            ((TextView) row.findViewById(R.id.tvRecordMode)).setText(mode.titleRes);
            int best = progress.getBestScore(mode);
            TextView value = row.findViewById(R.id.tvRecordValue);
            value.setText(best > 0 ? getString(R.string.score_points, Ui.number(best)) : getString(R.string.dash));
            value.setTextColor(Ui.color(this, best > 0 ? R.color.text_primary : R.color.text_muted));
            list.addView(row);
        }
    }

    private void renderAchievements() {
        LinearLayout list = findViewById(R.id.achievementsList);
        list.removeAllViews();
        Set<String> unlocked = progress.getUnlockedAchievements();
        ((TextView) findViewById(R.id.tvAchievementsCount)).setText(getString(R.string.fraction,
                unlocked.size(), Achievement.values().length));
        // Débloqués d'abord.
        for (Achievement a : Achievement.values()) {
            if (unlocked.contains(a.id)) addAchievementRow(this, list, a, true);
        }
        for (Achievement a : Achievement.values()) {
            if (!unlocked.contains(a.id)) addAchievementRow(this, list, a, false);
        }
    }

    /** Ligne de succès, réutilisée par l'écran de résultats. */
    static void addAchievementRow(Context context, LinearLayout list, Achievement a, boolean unlocked) {
        View row = LayoutInflater.from(context).inflate(R.layout.item_achievement, list, false);
        View box = row.findViewById(R.id.achIconBox);
        Ui.tintBackground(box, unlocked ? R.color.gold_soft : R.color.surface2);
        ImageView icon = row.findViewById(R.id.ivAchIcon);
        icon.setImageResource(a.iconRes);
        Ui.tint(icon, unlocked ? R.color.gold : R.color.text_muted);
        TextView title = row.findViewById(R.id.tvAchTitle);
        title.setText(a.titleRes);
        title.setTextColor(Ui.color(context, unlocked ? R.color.text_primary : R.color.text_secondary));
        ((TextView) row.findViewById(R.id.tvAchDesc)).setText(a.descRes);
        ImageView state = row.findViewById(R.id.ivAchState);
        state.setImageResource(unlocked ? R.drawable.ic_check : R.drawable.ic_lock);
        Ui.tint(state, unlocked ? R.color.accent : R.color.text_muted);
        list.addView(row);
    }

    private void editName() {
        View content = LayoutInflater.from(this).inflate(R.layout.dialog_name, null);
        EditText input = content.findViewById(R.id.etName);
        input.setText(progress.getUsername());
        input.setSelection(input.getText().length());
        new AlertDialog.Builder(this)
                .setTitle(R.string.profile_edit_name)
                .setView(content)
                .setPositiveButton(R.string.action_save, (d, w) -> {
                    String value = input.getText().toString().trim();
                    if (value.isEmpty()) {
                        toast(R.string.profile_name_empty);
                    } else {
                        progress.setUsername(value);
                        render();
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }
}
