package com.example.onlineexam.ui;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import com.example.onlineexam.model.Score;
import com.example.onlineexam.model.User;
import com.example.onlineexam.dao.ScoreDao;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ScoresView {
    private ScoreDao scoreDao = new ScoreDao();
    private User currentUser;

    public ScoresView(User currentUser) {
        this.currentUser = currentUser;
    }

    public void show() {
        Stage s = new Stage();
        VBox root = new VBox(10);
        root.setPadding(new javafx.geometry.Insets(15));

        Label title = new Label("Your Exam Scores & Progress History");
        title.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");

        // Get all scores for current user
        List<Score> scores = scoreDao.getScoresByUserId(currentUser.getId());

        if (scores.isEmpty()) {
            Label noScores = new Label("No exam scores yet. Take an exam to see your progress!");
            noScores.setStyle("-fx-font-size: 14;");
            root.getChildren().addAll(title, noScores);
        } else {
            // Create a table to display scores
            TableView<Score> table = new TableView<>();
            table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

            TableColumn<Score, String> examCol = new TableColumn<>("Exam");
            examCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getExamTitle()));

            TableColumn<Score, Integer> scoreCol = new TableColumn<>("Score");
            scoreCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getScore()));

            TableColumn<Score, Integer> totalCol = new TableColumn<>("Out of");
            totalCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getTotalPoints()));

            TableColumn<Score, String> percentageCol = new TableColumn<>("Percentage");
            percentageCol.setCellValueFactory(cellData ->
                    new javafx.beans.property.SimpleStringProperty(String.format("%.1f%%", cellData.getValue().getPercentage())));

            TableColumn<Score, String> dateCol = new TableColumn<>("Attempt Date");
            dateCol.setCellValueFactory(cellData -> {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                return new javafx.beans.property.SimpleStringProperty(cellData.getValue().getAttemptDate().format(formatter));
            });

            table.getColumns().addAll(examCol, scoreCol, totalCol, percentageCol, dateCol);
            table.getItems().addAll(scores);

            // Calculate statistics
            VBox statsBox = createStatsBox(scores);

            root.getChildren().addAll(title, statsBox, new Label("Detailed Score History:"), table);
        }

        Button close = new Button("Close");
        close.setOnAction(e -> s.close());
        HBox buttonBox = new HBox(10);
        buttonBox.getChildren().add(close);

        VBox mainBox = new VBox(10);
        mainBox.getChildren().addAll(root, buttonBox);
        VBox.setVgrow(root, Priority.ALWAYS);

        s.setScene(new Scene(mainBox, 900, 600));
        s.setTitle("Exam Scores - " + currentUser.getUsername());
        s.show();
    }

    private VBox createStatsBox(List<Score> scores) {
        VBox statsBox = new VBox(10);
        statsBox.setStyle("-fx-border-color: #CCCCCC; -fx-border-width: 1; -fx-padding: 10;");

        // Calculate total attempts
        int totalAttempts = scores.size();

        // Calculate average score
        double totalPoints = 0;
        double earnedPoints = 0;
        for (Score score : scores) {
            earnedPoints += score.getScore();
            totalPoints += score.getTotalPoints();
        }
        double averagePercentage = (totalPoints > 0) ? (earnedPoints / totalPoints * 100) : 0;

        // Find best score
        double bestPercentage = 0;
        String bestExam = "N/A";
        for (Score score : scores) {
            double percentage = score.getPercentage();
            if (percentage > bestPercentage) {
                bestPercentage = percentage;
                bestExam = score.getExamTitle();
            }
        }

        // Create stat labels
        HBox stats1 = new HBox(30);
        Label totalAttemptsLabel = new Label("Total Attempts: " + totalAttempts);
        totalAttemptsLabel.setStyle("-fx-font-size: 12;");
        Label averageLabel = new Label("Average Score: " + String.format("%.1f%%", averagePercentage));
        averageLabel.setStyle("-fx-font-size: 12;");
        stats1.getChildren().addAll(totalAttemptsLabel, averageLabel);

        HBox stats2 = new HBox(30);
        Label bestScoreLabel = new Label("Best Score: " + String.format("%.1f%%", bestPercentage) + " (" + bestExam + ")");
        bestScoreLabel.setStyle("-fx-font-size: 12;");
        stats2.getChildren().add(bestScoreLabel);

        statsBox.getChildren().addAll(stats1, stats2);
        return statsBox;
    }
}
