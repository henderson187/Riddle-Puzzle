package com.schoolkitug.riddlegame;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import java.util.List;

public class CategoryStatsAdapter extends RecyclerView.Adapter<CategoryStatsAdapter.StatsViewHolder> {

    private List<CategoryStats> statsList;

    public CategoryStatsAdapter(List<CategoryStats> statsList) {
        this.statsList = statsList;
    }

    @NonNull
    @Override
    public StatsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category_stats, parent, false);
        return new StatsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StatsViewHolder holder, int position) {
        CategoryStats stats = statsList.get(position);
        holder.bind(stats);
    }

    @Override
    public int getItemCount() {
        return statsList.size();
    }

    class StatsViewHolder extends RecyclerView.ViewHolder {
        private MaterialCardView cardView;
        private TextView categoryNameText;
        private TextView scoreText;
        private TextView percentageText;
        private ProgressBar progressBar;

        public StatsViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.stats_card);
            categoryNameText = itemView.findViewById(R.id.category_name_text);
            scoreText = itemView.findViewById(R.id.score_text);
            percentageText = itemView.findViewById(R.id.percentage_text);
            progressBar = itemView.findViewById(R.id.progress_bar);
        }

        public void bind(CategoryStats stats) {
            categoryNameText.setText(stats.getCategoryName());
            scoreText.setText(String.format("%d / %d",
                    stats.getCorrectAnswers(), stats.getTotalQuestions()));
            percentageText.setText(String.format("%.0f%%", stats.getScorePercentage()));

            progressBar.setMax(stats.getTotalQuestions());
            progressBar.setProgress(stats.getCorrectAnswers());
        }
    }
}

