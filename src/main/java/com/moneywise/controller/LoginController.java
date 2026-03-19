package com.moneywise.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.application.Platform;
import com.moneywise.util.DatabaseConnection;
import com.moneywise.util.UserSession;
import java.sql.*;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Veuillez remplir tous les champs.");
            return;
        }

        String sql = "SELECT * FROM USERS WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                // Sauvegarde la session avec le rôle
                UserSession.setSession(
                    rs.getInt("id"),
                    rs.getString("email"),
                    rs.getString("username"),
                    rs.getString("role")
                );

                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

                // ✅ Redirige selon le rôle
                String fxml = UserSession.isAdmin()
                    ? "/com/moneywise/view/admin_dashboard.fxml"
                    : "/com/moneywise/view/dashboard.fxml";

                Parent root = FXMLLoader.load(getClass().getResource(fxml));
                Platform.runLater(() -> {
                    stage.setScene(new Scene(root, 900, 650));
                    stage.show();
                });
            } else {
                messageLabel.setText("Identifiants incorrects.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Erreur de connexion.");
        }
    }

    @FXML
    private void handleForgotPassword(ActionEvent event) {
        try {
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/com/moneywise/view/forgot_password.fxml"));
            Platform.runLater(() -> {
                stage.setScene(new Scene(root, 900, 650));
                stage.show();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRegister(ActionEvent event) {
        try {
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/com/moneywise/view/register.fxml"));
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