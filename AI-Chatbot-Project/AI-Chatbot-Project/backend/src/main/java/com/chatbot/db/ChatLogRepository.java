package com.chatbot.db;

import com.chatbot.model.ChatLog;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Persists every chat interaction to the "chat_logs" table.
 * This history is what lets an admin later review unanswered /
 * low-confidence questions and turn them into new FAQ entries -
 * effectively how the bot gets "retrained" over time.
 */
public class ChatLogRepository {

    public void logInteraction(ChatLog log) {
        String sql = "INSERT INTO chat_logs (session_id, user_message, bot_response, confidence, matched_faq_id, match_type) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, log.getSessionId());
            stmt.setString(2, log.getUserMessage());
            stmt.setString(3, log.getBotResponse());
            stmt.setDouble(4, log.getConfidence());
            if (log.getMatchedFaqId() != null) {
                stmt.setInt(5, log.getMatchedFaqId());
            } else {
                stmt.setNull(5, Types.INTEGER);
            }
            stmt.setString(6, log.getMatchType());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[ChatLogRepository] Error logging interaction: " + e.getMessage());
        }
    }

    /** Returns recent messages the bot could NOT confidently answer - candidates for new training data. */
    public List<ChatLog> getUnansweredQuestions(int limit) {
        List<ChatLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM chat_logs WHERE match_type = 'FALLBACK' ORDER BY id DESC LIMIT ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ChatLog log = new ChatLog();
                    log.setId(rs.getInt("id"));
                    log.setSessionId(rs.getString("session_id"));
                    log.setUserMessage(rs.getString("user_message"));
                    log.setBotResponse(rs.getString("bot_response"));
                    log.setConfidence(rs.getDouble("confidence"));
                    log.setMatchType(rs.getString("match_type"));
                    logs.add(log);
                }
            }
        } catch (SQLException e) {
            System.err.println("[ChatLogRepository] Error fetching unanswered questions: " + e.getMessage());
        }
        return logs;
    }
}
