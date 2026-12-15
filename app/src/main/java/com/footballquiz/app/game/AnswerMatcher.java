package com.footballquiz.app.game;

import com.footballquiz.app.model.Player;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Vérifie une réponse libre en tolérant accents, majuscules, surnoms
 * et petites fautes de frappe (distance de Levenshtein).
 */
public final class AnswerMatcher {

    /** Mots qui ne suffisent pas à eux seuls à identifier un joueur. */
    private static final Set<String> PARTICLES = new HashSet<>(Arrays.asList(
            "de", "da", "do", "dos", "van", "von", "der", "el", "al", "le", "la", "jr", "junior", "fc"));

    private static final int MIN_PREFIX = 4;

    private AnswerMatcher() {
    }

    public static boolean matches(String input, Player player) {
        String answer = normalize(input);
        if (answer.isEmpty() || player == null) {
            return false;
        }
        if (matchesName(answer, player.name)) {
            return true;
        }
        for (String alias : player.aliases) {
            if (matchesName(answer, alias)) {
                return true;
            }
        }
        return false;
    }

    /** Distance de la réponse au nom (utile pour dire « tu chauffes ! »). */
    public static boolean isClose(String input, Player player) {
        String answer = normalize(input);
        if (answer.length() < 3 || player == null) {
            return false;
        }
        for (String part : normalize(player.name).split(" ")) {
            if (part.length() >= 4 && levenshtein(answer, part) <= 3) {
                return true;
            }
        }
        return levenshtein(answer, normalize(player.name)) <= 4;
    }

    static boolean matchesName(String answer, String rawName) {
        String expected = normalize(rawName);
        if (expected.isEmpty()) {
            return false;
        }
        if (answer.equals(expected) || answer.replace(" ", "").equals(expected.replace(" ", ""))) {
            return true;
        }
        if (levenshtein(answer, expected) <= tolerance(expected.length())) {
            return true;
        }

        String[] entered = answer.split(" ");
        String[] real = expected.split(" ");

        if (entered.length == 1) {
            String token = entered[0];
            if (PARTICLES.contains(token)) {
                return false;
            }
            for (String part : real) {
                if (!PARTICLES.contains(part) && tokenMatches(token, part)) {
                    return true;
                }
            }
            return false;
        }

        // Plusieurs mots : chacun doit correspondre à un mot différent du nom.
        boolean[] used = new boolean[real.length];
        int matched = 0;
        int meaningful = 0;
        for (String token : entered) {
            if (PARTICLES.contains(token)) {
                continue;
            }
            meaningful++;
            for (int i = 0; i < real.length; i++) {
                if (!used[i] && tokenMatches(token, real[i])) {
                    used[i] = true;
                    matched++;
                    break;
                }
            }
        }
        return meaningful > 0 && matched == meaningful;
    }

    private static boolean tokenMatches(String token, String part) {
        if (token.equals(part)) {
            return true;
        }
        if (token.length() >= MIN_PREFIX && part.startsWith(token)) {
            return true;
        }
        return part.length() >= 5 && levenshtein(token, part) <= tolerance(part.length());
    }

    private static int tolerance(int length) {
        if (length >= 9) return 2;
        if (length >= 5) return 1;
        return 0;
    }

    public static String normalize(String text) {
        if (text == null) {
            return "";
        }
        String normalized = Normalizer.normalize(text.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replace('-', ' ')
                .replace('\'', ' ');
        return normalized
                .replaceAll("[^a-z0-9 ]", "")
                .replaceAll("\\s+", " ")
                .trim();
    }

    static int levenshtein(String a, String b) {
        int[] prev = new int[b.length() + 1];
        int[] curr = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) {
            prev[j] = j;
        }
        for (int i = 1; i <= a.length(); i++) {
            curr[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                curr[j] = Math.min(Math.min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
            }
            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }
        return prev[b.length()];
    }
}
