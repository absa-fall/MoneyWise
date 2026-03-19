package com.moneywise.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import com.moneywise.util.DatabaseConnection;
import java.sql.*;

public class ForgotPasswordController {

    @FXML private TextField emailField;
    @FXML private Label messageLabel;

    @FXML
    private void handleForgot(ActionEvent event) {
        String email = emailField.getText().trim();

        if (email.isEmpty()) {
            messageLabel.setText("Veuillez entrer votre email.");
            return;
        }

        String sql = "SELECT username, password FROM USERS WHERE email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String username = rs.getString("username");
                String password = rs.getString("password");

                // Affiche une boite de dialogue avec les infos
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Récupération de compte");
                alert.setHeaderText("Compte trouvé !");
                alert.setContentText(
                    "Nom d'utilisateur : " + username + "\n" +
                    "Mot de passe : " + password
                );
                alert.showAndWait();

            } else {
                messageLabel.setStyle("-fx-text-fill: red;");
                messageLabel.setText("Aucun compte trouvé avec cet email.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Erreur lors de la recherche.");
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/moneywise/view/login.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}