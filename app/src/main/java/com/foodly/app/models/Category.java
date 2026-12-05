package com.foodly.app.models;

public class Category {
    private int id;
    private String name;
    private String imageKey;

    public Category() {}

    public Category(int id, String name, String imageKey) {
        this.id = id;
        this.name = name;
        this.imageKey = imageKey;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getImageKey() { return imageKey; }
    public void setImageKey(String imageKey) { this.imageKey = imageKey; }
}
