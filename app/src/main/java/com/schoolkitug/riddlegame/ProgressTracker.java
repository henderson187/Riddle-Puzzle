package com.schoolkitug.riddlegame;

import android.content.Context;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProgressTracker {
    private static final String PREFS_NAME = "quiz_progress";
    private static final String KEY_TOTAL_CORRECT = "total_correct";
    private static final String KEY_TOTAL_QUESTIONS = "total_questions";

    // Word Search Puzzle Keys
    private static final String KEY_PUZZLES_COMPLETED = "puzzles_completed";
    private static final String KEY_TOTAL_WORDS_FOUND = "total_words_found";
    private static final String KEY_TOTAL_WORDS_ATTEMPTED = "total_words_attempted";
    private static final String KEY_PUZZLE_SESSIONS = "puzzle_sessions";
    private static final String KEY_BEST_PUZZLE_SCORE = "best_puzzle_score";
    private static final String KEY_AVERAGE_PUZZLE_TIME = "avg_puzzle_time";

    public static void updateQuizProgress(Context context, String category, boolean isCorrect) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        // Update overall stats
        int totalCorrect = prefs.getInt(KEY_TOTAL_CORRECT, 0);
        int totalQuestions = prefs.getInt(KEY_TOTAL_QUESTIONS, 0);

        if (isCorrect) {
            editor.putInt(KEY_TOTAL_CORRECT, totalCorrect + 1);
        }
        editor.putInt(KEY_TOTAL_QUESTIONS, totalQuestions + 1);

        // Update category-specific stats
        String categoryCorrectKey = category + "_correct";
        String categoryTotalKey = category + "_total";

        int categoryCorrect = prefs.getInt(categoryCorrectKey, 0);
        int categoryTotal = prefs.getInt(categoryTotalKey, 0);

        if (isCorrect) {
            editor.putInt(categoryCorrectKey, categoryCorrect + 1);
        }
        editor.putInt(categoryTotalKey, categoryTotal + 1);

        editor.apply();
    }

    // NEW: Update word search puzzle progress
    public static void updatePuzzleProgress(Context context, int wordsFound, int totalWords, long completionTimeMs) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        // Update puzzle statistics
        int puzzlesCompleted = prefs.getInt(KEY_PUZZLES_COMPLETED, 0);
        int totalWordsFound = prefs.getInt(KEY_TOTAL_WORDS_FOUND, 0);
        int totalWordsAttempted = prefs.getInt(KEY_TOTAL_WORDS_ATTEMPTED, 0);
        int puzzleSessions = prefs.getInt(KEY_PUZZLE_SESSIONS, 0);

        // Calculate score percentage
        double currentScore = (double) wordsFound / totalWords * 100;
        double bestScore = prefs.getFloat(KEY_BEST_PUZZLE_SCORE, 0f);

        // Update counters
        editor.putInt(KEY_TOTAL_WORDS_FOUND, totalWordsFound + wordsFound);
        editor.putInt(KEY_TOTAL_WORDS_ATTEMPTED, totalWordsAttempted + totalWords);
        editor.putInt(KEY_PUZZLE_SESSIONS, puzzleSessions + 1);

        // Update best score if current is better
        if (currentScore > bestScore) {
            editor.putFloat(KEY_BEST_PUZZLE_SCORE, (float) currentScore);
        }

        // If puzzle completed (all words found), increment completed count
        if (wordsFound == totalWords) {
            editor.putInt(KEY_PUZZLES_COMPLETED, puzzlesCompleted + 1);
        }

        // Store individual puzzle result with timestamp
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
        String puzzleResult = timestamp + "|" + wordsFound + "|" + totalWords + "|" + completionTimeMs;

        // Store last 10 puzzle results
        for (int i = 9; i > 0; i--) {
            String oldResult = prefs.getString("puzzle_result_" + (i-1), "");
            if (!oldResult.isEmpty()) {
                editor.putString("puzzle_result_" + i, oldResult);
            }
        }
        editor.putString("puzzle_result_0", puzzleResult);

        editor.apply();
    }

    public static ProgressData getProgressData(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        int totalCorrect = prefs.getInt(KEY_TOTAL_CORRECT, 0);
        int totalQuestions = prefs.getInt(KEY_TOTAL_QUESTIONS, 0);

        List<CategoryStats> categoryStatsList = new ArrayList<>();

        // Get category stats
        String[] categories = {"Logic Puzzles", "Math Riddles", "Word Puzzles", "Pattern Recognition"};

        for (String categoryName : categories) {
            int correct = prefs.getInt(categoryName + "_correct", 0);
            int total = prefs.getInt(categoryName + "_total", 0);

            if (total > 0) {
                categoryStatsList.add(new CategoryStats(categoryName, correct, total));
            }
        }

        // Get puzzle statistics
        PuzzleStats puzzleStats = getPuzzleStats(context);

        return new ProgressData(totalCorrect, totalQuestions, categoryStatsList, puzzleStats);
    }

    public static PuzzleStats getPuzzleStats(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        int puzzlesCompleted = prefs.getInt(KEY_PUZZLES_COMPLETED, 0);
        int totalWordsFound = prefs.getInt(KEY_TOTAL_WORDS_FOUND, 0);
        int totalWordsAttempted = prefs.getInt(KEY_TOTAL_WORDS_ATTEMPTED, 0);
        int puzzleSessions = prefs.getInt(KEY_PUZZLE_SESSIONS, 0);
        float bestScore = prefs.getFloat(KEY_BEST_PUZZLE_SCORE, 0f);

        // Get recent puzzle results
        List<PuzzleResult> recentResults = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            String result = prefs.getString("puzzle_result_" + i, "");
            if (!result.isEmpty()) {
                String[] parts = result.split("\\|");
                if (parts.length >= 4) {
                    try {
                        String timestamp = parts[0];
                        int wordsFound = Integer.parseInt(parts[1]);
                        int totalWords = Integer.parseInt(parts[2]);
                        long completionTime = Long.parseLong(parts[3]);

                        recentResults.add(new PuzzleResult(timestamp, wordsFound, totalWords, completionTime));
                    } catch (NumberFormatException e) {
                        // Skip malformed entries
                    }
                }
            }
        }

        return new PuzzleStats(puzzlesCompleted, totalWordsFound, totalWordsAttempted,
                puzzleSessions, bestScore, recentResults);
    }

    public static void resetAllProgress(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }
}
