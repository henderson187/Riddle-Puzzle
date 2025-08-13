package com.schoolkitug.riddlegame;

import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.card.MaterialCardView;
import java.util.List;

public class ScoreFragment extends Fragment {

    private static final String ARG_CORRECT = "correct_answers";
    private static final String ARG_TOTAL = "total_questions";
    private static final String ARG_CATEGORY = "category";

    private TextView scoreText, percentageText, categoryText, motivationText;
    private ProgressBar scoreProgressBar;
    private Button playAgainButton, backToCategoriesButton;
    private MaterialCardView scoreCard;
    private QuizData quizData;

    private int correctAnswers;
    private int totalQuestions;
    private String categoryName;

    public static ScoreFragment newInstance(int correctAnswers, int totalQuestions, String category) {
        ScoreFragment fragment = new ScoreFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_CORRECT, correctAnswers);
        args.putInt(ARG_TOTAL, totalQuestions);
        args.putString(ARG_CATEGORY, category);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            correctAnswers = getArguments().getInt(ARG_CORRECT);
            totalQuestions = getArguments().getInt(ARG_TOTAL);
            categoryName = getArguments().getString(ARG_CATEGORY);
        }

        // Initialize QuizData for play again functionality
        quizData = new QuizData(getContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_score, container, false);

        initViews(view);
        displayScore();
        setupClickListeners();

        return view;
    }

    private void initViews(View view) {
        scoreText = view.findViewById(R.id.score_text);
        percentageText = view.findViewById(R.id.percentage_text);
        categoryText = view.findViewById(R.id.category_text);
        motivationText = view.findViewById(R.id.motivation_text);
        scoreProgressBar = view.findViewById(R.id.score_progress_bar);
        playAgainButton = view.findViewById(R.id.play_again_button);
        backToCategoriesButton = view.findViewById(R.id.back_to_categories_button);
        scoreCard = view.findViewById(R.id.score_card);
    }

    private void displayScore() {
        double percentage = totalQuestions > 0 ? (double) correctAnswers / totalQuestions * 100 : 0;

        scoreText.setText(String.format("%d / %d", correctAnswers, totalQuestions));
        percentageText.setText(String.format("%.0f%%", percentage));
        categoryText.setText(categoryName);

        // Set motivation message based on score
        String motivation = getMotivationMessage(percentage);
        motivationText.setText(motivation);

        // Animate progress bar
        scoreProgressBar.setMax(totalQuestions);
        ObjectAnimator.ofInt(scoreProgressBar, "progress", 0, correctAnswers)
                .setDuration(1000)
                .start();

        // Animate score card
        scoreCard.setScaleX(0f);
        scoreCard.setScaleY(0f);
        ObjectAnimator.ofFloat(scoreCard, "scaleX", 0f, 1f).setDuration(500).start();
        ObjectAnimator.ofFloat(scoreCard, "scaleY", 0f, 1f).setDuration(500).start();
    }

    private String getMotivationMessage(double percentage) {
        if (percentage == 100) {
            return "Perfect! You're a genius! 🏆";
        } else if (percentage >= 80) {
            return "Excellent work! You're really sharp! 🌟";
        } else if (percentage >= 60) {
            return "Good job! Keep practicing! 👍";
        } else if (percentage >= 40) {
            return "Not bad! You're getting there! 💪";
        } else {
            return "Keep trying! Practice makes perfect! 🎯";
        }
    }

    private void setupClickListeners() {
        playAgainButton.setOnClickListener(v -> playAgain());

        backToCategoriesButton.setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new CategorySelectorFragment())
                    .commit();
        });
    }

    private void playAgain() {
        // Show loading message
        Toast.makeText(getContext(), "Loading new questions...", Toast.LENGTH_SHORT).show();

        // Disable button to prevent multiple clicks
        playAgainButton.setEnabled(false);
        playAgainButton.setText("Loading...");

        // Get new questions for the same category
        quizData.getQuestionsByCategory(categoryName, new DailyQuestionManager.DailyQuestionsListener() {
            @Override
            public void onQuestionsReady(List<Question> questions) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        // Shuffle questions for a different experience
                        List<Question> shuffledQuestions = quizData.shuffleQuestions(questions);

                        QuizModeFragment quizFragment = QuizModeFragment.newInstance(categoryName, shuffledQuestions);
                        getParentFragmentManager().beginTransaction()
                                .replace(R.id.fragment_container, quizFragment)
                                .addToBackStack(null)
                                .commit();
                    });
                }
            }

            @Override
            public void onError(String error) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        // Re-enable button and show error
                        playAgainButton.setEnabled(true);
                        playAgainButton.setText("Play Again");

                        Toast.makeText(getContext(), "Error loading questions: " + error, Toast.LENGTH_LONG).show();

                        // Fallback: navigate back to categories
                        getParentFragmentManager().beginTransaction()
                                .replace(R.id.fragment_container, new CategorySelectorFragment())
                                .commit();
                    });
                }
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (quizData != null) {
            quizData.shutdown();
        }
    }
}