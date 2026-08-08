package com.chatbot.model;

/**
 * Represents a single FAQ / knowledge-base entry stored in MySQL.
 * "keywords" is a comma separated list of extra trigger words used
 * by the NLP matcher in addition to the question text itself.
 */
public class FAQ {

    private int id;
    private String question;
    private String keywords;
    private String answer;
    private String category;

    public FAQ() {
    }

    public FAQ(int id, String question, String keywords, String answer, String category) {
        this.id = id;
        this.question = question;
        this.keywords = keywords;
        this.answer = answer;
        this.category = category;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getKeywords() {
        return keywords;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    @Override
    public String toString() {
        return "FAQ{id=" + id + ", question='" + question + "', category='" + category + "'}";
    }
}
