package com.example.quizmaster.model;

import org.json.JSONArray;
import org.json.JSONException;
import java.util.ArrayList;
import java.util.List;

public class Question {
    private int id;
    private String content;
    private List<String> options;
    private List<Integer> correctIndices; // 0-based index
    private boolean isHistory; // true = 历史题库, false = 本次题库

    public Question(int id, String content, List<String> options, List<Integer> correctIndices, boolean isHistory) {
        this.id = id;
        this.content = content;
        this.options = options;
        this.correctIndices = correctIndices;
        this.isHistory = isHistory;
    }

    // Getters and Setters
    public int getId() { return id; }
    public String getContent() { return content; }
    public List<String> getOptions() { return options; }
    public List<Integer> getCorrectIndices() { return correctIndices; }
    public boolean isHistory() { return isHistory; }
    public void setHistory(boolean history) { isHistory = history; }

    // Helper to convert List to JSON String for DB
    public static String listToJson(List<?> list) {
        return new JSONArray(list).toString();
    }

    // Helper to convert JSON String to List
    public static List<String> jsonToStringList(String json) {
        List<String> list = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) list.add(array.getString(i));
        } catch (JSONException e) { e.printStackTrace(); }
        return list;
    }

    public static List<Integer> jsonToIntList(String json) {
        List<Integer> list = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) list.add(array.getInt(i));
        } catch (JSONException e) { e.printStackTrace(); }
        return list;
    }
}