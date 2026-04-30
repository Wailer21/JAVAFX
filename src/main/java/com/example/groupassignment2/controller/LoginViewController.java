package com.example.groupassignment2.controller;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.util.function.BiConsumer;

public class LoginViewController {
    @FXML private StackPane loginRoot;
    @FXML private TextField loginUsernameField;
    @FXML private PasswordField loginPasswordField;
    @FXML private Label loginHelpLabel;
    @FXML private Button loginSubmitButton;

    private BiConsumer<String, String> loginHandler;

    @FXML
    public void initialize() {
        playSimpleEntrance();
    }

    public void setLoginHandler(BiConsumer<String, String> loginHandler) {
        this.loginHandler = loginHandler;
    }

    public void setHelpText(String text) {
        loginHelpLabel.setText(text);
        FadeTransition fade = new FadeTransition(Duration.millis(220), loginHelpLabel);
        fade.setFromValue(0.45);
        fade.setToValue(1);
        fade.play();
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

    private void playSimpleEntrance() {
        loginRoot.setOpacity(0);
        loginRoot.setTranslateY(18);

        FadeTransition fade = new FadeTransition(Duration.millis(420), loginRoot);
        fade.setFromValue(0);
        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.millis(420), loginRoot);
        slide.setFromY(18);
        slide.setToY(0);
        slide.setInterpolator(Interpolator.EASE_OUT);

        fade.play();
        slide.play();
    }
}
