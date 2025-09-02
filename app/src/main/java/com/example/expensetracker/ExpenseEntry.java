package com.example.expensetracker;

public class ExpenseEntry {
    private String date;
    private float amount;

    public ExpenseEntry(String date, float amount) {
        this.date = date;
        this.amount = amount;
    }

    public String getDate() {
        return date;
    }

    public float getAmount() {
        return amount;
    }
}
