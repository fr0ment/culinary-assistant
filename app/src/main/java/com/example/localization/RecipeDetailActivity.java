package com.example.localization;

import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.VideoView;

public class RecipeDetailActivity extends BaseActivity {

    private MediaPlayer voicePlayer;
    private VideoView videoView;
    private Button btnSpeak;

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

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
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
    }
}