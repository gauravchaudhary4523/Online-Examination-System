package com.example.onlineexam.db;

import java.sql.*;
import com.example.onlineexam.model.*;
import java.util.*;

public class Database {
    private static final String DB_URL = "jdbc:sqlite:exam.db";

    static {
        try (Connection c = getConnection(); Statement s = c.createStatement()) {
            s.execute(
                    "CREATE TABLE IF NOT EXISTS users(id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT UNIQUE, password TEXT)");
            s.execute("CREATE TABLE IF NOT EXISTS subject(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT UNIQUE)");
            s.execute(
                    "CREATE TABLE IF NOT EXISTS exam(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, subject_id INTEGER, duration_minutes INTEGER DEFAULT 60)");
            s.execute(
                    "CREATE TABLE IF NOT EXISTS question(id INTEGER PRIMARY KEY AUTOINCREMENT, exam_id INTEGER, text TEXT, points INTEGER)");
            s.execute(
                    "CREATE TABLE IF NOT EXISTS option_tbl(id INTEGER PRIMARY KEY AUTOINCREMENT, question_id INTEGER, text TEXT, correct INTEGER)");
            s.execute(
                    "CREATE TABLE IF NOT EXISTS user_scores(id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, exam_id INTEGER, score INTEGER, total_points INTEGER, attempt_date DATETIME, FOREIGN KEY(user_id) REFERENCES users(id), FOREIGN KEY(exam_id) REFERENCES exam(id))");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void ensureSampleData() {
        try (Connection c = getConnection()) {

            // ----- SUBJECTS -----
            try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM subject");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    try (PreparedStatement ins = c.prepareStatement("INSERT INTO subject(name) VALUES(?)")) {
                        ins.setString(1, "Java");
                        ins.executeUpdate();
                        ins.setString(1, "Math");
                        ins.executeUpdate();
                        ins.setString(1, "General Knowledge");
                        ins.executeUpdate();
                    }
                }
            }

            // ----- ADMIN USER -----
            try (PreparedStatement psu = c.prepareStatement("SELECT COUNT(*) FROM users");
                 ResultSet rsu = psu.executeQuery()) {
                if (rsu.next() && rsu.getInt(1) == 0) {
                    try (PreparedStatement iu =
                                 c.prepareStatement("INSERT INTO users(username,password) VALUES(?,?)")) {
                        iu.setString(1, "admin");
                        iu.setString(2, "admin");
                        iu.executeUpdate();
                    }
                }
            }

            // ----- EXAMS & QUESTIONS (only if none yet) -----
            try (PreparedStatement pse = c.prepareStatement("SELECT COUNT(*) FROM exam");
                 ResultSet rse = pse.executeQuery()) {
                if (rse.next() && rse.getInt(1) == 0) {

                    long javaId = findSubjectId(c, "Java");
                    long mathId = findSubjectId(c, "Math");
                    long gkId   = findSubjectId(c, "General Knowledge");

                    // === Java Exam ===
                    if (javaId > 0) {
                        long javaExamId;
                        try (PreparedStatement insExam = c.prepareStatement(
                                "INSERT INTO exam(title,subject_id,duration_minutes) VALUES(?,?,?)",
                                Statement.RETURN_GENERATED_KEYS)) {
                            insExam.setString(1, "Java Basics (Java)");
                            insExam.setLong(2, javaId);
                            insExam.setInt(3, 15);
                            insExam.executeUpdate();
                            try (ResultSet g = insExam.getGeneratedKeys()) {
                                g.next();
                                javaExamId = g.getLong(1);
                            }
                        }

                        // Q1
                        addQuestionWithOptions(c, javaExamId,
                                "What does JVM stand for?", 2,
                                new String[]{
                                        "Java Virtual Machine",
                                        "Java Vendor Machine",
                                        "Just Virtual Machine",
                                        "Java Visual Mode"
                                },
                                0); // correct index

                        // Q2
                        addQuestionWithOptions(c, javaExamId,
                                "Which keyword is used to inherit a class in Java?", 1,
                                new String[]{
                                        "implements",
                                        "extends",
                                        "inherit",
                                        "super"
                                },
                                1);

                        // Q3
                        addQuestionWithOptions(c, javaExamId,
                                "Which of these is NOT a primitive data type in Java?", 1,
                                new String[]{
                                        "int",
                                        "double",
                                        "boolean",
                                        "String"
                                },
                                3);

                        // Q4
                        addQuestionWithOptions(c, javaExamId,
                                "Which method is the entry point of a Java program?", 1,
                                new String[]{
                                        "start()",
                                        "run()",
                                        "main()",
                                        "init()"
                                },
                                2);
                    }

                    // === Math Exam ===
                    if (mathId > 0) {
                        long mathExamId;
                        try (PreparedStatement insExam = c.prepareStatement(
                                "INSERT INTO exam(title,subject_id,duration_minutes) VALUES(?,?,?)",
                                Statement.RETURN_GENERATED_KEYS)) {
                            insExam.setString(1, "Basic Math Quiz");
                            insExam.setLong(2, mathId);
                            insExam.setInt(3, 10);
                            insExam.executeUpdate();
                            try (ResultSet g = insExam.getGeneratedKeys()) {
                                g.next();
                                mathExamId = g.getLong(1);
                            }
                        }

                        // Q5
                        addQuestionWithOptions(c, mathExamId,
                                "What is 2 + 2?", 1,
                                new String[]{"3", "4", "5", "22"},
                                1);

                        // Q6
                        addQuestionWithOptions(c, mathExamId,
                                "What is the square root of 16?", 1,
                                new String[]{"2", "3", "4", "8"},
                                2);

                        // Q7
                        addQuestionWithOptions(c, mathExamId,
                                "What is 5 × 6?", 1,
                                new String[]{"11", "25", "30", "56"},
                                2);
                    }

                    // === General Knowledge Exam ===
                    if (gkId > 0) {
                        long gkExamId;
                        try (PreparedStatement insExam = c.prepareStatement(
                                "INSERT INTO exam(title,subject_id,duration_minutes) VALUES(?,?,?)",
                                Statement.RETURN_GENERATED_KEYS)) {
                            insExam.setString(1, "General Knowledge Quiz");
                            insExam.setLong(2, gkId);
                            insExam.setInt(3, 12);
                            insExam.executeUpdate();
                            try (ResultSet g = insExam.getGeneratedKeys()) {
                                g.next();
                                gkExamId = g.getLong(1);
                            }
                        }

                        // Q8
                        addQuestionWithOptions(c, gkExamId,
                                "What is the capital of India?", 1,
                                new String[]{"Mumbai", "New Delhi", "Kolkata", "Chennai"},
                                1);

                        // Q9
                        addQuestionWithOptions(c, gkExamId,
                                "Which is the largest planet in our solar system?", 1,
                                new String[]{"Earth", "Mars", "Jupiter", "Saturn"},
                                2);

                        // Q10
                        addQuestionWithOptions(c, gkExamId,
                                "Which animal is known as the 'King of the Jungle'?", 1,
                                new String[]{"Tiger", "Lion", "Elephant", "Cheetah"},
                                1);
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Helper: find subject id by name
    private static long findSubjectId(Connection c, String name) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT id FROM subject WHERE name=?")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        return -1;
    }

    // Helper: create a question + its options (correctIndex is 0-based)
    private static void addQuestionWithOptions(Connection c,
                                               long examId,
                                               String text,
                                               int points,
                                               String[] options,
                                               int correctIndex) throws SQLException {
        long questionId;
        try (PreparedStatement pq = c.prepareStatement(
                "INSERT INTO question(exam_id,text,points) VALUES(?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            pq.setLong(1, examId);
            pq.setString(2, text);
            pq.setInt(3, points);
            pq.executeUpdate();
            try (ResultSet qk = pq.getGeneratedKeys()) {
                qk.next();
                questionId = qk.getLong(1);
            }
        }

        try (PreparedStatement po = c.prepareStatement(
                "INSERT INTO option_tbl(question_id,text,correct) VALUES(?,?,?)")) {
            for (int i = 0; i < options.length; i++) {
                po.setLong(1, questionId);
                po.setString(2, options[i]);
                po.setInt(3, (i == correctIndex) ? 1 : 0);
                po.executeUpdate();
            }
        }
    }
}
