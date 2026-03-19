package com.moneywise.model;

public class AdminTransaction {
    private int id;
    private String username;
    private String description;
    private double montant;
    private String type;
    private String categorie;

    public AdminTransaction(int id, String username, String description,
                            double montant, String type, String categorie) {
        this.id          = id;
        this.username    = username;
        this.description = description;
        this.montant     = montant;
        this.type        = type;
        this.categorie   = categorie;
    }

    public int getId()             { return id; }
    public String getUsername()    { return username; }
    public String getDescription() { return description; }
    public double getMontant()     { return montant; }
    public String getType()        { return type; }
    public String getCategorie()   { return categorie; }
}