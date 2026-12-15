package com.footballquiz.app.model;

import java.util.Collections;
import java.util.List;

/** Question à choix multiples générée par {@code QuestionFactory}. */
public final class Question {

    public enum Type { WHO_AM_I, CLUB_CAREER, CLUB_CURRENT, NATIONALITY }

    public final Type type;
    public final Player player;
    public final String prompt;
    public final List<Clue> clues;
    public final List<String> options;
    public final int correctIndex;

    public Question(Type type, Player player, String prompt, List<Clue> clues,
                    List<String> options, int correctIndex) {
        this.type = type;
        this.player = player;
        this.prompt = prompt;
        this.clues = Collections.unmodifiableList(clues);
        this.options = Collections.unmodifiableList(options);
        this.correctIndex = correctIndex;
    }

    public String correctAnswer() {
        return options.get(correctIndex);
    }

    /** Seules les questions où il faut retrouver le joueur lui-même le débloquent. */
    public boolean unlocksPlayer() {
        return type == Type.WHO_AM_I;
    }
}
