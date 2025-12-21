package com.example.onlineexam.ui;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;
import com.example.onlineexam.model.*;
import com.example.onlineexam.dao.ExamDao;
import com.example.onlineexam.dao.SubjectDao;
import java.util.*;

public class CreateExamView {
    private Stage stage;
    private TextField titleField = new TextField();
    private ListView<Question> qList = new ListView<>();
    private ExamDao dao = new ExamDao();
    private SubjectDao subjectDao = new SubjectDao();

    public CreateExamView() {
        stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        VBox root = new VBox(8);
        root.setPadding(new javafx.geometry.Insets(10));

        Button addQ = new Button("Add Question");
        addQ.setOnAction(e -> addQuestionDialog());

        Button save = new Button("Save Exam");
        save.setOnAction(e -> saveExam());

        // subject chooser
        ComboBox<Subject> subjBox = new ComboBox<>();
        subjBox.getItems().addAll(subjectDao.listAll());
        if (!subjBox.getItems().isEmpty()) subjBox.getSelectionModel().select(0);

        root.getChildren().addAll(new Label("Exam Title:"), titleField, new Label("Subject:"), subjBox, new Label("Questions:"), qList, addQ, save);
        stage.setScene(new Scene(root, 500, 500));
        stage.setTitle("Create Exam");
    }

    public void showAndWait() { stage.showAndWait(); }

    private void addQuestionDialog(){
        Dialog<Question> dlg = new Dialog<>();
        dlg.setTitle("Add Question");
        VBox box = new VBox(6);
        TextField qText = new TextField();
        TextField pPoints = new TextField("1");

        VBox optionsBox = new VBox(4);
        for (int i = 0; i < 4; i++) {
            HBox row = new HBox(6);
            TextField optText = new TextField();
            optText.setPromptText("Option " + (i+1));
            CheckBox correct = new CheckBox("correct");
            row.getChildren().addAll(optText, correct);
            optionsBox.getChildren().add(row);
        }

        box.getChildren().addAll(
            new Label("Question:"), qText,
            new Label("Points:"), pPoints,
            new Label("Options (exactly 4):"), optionsBox
        );
        dlg.getDialogPane().setContent(box);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dlg.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                List<HBox> rows = new ArrayList<>();
                for (javafx.scene.Node n : optionsBox.getChildren()) {
                    if (n instanceof HBox) rows.add((HBox) n);
                }
                if (rows.size() != 4) { alert("There must be exactly 4 options."); return null; }
                Question q = new Question(qText.getText());
                try { q.setPoints(Integer.parseInt(pPoints.getText())); } catch(Exception e){ q.setPoints(1); }

                boolean anyCorrect = false;
                int nonEmptyCount = 0;
                for (int i = 0; i < 4; i++) {
                    HBox row = rows.get(i);
                    TextField tf = (TextField) row.getChildren().get(0);
                    CheckBox cb = (CheckBox) row.getChildren().get(1);
                    String txt = tf.getText() == null ? "" : tf.getText().trim();
                    if (!txt.isEmpty()) nonEmptyCount++;
                    if (cb.isSelected()) anyCorrect = true;
                    Option opt = new Option(txt, cb.isSelected());
                    q.getOptions().add(opt);
                }
                if (nonEmptyCount < 4) { alert("Please fill text for all 4 options."); return null; }
                if (!anyCorrect) { alert("Please mark at least one option as correct."); return null; }
                return q;
            }
            return null;
        });

        Optional<Question> res = dlg.showAndWait();
        res.ifPresent(q -> qList.getItems().add(q));
    }

    private void saveExam(){
        if (titleField.getText().isBlank()) {
            alert("Title required");
            return;
        }
        // simplistic: subject selection is first child after title label
        ComboBox<Subject> subjBox = (ComboBox<Subject>) ((VBox) stage.getScene().getRoot()).getChildren().get(3);
        Subject s = subjBox.getSelectionModel().getSelectedItem();
        if (s == null) { alert("Please select subject"); return; }

        Exam exam = new Exam(titleField.getText());
        exam.setSubjectId(s.getId());
        exam.setQuestions(new ArrayList<>(qList.getItems()));
        dao.createExam(exam);
        stage.close();
    }

    private void alert(String msg){
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.showAndWait();
    }
}
