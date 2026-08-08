package com.chatbot.nlp;

import java.util.*;

/**
 * Lightweight Natural Language Processing utilities used to normalize
 * raw user input before it is compared against the FAQ knowledge base:
 *   1. Lower-casing
 *   2. Punctuation / special-character stripping
 *   3. Tokenization
 *   4. Stop-word removal
 *   5. Simple suffix-stripping stemmer (Porter-style, simplified)
 *
 * No external NLP library is required, so the project builds with
 * zero extra dependencies beyond the JDBC driver and JSON library.
 */
public class NLPProcessor {

    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "a", "an", "the", "is", "are", "was", "were", "am", "i", "you", "he", "she",
            "it", "we", "they", "to", "of", "in", "on", "at", "for", "with", "about",
            "do", "does", "did", "can", "could", "would", "should", "will", "shall",
            "and", "or", "but", "if", "then", "so", "than", "that", "this", "these",
            "those", "my", "your", "his", "her", "its", "our", "their", "me", "him",
            "us", "them", "please", "kindly", "just", "there", "here", "be", "been",
            "being", "have", "has", "had", "not", "no", "yes"
    ));

    /**
     * Cleans, tokenizes, removes stop-words and stems the given text.
     * Returns the resulting set of significant tokens.
     */
    public Set<String> processToTokens(String text) {
        if (text == null || text.trim().isEmpty()) {
            return Collections.emptySet();
        }

        String cleaned = text.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();

        String[] rawTokens = cleaned.split(" ");
        Set<String> result = new LinkedHashSet<>();

        for (String token : rawTokens) {
            if (token.isEmpty() || STOP_WORDS.contains(token)) {
                continue;
            }
            result.add(stem(token));
        }
        return result;
    }

    /**
     * Very small suffix-stripping stemmer. It is not linguistically perfect
     * (unlike full Porter stemming) but is enough to unify common word
     * variants such as "running"/"run", "prices"/"price", "helped"/"help".
     */
    public String stem(String word) {
        if (word.length() <= 3) return word;

        if (word.endsWith("ies") && word.length() > 4) {
            return word.substring(0, word.length() - 3) + "y";
        }
        if (word.endsWith("ing") && word.length() > 5) {
            return collapseDoubleConsonant(word.substring(0, word.length() - 3));
        }
        if (word.endsWith("ed") && word.length() > 4) {
            return collapseDoubleConsonant(word.substring(0, word.length() - 2));
        }
        if (word.endsWith("es") && word.length() > 4) {
            return word.substring(0, word.length() - 2);
        }
        if (word.endsWith("s") && !word.endsWith("ss") && word.length() > 3) {
            return word.substring(0, word.length() - 1);
        }
        if (word.endsWith("ly") && word.length() > 4) {
            return word.substring(0, word.length() - 2);
        }
        return word;
    }

    /**
     * After stripping a suffix like "ing"/"ed", words with a doubled final
     * consonant (e.g. "shipp" from "shipping", "runn" from "running") need
     * one more letter removed to reach the true root ("ship", "run") so it
     * matches other forms of the same word (e.g. the plain word "ship"
     * typed by a user, or listed as an FAQ keyword). Mirrors the standard
     * Porter-stemmer CVC double-consonant rule.
     */
    private String collapseDoubleConsonant(String word) {
        int len = word.length();
        if (len < 4) return word;

        char last = word.charAt(len - 1);
        char secondLast = word.charAt(len - 2);

        boolean isDoubled = last == secondLast && !isVowel(last);
        if (isDoubled) {
            return word.substring(0, len - 1);
        }
        return word;
    }

    private boolean isVowel(char c) {
        return c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u';
    }

    /** Convenience: normalizes a raw comma separated keyword string into a token set. */
    public Set<String> processKeywordString(String keywordCsv) {
        if (keywordCsv == null) return Collections.emptySet();
        Set<String> tokens = new LinkedHashSet<>();
        for (String kw : keywordCsv.split(",")) {
            tokens.addAll(processToTokens(kw));
        }
        return tokens;
    }
}
