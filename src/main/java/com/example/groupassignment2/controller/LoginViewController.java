package com.example.groupassignment2.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.function.BiConsumer;

public class LoginViewController {
    @FXML private TextField loginUsernameField;
    @FXML private PasswordField loginPasswordField;
    @FXML private Label loginHelpLabel;

    private BiConsumer<String, String> loginHandler;

    public void setLoginHandler(BiConsumer<String, String> loginHandler) {
        this.loginHandler = loginHandler;
    }

    public void setHelpText(String text) {
        loginHelpLabel.setText(text);
    }

    public void requestFocus() {
        loginUsernameField.requestFocus();
    }

    @FXML
    private void handleLogin() {
        if (loginHandler != null) {
            loginHandler.accept(
                    loginUsernameField.getText() == null ? "" : loginUsernameField.getText(),
                    loginPasswordField.getText() == null ? "" : loginPasswordField.getText()
            );
        }
    }

    public void clear() {
        loginUsernameField.clear();
        loginPasswordField.clear();
    }
}
