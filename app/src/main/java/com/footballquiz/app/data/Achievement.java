package com.footballquiz.app.data;

import com.footballquiz.app.R;
import com.footballquiz.app.model.GameMode;
import com.footballquiz.app.model.GameResult;

import java.util.ArrayList;
import java.util.List;

/** Succès débloquables. Chaque succès rapporte {@link #REWARD_COINS} pièces. */
public enum Achievement {

    FIRST_GAME("first_game", R.string.ach_first_game, R.string.ach_first_game_desc, R.drawable.ic_play),
    FIRST_WIN("first_win", R.string.ach_first_win, R.string.ach_first_win_desc, R.drawable.ic_trophy),
    PERFECT("perfect", R.string.ach_perfect, R.string.ach_perfect_desc, R.drawable.ic_star),
    STREAK_5("streak_5", R.string.ach_streak5, R.string.ach_streak5_desc, R.drawable.ic_fire),
    STREAK_10("streak_10", R.string.ach_streak10, R.string.ach_streak10_desc, R.drawable.ic_fire),
    SPRINT_15("sprint_15", R.string.ach_sprint15, R.string.ach_sprint15_desc, R.drawable.ic_bolt),
    GAMES_25("games_25", R.string.ach_games25, R.string.ach_games25_desc, R.drawable.ic_calendar),
    ALL_MODES("all_modes", R.string.ach_all_modes, R.string.ach_all_modes_desc, R.drawable.ic_grid),
    COLLECTOR_10("collector_10", R.string.ach_collector10, R.string.ach_collector10_desc, R.drawable.ic_person),
    COLLECTOR_ALL("collector_all", R.string.ach_collector_all, R.string.ach_collector_all_desc, R.drawable.ic_shield),
    LEVEL_5("level_5", R.string.ach_level5, R.string.ach_level5_desc, R.drawable.ic_target),
    LEVEL_10("level_10", R.string.ach_level10, R.string.ach_level10_desc, R.drawable.ic_trophy);

    public static final int REWARD_COINS = 50;

    public final String id;
    public final int titleRes;
    public final int descRes;
    public final int iconRes;

    Achievement(String id, int titleRes, int descRes, int iconRes) {
        this.id = id;
        this.titleRes = titleRes;
        this.descRes = descRes;
        this.iconRes = iconRes;
    }

    public static Achievement fromId(String id) {
        for (Achievement a : values()) {
            if (a.id.equals(id)) return a;
        }
        return null;
    }

    /** Succès dont la condition est remplie (déjà débloqués compris). */
    static List<Achievement> eligible(ProgressManager pm, GameResult r) {
        List<Achievement> list = new ArrayList<>();
        if (pm.getPlayed() >= 1) list.add(FIRST_GAME);
        if (pm.getWins() >= 1) list.add(FIRST_WIN);
        if (r != null && r.isPerfect() && r.mode != GameMode.DUEL) list.add(PERFECT);
        if (pm.getBestStreak() >= 5) list.add(STREAK_5);
        if (pm.getBestStreak() >= 10) list.add(STREAK_10);
        if (r != null && r.mode == GameMode.SPRINT && r.correct >= 15) list.add(SPRINT_15);
        if (pm.getPlayed() >= 25) list.add(GAMES_25);
        if (pm.getModesPlayedCount() >= GameMode.values().length) list.add(ALL_MODES);
        if (pm.getCollectionCount() >= 10) list.add(COLLECTOR_10);
        if (pm.getCollectionCount() >= PlayerRepository.getPlayerCount()) list.add(COLLECTOR_ALL);
        if (pm.getLevel() >= 5) list.add(LEVEL_5);
        if (pm.getLevel() >= 10) list.add(LEVEL_10);
        return list;
    }
}
