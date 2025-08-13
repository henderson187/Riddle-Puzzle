package com.schoolkitug.riddlegame;

import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.card.MaterialCardView;
import java.util.ArrayList;
import java.util.List;

public class QuizModeFragment extends Fragment {

    private static final String ARG_CATEGORY = "category";
    private static final String ARG_QUESTIONS = "questions";

    private TextView questionText, progressText, categoryTitle;
    private RadioGroup multipleChoiceGroup;
    private EditText textAnswerInput;
    private Button submitButton, nextButton;
    private ProgressBar progressBar;
    private MaterialCardView feedbackCard;
    private TextView feedbackText;

    private List<Question> questions;
    private Question currentQuestion;
    private int currentQuestionIndex = 0;
    private int correctAnswers = 0;
    private String categoryName;

    public static QuizModeFragment newInstance(String category, List<Question> questions) {
        QuizModeFragment fragment = new QuizModeFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CATEGORY, category);

        // Convert questions to a serializable format
        ArrayList<String> questionData = new ArrayList<>();
        for (Question q : questions) {
            StringBuilder questionBuilder = new StringBuilder();
            questionBuilder.append(q.getQuestion()).append("|||");
            questionBuilder.append(q.getAnswer()).append("|||");
            questionBuilder.append(q.getExplanation()).append("|||");
            questionBuilder.append(q.getCategory()).append("|||");
            questionBuilder.append(q.isMultipleChoice()).append("|||");

            if (q.isMultipleChoice() && q.getOptions() != null) {
                for (String option : q.getOptions()) {
                    questionBuilder.append(option).append("^^^");
                }
            }

            questionData.add(questionBuilder.toString());
        }

        args.putStringArrayList(ARG_QUESTIONS, questionData);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            categoryName = getArguments().getString(ARG_CATEGORY);

            // Parse questions from arguments
            ArrayList<String> questionData = getArguments().getStringArrayList(ARG_QUESTIONS);
            questions = new ArrayList<>();

            if (questionData != null) {
                for (String data : questionData) {
                    String[] parts = data.split("\\|\\|\\|");
                    if (parts.length >= 5) {
                        String questionText = parts[0];
                        String answer = parts[1];
                        String explanation = parts[2];
                        String category = parts[3];
                        boolean isMultipleChoice = Boolean.parseBoolean(parts[4]);

                        Question question;

                        if (isMultipleChoice && parts.length > 5) {
                            String[] optionParts = parts[5].split("\\^\\^\\^");
                            List<String> options = new ArrayList<>();
                            for (String option : optionParts) {
                                if (!option.trim().isEmpty()) {
                                    options.add(option);
                                }
                            }
                            question = new Question(questionText, answer, options, category, explanation);
                        } else {
                            question = new Question(questionText, answer, category, explanation);
                        }

                        questions.add(question);
                    }
                }
            }
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_quiz_mode, container, false);

        initViews(view);
        displayNextQuestion();
        setupClickListeners();

        return view;
    }

    private void initViews(View view) {
        questionText = view.findViewById(R.id.question_text);
        progressText = view.findViewById(R.id.progress_text);
        categoryTitle = view.findViewById(R.id.category_title);
        multipleChoiceGroup = view.findViewById(R.id.multiple_choice_group);
        textAnswerInput = view.findViewById(R.id.text_answer_input);
        submitButton = view.findViewById(R.id.submit_button);
        nextButton = view.findViewById(R.id.next_button);
        progressBar = view.findViewById(R.id.progress_bar);
        feedbackCard = view.findViewById(R.id.feedback_card);
        feedbackText = view.findViewById(R.id.feedback_text);

        categoryTitle.setText(categoryName);
        progressBar.setMax(questions.size());
    }

    private void displayNextQuestion() {
        if (currentQuestionIndex >= questions.size()) {
            showFinalScore();
            return;
        }

        currentQuestion = questions.get(currentQuestionIndex);
        updateProgress();

        questionText.setText(currentQuestion.getQuestion());

        // Setup UI based on question type
        if (currentQuestion.isMultipleChoice()) {
            setupMultipleChoiceQuestion();
        } else {
            setupTextInputQuestion();
        }

        feedbackCard.setVisibility(View.GONE);
        submitButton.setVisibility(View.VISIBLE);
        nextButton.setVisibility(View.GONE);
    }

    private void setupMultipleChoiceQuestion() {
        multipleChoiceGroup.setVisibility(View.VISIBLE);
        textAnswerInput.setVisibility(View.GONE);

        multipleChoiceGroup.removeAllViews();

        List<String> options = currentQuestion.getOptions();
        if (options != null) {
            for (int i = 0; i < options.size(); i++) {
                RadioButton radioButton = new RadioButton(getContext());
                radioButton.setText(options.get(i));
                radioButton.setId(i);
                radioButton.setTextSize(16);
                radioButton.setPadding(16, 16, 16, 16);
                multipleChoiceGroup.addView(radioButton);
            }
        }
    }

    private void setupTextInputQuestion() {
        multipleChoiceGroup.setVisibility(View.GONE);
        textAnswerInput.setVisibility(View.VISIBLE);
        textAnswerInput.setText("");
    }

    private void updateProgress() {
        progressText.setText(String.format("Question %d of %d",
                currentQuestionIndex + 1, questions.size()));
        progressBar.setProgress(currentQuestionIndex + 1);
    }

    private void setupClickListeners() {
        submitButton.setOnClickListener(v -> {
            String userAnswer = getUserAnswer();
            if (!userAnswer.isEmpty()) {
                submitAnswer(userAnswer);
            } else {
                Toast.makeText(getContext(), "Please provide an answer", Toast.LENGTH_SHORT).show();
            }
        });

        nextButton.setOnClickListener(v -> {
            currentQuestionIndex++;
            displayNextQuestion();
        });
    }

    private String getUserAnswer() {
        if (currentQuestion.isMultipleChoice()) {
            int selectedId = multipleChoiceGroup.getCheckedRadioButtonId();
            if (selectedId != -1) {
                RadioButton selectedRadio = multipleChoiceGroup.findViewById(selectedId);
                return selectedRadio.getText().toString();
            }
        } else {
            return textAnswerInput.getText().toString().trim();
        }
        return "";
    }

    private void submitAnswer(String userAnswer) {
        boolean isCorrect = currentQuestion.checkAnswer(userAnswer);

        if (isCorrect) {
            correctAnswers++;
            showFeedback("Correct! 🎉", currentQuestion.getExplanation(), true);
        } else {
            showFeedback("Incorrect 😞",
                    "Correct answer: " + currentQuestion.getAnswer() + "\n\n" +
                            currentQuestion.getExplanation(), false);
        }

        // Update progress in SharedPreferences
        ProgressTracker.updateQuizProgress(getContext(), categoryName, isCorrect);
    }

    private void showFeedback(String title, String explanation, boolean isCorrect) {
        feedbackText.setText(title + "\n\n" + explanation);
        feedbackCard.setCardBackgroundColor(getResources().getColor(
                isCorrect ? R.color.success_color : R.color.error_color));

        feedbackCard.setVisibility(View.VISIBLE);
        feedbackCard.setAlpha(0f);
        ObjectAnimator.ofFloat(feedbackCard, "alpha", 0f, 1f)
                .setDuration(300)
                .start();

        submitButton.setVisibility(View.GONE);
        nextButton.setVisibility(View.VISIBLE);
    }

    private void showFinalScore() {
        ScoreFragment scoreFragment = ScoreFragment.newInstance(correctAnswers, questions.size(), categoryName);

        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, scoreFragment)
                .addToBackStack(null)
                .commit();
    }
}
