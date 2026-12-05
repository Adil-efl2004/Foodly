package com.foodly.app.utils;

import com.foodly.app.R;

/**
 * Maps string image keys stored in SQLite to high-resolution food photography drawables.
 */
public class ImageUtils {
    public static int getDrawableForKey(String key) {
        if (key == null) return R.drawable.food_img_burger;
        switch (key.toLowerCase().trim()) {
            case "pizza":
                return R.drawable.food_img_pizza;
            case "tacos":
                return R.drawable.food_img_tacos;
            case "sushi":
                return R.drawable.food_img_sushi;
            case "pasta":
                return R.drawable.food_img_pasta;
            case "sandwiches":
            case "sandwich":
                return R.drawable.food_img_sandwich;
            case "salads":
            case "salad":
                return R.drawable.food_img_salad;
            case "desserts":
            case "dessert":
                return R.drawable.food_img_dessert;
            case "drinks":
            case "drink":
                return R.drawable.food_img_drink;
            case "burgers":
            case "burger":
            default:
                return R.drawable.food_img_burger;
        }
    }
}
