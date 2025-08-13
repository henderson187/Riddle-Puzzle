package com.schoolkitug.riddlegame;

import java.util.List;

public class PuzzleStats {
    private int puzzlesCompleted;
    private int totalWordsFound;
    private int totalWordsAttempted;
    private int puzzleSessions;
    private float bestScore;
    private List<PuzzleResult> recentResults;

    public PuzzleStats(int puzzlesCompleted, int totalWordsFound, int totalWordsAttempted,
                       int puzzleSessions, float bestScore, List<PuzzleResult> recentResults) {
        this.puzzlesCompleted = puzzlesCompleted;
        this.totalWordsFound = totalWordsFound;
        this.totalWordsAttempted = totalWordsAttempted;
        this.puzzleSessions = puzzleSessions;
        this.bestScore = bestScore;
        this.recentResults = recentResults;
    }

    public int getPuzzlesCompleted() { return puzzlesCompleted; }
    public int getTotalWordsFound() { return totalWordsFound; }
    public int getTotalWordsAttempted() { return totalWordsAttempted; }
    public int getPuzzleSessions() { return puzzleSessions; }
    public float getBestScore() { return bestScore; }
    public List<PuzzleResult> getRecentResults() { return recentResults; }

    public double getAverageWordsPerPuzzle() {
        if (puzzleSessions == 0) return 0.0;
        return (double) totalWordsFound / puzzleSessions;
    }

    public double getOverallAccuracy() {
        if (totalWordsAttempted == 0) return 0.0;
        return (double) totalWordsFound / totalWordsAttempted * 100;
    }

    public int getCompletionRate() {
        if (puzzleSessions == 0) return 0;
        return (int) ((double) puzzlesCompleted / puzzleSessions * 100);
    }
}
