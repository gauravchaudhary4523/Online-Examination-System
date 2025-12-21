package com.example.onlineexam.model;

import java.time.LocalDateTime;

public class Score {
    private long id;
    private long userId;
    private long examId;
    private int score;
    private int totalPoints;
    private LocalDateTime attemptDate;
    private String examTitle;

    public Score() {}

    public Score(long userId, long examId, int score, int totalPoints) {
        this.userId = userId;
        this.examId = examId;
        this.score = score;
        this.totalPoints = totalPoints;
        this.attemptDate = LocalDateTime.now();
    }

    // Getters and Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getExamId() {
        return examId;
    }

    public void setExamId(long examId) {
        this.examId = examId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(int totalPoints) {
        this.totalPoints = totalPoints;
    }

    public LocalDateTime getAttemptDate() {
        return attemptDate;
    }

    public void setAttemptDate(LocalDateTime attemptDate) {
        this.attemptDate = attemptDate;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public void setExamTitle(String examTitle) {
        this.examTitle = examTitle;
    }

    public double getPercentage() {
        if (totalPoints == 0) return 0;
        return (double) score / totalPoints * 100;
    }

    @Override
    public String toString() {
        return examTitle + " - " + score + "/" + totalPoints + " (" + String.format("%.1f", getPercentage()) + "%)";
    }
}
