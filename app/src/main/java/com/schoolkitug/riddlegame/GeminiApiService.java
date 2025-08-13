package com.schoolkitug.riddlegame;
import android.content.Context;
import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GeminiApiService {
    private static final String TAG = "GeminiApiService";
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent";

    // Replace with your actual Gemini API key
    private static final String API_KEY = "AIzaSyDtfE2ioiBqlzqcsKizPex0jSFTGw_WRas";

    private ExecutorService executor;

    public interface QuestionGenerationListener {
        void onQuestionsGenerated(List<Question> questions);
        void onError(String error);
    }

    public GeminiApiService() {
        executor = Executors.newSingleThreadExecutor();
    }

    public void generateQuestionsForCategory(String category, int questionCount, QuestionGenerationListener listener) {
        executor.execute(() -> {
            try {
                String prompt = createPromptForCategory(category, questionCount);
                String response = callGeminiAPI(prompt);
                List<Question> questions = parseQuestionsFromResponse(response, category);

                // Ensure we have the right number of questions
                while (questions.size() < questionCount && questions.size() < 10) {
                    // If we don't have enough questions, generate more
                    String additionalResponse = callGeminiAPI(prompt);
                    List<Question> additionalQuestions = parseQuestionsFromResponse(additionalResponse, category);
                    questions.addAll(additionalQuestions);
                }

                // Trim to exact count
                if (questions.size() > questionCount) {
                    questions = questions.subList(0, questionCount);
                }

                listener.onQuestionsGenerated(questions);

            } catch (Exception e) {
                Log.e(TAG, "Error generating questions", e);
                listener.onError("Failed to generate questions: " + e.getMessage());
            }
        });
    }

    private String createPromptForCategory(String category, int questionCount) {
        String basePrompt = "Generate " + questionCount + " challenging " + category.toLowerCase() +
                " questions in JSON format. Each question should have:\n" +
                "- question: the question text\n" +
                "- answer: the correct answer\n" +
                "- explanation: detailed explanation of the answer\n" +
                "- type: either 'text' for text input or 'multiple_choice'\n" +
                "- options: array of 4 options (only for multiple_choice type)\n\n";

        String specificInstructions = "";

        switch (category) {
            case "Logic Puzzles":
                specificInstructions = "Focus on logical reasoning, deduction puzzles, lateral thinking problems, and brain teasers that require step-by-step logical analysis.";
                break;
            case "Math Riddles":
                specificInstructions = "Create mathematical puzzles, number sequences, arithmetic riddles, and problems involving mathematical concepts. Mix both calculation-based and conceptual math questions.";
                break;
            case "Word Puzzles":
                specificInstructions = "Generate wordplay puzzles, anagrams, vocabulary challenges, spelling tricks, and language-based brain teasers.";
                break;
            case "Pattern Recognition":
                specificInstructions = "Create sequence puzzles, visual patterns, number sequences, letter patterns, and logical progression challenges.";
                break;
        }

        return basePrompt + specificInstructions +
                "\n\nReturn ONLY a valid JSON array with this exact structure:\n" +
                "[\n" +
                "  {\n" +
                "    \"question\": \"What is 2+2?\",\n" +
                "    \"answer\": \"4\",\n" +
                "    \"explanation\": \"2 plus 2 equals 4\",\n" +
                "    \"type\": \"multiple_choice\",\n" +
                "    \"options\": [\"4\", \"3\", \"5\", \"6\"]\n" +
                "  }\n" +
                "]\n\n" +
                "Make questions moderately challenging but solvable. Ensure answers are clear and unambiguous.";
    }

    private String callGeminiAPI(String prompt) throws IOException {
        URL url = new URL(API_URL + "?key=" + API_KEY);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        // Create request body
        JSONObject requestBody = new JSONObject();
        try {
            JSONArray contents = new JSONArray();
            JSONObject content = new JSONObject();
            JSONArray parts = new JSONArray();
            JSONObject part = new JSONObject();

            part.put("text", prompt);
            parts.put(part);
            content.put("parts", parts);
            contents.put(content);
            requestBody.put("contents", contents);

        } catch (JSONException e) {
            throw new IOException("Failed to create request body", e);
        }

        // Send request
        try (OutputStreamWriter writer = new OutputStreamWriter(conn.getOutputStream())) {
            writer.write(requestBody.toString());
            writer.flush();
        }

        // Read response
        int responseCode = conn.getResponseCode();
        if (responseCode != HttpURLConnection.HTTP_OK) {
            throw new IOException("HTTP error code: " + responseCode);
        }

        StringBuilder response = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
        }

        return extractTextFromGeminiResponse(response.toString());
    }

    private String extractTextFromGeminiResponse(String response) throws IOException {
        try {
            JSONObject jsonResponse = new JSONObject(response);
            JSONArray candidates = jsonResponse.getJSONArray("candidates");
            JSONObject firstCandidate = candidates.getJSONObject(0);
            JSONObject content = firstCandidate.getJSONObject("content");
            JSONArray parts = content.getJSONArray("parts");
            JSONObject firstPart = parts.getJSONObject(0);
            return firstPart.getString("text");
        } catch (JSONException e) {
            throw new IOException("Failed to parse Gemini response", e);
        }
    }

    private List<Question> parseQuestionsFromResponse(String response, String category) {
        List<Question> questions = new ArrayList<>();

        try {
            // Clean the response - remove markdown formatting if present
            String cleanResponse = response.trim();
            if (cleanResponse.startsWith("```json")) {
                cleanResponse = cleanResponse.substring(7);
            }
            if (cleanResponse.endsWith("```")) {
                cleanResponse = cleanResponse.substring(0, cleanResponse.length() - 3);
            }
            cleanResponse = cleanResponse.trim();

            JSONArray jsonArray = new JSONArray(cleanResponse);

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject questionObj = jsonArray.getJSONObject(i);

                String questionText = questionObj.getString("question");
                String answer = questionObj.getString("answer");
                String explanation = questionObj.getString("explanation");
                String type = questionObj.optString("type", "text");

                Question question;

                if ("multiple_choice".equals(type) && questionObj.has("options")) {
                    JSONArray optionsArray = questionObj.getJSONArray("options");
                    List<String> options = new ArrayList<>();
                    for (int j = 0; j < optionsArray.length(); j++) {
                        options.add(optionsArray.getString(j));
                    }
                    question = new Question(questionText, answer, options, category, explanation);
                } else {
                    question = new Question(questionText, answer, category, explanation);
                }

                questions.add(question);
            }

        } catch (JSONException e) {
            Log.e(TAG, "Failed to parse questions from response: " + response, e);
        }

        return questions;
    }

    public void shutdown() {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
        }
    }
}

