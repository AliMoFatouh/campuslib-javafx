package com.team.campuslib.controller;

import java.io.IOException;
import java.util.Objects;

import com.team.campuslib.model.User;
import com.team.campuslib.service.AuthService;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    private final AuthService authService = new AuthService();

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private void initialize() {
        usernameField.textProperty().addListener(
                (observable, oldValue, newValue) -> hideError()
        );

        passwordField.textProperty().addListener(
                (observable, oldValue, newValue) -> hideError()
        );
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isBlank() || password.isBlank()) {
            showError("Please enter your username and password.");
            return;
        }

        User user;

        try {
            user = authService.login(username, password);
        } catch (IllegalArgumentException exception) {
            passwordField.clear();
            showError(exception.getMessage());
            passwordField.requestFocus();
            return;
        } catch (RuntimeException exception) {
            exception.printStackTrace();
            showError("Unable to sign in. Please try again.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    Objects.requireNonNull(
                            getClass().getResource(
                                    "/com/team/campuslib/view/MainView.fxml"),
                            "MainView.fxml not found"
                    )
            );

            Parent mainRoot = loader.load();

            MainController controller = loader.getController();
            controller.configureDemoUser(
                    user.getUsername(), user.getRole().name());

            Scene scene = usernameField.getScene();

            passwordField.clear();
            scene.setRoot(mainRoot);

        } catch (IOException | RuntimeException exception) {
            exception.printStackTrace();
            authService.logout();
            showError("Unable to open CampusLib. Please try again.");
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideError() {
        errorLabel.setText("");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    @FXML
    private void handleShowSignUp() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                Objects.requireNonNull(
                        getClass().getResource(
                                "/com/team/campuslib/view/SignUpView.fxml"),
                        "SignUpView.fxml not found"
                )
        );

        Parent signUpRoot = loader.load();
        Scene scene = usernameField.getScene();
        scene.setRoot(signUpRoot);
    }
}
