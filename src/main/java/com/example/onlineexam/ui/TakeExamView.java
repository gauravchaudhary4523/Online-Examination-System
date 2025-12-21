package com.example.onlineexam.ui;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.util.Duration;
import com.example.onlineexam.model.*;
import com.example.onlineexam.dao.ScoreDao;
import java.util.*;

public class TakeExamView {
    private Exam exam;
    private User currentUser;
    private ScoreDao scoreDao = new ScoreDao();
    private Timeline timerTimeline;
    private long remainingSeconds;
    private Label timerLabel;
    private Button submitButton;

    public TakeExamView(Exam exam, User currentUser) {
        this.exam = exam;
        this.currentUser = currentUser;
        this.remainingSeconds = exam.getDurationMinutes() * 60;
    }

    // Constructor for backward compatibility
    public TakeExamView(Exam exam) {
        this.exam = exam;
        this.currentUser = null;
        this.remainingSeconds = exam.getDurationMinutes() * 60;
    }

    public void show(){
        Stage s = new Stage();
        VBox root = new VBox(10);
        root.setPadding(new javafx.geometry.Insets(10));

        // Title and timer header
        HBox headerBox = new HBox(20);
        headerBox.setPrefHeight(50);
        Label title = new Label("Exam: " + exam.getTitle() + (exam.getSubjectName()!=null? " ("+exam.getSubjectName()+")":""));
        title.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");

        timerLabel = new Label(formatTime(remainingSeconds));
        timerLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: green;");

        HBox timerBox = new HBox(10);
        timerBox.getChildren().addAll(new Label("Time Remaining:"), timerLabel);

        Region spacer = new Region();
        headerBox.getChildren().addAll(title, spacer);
        HBox.setHgrow(spacer, Priority.ALWAYS);
        headerBox.getChildren().add(timerBox);

        // Questions
        ScrollPane scroll = new ScrollPane();
        scroll.setPrefHeight(400);
        VBox questionsBox = new VBox(12);
        Map<Long, ToggleGroup> tgMap = new HashMap<>();

        for(Question q: exam.getQuestions()){
            VBox qbox = new VBox(6);
            qbox.setStyle("-fx-border-color: #EEEEEE; -fx-border-width: 1; -fx-padding: 10;");
            Label qLabel = new Label(q.getText());
            qLabel.setStyle("-fx-font-weight: bold;");
            qLabel.setWrapText(true);
            qbox.getChildren().add(qLabel);

            ToggleGroup tg = new ToggleGroup();
            tgMap.put(q.getId(), tg);
            char label = 'A';
            for(Option o: q.getOptions()){
                RadioButton rb = new RadioButton((label++) + ". " + o.getText());
                rb.setUserData(o.getId());
                rb.setToggleGroup(tg);
                qbox.getChildren().add(rb);
            }
            questionsBox.getChildren().add(qbox);
        }
        scroll.setContent(questionsBox);

        // Submit button
        submitButton = new Button("Submit Exam");
        submitButton.setPrefWidth(150);
        submitButton.setStyle("-fx-font-size: 12;");
        submitButton.setOnAction(e -> submitExam(s, tgMap));

        HBox buttonBox = new HBox(10);
        buttonBox.getChildren().add(submitButton);

        root.getChildren().addAll(headerBox, scroll, buttonBox);

        s.setScene(new Scene(root, 800, 600));
        s.setTitle("Take Exam - " + exam.getTitle());

        // Start timer
        startTimer(s);

        // Handle window close
        s.setOnCloseRequest(e -> {
            if (timerTimeline != null) {
                timerTimeline.stop();
            }
        });

        s.show();
    }

    private void startTimer(Stage stage) {
        timerTimeline = new Timeline(
            new KeyFrame(Duration.seconds(1), event -> {
                remainingSeconds--;
                timerLabel.setText(formatTime(remainingSeconds));

                // Change color based on remaining time
                if (remainingSeconds > 300) {
                    timerLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: green;");
                } else if (remainingSeconds > 60) {
                    timerLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: orange;");
                } else if (remainingSeconds > 0) {
                    timerLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: red;");
                }

                // Auto-submit when time is up
                if (remainingSeconds <= 0) {
                    timerTimeline.stop();
                    Alert alert = new Alert(Alert.AlertType.WARNING, "Time's up! Your exam has been auto-submitted.", ButtonType.OK);
                    alert.setTitle("Time Expired");
                    alert.showAndWait();
                    // Auto-submit will happen after this alert is closed
                }
            })
        );
        timerTimeline.setCycleCount(Timeline.INDEFINITE);
        timerTimeline.play();
    }

    private String formatTime(long seconds) {
        long minutes = seconds / 60;
        long secs = seconds % 60;
        return String.format("%02d:%02d", minutes, secs);
    }

    private void submitExam(Stage stage, Map<Long, ToggleGroup> tgMap) {
        int total = 0;
        int max = 0;

        for(Question q: exam.getQuestions()){
            max += q.getPoints();
            ToggleGroup tg = tgMap.get(q.getId());
            if (tg != null && tg.getSelectedToggle() != null) {
                long selectedOptionId = (Long) tg.getSelectedToggle().getUserData();
                Optional<Option> chosen = q.getOptions().stream().filter(o -> o.getId() == selectedOptionId || o.getText().equals(((RadioButton) tg.getSelectedToggle()).getText())).findFirst();
                if (chosen.isPresent() && chosen.get().isCorrect()){
                    total += q.getPoints();
                }
            }
        }

        // Stop timer
        if (timerTimeline != null) {
            timerTimeline.stop();
        }

        // Save score to database if user is logged in
        if (currentUser != null) {
            Score score = new Score(currentUser.getId(), exam.getId(), total, max);
            long scoreId = scoreDao.saveScore(score);
            if (scoreId > 0) {
                Alert a = new Alert(Alert.AlertType.INFORMATION,
                    "Score: " + total + " / " + max + "\nPercentage: " + String.format("%.1f%%", (double)total/max*100) + "\n\nYour score has been saved to your progress history!",
                    ButtonType.OK);
                a.setHeaderText("Exam Submitted Successfully");
                a.showAndWait();
            } else {
                Alert a = new Alert(Alert.AlertType.WARNING,
                    "Score: " + total + " / " + max + "\nPercentage: " + String.format("%.1f%%", (double)total/max*100) + "\n\nNote: Score could not be saved to database.",
                    ButtonType.OK);
                a.setHeaderText("Result");
                a.showAndWait();
            }
        } else {
            Alert a = new Alert(Alert.AlertType.INFORMATION, "Score: " + total + " / " + max, ButtonType.OK);
            a.setHeaderText("Result");
            a.showAndWait();
        }

        stage.close();
    }
}

