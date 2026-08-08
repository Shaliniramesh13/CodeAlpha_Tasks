package com.chatbot.db;

import com.chatbot.model.FAQ;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all database access for the "faqs" table (the bot's
 * trainable knowledge base).
 */
public class FAQRepository {

    /** Fetch every FAQ row - used by the matcher to score against the incoming message. */
    public List<FAQ> getAllFAQs() {
        List<FAQ> faqs = new ArrayList<>();
        String sql = "SELECT id, question, keywords, answer, category FROM faqs";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                faqs.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("[FAQRepository] Error fetching FAQs: " + e.getMessage());
        }
        return faqs;
    }

    public FAQ getById(int id) {
        String sql = "SELECT id, question, keywords, answer, category FROM faqs WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[FAQRepository] Error fetching FAQ by id: " + e.getMessage());
        }
        return null;
    }

    /** "Train" the bot by inserting a new question/answer pair. */
    public boolean addFAQ(FAQ faq) {
        String sql = "INSERT INTO faqs (question, keywords, answer, category) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, faq.getQuestion());
            stmt.setString(2, faq.getKeywords());
            stmt.setString(3, faq.getAnswer());
            stmt.setString(4, faq.getCategory());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[FAQRepository] Error adding FAQ: " + e.getMessage());
            return false;
        }
    }

    public boolean updateFAQ(FAQ faq) {
        String sql = "UPDATE faqs SET question = ?, keywords = ?, answer = ?, category = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, faq.getQuestion());
            stmt.setString(2, faq.getKeywords());
            stmt.setString(3, faq.getAnswer());
            stmt.setString(4, faq.getCategory());
            stmt.setInt(5, faq.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[FAQRepository] Error updating FAQ: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteFAQ(int id) {
        String sql = "DELETE FROM faqs WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[FAQRepository] Error deleting FAQ: " + e.getMessage());
            return false;
        }
    }

    private FAQ mapRow(ResultSet rs) throws SQLException {
        return new FAQ(
                rs.getInt("id"),
                rs.getString("question"),
                rs.getString("keywords"),
                rs.getString("answer"),
                rs.getString("category")
        );
    }
}
