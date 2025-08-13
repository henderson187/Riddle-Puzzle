package com.schoolkitug.riddlegame;

public class PuzzleResult {
    private String timestamp;
    private int wordsFound;
    private int totalWords;
    private long completionTime; // in milliseconds

    public PuzzleResult(String timestamp, int wordsFound, int totalWords, long completionTime) {
        this.timestamp = timestamp;
        this.wordsFound = wordsFound;
        this.totalWords = totalWords;
        this.completionTime = completionTime;
    }

    // Getters
    public String getTimestamp() {
        return timestamp;
    }

    public int getWordsFound() {
        return wordsFound;
    }

    public int getTotalWords() {
        return totalWords;
    }

    public long getCompletionTime() {
        return completionTime;
    }

    // Calculated properties
    public double getScorePercentage() {
        if (totalWords == 0) return 0.0;
        return (double) wordsFound / totalWords * 100;
    }

    public boolean isPerfectScore() {
        return wordsFound == totalWords;
    }

    public boolean isCompleted() {
        return wordsFound == totalWords;
    }

    public String getFormattedTime() {
        long seconds = completionTime / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    public String getFormattedScore() {
        return String.format("%d/%d (%.0f%%)", wordsFound, totalWords, getScorePercentage());
    }

    public String getCompletionStatus() {
        if (isCompleted()) {
            return "✅ COMPLETED";
        } else {
            return String.format("⏸️ PARTIAL (%d/%d)", wordsFound, totalWords);
        }
    }

    // Setters (if needed)
    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public void setWordsFound(int wordsFound) {
        this.wordsFound = wordsFound;
    }

    public void setTotalWords(int totalWords) {
        this.totalWords = totalWords;
    }

    public void setCompletionTime(long completionTime) {
        this.completionTime = completionTime;
    }

    @Override
    public String toString() {
        return "PuzzleResult{" +
                "timestamp='" + timestamp + '\'' +
                ", wordsFound=" + wordsFound +
                ", totalWords=" + totalWords +
                ", completionTime=" + completionTime +
                ", score=" + getScorePercentage() + "%" +
                '}';
    }
}