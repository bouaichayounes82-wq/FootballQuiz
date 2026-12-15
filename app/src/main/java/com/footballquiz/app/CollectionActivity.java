package com.footballquiz.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.footballquiz.app.data.CardRepository;
import com.footballquiz.app.data.PlayerRepository;
import com.footballquiz.app.model.CardTier;
import com.footballquiz.app.model.Player;
import com.footballquiz.app.ui.PackView;
import com.footballquiz.app.ui.PlayerCardView;
import com.footballquiz.app.util.Anim;
import com.footballquiz.app.util.Ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/** Album de cartes : filtres par niveau, tri, accès aux packs et à la fiche de chaque carte. */
public class CollectionActivity extends BaseActivity {

    private enum Filter {
        ALL(R.string.filter_all), ICON(R.string.tier_icon_plural), ELITE(R.string.tier_elite_plural),
        GOLD(R.string.tier_gold_plural), LOCKED(R.string.filter_locked);

        final int labelRes;

        Filter(int labelRes) {
            this.labelRes = labelRes;
        }
    }

    private Filter filter = Filter.ALL;
    private boolean sortByRating = true;
    private LinearLayout grid;
    private final List<TextView> chips = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_collection);
        bindBack(R.id.btnBack);
        ((TextView) findViewById(R.id.tvScreenEyebrow)).setText(R.string.collection_eyebrow);
        ((TextView) findViewById(R.id.tvScreenTitle)).setText(R.string.collection_title);
        grid = findViewById(R.id.gridCollection);

        ((PackView) findViewById(R.id.bannerPack)).setPack(com.footballquiz.app.data.PackManager.Pack.ELITE);
        findViewById(R.id.bannerPacks).setOnClickListener(v -> open(PacksActivity.class));

        LinearLayout chipRow = findViewById(R.id.chipRow);
        for (Filter f : Filter.values()) {
            TextView chip = new TextView(this);
            chip.setText(f.labelRes);
            chip.setTextSize(13);
            chip.setGravity(android.view.Gravity.CENTER);
            chip.setBackgroundResource(R.drawable.bg_chip_selectable);
            chip.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
            int pad = Ui.dp(this, 14);
            chip.setPadding(pad, 0, pad, 0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(this, 34));
            if (!chips.isEmpty()) lp.setMarginStart(Ui.dp(this, 8));
            chip.setOnClickListener(v -> {
                filter = f;
                renderGrid();
            });
            chipRow.addView(chip, lp);
            chips.add(chip);
        }

        TextView sort = findViewById(R.id.btnSort);
        sort.setOnClickListener(v -> {
            sortByRating = !sortByRating;
            renderGrid();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        renderSummary();
        renderGrid();
    }

    private void renderSummary() {
        Set<String> owned = progress.getCollection();
        int total = PlayerRepository.getPlayerCount();
        int[] have = new int[3];
        int[] all = new int[3];
        List<Player> ownedPlayers = new ArrayList<>();
        for (Player p : PlayerRepository.getPlayers()) {
            int t = CardRepository.tier(p).ordinal();
            all[t]++;
            if (owned.contains(p.id)) {
                have[t]++;
                ownedPlayers.add(p);
            }
        }
        ((TextView) findViewById(R.id.tvCollectionCount)).setText(getString(R.string.collection_progress, ownedPlayers.size(), total));
        ((TextView) findViewById(R.id.tvCollectionPercent)).setText(
                getString(R.string.percent, total == 0 ? 0 : Math.round(ownedPlayers.size() * 100f / total)));
        ProgressBar bar = findViewById(R.id.progressCollection);
        bar.setMax(total);
        bar.setProgress(ownedPlayers.size());
        ((TextView) findViewById(R.id.tvCountIcon)).setText(getString(R.string.fraction,
                have[CardTier.ICON.ordinal()], all[CardTier.ICON.ordinal()]));
        ((TextView) findViewById(R.id.tvCountElite)).setText(getString(R.string.fraction,
                have[CardTier.ELITE.ordinal()], all[CardTier.ELITE.ordinal()]));
        ((TextView) findViewById(R.id.tvCountGold)).setText(getString(R.string.fraction,
                have[CardTier.GOLD.ordinal()], all[CardTier.GOLD.ordinal()]));
        ((TextView) findViewById(R.id.tvCollectionValue)).setText(getString(R.string.collection_value,
                Ui.number(CardRepository.collectionValue(ownedPlayers))));

        TextView banner = findViewById(R.id.tvBannerDesc);
        banner.setText(progress.isWelcomePackAvailable()
                ? getString(R.string.packs_banner_free)
                : getString(R.string.packs_banner_desc, Ui.number(progress.getCoins())));
    }

    private void renderGrid() {
        for (int i = 0; i < chips.size(); i++) {
            boolean selected = Filter.values()[i] == filter;
            chips.get(i).setSelected(selected);
            chips.get(i).setTextColor(Ui.color(this, selected ? R.color.on_accent : R.color.text_secondary));
        }
        ((TextView) findViewById(R.id.btnSort)).setText(sortByRating ? R.string.sort_rating : R.string.sort_name);

        Set<String> owned = progress.getCollection();
        List<Player> visible = new ArrayList<>();
        for (Player p : PlayerRepository.getPlayers()) {
            boolean has = owned.contains(p.id);
            CardTier tier = CardRepository.tier(p);
            switch (filter) {
                case ICON: if (!has || tier != CardTier.ICON) continue; break;
                case ELITE: if (!has || tier != CardTier.ELITE) continue; break;
                case GOLD: if (!has || tier != CardTier.GOLD) continue; break;
                case LOCKED: if (has) continue; break;
                default: break;
            }
            visible.add(p);
        }
        Collections.sort(visible, (a, b) -> {
            boolean ha = owned.contains(a.id), hb = owned.contains(b.id);
            if (ha != hb) return ha ? -1 : 1; // cartes possédées d'abord
            if (sortByRating) {
                int diff = CardRepository.overall(b) - CardRepository.overall(a);
                if (diff != 0) return diff;
            }
            return a.name.compareTo(b.name);
        });

        ((TextView) findViewById(R.id.tvResultCount)).setText(getResources().getQuantityString(
                R.plurals.cards_count, visible.size(), visible.size()));
        findViewById(R.id.emptyState).setVisibility(
                visible.isEmpty() || (owned.isEmpty() && filter == Filter.ALL) ? View.VISIBLE : View.GONE);

        grid.removeAllViews();
        LinearLayout row = null;
        int gap = Ui.dp(this, 10);
        for (int i = 0; i < visible.size(); i++) {
            if (i % 2 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rp.topMargin = i > 0 ? gap + Ui.dp(this, 4) : 0;
                grid.addView(row, rp);
            }
            Player p = visible.get(i);
            boolean has = owned.contains(p.id);
            PlayerCardView card = new PlayerCardView(this);
            card.setPlayer(p, has);
            card.setClickable(true);
            card.setStateListAnimator(android.animation.AnimatorInflater.loadStateListAnimator(this, R.animator.press_scale));
            card.setOnClickListener(v -> {
                if (has) {
                    fx.tap();
                    startActivity(new Intent(this, CardDetailActivity.class)
                            .putExtra(CardDetailActivity.EXTRA_PLAYER, p.id));
                } else {
                    Anim.shake(v);
                    toast(R.string.card_locked_toast);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i % 2 == 0) lp.setMarginEnd(gap / 2);
            else lp.setMarginStart(gap / 2);
            row.addView(card, lp);
            if (i < 6) Anim.enter(card, 40L * i);
        }
        if (row != null && visible.size() % 2 == 1) {
            View spacer = new View(this);
            LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(0, 1, 1f);
            sp.setMarginStart(gap / 2);
            row.addView(spacer, sp);
        }
    }
}
