package model;

import java.time.LocalDateTime;

/**
 * Settlement model representing money settlements between users
 */
public class Settlement {
    private int id;
    private int fromUserId;
    private int toUserId;
    private double amount;
    private LocalDateTime date;
    private String status;
    private Integer groupId;
    private String currency;
    private String description;
    private LocalDateTime createdAt;

    // Constructors
    public Settlement() {
        this.status = "COMPLETED";
        this.date = LocalDateTime.now();
    }

    public Settlement(int fromUserId, int toUserId, double amount, String currency) {
        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
        this.amount = amount;
        this.currency = currency;
        this.status = "COMPLETED";
        this.date = LocalDateTime.now();
    }

    public Settlement(int fromUserId, int toUserId, double amount,
            Integer groupId, String currency, String description) {
        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
        this.amount = amount;
        this.groupId = groupId;
        this.currency = currency;
        this.description = description;
        this.status = "COMPLETED";
        this.date = LocalDateTime.now();
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getFromUserId() {
        return fromUserId;
    }

    public void setFromUserId(int fromUserId) {
        this.fromUserId = fromUserId;
    }

    public int getToUserId() {
        return toUserId;
    }

    public void setToUserId(int toUserId) {
        this.toUserId = toUserId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getGroupId() {
        return groupId;
    }

    public void setGroupId(Integer groupId) {
        this.groupId = groupId;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Settlement: " + currency + " " + String.format("%.2f", amount) +
                " from User#" + fromUserId + " to User#" + toUserId;
    }
}
