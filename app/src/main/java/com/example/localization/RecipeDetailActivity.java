package com.example.localization;

import android.app.AlertDialog;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.VideoView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RecipeDetailActivity extends BaseActivity {

    private MediaPlayer voicePlayer;
    private VideoView videoView;
    private Button btnSpeak;
    private LinearLayout timersContainer;
    private List<TimerPanel> timerPanels = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        int titleResId = getIntent().getIntExtra("titleResId", 0);
        int ingredientsResId = getIntent().getIntExtra("ingredientsResId", 0);
        int[] stepsResIds = getIntent().getIntArrayExtra("stepsResIds");

        TextView tvTitle = findViewById(R.id.tvTitle);
        TextView tvIngredients = findViewById(R.id.tvIngredients);
        LinearLayout stepsContainer = findViewById(R.id.stepsContainer);
        timersContainer = findViewById(R.id.timersContainer);

        tvTitle.setText(titleResId);
        tvIngredients.setText(ingredientsResId);

        stepsContainer.removeAllViews();
        if (stepsResIds != null) {
            for (int stepResId : stepsResIds) {
                TextView stepView = new TextView(this);
                stepView.setText(stepResId);
                stepView.setTextSize(18);
                stepView.setPadding(0, 8, 0, 8);
                stepsContainer.addView(stepView);
            }
        }

        videoView = findViewById(R.id.videoView);
        btnSpeak = findViewById(R.id.btnSpeakRecipe);

        if (titleResId == R.string.recipe_1_title) {
            setupVideo();
            setupVoiceButton();
        } else {
            videoView.setVisibility(View.GONE);
            btnSpeak.setVisibility(View.GONE);
        }

        createTimersForRecipe(titleResId);

        if (savedInstanceState != null) {
            restoreTimerStates(savedInstanceState);
        }
    }

    private void createTimersForRecipe(int titleResId) {
        if (titleResId == R.string.recipe_1_title) { // Омлет
            addTimer(getString(R.string.timer_cook), 5 * 60 * 1000, R.raw.timer1_done, false);
            addTimer(getString(R.string.timer_rest), 2 * 60 * 1000, R.raw.timer2_done, true);
        } else if (titleResId == R.string.recipe_2_title) { // Куриный суп
            addTimer(getString(R.string.timer_boil), 10 * 60 * 1000, R.raw.timer3_done, false);
        }
    }

    private void addTimer(String title, long initialMillis, int soundResId, boolean adjustable) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View panelView = inflater.inflate(R.layout.timer_panel, timersContainer, false);
        timersContainer.addView(panelView);

        TimerPanel timerPanel = new TimerPanel(panelView, title, initialMillis, soundResId, adjustable);
        timerPanels.add(timerPanel);
    }

    private void restoreTimerStates(Bundle savedInstanceState) {
        int count = savedInstanceState.getInt("timer_count", 0);
        for (int i = 0; i < count && i < timerPanels.size(); i++) {
            Bundle timerState = savedInstanceState.getBundle("timer_" + i);
            if (timerState != null) {
                timerPanels.get(i).restoreState(timerState);
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("timer_count", timerPanels.size());
        for (int i = 0; i < timerPanels.size(); i++) {
            outState.putBundle("timer_" + i, timerPanels.get(i).saveState());
        }
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (videoView != null && videoView.isPlaying()) {
            videoView.stopPlayback();
        }
        if (voicePlayer != null) {
            voicePlayer.release();
            voicePlayer = null;
        }
        for (TimerPanel panel : timerPanels) {
            panel.pause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        for (TimerPanel panel : timerPanels) {
            panel.cancel();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private class TimerPanel {
        private View view;
        private TextView tvTitle, tvDisplay;
        private Button btnStart, btnPause, btnReset, btnSetTime;
        private long initialMillis;
        private long remainingMillis;
        private int soundResId;
        private boolean adjustable;
        private CountDownTimer countDownTimer;
        private boolean isRunning = false;
        private boolean isPaused = false;

        TimerPanel(View view, String title, long initialMillis, int soundResId, boolean adjustable) {
            this.view = view;
            this.initialMillis = initialMillis;
            this.remainingMillis = initialMillis;
            this.soundResId = soundResId;
            this.adjustable = adjustable;

            tvTitle = view.findViewById(R.id.timerTitle);
            tvDisplay = view.findViewById(R.id.timerDisplay);
            btnStart = view.findViewById(R.id.btnTimerStart);
            btnPause = view.findViewById(R.id.btnTimerPause);
            btnReset = view.findViewById(R.id.btnTimerReset);
            btnSetTime = view.findViewById(R.id.btnSetTime);

            tvTitle.setText(title);
            updateDisplay(remainingMillis);


            btnStart.setOnClickListener(v -> start());
            btnPause.setOnClickListener(v -> pause());
            btnReset.setOnClickListener(v -> reset());

            if (adjustable) {
                btnSetTime.setVisibility(View.VISIBLE);
                btnSetTime.setOnClickListener(v -> showTimePicker());
            }


            btnStart.setEnabled(true);
            btnPause.setEnabled(false);
        }

        private void start() {
            if (isRunning) return;
            if (remainingMillis <= 0) {
                reset();
            }
            isRunning = true;
            isPaused = false;
            btnStart.setEnabled(false);
            btnPause.setEnabled(true);
            btnReset.setEnabled(true);

            countDownTimer = new CountDownTimer(remainingMillis, 1000) {
                @Override
                public void onTick(long millisUntilFinished) {
                    remainingMillis = millisUntilFinished;
                    updateDisplay(millisUntilFinished);
                    // Меняем цвет, если осталось меньше минуты
                    if (millisUntilFinished < 60000) {
                        tvDisplay.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                    } else {
                        tvDisplay.setTextColor(getResources().getColor(android.R.color.black));
                    }
                }

                @Override
                public void onFinish() {
                    remainingMillis = 0;
                    updateDisplay(0);
                    isRunning = false;
                    btnStart.setEnabled(true);
                    btnPause.setEnabled(false);
                    // Проигрываем звук окончания
                    playSound(soundResId);
                }
            }.start();
        }

        private void pause() {
            if (countDownTimer != null && isRunning) {
                countDownTimer.cancel();
                isRunning = false;
                isPaused = true;
                btnStart.setEnabled(true);
                btnPause.setEnabled(false);
                btnReset.setEnabled(true);
            }
        }

        private void reset() {
            if (countDownTimer != null) {
                countDownTimer.cancel();
            }
            isRunning = false;
            isPaused = false;
            remainingMillis = initialMillis;
            updateDisplay(remainingMillis);
            tvDisplay.setTextColor(getResources().getColor(android.R.color.black));
            btnStart.setEnabled(true);
            btnPause.setEnabled(false);
            btnReset.setEnabled(true);
        }

        private void cancel() {
            if (countDownTimer != null) {
                countDownTimer.cancel();
                countDownTimer = null;
            }
        }

        private void updateDisplay(long millis) {
            int seconds = (int) (millis / 1000);
            int minutes = seconds / 60;
            seconds = seconds % 60;
            String timeStr = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
            tvDisplay.setText(timeStr);
        }

        private void playSound(int resId) {
            MediaPlayer player = MediaPlayer.create(RecipeDetailActivity.this, resId);
            if (player != null) {
                player.setOnCompletionListener(MediaPlayer::release);
                player.start();
            }
        }

        private void showTimePicker() {
            AlertDialog.Builder builder = new AlertDialog.Builder(RecipeDetailActivity.this);
            builder.setTitle(getString(R.string.timer_set_title));

            final EditText input = new EditText(RecipeDetailActivity.this);
            input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
            builder.setView(input);

            builder.setPositiveButton(getString(R.string.timer_ok), (dialog, which) -> {
                String value = input.getText().toString();
                if (!value.isEmpty()) {
                    int minutes = Integer.parseInt(value);
                    if (minutes > 0) {
                        long newTime = minutes * 60 * 1000L;
                        cancel();
                        initialMillis = newTime;
                        remainingMillis = newTime;
                        updateDisplay(remainingMillis);
                        isRunning = false;
                        btnStart.setEnabled(true);
                        btnPause.setEnabled(false);
                        tvDisplay.setTextColor(getResources().getColor(android.R.color.black));
                    }
                }
            });
            builder.setNegativeButton(getString(R.string.timer_cancel), null);
            builder.show();
        }

        Bundle saveState() {
            Bundle b = new Bundle();
            b.putLong("initialMillis", initialMillis);
            b.putLong("remainingMillis", remainingMillis);
            b.putBoolean("isRunning", isRunning);
            b.putBoolean("isPaused", isPaused);
            b.putInt("soundResId", soundResId);
            b.putBoolean("adjustable", adjustable);
            b.putString("title", tvTitle.getText().toString());
            return b;
        }

        void restoreState(Bundle b) {
            initialMillis = b.getLong("initialMillis");
            remainingMillis = b.getLong("remainingMillis");
            isRunning = b.getBoolean("isRunning");
            isPaused = b.getBoolean("isPaused");
            soundResId = b.getInt("soundResId");
            adjustable = b.getBoolean("adjustable");
            String title = b.getString("title");
            tvTitle.setText(title);
            updateDisplay(remainingMillis);

            if (isRunning) {
                start();
            } else {
                btnStart.setEnabled(true);
                btnPause.setEnabled(false);
            }
            if (remainingMillis < 60000 && remainingMillis > 0) {
                tvDisplay.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            } else {
                tvDisplay.setTextColor(getResources().getColor(android.R.color.black));
            }
        }
    }

    private void setupVideo() {
        videoView.setVisibility(View.VISIBLE);
        Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.recipe_1_video);
        videoView.setVideoURI(videoUri);

        MediaController mediaController = new MediaController(this);
        videoView.setMediaController(mediaController);
        mediaController.setMediaPlayer(videoView);
    }

    private void setupVoiceButton() {
        btnSpeak.setVisibility(View.VISIBLE);
        btnSpeak.setOnClickListener(v -> playRecipeVoice());
    }

    private void playRecipeVoice() {
        String language = LocaleHelper.getLanguage(this);
        String resourceName = "recipe_1_voice_" + language;
        int resId = getResources().getIdentifier(resourceName, "raw", getPackageName());

        if (resId == 0) {
            resId = getResources().getIdentifier("recipe_1_voice_en", "raw", getPackageName());
        }

        if (resId != 0) {
            if (voicePlayer != null) {
                voicePlayer.release();
            }
            voicePlayer = MediaPlayer.create(this, resId);
            if (voicePlayer != null) {
                voicePlayer.setOnCompletionListener(mp -> {
                    mp.release();
                    voicePlayer = null;
                });
                voicePlayer.start();
            }
        }
    }
}