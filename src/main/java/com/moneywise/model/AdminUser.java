package com.moneywise.model;

public class AdminUser {
    private int id;
    private String username;
    private String email;
    private String role;
    private int nbTransactions;

    public AdminUser(int id, String username, String email, String role, int nbTransactions) {
        this.id             = id;
        this.username       = username;
        this.email          = email;
        this.role           = role;
        this.nbTransactions = nbTransactions;
    }

    public int getId()              { return id; }
    public String getUsername()     { return username; }
    public String getEmail()        { return email; }
    public String getRole()         { return role; }
    public int getNbTransactions()  { return nbTransactions; }
}