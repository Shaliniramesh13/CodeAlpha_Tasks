package com.chatbot.nlp;

import com.chatbot.model.FAQ;

import java.util.List;
import java.util.Set;

/**
 * Scores every FAQ entry against the user's (already tokenized) message
 * and returns the single best match with a confidence score in [0, 1].
 *
 * The similarity function combines:
 *   - Jaccard similarity between the user's tokens and the FAQ question's tokens
 *     (rewards close overall phrasing match)
 *   - An overlap-coefficient score against the FAQ's explicit "keywords" field
 *     (rewards hitting the topic's key terms even in a short/partial query,
 *     without being unfairly penalized by the keyword list's larger size)
 *
 * This acts as the project's lightweight machine-learning-style scoring
 * layer (bag-of-words similarity), while greetings / small talk are
 * still handled separately by fast rule-based responses.
 */
public class IntentMatcher {

    private final NLPProcessor nlpProcessor;

    // Extra weight given to keyword overlap vs. plain question-text overlap
    private static final double KEYWORD_WEIGHT = 0.6;
    private static final double QUESTION_WEIGHT = 0.4;

    public IntentMatcher(NLPProcessor nlpProcessor) {
        this.nlpProcessor = nlpProcessor;
    }

    public static class MatchResult {
        public final FAQ faq;
        public final double confidence;

        public MatchResult(FAQ faq, double confidence) {
            this.faq = faq;
            this.confidence = confidence;
        }
    }

    /**
     * Finds the best matching FAQ for the given user tokens.
     * Returns a MatchResult with faq == null if the FAQ list is empty.
     */
    public MatchResult findBestMatch(Set<String> userTokens, List<FAQ> faqs) {
        FAQ bestFaq = null;
        double bestScore = 0.0;

        for (FAQ faq : faqs) {
            Set<String> questionTokens = nlpProcessor.processToTokens(faq.getQuestion());
            Set<String> keywordTokens = nlpProcessor.processKeywordString(faq.getKeywords());

            double questionScore = jaccardSimilarity(userTokens, questionTokens);
            double keywordScore = keywordTokens.isEmpty() ? 0.0 : overlapCoefficient(userTokens, keywordTokens);

            double combined = (questionScore * QUESTION_WEIGHT) + (keywordScore * KEYWORD_WEIGHT);

            if (combined > bestScore) {
                bestScore = combined;
                bestFaq = faq;
            }
        }

        return new MatchResult(bestFaq, bestScore);
    }

    /** Jaccard similarity = |A ∩ B| / |A ∪ B| */
    private double jaccardSimilarity(Set<String> a, Set<String> b) {
        if (a.isEmpty() || b.isEmpty()) return 0.0;

        long intersection = a.stream().filter(b::contains).count();
        long unionSize = a.size() + b.size() - intersection;

        return unionSize == 0 ? 0.0 : (double) intersection / unionSize;
    }

    /**
     * Overlap coefficient = |A ∩ B| / min(|A|, |B|)
     * Unlike Jaccard, this isn't diluted by the size of the larger set, so a
     * short 2-3 word user query can still score well against a longer
     * keyword list as long as it hits the keywords that matter.
     */
    private double overlapCoefficient(Set<String> a, Set<String> b) {
        if (a.isEmpty() || b.isEmpty()) return 0.0;

        long intersection = a.stream().filter(b::contains).count();
        int minSize = Math.min(a.size(), b.size());

        return minSize == 0 ? 0.0 : (double) intersection / minSize;
    }
}
