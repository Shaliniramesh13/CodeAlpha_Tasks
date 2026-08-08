-- ==================================================================
-- AI Chatbot - MySQL Database Schema
-- ==================================================================

CREATE DATABASE IF NOT EXISTS chatbot_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE chatbot_db;

-- ------------------------------------------------------------------
-- faqs: the bot's trainable knowledge base
-- ------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS faqs (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    question    VARCHAR(500) NOT NULL,
    keywords    VARCHAR(500) DEFAULT NULL COMMENT 'comma separated trigger words',
    answer      TEXT NOT NULL,
    category    VARCHAR(100) DEFAULT 'General',
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category)
) ENGINE=InnoDB;

-- ------------------------------------------------------------------
-- chat_logs: full conversation history, used for review & retraining
-- ------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS chat_logs (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    session_id      VARCHAR(100) NOT NULL,
    user_message    TEXT NOT NULL,
    bot_response    TEXT NOT NULL,
    confidence      DECIMAL(4,3) DEFAULT 0.000,
    matched_faq_id  INT DEFAULT NULL,
    match_type      VARCHAR(30) DEFAULT NULL COMMENT 'RULE_BASED, FAQ_MATCH, FALLBACK, EMPTY',
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_session (session_id),
    INDEX idx_match_type (match_type),
    CONSTRAINT fk_matched_faq FOREIGN KEY (matched_faq_id) REFERENCES faqs(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ------------------------------------------------------------------
-- feedback: optional thumbs-up/down on bot answers, for future tuning
-- ------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS feedback (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    chat_log_id  INT NOT NULL,
    is_helpful   BOOLEAN NOT NULL,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_chat_log FOREIGN KEY (chat_log_id) REFERENCES chat_logs(id) ON DELETE CASCADE
) ENGINE=InnoDB;
