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
import com.moneywise.model.AdminUser;
import com.moneywise.model.AdminTransaction;
import java.sql.*;

public class AdminDashboardController {

    // Header
    @FXML private Label adminLabel;

    // Stats
    @FXML private Label totalUsersLabel;
    @FXML private Label totalTransactionsLabel;
    @FXML private Label totalDepensesLabel;
    @FXML private Label totalRevenusLabel;

    // Table utilisateurs
    @FXML private TableView<AdminUser> usersTable;
    @FXML private TableColumn<AdminUser, Integer> colUserId;
    @FXML private TableColumn<AdminUser, String>  colUsername;
    @FXML private TableColumn<AdminUser, String>  colEmail;
    @FXML private TableColumn<AdminUser, String>  colRole;
    @FXML private TableColumn<AdminUser, Integer> colNbTrans;
    @FXML private TableColumn<AdminUser, Void>    colUserActions;

    // Table transactions
    @FXML private TableView<AdminTransaction> allTransactionsTable;
    @FXML private TableColumn<AdminTransaction, Integer> colTransId;
    @FXML private TableColumn<AdminTransaction, String>  colTransUser;
    @FXML private TableColumn<AdminTransaction, String>  colTransDesc;
    @FXML private TableColumn<AdminTransaction, Double>  colTransMont;
    @FXML private TableColumn<AdminTransaction, String>  colTransType;
    @FXML private TableColumn<AdminTransaction, String>  colTransCat;

    // Graphiques
    @FXML private PieChart adminPieChart;
    @FXML private BarChart<String, Number> adminBarChart;

    @FXML
    public void initialize() {
        adminLabel.setText("Admin : " + UserSession.getUserName());

        // Colonnes utilisateurs
        colUserId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        colNbTrans.setCellValueFactory(new PropertyValueFactory<>("nbTransactions"));

        // Colonnes transactions
        colTransId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTransUser.setCellValueFactory(new PropertyValueFactory<>("username"));
        colTransDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        colTransMont.setCellValueFactory(new PropertyValueFactory<>("montant"));
        colTransType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colTransCat.setCellValueFactory(new PropertyValueFactory<>("categorie"));

        setupUserActionsColumn();
        loadStats();
        loadUsers();
        loadAllTransactions();
        loadCharts();
    }

    // ─── Stats globales ───────────────────────────────────────────────────────

    private void loadStats() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // Nombre d'utilisateurs (sans admin)
            ResultSet rs1 = stmt.executeQuery(
                "SELECT COUNT(*) as total FROM USERS WHERE role='user'");
            if (rs1.next())
                totalUsersLabel.setText(String.valueOf(rs1.getInt("total")));

            // Nombre de transactions
            ResultSet rs2 = stmt.executeQuery(
                "SELECT COUNT(*) as total FROM TRANSACTION_APP");
            if (rs2.next())
                totalTransactionsLabel.setText(String.valueOf(rs2.getInt("total")));

            // Total dépenses
            ResultSet rs3 = stmt.executeQuery(
                "SELECT SUM(montant) as total FROM TRANSACTION_APP WHERE type='depense'");
            if (rs3.next())
                totalDepensesLabel.setText(String.format("%.0f", rs3.getDouble("total")));

            // Total revenus
            ResultSet rs4 = stmt.executeQuery(
                "SELECT SUM(montant) as total FROM TRANSACTION_APP WHERE type='revenu'");
            if (rs4.next())
                totalRevenusLabel.setText(String.format("%.0f", rs4.getDouble("total")));

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ─── Table utilisateurs ───────────────────────────────────────────────────

    private void loadUsers() {
        ObservableList<AdminUser> users = FXCollections.observableArrayList();
        String sql = "SELECT u.id, u.username, u.email, u.role, " +
                     "COUNT(t.id) as nb_transactions " +
                     "FROM USERS u " +
                     "LEFT JOIN TRANSACTION_APP t ON u.id = t.user_id " +
                     "WHERE u.role='user' " +
                     "GROUP BY u.id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                users.add(new AdminUser(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("email"),
                    rs.getString("role"),
                    rs.getInt("nb_transactions")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        usersTable.setItems(users);
    }

