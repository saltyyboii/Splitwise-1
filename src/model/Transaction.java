package model;

import java.time.LocalDateTime;

/**
 * Transaction model for tracking all money movements
 */
public class Transaction {
    private int id;
    private int payerId;
    private int receiverId;
    private double amount;
    private TransactionType transactionType;
    private Integer referenceId;
    private LocalDateTime transactionDate;
    private String currency;
    private String description;

    // Additional fields for new transaction structure
    private int fromUserId;
    private int toUserId;
    private String paymentMethod;
    private String notes;
    private String status;

    // Transaction type enum
    public enum TransactionType {
        EXPENSE, SETTLEMENT, REFUND
    }

    // Constructors
    public Transaction() {
        this.transactionType = TransactionType.EXPENSE;
        this.transactionDate = LocalDateTime.now();
        this.status = "PENDING";
    }

    public Transaction(int payerId, int receiverId, double amount,
            TransactionType transactionType, String currency) {
        this.payerId = payerId;
        this.receiverId = receiverId;
        this.amount = amount;
        this.transactionType = transactionType;
        this.currency = currency;
        this.transactionDate = LocalDateTime.now();
        this.status = "PENDING";
    }

    public Transaction(int payerId, int receiverId, double amount,
            TransactionType transactionType, Integer referenceId,
            String currency, String description) {
        this.payerId = payerId;
        this.receiverId = receiverId;
        this.amount = amount;
        this.transactionType = transactionType;
        this.referenceId = referenceId;
        this.currency = currency;
        this.description = description;
        this.transactionDate = LocalDateTime.now();
        this.status = "PENDING";
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPayerId() {
        return payerId;
    }

    public void setPayerId(int payerId) {
        this.payerId = payerId;
    }

    public int getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(int receiverId) {
        this.receiverId = receiverId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(TransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public Integer getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(Integer referenceId) {
        this.referenceId = referenceId;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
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

    // New getters and setters
    public int getFromUserId() {
        return fromUserId != 0 ? fromUserId : payerId;
    }

    public void setFromUserId(int fromUserId) {
        this.fromUserId = fromUserId;
        this.payerId = fromUserId; // Keep in sync
    }

    public int getToUserId() {
        return toUserId != 0 ? toUserId : receiverId;
    }

    public void setToUserId(int toUserId) {
        this.toUserId = toUserId;
        this.receiverId = toUserId; // Keep in sync
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getNotes() {
        return notes != null ? notes : description;
    }

    public void setNotes(String notes) {
        this.notes = notes;
        this.description = notes; // Keep in sync
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return transactionType + ": " + currency + " " + String.format("%.2f", amount) +
                " (Payer: " + payerId + ", Receiver: " + receiverId + ")";
    }
}
