package com.example.onlineexam.dao;

import com.example.onlineexam.db.Database;
import com.example.onlineexam.model.Score;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class ScoreDao {
    public long saveScore(Score score) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO user_scores(user_id, exam_id, score, total_points, attempt_date) VALUES(?,?,?,?,?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, score.getUserId());
            ps.setLong(2, score.getExamId());
            ps.setInt(3, score.getScore());
            ps.setInt(4, score.getTotalPoints());
            ps.setObject(5, score.getAttemptDate());
            ps.executeUpdate();
            try (ResultSet g = ps.getGeneratedKeys()) {
                if (g.next()) {
                    return g.getLong(1);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return -1;
    }

    public List<Score> getScoresByUserId(long userId) {
        List<Score> scores = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT s.id, s.user_id, s.exam_id, s.score, s.total_points, s.attempt_date, e.title " +
                     "FROM user_scores s JOIN exam e ON s.exam_id = e.id WHERE s.user_id = ? ORDER BY s.attempt_date DESC")) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Score score = new Score();
                    score.setId(rs.getLong("id"));
                    score.setUserId(rs.getLong("user_id"));
                    score.setExamId(rs.getLong("exam_id"));
                    score.setScore(rs.getInt("score"));
                    score.setTotalPoints(rs.getInt("total_points"));
                    // Parse attempt_date as string and convert to LocalDateTime
                    String dateStr = rs.getString("attempt_date");
                    if (dateStr != null) {
                        score.setAttemptDate(java.time.LocalDateTime.parse(dateStr));
                    } else {
                        score.setAttemptDate(java.time.LocalDateTime.now());
                    }
                    score.setExamTitle(rs.getString("title"));
                    scores.add(score);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return scores;
    }

    public List<Score> getScoresByExamId(long examId) {
        List<Score> scores = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id, user_id, exam_id, score, total_points, attempt_date FROM user_scores WHERE exam_id = ? ORDER BY attempt_date DESC")) {
            ps.setLong(1, examId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Score score = new Score();
                    score.setId(rs.getLong("id"));
                    score.setUserId(rs.getLong("user_id"));
                    score.setExamId(rs.getLong("exam_id"));
                    score.setScore(rs.getInt("score"));
                    score.setTotalPoints(rs.getInt("total_points"));
                    String dateStr = rs.getString("attempt_date");
                    if (dateStr != null) {
                        score.setAttemptDate(java.time.LocalDateTime.parse(dateStr));
                    } else {
                        score.setAttemptDate(java.time.LocalDateTime.now());
                    }
                    scores.add(score);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return scores;
    }

    public double getAverageScoreForExam(long examId) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT AVG(CAST(score AS FLOAT) / total_points * 100) as avg_percentage FROM user_scores WHERE exam_id = ?")) {
            ps.setLong(1, examId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("avg_percentage");
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return 0;
    }

    public Score getHighestScoreByUserAndExam(long userId, long examId) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id, user_id, exam_id, score, total_points, attempt_date, " +
                     "(SELECT title FROM exam WHERE id = ?) as exam_title " +
                     "FROM user_scores WHERE user_id = ? AND exam_id = ? ORDER BY score DESC LIMIT 1")) {
            ps.setLong(1, examId);
            ps.setLong(2, userId);
            ps.setLong(3, examId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Score score = new Score();
                    score.setId(rs.getLong("id"));
                    score.setUserId(rs.getLong("user_id"));
                    score.setExamId(rs.getLong("exam_id"));
                    score.setScore(rs.getInt("score"));
                    score.setTotalPoints(rs.getInt("total_points"));
                    String dateStr = rs.getString("attempt_date");
                    if (dateStr != null) {
                        score.setAttemptDate(java.time.LocalDateTime.parse(dateStr));
                    } else {
                        score.setAttemptDate(java.time.LocalDateTime.now());
                    }
                    score.setExamTitle(rs.getString("exam_title"));
                    return score;
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return null;
    }
}
