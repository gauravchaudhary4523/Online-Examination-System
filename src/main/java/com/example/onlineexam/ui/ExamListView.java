package com.example.onlineexam.ui;

import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.example.onlineexam.dao.ExamDao;
import com.example.onlineexam.dao.SubjectDao;
import com.example.onlineexam.model.Exam;
import com.example.onlineexam.model.Subject;
import com.example.onlineexam.model.User;
import com.example.onlineexam.db.Database;
import java.util.*;

public class ExamListView {
    private ExamDao dao = new ExamDao();
    private SubjectDao subjectDao = new SubjectDao();
    private Stage primary;
    private User currentUser = null;

    // constructor with current user (called from LoginRegisterView)
    public ExamListView(Stage primary, User currentUser) {
        this.primary = primary;
        this.currentUser = currentUser;
    }

    public void show() {
        Database.ensureSampleData();

        ListView<Exam> list = new ListView<>();
        list.getItems().addAll(dao.listAll());

        ComboBox<Subject> subjFilter = new ComboBox<>();
        subjFilter.getItems().addAll(subjectDao.listAll());
        subjFilter.getItems().add(0, new Subject("All Subjects"));
        subjFilter.getSelectionModel().select(0);

        subjFilter.setOnAction(e -> {
            if (subjFilter.getSelectionModel().getSelectedIndex() == 0) {
                list.getItems().setAll(dao.listAll());
            } else {
                Subject s = subjFilter.getSelectionModel().getSelectedItem();
                List<Exam> all = dao.listAll();
                List<Exam> filtered = new ArrayList<>();
                for (Exam ex : all) {
                    if (ex.getSubjectName() != null &&
                        ex.getSubjectName().equals(s.getName())) {
                        filtered.add(ex);
                    }
                }
                list.getItems().setAll(filtered);
            }
        });

        Button refresh = new Button("Refresh");
        Button take = new Button("Take Exam");
        Button scores = new Button("View Scores");
        Button create = new Button("Create Exam");
        Button logoutBtn = new Button("Logout");
        logoutBtn.setVisible(currentUser != null);
        scores.setVisible(currentUser != null);

        Label userLabel = new Label(
                currentUser == null
                        ? "Not logged in"
                        : "User: " + currentUser.getUsername()
        );

        refresh.setOnAction(e -> list.getItems().setAll(dao.listAll()));

        take.setOnAction(e -> {
            Exam sel = list.getSelectionModel().getSelectedItem();
            if (sel != null) {
                Exam full = dao.findById(sel.getId());
                TakeExamView tev = new TakeExamView(full, currentUser);
                tev.show();
            } else {
                alert("Select an exam first.");
            }
        });

        create.setOnAction(e -> {
            if (currentUser == null) {
                alert("Please login to create exams.");
                return;
            }
            CreateExamView cev = new CreateExamView();
            cev.showAndWait();
            list.getItems().setAll(dao.listAll());
        });

        logoutBtn.setOnAction(e -> {
            currentUser = null;
            // Go back to Login/Register screen
            LoginRegisterView loginRegisterView = new LoginRegisterView(primary);
            loginRegisterView.show();
        });

        scores.setOnAction(e -> {
            if (currentUser == null) {
                alert("Please login to view scores.");
                return;
            }
            ScoresView scoresView = new ScoresView(currentUser);
            scoresView.show();
        });

        HBox topBar = new HBox(
                8,
                new Label("Filter:"),
                subjFilter,
                refresh,
                userLabel,
                logoutBtn
        );

        HBox buttons = new HBox(10, take, scores, create);

        VBox root = new VBox(10, topBar, new Label("Available Exams:"), list, buttons);
        root.setPadding(new javafx.geometry.Insets(10));

        Scene sc = new Scene(root, 800, 500);
        primary.setScene(sc);
        primary.setTitle("Online Exam - JavaFX (with Auth & Subjects)");
        primary.show();
    }

    private void alert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.showAndWait();
    }
}
