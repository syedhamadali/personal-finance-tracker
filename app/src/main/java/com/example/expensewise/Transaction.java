package com.example.expensewise;

public class Transaction {
    private String title;
    private String subtitle;
    private String amount;
    private boolean isIncome;

    public Transaction(String title, String subtitle, String amount, boolean isIncome) {
        this.title = title;
        this.subtitle = subtitle;
        this.amount = amount;
        this.isIncome = isIncome;
    }

    public String getTitle() { return title; }
    public String getSubtitle() { return subtitle; }
    public String getAmount() { return amount; }
    public boolean isIncome() { return isIncome; }
}
