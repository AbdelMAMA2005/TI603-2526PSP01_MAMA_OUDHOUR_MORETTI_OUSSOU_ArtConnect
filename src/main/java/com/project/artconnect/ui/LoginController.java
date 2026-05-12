package com.project.artconnect.ui;

import java.io.IOException;
import java.util.Optional;

import com.project.artconnect.model.User;
import com.project.artconnect.persistence.JdbcUserDao;
import com.project.artconnect.util.SessionManager;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private void handleLogin() {
        String email = emailField.getText() == null ? "" : emailField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Veuillez saisir votre email et votre mot de passe.");
            return;
        }

        JdbcUserDao userDao = new JdbcUserDao();
        Optional<User> optionalUser = userDao.findByEmail(email);

        if (optionalUser.isEmpty()) {
            errorLabel.setText("Email ou mot de passe incorrect.");
            return;
        }

        User user = optionalUser.get();
        if (!user.isActive()) {
            errorLabel.setText("Ce compte est désactivé.");
            return;
        }

        if (!password.equals(user.getPasswordHash())) {
            errorLabel.setText("Email ou mot de passe incorrect.");
            return;
        }

        SessionManager.setCurrentUser(user);
        showMainView();
    }

    private void showMainView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/project/artconnect/ui/MainView.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) emailField.getScene().getWindow();
            Scene scene = new Scene(root, 1200, 800);
            scene.getStylesheets().add(getClass().getResource("/com/project/artconnect/ui/style.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("ArtConnect Pro - Connecté en tant que " + SessionManager.getCurrentUser().getUsername());
        } catch (IOException e) {
            errorLabel.setText("Erreur lors du chargement de l'application.");
            System.err.println("LoginController.showMainView error: " + e.getMessage());
        }
    }
}
