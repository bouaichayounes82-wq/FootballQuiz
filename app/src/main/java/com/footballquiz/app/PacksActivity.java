package com.footballquiz.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.footballquiz.app.data.PackManager;
import com.footballquiz.app.ui.PackView;
import com.footballquiz.app.util.Anim;
import com.footballquiz.app.util.Ui;

import java.util.Random;

/** Boutique : choix d'un pack à ouvrir avec ses pièces. */
public class PacksActivity extends BaseActivity {

    private LinearLayout packList;
    private final Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_packs);
        bindBack(R.id.btnBack);
        ((TextView) findViewById(R.id.tvScreenEyebrow)).setText(R.string.packs_eyebrow);
        ((TextView) findViewById(R.id.tvScreenTitle)).setText(R.string.packs_title);
        packList = findViewById(R.id.packList);
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    private void render() {
        ((TextView) findViewById(R.id.tvCoins)).setText(Ui.number(progress.getCoins()));
        packList.removeAllViews();
        int index = 0;
        for (PackManager.Pack pack : PackManager.Pack.values()) {
            if (pack == PackManager.Pack.WELCOME && !progress.isWelcomePackAvailable()) continue;
            View item = LayoutInflater.from(this).inflate(R.layout.item_pack, packList, false);
            ((PackView) item.findViewById(R.id.packView)).setPack(pack);
            ((TextView) item.findViewById(R.id.tvPackName)).setText(pack.nameRes);
            ((TextView) item.findViewById(R.id.tvPackDesc)).setText(pack.descRes);
            ((TextView) item.findViewById(R.id.tvPackOdds)).setText(oddsText(pack));

            Button buy = item.findViewById(R.id.btnBuy);
            boolean free = pack == PackManager.Pack.WELCOME;
            boolean affordable = free || progress.getCoins() >= pack.price;
            buy.setText(free ? getString(R.string.pack_free) : Ui.number(pack.price));
            buy.setAlpha(affordable ? 1f : 0.5f);
            buy.setOnClickListener(v -> {
                if (!affordable) {
                    Anim.shake(findViewById(R.id.coinPill));
                    fx.wrong();
                    toast(getString(R.string.pack_not_enough, Ui.number(pack.price - progress.getCoins())));
                    return;
                }
                openPack(pack);
            });
            packList.addView(item);
            Anim.enter(item, 60L * index++);
        }
    }

    private String oddsText(PackManager.Pack pack) {
        StringBuilder sb = new StringBuilder();
        int[] labels = {R.string.tier_gold, R.string.tier_elite, R.string.tier_icon};
        for (int i = 0; i < 3; i++) {
            if (pack.odds[i] == 0) continue;
            if (sb.length() > 0) sb.append("  ·  ");
            sb.append(getString(labels[i])).append(' ').append(getString(R.string.percent, pack.odds[i]));
        }
        return sb.toString();
    }

    private void openPack(PackManager.Pack pack) {
        PackManager.Result result = PackManager.open(pack, progress, random);
        if (result == null) {
            render();
            return;
        }
        fx.tap();
        startActivity(new Intent(this, PackOpenActivity.class)
                .putExtra(PackOpenActivity.EXTRA_PACK, pack.id)
                .putExtra(PackOpenActivity.EXTRA_PLAYER, result.player.id)
                .putExtra(PackOpenActivity.EXTRA_DUPLICATE, result.duplicate)
                .putExtra(PackOpenActivity.EXTRA_REFUND, result.refund));
    }
}
