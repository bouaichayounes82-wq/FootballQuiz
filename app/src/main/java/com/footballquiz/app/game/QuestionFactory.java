package com.footballquiz.app.game;

import android.content.Context;

import com.footballquiz.app.R;
import com.footballquiz.app.data.PlayerRepository;
import com.footballquiz.app.model.Clue;
import com.footballquiz.app.model.Player;
import com.footballquiz.app.model.Question;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Génère des questions à choix multiples (4 propositions) à partir de la base locale. */
public final class QuestionFactory {

    private static final int OPTIONS = 4;

    private final Context context;
    private final Random random = new Random();
    private final List<Player> players;
    private final List<String> clubs;
    private final List<String> nationalities;

    public QuestionFactory(Context context) {
        this.context = context.getApplicationContext();
        this.players = PlayerRepository.getPlayers();
        this.clubs = PlayerRepository.getAllClubs();
        this.nationalities = PlayerRepository.getAllNationalities();
    }

    /** Liste mélangée de joueurs pour une partie. */
    public List<Player> shuffledPlayers(int count) {
        List<Player> copy = new ArrayList<>(players);
        Collections.shuffle(copy, random);
        return new ArrayList<>(copy.subList(0, Math.min(count, copy.size())));
    }

    public Question whoAmI(Player p) {
        List<Clue> clues = new ArrayList<>();
        clues.add(new Clue(R.drawable.ic_flag, s(R.string.clue_nationality), p.nationality));
        clues.add(new Clue(R.drawable.ic_person, s(R.string.clue_position), p.position));
        clues.add(new Clue(R.drawable.ic_calendar, s(R.string.clue_birth), String.valueOf(p.birthYear)));
        clues.add(new Clue(R.drawable.ic_shield, s(R.string.clue_club), p.club));
        clues.add(new Clue(R.drawable.ic_lightbulb, s(R.string.clue_hint), p.hint));

        // Distracteurs : en priorité des joueurs au même poste, pour corser la question.
        List<String> samePosition = new ArrayList<>();
        List<String> others = new ArrayList<>();
        for (Player other : players) {
            if (other.id.equals(p.id)) continue;
            if (other.position.equals(p.position)) samePosition.add(other.name);
            else others.add(other.name);
        }
        Collections.shuffle(samePosition, random);
        Collections.shuffle(others, random);
        List<String> pool = new ArrayList<>(samePosition);
        pool.addAll(others);

        return build(Question.Type.WHO_AM_I, p, s(R.string.q_who_am_i), clues, p.name, pool);
    }

    public Question club(Player p) {
        List<String> career = p.allClubs();
        if (career.isEmpty()) {
            return whoAmI(p);
        }
        List<String> pool = new ArrayList<>();
        for (String club : clubs) {
            if (!career.contains(club)) pool.add(club);
        }
        Collections.shuffle(pool, random);

        List<Clue> clues = new ArrayList<>();
        clues.add(new Clue(R.drawable.ic_flag, s(R.string.clue_nationality), p.nationality));
        clues.add(new Clue(R.drawable.ic_person, s(R.string.clue_position), p.position));

        boolean askCurrent = !p.isRetired() && (p.formerClubs.isEmpty() || random.nextBoolean());
        if (askCurrent) {
            if (!p.formerClubs.isEmpty()) {
                clues.add(new Clue(R.drawable.ic_search, s(R.string.clue_former_clubs), p.formerClubsText()));
            }
            String prompt = context.getString(R.string.q_club_current, p.name);
            return build(Question.Type.CLUB_CURRENT, p, prompt, clues, p.club, pool);
        }
        List<String> former = new ArrayList<>(p.formerClubs);
        String answer = former.get(random.nextInt(former.size()));
        clues.add(new Clue(R.drawable.ic_calendar, s(R.string.clue_birth), String.valueOf(p.birthYear)));
        String prompt = context.getString(R.string.q_club_career, p.name);
        return build(Question.Type.CLUB_CAREER, p, prompt, clues, answer, pool);
    }

    public Question nationality(Player p) {
        List<String> pool = new ArrayList<>();
        for (String n : nationalities) {
            if (!n.equals(p.nationality)) pool.add(n);
        }
        Collections.shuffle(pool, random);
        List<Clue> clues = new ArrayList<>();
        clues.add(new Clue(R.drawable.ic_person, s(R.string.clue_position), p.position));
        clues.add(new Clue(R.drawable.ic_shield, s(R.string.clue_club), p.club));
        String prompt = context.getString(R.string.q_nationality, p.name);
        return build(Question.Type.NATIONALITY, p, prompt, clues, p.nationality, pool);
    }

    /** Question au hasard parmi tous les types (mode Contre-la-montre). */
    public Question mixed(Player p) {
        int roll = random.nextInt(10);
        if (roll < 4) return whoAmI(p);
        if (roll < 8) return club(p);
        return nationality(p);
    }

    private Question build(Question.Type type, Player p, String prompt, List<Clue> clues,
                           String answer, List<String> pool) {
        List<String> options = new ArrayList<>();
        options.add(answer);
        for (String candidate : pool) {
            if (options.size() >= OPTIONS) break;
            if (!options.contains(candidate)) options.add(candidate);
        }
        Collections.shuffle(options, random);
        return new Question(type, p, prompt, clues, options, options.indexOf(answer));
    }

    private String s(int res) {
        return context.getString(res);
    }
}
