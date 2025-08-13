package com.schoolkitug.riddlegame;

import java.util.List;

public class ProgressData {
    // Quiz-related fields
    private int totalCorrectAnswers;
    private int totalQuestions;
    private List<CategoryStats> categoryStatsList;

    // Puzzle-related fields (aggregated from PuzzleStats)
    private PuzzleStats puzzleStats;

    // Constructor for combined quiz and puzzle data
    public ProgressData(int totalCorrect, int totalQuestions, List<CategoryStats> categoryStatsList, PuzzleStats puzzleStats) {
        this.totalCorrectAnswers = totalCorrect;
        this.totalQuestions = totalQuestions;
        this.categoryStatsList = categoryStatsList;
        this.puzzleStats = puzzleStats;
    }

    // Quiz-related getters
    public int getTotalCorrectAnswers() {
        return totalCorrectAnswers;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public double getAverageScore() {
        if (totalQuestions == 0) return 0.0;
        return (double) totalCorrectAnswers / totalQuestions * 100;
    }

    public int getCategoriesCompleted() {
        if (categoryStatsList == null) return 0;
        return categoryStatsList.size();
    }

    public List<CategoryStats> getCategoryStatsList() {
        return categoryStatsList;
    }

    // Puzzle-related getters (delegate to PuzzleStats)
    public PuzzleStats getPuzzleStats() {
        return puzzleStats;
    }

    public int getPuzzlesCompleted() {
        return puzzleStats != null ? puzzleStats.getPuzzlesCompleted() : 0;
    }

    public int getTotalWordsFound() {
        return puzzleStats != null ? puzzleStats.getTotalWordsFound() : 0;
    }

    public int getTotalWordsAttempted() {
        return puzzleStats != null ? puzzleStats.getTotalWordsAttempted() : 0;
    }

    public int getPuzzleSessions() {
        return puzzleStats != null ? puzzleStats.getPuzzleSessions() : 0;
    }

    public float getBestScore() {
        return puzzleStats != null ? puzzleStats.getBestScore() : 0f;
    }

    public List<PuzzleResult> getRecentResults() {
        return puzzleStats != null ? puzzleStats.getRecentResults() : null;
    }

    // Calculated puzzle metrics
    public double getAverageWordsPerPuzzle() {
        int sessions = getPuzzleSessions();
        if (sessions == 0) return 0.0;
        return (double) getTotalWordsFound() / sessions;
    }

    public double getOverallPuzzleAccuracy() {
        int attempted = getTotalWordsAttempted();
        if (attempted == 0) return 0.0;
        return (double) getTotalWordsFound() / attempted * 100;
    }

    public int getPuzzleCompletionRate() {
        int sessions = getPuzzleSessions();
        if (sessions == 0) return 0;
        return (int) ((double) getPuzzlesCompleted() / sessions * 100);
    }
}