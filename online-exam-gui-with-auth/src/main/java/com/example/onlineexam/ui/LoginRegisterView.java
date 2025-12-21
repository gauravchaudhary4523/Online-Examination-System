package com.example.onlineexam.ui;

import com.example.onlineexam.dao.UserDao;
import com.example.onlineexam.model.User;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class LoginRegisterView {

    private final Stage primary;
    private final UserDao userDao = new UserDao();

    public LoginRegisterView(Stage primary) {
        this.primary = primary;
    }

    public void show() {
        TabPane tabPane = new TabPane();
        Tab loginTab = new Tab("Login");
        Tab registerTab = new Tab("Register");
        loginTab.setClosable(false);
        registerTab.setClosable(false);

        // ===== LOGIN TAB UI =====
        GridPane loginGrid = new GridPane();
        loginGrid.setHgap(10);
        loginGrid.setVgap(10);
        loginGrid.setPadding(new Insets(15));

        Label loginUserLabel = new Label("Username:");
        TextField loginUserField = new TextField();
        Label loginPassLabel = new Label("Password:");
        PasswordField loginPassField = new PasswordField();
        Button loginBtn = new Button("Login");

        loginGrid.add(loginUserLabel, 0, 0);
        loginGrid.add(loginUserField, 1, 0);
        loginGrid.add(loginPassLabel, 0, 1);
        loginGrid.add(loginPassField, 1, 1);
        loginGrid.add(loginBtn, 1, 2);

        loginTab.setContent(loginGrid);

        // ===== REGISTER TAB UI =====
        GridPane regGrid = new GridPane();
        regGrid.setHgap(10);
        regGrid.setVgap(10);
        regGrid.setPadding(new Insets(15));

        Label regUserLabel = new Label("Username:");
        TextField regUserField = new TextField();
        Label regPassLabel = new Label("Password:");
        PasswordField regPassField = new PasswordField();
        Label regPass2Label = new Label("Confirm Password:");
        PasswordField regPassField2 = new PasswordField();
        Button regBtn = new Button("Register");

        regGrid.add(regUserLabel, 0, 0);
        regGrid.add(regUserField, 1, 0);
        regGrid.add(regPassLabel, 0, 1);
        regGrid.add(regPassField, 1, 1);
        regGrid.add(regPass2Label, 0, 2);
        regGrid.add(regPassField2, 1, 2);
        regGrid.add(regBtn, 1, 3);

        registerTab.setContent(regGrid);

        tabPane.getTabs().addAll(loginTab, registerTab);

        BorderPane root = new BorderPane(tabPane);
        root.setPadding(new Insets(10));

        Scene scene = new Scene(root, 400, 250);
        primary.setScene(scene);
        primary.setTitle("Online Exam - Login / Register");
        primary.show();

        // ===== LOGIN BUTTON ACTION =====
        loginBtn.setOnAction(e -> {
            String username = loginUserField.getText();
            String password = loginPassField.getText();

            User u = userDao.findByUsernameAndPassword(username, password);
            if (u == null) {
                Alert a = new Alert(Alert.AlertType.ERROR, "Invalid username or password", ButtonType.OK);
                a.showAndWait();
            } else {
                // Open main exam page with logged-in user
                ExamListView examListView = new ExamListView(primary, u);
                examListView.show();
            }
        });

        // ===== REGISTER BUTTON ACTION =====
        regBtn.setOnAction(e -> {
            String username = regUserField.getText();
            String p1 = regPassField.getText();
            String p2 = regPassField2.getText();

            if (username.isBlank() || p1.isBlank()) {
                new Alert(Alert.AlertType.ERROR, "Username and password required", ButtonType.OK).showAndWait();
                return;
            }
            if (!p1.equals(p2)) {
                new Alert(Alert.AlertType.ERROR, "Passwords do not match", ButtonType.OK).showAndWait();
                return;
            }

            User newUser = new User(username, p1);
            boolean ok = userDao.create(newUser);
            if (!ok) {
                new Alert(Alert.AlertType.ERROR, "Could not create user (maybe username exists)", ButtonType.OK).showAndWait();
            } else {
                new Alert(Alert.AlertType.INFORMATION, "User created. You can login now.", ButtonType.OK).showAndWait();
                // optional: switch back to Login tab
                tabPane.getSelectionModel().select(loginTab);
            }
        });
    }
}
