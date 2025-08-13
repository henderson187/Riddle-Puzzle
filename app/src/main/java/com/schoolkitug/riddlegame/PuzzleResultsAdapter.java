package com.schoolkitug.riddlegame;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import java.util.List;

public class PuzzleResultsAdapter extends RecyclerView.Adapter<PuzzleResultsAdapter.ViewHolder> {

    private List<PuzzleResult> puzzleResults;

    public PuzzleResultsAdapter(List<PuzzleResult> puzzleResults) {
        this.puzzleResults = puzzleResults;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_puzzle_result, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PuzzleResult result = puzzleResults.get(position);

        // Set timestamp
        holder.timestampText.setText(result.getTimestamp());

        // Set score with formatting
        holder.scoreText.setText(result.getFormattedScore());

        // Set completion time
        holder.timeText.setText(result.getFormattedTime());

        // Set completion status and styling
        if (result.isCompleted()) {
            holder.statusText.setText("✅ COMPLETED");
            holder.statusText.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.holo_green_dark));
            holder.cardView.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.holo_green_light));
            holder.cardView.setAlpha(1.0f);
        } else {
            holder.statusText.setText("⏸️ PARTIAL");
            holder.statusText.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.holo_orange_dark));
            holder.cardView.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.holo_orange_light));
            holder.cardView.setAlpha(0.8f);
        }

        // Set performance indicator
        double scorePercentage = result.getScorePercentage();
        String performanceIndicator;
        if (scorePercentage == 100) {
            performanceIndicator = "🏆 Perfect!";
        } else if (scorePercentage >= 80) {
            performanceIndicator = "⭐ Great!";
        } else if (scorePercentage >= 60) {
            performanceIndicator = "👍 Good";
        } else if (scorePercentage >= 40) {
            performanceIndicator = "📈 Fair";
        } else {
            performanceIndicator = "💪 Keep trying!";
        }
        holder.performanceText.setText(performanceIndicator);
    }

    @Override
    public int getItemCount() {
        return puzzleResults != null ? puzzleResults.size() : 0;
    }

    public void updateResults(List<PuzzleResult> newResults) {
        this.puzzleResults = newResults;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        TextView timestampText;
        TextView scoreText;
        TextView timeText;
        TextView statusText;
        TextView performanceText;

        ViewHolder(View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.puzzle_result_card);
            timestampText = itemView.findViewById(R.id.puzzle_timestamp);
            scoreText = itemView.findViewById(R.id.puzzle_score);
            timeText = itemView.findViewById(R.id.puzzle_time);
            statusText = itemView.findViewById(R.id.puzzle_status);
            performanceText = itemView.findViewById(R.id.puzzle_performance);
        }
    }
}