package com.chatbot.service;

import com.chatbot.config.AppConfig;
import com.chatbot.db.ChatLogRepository;
import com.chatbot.db.FAQRepository;
import com.chatbot.model.ChatLog;
import com.chatbot.model.FAQ;
import com.chatbot.nlp.IntentMatcher;
import com.chatbot.nlp.NLPProcessor;

import java.util.*;

/**
 * The chatbot's "brain". Combines three response strategies, in order:
 *
 *   1. RULE-BASED   - instant replies for greetings/small-talk (fast path,
 *                     no DB hit needed)
 *   2. FAQ MATCHING - NLP + similarity scoring against the trained
 *                     knowledge base stored in MySQL
 *   3. FALLBACK     - polite "I didn't understand" reply when confidence
 *                     is below the configured threshold; the question is
 *                     still logged so it can be used to train the bot later
 *
 * Every turn is persisted via ChatLogRepository regardless of which
 * strategy answered it.
 */
public class ChatbotService {

    private final NLPProcessor nlpProcessor = new NLPProcessor();
    private final IntentMatcher intentMatcher = new IntentMatcher(nlpProcessor);
    private final FAQRepository faqRepository = new FAQRepository();
    private final ChatLogRepository chatLogRepository = new ChatLogRepository();
    private final double confidenceThreshold = AppConfig.getInstance().getConfidenceThreshold();

    // --- Rule-based quick replies -------------------------------------------------
    private static final Map<String, String> GREETING_RULES = new LinkedHashMap<>();
    static {
        GREETING_RULES.put("hello|hi|hey|greetings|good morning|good afternoon|good evening",
                "Hello! 👋 I'm your AI assistant. How can I help you today?");
        GREETING_RULES.put("bye|goodbye|see you|farewell",
                "Goodbye! 😊 Feel free to come back if you have more questions.");
        GREETING_RULES.put("thanks|thank you|thx|appreciate it",
                "You're very welcome! Is there anything else I can help with?");
        GREETING_RULES.put("who are you|what are you",
                "I'm an AI-powered chatbot built in Java. I use NLP and a trained FAQ knowledge base to answer your questions!");
        GREETING_RULES.put("how are you",
                "I'm just a bunch of Java code, but I'm running great! How can I assist you?");
    }

    public static class ChatResult {
        public final String response;
        public final double confidence;
        public final String matchType;
        public final Integer matchedFaqId;

        public ChatResult(String response, double confidence, String matchType, Integer matchedFaqId) {
            this.response = response;
            this.confidence = confidence;
            this.matchType = matchType;
            this.matchedFaqId = matchedFaqId;
        }
    }

    /**
     * Main entry point: takes the raw user message, returns a ChatResult,
     * and logs the interaction to the database.
     */
    public ChatResult getResponse(String sessionId, String userMessage) {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            ChatResult empty = new ChatResult("Please type something so I can help you!", 0.0, "EMPTY", null);
            log(sessionId, userMessage, empty);
            return empty;
        }

        String normalized = userMessage.toLowerCase().trim();

        // 1. Rule-based fast path
        for (Map.Entry<String, String> rule : GREETING_RULES.entrySet()) {
            String[] patterns = rule.getKey().split("\\|");
            for (String pattern : patterns) {
                if (normalized.contains(pattern)) {
                    ChatResult result = new ChatResult(rule.getValue(), 1.0, "RULE_BASED", null);
                    log(sessionId, userMessage, result);
                    return result;
                }
            }
        }

        // 2. FAQ / NLP similarity matching
        Set<String> userTokens = nlpProcessor.processToTokens(userMessage);
        List<FAQ> faqs = faqRepository.getAllFAQs();
        IntentMatcher.MatchResult match = intentMatcher.findBestMatch(userTokens, faqs);

        if (match.faq != null && match.confidence >= confidenceThreshold) {
            ChatResult result = new ChatResult(match.faq.getAnswer(), match.confidence, "FAQ_MATCH", match.faq.getId());
            log(sessionId, userMessage, result);
            return result;
        }

        // 3. Fallback
        String fallback = "I'm not fully sure I understand that yet. Could you rephrase, or ask about our " +
                "products, pricing, shipping, returns, or account help?";
        ChatResult result = new ChatResult(fallback, match.confidence, "FALLBACK", null);
        log(sessionId, userMessage, result);
        return result;
    }

    private void log(String sessionId, String userMessage, ChatResult result) {
        ChatLog log = new ChatLog(sessionId, userMessage, result.response,
                result.confidence, result.matchedFaqId, result.matchType);
        chatLogRepository.logInteraction(log);
    }

    public FAQRepository getFaqRepository() {
        return faqRepository;
    }

    public ChatLogRepository getChatLogRepository() {
        return chatLogRepository;
    }
}
