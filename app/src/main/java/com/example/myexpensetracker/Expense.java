package com.example.myexpensetracker;

import java.io.Serializable;

public class Expense implements Serializable {
    private String id;
    private String name;
    private double amount;
    private String category;
    private String date;

    public Expense() {
        this.id = String.valueOf(System.currentTimeMillis());
    }

    public Expense(String id, String name, double amount, String category, String date) {
        this.id = id;
        this.name = name;
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public double getAmount() { return amount; }
    public String getCategory() { return category; }
    public String getDate() { return date; }

    // Setters
    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setCategory(String category) { this.category = category; }
    public void setDate(String date) { this.date = date; }
}