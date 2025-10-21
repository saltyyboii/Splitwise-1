package model;

import java.time.LocalDateTime;

/**
 * ExpenseItem model for itemized expenses
 */
public class ExpenseItem {
    private int id;
    private int expenseId;
    private String itemName;
    private double itemPrice;
    private int assignedToUserId;
    private int quantity;
    private LocalDateTime createdAt;

    // Constructors
    public ExpenseItem() {
        this.quantity = 1;
    }

    public ExpenseItem(int expenseId, String itemName, double itemPrice, int assignedToUserId) {
        this.expenseId = expenseId;
        this.itemName = itemName;
        this.itemPrice = itemPrice;
        this.assignedToUserId = assignedToUserId;
        this.quantity = 1;
    }

    public ExpenseItem(int expenseId, String itemName, double itemPrice,
            int assignedToUserId, int quantity) {
        this.expenseId = expenseId;
        this.itemName = itemName;
        this.itemPrice = itemPrice;
        this.assignedToUserId = assignedToUserId;
        this.quantity = quantity;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getExpenseId() {
        return expenseId;
    }

    public void setExpenseId(int expenseId) {
        this.expenseId = expenseId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public double getItemPrice() {
        return itemPrice;
    }

    public void setItemPrice(double itemPrice) {
        this.itemPrice = itemPrice;
    }

    public int getAssignedToUserId() {
        return assignedToUserId;
    }

    public void setAssignedToUserId(int assignedToUserId) {
        this.assignedToUserId = assignedToUserId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Calculate total price for this item (price * quantity)
     */
    public double getTotalPrice() {
        return itemPrice * quantity;
    }

    @Override
    public String toString() {
        return itemName + " x" + quantity + " - " + String.format("%.2f", getTotalPrice());
    }
}
