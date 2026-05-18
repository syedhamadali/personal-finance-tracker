package com.example.expensewise.model;

import com.google.gson.annotations.SerializedName;

public class TransactionApi {
    @SerializedName("id")
    private int id;

    @SerializedName("amount")
    private double amount;

    @SerializedName("type")
    private String type;

    @SerializedName("note")
    private String note;

    @SerializedName("date")
    private String date;

    @SerializedName("payment_method")
    private String paymentMethod;

    @SerializedName("category")
    private Category category;

    public int getId() { return id; }
    public double getAmount() { return amount; }
    public String getType() { return type; }
    public String getNote() { return note; }
    public String getDate() { return date; }
    public String getPaymentMethod() { return paymentMethod != null ? paymentMethod : "Cash"; }
    public Category getCategory() { return category; }

    public static class Category {
        @SerializedName("id")
        private int id;

        @SerializedName("name")
        private String name;

        @SerializedName("icon")
        private String icon;

        @SerializedName("color")
        private String color;

        public int getId() { return id; }
        public String getName() { return name; }
        public String getIcon() { return icon; }
        public String getColor() { return color; }
    }
}
