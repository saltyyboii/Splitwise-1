package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton DatabaseConnection utility for managing MySQL connections
 */
public class DatabaseConnection {
    // Database configuration
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/splitwise_app?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USERNAME = "root";
    private static final String PASSWORD = ""; // Change if needed
    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";

    // Singleton instance
    private static DatabaseConnection instance;
    private Connection connection;

    // Private constructor
    private DatabaseConnection() {
        try {
            // Load MySQL JDBC driver
            Class.forName(DRIVER_CLASS);

            // Set connection properties
            Properties properties = new Properties();
            properties.setProperty("user", USERNAME);
            properties.setProperty("password", PASSWORD);
            properties.setProperty("useSSL", "false");
            properties.setProperty("allowPublicKeyRetrieval", "true");
            properties.setProperty("serverTimezone", "UTC");
            properties.setProperty("autoReconnect", "true");
            properties.setProperty("useUnicode", "true");
            properties.setProperty("characterEncoding", "UTF-8");

            // Establish connection
            this.connection = DriverManager.getConnection(JDBC_URL, properties);
            System.out.println("✓ Database connection established successfully!");

        } catch (ClassNotFoundException e) {
            System.err.println("✗ MySQL JDBC Driver not found!");
            System.err.println("Please ensure mysql-connector-j-8.x.jar is in the lib folder");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("✗ Failed to establish database connection!");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Get singleton instance
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Get database connection
     */
    public Connection getConnection() {
        try {
            // Check if connection is closed or invalid
            if (connection == null || connection.isClosed()) {
                // Reconnect
                instance = new DatabaseConnection();
            }
        } catch (SQLException e) {
            System.err.println("Error checking connection status: " + e.getMessage());
        }
        return connection;
    }

    /**
     * Close database connection
     */
    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Database connection closed.");
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }

    /**
     * Test database connection
     */
    public boolean testConnection() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
