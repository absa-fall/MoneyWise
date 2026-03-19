package com.moneywise.util;

public class UserSession {
    private static int userId;
    private static String userEmail;
    private static String userName;
    private static String role;

    public static void setSession(int id, String email, String nom, String userRole) {
        userId    = id;
        userEmail = email;
        userName  = nom;
        role      = userRole;
    }

    public static int getUserId()      { return userId; }
    public static String getUserName() { return userName; }
    public static String getRole()     { return role; }
    public static boolean isAdmin()    { return "admin".equals(role); }

    public static void clearSession() {
        userId    = 0;
        userEmail = null;
        userName  = null;
        role      = null;
    }
}