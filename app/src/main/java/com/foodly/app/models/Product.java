package com.foodly.app.models;

public class Product {
    private int id;
    private int restaurantId;
    private int categoryId;
    private String categoryName;
    private String name;
    private String description;
    private double price;
    private String imageKey;
    private boolean isPopular;

    public Product() {}

    public Product(int id, int restaurantId, int categoryId, String categoryName,
                   String name, String description, double price, String imageKey, boolean isPopular) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.name = name;
        this.description = description;
        this.price = price;
        this.imageKey = imageKey;
        this.isPopular = isPopular;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getRestaurantId() { return restaurantId; }
    public void setRestaurantId(int restaurantId) { this.restaurantId = restaurantId; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getImageKey() { return imageKey; }
    public void setImageKey(String imageKey) { this.imageKey = imageKey; }

    public boolean isPopular() { return isPopular; }
    public void setPopular(boolean popular) { isPopular = popular; }
}
