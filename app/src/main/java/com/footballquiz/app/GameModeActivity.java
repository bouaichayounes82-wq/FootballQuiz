package com.footballquiz.app;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.footballquiz.app.model.GameMode;
import com.footballquiz.app.util.Anim;
import com.footballquiz.app.util.Ui;

/** Liste complète des modes de jeu. */
public class GameModeActivity extends BaseActivity {

    public static final String EXTRA_MODE = "extra_mode";

    /** Intent qui lance le bon écran de jeu pour un mode donné. */
    public static Intent intentFor(Context context, GameMode mode) {
        Class<?> target = mode == GameMode.MYSTERY ? MysteryPlayerActivity.class : QuizActivity.class;
        return new Intent(context, target).putExtra(EXTRA_MODE, mode.id);
    }

    private LinearLayout modeList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modes);
        bindBack(R.id.btnBack);
        ((TextView) findViewById(R.id.tvScreenEyebrow)).setText(R.string.modes_eyebrow);
        ((TextView) findViewById(R.id.tvScreenTitle)).setText(R.string.modes_title);
        modeList = findViewById(R.id.modeList);

        LayoutInflater inflater = LayoutInflater.from(this);
        GameMode[] modes = GameMode.values();
        for (int i = 0; i < modes.length; i++) {
            GameMode mode = modes[i];
            View card = inflater.inflate(R.layout.item_mode_card, modeList, false);
            Ui.tintBackground(card.findViewById(R.id.iconBox), mode.softColorRes);
            ImageView icon = card.findViewById(R.id.ivIcon);
            icon.setImageResource(mode.iconRes);
            Ui.tint(icon, mode.colorRes);
            ((TextView) card.findViewById(R.id.tvTitle)).setText(mode.titleRes);
            ((TextView) card.findViewById(R.id.tvDesc)).setText(mode.descRes);
            ((TextView) card.findViewById(R.id.tvTag)).setText(mode.tagRes);
            card.setTag(mode);
            card.setOnClickListener(v -> {
                fx.tap();
                startActivity(intentFor(this, mode));
            });
            modeList.addView(card);
            Anim.enter(card, 50L * i);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        for (int i = 0; i < modeList.getChildCount(); i++) {
            View card = modeList.getChildAt(i);
            GameMode mode = (GameMode) card.getTag();
            TextView record = card.findViewById(R.id.tvRecord);
            int best = mode.hasRecord() ? progress.getBestScore(mode) : 0;
            if (best > 0) {
                record.setVisibility(View.VISIBLE);
                record.setText(getString(R.string.record_value, Ui.number(best)));
            } else {
                record.setVisibility(View.GONE);
            }
        }
    }
}
