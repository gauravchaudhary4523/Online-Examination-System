package com.example.onlineexam.ui;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import com.example.onlineexam.model.*;
import java.util.*;

public class TakeExamView {
    private Exam exam;
    public TakeExamView(Exam exam){ this.exam = exam; }

    public void show(){
        Stage s = new Stage();
        VBox root = new VBox(10);
        root.setPadding(new javafx.geometry.Insets(10));
        Label title = new Label("Exam: " + exam.getTitle() + (exam.getSubjectName()!=null? " ("+exam.getSubjectName()+")":""));
        ScrollPane scroll = new ScrollPane();
        VBox questionsBox = new VBox(12);
        Map<Long, ToggleGroup> tgMap = new HashMap<>();

        for(Question q: exam.getQuestions()){
            VBox qbox = new VBox(6);
            qbox.getChildren().add(new Label(q.getText()));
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
        Button submit = new Button("Submit");
        submit.setOnAction(e -> {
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
            Alert a = new Alert(Alert.AlertType.INFORMATION, "Score: " + total + " / " + max, ButtonType.OK);
            a.setHeaderText("Result");
            a.showAndWait();
            s.close();
        });

        root.getChildren().addAll(title, scroll, submit);
        s.setScene(new Scene(root, 700, 500));
        s.setTitle("Take Exam - " + exam.getTitle());
        s.show();
    }
}
