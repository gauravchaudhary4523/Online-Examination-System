package com.example.onlineexam.ui;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;
import com.example.onlineexam.dao.UserDao;
import com.example.onlineexam.model.User;

public class LoginView {
    private UserDao dao = new UserDao();
    private User loggedUser;

    public User showAndWait() {
        Dialog<User> dlg = new Dialog<>();
        dlg.setTitle("Login");
        VBox box = new VBox(8);
        TextField username = new TextField();
        PasswordField password = new PasswordField();
        box.getChildren().addAll(new Label("Username:"), username, new Label("Password:"), password);
        dlg.getDialogPane().setContent(box);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dlg.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                User u = dao.findByUsernameAndPassword(username.getText(), password.getText());
                if (u == null) {
                    Alert a = new Alert(Alert.AlertType.ERROR, "Invalid credentials", ButtonType.OK);
                    a.showAndWait();
                    return null;
                }
                return u;
            }
            return null;
        });
        return dlg.showAndWait().orElse(null);
    }
}
