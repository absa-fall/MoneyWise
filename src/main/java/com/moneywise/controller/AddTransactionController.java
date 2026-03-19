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

public class AddTransactionController {

    @FXML private TextField descriptionField;
    @FXML private TextField montantField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private ComboBox<String> categorieCombo;
    @FXML private Label messageLabel;

    @FXML
    public void initialize() {
        typeCombo.getItems().addAll("revenu", "depense");
        categorieCombo.getItems().addAll(
            "Alimentation", "Transport", "Logement",
            "Sante", "Loisirs", "Salaire", "Autre"
        );
    }

    @FXML
    private void handleSave(ActionEvent event) {
        String description = descriptionField.getText().trim();
        String montantText = montantField.getText().trim();
        String type        = typeCombo.getValue();
        String categorie   = categorieCombo.getValue();

        if (description.isEmpty() || montantText.isEmpty() || type == null || categorie == null) {
            messageLabel.setText("Veuillez remplir tous les champs.");
            return;
        }

        double montant;
        try {
            montant = Double.parseDouble(montantText);
            if (montant <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            messageLabel.setText("Montant invalide.");
            return;
        }

        String sql = "INSERT INTO TRANSACTION_APP(user_id, description, montant, type, categorie) VALUES(?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, UserSession.getUserId()); // ✅ user_id de la session
            pstmt.setString(2, description);
            pstmt.setDouble(3, montant);
            pstmt.setString(4, type);
            pstmt.setString(5, categorie);
            pstmt.executeUpdate();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/com/moneywise/view/dashboard.fxml"));
            Platform.runLater(() -> {
                stage.setScene(new Scene(root, 900, 650));
                stage.show();
            });

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Erreur lors de l'enregistrement.");
        }
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        try {
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/com/moneywise/view/dashboard.fxml"));
            Platform.runLater(() -> {
                stage.setScene(new Scene(root, 900, 650));
                stage.show();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}