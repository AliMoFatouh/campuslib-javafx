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

public class SignUpController {

    private final AuthService authService = new AuthService();

    @FXML
    private TextField fullNameField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField phoneField;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private void handleSignUp() {
        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (fullName.isBlank() || email.isBlank() || username.isBlank()
                || password.isBlank()) {
            showError("Please fill in all required fields.");
            return;
        }

        User user;

        try {
            user = authService.signUp(
                    fullName, email, phone, username, password);
        } catch (IllegalArgumentException exception) {
            passwordField.clear();
            showError(exception.getMessage());
            return;
        } catch (RuntimeException exception) {
            exception.printStackTrace();
            showError("Unable to create your account. Please try again.");
            return;
        }

        try {
            user = authService.login(username, password);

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
            scene.setRoot(mainRoot);

        } catch (IOException | RuntimeException exception) {
            exception.printStackTrace();
            authService.logout();
            showError("Account created, but unable to open CampusLib.");
        }
    }

    @FXML
    private void handleBackToLogin() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                Objects.requireNonNull(
                        getClass().getResource(
                                "/com/team/campuslib/view/LoginView.fxml"),
                        "LoginView.fxml not found"
                )
        );

        Parent loginRoot = loader.load();
        Scene scene = fullNameField.getScene();
        scene.setRoot(loginRoot);
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
