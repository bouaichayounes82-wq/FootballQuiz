package com.footballquiz.app;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.footballquiz.app.data.ProgressManager;
import com.footballquiz.app.game.AnswerMatcher;
import com.footballquiz.app.game.QuestionFactory;
import com.footballquiz.app.model.Clue;
import com.footballquiz.app.model.GameMode;
import com.footballquiz.app.model.GameResult;
import com.footballquiz.app.model.Player;
import com.footballquiz.app.model.Question;
import com.footballquiz.app.util.Anim;
import com.footballquiz.app.util.Ui;
import com.footballquiz.app.util.Views;

import java.util.ArrayList;
import java.util.List;

/**
 * Écran de jeu commun aux modes Enquête Carrière (saisie + indices progressifs),
 * Qui suis-je ?, Club Mystère, Contre-la-montre et Duel (QCM).
 */
public class QuizActivity extends BaseActivity {

    private static final int ROUND_QUESTIONS = 10;
    private static final int QUESTION_SECONDS = 15;
    private static final int SPRINT_SECONDS = 60;
    private static final int SPRINT_PENALTY_MS = 3000;
    private static final int WIN_THRESHOLD = 7;
    private static final int SPRINT_WIN_THRESHOLD = 10;
    private static final int CAREER_STAGES = 3;
    private static final String[] LETTERS = {"A", "B", "C", "D"};

    private enum Phase { WAITING, PLAYING, REVEAL, ENDED }

    private GameMode mode;
    private QuestionFactory factory;
    private final List<Player> deck = new ArrayList<>();
    private int deckIndex;

    private Phase phase = Phase.WAITING;
    private int questionNumber;      // nombre de questions affichées
    private int answeredCount;
    private int correct;
    private int score;
    private int streak;
    private int bestStreak;

    private Question question;       // QCM
    private Player careerPlayer;     // Enquête Carrière
    private int careerStage;

    // Duel
    private final int[] duelScores = new int[2];
    private final int[] duelCorrect = new int[2];
    private final String[] duelNames = new String[2];
    private int turn;

    // Chrono
    private CountDownTimer timer;
    private long millisLeft;
    private long millisMax;
    private boolean lastUrgent;
    private int lastSecond = -1;
    private final Handler handler = new Handler(Looper.getMainLooper());

    // Vues
    private TextView tvProgress, tvScore, tvTimer, tvPrompt, tvStreak, tvFeedback;
    private View timerRow, streakChip, duelBoard, answerArea, turnOverlay, questionCard;
    private ProgressBar progressTime;
    private LinearLayout clueContainer, optionsContainer;
    private EditText etAnswer;
    private Button btnNextClue, btnNext, btnSubmit, btnGiveUp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mode = GameMode.fromId(getIntent().getStringExtra(GameModeActivity.EXTRA_MODE));
        if (mode == null || mode == GameMode.MYSTERY) {
            toast(R.string.error_invalid_mode);
            finish();
            return;
        }
        setContentView(R.layout.activity_quiz);
        bindViews();

        factory = new QuestionFactory(this);
        refillDeck();
        if (deck.isEmpty()) {
            toast(R.string.error_no_players);
            finish();
            return;
        }

        TextView modeLabel = findViewById(R.id.tvModeLabel);
        modeLabel.setText(mode.titleRes);
        modeLabel.setTextColor(Ui.color(this, mode.colorRes));

        boolean career = mode == GameMode.CAREER;
        timerRow.setVisibility(career ? View.GONE : View.VISIBLE);
        answerArea.setVisibility(career ? View.VISIBLE : View.GONE);
        optionsContainer.setVisibility(career ? View.GONE : View.VISIBLE);
        btnNextClue.setVisibility(career ? View.VISIBLE : View.GONE);

