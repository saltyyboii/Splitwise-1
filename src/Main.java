import view.LoginFrame;
import view.components.ModernDialog;

import javax.swing.*;

/**
 * Main entry point for the Splitwise Application
 * 
 * A full-featured expense sharing application with:
 * - Modern Apple-style Java Swing UI
 * - User authentication and registration
 * - Expense tracking and splitting
 * - Balance calculations and settlements
 * - Multi-currency support
 * - Expense history and analytics
 * 
 * @author Splitwise Team
 * @version 1.0
 */
public class Main {

    public static void main(String[] args) {
        // Set system look and feel for native appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            // Additional UI customizations
            UIManager.put("Button.font", new java.awt.Font("SF Pro Display", java.awt.Font.PLAIN, 14));
            UIManager.put("Label.font", new java.awt.Font("SF Pro Display", java.awt.Font.PLAIN, 14));
            UIManager.put("TextField.font", new java.awt.Font("SF Pro Display", java.awt.Font.PLAIN, 14));

        } catch (Exception e) {
            System.err.println("Could not set system look and feel: " + e.getMessage());
        }

        // Show splash message
        System.out.println("========================================");
        System.out.println("    Splitwise - Expense Sharing App    ");
        System.out.println("========================================");
        System.out.println("Starting application...");
        System.out.println();

        // Launch the application on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                // Create and show the login frame
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);

                System.out.println("✓ Application started successfully!");
                System.out.println("✓ Login window is now open");
                System.out.println();
                System.out.println("Default test accounts:");
                System.out.println("- Email: john.doe@email.com | Password: password123");
                System.out.println("- Email: jane.smith@email.com | Password: password123");
                System.out.println();

            } catch (Exception e) {
                System.err.println("✗ Error starting application: " + e.getMessage());
                e.printStackTrace();

                // Create a temporary frame for the dialog
                JFrame tempFrame = new JFrame();
                tempFrame.setVisible(false);

                ModernDialog.showError(tempFrame,
                        "Startup Error",
                        "Failed to start the application.\n\n" +
                                "Please check:\n" +
                                "• MySQL server is running\n" +
                                "• Database 'splitwise_app' exists\n" +
                                "• MySQL connector JAR is in lib/ folder\n\n" +
                                "Error: " + e.getMessage());

                tempFrame.dispose();

                System.exit(1);
            }
        });
    }
}
