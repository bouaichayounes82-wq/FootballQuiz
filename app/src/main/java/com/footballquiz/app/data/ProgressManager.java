package com.footballquiz.app.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.footballquiz.app.R;
import com.footballquiz.app.model.GameMode;
import com.footballquiz.app.model.GameResult;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TimeZone;

/**
 * Progression du joueur, stockée localement (SharedPreferences).
 * Toutes les écritures passent par cette classe.
 */
public class ProgressManager {

    public static final int XP_PER_LEVEL = 500;
    public static final int MAX_NAME_LENGTH = 18;

    private static final String PREF = "football_quiz_progress";

    private static final String K_XP = "xp";
    private static final String K_COINS = "coins";
    private static final String K_PLAYED = "played";
    private static final String K_WINS = "wins";
    private static final String K_COLLECTION = "collection";
    private static final String K_SOUND = "sound";
    private static final String K_VIBRATION = "vibration";
    private static final String K_NAME = "username";
    private static final String K_TOTAL_CORRECT = "total_correct";
    private static final String K_TOTAL_ANSWERED = "total_answered";
    private static final String K_BEST_STREAK = "best_streak";
    private static final String K_BEST_PREFIX = "best_";
    private static final String K_MODES = "modes_played";
    private static final String K_ACHIEVEMENTS = "achievements";
    private static final String K_DAILY_DAY = "daily_day";
    private static final String K_DAILY_STREAK = "daily_streak";
    private static final String K_WELCOME_PACK = "welcome_pack_used";
    private static final String K_PACKS_OPENED = "packs_opened";

    private final SharedPreferences prefs;
    private final Context context;

    /** Récompense calculée à la fin d'une partie. */
    public static final class Reward {
        public int xp;
        public int coins;
        public int levelBefore;
        public int levelAfter;
        public boolean newRecord;
        public int previousRecord;
        public final List<Achievement> unlocked = new ArrayList<>();

        public boolean leveledUp() {
            return levelAfter > levelBefore;
        }
    }

