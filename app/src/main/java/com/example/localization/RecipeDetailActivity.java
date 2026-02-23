package com.example.localization;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.LinearLayout;
import android.widget.TextView;

public class RecipeDetailActivity extends BaseActivity {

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
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}