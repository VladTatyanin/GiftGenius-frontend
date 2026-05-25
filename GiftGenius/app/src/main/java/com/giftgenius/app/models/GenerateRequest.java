package com.giftgenius.app.models;

import com.google.gson.annotations.SerializedName;

public class GenerateRequest {
    @SerializedName("question")
    private String question;

    @SerializedName("session_id")
    private String sessionId;

    public GenerateRequest(String recipient, String occasion, String interests, String budget) {
        this.question = String.format("что подарить %s на %s с бюджетом %s рублей, интересы: %s",
                recipient, occasion, budget, interests);
        this.sessionId = "android_" + System.currentTimeMillis();
    }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
}