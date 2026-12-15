package com.footballquiz.app.model;

import com.footballquiz.app.R;

/** Niveau d'une carte de joueur. */
public enum CardTier {

    GOLD(R.string.tier_gold, R.color.tier_gold),
    ELITE(R.string.tier_elite, R.color.accent),
    ICON(R.string.tier_icon, R.color.tier_icon);

    public final int labelRes;
    public final int colorRes;

    CardTier(int labelRes, int colorRes) {
        this.labelRes = labelRes;
        this.colorRes = colorRes;
    }
}
