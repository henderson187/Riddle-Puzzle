package com.schoolkitug.riddlegame;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import java.util.List;

public class ProgressFragment extends Fragment {

    // Quiz stats views
    private TextView totalScoreText, categoriesCompletedText, averageScoreText;
    private RecyclerView categoryStatsRecyclerView;
    private MaterialCardView overallStatsCard;

    // Puzzle stats views
    private TextView puzzlesCompletedText, totalWordsFoundText, bestPuzzleScoreText;
    private TextView puzzleSessionsText, averageWordsPerPuzzleText;
    private RecyclerView puzzleResultsRecyclerView;
    private MaterialCardView puzzleStatsCard;

    // Achievement views
    private LinearLayout firstPuzzleAchievement, wordHunterAchievement, speedSolverAchievement;
    private LinearLayout perfectScoreAchievement, quizMasterAchievement, puzzleChampionAchievement;
    private TextView firstPuzzleEmoji, wordHunterEmoji, speedSolverEmoji;
    private TextView perfectScoreEmoji, quizMasterEmoji, puzzleChampionEmoji;

    // Action buttons
    private MaterialButton resetProgressButton;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_progress_enhanced, container, false);

        initViews(view);
        setupClickListeners();
        loadProgressData();

        return view;
    }

    private void initViews(View view) {
        // Quiz stats views
        totalScoreText = view.findViewById(R.id.total_score_text);
        categoriesCompletedText = view.findViewById(R.id.categories_completed_text);
        averageScoreText = view.findViewById(R.id.average_score_text);
        categoryStatsRecyclerView = view.findViewById(R.id.category_stats_recycler);
        overallStatsCard = view.findViewById(R.id.overall_stats_card);

        // Puzzle stats views
        puzzlesCompletedText = view.findViewById(R.id.puzzles_completed_text);
        totalWordsFoundText = view.findViewById(R.id.total_words_found_text);
        bestPuzzleScoreText = view.findViewById(R.id.best_puzzle_score_text);
        puzzleSessionsText = view.findViewById(R.id.puzzle_sessions_text);
        averageWordsPerPuzzleText = view.findViewById(R.id.average_words_per_puzzle_text);
        puzzleResultsRecyclerView = view.findViewById(R.id.puzzle_results_recycler);
        puzzleStatsCard = view.findViewById(R.id.puzzle_stats_card);

        // Achievement views
        firstPuzzleAchievement = view.findViewById(R.id.first_puzzle_achievement);
        wordHunterAchievement = view.findViewById(R.id.word_hunter_achievement);
        speedSolverAchievement = view.findViewById(R.id.speed_solver_achievement);
        perfectScoreAchievement = view.findViewById(R.id.perfect_score_achievement);
        quizMasterAchievement = view.findViewById(R.id.quiz_master_achievement);
        puzzleChampionAchievement = view.findViewById(R.id.puzzle_champion_achievement);

        // Achievement emoji views
        firstPuzzleEmoji = view.findViewById(R.id.first_puzzle_emoji);
        wordHunterEmoji = view.findViewById(R.id.word_hunter_emoji);
        speedSolverEmoji = view.findViewById(R.id.speed_solver_emoji);
        perfectScoreEmoji = view.findViewById(R.id.perfect_score_emoji);
        quizMasterEmoji = view.findViewById(R.id.quiz_master_emoji);
        puzzleChampionEmoji = view.findViewById(R.id.puzzle_champion_emoji);

        // Action buttons
        resetProgressButton = view.findViewById(R.id.reset_progress_button);
    }

    private void setupClickListeners() {
        // Reset progress button
        resetProgressButton.setOnClickListener(v -> showResetProgressDialog());

        // Achievement click listeners for detailed info
        firstPuzzleAchievement.setOnClickListener(v -> showAchievementInfo("First Puzzle", "Complete your first word search puzzle", isFirstPuzzleUnlocked()));
        wordHunterAchievement.setOnClickListener(v -> showAchievementInfo("Word Hunter", "Find 50 or more words across all puzzles", isWordHunterUnlocked()));
        speedSolverAchievement.setOnClickListener(v -> showAchievementInfo("Speed Solver", "Complete a puzzle in under 2 minutes", isSpeedSolverUnlocked()));
        perfectScoreAchievement.setOnClickListener(v -> showAchievementInfo("Perfect Score", "Complete a puzzle with 100% accuracy", isPerfectScoreUnlocked()));
        quizMasterAchievement.setOnClickListener(v -> showAchievementInfo("Quiz Master", "Maintain an 80% or higher average quiz score", isQuizMasterUnlocked()));
        puzzleChampionAchievement.setOnClickListener(v -> showAchievementInfo("Puzzle Champion", "Complete 10 or more puzzles", isPuzzleChampionUnlocked()));
    }

    private void loadProgressData() {
        ProgressData progressData = ProgressTracker.getProgressData(getContext());

        showQuizProgress(progressData);
        showPuzzleProgress(progressData.getPuzzleStats());
        setupCategoryStats(progressData);
        setupPuzzleResults(progressData.getPuzzleStats());
        updateAchievements(progressData);
    }

    private void showQuizProgress(ProgressData progressData) {
        totalScoreText.setText(String.valueOf(progressData.getTotalCorrectAnswers()));
        categoriesCompletedText.setText(String.valueOf(progressData.getCategoriesCompleted()));

        double averageScore = progressData.getAverageScore();
        averageScoreText.setText(String.format("%.1f%%", averageScore));
    }

    private void showPuzzleProgress(PuzzleStats puzzleStats) {
        if (puzzleStats == null) {
            puzzleStatsCard.setVisibility(View.GONE);
            return;
        }

        puzzlesCompletedText.setText(String.valueOf(puzzleStats.getPuzzlesCompleted()));
        totalWordsFoundText.setText(String.valueOf(puzzleStats.getTotalWordsFound()));
        bestPuzzleScoreText.setText(String.format("%.0f%%", puzzleStats.getBestScore()));

        // Additional puzzle metrics
        puzzleSessionsText.setText(String.valueOf(puzzleStats.getPuzzleSessions()));

        double averageWordsPerPuzzle = 0.0;
        if (puzzleStats.getPuzzleSessions() > 0) {
            averageWordsPerPuzzle = (double) puzzleStats.getTotalWordsFound() / puzzleStats.getPuzzleSessions();
        }
        averageWordsPerPuzzleText.setText(String.format("%.1f", averageWordsPerPuzzle));
    }

    private void setupCategoryStats(ProgressData progressData) {
        List<CategoryStats> categoryStatsList = progressData.getCategoryStatsList();

        if (categoryStatsList == null || categoryStatsList.isEmpty()) {
            categoryStatsRecyclerView.setVisibility(View.GONE);
            return;
        }

        CategoryStatsAdapter adapter = new CategoryStatsAdapter(categoryStatsList);
        categoryStatsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        categoryStatsRecyclerView.setAdapter(adapter);
        categoryStatsRecyclerView.setNestedScrollingEnabled(false);
    }

    private void setupPuzzleResults(PuzzleStats puzzleStats) {
        if (puzzleStats == null || puzzleStats.getRecentResults() == null || puzzleStats.getRecentResults().isEmpty()) {
            puzzleResultsRecyclerView.setVisibility(View.GONE);
            return;
        }

        List<PuzzleResult> results = puzzleStats.getRecentResults();
        PuzzleResultsAdapter adapter = new PuzzleResultsAdapter(results);

        puzzleResultsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        puzzleResultsRecyclerView.setAdapter(adapter);
        puzzleResultsRecyclerView.setNestedScrollingEnabled(false);
    }

    // ==================== ACHIEVEMENT SYSTEM ====================

    private void updateAchievements(ProgressData progressData) {
        updateAchievementStatus(firstPuzzleAchievement, firstPuzzleEmoji, isFirstPuzzleUnlocked());
        updateAchievementStatus(wordHunterAchievement, wordHunterEmoji, isWordHunterUnlocked());
        updateAchievementStatus(speedSolverAchievement, speedSolverEmoji, isSpeedSolverUnlocked());
        updateAchievementStatus(perfectScoreAchievement, perfectScoreEmoji, isPerfectScoreUnlocked());
        updateAchievementStatus(quizMasterAchievement, quizMasterEmoji, isQuizMasterUnlocked());
        updateAchievementStatus(puzzleChampionAchievement, puzzleChampionEmoji, isPuzzleChampionUnlocked());
    }

    private void updateAchievementStatus(LinearLayout achievement, TextView emoji, boolean unlocked) {
        float alpha = unlocked ? 1.0f : 0.3f;
        achievement.setAlpha(alpha);
        emoji.setAlpha(alpha);
    }

    // Achievement unlock conditions
    private boolean isFirstPuzzleUnlocked() {
        ProgressData progressData = ProgressTracker.getProgressData(getContext());
        PuzzleStats puzzleStats = progressData.getPuzzleStats();
        return puzzleStats != null && puzzleStats.getPuzzleSessions() > 0;
    }

    private boolean isWordHunterUnlocked() {
        ProgressData progressData = ProgressTracker.getProgressData(getContext());
        PuzzleStats puzzleStats = progressData.getPuzzleStats();
        return puzzleStats != null && puzzleStats.getTotalWordsFound() >= 50;
    }

    private boolean isSpeedSolverUnlocked() {
        ProgressData progressData = ProgressTracker.getProgressData(getContext());
        PuzzleStats puzzleStats = progressData.getPuzzleStats();
        if (puzzleStats == null || puzzleStats.getRecentResults() == null) return false;

        // Check if any puzzle was completed in under 2 minutes (120,000 ms)
        for (PuzzleResult result : puzzleStats.getRecentResults()) {
            long completionTime = 0;

            // Try different possible method names
            try {
                completionTime = result.getCompletionTime();
            } catch (Exception e) {
                try {
                    // Alternative method names that might exist
                    completionTime = (Long) result.getClass().getMethod("getTime").invoke(result);
                } catch (Exception ex) {
                    try {
                        completionTime = (Long) result.getClass().getMethod("getDuration").invoke(result);
                    } catch (Exception exc) {
                        try {
                            completionTime = (Long) result.getClass().getMethod("getCompletionTimeMs").invoke(result);
                        } catch (Exception exce) {
                            // If no method found, skip this result
                            continue;
                        }
                    }
                }
            }

            if (completionTime < 120000 && result.getWordsFound() == result.getTotalWords()) {
                return true;
            }
        }
        return false;
    }

    private boolean isPerfectScoreUnlocked() {
        ProgressData progressData = ProgressTracker.getProgressData(getContext());
        PuzzleStats puzzleStats = progressData.getPuzzleStats();
        return puzzleStats != null && puzzleStats.getBestScore() >= 100.0f;
    }

    private boolean isQuizMasterUnlocked() {
        ProgressData progressData = ProgressTracker.getProgressData(getContext());
        return progressData.getAverageScore() >= 80.0;
    }

    private boolean isPuzzleChampionUnlocked() {
        ProgressData progressData = ProgressTracker.getProgressData(getContext());
        PuzzleStats puzzleStats = progressData.getPuzzleStats();
        return puzzleStats != null && puzzleStats.getPuzzlesCompleted() >= 10;
    }

    // ==================== DIALOG METHODS ====================

    private void showAchievementInfo(String title, String description, boolean unlocked) {
        String status = unlocked ? "🎉 UNLOCKED!" : "🔒 Not yet unlocked";
        String message = description + "\n\nStatus: " + status;

        new AlertDialog.Builder(getContext())
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showResetProgressDialog() {
        new AlertDialog.Builder(getContext())
                .setTitle("Reset Progress")
                .setMessage("Are you sure you want to reset all your progress? This action cannot be undone.\n\n" +
                        "This will delete:\n" +
                        "• All quiz scores and statistics\n" +
                        "• All puzzle completion data\n" +
                        "• All unlocked achievements")
                .setPositiveButton("Reset", (dialog, which) -> {
                    ProgressTracker.resetAllProgress(getContext());
                    loadProgressData(); // Refresh the display
                    showResetConfirmation();
                })
                .setNegativeButton("Cancel", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void showResetConfirmation() {
        new AlertDialog.Builder(getContext())
                .setTitle("Progress Reset")
                .setMessage("All progress has been successfully reset. Start playing to build your new stats!")
                .setPositiveButton("OK", null)
                .setIcon(android.R.drawable.ic_dialog_info)
                .show();
    }

    // ==================== LIFECYCLE METHODS ====================

    @Override
    public void onResume() {
        super.onResume();
        // Refresh data when fragment becomes visible
        loadProgressData();
    }
}