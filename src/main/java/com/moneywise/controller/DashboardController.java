package com.moneywise.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.chart.*;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.collections.*;
import javafx.util.Callback;
import javafx.application.Platform;
import com.moneywise.util.DatabaseConnection;
import com.moneywise.util.UserSession;
import com.moneywise.model.Transaction;
import java.sql.*;

public class DashboardController {

    @FXML private Label totalBalanceLabel;
    @FXML private TableView<Transaction> transactionTable;
    @FXML private TableColumn<Transaction, String> colDesc;
    @FXML private TableColumn<Transaction, String> colCat;
    @FXML private TableColumn<Transaction, Double> colAmount;
    @FXML private TableColumn<Transaction, String> colType;
    @FXML private TableColumn<Transaction, Void>   colActions;
    @FXML private PieChart pieChart;
    @FXML private BarChart<String, Number> barChart;

    @FXML
    public void initialize() {
        colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        colCat.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("montant"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));

        setupActionsColumn();
        loadTransactions();
        loadBalance();
        loadPieChart();
        loadBarChart();
    }

    private void loadPieChart() {
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        String sql = "SELECT categorie, SUM(montant) as total FROM TRANSACTION_APP " +
                     "WHERE type='depense' AND user_id=? GROUP BY categorie";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, UserSession.getUserId());
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                pieData.add(new PieChart.Data(
                    rs.getString("categorie"),
                    rs.getDouble("total")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        pieChart.setData(pieData);
        pieChart.setLegendVisible(true);
    }

    private void loadBarChart() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Montant (FCFA)");
        String sql = "SELECT type, SUM(montant) as total FROM TRANSACTION_APP " +
                     "WHERE user_id=? GROUP BY type";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, UserSession.getUserId());
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String type  = rs.getString("type");
                double total = rs.getDouble("total");
                String label = type.equals("revenu") ? "Revenus" : "Depenses";
                series.getData().add(new XYChart.Data<>(label, total));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        barChart.getData().clear();
        barChart.getData().add(series);
    }

    private void setupActionsColumn() {
        colActions.setCellFactory(new Callback<>() {
            @Override
            public TableCell<Transaction, Void> call(TableColumn<Transaction, Void> param) {
                return new TableCell<>() {
                    private final Button btnModifier  = new Button("Modifier");
                    private final Button btnSupprimer = new Button("Supprimer");
                    private final HBox hbox = new HBox(8, btnModifier, btnSupprimer);
                    {
                        btnModifier.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-background-radius: 5;");
                        btnSupprimer.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-background-radius: 5;");
                        btnSupprimer.setOnAction(event -> {
                            Transaction t = getTableView().getItems().get(getIndex());
                            supprimerTransaction(t);
                        });
                        btnModifier.setOnAction(event -> {
                            Transaction t = getTableView().getItems().get(getIndex());
                            ouvrirModification(t, event);
                        });
                    }
                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        setGraphic(empty ? null : hbox);
                    }
                };
            }
        });
    }

    private void supprimerTransaction(Transaction t) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer cette transaction ?");
        confirm.setContentText(t.getDescription() + " - " + t.getMontant() + " FCFA");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                String sql = "DELETE FROM TRANSACTION_APP WHERE id=? AND user_id=?";
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setInt(1, t.getId());
                    pstmt.setInt(2, UserSession.getUserId());
                    pstmt.executeUpdate();
                    loadTransactions();
                    loadBalance();
                    loadPieChart();
                    loadBarChart();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void ouvrirModification(Transaction t, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/moneywise/view/edit_transaction.fxml"));
            Parent root = loader.load();
            EditTransactionController controller = loader.getController();
            controller.setTransaction(t);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 900, 650));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTransactions() {
        ObservableList<Transaction> transactions = FXCollections.observableArrayList();
        String sql = "SELECT * FROM TRANSACTION_APP WHERE user_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, UserSession.getUserId());
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                transactions.add(new Transaction(
                    rs.getInt("id"),
                    rs.getString("description"),
                    rs.getDouble("montant"),
                    rs.getString("type"),
                    rs.getString("categorie")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        transactionTable.setItems(transactions);
    }

    private void loadBalance() {
        String sql = "SELECT " +
                     "SUM(CASE WHEN type='revenu' THEN montant ELSE 0 END) - " +
                     "SUM(CASE WHEN type='depense' THEN montant ELSE 0 END) AS solde " +
                     "FROM TRANSACTION_APP WHERE user_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, UserSession.getUserId());
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                double solde = rs.getDouble("solde");
                totalBalanceLabel.setText(String.format("Solde total : %.2f FCFA", solde));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            totalBalanceLabel.setText("Erreur de chargement.");
        }
    }

    @FXML
    private void handleAjouter(ActionEvent event) {
        try {
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource("/com/moneywise/view/add_transaction.fxml"));
            Platform.runLater(() -> {
                stage.setScene(new Scene(root, 900, 650));
                stage.show();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDeconnexion(ActionEvent event) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Deconnexion");
        confirm.setHeaderText("Voulez-vous vous deconnecter ?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    UserSession.clearSession(); // ✅ Efface la session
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
        });
    }
}