        if (mode == GameMode.DUEL) {
            duelNames[0] = progress.getUsername();
            duelNames[1] = getString(R.string.duel_guest);
            duelBoard.setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.tvP1Name)).setText(duelNames[0]);
            ((TextView) findViewById(R.id.tvP2Name)).setText(duelNames[1]);
            tvScore.setVisibility(View.GONE);
        }

        updateScore();

        if (mode == GameMode.SPRINT) {
            millisMax = SPRINT_SECONDS * 1000L;
            millisLeft = millisMax;
            progressTime.setMax((int) (millisMax / 100));
            showQuestion();
            startTimer();
        } else if (mode == GameMode.DUEL) {
            showTurnOverlay();
        } else {
            showQuestion();
        }
    }

    private void bindViews() {
        tvProgress = findViewById(R.id.tvProgress);
        tvScore = findViewById(R.id.tvScore);
        tvTimer = findViewById(R.id.tvTimer);
        tvPrompt = findViewById(R.id.tvPrompt);
        tvStreak = findViewById(R.id.tvStreak);
        tvFeedback = findViewById(R.id.tvFeedback);
        timerRow = findViewById(R.id.timerRow);
        streakChip = findViewById(R.id.streakChip);
        duelBoard = findViewById(R.id.duelBoard);
        answerArea = findViewById(R.id.answerArea);
        turnOverlay = findViewById(R.id.turnOverlay);
        questionCard = findViewById(R.id.questionCard);
        progressTime = findViewById(R.id.progressTime);
        clueContainer = findViewById(R.id.clueContainer);
        optionsContainer = findViewById(R.id.optionsContainer);
        etAnswer = findViewById(R.id.etAnswer);
        btnNextClue = findViewById(R.id.btnNextClue);
        btnNext = findViewById(R.id.btnNext);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnGiveUp = findViewById(R.id.btnGiveUp);

        findViewById(R.id.btnClose).setOnClickListener(v -> askQuit());
        findViewById(R.id.btnReady).setOnClickListener(v -> onPlayerReady());
        btnNext.setOnClickListener(v -> next());
        btnNextClue.setOnClickListener(v -> revealCareerStage(true));
        btnSubmit.setOnClickListener(v -> checkCareerAnswer());
        btnGiveUp.setOnClickListener(v -> careerFailed(getString(R.string.reason_gave_up)));
        etAnswer.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                checkCareerAnswer();
                return true;
            }
            return false;
        });
    }

    private void refillDeck() {
        deck.clear();
        deck.addAll(factory.shuffledPlayers(Integer.MAX_VALUE));
        deckIndex = 0;
    }

    private Player nextPlayer() {
        if (deckIndex >= deck.size()) refillDeck();
        return deck.get(deckIndex++);
    }

    private int totalQuestions() {
        return Math.min(ROUND_QUESTIONS, Math.max(1, deck.size()));
    }

    // -------------------------------------------------------------- Questions

    private void showQuestion() {
        phase = Phase.PLAYING;
        questionNumber++;
        tvFeedback.setVisibility(View.GONE);
        btnNext.setVisibility(View.GONE);
        clueContainer.removeAllViews();
        updateStreak();

        if (mode == GameMode.SPRINT) {
            tvProgress.setText(getString(R.string.progress_sprint, questionNumber));
        } else if (mode == GameMode.DUEL) {
            tvProgress.setText(getString(R.string.progress_duel, questionNumber, totalQuestions(), duelNames[turn]));
            highlightDuelTurn();
        } else {
            tvProgress.setText(getString(R.string.progress_question, questionNumber, totalQuestions()));
        }

        if (mode == GameMode.CAREER) {
            showCareerQuestion();
        } else {
            showChoiceQuestion();
        }
        Anim.enter(questionCard, 0);

        if (mode == GameMode.WHO || mode == GameMode.CLUB || mode == GameMode.DUEL) {
            millisMax = QUESTION_SECONDS * 1000L;
            millisLeft = millisMax;
            progressTime.setMax((int) (millisMax / 100));
            lastUrgent = true;
            startTimer();
        }
    }

    private void showChoiceQuestion() {
        Player p = nextPlayer();
        switch (mode) {
            case CLUB:
                question = factory.club(p);
                break;
            case SPRINT:
                question = factory.mixed(p);
                break;
            case DUEL:
                question = (questionNumber % 3 == 0) ? factory.club(p) : factory.whoAmI(p);
                break;
            default:
                question = factory.whoAmI(p);
                break;
        }
        tvPrompt.setText(question.prompt);
        for (Clue clue : question.clues) {
            Views.addClue(clueContainer, clue);
        }

        optionsContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < question.options.size(); i++) {
            View option = inflater.inflate(R.layout.item_option, optionsContainer, false);
            ((TextView) option.findViewById(R.id.tvLetter)).setText(LETTERS[i]);
            ((TextView) option.findViewById(R.id.tvOption)).setText(question.options.get(i));
            final int choice = i;
            option.setOnClickListener(v -> onOptionSelected(choice));
            optionsContainer.addView(option);
            Anim.enter(option, 40L * (i + 1));
        }
    }

    private void onOptionSelected(int choice) {
        if (phase != Phase.PLAYING) return;
        phase = Phase.REVEAL;
        if (mode != GameMode.SPRINT) cancelTimer();
        answeredCount++;

        boolean isCorrect = choice == question.correctIndex;
        for (int i = 0; i < optionsContainer.getChildCount(); i++) {
            View option = optionsContainer.getChildAt(i);
            option.setClickable(false);
            ImageView state = option.findViewById(R.id.ivOptionState);
            TextView letter = option.findViewById(R.id.tvLetter);
            if (i == question.correctIndex) {
                option.setBackgroundResource(R.drawable.bg_option_correct);
                state.setImageResource(R.drawable.ic_check);
                Ui.tint(state, R.color.accent);
                state.setVisibility(View.VISIBLE);
                letter.setTextColor(Ui.color(this, R.color.accent));
                if (isCorrect) Anim.pop(option);
            } else if (i == choice) {
                option.setBackgroundResource(R.drawable.bg_option_wrong);
                state.setImageResource(R.drawable.ic_close);
                Ui.tint(state, R.color.danger);
                state.setVisibility(View.VISIBLE);
                letter.setTextColor(Ui.color(this, R.color.danger));
                Anim.shake(option);
            } else {
                option.setBackgroundResource(R.drawable.bg_option_dim);
                option.setAlpha(0.6f);
            }
        }

        int secondsLeft = (int) (millisLeft / 1000);
        if (isCorrect) {
            streak++;
            bestStreak = Math.max(bestStreak, streak);
            int gained;
            if (mode == GameMode.SPRINT) {
                gained = 100 + 10 * Math.min(streak - 1, 10);
            } else {
                gained = Math.round((100 + secondsLeft * 5) * (1f + 0.1f * Math.min(streak - 1, 5)));
            }
            if (mode == GameMode.DUEL) {
                duelScores[turn] += 100 + secondsLeft * 5;
                duelCorrect[turn]++;
            } else {
                score += gained;
                correct++;
                if (question.unlocksPlayer() && progress.addToCollection(question.player.id)) {
                    Views.feedback(tvFeedback, getString(R.string.feedback_correct_points, gained)
                            + " · " + getString(R.string.feedback_new_card), Views.SUCCESS);
                } else if (mode != GameMode.SPRINT) {
                    Views.feedback(tvFeedback, getString(R.string.feedback_correct_points, gained), Views.SUCCESS);
                }
            }
            if (mode == GameMode.DUEL) {
                Views.feedback(tvFeedback, getString(R.string.feedback_duel_point, duelNames[turn]), Views.SUCCESS);
            }
            fx.correct();
        } else {
            streak = 0;
            fx.wrong();
            if (mode == GameMode.SPRINT) {
                applySprintPenalty();
            } else {
                String text = choice < 0 ? getString(R.string.reason_timeout) : getString(R.string.feedback_wrong_short);
                text += "\n" + getString(R.string.feedback_answer_was, question.correctAnswer());
                Views.feedback(tvFeedback, text, Views.ERROR);
            }
        }
        updateScore();
        updateStreak();
        handler.postDelayed(this::next, mode == GameMode.SPRINT ? 650 : 1500);
    }

    private void applySprintPenalty() {
        cancelTimer();
        millisLeft = Math.max(0, millisLeft - SPRINT_PENALTY_MS);
        Views.feedback(tvFeedback, getString(R.string.sprint_penalty, SPRINT_PENALTY_MS / 1000), Views.ERROR);
        Anim.shake(tvTimer);
        if (millisLeft <= 0) {
            renderTime();
            handler.postDelayed(this::endGame, 650);
        } else {
            startTimer();
        }
    }

    // --------------------------------------------------------- Enquête Carrière

    private void showCareerQuestion() {
        careerPlayer = nextPlayer();
        careerStage = 0;
        tvPrompt.setText(R.string.q_career);
        etAnswer.setText("");
        etAnswer.setError(null);
        etAnswer.setEnabled(true);
        btnSubmit.setEnabled(true);
        btnGiveUp.setEnabled(true);
        revealCareerStage(false);
    }

    /** Révèle l'étape d'indices courante (ou la suivante si {@code advance}). */
    private void revealCareerStage(boolean advance) {
        if (phase != Phase.PLAYING) return;
        Player p = careerPlayer;
        if (advance) {
            if (careerStage >= CAREER_STAGES - 1) return;
            careerStage++;
            fx.tap();
        }
        switch (careerStage) {
            case 0:
                if (p.formerClubs.isEmpty()) {
                    Views.addClue(clueContainer, new Clue(R.drawable.ic_shield, getString(R.string.clue_club), p.club));
                } else {
                    Views.addClue(clueContainer, new Clue(R.drawable.ic_search,
                            getString(R.string.clue_former_clubs), p.formerClubsText()));
                }
                break;
            case 1:
                Views.addClue(clueContainer, new Clue(R.drawable.ic_flag, getString(R.string.clue_nationality), p.nationality));
                Views.addClue(clueContainer, new Clue(R.drawable.ic_person, getString(R.string.clue_position), p.position));
                if (!p.formerClubs.isEmpty()) {
                    Views.addClue(clueContainer, new Clue(R.drawable.ic_shield, getString(R.string.clue_club), p.club));
                }
                break;
            default:
                Views.addClue(clueContainer, new Clue(R.drawable.ic_calendar, getString(R.string.clue_birth), String.valueOf(p.birthYear)));
                Views.addClue(clueContainer, new Clue(R.drawable.ic_lightbulb, getString(R.string.clue_hint), p.hint));
                break;
        }
        updateCareerButton();
    }

    private int careerPoints() {
        return (CAREER_STAGES - careerStage) * 100;
    }

    private void updateCareerButton() {
        if (careerStage >= CAREER_STAGES - 1) {
            btnNextClue.setEnabled(false);
            btnNextClue.setText(R.string.career_all_clues);
        } else {
            btnNextClue.setEnabled(phase == Phase.PLAYING);
            btnNextClue.setText(getString(R.string.career_next_clue, careerPoints() - 100));
        }
    }

    private void checkCareerAnswer() {
        if (phase != Phase.PLAYING || mode != GameMode.CAREER) return;
        String input = etAnswer.getText().toString();
        if (AnswerMatcher.normalize(input).isEmpty()) {
            etAnswer.setError(getString(R.string.error_empty_answer));
            Anim.shake(etAnswer);
            return;
        }
        if (AnswerMatcher.matches(input, careerPlayer)) {
            phase = Phase.REVEAL;
            answeredCount++;
            correct++;
            streak++;
            bestStreak = Math.max(bestStreak, streak);
            int gained = Math.round(careerPoints() * (1f + 0.1f * Math.min(streak - 1, 5)));
            score += gained;
            boolean newCard = progress.addToCollection(careerPlayer.id);
            fx.correct();
            String text = getString(R.string.feedback_found, careerPlayer.name, gained);
            if (newCard) text += "\n" + getString(R.string.feedback_new_card);
            Views.feedback(tvFeedback, text, Views.SUCCESS);
            finishCareerQuestion();
        } else if (careerStage < CAREER_STAGES - 1) {
            fx.wrong();
            Anim.shake(etAnswer);
            streak = 0;
            updateStreak();
            revealCareerStage(true);
            Views.feedback(tvFeedback, getString(R.string.career_wrong_new_clue), Views.ERROR);
            etAnswer.selectAll();
        } else {
            careerFailed(getString(R.string.feedback_wrong_short));
        }
    }

    private void careerFailed(String reason) {
        if (phase != Phase.PLAYING) return;
        phase = Phase.REVEAL;
        answeredCount++;
        streak = 0;
        fx.wrong();
        Views.feedback(tvFeedback, reason + "\n" + getString(R.string.feedback_answer_was, careerPlayer.name), Views.ERROR);
        finishCareerQuestion();
    }

    private void finishCareerQuestion() {
        etAnswer.setEnabled(false);
        btnSubmit.setEnabled(false);
        btnGiveUp.setEnabled(false);
        btnNextClue.setEnabled(false);
        hideKeyboard();
        updateScore();
        updateStreak();
        btnNext.setText(questionNumber >= totalQuestions() ? R.string.action_see_results : R.string.action_next_question);
        Anim.fadeIn(btnNext);
    }

    // ------------------------------------------------------------------ Duel

    private void showTurnOverlay() {
        phase = Phase.WAITING;
        turn = questionNumber % 2;
        String name = duelNames[turn];
        ((TextView) findViewById(R.id.tvTurnAvatar)).setText(Ui.initials(name));
        ((TextView) findViewById(R.id.tvTurnTitle)).setText(getString(R.string.duel_turn_title, name));
        ((TextView) findViewById(R.id.tvTurnDesc)).setText(
                getString(R.string.duel_turn_desc, questionNumber + 1, totalQuestions()));
        Anim.fadeIn(turnOverlay);
    }

    private void onPlayerReady() {
        fx.tap();
        turnOverlay.animate().alpha(0f).setDuration(180).withEndAction(() -> {
            turnOverlay.setVisibility(View.GONE);
            turnOverlay.setAlpha(1f);
        }).start();
        showQuestion();
    }

    private void highlightDuelTurn() {
        findViewById(R.id.duelP1).setAlpha(turn == 0 ? 1f : 0.45f);
        findViewById(R.id.duelP2).setAlpha(turn == 1 ? 1f : 0.45f);
    }

    // ----------------------------------------------------------------- Suite

    private void next() {
        if (phase == Phase.ENDED || isFinishing()) return;
        if (mode == GameMode.SPRINT) {
            if (millisLeft <= 0) {
                endGame();
            } else {
                showQuestion();
            }
            return;
        }
        if (questionNumber >= totalQuestions()) {
            endGame();
        } else if (mode == GameMode.DUEL) {
            showTurnOverlay();
        } else {
            showQuestion();
        }
    }

    private void updateScore() {
        if (mode == GameMode.DUEL) {
            ((TextView) findViewById(R.id.tvP1Score)).setText(Ui.number(duelScores[0]));
            ((TextView) findViewById(R.id.tvP2Score)).setText(Ui.number(duelScores[1]));
        } else {
            tvScore.setText(getString(R.string.score_points, Ui.number(score)));
        }
    }

    private void updateStreak() {
        if (streak >= 2 && mode != GameMode.DUEL) {
            streakChip.setVisibility(View.VISIBLE);
            tvStreak.setText(getString(R.string.streak_value, streak));
        } else {
            streakChip.setVisibility(View.GONE);
        }
    }

    // ----------------------------------------------------------------- Chrono

    private void startTimer() {
        cancelTimer();
        timer = new CountDownTimer(millisLeft, 100) {
            @Override
            public void onTick(long ms) {
                millisLeft = ms;
                renderTime();
            }

            @Override
            public void onFinish() {
                millisLeft = 0;
                renderTime();
                timer = null;
                onTimerFinished();
            }
        }.start();
    }

    private void onTimerFinished() {
        if (mode == GameMode.SPRINT) {
            if (phase != Phase.ENDED) {
                phase = Phase.REVEAL;
                handler.removeCallbacksAndMessages(null);
                handler.postDelayed(this::endGame, 300);
            }
        } else if (phase == Phase.PLAYING) {
            onOptionSelected(-1);
        }
    }

    private void renderTime() {
        int seconds = (int) Math.ceil(millisLeft / 1000.0);
        tvTimer.setText(Ui.time(seconds));
        boolean urgent = millisLeft <= (mode == GameMode.SPRINT ? 10_000 : 5_000);
        if (urgent != lastUrgent) {
            lastUrgent = urgent;
            progressTime.setProgressDrawable(getDrawable(urgent ? R.drawable.progress_bar_danger : R.drawable.progress_bar));
        }
        progressTime.setProgress((int) (millisLeft / 100));
        tvTimer.setTextColor(Ui.color(this, urgent ? R.color.danger : R.color.text_primary));
        if (seconds != lastSecond) {
            lastSecond = seconds;
            if (urgent && seconds > 0 && seconds <= 5) {
                fx.tick();
                Anim.pulse(tvTimer);
            }
        }
    }

    private void cancelTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    private boolean timerShouldRun() {
        if (phase == Phase.ENDED || millisLeft <= 0) return false;
        if (mode == GameMode.SPRINT) return phase == Phase.PLAYING || phase == Phase.REVEAL;
        return mode != GameMode.CAREER && phase == Phase.PLAYING;
    }

    // ------------------------------------------------------------ Fin de partie

    private void endGame() {
        if (phase == Phase.ENDED) return;
        phase = Phase.ENDED;
        cancelTimer();
        handler.removeCallbacksAndMessages(null);
        hideKeyboard();

        GameResult result;
        String reason;
        String extra = null;
        if (mode == GameMode.DUEL) {
            int total = duelCorrect[0] + duelCorrect[1];
            result = new GameResult(mode, total, questionNumber, Math.max(duelScores[0], duelScores[1]), 0, false);
            if (duelScores[0] == duelScores[1]) {
                reason = getString(R.string.duel_draw);
            } else {
                reason = getString(R.string.duel_winner, duelNames[duelScores[0] > duelScores[1] ? 0 : 1]);
            }
            extra = getString(R.string.duel_final_score, duelNames[0], Ui.number(duelScores[0]),
                    Ui.number(duelScores[1]), duelNames[1]);
        } else {
            boolean won = mode == GameMode.SPRINT ? correct >= SPRINT_WIN_THRESHOLD : correct >= WIN_THRESHOLD;
            int total = mode == GameMode.SPRINT ? answeredCount : questionNumber;
            result = new GameResult(mode, correct, total, score, bestStreak, won);
            if (mode == GameMode.SPRINT) {
                reason = getString(won ? R.string.reason_sprint_won : R.string.reason_sprint_lost, SPRINT_WIN_THRESHOLD);
            } else {
                reason = getString(won ? R.string.reason_completed : R.string.reason_goal, WIN_THRESHOLD);
            }
        }
        ProgressManager.Reward reward = progress.recordGame(result);
        if (result.won) fx.success();
        replaceWith(ResultActivity.intent(this, result, reward, reason, null, extra));
    }

    private void askQuit() {
        if (phase == Phase.ENDED) {
            finish();
            return;
        }
        cancelTimer();
        confirm(R.string.quit_title, R.string.quit_message, R.string.action_quit, this::finish, () -> {
            if (!isFinishing() && timerShouldRun()) startTimer();
        });
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        askQuit();
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null && etAnswer != null) imm.hideSoftInputFromWindow(etAnswer.getWindowToken(), 0);
    }

    @Override
    protected void onPause() {
        super.onPause();
        cancelTimer();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mode != null && timer == null && timerShouldRun()) startTimer();
    }

    @Override
    protected void onDestroy() {
        cancelTimer();
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
