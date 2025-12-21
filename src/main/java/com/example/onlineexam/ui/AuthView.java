package com.example.onlineexam.ui;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import com.example.onlineexam.dao.UserDao;
import com.example.onlineexam.model.User;

public class AuthView {

    private UserDao dao = new UserDao();

    /**
     * @param openRegisterTab if true, open dialog with Register tab selected first.
     * @return logged-in User if login succeeds, otherwise null.
     */
    public User showAndWait(boolean openRegisterTab) {
        Dialog<User> dlg = new Dialog<>();
        dlg.setTitle("Account");

        // ---------- Tabs ----------
        TabPane tabPane = new TabPane();
        Tab loginTab = new Tab("Login");
        loginTab.setClosable(false);
        Tab registerTab = new Tab("Register");
        registerTab.setClosable(false);
        tabPane.getTabs().addAll(loginTab, registerTab);

        // ---------- Login tab ----------
        VBox loginBox = new VBox(8);
        TextField loginUsername = new TextField();
        PasswordField loginPassword = new PasswordField();

        loginUsername.setPromptText("Enter username");
        loginPassword.setPromptText("Enter password");

        loginBox.getChildren().addAll(
                new Label("Username:"), loginUsername,
                new Label("Password:"), loginPassword
        );
        loginTab.setContent(loginBox);

        // ---------- Register tab ----------
        VBox regBox = new VBox(8);
        TextField regUsername = new TextField();
        PasswordField regPassword = new PasswordField();
        PasswordField regPassword2 = new PasswordField();

        regUsername.setPromptText("Choose username");
        regPassword.setPromptText("Choose password");
        regPassword2.setPromptText("Confirm password");

        regBox.getChildren().addAll(
                new Label("Username:"), regUsername,
                new Label("Password:"), regPassword,
                new Label("Confirm Password:"), regPassword2
        );
        registerTab.setContent(regBox);

        // Which tab selected first
        tabPane.getSelectionModel().select(openRegisterTab ? registerTab : loginTab);

        dlg.getDialogPane().setContent(tabPane);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dlg.setResultConverter(bt -> {
            if (bt != ButtonType.OK) return null;

            Tab selected = tabPane.getSelectionModel().getSelectedItem();

            // ----- LOGIN FLOW -----
            if (selected == loginTab) {
                String uName = loginUsername.getText();
                String pwd = loginPassword.getText();

                User u = dao.findByUsernameAndPassword(uName, pwd);
                if (u == null) {
                    Alert a = new Alert(Alert.AlertType.ERROR, "Invalid credentials", ButtonType.OK);
                    a.showAndWait();
                    return null;
                }
                return u; // will be returned to ExamListView
            }

            // ----- REGISTER FLOW -----
            if (selected == registerTab) {
                String uName = regUsername.getText();
                String pwd1 = regPassword.getText();
                String pwd2 = regPassword2.getText();

                if (uName.isBlank() || pwd1.isBlank()) {
                    Alert a = new Alert(Alert.AlertType.ERROR, "Username and password required", ButtonType.OK);
                    a.showAndWait();
                    return null;
                }
                if (!pwd1.equals(pwd2)) {
                    Alert a = new Alert(Alert.AlertType.ERROR, "Passwords do not match", ButtonType.OK);
                    a.showAndWait();
                    return null;
                }

                User newUser = new User(uName, pwd1);
                boolean ok = dao.create(newUser);
                if (!ok) {
                    Alert a = new Alert(Alert.AlertType.ERROR, "Could not create user (maybe username exists)", ButtonType.OK);
                    a.showAndWait();
                    return null;
                } else {
                    Alert a = new Alert(Alert.AlertType.INFORMATION, "User created. You can login now.", ButtonType.OK);
                    a.showAndWait();
                    // Do NOT auto-login, just like your old RegisterView
                    return null;
                }
            }

            return null;
        });

        return dlg.showAndWait().orElse(null);
    }
}
