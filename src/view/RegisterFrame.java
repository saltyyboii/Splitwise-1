package view;

import controller.UserController;
import model.User;
import util.AppUtils;
import view.components.ModernDialog;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Ultra-Modern Register Frame with stunning animations and glass morphism
 */
public class RegisterFrame extends JFrame {
    private UserController userController;
    private LoginFrame loginFrame;
    private JTextField nameField, emailField, phoneField;
    private JPasswordField passwordField, confirmPasswordField;
    private JComboBox<String> currencyComboBox;
    private JButton registerButton, backButton;

    // Modern vibrant color scheme (matching LoginFrame)
    private static final Color PRIMARY_COLOR = new Color(99, 102, 241); // Indigo
    private static final Color SECONDARY_COLOR = new Color(236, 72, 153); // Pink
    private static final Color ACCENT_COLOR = new Color(139, 92, 246); // Purple
    private static final Color SUCCESS_COLOR = new Color(34, 197, 94); // Green
    private static final Color TEXT_COLOR = new Color(30, 30, 30);
    private static final Color LIGHT_TEXT = new Color(156, 163, 175);

    // For animations
    private Color currentRegisterButtonColor = SUCCESS_COLOR;
    private float iconRotation = 0f;
    private Timer iconAnimationTimer;

    public RegisterFrame(LoginFrame loginFrame) {
        this.loginFrame = loginFrame;
        this.userController = new UserController();
        initComponents();
    }

