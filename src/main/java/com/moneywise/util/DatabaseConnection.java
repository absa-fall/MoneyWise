package com.moneywise.util;

import java.sql.*;

public class DatabaseConnection {
    private static final String URL = "jdbc:sqlite:moneywise.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {

            stmt.execute("CREATE TABLE IF NOT EXISTS USERS (" +
                         "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                         "username TEXT UNIQUE, " +
                         "email TEXT UNIQUE, " +
                         "password TEXT)");

            stmt.execute("CREATE TABLE IF NOT EXISTS TRANSACTION_APP (" +
                         "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                         "user_id INTEGER, " +
                         "description TEXT, " +
                         "montant REAL, " +
                         "type TEXT, " +
                         "categorie TEXT, " +
                         "FOREIGN KEY(user_id) REFERENCES USERS(id))");

            // Migrations si colonnes manquantes
            try {
                stmt.execute("ALTER TABLE USERS ADD COLUMN email TEXT UNIQUE");
            } catch (SQLException e) { /* deja presente */ }

            try {
                stmt.execute("ALTER TABLE TRANSACTION_APP ADD COLUMN user_id INTEGER");
            } catch (SQLException e) { /* deja presente */ }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}