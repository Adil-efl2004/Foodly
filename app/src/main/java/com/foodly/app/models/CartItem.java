package com.foodly.app.models;

public class CartItem {
    private int id;
    private int userId;
    private int productId;
    private int restaurantId;
    private String productName;
    private double unitPrice;
    private int quantity;
    private String imageKey;

    public CartItem() {}

    public CartItem(int id, int userId, int productId, int restaurantId,
                    String productName, double unitPrice, int quantity, String imageKey) {
        this.id = id;
        this.userId = userId;
        this.productId = productId;
        this.restaurantId = restaurantId;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.imageKey = imageKey;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public int getRestaurantId() { return restaurantId; }
    public void setRestaurantId(int restaurantId) { this.restaurantId = restaurantId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getImageKey() { return imageKey; }
    public void setImageKey(String imageKey) { this.imageKey = imageKey; }

    public double getTotalPrice() {
        return unitPrice * quantity;
    }
}
