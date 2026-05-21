package com.giftgenius.app.models;

import com.google.gson.annotations.SerializedName;
import java.util.Map;

public class GenerateResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("answer")
    private String answer;

    @SerializedName("params")
    private Map<String, Object> params;

    @SerializedName("session_id")
    private String sessionId;

    @SerializedName("timestamp")
    private String timestamp;

    public boolean isSuccess() { return success; }
    public String getAnswer() { return answer; }
    public Map<String, Object> getParams() { return params; }
    public String getSessionId() { return sessionId; }
    public String getTimestamp() { return timestamp; }
}