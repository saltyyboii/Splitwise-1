package model;

import java.time.LocalDateTime;

/**
 * Currency model for managing different currencies and exchange rates
 */
public class Currency {
    private int id;
    private String code;
    private String name;
    private String symbol;
    private double exchangeRateToINR;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public Currency() {
    }

    public Currency(int id, String code, String name, String symbol, double exchangeRateToINR) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.symbol = symbol;
        this.exchangeRateToINR = exchangeRateToINR;
    }

    public Currency(String code, String name, String symbol, double exchangeRateToINR) {
        this.code = code;
        this.name = name;
        this.symbol = symbol;
        this.exchangeRateToINR = exchangeRateToINR;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public double getExchangeRateToINR() {
        return exchangeRateToINR;
    }

    public void setExchangeRateToINR(double exchangeRateToINR) {
        this.exchangeRateToINR = exchangeRateToINR;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Convert amount from this currency to INR
     */
    public double convertToINR(double amount) {
        return amount * exchangeRateToINR;
    }

    /**
     * Convert amount from INR to this currency
     */
    public double convertFromINR(double amountInINR) {
        return amountInINR / exchangeRateToINR;
    }

    /**
     * Convert amount from this currency to another currency
     */
    public double convertTo(Currency targetCurrency, double amount) {
        double inrAmount = convertToINR(amount);
        return targetCurrency.convertFromINR(inrAmount);
    }

    @Override
    public String toString() {
        return code + " - " + name + " (" + symbol + ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        Currency currency = (Currency) obj;
        return code.equals(currency.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }
}
