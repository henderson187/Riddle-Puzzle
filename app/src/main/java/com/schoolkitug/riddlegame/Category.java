package com.schoolkitug.riddlegame;

public class Category {
    private String name;
    private String description;
    private int iconResource;
    private int questionCount;

    public Category(String name, String description, int iconResource, int questionCount) {
        this.name = name;
        this.description = description;
        this.iconResource = iconResource;
        this.questionCount = questionCount;
    }

    // Getters
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getIconResource() { return iconResource; }
    public int getQuestionCount() { return questionCount; }
}