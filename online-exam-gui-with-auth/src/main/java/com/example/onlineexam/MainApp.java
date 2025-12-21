package com.example.onlineexam;
import javafx.application.Application;
import javafx.stage.Stage;
import com.example.onlineexam.ui.ExamListView;
import com.example.onlineexam.ui.LoginRegisterView;

public class MainApp extends Application {
    @Override
    public void start(Stage primaryStage) {
        LoginRegisterView auth = new LoginRegisterView(primaryStage);
        auth.show();   // first page is login/register
    }


    public static void main(String[] args) {
        launch(args);
    }
}