    // ─── Colonne actions utilisateurs ─────────────────────────────────────────

    private void setupUserActionsColumn() {
        colUserActions.setCellFactory(new Callback<>() {
            @Override
            public TableCell<AdminUser, Void> call(TableColumn<AdminUser, Void> param) {
                return new TableCell<>() {
                    private final Button btnSupprimer = new Button("Supprimer");
                    {
                        btnSupprimer.setStyle("-fx-background-color: #e74c3c; " +
                                             "-fx-text-fill: white; -fx-background-radius: 5;");
                        btnSupprimer.setOnAction(event -> {
                            AdminUser u = getTableView().getItems().get(getIndex());
                            supprimerUtilisateur(u);
                        });
                    }
                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        setGraphic(empty ? null : btnSupprimer);
                    }
                };
            }
        });
    }

    private void supprimerUtilisateur(AdminUser u) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Supprimer utilisateur");
        confirm.setHeaderText("Supprimer " + u.getUsername() + " ?");
        confirm.setContentText("Toutes ses transactions seront aussi supprimees.");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement p1 = conn.prepareStatement(
                         "DELETE FROM TRANSACTION_APP WHERE user_id=?");
                     PreparedStatement p2 = conn.prepareStatement(
                         "DELETE FROM USERS WHERE id=?")) {

                    p1.setInt(1, u.getId());
                    p1.executeUpdate();
                    p2.setInt(1, u.getId());
                    p2.executeUpdate();

                    loadUsers();
                    loadAllTransactions();
                    loadStats();
                    loadCharts();

                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    // ─── Toutes les transactions ───────────────────────────────────────────────

    private void loadAllTransactions() {
        ObservableList<AdminTransaction> transactions = FXCollections.observableArrayList();
        String sql = "SELECT t.id, u.username, t.description, t.montant, t.type, t.categorie " +
                     "FROM TRANSACTION_APP t " +
                     "JOIN USERS u ON t.user_id = u.id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                transactions.add(new AdminTransaction(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("description"),
                    rs.getDouble("montant"),
                    rs.getString("type"),
                    rs.getString("categorie")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        allTransactionsTable.setItems(transactions);
    }

    // ─── Graphiques ───────────────────────────────────────────────────────────

    private void loadCharts() {
        // PieChart - dépenses par catégorie global
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        String sql1 = "SELECT categorie, SUM(montant) as total FROM TRANSACTION_APP " +
                      "WHERE type='depense' GROUP BY categorie";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql1)) {
            while (rs.next()) {
                pieData.add(new PieChart.Data(
                    rs.getString("categorie"),
                    rs.getDouble("total")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        adminPieChart.setData(pieData);

        // BarChart - transactions par utilisateur
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Nb transactions");
        String sql2 = "SELECT u.username, COUNT(t.id) as nb " +
                      "FROM USERS u LEFT JOIN TRANSACTION_APP t ON u.id=t.user_id " +
                      "WHERE u.role='user' GROUP BY u.id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql2)) {
            while (rs.next()) {
                series.getData().add(new XYChart.Data<>(
                    rs.getString("username"),
                    rs.getInt("nb")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        adminBarChart.getData().clear();
        adminBarChart.getData().add(series);
    }

    // ─── Déconnexion ──────────────────────────────────────────────────────────

    @FXML
    private void handleDeconnexion(ActionEvent event) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Deconnexion");
        confirm.setHeaderText("Voulez-vous vous deconnecter ?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    UserSession.clearSession();
                    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                    Parent root = FXMLLoader.load(getClass().getResource(
                        "/com/moneywise/view/welcome.fxml"));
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