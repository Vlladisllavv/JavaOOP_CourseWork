package org.example.utils;

import java.time.LocalDate;

public class ValidationUtil {

    public static boolean isValidId(String id) {
        return id != null && !id.trim().isEmpty() && id.matches("^[A-Za-z0-9_-]+$");
    }

    public static boolean isValidName(String name) {
        return name != null && name.trim().length() >= 2 && name.trim().length() <= 100;
    }

    public static boolean isValidQuantity(double quantity) {
        return quantity >= 0 && quantity <= 1000000;
    }

    public static boolean isValidPrice(double price) {
        return price >= 0 && price <= 10000000;
    }

    public static boolean isValidDateRange(LocalDate arrival, LocalDate expiry) {
        if (arrival == null || expiry == null) return true;
        return !arrival.isAfter(expiry);
    }

    public static boolean isValidChemicalFormula(String formula) {
        if (formula == null || formula.trim().isEmpty()) return true;
        return formula.matches("^[A-Za-z0-9\\[\\](){}]+$");
    }

    public static String formatDouble(double value) {
        return String.format("%.2f", value);
    }

    public static String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }
}