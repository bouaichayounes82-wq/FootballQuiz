package com.footballquiz.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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

/** Écran d'accueil : progression, mode vedette, bonus quotidien et accès rapides. */
public class MainActivity extends BaseActivity {

    private static final GameMode[] HOME_MODES = {
            GameMode.CAREER, GameMode.WHO, GameMode.CLUB, GameMode.SPRINT
    };

    private TextView tvAvatar, tvGreeting, tvRank, tvCoins, tvLevel, tvXp, tvXpNext;
    private TextView tvDailyDesc, tvCollectionCount, tvAchievementsCount, tvHeroRecord;
    private ProgressBar progressLevel;
    private Button btnDaily;
    private LinearLayout gridModes;
    private boolean animated;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvAvatar = findViewById(R.id.tvAvatar);
        tvGreeting = findViewById(R.id.tvGreeting);
        tvRank = findViewById(R.id.tvRank);
        tvCoins = findViewById(R.id.tvCoins);
        tvLevel = findViewById(R.id.tvLevel);
        tvXp = findViewById(R.id.tvXp);
        tvXpNext = findViewById(R.id.tvXpNext);
        tvDailyDesc = findViewById(R.id.tvDailyDesc);
        tvCollectionCount = findViewById(R.id.tvCollectionCount);
        tvAchievementsCount = findViewById(R.id.tvAchievementsCount);
        tvHeroRecord = findViewById(R.id.tvHeroRecord);
        progressLevel = findViewById(R.id.progressLevel);
        btnDaily = findViewById(R.id.btnDaily);
        gridModes = findViewById(R.id.gridModes);

        progressLevel.setMax(ProgressManager.XP_PER_LEVEL);

        findViewById(R.id.btnPlay).setOnClickListener(v -> startMode(GameMode.MYSTERY));
        findViewById(R.id.cardHero).setOnClickListener(v -> startMode(GameMode.MYSTERY));
        findViewById(R.id.btnModes).setOnClickListener(v -> open(GameModeActivity.class));
        findViewById(R.id.btnCollection).setOnClickListener(v -> open(CollectionActivity.class));
        findViewById(R.id.btnProfile).setOnClickListener(v -> open(ProfileActivity.class));
        findViewById(R.id.btnSettings).setOnClickListener(v -> open(SettingsActivity.class));
        tvAvatar.setOnClickListener(v -> open(ProfileActivity.class));
        btnDaily.setOnClickListener(v -> claimDaily());
        findViewById(R.id.bannerPacks).setOnClickListener(v -> open(PacksActivity.class));
        ((com.footballquiz.app.ui.PackView) findViewById(R.id.homePack1)).setPack(com.footballquiz.app.data.PackManager.Pack.GOLD);
        ((com.footballquiz.app.ui.PackView) findViewById(R.id.homePack2)).setPack(com.footballquiz.app.data.PackManager.Pack.ELITE);
        ((com.footballquiz.app.ui.PackView) findViewById(R.id.homePack3)).setPack(com.footballquiz.app.data.PackManager.Pack.ICON);