    public ProgressManager(Context context) {
        this.context = context.getApplicationContext();
        this.prefs = this.context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    // ---------------------------------------------------------------- Lecture

    public int getXp() { return prefs.getInt(K_XP, 0); }
    public int getCoins() { return prefs.getInt(K_COINS, 0); }
    public int getPlayed() { return prefs.getInt(K_PLAYED, 0); }
    public int getWins() { return prefs.getInt(K_WINS, 0); }
    public int getTotalCorrect() { return prefs.getInt(K_TOTAL_CORRECT, 0); }
    public int getTotalAnswered() { return prefs.getInt(K_TOTAL_ANSWERED, 0); }
    public int getBestStreak() { return prefs.getInt(K_BEST_STREAK, 0); }

    public int getLevel() { return levelFor(getXp()); }
    public int getXpInLevel() { return getXp() % XP_PER_LEVEL; }
    public int getXpToNextLevel() { return XP_PER_LEVEL - getXpInLevel(); }

    public static int levelFor(int xp) {
        return Math.max(1, xp / XP_PER_LEVEL + 1);
    }

    public int getAccuracyPercent() {
        int answered = getTotalAnswered();
        return answered == 0 ? 0 : Math.round(getTotalCorrect() * 100f / answered);
    }

    /** Titre affiché selon le niveau. */
    public int getRankRes() {
        int level = getLevel();
        if (level >= 15) return R.string.rank_legend;
        if (level >= 10) return R.string.rank_international;
        if (level >= 7) return R.string.rank_pro;
        if (level >= 4) return R.string.rank_semi_pro;
        if (level >= 2) return R.string.rank_amateur;
        return R.string.rank_rookie;
    }

    public String getUsername() {
        String name = prefs.getString(K_NAME, null);
        return (name == null || name.trim().isEmpty()) ? context.getString(R.string.default_username) : name;
    }

    public void setUsername(String name) {
        String clean = name == null ? "" : name.trim().replaceAll("\\s+", " ");
        if (clean.length() > MAX_NAME_LENGTH) clean = clean.substring(0, MAX_NAME_LENGTH);
        prefs.edit().putString(K_NAME, clean).apply();
    }

    public int getBestScore(GameMode mode) {
        return prefs.getInt(K_BEST_PREFIX + mode.id, 0);
    }

    public int getModesPlayedCount() {
        return getStringSet(K_MODES).size();
    }

    // ------------------------------------------------------------ Collection

    public Set<String> getCollection() { return getStringSet(K_COLLECTION); }
    public int getCollectionCount() { return getCollection().size(); }

    public boolean isCollected(String playerId) {
        return playerId != null && getCollection().contains(playerId);
    }

    /** @return true si le joueur vient d'être ajouté (nouvelle carte). */
    public boolean addToCollection(String playerId) {
        if (playerId == null || playerId.trim().isEmpty()) return false;
        Set<String> collection = getCollection();
        boolean added = collection.add(playerId);
        if (added) prefs.edit().putStringSet(K_COLLECTION, collection).apply();
        return added;
    }

    // ---------------------------------------------------------------- Partie

    /**
     * Enregistre une partie terminée et calcule les récompenses.
     * À appeler une seule fois par partie.
     */
    public Reward recordGame(GameResult r) {
        Reward reward = new Reward();
        reward.levelBefore = getLevel();
        reward.previousRecord = getBestScore(r.mode);

        if (r.mode == GameMode.DUEL) {
            reward.xp = r.correct * 15;
            reward.coins = r.correct * 2;
        } else {
            reward.xp = r.correct * 25 + Math.min(r.bestStreak, 10) * 5 + r.score / 20 + (r.won ? 100 : 0);
            reward.coins = r.correct * 3 + (r.won ? 20 : 0);
        }

        SharedPreferences.Editor e = prefs.edit();
        e.putInt(K_XP, getXp() + reward.xp);
        e.putInt(K_COINS, getCoins() + reward.coins);
        e.putInt(K_PLAYED, getPlayed() + 1);
        if (r.won) e.putInt(K_WINS, getWins() + 1);

        if (r.mode != GameMode.DUEL) {
            e.putInt(K_TOTAL_CORRECT, getTotalCorrect() + r.correct);
            e.putInt(K_TOTAL_ANSWERED, getTotalAnswered() + r.total);
            if (r.bestStreak > getBestStreak()) e.putInt(K_BEST_STREAK, r.bestStreak);
            if (r.mode.hasRecord() && r.score > reward.previousRecord) {
                e.putInt(K_BEST_PREFIX + r.mode.id, r.score);
                reward.newRecord = reward.previousRecord > 0;
            }
        }

        Set<String> modes = getStringSet(K_MODES);
        modes.add(r.mode.id);
        e.putStringSet(K_MODES, modes);
        e.commit();

        // Succès (évalués après la mise à jour des statistiques).
        Set<String> owned = getStringSet(K_ACHIEVEMENTS);
        for (Achievement a : Achievement.eligible(this, r)) {
            if (owned.add(a.id)) reward.unlocked.add(a);
        }
        if (!reward.unlocked.isEmpty()) {
            int bonus = reward.unlocked.size() * Achievement.REWARD_COINS;
            reward.coins += bonus;
            prefs.edit()
                    .putStringSet(K_ACHIEVEMENTS, owned)
                    .putInt(K_COINS, getCoins() + bonus)
                    .commit();
        }

        reward.levelAfter = getLevel();
        return reward;
    }

    public Set<String> getUnlockedAchievements() {
        return getStringSet(K_ACHIEVEMENTS);
    }

    // ----------------------------------------------------------------- Pièces

    public boolean spendCoins(int amount) {
        if (amount <= 0 || getCoins() < amount) return false;
        prefs.edit().putInt(K_COINS, getCoins() - amount).apply();
        return true;
    }

    public void addCoins(int amount) {
        if (amount <= 0) return;
        prefs.edit().putInt(K_COINS, getCoins() + amount).apply();
    }

    // ------------------------------------------------------------------ Packs

    public boolean isWelcomePackAvailable() {
        return !prefs.getBoolean(K_WELCOME_PACK, false);
    }

    public void consumeWelcomePack() {
        prefs.edit().putBoolean(K_WELCOME_PACK, true).apply();
    }

    public int getPacksOpened() {
        return prefs.getInt(K_PACKS_OPENED, 0);
    }

    public void recordPackOpened() {
        prefs.edit().putInt(K_PACKS_OPENED, getPacksOpened() + 1).apply();
    }

    // ---------------------------------------------------------- Bonus du jour

    public boolean canClaimDaily() {
        return prefs.getLong(K_DAILY_DAY, -1) < today();
    }

    /** Série de jours si le bonus est récupéré aujourd'hui. */
    public int getNextDailyStreak() {
        long last = prefs.getLong(K_DAILY_DAY, -1);
        int streak = prefs.getInt(K_DAILY_STREAK, 0);
        long today = today();
        if (last == today) return streak;
        return last == today - 1 ? streak + 1 : 1;
    }

    public static int dailyRewardFor(int streak) {
        return 25 + 15 * Math.min(Math.max(streak, 1) - 1, 6);
    }

    /** @return pièces gagnées, ou 0 si déjà récupéré aujourd'hui. */
    public int claimDaily() {
        if (!canClaimDaily()) return 0;
        int streak = getNextDailyStreak();
        int reward = dailyRewardFor(streak);
        prefs.edit()
                .putLong(K_DAILY_DAY, today())
                .putInt(K_DAILY_STREAK, streak)
                .putInt(K_COINS, getCoins() + reward)
                .apply();
        return reward;
    }

    public int getDailyStreak() {
        long last = prefs.getLong(K_DAILY_DAY, -1);
        return last >= today() - 1 ? prefs.getInt(K_DAILY_STREAK, 0) : 0;
    }

    private static long today() {
        long now = System.currentTimeMillis();
        return (now + TimeZone.getDefault().getOffset(now)) / 86_400_000L;
    }

    // -------------------------------------------------------------- Réglages

    public boolean isSoundEnabled() { return prefs.getBoolean(K_SOUND, true); }
    public void setSoundEnabled(boolean enabled) { prefs.edit().putBoolean(K_SOUND, enabled).apply(); }
    public boolean isVibrationEnabled() { return prefs.getBoolean(K_VIBRATION, true); }
    public void setVibrationEnabled(boolean enabled) { prefs.edit().putBoolean(K_VIBRATION, enabled).apply(); }

    public void resetProgress() {
        prefs.edit().clear().apply();
    }

    private Set<String> getStringSet(String key) {
        Set<String> saved = prefs.getStringSet(key, null);
        return saved == null ? new HashSet<>() : new HashSet<>(saved);
    }
}
