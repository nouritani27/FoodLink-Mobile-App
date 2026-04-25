package com.example.foodlink;

public class Donation {
    private int id;
    private int userId;
    private String foodName;
    private String description;
    private String quantity;
    private String expiryDate;
    private String location;
    private String status;

    public Donation(int id, int userId, String foodName, String description,
                    String quantity, String expiryDate, String location, String status) {
        this.id = id;
        this.userId = userId;
        this.foodName = foodName;
        this.description = description;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
        this.location = location;
        this.status = status;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getFoodName() { return foodName; }
    public String getDescription() { return description; }
    public String getQuantity() { return quantity; }
    public String getExpiryDate() { return expiryDate; }
    public String getLocation() { return location; }
    public String getStatus() { return status; }
}