package com.footballquiz.app;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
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
import com.footballquiz.app.util.Anim;
import com.footballquiz.app.util.Ui;
import com.footballquiz.app.util.Views;

import java.util.List;
import java.util.Locale;

/**
 * Mode Joueur Mystère : retrouver 10 joueurs à partir d'indices.
 * 3 vies, 45 secondes par joueur, indices progressifs (gratuit puis payants), bonus de série.
 */
public class MysteryPlayerActivity extends BaseActivity {

    private static final int ROUND_PLAYERS = 10;
    private static final int ROUND_SECONDS = 45;
    private static final int MAX_LIVES = 3;
    private static final int[] HINT_COSTS = {0, 10, 20};

    private static final long DELAY_AFTER_CORRECT = 1200;
    private static final long DELAY_AFTER_MISS = 1900;

    private enum Phase { PLAYING, REVEAL, ENDED }

    private List<Player> players;
    private int index;
    private int lives = MAX_LIVES;
    private int score;
    private int correct;
    private int streak;
    private int bestStreak;
    private int hintsUsed;
    private long millisLeft;
    private int lastSecond = -1;
    private boolean lastUrgent;
    private Phase phase = Phase.PLAYING;

    private CountDownTimer timer;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private TextView tvProgress, tvScore, tvTimer, tvInitials, tvPlayerLabel, tvRarity, tvStreak;
    private TextView tvHintCount, tvFeedback;
    private View streakChip, playerFrame;
    private ProgressBar progressTime;
    private LinearLayout clueContainer;
    private EditText etAnswer;
    private Button btnHint, btnSkip, btnSubmit;
    private ImageView[] lifeViews;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mystery);

        ((TextView) findViewById(R.id.tvModeLabel)).setText(R.string.mode_mystery);
        tvProgress = findViewById(R.id.tvProgress);
        tvScore = findViewById(R.id.tvScore);
        tvTimer = findViewById(R.id.tvTimer);
        tvInitials = findViewById(R.id.tvPlayerInitials);
        tvPlayerLabel = findViewById(R.id.tvPlayerLabel);
        tvRarity = findViewById(R.id.tvRarity);
        tvStreak = findViewById(R.id.tvStreak);
        tvHintCount = findViewById(R.id.tvHintCount);
        tvFeedback = findViewById(R.id.tvFeedback);
        streakChip = findViewById(R.id.streakChip);
        playerFrame = findViewById(R.id.playerFrame);
        progressTime = findViewById(R.id.progressTime);
        clueContainer = findViewById(R.id.clueContainer);
        etAnswer = findViewById(R.id.etAnswer);
        btnHint = findViewById(R.id.btnHint);
        btnSkip = findViewById(R.id.btnSkip);
        btnSubmit = findViewById(R.id.btnSubmit);
        lifeViews = new ImageView[]{
                findViewById(R.id.ivLife1), findViewById(R.id.ivLife2), findViewById(R.id.ivLife3)};

        progressTime.setMax(ROUND_SECONDS * 10);

        players = new QuestionFactory(this).shuffledPlayers(ROUND_PLAYERS);
        if (players.isEmpty()) {
            toast(R.string.error_no_players);
            finish();
            return;
        }

        findViewById(R.id.btnClose).setOnClickListener(v -> askQuit());
        btnSubmit.setOnClickListener(v -> checkAnswer());
        btnHint.setOnClickListener(v -> revealHint());
        btnSkip.setOnClickListener(v -> skip());
        etAnswer.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                checkAnswer();
                return true;
            }
            return false;
        });

        updateLives(false);
        showPlayer();
    }

    // ------------------------------------------------------------ Affichage

    private void showPlayer() {
        phase = Phase.PLAYING;
        hintsUsed = 0;
        Player p = current();

        tvProgress.setText(getString(R.string.progress_player, index + 1, players.size()));
        tvScore.setText(getString(R.string.score_points, Ui.number(score)));
        tvInitials.setText(R.string.question_mark);
        tvInitials.setTextColor(Ui.color(this, R.color.accent));
        tvPlayerLabel.setText(R.string.mystery_hidden);
        com.footballquiz.app.model.CardTier tier = com.footballquiz.app.data.CardRepository.tier(p);
        tvRarity.setText(tier.labelRes);
        tvRarity.setTextColor(Ui.color(this, tier.colorRes));

        clueContainer.removeAllViews();
        Views.addClue(clueContainer, new Clue(R.drawable.ic_flag, getString(R.string.clue_nationality), p.nationality));
        Views.addClue(clueContainer, new Clue(R.drawable.ic_person, getString(R.string.clue_position), p.position));
        Views.addClue(clueContainer, new Clue(R.drawable.ic_shield, getString(R.string.clue_club), p.club));

        etAnswer.setText("");
        etAnswer.setError(null);
        etAnswer.setEnabled(true);
        btnSubmit.setEnabled(true);
        btnSkip.setEnabled(true);
        tvFeedback.setVisibility(View.INVISIBLE);
        updateHintButton();
        updateStreak();

        Anim.enter(playerFrame, 0);
        Anim.enter(clueContainer, 80);

        millisLeft = ROUND_SECONDS * 1000L;
        lastSecond = -1;
        lastUrgent = true; // force la remise à zéro de la couleur de la barre
        startTimer();
    }

    private Player current() {
        return players.get(Math.min(index, players.size() - 1));
    }

    private void updateHintButton() {
        tvHintCount.setText(getString(R.string.hints_used, hintsUsed, HINT_COSTS.length));
        if (hintsUsed >= HINT_COSTS.length) {
            btnHint.setEnabled(false);
            btnHint.setText(R.string.hint_none_left);
            return;
        }
        btnHint.setEnabled(phase == Phase.PLAYING);
        int cost = HINT_COSTS[hintsUsed];
        btnHint.setText(cost == 0 ? getString(R.string.hint_free)
                : getString(R.string.hint_paid, cost));
    }

    private void updateLives(boolean animateLoss) {
        for (int i = 0; i < lifeViews.length; i++) {
            boolean alive = i < lives;
            Ui.tint(lifeViews[i], alive ? R.color.danger : R.color.surface3);
            if (animateLoss && i == lives) Anim.pulse(lifeViews[i]);
        }
    }

    private void updateStreak() {
        if (streak >= 2) {
            streakChip.setVisibility(View.VISIBLE);
            tvStreak.setText(getString(R.string.streak_value, streak));
        } else {
            streakChip.setVisibility(View.GONE);
        }
    }

    // ---------------------------------------------------------------- Chrono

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
                onTimeout();
            }
        }.start();
    }

    private void renderTime() {
        int seconds = (int) Math.ceil(millisLeft / 1000.0);
        tvTimer.setText(Ui.time(seconds));
        progressTime.setProgress((int) (millisLeft / 100));
        boolean urgent = seconds <= 10;
        tvTimer.setTextColor(Ui.color(this, urgent ? R.color.danger : R.color.text_primary));
        if (urgent != lastUrgent) {
            lastUrgent = urgent;
            progressTime.setProgressDrawable(getDrawable(urgent ? R.drawable.progress_bar_danger : R.drawable.progress_bar));
            progressTime.setProgress((int) (millisLeft / 100));
        }
        if (seconds != lastSecond) {
            lastSecond = seconds;
            if (seconds <= 5 && seconds > 0) {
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

    // ----------------------------------------------------------------- Actions

    private void revealHint() {
        if (phase != Phase.PLAYING || hintsUsed >= HINT_COSTS.length) return;
        int cost = HINT_COSTS[hintsUsed];
        if (cost > 0 && !progress.spendCoins(cost)) {
            Views.feedback(tvFeedback, getString(R.string.hint_no_coins, cost, progress.getCoins()), Views.INFO);
            fx.wrong();
            return;
        }
        Player p = current();
        switch (hintsUsed) {
            case 0:
                Views.addClue(clueContainer, new Clue(R.drawable.ic_search,
                        getString(R.string.clue_former_clubs), p.formerClubsText()));
                break;
            case 1:
                Views.addClue(clueContainer, new Clue(R.drawable.ic_calendar,
                        getString(R.string.clue_birth), String.valueOf(p.birthYear)));
                Views.addClue(clueContainer, new Clue(R.drawable.ic_lightbulb,
                        getString(R.string.clue_hint), p.hint));
                break;
            default:
                tvInitials.setText(p.initials);
                Anim.pop(tvInitials);
                tvPlayerLabel.setText(getString(R.string.mystery_letters, p.name.replaceAll("\\s+", "").length()));
                break;
        }
        hintsUsed++;
        fx.tap();
        updateHintButton();
    }

    private void checkAnswer() {
        if (phase != Phase.PLAYING) return;
        String input = etAnswer.getText().toString();
        if (AnswerMatcher.normalize(input).isEmpty()) {
            etAnswer.setError(getString(R.string.error_empty_answer));
            Anim.shake(etAnswer);
            return;
        }
        Player p = current();
        if (AnswerMatcher.matches(input, p)) {
            onCorrect(p);
        } else {
            onWrong(AnswerMatcher.isClose(input, p));
        }
    }

    private void onCorrect(Player p) {
        cancelTimer();
        phase = Phase.REVEAL;
        correct++;
        streak++;
        bestStreak = Math.max(bestStreak, streak);

        int secondsLeft = (int) (millisLeft / 1000);
        int base = 100 + secondsLeft * 2 - hintsUsed * 20;
        float multiplier = 1f + 0.1f * Math.min(streak - 1, 5);
        int gained = Math.max(20, Math.round(base * multiplier));
        score += gained;

        boolean newCard = progress.addToCollection(p.id);
        fx.correct();
        reveal(p, R.color.accent);
        String msg = getString(R.string.feedback_correct_points, gained);
        if (newCard) msg += "\n" + getString(R.string.feedback_new_card);
        Views.feedback(tvFeedback, msg, Views.SUCCESS);
        tvScore.setText(getString(R.string.score_points, Ui.number(score)));
        Anim.pulse(tvScore);
        updateStreak();
        lockInputs();
        handler.postDelayed(this::next, DELAY_AFTER_CORRECT);
    }

    private void onWrong(boolean close) {
        streak = 0;
        updateStreak();
        loseLife();
        Anim.shake(etAnswer);
        fx.wrong();
        if (lives <= 0) {
            missed(getString(R.string.reason_no_lives));
            return;
        }
        int msg = close ? R.string.feedback_close : R.string.feedback_wrong;
        Views.feedback(tvFeedback, getString(msg, lives), Views.ERROR);
        etAnswer.selectAll();
    }

    private void skip() {
        if (phase != Phase.PLAYING) return;
        if (lives <= 1) {
            pauseForDialog();
            confirm(R.string.skip_last_life_title, R.string.skip_last_life_message, R.string.action_skip,
                    this::doSkip, this::resumeAfterDialog);
        } else {
            doSkip();
        }
    }

    private void doSkip() {
        if (phase != Phase.PLAYING) return;
        streak = 0;
        loseLife();
        fx.wrong();
        missed(null);
    }

    private void onTimeout() {
        if (phase != Phase.PLAYING) return;
        streak = 0;
        loseLife();
        fx.wrong();
        missed(getString(R.string.reason_timeout));
    }

    private void loseLife() {
        lives = Math.max(0, lives - 1);
        updateLives(true);
    }

    /** Joueur non trouvé (erreur fatale, passe ou temps écoulé). */
    private void missed(String reason) {
        cancelTimer();
        phase = Phase.REVEAL;
        Player p = current();
        reveal(p, R.color.danger);
        updateStreak();
        String text = getString(R.string.feedback_answer_was, p.name);
        if (reason != null) text = reason + "\n" + text;
        Views.feedback(tvFeedback, text, Views.ERROR);
        lockInputs();
        handler.postDelayed(() -> {
            if (lives <= 0) {
                endGame(false, getString(R.string.reason_no_lives));
            } else {
                next();
            }
        }, DELAY_AFTER_MISS);
    }

    private void reveal(Player p, int colorRes) {
        tvInitials.setText(p.initials);
        tvInitials.setTextColor(Ui.color(this, colorRes));
        tvPlayerLabel.setText(p.name.toUpperCase(Locale.FRANCE));
        Anim.pop(tvInitials);
    }

    private void lockInputs() {
        etAnswer.setEnabled(false);
        btnSubmit.setEnabled(false);
        btnHint.setEnabled(false);
        btnSkip.setEnabled(false);
        hideKeyboard();
    }

    private void next() {
        if (phase == Phase.ENDED || isFinishing()) return;
        index++;
        if (index >= players.size()) {
            endGame(true, getString(R.string.reason_completed));
        } else {
            showPlayer();
        }
    }

    // ------------------------------------------------------------ Fin de partie

    private void endGame(boolean won, String reason) {
        if (phase == Phase.ENDED) return;
        phase = Phase.ENDED;
        cancelTimer();
        handler.removeCallbacksAndMessages(null);

        int attempted = Math.min(index + 1, players.size());
        GameResult result = new GameResult(GameMode.MYSTERY, correct, attempted, score, bestStreak, won);
        ProgressManager.Reward reward = progress.recordGame(result);
        if (won) fx.success();

        String reveal = won ? null : current().name;
        replaceWith(ResultActivity.intent(this, result, reward, reason, reveal, null));
    }

    private void askQuit() {
        if (phase == Phase.ENDED) {
            finish();
            return;
        }
        pauseForDialog();
        confirm(R.string.quit_title, R.string.quit_message, R.string.action_quit,
                this::finish, this::resumeAfterDialog);
    }

    private void pauseForDialog() {
        cancelTimer();
    }

    private void resumeAfterDialog() {
        if (!isFinishing() && phase == Phase.PLAYING && millisLeft > 0 && timer == null) {
            startTimer();
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        askQuit();
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(etAnswer.getWindowToken(), 0);
    }

    // ------------------------------------------------------------- Cycle de vie

    @Override
    protected void onPause() {
        super.onPause();
        cancelTimer(); // le chrono est mis en pause quand l'app passe en arrière-plan
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (phase == Phase.PLAYING && players != null && !players.isEmpty() && millisLeft > 0 && timer == null) {
            startTimer();
        }
    }

    @Override
    protected void onDestroy() {
        cancelTimer();
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
