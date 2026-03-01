package com.example.localization;

import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.ViewHolder> {

    private final Context context;
    private List<Recipe> recipes;

    public RecipeAdapter(Context context, List<Recipe> recipes) {
        this.context = context;
        this.recipes = recipes;
    }

    public void setRecipes(List<Recipe> recipes) {
        this.recipes = recipes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recipe, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Recipe recipe = recipes.get(position);
        holder.tvTitle.setText(recipe.getTitleResId());

        String category = recipe.getCategory();
        int categoryResId;
        switch (category) {
            case "breakfast":
                categoryResId = R.string.breakfast;
                break;
            case "lunch":
                categoryResId = R.string.lunch;
                break;
            case "dinner":
                categoryResId = R.string.dinner;
                break;
            default:
                categoryResId = R.string.breakfast;
        }
        holder.tvCategory.setText(categoryResId);

        holder.itemView.setOnClickListener(v -> {
            MediaPlayer clickSound = MediaPlayer.create(context, R.raw.click_sound);
            if (clickSound != null) {   // проверка на null
                clickSound.setOnCompletionListener(mp -> mp.release());
                clickSound.start();
            }

            Intent intent = new Intent(context, RecipeDetailActivity.class);
            intent.putExtra("titleResId", recipe.getTitleResId());
            intent.putExtra("ingredientsResId", recipe.getIngredientsResId());
            intent.putExtra("stepsResIds", recipe.getStepsResIds());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return recipes == null ? 0 : recipes.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory, tvTitle;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvTitle = itemView.findViewById(R.id.tvTitle);
        }
    }
}