package com.example.onlineexam.ui;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;
import com.example.onlineexam.dao.UserDao;
import com.example.onlineexam.model.User;

public class RegisterView {
    private UserDao dao = new UserDao();

    public void showAndWait() {
        Dialog<Void> dlg = new Dialog<>();
        dlg.setTitle("Register");
        VBox box = new VBox(8);
        TextField username = new TextField();
        PasswordField password = new PasswordField();
        PasswordField password2 = new PasswordField();
        box.getChildren().addAll(new Label("Username:"), username, new Label("Password:"), password,
                new Label("Confirm Password:"), password2);
        dlg.getDialogPane().setContent(box);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dlg.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                if (username.getText().isBlank() || password.getText().isBlank()) {
                    Alert a = new Alert(Alert.AlertType.ERROR, "Username and password required", ButtonType.OK);
                    a.showAndWait();
                    return null;
                }
                if (!password.getText().equals(password2.getText())) {
                    Alert a = new Alert(Alert.AlertType.ERROR, "Passwords do not match", ButtonType.OK);
                    a.showAndWait();
                    return null;
                }
                User u = new User(username.getText(), password.getText());
                boolean ok = dao.create(u);
                if (!ok) {
                    Alert a = new Alert(Alert.AlertType.ERROR, "Could not create user (maybe username exists)",
                            ButtonType.OK);
                    a.showAndWait();
                } else {
                    Alert a = new Alert(Alert.AlertType.INFORMATION, "User created. You can login now.", ButtonType.OK);
                    a.showAndWait();
                }
            }
            return null;
        });
        dlg.showAndWait();
    }
}
