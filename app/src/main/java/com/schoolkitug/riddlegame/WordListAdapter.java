package com.schoolkitug.riddlegame;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import java.util.List;

public class WordListAdapter extends RecyclerView.Adapter<WordListAdapter.WordViewHolder> {
    private List<String> words;
    private List<WordSearchPuzzle.WordPosition> foundWords;

    public WordListAdapter(List<String> words) {
        this.words = words;
        android.util.Log.d("WordListAdapter", "Adapter created with " + words.size() + " words");
    }

    public void updateFoundWords(List<WordSearchPuzzle.WordPosition> foundWords) {
        this.foundWords = foundWords;
        notifyDataSetChanged();
        android.util.Log.d("WordListAdapter", "Found words updated, notifying change");
    }

    @NonNull
    @Override
    public WordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_word_grid, parent, false);
        return new WordViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WordViewHolder holder, int position) {
        String word = words.get(position);

        // Check if word is found
        boolean isFound = isWordFound(word);

        if (isFound) {
            // Found word - green styling
            holder.wordText.setText("✓ " + word);
            holder.wordText.setTextColor(Color.WHITE);
            holder.cardView.setCardBackgroundColor(Color.parseColor("#4CAF50")); // Green
            holder.cardView.setElevation(8f);
        } else {
            // Not found word - gray styling
            holder.wordText.setText(word);
            holder.wordText.setTextColor(Color.parseColor("#666666")); // Dark Gray
            holder.cardView.setCardBackgroundColor(Color.parseColor("#F5F5F5")); // Light Gray
            holder.cardView.setElevation(2f);
        }
    }

    private boolean isWordFound(String word) {
        if (foundWords == null) return false;

        for (WordSearchPuzzle.WordPosition wp : foundWords) {
            if (wp.word.equals(word) && wp.found) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int getItemCount() {
        int count = words != null ? words.size() : 0;
        android.util.Log.d("WordListAdapter", "getItemCount: " + count);
        return count;
    }

    static class WordViewHolder extends RecyclerView.ViewHolder {
        TextView wordText;
        MaterialCardView cardView;

        WordViewHolder(View itemView) {
            super(itemView);
            wordText = itemView.findViewById(R.id.word_text);

            // Find the card view - try multiple ways
            cardView = itemView.findViewById(R.id.word_card);
            if (cardView == null && itemView instanceof MaterialCardView) {
                cardView = (MaterialCardView) itemView;
            }

            if (cardView == null) {
                android.util.Log.e("WordListAdapter", "Could not find MaterialCardView!");
            }
        }
    }
}
