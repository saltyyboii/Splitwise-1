package model;

import java.time.LocalDateTime;

/**
 * Expense model representing individual expenses
 */
public class Expense {
    private int id;
    private Integer groupId;
    private int payerId;
    private double amount;
    private String category;
    private String description;
    private LocalDateTime date;
    private String currency;
    private SplitType splitType;
    private boolean isSettled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Split type enum
    public enum SplitType {
        EQUAL, EXACT, PERCENTAGE, ITEMIZED
    }

    // Constructors
    public Expense() {
        this.splitType = SplitType.EQUAL;
        this.isSettled = false;
    }

    public Expense(int payerId, double amount, String category, String description, String currency) {
        this.payerId = payerId;
        this.amount = amount;
        this.category = category;
        this.description = description;
        this.currency = currency;
        this.splitType = SplitType.EQUAL;
        this.isSettled = false;
        this.date = LocalDateTime.now();
    }

    public Expense(Integer groupId, int payerId, double amount, String category,
            String description, String currency, SplitType splitType) {
        this.groupId = groupId;
        this.payerId = payerId;
        this.amount = amount;
        this.category = category;
        this.description = description;
        this.currency = currency;
        this.splitType = splitType;
        this.isSettled = false;
        this.date = LocalDateTime.now();
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Integer getGroupId() {
        return groupId;
    }

    public void setGroupId(Integer groupId) {
        this.groupId = groupId;
    }

    public int getPayerId() {
        return payerId;
    }

    public void setPayerId(int payerId) {
        this.payerId = payerId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public SplitType getSplitType() {
        return splitType;
    }

    public void setSplitType(SplitType splitType) {
        this.splitType = splitType;
    }

    public boolean isSettled() {
        return isSettled;
    }

    public void setSettled(boolean settled) {
        isSettled = settled;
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

    @Override
    public String toString() {
        return description + " - " + currency + " " + String.format("%.2f", amount);
    }
}
