package com.schoolkitug.riddlegame;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DailyQuestionManager {
    private static final String TAG = "DailyQuestionManager";
    private static final String PREFS_NAME = "daily_questions";
    private static final String KEY_LAST_UPDATE_DATE = "last_update_date";
    private static final String KEY_QUESTIONS_PREFIX = "questions_";

    private Context context;
    private GeminiApiService geminiService;
    private SharedPreferences prefs;

    public interface DailyQuestionsListener {
        void onQuestionsReady(List<Question> questions);
        void onError(String error);
    }

    public DailyQuestionManager(Context context) {
        this.context = context;
        this.geminiService = new GeminiApiService();
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void getQuestionsForCategory(String category, DailyQuestionsListener listener) {
        String today = getCurrentDateString();
        String lastUpdateDate = prefs.getString(KEY_LAST_UPDATE_DATE, "");

        // Check if we have cached questions for today
        if (today.equals(lastUpdateDate)) {
            List<Question> cachedQuestions = getCachedQuestions(category);
            if (!cachedQuestions.isEmpty()) {
                Log.d(TAG, "Using cached questions for " + category);
                listener.onQuestionsReady(cachedQuestions);
                return;
            }
        }

        // Generate new questions for today
        Log.d(TAG, "Generating new questions for " + category);
        generateAndCacheQuestions(category, today, listener);
    }

    private void generateAndCacheQuestions(String category, String date, DailyQuestionsListener listener) {
        int questionCount = getQuestionCountForCategory(category);

        geminiService.generateQuestionsForCategory(category, questionCount, new GeminiApiService.QuestionGenerationListener() {
            @Override
            public void onQuestionsGenerated(List<Question> questions) {
                // Cache the questions
                cacheQuestions(category, questions);

                // Update last update date
                prefs.edit().putString(KEY_LAST_UPDATE_DATE, date).apply();

                Log.d(TAG, "Generated and cached " + questions.size() + " questions for " + category);
                listener.onQuestionsReady(questions);
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Error generating questions: " + error);

                // Fallback to cached questions from previous days if available
                List<Question> fallbackQuestions = getCachedQuestions(category);
                if (!fallbackQuestions.isEmpty()) {
                    Log.d(TAG, "Using fallback cached questions for " + category);
                    listener.onQuestionsReady(fallbackQuestions);
                } else {
                    // Use default static questions as last resort
                    List<Question> staticQuestions = getStaticFallbackQuestions(category);
                    listener.onQuestionsReady(staticQuestions);
                }
            }
        });
    }

    private void cacheQuestions(String category, List<Question> questions) {
        try {
            JSONArray jsonArray = new JSONArray();

            for (Question question : questions) {
                JSONObject questionObj = new JSONObject();
                questionObj.put("question", question.getQuestion());
                questionObj.put("answer", question.getAnswer());
                questionObj.put("explanation", question.getExplanation());
                questionObj.put("category", question.getCategory());
                questionObj.put("isMultipleChoice", question.isMultipleChoice());

                if (question.isMultipleChoice() && question.getOptions() != null) {
                    JSONArray optionsArray = new JSONArray();
                    for (String option : question.getOptions()) {
                        optionsArray.put(option);
                    }
                    questionObj.put("options", optionsArray);
                }

                jsonArray.put(questionObj);
            }

            prefs.edit().putString(KEY_QUESTIONS_PREFIX + category, jsonArray.toString()).apply();

        } catch (JSONException e) {
            Log.e(TAG, "Error caching questions", e);
        }
    }

    private List<Question> getCachedQuestions(String category) {
        List<Question> questions = new ArrayList<>();
        String cachedData = prefs.getString(KEY_QUESTIONS_PREFIX + category, "");

        if (!cachedData.isEmpty()) {
            try {
                JSONArray jsonArray = new JSONArray(cachedData);

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject questionObj = jsonArray.getJSONObject(i);

                    String questionText = questionObj.getString("question");
                    String answer = questionObj.getString("answer");
                    String explanation = questionObj.getString("explanation");
                    String questionCategory = questionObj.getString("category");
                    boolean isMultipleChoice = questionObj.getBoolean("isMultipleChoice");

                    Question question;

                    if (isMultipleChoice && questionObj.has("options")) {
                        JSONArray optionsArray = questionObj.getJSONArray("options");
                        List<String> options = new ArrayList<>();
                        for (int j = 0; j < optionsArray.length(); j++) {
                            options.add(optionsArray.getString(j));
                        }
                        question = new Question(questionText, answer, options, questionCategory, explanation);
                    } else {
                        question = new Question(questionText, answer, questionCategory, explanation);
                    }

                    questions.add(question);
                }

            } catch (JSONException e) {
                Log.e(TAG, "Error parsing cached questions", e);
            }
        }

        return questions;
    }

    private String getCurrentDateString() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(new Date());
    }

    private int getQuestionCountForCategory(String category) {
        switch (category) {
            case "Logic Puzzles": return 6;
            case "Math Riddles": return 4;
            case "Word Puzzles": return 5;
            case "Pattern Recognition": return 3;
            default: return 5;
        }
    }

    // Fallback static questions in case API fails
    private List<Question> getStaticFallbackQuestions(String category) {
        List<Question> questions = new ArrayList<>();

        switch (category) {
            case "Logic Puzzles":
                questions.add(new Question(
                        "If you have me, you want to share me. If you share me, you haven't got me. What am I?",
                        "A secret",
                        category,
                        "A secret loses its nature when shared."
                ));
                questions.add(new Question(
                        "What gets bigger the more you take away from it?",
                        "A hole",
                        category,
                        "The more you dig, the bigger the hole becomes."
                ));
                break;

            case "Math Riddles":
                questions.add(new Question(
                        "I am an odd number. Take away a letter and I become even. What am I?",
                        "Seven",
                        category,
                        "Remove 's' from seven to get even."
                ));
                break;

            case "Word Puzzles":
                questions.add(new Question(
                        "What word becomes shorter when you add two letters to it?",
                        "Short",
                        category,
                        "Short becomes shorter when you add 'er'."
                ));
                break;

            case "Pattern Recognition":
                questions.add(new Question(
                        "Complete: 1, 1, 2, 3, 5, 8, ?",
                        "13",
                        category,
                        "Fibonacci sequence: each number is sum of previous two."
                ));
                break;
        }

        return questions;
    }

    public void clearCache() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove(KEY_LAST_UPDATE_DATE);

        String[] categories = {"Logic Puzzles", "Math Riddles", "Word Puzzles", "Pattern Recognition"};
        for (String category : categories) {
            editor.remove(KEY_QUESTIONS_PREFIX + category);
        }

        editor.apply();
    }

    public void shutdown() {
        if (geminiService != null) {
            geminiService.shutdown();
        }
    }
}
