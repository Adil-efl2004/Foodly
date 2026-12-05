package com.foodly.app.models;

public class Restaurant {
    private int id;
    private String name;
    private String cuisineType;
    private double rating;
    private String deliveryTime;
    private double deliveryFee;
    private String description;
    private String imageKey;

    public Restaurant() {}

    public Restaurant(int id, String name, String cuisineType, double rating,
                      String deliveryTime, double deliveryFee, String description, String imageKey) {
        this.id = id;
        this.name = name;
        this.cuisineType = cuisineType;
        this.rating = rating;
        this.deliveryTime = deliveryTime;
        this.deliveryFee = deliveryFee;
        this.description = description;
        this.imageKey = imageKey;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCuisineType() { return cuisineType; }
    public void setCuisineType(String cuisineType) { this.cuisineType = cuisineType; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public String getDeliveryTime() { return deliveryTime; }
    public void setDeliveryTime(String deliveryTime) { this.deliveryTime = deliveryTime; }

    public double getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(double deliveryFee) { this.deliveryFee = deliveryFee; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageKey() { return imageKey; }
    public void setImageKey(String imageKey) { this.imageKey = imageKey; }
}
