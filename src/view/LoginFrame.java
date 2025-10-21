package view;

import controller.UserController;
import model.User;
import util.AppUtils;
import view.components.ModernDialog;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.prefs.Preferences;

/**
 * Modern Apple-style Login Frame with elegant gradient background
 * Features smooth animations, rounded corners, and clean typography
 */
public class LoginFrame extends JFrame {
    private UserController userController;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private Preferences prefs;

    // Modern vibrant color scheme
    private static final Color PRIMARY_COLOR = new Color(99, 102, 241); // Indigo
    private static final Color SECONDARY_COLOR = new Color(236, 72, 153); // Pink
    private static final Color ACCENT_COLOR = new Color(139, 92, 246); // Purple
    private static final Color SUCCESS_COLOR = new Color(34, 197, 94); // Green
    private static final Color TEXT_COLOR = new Color(30, 30, 30);
    private static final Color LIGHT_TEXT = new Color(156, 163, 175);

    // For smooth button transitions and animations
    private Color currentLoginButtonColor = PRIMARY_COLOR;
    private float iconRotation = 0f;
    private Timer iconAnimationTimer;

    public LoginFrame() {
        userController = new UserController();
        prefs = Preferences.userRoot().node(this.getClass().getName());
        initComponents();
        loadRememberedCredentials();
    }

    private void initComponents() {
        setTitle("Splitwise - Login");
        setSize(500, 650); // Increased size for better visibility
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel with solid blue background
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Solid blue background
                g2d.setColor(PRIMARY_COLOR);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new GridBagLayout());

