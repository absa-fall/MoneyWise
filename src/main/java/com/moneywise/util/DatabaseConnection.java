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
                         "password TEXT, " +
                         "role TEXT DEFAULT 'user')");

            stmt.execute("CREATE TABLE IF NOT EXISTS TRANSACTION_APP (" +
                         "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                         "user_id INTEGER, " +
                         "description TEXT, " +
                         "montant REAL, " +
                         "type TEXT, " +
                         "categorie TEXT, " +
                         "FOREIGN KEY(user_id) REFERENCES USERS(id))");

            // Migrations
            try { stmt.execute("ALTER TABLE USERS ADD COLUMN email TEXT UNIQUE");
            } catch (SQLException e) { /* deja presente */ }

            try { stmt.execute("ALTER TABLE TRANSACTION_APP ADD COLUMN user_id INTEGER");
            } catch (SQLException e) { /* deja presente */ }

            try { stmt.execute("ALTER TABLE USERS ADD COLUMN role TEXT DEFAULT 'user'");
            } catch (SQLException e) { /* deja presente */ }

            // Crée le compte admin par défaut
            try {
                stmt.execute("INSERT INTO USERS(username, email, password, role) " +
                             "VALUES('admin', 'admin@moneywise.com', 'admin123', 'admin')");
                System.out.println("Compte admin cree : admin / admin123");
            } catch (SQLException e) { /* admin deja present */ }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}