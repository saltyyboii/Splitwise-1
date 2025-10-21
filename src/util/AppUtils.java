package util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utility helper methods for the application
 */
public class AppUtils {

    // Date formatters
    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DISPLAY_DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    public static final DateTimeFormatter DISPLAY_DATE_TIME_FORMATTER = DateTimeFormatter
            .ofPattern("MMM dd, yyyy HH:mm");

    // Decimal formatter for currency
    public static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("#,##0.00");

    /**
     * Hash password using SHA-256
     */
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(password.getBytes());

            // Convert bytes to hex string
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1)
                    hexString.append('0');
                hexString.append(hex);
            }

            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            System.err.println("Error hashing password: " + e.getMessage());
            return null;
        }
    }

    /**
     * Validate email format
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }

    /**
     * Validate phone number
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return true; // Phone is optional
        }
        String phoneRegex = "^[+]?[0-9\\s\\-()]+$";
        return phone.matches(phoneRegex) && phone.replaceAll("[^0-9]", "").length() >= 10;
    }

    /**
     * Format currency amount
     */
    public static String formatCurrency(String currencyCode, double amount) {
        String symbol = getCurrencySymbol(currencyCode);
        return symbol + " " + CURRENCY_FORMAT.format(amount);
    }

    /**
     * Get currency symbol
     */
    public static String getCurrencySymbol(String currencyCode) {
        switch (currencyCode.toUpperCase()) {
            case "INR":
                return "₹";
            case "USD":
                return "$";
            case "EUR":
                return "€";
            case "GBP":
                return "£";
            case "JPY":
                return "¥";
            case "CNY":
                return "¥";
            case "CAD":
                return "C$";
            case "AUD":
                return "A$";
            case "SGD":
                return "S$";
            case "AED":
                return "د.إ";
            default:
                return currencyCode;
        }
    }

    /**
     * Format date time for display
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null)
            return "";
        return dateTime.format(DISPLAY_DATE_TIME_FORMATTER);
    }

    /**
     * Format date for display
     */
    public static String formatDate(LocalDateTime dateTime) {
        if (dateTime == null)
            return "";
        return dateTime.format(DISPLAY_DATE_FORMATTER);
    }

    /**
     * Validate amount (must be positive)
     */
    public static boolean isValidAmount(double amount) {
        return amount > 0;
    }

    /**
     * Round amount to 2 decimal places
     */
    public static double roundAmount(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }

    /**
     * Check if string is null or empty
     */
    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Get safe string (replace null with empty string)
     */
    public static String getSafeString(String str) {
        return str == null ? "" : str.trim();
    }
}
