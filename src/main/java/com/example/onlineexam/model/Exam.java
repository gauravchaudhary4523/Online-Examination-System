package com.example.onlineexam.model;
import java.util.ArrayList;
import java.util.List;

public class Exam {
    private long id;
    private String title;
    private long subjectId;
    private String subjectName;
    private int durationMinutes = 60;  // default 60 minutes
    private List<Question> questions = new ArrayList<>();

    public Exam() {}
    public Exam(String title) { this.title = title; }
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public long getSubjectId(){ return subjectId; }
    public void setSubjectId(long subjectId){ this.subjectId = subjectId; }
    public String getSubjectName(){ return subjectName; }
    public void setSubjectName(String subjectName){ this.subjectName = subjectName; }
    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
    public List<Question> getQuestions() { return questions; }
    public void setQuestions(List<Question> questions) { this.questions = questions; }
    @Override public String toString(){ return title + (subjectName!=null? " ("+subjectName+")":""); }
}
