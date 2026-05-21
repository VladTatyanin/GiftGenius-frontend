package com.giftgenius.app.models;

import com.google.gson.annotations.SerializedName;

public class GenerateRequest {
    @SerializedName("question")
    private String question;

    @SerializedName("session_id")
    private String sessionId;

    public GenerateRequest(String question, String sessionId) {
        this.question = question;
        this.sessionId = sessionId;
    }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
}