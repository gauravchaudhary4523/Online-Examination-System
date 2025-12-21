package com.example.onlineexam.dao;

import com.example.onlineexam.db.Database;
import com.example.onlineexam.model.*;
import java.sql.*;
import java.util.*;

public class ExamDao {
    public List<Exam> listAll() {
        List<Exam> out = new ArrayList<>();
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "SELECT e.id,e.title,s.name as subject,e.duration_minutes FROM exam e LEFT JOIN subject s ON e.subject_id = s.id");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Exam e = new Exam();
                e.setId(rs.getLong("id"));
                e.setTitle(rs.getString("title"));
                e.setSubjectName(rs.getString("subject"));
                e.setDurationMinutes(rs.getInt("duration_minutes"));
                out.add(e);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return out;
    }

    public Exam findById(long id) {
        Exam e = null;
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement("SELECT id,title,subject_id,duration_minutes FROM exam WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    e = new Exam();
                    e.setId(id);
                    e.setTitle(rs.getString("title"));
                    e.setSubjectId(rs.getLong("subject_id"));
                    e.setDurationMinutes(rs.getInt("duration_minutes"));
                    // load questions
                    try (PreparedStatement pq = c
                            .prepareStatement("SELECT id,text,points FROM question WHERE exam_id=?")) {
                        pq.setLong(1, id);
                        try (ResultSet qrs = pq.executeQuery()) {
                            while (qrs.next()) {
                                Question q = new Question();
                                q.setId(qrs.getLong("id"));
                                q.setExamId(id);
                                q.setText(qrs.getString("text"));
                                q.setPoints(qrs.getInt("points"));
                                try (PreparedStatement po = c.prepareStatement(
                                        "SELECT id,text,correct FROM option_tbl WHERE question_id=?")) {
                                    po.setLong(1, q.getId());
                                    try (ResultSet ors = po.executeQuery()) {
                                        while (ors.next()) {
                                            Option o = new Option();
                                            o.setId(ors.getLong("id"));
                                            o.setQuestionId(q.getId());
                                            o.setText(ors.getString("text"));
                                            o.setCorrect(ors.getInt("correct") == 1);
                                            q.getOptions().add(o);
                                        }
                                    }
                                }
                                e.getQuestions().add(q);
                            }
                        }
                    }
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return e;
    }

    public long createExam(Exam exam) {
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement("INSERT INTO exam(title,subject_id,duration_minutes) VALUES(?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, exam.getTitle());
            ps.setLong(2, exam.getSubjectId());
            ps.setInt(3, exam.getDurationMinutes());
            ps.executeUpdate();
            try (ResultSet g = ps.getGeneratedKeys()) {
                if (g.next()) {
                    long examId = g.getLong(1);
                    for (Question q : exam.getQuestions()) {
                        try (PreparedStatement pq = c.prepareStatement(
                                "INSERT INTO question(exam_id,text,points) VALUES(?,?,?)",
                                Statement.RETURN_GENERATED_KEYS)) {
                            pq.setLong(1, examId);
                            pq.setString(2, q.getText());
                            pq.setInt(3, q.getPoints());
                            pq.executeUpdate();
                            try (ResultSet qg = pq.getGeneratedKeys()) {
                                if (qg.next()) {
                                    long qid = qg.getLong(1);
                                    for (Option o : q.getOptions()) {
                                        try (PreparedStatement po = c.prepareStatement(
                                                "INSERT INTO option_tbl(question_id,text,correct) VALUES(?,?,?)")) {
                                            po.setLong(1, qid);
                                            po.setString(2, o.getText());
                                            po.setInt(3, o.isCorrect() ? 1 : 0);
                                            po.executeUpdate();
                                        }
                                    }
                                }
                            }
                        }
                    }
                    return examId;
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return -1;
    }
}
