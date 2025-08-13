package com.schoolkitug.riddlegame;

public class CategoryStats {
    private String categoryName;
    private int correctAnswers;
    private int totalQuestions;

    public CategoryStats(String categoryName, int correctAnswers, int totalQuestions) {
        this.categoryName = categoryName;
        this.correctAnswers = correctAnswers;
        this.totalQuestions = totalQuestions;
    }

    public String getCategoryName() { return categoryName; }
    public int getCorrectAnswers() { return correctAnswers; }
    public int getTotalQuestions() { return totalQuestions; }

    public double getScorePercentage() {
        if (totalQuestions == 0) return 0.0;
        return (double) correctAnswers / totalQuestions * 100;
    }
}