        // Modern glass-morphism card with advanced effects
        JPanel loginCard = new JPanel() {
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

                // Glass morphism effect - semi-transparent white with blur effect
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
        loginCard.setOpaque(false);
        loginCard.setPreferredSize(new Dimension(430, 560));
        loginCard.setLayout(new BoxLayout(loginCard, BoxLayout.Y_AXIS));

        // Add spacing from top
        loginCard.add(Box.createVerticalStrut(30));

        // Custom Splitwise Icon
        JLabel logoLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int size = 70;
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;

                // Draw circular background with gradient
                GradientPaint iconGradient = new GradientPaint(
                        x, y, PRIMARY_COLOR,
                        x + size, y + size, SECONDARY_COLOR);
                g2d.setPaint(iconGradient);
                g2d.fillOval(x, y, size, size);

                // Draw dollar sign
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 40));
                FontMetrics fm = g2d.getFontMetrics();
                String symbol = "$";
                int textX = x + (size - fm.stringWidth(symbol)) / 2;
                int textY = y + ((size - fm.getHeight()) / 2) + fm.getAscent();
                g2d.drawString(symbol, textX, textY);
            }
        };
        logoLabel.setPreferredSize(new Dimension(100, 80));
        logoLabel.setMaximumSize(new Dimension(100, 80));
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginCard.add(logoLabel);

        loginCard.add(Box.createVerticalStrut(15));

        // Modern gradient title
        JLabel titleLabel = new JLabel("Splitwise") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                // Gradient text
                GradientPaint textGradient = new GradientPaint(
                        0, 0, PRIMARY_COLOR,
                        getWidth(), 0, SECONDARY_COLOR);
                g2d.setPaint(textGradient);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 36));

                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth("Splitwise")) / 2;
                int y = fm.getAscent();

                // Text shadow
                g2d.setColor(new Color(0, 0, 0, 30));
                g2d.drawString("Splitwise", x + 2, y + 2);

                g2d.setPaint(textGradient);
                g2d.drawString("Splitwise", x, y);
            }
        };
        titleLabel.setPreferredSize(new Dimension(300, 45));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginCard.add(titleLabel);

        loginCard.add(Box.createVerticalStrut(5));

        JLabel subtitleLabel = new JLabel("✨ Split expenses with ease ✨", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitleLabel.setForeground(LIGHT_TEXT);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginCard.add(subtitleLabel);

        loginCard.add(Box.createVerticalStrut(35));

        // Modern email field with icon and animations
        JPanel emailPanel = new JPanel();
        emailPanel.setLayout(new BoxLayout(emailPanel, BoxLayout.Y_AXIS));
        emailPanel.setOpaque(false);
        emailPanel.setMaximumSize(new Dimension(360, 85));
        emailPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel emailLabel = new JLabel("📧  Email Address");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        emailLabel.setForeground(TEXT_COLOR);
        emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        emailPanel.add(emailLabel);

        emailPanel.add(Box.createVerticalStrut(10));

        emailField = createModernTextField();
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        emailField.setForeground(TEXT_COLOR);
        emailField.setBackground(new Color(248, 250, 252));
        emailField.setMaximumSize(new Dimension(360, 52));
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Add focus effects
        emailField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                emailField.setBackground(new Color(255, 250, 252));
                emailField.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(SECONDARY_COLOR, 18, 2),
                        BorderFactory.createEmptyBorder(12, 18, 12, 18)));
            }

            @Override
            public void focusLost(FocusEvent e) {
                emailField.setBackground(new Color(248, 250, 252));
                emailField.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(new Color(226, 232, 240), 18, 1),
                        BorderFactory.createEmptyBorder(12, 18, 12, 18)));
            }
        });

        emailPanel.add(emailField);
        loginCard.add(emailPanel);
        loginCard.add(Box.createVerticalStrut(20));

        // Modern password field with icon and animations
        JPanel passwordPanel = new JPanel();
        passwordPanel.setLayout(new BoxLayout(passwordPanel, BoxLayout.Y_AXIS));
        passwordPanel.setOpaque(false);
        passwordPanel.setMaximumSize(new Dimension(360, 85));
        passwordPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel passwordLabel = new JLabel("🔒  Password");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passwordLabel.setForeground(TEXT_COLOR);
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordPanel.add(passwordLabel);

        passwordPanel.add(Box.createVerticalStrut(10));

        passwordField = createModernPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        passwordField.setForeground(TEXT_COLOR);
        passwordField.setBackground(new Color(248, 250, 252));
        passwordField.setMaximumSize(new Dimension(360, 52));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Add focus effects
        passwordField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                passwordField.setBackground(new Color(255, 250, 252));
                passwordField.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(SECONDARY_COLOR, 18, 2),
                        BorderFactory.createEmptyBorder(12, 18, 12, 18)));
            }

            @Override
            public void focusLost(FocusEvent e) {
                passwordField.setBackground(new Color(248, 250, 252));
                passwordField.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(new Color(226, 232, 240), 18, 1),
                        BorderFactory.createEmptyBorder(12, 18, 12, 18)));
            }
        });

        passwordPanel.add(passwordField);
        loginCard.add(passwordPanel);
        loginCard.add(Box.createVerticalStrut(30));

        // Ultra-modern gradient button with animations
        loginButton = createGradientButton("Login  →", PRIMARY_COLOR, ACCENT_COLOR);
        loginButton.setMaximumSize(new Dimension(360, 54));
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 17));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.addActionListener(e -> handleLogin());

        // Advanced hover animation with scale effect
        loginButton.addMouseListener(new MouseAdapter() {
            Timer colorTimer;
            Timer scaleTimer;
            float scale = 1.0f;

            @Override
            public void mouseEntered(MouseEvent e) {
                if (colorTimer != null)
                    colorTimer.stop();
                colorTimer = new Timer(10, evt -> {
                    currentLoginButtonColor = blendColors(currentLoginButtonColor, SECONDARY_COLOR, 0.15f);
                    loginButton.setBackground(currentLoginButtonColor);
                    if (colorsEqual(currentLoginButtonColor, SECONDARY_COLOR)) {
                        colorTimer.stop();
                    }
                });
                colorTimer.start();

                // Scale up animation
                if (scaleTimer != null)
                    scaleTimer.stop();
                scaleTimer = new Timer(15, evt -> {
                    if (scale < 1.05f) {
                        scale += 0.01f;
                        loginButton.repaint();
                    } else {
                        scaleTimer.stop();
                    }
                });
                scaleTimer.start();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (colorTimer != null)
                    colorTimer.stop();
                colorTimer = new Timer(10, evt -> {
                    currentLoginButtonColor = blendColors(currentLoginButtonColor, PRIMARY_COLOR, 0.15f);
                    loginButton.setBackground(currentLoginButtonColor);
                    if (colorsEqual(currentLoginButtonColor, PRIMARY_COLOR)) {
                        colorTimer.stop();
                    }
                });
                colorTimer.start();

                // Scale down animation
                if (scaleTimer != null)
                    scaleTimer.stop();
                scaleTimer = new Timer(15, evt -> {
                    if (scale > 1.0f) {
                        scale -= 0.01f;
                        loginButton.repaint();
                    } else {
                        scaleTimer.stop();
                    }
                });
                scaleTimer.start();
            }
        });

        loginCard.add(loginButton);

        loginCard.add(Box.createVerticalStrut(20));

        // Register link-style button
        JPanel registerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        registerPanel.setOpaque(false);
        registerPanel.setMaximumSize(new Dimension(340, 30));

        JLabel registerLabel = new JLabel("Don't have an account?");
        registerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        registerLabel.setForeground(LIGHT_TEXT);
        registerPanel.add(registerLabel);

        registerButton = new JButton("Sign up");
        registerButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        registerButton.setForeground(SECONDARY_COLOR);
        registerButton.setBorderPainted(false);
        registerButton.setContentAreaFilled(false);
        registerButton.setFocusPainted(false);
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerButton.addActionListener(e -> openRegisterFrame());
        registerButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                registerButton.setForeground(PRIMARY_COLOR);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                registerButton.setForeground(SECONDARY_COLOR);
            }
        });
        registerPanel.add(registerButton);

        loginCard.add(registerPanel);
        loginCard.add(Box.createVerticalStrut(20));
        mainPanel.add(loginCard);

        // Add Enter key listener
        KeyAdapter enterKeyListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    handleLogin();
                }
            }
        };
        emailField.addKeyListener(enterKeyListener);
        passwordField.addKeyListener(enterKeyListener);

        add(mainPanel);
    }

    // Modern text field with enhanced styling
    private JTextField createModernTextField() {
        JTextField field = new JTextField();
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(226, 232, 240), 18, 1),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)));
        field.setCaret(new javax.swing.text.DefaultCaret() {
            {
                setBlinkRate(500);
            }
        });
        return field;
    }

    // Modern password field with enhanced styling
    private JPasswordField createModernPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(new Color(226, 232, 240), 18, 1),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)));
        field.setCaret(new javax.swing.text.DefaultCaret() {
            {
                setBlinkRate(500);
            }
        });
        return field;
    }

    // Create gradient button with modern effects
    private JButton createGradientButton(String text, Color color1, Color color2) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                // Gradient background
                GradientPaint gradient = new GradientPaint(
                        0, 0, getBackground(),
                        getWidth(), 0, color2);
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);

                // Glossy overlay
                GradientPaint gloss = new GradientPaint(
                        0, 0, new Color(255, 255, 255, 40),
                        0, getHeight() / 2, new Color(255, 255, 255, 0));
                g2d.setPaint(gloss);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight() / 2, 18, 18);

                // Text with shadow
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

    // Helper method to create modern button with rounded corners
    private JButton createModernButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (getModel().isPressed()) {
                    g2d.setColor(bgColor.darker());
                } else {
                    g2d.setColor(getBackground());
                }
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                g2d.setColor(getForeground());
                FontMetrics fm = g2d.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), textX, textY);
            }
        };
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    // Helper method to blend two colors smoothly
    private Color blendColors(Color c1, Color c2, float ratio) {
        int r = (int) (c1.getRed() + (c2.getRed() - c1.getRed()) * ratio);
        int g = (int) (c1.getGreen() + (c2.getGreen() - c1.getGreen()) * ratio);
        int b = (int) (c1.getBlue() + (c2.getBlue() - c1.getBlue()) * ratio);
        return new Color(Math.max(0, Math.min(255, r)),
                Math.max(0, Math.min(255, g)),
                Math.max(0, Math.min(255, b)));
    }

    // Helper method to check if colors are approximately equal
    private boolean colorsEqual(Color c1, Color c2) {
        return Math.abs(c1.getRed() - c2.getRed()) < 5 &&
                Math.abs(c1.getGreen() - c2.getGreen()) < 5 &&
                Math.abs(c1.getBlue() - c2.getBlue()) < 5;
    }

    // Enhanced rounded border class with thickness support
    private static class RoundedBorder extends javax.swing.border.AbstractBorder {
        private Color color;
        private int radius;
        private int thickness;

        RoundedBorder(Color color, int radius) {
            this(color, radius, 1);
        }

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
            return new Insets(2, 2, 2, 2);
        }
    }

    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        // Validation - show warning dialog if fields are empty
        if (email.isEmpty() || password.isEmpty()) {
            ModernDialog.showWarning(this,
                    "Missing Information",
                    "Please enter both email and password to continue.");
            return;
        }

        if (!AppUtils.isValidEmail(email)) {
            ModernDialog.showWarning(this,
                    "Invalid Email",
                    "Please enter a valid email address (e.g., user@example.com).");
            return;
        }

        // Attempt login
        User user = userController.loginUser(email, password);

        if (user != null) {
            // Login successful
            ModernDialog.showSuccess(this,
                    "Welcome Back! 🎉",
                    "Hello " + user.getName()
                            + "! Great to see you again.\nYou're now logged in and ready to manage your expenses.");

            // Close login frame and open dashboard
            SwingUtilities.invokeLater(() -> {
                new DashboardFrame(user).setVisible(true);
                dispose();
            });
        } else {
            ModernDialog.showError(this,
                    "Login Failed",
                    "Invalid email or password.\nPlease check your credentials and try again.");
            passwordField.setText("");
        }
    }

    private void loadRememberedCredentials() {
        // Optional: can be implemented with Preferences API
        // Left empty for now as per requirements focus
    }

    private void openRegisterFrame() {
        new RegisterFrame(this).setVisible(true);
        setVisible(false);
    }

    private void showError(String message) {
        ModernDialog.showError(this, "Error", message);
    }

    private void showSuccess(String message) {
        ModernDialog.showSuccess(this, "Success", message);
    }

    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
