package com.footballquiz.app.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Joueur de la base locale.
 * Les données sont immuables : un joueur est créé une fois dans {@code PlayerRepository}.
 */
public final class Player {

    public static final String RETIRED = "Retraité";

    public static final int DIFFICULTY_EASY = 1;
    public static final int DIFFICULTY_MEDIUM = 2;
    public static final int DIFFICULTY_HARD = 3;

    public final String id;
    public final String name;
    public final String nationality;
    public final String position;
    public final String club;
    public final List<String> formerClubs;
    public final int birthYear;
    public final String hint;
    public final int difficulty;
    public final List<String> aliases;
    public final String initials;

    public Player(String id, String name, String nationality, String position, String club,
                  String[] formerClubs, int birthYear, int difficulty, String hint, String... aliases) {
        this.id = id;
        this.name = name;
        this.nationality = nationality;
        this.position = position;
        this.club = club;
        this.formerClubs = Collections.unmodifiableList(toList(formerClubs));
        this.birthYear = birthYear;
        this.difficulty = Math.max(DIFFICULTY_EASY, Math.min(DIFFICULTY_HARD, difficulty));
        this.hint = hint;
        this.aliases = Collections.unmodifiableList(toList(aliases));
        this.initials = computeInitials(name);
    }

    public boolean isRetired() {
        return RETIRED.equals(club);
    }

    /** Tous les clubs connus du joueur (club actuel inclus s'il est en activité). */
    public List<String> allClubs() {
        List<String> clubs = new ArrayList<>(formerClubs);
        if (!isRetired() && !clubs.contains(club)) {
            clubs.add(club);
        }
        return clubs;
    }

    /** Anciens clubs affichables, ou un tiret si aucun. */
    public String formerClubsText() {
        if (formerClubs.isEmpty()) {
            return "—";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < formerClubs.size(); i++) {
            if (i > 0) sb.append(" · ");
            sb.append(formerClubs.get(i));
        }
        return sb.toString();
    }

    private static List<String> toList(String[] values) {
        List<String> list = new ArrayList<>();
        if (values != null) {
            for (String v : values) {
                if (v != null && !v.trim().isEmpty()) {
                    list.add(v.trim());
                }
            }
        }
        return list;
    }

    private static String computeInitials(String fullName) {
        String trimmed = fullName == null ? "" : fullName.trim();
        if (trimmed.isEmpty()) {
            return "?";
        }
        String[] parts = trimmed.split("\\s+");
        if (parts.length >= 2) {
            return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
        }
        return trimmed.substring(0, Math.min(2, trimmed.length())).toUpperCase();
    }
}
