package com.moneywise.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import com.moneywise.util.DatabaseConnection;
import com.moneywise.model.Transaction;
import java.sql.*;

public class EditTransactionController {

    @FXML private TextField descriptionField;
    @FXML private TextField montantField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private ComboBox<String> categorieCombo;
    @FXML private Label messageLabel;

    private int transactionId;

    @FXML
    public void initialize() {
        typeCombo.getItems().addAll("revenu", "depense");
        categorieCombo.getItems().addAll(
            "Alimentation", "Transport", "Logement",
            "Santé", "Loisirs", "Salaire", "Autre"
        );
    }

    // Appelé depuis DashboardController pour pré-remplir le formulaire
    public void setTransaction(Transaction t) {
        transactionId = t.getId();
        descriptionField.setText(t.getDescription());
        montantField.setText(String.valueOf(t.getMontant()));
        typeCombo.setValue(t.getType());
        categorieCombo.setValue(t.getCategorie());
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

        String sql = "UPDATE TRANSACTION_APP SET description=?, montant=?, type=?, categorie=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, description);
            pstmt.setDouble(2, montant);
            pstmt.setString(3, type);
            pstmt.setString(4, categorie);
            pstmt.setInt(5, transactionId);
            pstmt.executeUpdate();

            goToDashboard(event);

        } catch (Exception e) {
            e.printStackTrace();
            messageLabel.setText("Erreur lors de la modification.");
        }
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        goToDashboard(event);
    }

    private void goToDashboard(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/moneywise/view/dashboard.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
