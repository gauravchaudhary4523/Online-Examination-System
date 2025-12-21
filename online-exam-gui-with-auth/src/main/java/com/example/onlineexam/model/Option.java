package com.example.onlineexam.model;
public class Option {
    private long id;
    private long questionId;
    private String text;
    private boolean correct;

    public Option() {}
    public Option(String text, boolean correct){ this.text = text; this.correct = correct; }
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getQuestionId() { return questionId; }
    public void setQuestionId(long questionId) { this.questionId = questionId; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public boolean isCorrect() { return correct; }
    public void setCorrect(boolean correct) { this.correct = correct; }
}
