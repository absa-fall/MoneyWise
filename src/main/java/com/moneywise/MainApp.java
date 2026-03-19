package com.moneywise;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.moneywise.util.DatabaseConnection;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // --- ETAPE CRUCIALE : On crée les tables AVANT d'afficher l'écran ---
        DatabaseConnection.initializeDatabase();

        Parent root = FXMLLoader.load(getClass().getResource("/com/moneywise/view/welcome.fxml"));
        primaryStage.setTitle("MoneyWise - Gestion de Finances");
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}