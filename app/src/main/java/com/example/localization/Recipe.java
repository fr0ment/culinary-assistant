package com.example.localization;

import java.io.Serializable;

public class Recipe implements Serializable {
    private final int titleResId;
    private final int ingredientsResId;
    private final int[] stepsResIds;
    private final String category;

    public Recipe(int titleResId, int ingredientsResId, int[] stepsResIds, String category) {
        this.titleResId = titleResId;
        this.ingredientsResId = ingredientsResId;
        this.stepsResIds = stepsResIds;
        this.category = category;
    }

    public int getTitleResId() {
        return titleResId;
    }

    public int getIngredientsResId() {
        return ingredientsResId;
    }

    public int[] getStepsResIds() {
        return stepsResIds;
    }

    public String getCategory() {
        return category;
    }
}