package com.expensetracker.model;
import java.time.LocalDate;
public class Transaction {
    private int transactionId;
    private double amount;
    private String category;
    private String description;
    private LocalDate transactionDate;

    public Transaction(double amount, String category,
                       String description, LocalDate transactionDate) {

        this.amount = amount;
        this.category = category;
        this.description = description;
        this.transactionDate = transactionDate;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public double getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }
}