        buildModeGrid();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
        if (!animated) {
            animated = true;
            int[] ids = {R.id.header, R.id.cardLevel, R.id.cardHero, R.id.cardDaily, R.id.bannerPacks, R.id.gridModes};
            for (int i = 0; i < ids.length; i++) {
                Anim.enter(findViewById(ids[i]), 60L * i);
            }
        }
    }

    private void refresh() {
        String name = progress.getUsername();
        tvAvatar.setText(Ui.initials(name));
        tvGreeting.setText(getString(R.string.home_greeting_name, name));
        tvRank.setText(getString(R.string.home_rank_line, getString(progress.getRankRes())));
        tvCoins.setText(Ui.number(progress.getCoins()));

        tvLevel.setText(String.valueOf(progress.getLevel()));
        tvXp.setText(getString(R.string.xp_progress, progress.getXpInLevel(), ProgressManager.XP_PER_LEVEL));
        tvXpNext.setText(getString(R.string.xp_to_next, progress.getXpToNextLevel(), progress.getLevel() + 1));
        progressLevel.setProgress(progress.getXpInLevel());

        int best = progress.getBestScore(GameMode.MYSTERY);
        tvHeroRecord.setText(best > 0
                ? getString(R.string.record_value, Ui.number(best))
                : getString(R.string.home_hero_first));

        tvCollectionCount.setText(getString(R.string.collection_progress,
                progress.getCollectionCount(), PlayerRepository.getPlayerCount()));
        tvAchievementsCount.setText(getString(R.string.achievements_progress,
                progress.getUnlockedAchievements().size(), Achievement.values().length));

        boolean freePack = progress.isWelcomePackAvailable();
        findViewById(R.id.tvPacksBadge).setVisibility(freePack ? View.VISIBLE : View.GONE);
        ((TextView) findViewById(R.id.tvPacksDesc)).setText(freePack
                ? getString(R.string.packs_banner_free)
                : getString(R.string.packs_banner_desc, Ui.number(progress.getCoins())));

        refreshDaily();
        refreshModeRecords();
    }

    private void refreshDaily() {
        int streak = progress.getNextDailyStreak();
        if (progress.canClaimDaily()) {
            btnDaily.setEnabled(true);
            btnDaily.setText(R.string.daily_claim);
            tvDailyDesc.setText(getString(R.string.daily_available, streak,
                    ProgressManager.dailyRewardFor(streak)));
        } else {
            btnDaily.setEnabled(false);
            btnDaily.setText(R.string.daily_done);
            tvDailyDesc.setText(getString(R.string.daily_claimed, progress.getDailyStreak()));
        }
    }

    private void claimDaily() {
        int coins = progress.claimDaily();
        if (coins > 0) {
            fx.success();
            Anim.pulse(findViewById(R.id.coinPill));
            Anim.pop(findViewById(R.id.ivDaily));
            toast(getString(R.string.daily_toast, coins));
            refresh();
        }
    }

    private void buildModeGrid() {
        LayoutInflater inflater = LayoutInflater.from(this);
        LinearLayout row = null;
        for (int i = 0; i < HOME_MODES.length; i++) {
            if (i % 2 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (i > 0) rp.topMargin = Ui.dp(this, 12);
                gridModes.addView(row, rp);
            }
            GameMode mode = HOME_MODES[i];
            View tile = inflater.inflate(R.layout.item_mode_tile, row, false);
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) tile.getLayoutParams();
            if (i % 2 == 0) lp.setMarginEnd(Ui.dp(this, 6));
            else lp.setMarginStart(Ui.dp(this, 6));

            Ui.tintBackground(tile.findViewById(R.id.iconBox), mode.softColorRes);
            ImageView icon = tile.findViewById(R.id.ivIcon);
            icon.setImageResource(mode.iconRes);
            Ui.tint(icon, mode.colorRes);
            ((TextView) tile.findViewById(R.id.tvTitle)).setText(mode.titleRes);
            ((TextView) tile.findViewById(R.id.tvDesc)).setText(mode.descRes);
            TextView tag = tile.findViewById(R.id.tvTag);
            tag.setTextColor(Ui.color(this, mode.colorRes));
            tag.setTag(mode);
            tile.setOnClickListener(v -> startMode(mode));
            row.addView(tile, lp);
        }
    }

    private void refreshModeRecords() {
        for (int r = 0; r < gridModes.getChildCount(); r++) {
            ViewGroup row = (ViewGroup) gridModes.getChildAt(r);
            for (int c = 0; c < row.getChildCount(); c++) {
                TextView tag = row.getChildAt(c).findViewById(R.id.tvTag);
                GameMode mode = (GameMode) tag.getTag();
                int best = progress.getBestScore(mode);
                tag.setText(best > 0 ? getString(R.string.record_value, Ui.number(best)) : getString(mode.tagRes));
            }
        }
    }

    private void startMode(GameMode mode) {
        fx.tap();
        startActivity(GameModeActivity.intentFor(this, mode));
    }
}
