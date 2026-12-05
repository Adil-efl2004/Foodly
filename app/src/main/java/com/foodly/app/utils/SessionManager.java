package com.foodly.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.foodly.app.models.User;

/**
 * Manages user authentication session using SharedPreferences.
 */
public class SessionManager {
    private static final String PREF_NAME = "foodly_session";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_ADDRESS = "user_address";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    /**
     * Saves user session data after login or registration.
     */
    public void createLoginSession(User user) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_USER_ID, user.getId());
        editor.putString(KEY_USER_NAME, user.getFullName());
        editor.putString(KEY_USER_EMAIL, user.getEmail());
        editor.putString(KEY_USER_ADDRESS, user.getAddress());
        editor.apply();
    }

    public void updateUserProfile(String fullName, String address) {
        editor.putString(KEY_USER_NAME, fullName);
        editor.putString(KEY_USER_ADDRESS, address);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public int getUserId() {
        return prefs.getInt(KEY_USER_ID, -1);
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "Guest");
    }

    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, "");
    }

    public String getUserAddress() {
        String address = prefs.getString(KEY_USER_ADDRESS, "Casablanca, Morocco");
        return (address == null || address.trim().isEmpty()) ? "Casablanca, Morocco" : address;
    }

    /**
     * Clears session data on logout.
     */
    public void logout() {
        editor.clear();
        editor.apply();
    }
}
