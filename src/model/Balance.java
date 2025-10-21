package model;

/**
 * Balance model representing how much one user owes another
 */
public class Balance {
    private int userId1;
    private int userId2;
    private double amount;
    private String currency;
    private String userName1;
    private String userName2;
    private int userId; // For simplified balance display
    private String userName; // For simplified balance display
    private boolean owedByCurrentUser; // True if current user owes, false if owed to user

    // Constructors
    public Balance() {
    }

    public Balance(int userId1, int userId2, double amount, String currency) {
        this.userId1 = userId1;
        this.userId2 = userId2;
        this.amount = amount;
        this.currency = currency;
    }

    // Getters and Setters
    public int getUserId1() {
        return userId1;
    }

    public void setUserId1(int userId1) {
        this.userId1 = userId1;
    }

    public int getUserId2() {
        return userId2;
    }

    public void setUserId2(int userId2) {
        this.userId2 = userId2;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getUserName1() {
        return userName1;
    }

    public void setUserName1(String userName1) {
        this.userName1 = userName1;
    }

    public String getUserName2() {
        return userName2;
    }

    public void setUserName2(String userName2) {
        this.userName2 = userName2;
    }

    // New methods for simplified balance display
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public boolean isOwedByCurrentUser() {
        return owedByCurrentUser;
    }

    public void setOwedByCurrentUser(boolean owedByCurrentUser) {
        this.owedByCurrentUser = owedByCurrentUser;
    }

    /**
     * Get formatted balance description
     * Positive amount means userId1 owes userId2
     * Negative amount means userId2 owes userId1
     */
    public String getBalanceDescription() {
        String name1 = userName1 != null ? userName1 : "User#" + userId1;
        String name2 = userName2 != null ? userName2 : "User#" + userId2;

        if (amount > 0) {
            return name1 + " owes " + name2 + " " + currency + " " + String.format("%.2f", Math.abs(amount));
        } else if (amount < 0) {
            return name2 + " owes " + name1 + " " + currency + " " + String.format("%.2f", Math.abs(amount));
        } else {
            return name1 + " and " + name2 + " are settled up";
        }
    }

    @Override
    public String toString() {
        return getBalanceDescription();
    }
}
