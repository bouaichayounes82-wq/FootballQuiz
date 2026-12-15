package com.footballquiz.app.model;

/** Bilan d'une partie, transmis au gestionnaire de progression. */
public final class GameResult {

    public final GameMode mode;
    public final int correct;
    public final int total;
    public final int score;
    public final int bestStreak;
    public final boolean won;

    public GameResult(GameMode mode, int correct, int total, int score, int bestStreak, boolean won) {
        this.mode = mode;
        this.correct = Math.max(0, correct);
        this.total = Math.max(0, total);
        this.score = Math.max(0, score);
        this.bestStreak = Math.max(0, bestStreak);
        this.won = won;
    }

    public boolean isPerfect() {
        return total >= 5 && correct == total;
    }

    public int accuracyPercent() {
        return total == 0 ? 0 : Math.round(correct * 100f / total);
    }
}