    private void initComponents() {
        setTitle("Splitwise - Create Account");
        setSize(600, 850);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Modern animated gradient background with floating shapes (matching
        // LoginFrame)
        JPanel mainPanel = new JPanel() {
            private float animationPhase = 0f;

            {
                // Background animation timer
                Timer bgTimer = new Timer(50, e -> {
                    animationPhase += 0.02f;
                    if (animationPhase > Math.PI * 2)
                        animationPhase = 0;
                    repaint();
                });
                bgTimer.start();
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth(), h = getHeight();

                // Multi-color animated gradient (reversed for variety)
                Color[] colors = { SECONDARY_COLOR, ACCENT_COLOR, PRIMARY_COLOR };
                float[] fractions = { 0.0f, 0.5f, 1.0f };

                int offset = (int) (Math.sin(animationPhase) * 100);
                LinearGradientPaint gradient = new LinearGradientPaint(
                        0, 0, w + offset, h, fractions, colors);
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, w, h);

                // Floating animated circles
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f));

                // Circle 1
                int x1 = (int) (80 + Math.cos(animationPhase * 1.1) * 60);
                int y1 = (int) (200 + Math.sin(animationPhase * 0.9) * 40);
                g2d.setColor(Color.WHITE);
                g2d.fillOval(x1, y1, 280, 280);

                // Circle 2
                int x2 = (int) (w - 180 + Math.sin(animationPhase * 1.3) * 50);
                int y2 = (int) (h - 250 + Math.cos(animationPhase) * 45);
                g2d.fillOval(x2, y2, 320, 320);

                // Circle 3
                int x3 = (int) (w / 2 - 80 + Math.cos(animationPhase * 1.6) * 35);
                int y3 = (int) (h / 2 + Math.sin(animationPhase * 1.4) * 50);
                g2d.fillOval(x3, y3, 220, 220);

                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
            }
        };
        mainPanel.setLayout(new GridBagLayout());

        // Modern glass-morphism card with advanced effects
        JPanel registerCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                // Multi-layer shadow for depth
                int shadowLayers = 4;
                for (int i = shadowLayers; i > 0; i--) {
                    int alpha = 10 + (i * 5);
                    int offset = i * 3;
                    g2d.setColor(new Color(0, 0, 0, alpha));
                    g2d.fillRoundRect(offset, offset, getWidth() - 10, getHeight() - 10, 35, 35);
                }

                // Glass morphism effect
                g2d.setColor(new Color(255, 255, 255, 245));
                g2d.fillRoundRect(0, 0, getWidth() - 10, getHeight() - 10, 35, 35);

                // Subtle border with gradient
                GradientPaint borderGradient = new GradientPaint(
                        0, 0, new Color(255, 255, 255, 180),
                        getWidth(), getHeight(), new Color(255, 255, 255, 80));
                g2d.setPaint(borderGradient);
                g2d.setStroke(new BasicStroke(2f));
                g2d.drawRoundRect(1, 1, getWidth() - 12, getHeight() - 12, 35, 35);
            }
        };
        registerCard.setOpaque(false);
        registerCard.setPreferredSize(new Dimension(480, 720));
        registerCard.setLayout(new BoxLayout(registerCard, BoxLayout.Y_AXIS));

        // Add spacing from top
        registerCard.add(Box.createVerticalStrut(25));

        // Animated icon (User Plus)
        JLabel iconLabel = new JLabel() {
            {
                // Icon pulse animation
                iconAnimationTimer = new Timer(30, e -> {
                    iconRotation += 0.02f;
                    if (iconRotation > Math.PI * 2)
                        iconRotation = 0;
                    repaint();
                });
                iconAnimationTimer.start();
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int size = 70;
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;

                // Animated gradient (pulsing)
                float pulse = (float) (Math.sin(iconRotation * 2) * 0.3 + 0.7);
                Color c1 = new Color(
                        (int) (SUCCESS_COLOR.getRed() * pulse),
                        (int) (SUCCESS_COLOR.getGreen() * pulse),
                        (int) (SUCCESS_COLOR.getBlue() * pulse));
                Color c2 = new Color(
                        (int) (PRIMARY_COLOR.getRed() * pulse),
                        (int) (PRIMARY_COLOR.getGreen() * pulse),
                        (int) (PRIMARY_COLOR.getBlue() * pulse));

                GradientPaint iconGradient = new GradientPaint(x, y, c1, x + size, y + size, c2);
                g2d.setPaint(iconGradient);
                g2d.fillOval(x, y, size, size);

                // User icon
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 38));
                FontMetrics fm = g2d.getFontMetrics();
                String symbol = "👤";
                int textX = x + (size - fm.stringWidth(symbol)) / 2;
                int textY = y + ((size - fm.getHeight()) / 2) + fm.getAscent();
                g2d.drawString(symbol, textX, textY);
            }
        };
        iconLabel.setPreferredSize(new Dimension(100, 80));
        iconLabel.setMaximumSize(new Dimension(100, 80));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerCard.add(iconLabel);

        registerCard.add(Box.createVerticalStrut(10));

        // Modern gradient title
        JLabel titleLabel = new JLabel("Create Account") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint textGradient = new GradientPaint(
                        0, 0, SUCCESS_COLOR,
                        getWidth(), 0, PRIMARY_COLOR);
                g2d.setPaint(textGradient);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 32));

                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth("Create Account")) / 2;
                int y = fm.getAscent();

                g2d.setColor(new Color(0, 0, 0, 30));
                g2d.drawString("Create Account", x + 2, y + 2);

                g2d.setPaint(textGradient);
                g2d.drawString("Create Account", x, y);
            }
        };
        titleLabel.setPreferredSize(new Dimension(400, 40));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerCard.add(titleLabel);

        registerCard.add(Box.createVerticalStrut(5));

        JLabel subtitleLabel = new JLabel("✨ Join the community ✨", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(LIGHT_TEXT);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerCard.add(subtitleLabel);

        registerCard.add(Box.createVerticalStrut(25));

        // Name field
        addModernField(registerCard, "👤  Full Name", nameField = createModernTextField(), 400, 48);
        registerCard.add(Box.createVerticalStrut(15));

        // Email field
        addModernField(registerCard, "📧  Email Address", emailField = createModernTextField(), 400, 48);
        registerCard.add(Box.createVerticalStrut(15));

        // Phone field
        addModernField(registerCard, "📱  Phone Number (Optional)", phoneField = createModernTextField(), 400, 48);
        registerCard.add(Box.createVerticalStrut(15));

        // Currency dropdown
        JPanel currencyPanel = new JPanel();
        currencyPanel.setLayout(new BoxLayout(currencyPanel, BoxLayout.Y_AXIS));
        currencyPanel.setOpaque(false);
        currencyPanel.setMaximumSize(new Dimension(400, 75));
        currencyPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel currencyLabel = new JLabel("💰  Currency Preference");
        currencyLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        currencyLabel.setForeground(TEXT_COLOR);
        currencyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        currencyPanel.add(currencyLabel);

        currencyPanel.add(Box.createVerticalStrut(8));

        String[] currencies = { "INR", "USD", "EUR", "GBP", "JPY", "CAD", "AUD", "SGD" };
        currencyComboBox = new JComboBox<>(currencies);
        currencyComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        currencyComboBox.setBackground(new Color(248, 250, 252));
        currencyComboBox.setMaximumSize(new Dimension(400, 48));
        currencyComboBox.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(226, 232, 240), 18, 1),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)));
        currencyPanel.add(currencyComboBox);
        registerCard.add(currencyPanel);
        registerCard.add(Box.createVerticalStrut(15));

        // Password field
        addModernField(registerCard, "🔒  Password", passwordField = createModernPasswordField(), 400, 48);
        registerCard.add(Box.createVerticalStrut(15));

        // Confirm password
        addModernField(registerCard, "🔐  Confirm Password", confirmPasswordField = createModernPasswordField(), 400,
                48);
        registerCard.add(Box.createVerticalStrut(25));

        // Register button with gradient
        registerButton = createGradientButton("Create Account  ✨", SUCCESS_COLOR, PRIMARY_COLOR);
        registerButton.setMaximumSize(new Dimension(400, 52));
        registerButton.setFont(new Font("Segoe UI", Font.BOLD, 17));
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerButton.addActionListener(e -> handleRegister());

        // Hover animation
        registerButton.addMouseListener(new MouseAdapter() {
            Timer colorTimer;

            @Override
            public void mouseEntered(MouseEvent e) {
                if (colorTimer != null)
                    colorTimer.stop();
                colorTimer = new Timer(10, evt -> {
                    currentRegisterButtonColor = blendColors(currentRegisterButtonColor, ACCENT_COLOR, 0.15f);
                    registerButton.setBackground(currentRegisterButtonColor);
                    if (colorsEqual(currentRegisterButtonColor, ACCENT_COLOR)) {
                        colorTimer.stop();
                    }
                });
                colorTimer.start();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (colorTimer != null)
                    colorTimer.stop();
                colorTimer = new Timer(10, evt -> {
                    currentRegisterButtonColor = blendColors(currentRegisterButtonColor, SUCCESS_COLOR, 0.15f);
                    registerButton.setBackground(currentRegisterButtonColor);
                    if (colorsEqual(currentRegisterButtonColor, SUCCESS_COLOR)) {
                        colorTimer.stop();
                    }
                });
                colorTimer.start();
            }
        });

        registerCard.add(registerButton);
        registerCard.add(Box.createVerticalStrut(15));

        // Back to login link
        JPanel backPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        backPanel.setOpaque(false);
        backPanel.setMaximumSize(new Dimension(400, 30));

        JLabel backLabel = new JLabel("Already have an account?");
        backLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        backLabel.setForeground(LIGHT_TEXT);
        backPanel.add(backLabel);

        backButton = new JButton("Sign in");
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backButton.setForeground(SECONDARY_COLOR);
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(e -> {
            loginFrame.setVisible(true);
            dispose();
        });
        backButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                backButton.setForeground(PRIMARY_COLOR);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                backButton.setForeground(SECONDARY_COLOR);
            }
        });
        backPanel.add(backButton);

        registerCard.add(backPanel);
        registerCard.add(Box.createVerticalStrut(20));

        // Center the card
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        mainPanel.add(registerCard, gbc);

        // Add Enter key support
        KeyAdapter enterKeyListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    handleRegister();
                }
            }
        };
        nameField.addKeyListener(enterKeyListener);
        emailField.addKeyListener(enterKeyListener);
        phoneField.addKeyListener(enterKeyListener);
        passwordField.addKeyListener(enterKeyListener);
        confirmPasswordField.addKeyListener(enterKeyListener);

        add(mainPanel);
    }

    // Helper to add modern field with label
    private void addModernField(JPanel parent, String labelText, JTextField field, int width, int height) {
        JPanel fieldPanel = new JPanel();
        fieldPanel.setLayout(new BoxLayout(fieldPanel, BoxLayout.Y_AXIS));
        fieldPanel.setOpaque(false);
        fieldPanel.setMaximumSize(new Dimension(width, height + 30));
        fieldPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(TEXT_COLOR);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldPanel.add(label);

        fieldPanel.add(Box.createVerticalStrut(8));

        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setForeground(TEXT_COLOR);
        field.setBackground(new Color(248, 250, 252));
        field.setMaximumSize(new Dimension(width, height));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Focus effects
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBackground(new Color(255, 250, 252));
                field.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(SECONDARY_COLOR, 18, 2),
                        BorderFactory.createEmptyBorder(12, 18, 12, 18)));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBackground(new Color(248, 250, 252));
                field.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(new Color(226, 232, 240), 18, 1),
                        BorderFactory.createEmptyBorder(12, 18, 12, 18)));
            }
        });

        fieldPanel.add(field);
        parent.add(fieldPanel);
    }

    // Modern text field
    private JTextField createModernTextField() {
        JTextField field = new JTextField();
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(226, 232, 240), 18, 1),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)));
        return field;
    }

    // Modern password field
    private JPasswordField createModernPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(226, 232, 240), 18, 1),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)));
        return field;
    }

    // Create gradient button
    private JButton createGradientButton(String text, Color color1, Color color2) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gradient = new GradientPaint(0, 0, getBackground(), getWidth(), 0, color2);
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);

                // Glossy overlay
                GradientPaint gloss = new GradientPaint(
                        0, 0, new Color(255, 255, 255, 40),
                        0, getHeight() / 2, new Color(255, 255, 255, 0));
                g2d.setPaint(gloss);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight() / 2, 18, 18);

                g2d.setColor(new Color(0, 0, 0, 30));
                FontMetrics fm = g2d.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), textX + 1, textY + 1);

                g2d.setColor(getForeground());
                g2d.drawString(getText(), textX, textY);
            }
        };
        button.setBackground(color1);
        button.setForeground(Color.WHITE);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    // Color blending
    private Color blendColors(Color c1, Color c2, float ratio) {
        int r = (int) (c1.getRed() + (c2.getRed() - c1.getRed()) * ratio);
        int g = (int) (c1.getGreen() + (c2.getGreen() - c1.getGreen()) * ratio);
        int b = (int) (c1.getBlue() + (c2.getBlue() - c1.getBlue()) * ratio);
        return new Color(Math.max(0, Math.min(255, r)),
                Math.max(0, Math.min(255, g)),
                Math.max(0, Math.min(255, b)));
    }

    // Check color equality
    private boolean colorsEqual(Color c1, Color c2) {
        return Math.abs(c1.getRed() - c2.getRed()) < 5 &&
                Math.abs(c1.getGreen() - c2.getGreen()) < 5 &&
                Math.abs(c1.getBlue() - c2.getBlue()) < 5;
    }

    // Rounded border class
    private static class RoundedBorder extends javax.swing.border.AbstractBorder {
        private Color color;
        private int radius;
        private int thickness;

        RoundedBorder(Color color, int radius, int thickness) {
            this.color = color;
            this.radius = radius;
            this.thickness = thickness;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(color);
            g2d.setStroke(new BasicStroke(thickness));
            g2d.drawRoundRect(x + thickness / 2, y + thickness / 2,
                    width - thickness - 1, height - thickness - 1, radius, radius);
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(thickness + 2, thickness + 2, thickness + 2, thickness + 2);
        }
    }

    private void handleRegister() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String currency = (String) currencyComboBox.getSelectedItem();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        // Validation
        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            ModernDialog.showWarning(this, "Missing Information",
                    "Please fill in all required fields to create your account.");
            return;
        }

        if (!AppUtils.isValidEmail(email)) {
            ModernDialog.showWarning(this, "Invalid Email",
                    "Please enter a valid email address (e.g., user@example.com).");
            return;
        }

        if (!phone.isEmpty() && !AppUtils.isValidPhone(phone)) {
            ModernDialog.showWarning(this, "Invalid Phone Number",
                    "Please enter a valid phone number with country code (e.g., +1234567890).");
            return;
        }

        if (password.length() < 6) {
            ModernDialog.showWarning(this, "Weak Password",
                    "Password must be at least 6 characters long for security.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            ModernDialog.showError(this, "Password Mismatch",
                    "The passwords you entered don't match. Please try again.");
            return;
        }

        if (userController.emailExists(email)) {
            ModernDialog.showError(this, "Email Already Registered",
                    "This email is already registered. Please login or use a different email.");
            return;
        }

        // Create user
        User user = new User(name, email, password, currency, phone);

        if (userController.registerUser(user)) {
            ModernDialog.showSuccess(this, "Account Created! 🎉",
                    "Welcome " + name
                            + "! Your account has been created successfully.\nPlease login to start managing your expenses.");
            loginFrame.setVisible(true);
            dispose();
        } else {
            ModernDialog.showError(this, "Registration Failed",
                    "Failed to create your account. Please try again or contact support.");
        }
    }

    private void showError(String message) {
        ModernDialog.showError(this, "Error", message);
    }

    private void showSuccess(String message) {
        ModernDialog.showSuccess(this, "Success", message);
    }
}
