package com.moneywise.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.application.Platform;
import com.moneywise.util.DatabaseConnection;
import java.sql.*;

public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    @FXML
    private void handleRegister(ActionEvent event) {
        String username = usernameField.getText().trim();
        String email    = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Veuillez remplir tous les champs.");
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            messageLabel.setText("Email invalide.");
            return;
        }
        if (password.length() < 6) {
            messageLabel.setText("Mot de passe trop court (6 caracteres minimum).");
            return;
        }

        String sql = "INSERT INTO USERS(username, email, password) VALUES(?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, email);
            pstmt.setString(3, password);
            pstmt.executeUpdate();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/com/moneywise/view/login.fxml"));
            Platform.runLater(() -> {
                stage.setScene(new Scene(root, 900, 650));
                stage.show();
            });

        } catch (SQLIntegrityConstraintViolationException e) {
            messageLabel.setText("Nom d'utilisateur ou email deja utilise.");
        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Erreur lors de l'inscription.");
        }
    }

    @FXML
    private void handleBackToLogin(ActionEvent event) {
        try {
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/com/moneywise/view/login.fxml"));
            Platform.runLater(() -> {
                stage.setScene(new Scene(root, 900, 650));
                stage.show();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRetourAccueil(ActionEvent event) {
        try {
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/com/moneywise/view/welcome.fxml"));
            Platform.runLater(() -> {
                stage.setScene(new Scene(root, 900, 650));
                stage.show();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}