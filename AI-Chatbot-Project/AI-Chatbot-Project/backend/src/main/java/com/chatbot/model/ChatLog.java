package com.chatbot.model;

/**
 * Represents one logged conversation turn. Every message the bot
 * receives (and answers) is stored so it can later be reviewed and
 * turned into new FAQ / training entries (chatbot_db.chat_logs table).
 */
public class ChatLog {

    private int id;
    private String sessionId;
    private String userMessage;
    private String botResponse;
    private double confidence;
    private Integer matchedFaqId; // nullable - null means no FAQ matched
    private String matchType;     // GREETING, RULE_BASED, FAQ_MATCH, FALLBACK

    public ChatLog() {
    }

    public ChatLog(String sessionId, String userMessage, String botResponse,
                    double confidence, Integer matchedFaqId, String matchType) {
        this.sessionId = sessionId;
        this.userMessage = userMessage;
        this.botResponse = botResponse;
        this.confidence = confidence;
        this.matchedFaqId = matchedFaqId;
        this.matchType = matchType;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getUserMessage() {
        return userMessage;
    }

    public void setUserMessage(String userMessage) {
        this.userMessage = userMessage;
    }

    public String getBotResponse() {
        return botResponse;
    }

    public void setBotResponse(String botResponse) {
        this.botResponse = botResponse;
    }

    public double getConfidence() {
        return confidence;
    }

    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }

    public Integer getMatchedFaqId() {
        return matchedFaqId;
    }

    public void setMatchedFaqId(Integer matchedFaqId) {
        this.matchedFaqId = matchedFaqId;
    }

    public String getMatchType() {
        return matchType;
    }

    public void setMatchType(String matchType) {
        this.matchType = matchType;
    }
}
