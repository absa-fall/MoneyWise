package com.moneywise.model;

public class Transaction {
    private int id;
    private String description;
    private double montant;
    private String type;
    private String categorie;

    public Transaction(int id, String description, double montant, String type, String categorie) {
        this.id          = id;
        this.description = description;
        this.montant     = montant;
        this.type        = type;
        this.categorie   = categorie;
    }

    // Getters
    public int getId()             { return id; }
    public String getDescription() { return description; }
    public double getMontant()     { return montant; }
    public String getType()        { return type; }
    public String getCategorie()   { return categorie; }

    // Setters
    public void setId(int id)                  { this.id = id; }
    public void setDescription(String description) { this.description = description; }
    public void setMontant(double montant)     { this.montant = montant; }
    public void setType(String type)           { this.type = type; }
    public void setCategorie(String categorie) { this.categorie = categorie; }
}