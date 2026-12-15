package com.footballquiz.app.model;

import com.footballquiz.app.R;

/** Catalogue des modes de jeu et de leur identité visuelle. */
public enum GameMode {

    MYSTERY("mystery", R.string.mode_mystery, R.string.mode_mystery_desc, R.string.mode_mystery_tag,
            R.drawable.ic_target, R.color.accent, R.color.accent_soft),
    CAREER("career", R.string.mode_career, R.string.mode_career_desc, R.string.mode_career_tag,
            R.drawable.ic_search, R.color.info, R.color.info_soft),
    WHO("who", R.string.mode_who, R.string.mode_who_desc, R.string.mode_who_tag,
            R.drawable.ic_help, R.color.purple, R.color.purple_soft),
    CLUB("club", R.string.mode_club, R.string.mode_club_desc, R.string.mode_club_tag,
            R.drawable.ic_shield, R.color.gold, R.color.gold_soft),
    SPRINT("sprint", R.string.mode_sprint, R.string.mode_sprint_desc, R.string.mode_sprint_tag,
            R.drawable.ic_bolt, R.color.orange, R.color.orange_soft),
    DUEL("duel", R.string.mode_duel, R.string.mode_duel_desc, R.string.mode_duel_tag,
            R.drawable.ic_group, R.color.danger, R.color.danger_soft);

    public final String id;
    public final int titleRes;
    public final int descRes;
    public final int tagRes;
    public final int iconRes;
    public final int colorRes;
    public final int softColorRes;

    GameMode(String id, int titleRes, int descRes, int tagRes, int iconRes, int colorRes, int softColorRes) {
        this.id = id;
        this.titleRes = titleRes;
        this.descRes = descRes;
        this.tagRes = tagRes;
        this.iconRes = iconRes;
        this.colorRes = colorRes;
        this.softColorRes = softColorRes;
    }

    /** Les records ne sont pas pertinents en duel (deux joueurs sur un même appareil). */
    public boolean hasRecord() {
        return this != DUEL;
    }

    public static GameMode fromId(String id) {
        if (id != null) {
            for (GameMode mode : values()) {
                if (mode.id.equals(id)) {
                    return mode;
                }
            }
        }
        return null;
    }
}
