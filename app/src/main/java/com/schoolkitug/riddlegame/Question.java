package com.schoolkitug.riddlegame;


import java.util.List;

public class Question {
    private String question;
    private String answer;
    private List<String> options; // For multiple choice
    private String explanation;
    private String category;        // ← This field was missing
    private boolean isMultipleChoice;

    // Constructor for text input questions
    public Question(String question, String answer, String category, String explanation) {
        this.question = question;
        this.answer = answer;
        this.category = category;      // ← Make sure to set the category
        this.explanation = explanation;
        this.isMultipleChoice = false;
    }

    // Constructor for multiple choice questions
    public Question(String question, String answer, List<String> options, String category, String explanation) {
        this.question = question;
        this.answer = answer;
        this.options = options;
        this.category = category;      // ← Make sure to set the category
        this.explanation = explanation;
        this.isMultipleChoice = true;
    }

    public boolean checkAnswer(String userAnswer) {
        return answer.equalsIgnoreCase(userAnswer.trim());
    }

    // Getters - ALL of these are needed
    public String getQuestion() { return question; }
    public String getAnswer() { return answer; }
    public List<String> getOptions() { return options; }
    public String getExplanation() { return explanation; }
    public String getCategory() { return category; }    // ← This method was missing!
    public boolean isMultipleChoice() { return isMultipleChoice; }
}