package com.moneywise.util;

public class UserSession {
    private static int userId;
    private static String userEmail;
    private static String userName;

    // Cette méthode sera appelée au moment où l'utilisateur réussit son login
    public static void setSession(int id, String email, String nom) {
        userId = id;
        userEmail = email;
        userName = nom;
    }

    // Getters pour récupérer l'ID n'importe où dans l'appli (ex: dans le Dashboard)
    public static int getUserId() {
        return userId;
    }

    public static String getUserName() {
        return userName;
    }

    // Pour la déconnexion
    public static void clearSession() {
        userId = 0;
        userEmail = null;
        userName = null;
    }
}
