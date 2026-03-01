package com.example.localization;

import android.app.AlertDialog;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MainActivity extends BaseActivity {

    private RecyclerView recyclerView;
    private TextView tvDescription;
    private RecipeAdapter adapter;
    private List<Recipe> allRecipes;
    private MediaPlayer startSound;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        tvDescription = findViewById(R.id.tvAppDescription);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        allRecipes = Arrays.asList(
                new Recipe(R.string.recipe_1_title, R.string.recipe_1_ingredients,
                        new int[]{R.string.recipe_1_steps, R.string.recipe_1_steps2, R.string.recipe_1_steps3}, "breakfast"),
                new Recipe(R.string.recipe_2_title, R.string.recipe_2_ingredients,
                        new int[]{R.string.recipe_2_steps, R.string.recipe_2_steps2, R.string.recipe_2_steps3}, "lunch"),
                new Recipe(R.string.recipe_3_title, R.string.recipe_3_ingredients,
                        new int[]{R.string.recipe_3_steps, R.string.recipe_3_steps2, R.string.recipe_3_steps3}, "dinner")
        );

        adapter = new RecipeAdapter(this, new ArrayList<>());
        recyclerView.setAdapter(adapter);

        Button btnBreakfast = findViewById(R.id.btnBreakfast);
        Button btnLunch = findViewById(R.id.btnLunch);
        Button btnDinner = findViewById(R.id.btnDinner);
        Button btnChangeLanguage = findViewById(R.id.btnChangeLanguage);

        View.OnClickListener categoryListener = v -> {
            tvDescription.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);

            String category = "";
            if (v.getId() == R.id.btnBreakfast) {
                category = "breakfast";
            } else if (v.getId() == R.id.btnLunch) {
                category = "lunch";
            } else if (v.getId() == R.id.btnDinner) {
                category = "dinner";
            }
            filterRecipes(category);
        };

        btnBreakfast.setOnClickListener(categoryListener);
        btnLunch.setOnClickListener(categoryListener);
        btnDinner.setOnClickListener(categoryListener);
        btnChangeLanguage.setOnClickListener(v -> showLanguageDialog());

        playStartupSound();
    }

    private void playStartupSound() {
        if (startSound == null) {
            startSound = MediaPlayer.create(this, R.raw.startup_sound);
            if (startSound != null) {
                startSound.setOnCompletionListener(mp -> {
                    mp.release();
                    startSound = null;
                });
                startSound.start();
            }
        }
    }

    private void filterRecipes(String category) {
        List<Recipe> filtered = new ArrayList<>();
        for (Recipe r : allRecipes) {
            if (r.getCategory().equals(category)) {
                filtered.add(r);
            }
        }
        adapter.setRecipes(filtered);
    }

    private void showLanguageDialog() {
        String[] languages = {getString(R.string.english), getString(R.string.russian), getString(R.string.spanish)};
        String[] codes = {"en", "ru", "es"};

        new AlertDialog.Builder(this)
                .setTitle(R.string.change_language)
                .setItems(languages, (dialog, which) -> {
                    String selectedCode = codes[which];
                    LocaleHelper.setLocale(this, selectedCode);
                    recreate();
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (startSound != null) {
            startSound.release();
            startSound = null;
        }
    }
}