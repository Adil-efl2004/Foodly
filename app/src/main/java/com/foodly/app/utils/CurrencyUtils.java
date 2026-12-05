package com.foodly.app.utils;

import java.util.Locale;

/**
 * Formats prices in Moroccan Dirham (MAD / DH).
 */
public class CurrencyUtils {
    public static String formatMAD(double amount) {
        return String.format(Locale.US, "%.2f DH", amount);
    }
}
