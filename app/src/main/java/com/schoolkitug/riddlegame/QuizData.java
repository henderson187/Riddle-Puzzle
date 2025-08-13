package com.schoolkitug.riddlegame;

import android.content.Context;
import java.util.ArrayList;
import java.util.List;

public class QuizData {
    private List<Category> categories;
    private DailyQuestionManager questionManager;

    public QuizData(Context context) {
        initializeCategories();
        questionManager = new DailyQuestionManager(context);
    }

    private void initializeCategories() {
        categories = new ArrayList<>();

        categories.add(new Category(
                "Logic Puzzles",
                "Test your logical reasoning skills",
                R.drawable.ic_logic,
                6
        ));

        categories.add(new Category(
                "Math Riddles",
                "Number puzzles and mathematical brain teasers",
                R.drawable.ic_math,
                4
        ));

        categories.add(new Category(
                "Word Puzzles",
                "Language-based challenges and wordplay",
                R.drawable.ic_word,
                5
        ));

        categories.add(new Category(
                "Pattern Recognition",
                "Identify patterns and sequences",
                R.drawable.ic_pattern,
                3
        ));
    }

    public List<Category> getCategories() {
        return categories;
    }

    public void getQuestionsByCategory(String categoryName, DailyQuestionManager.DailyQuestionsListener listener) {
        questionManager.getQuestionsForCategory(categoryName, listener);
    }

    public List<Question> shuffleQuestions(List<Question> questions) {
        List<Question> shuffled = new ArrayList<>(questions);

        for (int i = shuffled.size() - 1; i > 0; i--) {
            int j = (int) (Math.random() * (i + 1));
            Question temp = shuffled.get(i);
            shuffled.set(i, shuffled.get(j));
            shuffled.set(j, temp);
        }

        return shuffled;
    }

    public void shutdown() {
        if (questionManager != null) {
            questionManager.shutdown();
        }
    }
}
