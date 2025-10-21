package view;

import controller.ExpenseController;
import controller.UserController;
import controller.BalanceController;
import controller.TransactionController;
import controller.GroupController;
import model.*;
import util.AppUtils;
import view.components.*;

import javax.swing.*;
import javax.swing.Timer; // Explicitly import Swing Timer
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * Main Dashboard Frame with all features
 */
public class DashboardFrame extends JFrame {
    private User currentUser;
    private UserController userController;
    private ExpenseController expenseController;
    private BalanceController balanceController;
    private TransactionController transactionController;
    private GroupController groupController;

    // UI Components
    private JPanel mainPanel, contentPanel;
    private CardLayout cardLayout;

    // Data refresh components
    private JLabel totalExpensesLabel, youOweLabel, owedToYouLabel, monthlySavingsLabel;
    private JPanel recentActivityPanel, balancesListPanel;
    private DefaultTableModel historyTableModel;

    // Modern vibrant color scheme
    private static final Color PRIMARY = new Color(99, 102, 241); // Indigo
    private static final Color SECONDARY = new Color(236, 72, 153); // Pink
    private static final Color SUCCESS = new Color(34, 197, 94); // Green
    private static final Color WARNING = new Color(251, 146, 60); // Orange
    private static final Color ACCENT = new Color(139, 92, 246); // Purple
    private static final Color BG = new Color(248, 250, 252); // Light blue-gray
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT = new Color(30, 30, 30);
    private static final Color TEXT_LIGHT = new Color(107, 114, 128);

    // Animation and UI state
    private Timer dashboardAnimationTimer;
    private float cardScale = 0.95f;
    private int selectedNavIndex = 0;

    public DashboardFrame(User user) {
        this.currentUser = user;
        this.userController = new UserController();
        this.expenseController = new ExpenseController();
        this.balanceController = new BalanceController();
        this.transactionController = new TransactionController();
        this.groupController = new GroupController();
        initComponents();
        loadDashboardData();
    }

    private void initComponents() {
        setTitle("Splitwise - Dashboard");
        setSize(1400, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        // Modern main panel with gradient background
        mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Subtle gradient background
                GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(248, 250, 252),
                        getWidth(), getHeight(), new Color(241, 245, 249));
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                g2d.dispose();
            }
        };
        mainPanel.setBackground(BG);

        // Modern top bar with glass effect
        JPanel topBar = createModernTopBar();
        mainPanel.add(topBar, BorderLayout.NORTH);

        // Modern side navigation with gradients
        JPanel sideNav = createModernSideNav();
        mainPanel.add(sideNav, BorderLayout.WEST);

        // Content panel with CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(new Color(0, 0, 0, 0)); // Transparent
        contentPanel.setOpaque(false);

        // Add different views
        contentPanel.add(createModernDashboardView(), "dashboard");
        contentPanel.add(createAddExpenseView(), "addExpense");
        contentPanel.add(createBalancesView(), "balances");
        contentPanel.add(createHistoryView(), "history");
        contentPanel.add(createSettingsView(), "settings");

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        add(mainPanel);

        // Start entrance animation
        startEntranceAnimation();
    }

    private JPanel createModernTopBar() {
        JPanel topBar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Glass morphism effect
                g2d.setColor(new Color(255, 255, 255, 250));
                g2d.fillRect(0, 0, getWidth(), getHeight());

                // Subtle gradient border at bottom
                GradientPaint borderGradient = new GradientPaint(
                        0, getHeight() - 3, PRIMARY,
                        getWidth(), getHeight() - 3, SECONDARY);
                g2d.setPaint(borderGradient);
                g2d.fillRect(0, getHeight() - 3, getWidth(), 3);

                g2d.dispose();
            }
        };
        topBar.setPreferredSize(new Dimension(1400, 80));
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Logo/Title with gradient
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        logoPanel.setOpaque(false);

        JLabel logoIcon = new JLabel("💰");
        logoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        logoPanel.add(logoIcon);

        JLabel logoLabel = new JLabel("Splitwise") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gradient = new GradientPaint(0, 0, PRIMARY, 100, 0, SECONDARY);
                g2d.setPaint(gradient);
                g2d.setFont(getFont());

                FontMetrics fm = g2d.getFontMetrics();
                g2d.drawString(getText(), 0, fm.getAscent());

                g2d.dispose();
            }
        };
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        logoPanel.add(logoLabel);

        topBar.add(logoPanel, BorderLayout.WEST);

        // Center search bar (new feature!)
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerPanel.setOpaque(false);

        ModernTextField searchField = new ModernTextField();
        searchField.setPlaceholder("🔍 Search expenses, friends, or balances...");
        searchField.setPreferredSize(new Dimension(400, 45));
        centerPanel.add(searchField);

        topBar.add(centerPanel, BorderLayout.CENTER);

        // User info panel with profile card
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        userPanel.setOpaque(false);

        // Notification bell (new feature!)
        JButton notifButton = createIconButton("🔔", "Notifications");
        notifButton.addActionListener(e -> showNotifications());
        userPanel.add(notifButton);

        // User profile card
        JPanel profileCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Rounded gradient background
                GradientPaint gradient = new GradientPaint(0, 0, PRIMARY, getWidth(), 0, ACCENT);
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);

                g2d.dispose();
            }
        };
        profileCard.setPreferredSize(new Dimension(180, 50));
        profileCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        profileCard.setOpaque(false);
        profileCard.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel userIcon = new JLabel("👤");
        userIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        profileCard.add(userIcon);

        JLabel userLabel = new JLabel("<html><b>" + currentUser.getName() + "</b><br><small>" +
                currentUser.getCurrencyPreference() + "</small></html>");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userLabel.setForeground(Color.WHITE);
        profileCard.add(userLabel);

        userPanel.add(profileCard);

        // Logout button
        JButton logoutBtn = createGradientButton("Logout", SECONDARY, new Color(220, 38, 127));
        logoutBtn.addActionListener(e -> handleLogout());
        userPanel.add(logoutBtn);

        topBar.add(userPanel, BorderLayout.EAST);

        return topBar;
    }

    private JButton createIconButton(String icon, String tooltip) {
        JButton button = new JButton(icon);
        button.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        button.setPreferredSize(new Dimension(50, 50));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setToolTipText(tooltip);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setForeground(PRIMARY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setForeground(TEXT);
            }
        });

        return button;
    }

    private JButton createGradientButton(String text, Color color1, Color color2) {
        JButton button = new JButton(text) {
            private Color currentColor1 = color1;
            private Color currentColor2 = color2;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gradient = new GradientPaint(0, 0, currentColor1, getWidth(), 0, currentColor2);
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                g2d.setColor(Color.WHITE);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), x, y);

                g2d.dispose();
            }
        };

        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setPreferredSize(new Dimension(100, 40));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private JPanel createModernSideNav() {
        JPanel sideNav = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Glass morphism background
                g2d.setColor(new Color(255, 255, 255, 245));
                g2d.fillRect(0, 0, getWidth(), getHeight());

                // Subtle right border gradient
                GradientPaint borderGradient = new GradientPaint(
                        getWidth() - 2, 0, new Color(99, 102, 241, 100),
                        getWidth() - 2, getHeight(), new Color(236, 72, 153, 100));
                g2d.setPaint(borderGradient);
                g2d.fillRect(getWidth() - 2, 0, 2, getHeight());

                g2d.dispose();
            }
        };
        sideNav.setLayout(new BoxLayout(sideNav, BoxLayout.Y_AXIS));
        sideNav.setPreferredSize(new Dimension(280, 820));
        sideNav.setOpaque(false);
        sideNav.setBorder(BorderFactory.createEmptyBorder(30, 15, 20, 15));

        // Quick stats section (new!)
        JPanel quickStats = createQuickStatsPanel();
        sideNav.add(quickStats);
        sideNav.add(Box.createVerticalStrut(30));

        // Navigation title
        JLabel navTitle = new JLabel("NAVIGATION");
        navTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        navTitle.setForeground(TEXT_LIGHT);
        navTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        navTitle.setBorder(BorderFactory.createEmptyBorder(0, 15, 10, 0));
        sideNav.add(navTitle);

        // Navigation buttons with modern design
        addModernNavButton(sideNav, "🏠", "Dashboard", "dashboard", 0);
        addModernNavButton(sideNav, "➕", "Add Expense", "addExpense", 1);
        addModernNavButton(sideNav, "💵", "Balances", "balances", 2);
        addModernNavButton(sideNav, "📊", "History", "history", 3);
        addModernNavButton(sideNav, "⚙️", "Settings", "settings", 4);

        sideNav.add(Box.createVerticalGlue());

        // Bottom action card (new!)
        JPanel actionCard = createQuickActionCard();
        sideNav.add(actionCard);

        return sideNav;
    }

    private JPanel createQuickStatsPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Gradient background
                GradientPaint gradient = new GradientPaint(0, 0, PRIMARY, getWidth(), getHeight(), ACCENT);
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                // Glossy overlay
                GradientPaint glossy = new GradientPaint(0, 0, new Color(255, 255, 255, 60),
                        0, getHeight() / 2, new Color(255, 255, 255, 0));
                g2d.setPaint(glossy);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight() / 2, 20, 20);

                g2d.dispose();
            }
        };
        panel.setPreferredSize(new Dimension(250, 120));
        panel.setMaximumSize(new Dimension(250, 120));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("Your Balance");
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        titleLabel.setForeground(new Color(255, 255, 255, 200));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(titleLabel);

        panel.add(Box.createVerticalStrut(8));

        JLabel balanceLabel = new JLabel("₹0.00");
        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        balanceLabel.setForeground(Color.WHITE);
        balanceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        balanceLabel.setName("quickBalance");
        panel.add(balanceLabel);

        panel.add(Box.createVerticalStrut(5));

        JLabel statusLabel = new JLabel("All settled up! ✨");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(255, 255, 255, 180));
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusLabel.setName("quickStatus");
        panel.add(statusLabel);

        return panel;
    }

    private JPanel createQuickActionCard() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Gradient background
                GradientPaint gradient = new GradientPaint(0, 0, SUCCESS, getWidth(), getHeight(),
                        new Color(16, 185, 129));
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                g2d.dispose();
            }
        };
        panel.setPreferredSize(new Dimension(250, 100));
        panel.setMaximumSize(new Dimension(250, 100));
        panel.setLayout(new BorderLayout(10, 10));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        panel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel iconLabel = new JLabel("⚡");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        panel.add(iconLabel, BorderLayout.WEST);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Quick Add");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        textPanel.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Add expense fast");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(255, 255, 255, 200));
        textPanel.add(subtitleLabel);

        panel.add(textPanel, BorderLayout.CENTER);

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(contentPanel, "addExpense");
            }
        });

        return panel;
    }

    private void addModernNavButton(JPanel panel, String icon, String text, String cardName, int index) {
        JButton button = new JButton() {
            private boolean selected = (index == selectedNavIndex);
            private boolean hovered = false;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (selected) {
                    // Selected state with gradient
                    GradientPaint gradient = new GradientPaint(0, 0, PRIMARY, getWidth(), 0, ACCENT);
                    g2d.setPaint(gradient);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                } else if (hovered) {
                    // Hover state
                    g2d.setColor(new Color(249, 250, 251));
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                }

                // Icon
                g2d.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
                g2d.setColor(selected ? Color.WHITE : TEXT);
                g2d.drawString(icon, 18, 33);

                // Text
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 15));
                g2d.drawString(text, 55, 33);

                g2d.dispose();
            }

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (!selected) {
                            hovered = true;
                            repaint();
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }
        };

        button.setPreferredSize(new Dimension(250, 50));
        button.setMaximumSize(new Dimension(250, 50));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> {
            selectedNavIndex = index;
            cardLayout.show(contentPanel, cardName);

            // Update all nav buttons
            for (Component comp : panel.getComponents()) {
                if (comp instanceof JButton) {
                    comp.repaint();
                }
            }

            if (cardName.equals("dashboard"))
                loadDashboardData();
            else if (cardName.equals("balances"))
                loadBalancesData();
            else if (cardName.equals("history"))
                loadHistoryData();
        });

        panel.add(button);
        panel.add(Box.createVerticalStrut(8));
    }

    private JPanel createModernDashboardView() {
        JPanel dashboard = new JPanel();
        dashboard.setLayout(null);
        dashboard.setOpaque(false);

        // Welcome section with time-based greeting
        int hour = java.time.LocalTime.now().getHour();
        String greeting = hour < 12 ? "Good Morning" : hour < 18 ? "Good Afternoon" : "Good Evening";

        JLabel greetingLabel = new JLabel(greeting + ", " + currentUser.getName() + "! 👋");
        greetingLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        greetingLabel.setForeground(TEXT);
        greetingLabel.setBounds(40, 20, 700, 45);
        dashboard.add(greetingLabel);

        JLabel subGreetingLabel = new JLabel("Here's your expense summary for today");
        subGreetingLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subGreetingLabel.setForeground(TEXT_LIGHT);
        subGreetingLabel.setBounds(40, 65, 500, 25);
        dashboard.add(subGreetingLabel);

        // Modern stat cards with animations
        int cardY = 115;
        int cardWidth = 260;
        int cardHeight = 160;
        int gap = 20;

        // Total Expenses Card
        JPanel totalCard = createModernStatCard("💰", "Total Expenses", "₹0.00",
                "This month", PRIMARY, ACCENT);
        totalCard.setBounds(40, cardY, cardWidth, cardHeight);
        totalCard.setName("totalExpenses");
        dashboard.add(totalCard);

        // You Owe Card
        JPanel youOweCard = createModernStatCard("💸", "You Owe", "₹0.00",
                "To friends", SECONDARY, new Color(219, 39, 119));
        youOweCard.setBounds(40 + cardWidth + gap, cardY, cardWidth, cardHeight);
        youOweCard.setName("youOwe");
        dashboard.add(youOweCard);

        // Owed to You Card
        JPanel owedCard = createModernStatCard("💵", "You're Owed", "₹0.00",
                "From friends", SUCCESS, new Color(16, 185, 129));
        owedCard.setBounds(40 + (cardWidth + gap) * 2, cardY, cardWidth, cardHeight);
        owedCard.setName("owedToYou");
        dashboard.add(owedCard);

        // Monthly Saved Card (new feature!)
        JPanel savedCard = createModernStatCard("🎯", "Monthly Savings", "₹0.00",
                "Keep going!", WARNING, new Color(245, 158, 11));
        savedCard.setBounds(40 + (cardWidth + gap) * 3, cardY, cardWidth, cardHeight);
        savedCard.setName("monthlySavings");
        dashboard.add(savedCard);

        // Recent Activity Section
        JPanel activitySection = createActivitySection();
        activitySection.setBounds(40, cardY + cardHeight + 30, 860, 440);
        dashboard.add(activitySection);

        // Quick Actions Panel (new feature!)
        JPanel quickActions = createQuickActionsPanel();
        quickActions.setBounds(920, cardY, 220, cardHeight * 2 + 30);
        dashboard.add(quickActions);

        return dashboard;
    }

    private JPanel createModernStatCard(String icon, String title, String amount,
            String subtitle, Color color1, Color color2) {
        JPanel card = new JPanel() {
            private float hoverScale = 1.0f;
            private Timer hoverTimer;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int width = getWidth();
                int height = getHeight();

                // Apply hover scale
                g2d.translate(width / 2.0, height / 2.0);
                g2d.scale(hoverScale, hoverScale);
                g2d.translate(-width / 2.0, -height / 2.0);

                // Multi-layer shadow for depth
                for (int i = 4; i > 0; i--) {
                    g2d.setColor(new Color(0, 0, 0, 15 - i * 3));
                    g2d.fillRoundRect(i, i, width - i * 2, height - i * 2, 25, 25);
                }

                // White background
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, width, height, 25, 25);

                // Gradient border
                g2d.setStroke(new BasicStroke(3));
                GradientPaint borderGradient = new GradientPaint(0, 0, color1, width, height, color2);
                g2d.setPaint(borderGradient);
                g2d.drawRoundRect(1, 1, width - 3, height - 3, 25, 25);

                // Gradient background overlay (subtle)
                GradientPaint bgGradient = new GradientPaint(0, 0, new Color(color1.getRed(), color1.getGreen(),
                        color1.getBlue(), 20),
                        width, height, new Color(color2.getRed(),
                                color2.getGreen(), color2.getBlue(), 20));
                g2d.setPaint(bgGradient);
                g2d.fillRoundRect(0, 0, width, height, 25, 25);

                g2d.dispose();
            }

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (hoverTimer != null)
                            hoverTimer.stop();
                        hoverTimer = new Timer(10, evt -> {
                            hoverScale += 0.01f;
                            if (hoverScale >= 1.05f) {
                                hoverScale = 1.05f;
                                hoverTimer.stop();
                            }
                            repaint();
                        });
                        hoverTimer.start();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        if (hoverTimer != null)
                            hoverTimer.stop();
                        hoverTimer = new Timer(10, evt -> {
                            hoverScale -= 0.01f;
                            if (hoverScale <= 1.0f) {
                                hoverScale = 1.0f;
                                hoverTimer.stop();
                            }
                            repaint();
                        });
                        hoverTimer.start();
                    }
                });
            }
        };

        card.setLayout(null);
        card.setOpaque(false);
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Icon with gradient background
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        iconLabel.setBounds(20, 20, 50, 50);
        card.add(iconLabel);

        // Title
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(TEXT_LIGHT);
        titleLabel.setBounds(20, 80, 220, 20);
        card.add(titleLabel);

        // Amount (main value)
        JLabel amountLabel = new JLabel(amount) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gradient = new GradientPaint(0, 0, color1, getWidth(), 0, color2);
                g2d.setPaint(gradient);
                g2d.setFont(getFont());

                g2d.drawString(getText(), 0, g2d.getFontMetrics().getAscent());

                g2d.dispose();
            }
        };
        amountLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        amountLabel.setBounds(20, 100, 220, 35);
        amountLabel.setName("amount");
        card.add(amountLabel);

        // Subtitle
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(TEXT_LIGHT);
        subtitleLabel.setBounds(20, 135, 220, 18);
        card.add(subtitleLabel);

        return card;
    }

    private JPanel createActivitySection() {
        JPanel section = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Shadow
                g2d.setColor(new Color(0, 0, 0, 10));
                g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 20, 20);

                // Background
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                g2d.dispose();
            }
        };
        section.setLayout(new BorderLayout(15, 15));
        section.setOpaque(false);
        section.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel titleLabel = new JLabel("📊 Recent Activity");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(TEXT);
        header.add(titleLabel, BorderLayout.WEST);

        JButton viewAllBtn = new JButton("View All →");
        viewAllBtn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        viewAllBtn.setForeground(PRIMARY);
        viewAllBtn.setFocusPainted(false);
        viewAllBtn.setBorderPainted(false);
        viewAllBtn.setContentAreaFilled(false);
        viewAllBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        viewAllBtn.addActionListener(e -> {
            selectedNavIndex = 3;
            cardLayout.show(contentPanel, "history");
            loadHistoryData();
        });
        header.add(viewAllBtn, BorderLayout.EAST);

        section.add(header, BorderLayout.NORTH);

        // Expenses scroll
        JScrollPane expensesScroll = new JScrollPane();
        expensesScroll.setBorder(null);
        expensesScroll.setOpaque(false);
        expensesScroll.getViewport().setOpaque(false);
        expensesScroll.setName("recentExpenses");
        section.add(expensesScroll, BorderLayout.CENTER);

        return section;
    }

    private JPanel createQuickActionsPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Shadow
                g2d.setColor(new Color(0, 0, 0, 10));
                g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 20, 20);

                // Background
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                g2d.dispose();
            }
        };
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JLabel titleLabel = new JLabel("⚡ Quick Actions");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(TEXT);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(titleLabel);

        panel.add(Box.createVerticalStrut(20));

        // Add quick action buttons
        panel.add(createQuickActionButton("➕", "Add Expense", PRIMARY, "addExpense"));
        panel.add(Box.createVerticalStrut(10));
        panel.add(createQuickActionButton("💰", "Settle Up", SUCCESS, "balances"));
        panel.add(Box.createVerticalStrut(10));
        panel.add(createQuickActionButton("👥", "Add Friend", ACCENT, "settings"));
        panel.add(Box.createVerticalStrut(10));
        panel.add(createQuickActionButton("📈", "View Reports", WARNING, "history"));

        return panel;
    }

    private JButton createQuickActionButton(String icon, String text, Color color, String targetCard) {
        JButton button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Background
                g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                // Border
                g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 100));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

                // Icon
                g2d.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
                g2d.setColor(color);
                g2d.drawString(icon, 12, 32);

                // Text
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 13));
                g2d.drawString(text, 45, 32);

                g2d.dispose();
            }
        };

        button.setPreferredSize(new Dimension(190, 50));
        button.setMaximumSize(new Dimension(190, 50));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e -> {
            cardLayout.show(contentPanel, targetCard);
        });

        return button;
    }

    private RoundedPanel createSummaryCard(String title, String amount, Color color) {
        RoundedPanel card = new RoundedPanel(Color.WHITE, 15);
        card.setLayout(null);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SF Pro Display", Font.PLAIN, 16));
        titleLabel.setForeground(new Color(107, 114, 128));
        titleLabel.setBounds(20, 20, 230, 20);
        card.add(titleLabel);

        JLabel amountLabel = new JLabel(amount);
        amountLabel.setFont(new Font("SF Pro Display", Font.BOLD, 36));
        amountLabel.setForeground(color);
        amountLabel.setBounds(20, 60, 230, 45);
        amountLabel.setName("amount");
        card.add(amountLabel);

        return card;
    }

    private JPanel createAddExpenseView() {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setOpaque(false);

        // Modern header with icon
        JLabel iconLabel = new JLabel("➕");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        iconLabel.setBounds(40, 20, 50, 50);
        panel.add(iconLabel);

        JLabel titleLabel = new JLabel("Add New Expense");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(TEXT);
        titleLabel.setBounds(100, 20, 500, 45);
        panel.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Split expenses with your friends easily");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitleLabel.setForeground(TEXT_LIGHT);
        subtitleLabel.setBounds(100, 65, 500, 25);
        panel.add(subtitleLabel);

        // Main form card with modern design
        JPanel formCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Multi-layer shadow
                for (int i = 4; i > 0; i--) {
                    g2d.setColor(new Color(0, 0, 0, 10 - i * 2));
                    g2d.fillRoundRect(i, i, getWidth() - i * 2, getHeight() - i * 2, 25, 25);
                }

                // White background
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);

                // Gradient top border
                GradientPaint borderGradient = new GradientPaint(0, 0, PRIMARY, getWidth(), 0, ACCENT);
                g2d.setPaint(borderGradient);
                g2d.fillRoundRect(0, 0, getWidth(), 5, 25, 25);

                g2d.dispose();
            }
        };
        formCard.setBounds(40, 110, 1080, 680);
        formCard.setLayout(null);
        formCard.setOpaque(false);

        int yPos = 30;
        int leftCol = 40;
        int rightCol = 580;
        int fieldWidth = 460;

        // Description field with icon
        addModernFormLabel(formCard, "📝", "Description", leftCol, yPos);
        ModernTextField descField = new ModernTextField();
        descField.setPlaceholder("e.g., Dinner at restaurant");
        descField.setBounds(leftCol, yPos + 35, fieldWidth * 2 + 80, 50);
        descField.setName("description");
        descField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        formCard.add(descField);
        yPos += 110;

        // Amount and Currency row
        addModernFormLabel(formCard, "💰", "Amount", leftCol, yPos);
        ModernTextField amountField = new ModernTextField();
        amountField.setPlaceholder("0.00");
        amountField.setBounds(leftCol, yPos + 35, fieldWidth, 50);
        amountField.setName("amount");
        amountField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        formCard.add(amountField);

        addModernFormLabel(formCard, "💱", "Currency", rightCol, yPos);
        String[] currencies = { "INR", "USD", "EUR", "GBP", "JPY", "AUD", "CAD" };
        JComboBox<String> currencyBox = createModernComboBox(currencies);
        currencyBox.setSelectedItem(currentUser.getCurrencyPreference());
        currencyBox.setBounds(rightCol, yPos + 35, fieldWidth, 50);
        currencyBox.setName("currency");
        formCard.add(currencyBox);
        yPos += 110;

        // Category and Split Type row
        addModernFormLabel(formCard, "🏷️", "Category", leftCol, yPos);
        String[] categories = { "🍔 Food", "🚗 Transport", "🎬 Entertainment",
                "💡 Utilities", "🛍️ Shopping", "✈️ Travel", "📦 General" };
        JComboBox<String> categoryBox = createModernComboBox(categories);
        categoryBox.setBounds(leftCol, yPos + 35, fieldWidth, 50);
        categoryBox.setName("category");
        formCard.add(categoryBox);

        addModernFormLabel(formCard, "📊", "Split Type", rightCol, yPos);
        String[] splitTypes = { "EQUAL", "EXACT", "PERCENTAGE" };
        JComboBox<String> splitBox = createModernComboBox(splitTypes);
        splitBox.setBounds(rightCol, yPos + 35, fieldWidth, 50);
        splitBox.setName("splitType");
        formCard.add(splitBox);
        yPos += 110;

        // Participants section with modern checkboxes
        addModernFormLabel(formCard, "👥", "Split With", leftCol, yPos);

        JPanel participantsPanel = new JPanel();
        participantsPanel.setLayout(new BoxLayout(participantsPanel, BoxLayout.Y_AXIS));
        participantsPanel.setOpaque(false);
        participantsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        List<User> allUsers = userController.getAllUsers();
        java.util.List<JCheckBox> participantCheckboxes = new ArrayList<>();

        for (User user : allUsers) {
            if (user.getId() != currentUser.getId()) {
                JCheckBox cb = createModernCheckbox(user.getName(), user.getEmail());
                cb.putClientProperty("userId", user.getId());
                participantsPanel.add(cb);
                participantsPanel.add(Box.createVerticalStrut(8));
                participantCheckboxes.add(cb);
            }
        }

        JScrollPane participantsScroll = new JScrollPane(participantsPanel);
        participantsScroll.setBounds(leftCol, yPos + 35, fieldWidth * 2 + 80, 180);
        participantsScroll.setName("participants");
        participantsScroll.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235), 1));
        participantsScroll.setOpaque(false);
        participantsScroll.getViewport().setOpaque(false);
        formCard.add(participantsScroll);
        yPos += 230;

        // Action buttons row
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        buttonPanel.setBounds(leftCol, yPos, fieldWidth * 2 + 80, 60);
        buttonPanel.setOpaque(false);

        JButton clearButton = createStyledButton("Clear Form", new Color(229, 231, 235), TEXT);
        clearButton.addActionListener(e -> {
            descField.setText("");
            amountField.setText("");
            for (JCheckBox cb : participantCheckboxes) {
                cb.setSelected(false);
            }
        });
        buttonPanel.add(clearButton);

        JButton addButton = createStyledButton("Add Expense", SUCCESS, Color.WHITE);
        addButton.setPreferredSize(new Dimension(200, 50));
        addButton.addActionListener(e -> handleAddExpense(formCard, participantCheckboxes));
        buttonPanel.add(addButton);

        formCard.add(buttonPanel);
        panel.add(formCard);

        return panel;
    }

    private void addModernFormLabel(JPanel panel, String icon, String text, int x, int y) {
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        iconLabel.setBounds(x, y, 30, 30);
        panel.add(iconLabel);

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 15));
        label.setForeground(TEXT);
        label.setBounds(x + 35, y + 5, 400, 25);
        panel.add(label);
    }

    private JComboBox<String> createModernComboBox(String[] items) {
        JComboBox<String> comboBox = new JComboBox<>(items);
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        comboBox.setBackground(Color.WHITE);
        comboBox.setForeground(TEXT);
        comboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235), 2),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        comboBox.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return comboBox;
    }

    private JCheckBox createModernCheckbox(String name, String email) {
        JCheckBox cb = new JCheckBox() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (isSelected()) {
                    // Selected background
                    GradientPaint gradient = new GradientPaint(0, 0, new Color(PRIMARY.getRed(),
                            PRIMARY.getGreen(), PRIMARY.getBlue(), 30),
                            getWidth(), 0, new Color(ACCENT.getRed(),
                                    ACCENT.getGreen(), ACCENT.getBlue(), 30));
                    g2d.setPaint(gradient);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }

                super.paintComponent(g);
                g2d.dispose();
            }
        };

        cb.setText("<html><b>" + name + "</b><br><small style='color: #9CA3AF'>" + email + "</small></html>");
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cb.setBackground(new Color(249, 250, 251));
        cb.setForeground(TEXT);
        cb.setFocusPainted(false);
        cb.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        cb.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cb.setOpaque(false);

        return cb;
    }

    private JButton createStyledButton(String text, Color bgColor, Color textColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (getModel().isPressed()) {
                    g2d.setColor(bgColor.darker());
                } else if (getModel().isRollover()) {
                    g2d.setColor(bgColor.brighter());
                } else {
                    g2d.setColor(bgColor);
                }

                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                g2d.setColor(textColor);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), x, y);

                g2d.dispose();
            }
        };

        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setPreferredSize(new Dimension(150, 50));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void addFormLabel(JPanel panel, String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SF Pro Display", Font.BOLD, 14));
        label.setForeground(TEXT);
        label.setBounds(x, y, 400, 20);
        panel.add(label);
    }

    private JPanel createBalancesView() {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setOpaque(false);

        // Modern header
        JLabel iconLabel = new JLabel("💵");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        iconLabel.setBounds(40, 20, 50, 50);
        panel.add(iconLabel);

        JLabel titleLabel = new JLabel("Your Balances");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(TEXT);
        titleLabel.setBounds(100, 20, 500, 45);
        panel.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Manage your settlements and track who owes what");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitleLabel.setForeground(TEXT_LIGHT);
        subtitleLabel.setBounds(100, 65, 600, 25);
        panel.add(subtitleLabel);

        // Summary cards row
        JPanel summaryCard = createBalanceSummaryCard();
        summaryCard.setBounds(40, 110, 1080, 120);
        panel.add(summaryCard);

        // Filter/Sort section
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        filterPanel.setBounds(40, 250, 1080, 50);
        filterPanel.setOpaque(false);

        JLabel filterLabel = new JLabel("🔍 Filter:");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        filterLabel.setForeground(TEXT);
        filterPanel.add(filterLabel);

        String[] filterOptions = { "All", "You Owe", "You're Owed", "Settled" };
        JComboBox<String> filterBox = createModernComboBox(filterOptions);
        filterBox.setPreferredSize(new Dimension(150, 40));
        filterPanel.add(filterBox);

        JButton settleAllBtn = createStyledButton("Settle All", SUCCESS, Color.WHITE);
        settleAllBtn.setPreferredSize(new Dimension(140, 40));
        settleAllBtn.addActionListener(e -> {
            ModernDialog.showInfo(this, "Settle All",
                    "This will settle all outstanding balances.\nFeature coming soon!");
        });

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setOpaque(false);
        rightPanel.setBounds(800, 250, 320, 50);
        rightPanel.add(settleAllBtn);
        panel.add(rightPanel);

        panel.add(filterPanel);

        // Balances list scroll
        JScrollPane balancesScroll = new JScrollPane();
        balancesScroll.setBounds(40, 320, 1080, 470);
        balancesScroll.setBorder(null);
        balancesScroll.setOpaque(false);
        balancesScroll.getViewport().setOpaque(false);
        balancesScroll.setName("balancesList");
        panel.add(balancesScroll);

        return panel;
    }

    private JPanel createBalanceSummaryCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Shadow
                g2d.setColor(new Color(0, 0, 0, 10));
                g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 20, 20);

                // Background
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                g2d.dispose();
            }
        };
        card.setLayout(new GridLayout(1, 3, 20, 0));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Total Balance
        card.add(createMiniStatCard("💰", "Total Balance", "₹0.00", PRIMARY));

        // You Owe
        card.add(createMiniStatCard("💸", "You Owe", "₹0.00", SECONDARY));

        // You're Owed
        card.add(createMiniStatCard("💵", "You're Owed", "₹0.00", SUCCESS));

        return card;
    }

    private JPanel createMiniStatCard(String icon, String title, String value, Color color) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Background with gradient
                GradientPaint gradient = new GradientPaint(0, 0, new Color(color.getRed(),
                        color.getGreen(), color.getBlue(), 30),
                        getWidth(), 0, new Color(color.getRed(),
                                color.getGreen(), color.getBlue(), 50));
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                // Border
                g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 100));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 15, 15);

                g2d.dispose();
            }
        };
        card.setLayout(new BorderLayout(10, 5));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        card.add(iconLabel, BorderLayout.WEST);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        titleLabel.setForeground(TEXT_LIGHT);
        textPanel.add(titleLabel);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(color);
        textPanel.add(valueLabel);

        card.add(textPanel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createHistoryView() {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setOpaque(false);

        // Modern header
        JLabel iconLabel = new JLabel("📊");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        iconLabel.setBounds(40, 20, 50, 50);
        panel.add(iconLabel);

        JLabel titleLabel = new JLabel("Expense History");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(TEXT);
        titleLabel.setBounds(100, 20, 500, 45);
        panel.add(titleLabel);

        JLabel subtitleLabel = new JLabel("View and analyze all your past expenses");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitleLabel.setForeground(TEXT_LIGHT);
        subtitleLabel.setBounds(100, 65, 500, 25);
        panel.add(subtitleLabel);

        // Stats overview
        JPanel statsPanel = createHistoryStatsPanel();
        statsPanel.setBounds(40, 110, 1080, 100);
        panel.add(statsPanel);

        // Filter controls
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        filterPanel.setBounds(40, 230, 800, 50);
        filterPanel.setOpaque(false);

        JLabel filterLabel = new JLabel("📅 Period:");
        filterLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        filterLabel.setForeground(TEXT);
        filterPanel.add(filterLabel);

        String[] periods = { "All Time", "This Month", "Last Month", "This Year", "Custom" };
        JComboBox<String> periodBox = createModernComboBox(periods);
        periodBox.setPreferredSize(new Dimension(150, 40));
        filterPanel.add(periodBox);

        JLabel categoryLabel = new JLabel("🏷️ Category:");
        categoryLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        categoryLabel.setForeground(TEXT);
        filterPanel.add(categoryLabel);

        String[] categories = { "All", "Food", "Transport", "Entertainment", "Utilities", "Shopping", "Travel" };
        JComboBox<String> categoryBox = createModernComboBox(categories);
        categoryBox.setPreferredSize(new Dimension(150, 40));
        filterPanel.add(categoryBox);

        panel.add(filterPanel);

        // Export button
        JButton exportBtn = createStyledButton("📥 Export CSV", ACCENT, Color.WHITE);
        exportBtn.setBounds(940, 230, 180, 50);
        exportBtn.addActionListener(e -> {
            ModernDialog.showInfo(this, "Export Data",
                    "Export feature coming soon!\nYou'll be able to export your expense history to CSV, PDF, or Excel.");
        });
        panel.add(exportBtn);

        // Modern table wrapper
        JPanel tableCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Shadow
                g2d.setColor(new Color(0, 0, 0, 10));
                g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 20, 20);

                // Background
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                g2d.dispose();
            }
        };
        tableCard.setLayout(new BorderLayout());
        tableCard.setBounds(40, 300, 1080, 490);
        tableCard.setOpaque(false);
        tableCard.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Table for expenses
        String[] columns = { "📅 Date", "📝 Description", "🏷️ Category", "💰 Amount", "💱 Currency", "👤 Payer" };
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(50);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(PRIMARY.getRed(), PRIMARY.getGreen(), PRIMARY.getBlue(), 30));
        table.setSelectionForeground(TEXT);
        table.setName("historyTable");

        // Modern table header
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(249, 250, 251));
        table.getTableHeader().setForeground(TEXT);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(229, 231, 235)));
        table.getTableHeader().setPreferredSize(new Dimension(0, 45));

        // Alternating row colors
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 250, 251));
                }
                setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        panel.add(tableCard);

        return panel;
    }

    private JPanel createHistoryStatsPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Gradient background
                GradientPaint gradient = new GradientPaint(0, 0, new Color(99, 102, 241, 40),
                        getWidth(), 0, new Color(139, 92, 246, 40));
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                // Border
                g2d.setColor(new Color(99, 102, 241, 100));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 20, 20);

                g2d.dispose();
            }
        };
        panel.setLayout(new GridLayout(1, 4, 20, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        panel.add(createHistoryStatItem("📊", "Total Expenses", "0"));
        panel.add(createHistoryStatItem("💰", "Total Amount", "₹0.00"));
        panel.add(createHistoryStatItem("📈", "This Month", "₹0.00"));
        panel.add(createHistoryStatItem("📅", "Average/Day", "₹0.00"));

        return panel;
    }

    private JPanel createHistoryStatItem(String icon, String label, String value) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(iconLabel);

        panel.add(Box.createVerticalStrut(5));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLabel.setForeground(PRIMARY);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(valueLabel);

        JLabel labelText = new JLabel(label);
        labelText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        labelText.setForeground(TEXT_LIGHT);
        labelText.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(labelText);

        return panel;
    }

    private JPanel createSettingsView() {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setOpaque(false);

        // Modern header
        JLabel iconLabel = new JLabel("⚙️");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        iconLabel.setBounds(40, 20, 50, 50);
        panel.add(iconLabel);

        JLabel titleLabel = new JLabel("Settings");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(TEXT);
        titleLabel.setBounds(100, 20, 500, 45);
        panel.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Manage your account and preferences");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitleLabel.setForeground(TEXT_LIGHT);
        subtitleLabel.setBounds(100, 65, 500, 25);
        panel.add(subtitleLabel);

        // Profile Card
        JPanel profileCard = createProfileCard();
        profileCard.setBounds(40, 110, 520, 250);
        panel.add(profileCard);

        // Preferences Card
        JPanel preferencesCard = createPreferencesCard();
        preferencesCard.setBounds(580, 110, 540, 250);
        panel.add(preferencesCard);

        // App Settings Card
        JPanel appSettingsCard = createAppSettingsCard();
        appSettingsCard.setBounds(40, 380, 520, 410);
        panel.add(appSettingsCard);

        // About & Help Card
        JPanel aboutCard = createAboutCard();
        aboutCard.setBounds(580, 380, 540, 410);
        panel.add(aboutCard);

        return panel;
    }

    private JPanel createProfileCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Shadow
                g2d.setColor(new Color(0, 0, 0, 10));
                g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 20, 20);

                // Background
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                // Gradient header
                GradientPaint gradient = new GradientPaint(0, 0, PRIMARY, getWidth(), 0, ACCENT);
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), 60, 20, 20);

                g2d.dispose();
            }
        };
        card.setLayout(null);
        card.setOpaque(false);

        JLabel headerLabel = new JLabel("👤 Profile Information");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setBounds(20, 18, 300, 25);
        card.add(headerLabel);

        // Avatar
        JLabel avatarLabel = new JLabel("👤");
        avatarLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
        avatarLabel.setBounds(30, 80, 80, 80);
        card.add(avatarLabel);

        // User info
        JLabel nameLabel = new JLabel("<html><b>" + currentUser.getName() + "</b></html>");
        nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        nameLabel.setForeground(TEXT);
        nameLabel.setBounds(130, 80, 360, 25);
        card.add(nameLabel);

        JLabel emailLabel = new JLabel(currentUser.getEmail());
        emailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        emailLabel.setForeground(TEXT_LIGHT);
        emailLabel.setBounds(130, 110, 360, 20);
        card.add(emailLabel);

        JLabel phoneLabel = new JLabel(currentUser.getPhone() != null ? currentUser.getPhone() : "No phone");
        phoneLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        phoneLabel.setForeground(TEXT_LIGHT);
        phoneLabel.setBounds(130, 135, 360, 20);
        card.add(phoneLabel);

        // Edit button
        JButton editBtn = createStyledButton("Edit Profile", PRIMARY, Color.WHITE);
        editBtn.setBounds(30, 185, 460, 45);
        editBtn.addActionListener(e -> {
            ModernDialog.showInfo(this, "Edit Profile",
                    "Profile editing feature coming soon!\nYou'll be able to update your name, email, phone, and avatar.");
        });
        card.add(editBtn);

        return card;
    }

    private JPanel createPreferencesCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(new Color(0, 0, 0, 10));
                g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 20, 20);

                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                GradientPaint gradient = new GradientPaint(0, 0, SUCCESS, getWidth(), 0, new Color(16, 185, 129));
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), 60, 20, 20);

                g2d.dispose();
            }
        };
        card.setLayout(null);
        card.setOpaque(false);

        JLabel headerLabel = new JLabel("🎨 Preferences");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setBounds(20, 18, 300, 25);
        card.add(headerLabel);

        int yPos = 80;

        // Currency
        JLabel currencyLabel = new JLabel("💱 Default Currency");
        currencyLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        currencyLabel.setForeground(TEXT);
        currencyLabel.setBounds(25, yPos, 200, 20);
        card.add(currencyLabel);

        JLabel currencyValue = new JLabel(currentUser.getCurrencyPreference());
        currencyValue.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        currencyValue.setForeground(TEXT_LIGHT);
        currencyValue.setBounds(25, yPos + 25, 480, 20);
        card.add(currencyValue);
        yPos += 65;

        // Language
        JLabel langLabel = new JLabel("🌐 Language");
        langLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        langLabel.setForeground(TEXT);
        langLabel.setBounds(25, yPos, 200, 20);
        card.add(langLabel);

        JLabel langValue = new JLabel("English (US)");
        langValue.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        langValue.setForeground(TEXT_LIGHT);
        langValue.setBounds(25, yPos + 25, 480, 20);
        card.add(langValue);
        yPos += 65;

        // Update button
        JButton updateBtn = createStyledButton("Update Preferences", SUCCESS, Color.WHITE);
        updateBtn.setBounds(25, 195, 490, 45);
        updateBtn.addActionListener(e -> {
            ModernDialog.showInfo(this, "Update Preferences",
                    "Preference updates coming soon!\nYou'll be able to change currency, language, and notifications.");
        });
        card.add(updateBtn);

        return card;
    }

    private JPanel createAppSettingsCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(new Color(0, 0, 0, 10));
                g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 20, 20);

                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                GradientPaint gradient = new GradientPaint(0, 0, WARNING, getWidth(), 0, new Color(245, 158, 11));
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), 60, 20, 20);

                g2d.dispose();
            }
        };
        card.setLayout(null);
        card.setOpaque(false);

        JLabel headerLabel = new JLabel("🔧 App Settings");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setBounds(20, 18, 300, 25);
        card.add(headerLabel);

        int yPos = 80;

        // Notification toggle
        JLabel notifLabel = new JLabel("🔔 Notifications");
        notifLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        notifLabel.setForeground(TEXT);
        notifLabel.setBounds(25, yPos, 200, 20);
        card.add(notifLabel);

        JCheckBox notifCheck = new JCheckBox("Enable notifications");
        notifCheck.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        notifCheck.setForeground(TEXT_LIGHT);
        notifCheck.setBounds(25, yPos + 25, 300, 25);
        notifCheck.setSelected(true);
        notifCheck.setOpaque(false);
        card.add(notifCheck);
        yPos += 70;

        // Dark mode toggle
        JLabel themeLabel = new JLabel("🌙 Theme");
        themeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        themeLabel.setForeground(TEXT);
        themeLabel.setBounds(25, yPos, 200, 20);
        card.add(themeLabel);

        JCheckBox darkModeCheck = new JCheckBox("Enable dark mode");
        darkModeCheck.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        darkModeCheck.setForeground(TEXT_LIGHT);
        darkModeCheck.setBounds(25, yPos + 25, 300, 25);
        darkModeCheck.setOpaque(false);
        card.add(darkModeCheck);
        yPos += 70;

        // Auto-settle toggle
        JLabel autoLabel = new JLabel("💰 Auto-Settle");
        autoLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        autoLabel.setForeground(TEXT);
        autoLabel.setBounds(25, yPos, 200, 20);
        card.add(autoLabel);

        JCheckBox autoCheck = new JCheckBox("Auto-settle small amounts (<$1)");
        autoCheck.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        autoCheck.setForeground(TEXT_LIGHT);
        autoCheck.setBounds(25, yPos + 25, 300, 25);
        autoCheck.setOpaque(false);
        card.add(autoCheck);
        yPos += 80;

        // Save button
        JButton saveBtn = createStyledButton("Save Settings", WARNING, Color.WHITE);
        saveBtn.setBounds(25, yPos, 220, 45);
        saveBtn.addActionListener(e -> {
            ModernDialog.showSuccess(this, "Settings Saved",
                    "Your app settings have been saved successfully!");
        });
        card.add(saveBtn);

        // Reset button
        JButton resetBtn = createStyledButton("Reset to Default", new Color(229, 231, 235), TEXT);
        resetBtn.setBounds(265, yPos, 220, 45);
        resetBtn.addActionListener(e -> {
            notifCheck.setSelected(true);
            darkModeCheck.setSelected(false);
            autoCheck.setSelected(false);
        });
        card.add(resetBtn);

        return card;
    }

    private JPanel createAboutCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(new Color(0, 0, 0, 10));
                g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 20, 20);

                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                GradientPaint gradient = new GradientPaint(0, 0, SECONDARY, getWidth(), 0, new Color(219, 39, 119));
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), 60, 20, 20);

                g2d.dispose();
            }
        };
        card.setLayout(null);
        card.setOpaque(false);

        JLabel headerLabel = new JLabel("ℹ️ About & Help");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerLabel.setForeground(Color.WHITE);
        headerLabel.setBounds(20, 18, 300, 25);
        card.add(headerLabel);

        int yPos = 80;

        // Version info
        JLabel versionLabel = new JLabel("💰 Splitwise v2.0 - Ultra-Modern Edition");
        versionLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        versionLabel.setForeground(TEXT);
        versionLabel.setBounds(25, yPos, 480, 25);
        card.add(versionLabel);
        yPos += 40;

        // Description
        JLabel descLabel = new JLabel(
                "<html>A beautiful expense sharing application with modern UI/UX design.<br><br>" +
                        "Features include:<br>" +
                        "• Modern glass morphism design<br>" +
                        "• Real-time expense tracking<br>" +
                        "• Smart balance calculations<br>" +
                        "• Multi-currency support<br>" +
                        "• Beautiful animations</html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descLabel.setForeground(TEXT_LIGHT);
        descLabel.setBounds(25, yPos, 480, 150);
        card.add(descLabel);
        yPos += 170;

        // Help buttons
        JButton helpBtn = createStyledButton("📚 Help Center", SECONDARY, Color.WHITE);
        helpBtn.setBounds(25, yPos, 150, 45);
        helpBtn.addActionListener(e -> {
            ModernDialog.showInfo(this, "Help Center",
                    "Need help?\n\n" +
                            "• Check our FAQ section\n" +
                            "• Watch tutorial videos\n" +
                            "• Contact support team\n\n" +
                            "Email: support@splitwise.com");
        });
        card.add(helpBtn);

        JButton feedbackBtn = createStyledButton("💬 Feedback", SECONDARY, Color.WHITE);
        feedbackBtn.setBounds(195, yPos, 150, 45);
        feedbackBtn.addActionListener(e -> {
            ModernDialog.showInfo(this, "Send Feedback",
                    "We'd love to hear from you!\n\n" +
                            "Share your thoughts, suggestions,\n" +
                            "or report issues to help us improve.");
        });
        card.add(feedbackBtn);

        JButton aboutBtn = createStyledButton("ℹ️ About", SECONDARY, Color.WHITE);
        aboutBtn.setBounds(365, yPos, 145, 45);
        aboutBtn.addActionListener(e -> {
            ModernDialog.showInfo(this, "About Splitwise",
                    "💰 Splitwise v2.0\n" +
                            "Ultra-Modern Edition\n\n" +
                            "Developed with ❤️ using Java Swing\n\n" +
                            "© 2025 Splitwise. All rights reserved.");
        });
        card.add(aboutBtn);

        return card;
    }

    private void handleAddExpense(JPanel formCard, List<JCheckBox> participantCheckboxes) {
        try {
            // Get form values
            ModernTextField descField = (ModernTextField) findComponentByName(formCard, "description");
            ModernTextField amountField = (ModernTextField) findComponentByName(formCard, "amount");
            JComboBox<String> currencyBox = (JComboBox<String>) findComponentByName(formCard, "currency");
            JComboBox<String> categoryBox = (JComboBox<String>) findComponentByName(formCard, "category");
            JComboBox<String> splitBox = (JComboBox<String>) findComponentByName(formCard, "splitType");

            String description = descField.getText().trim();
            double amount = Double.parseDouble(amountField.getText().trim());
            String currency = (String) currencyBox.getSelectedItem();
            String category = (String) categoryBox.getSelectedItem();
            Expense.SplitType splitType = Expense.SplitType.valueOf((String) splitBox.getSelectedItem());

            // Get selected participants
            List<Integer> participantIds = new ArrayList<>();
            for (JCheckBox cb : participantCheckboxes) {
                if (cb.isSelected()) {
                    participantIds.add((Integer) cb.getClientProperty("userId"));
                }
            }

            if (description.isEmpty() || amount <= 0) {
                showError("Please enter valid description and amount");
                return;
            }

            if (participantIds.isEmpty()) {
                showError("Please select at least one participant");
                return;
            }

            // Create expense
            Expense expense = new Expense(null, currentUser.getId(), amount, category, description, currency,
                    splitType);

            // Calculate equal splits
            Map<Integer, Double> customAmounts = new HashMap<>();
            double equalShare = amount / (participantIds.size() + 1); // +1 for payer
            for (int id : participantIds) {
                customAmounts.put(id, equalShare);
            }

            int expenseId = expenseController.addExpense(expense, participantIds, customAmounts);

            if (expenseId > 0) {
                showSuccess("Expense added successfully!");
                // Clear form
                descField.setText("");
                amountField.setText("");
                for (JCheckBox cb : participantCheckboxes) {
                    cb.setSelected(false);
                }
                // Reload dashboard
                cardLayout.show(contentPanel, "dashboard");
                loadDashboardData();
            } else {
                showError("Failed to add expense");
            }

        } catch (NumberFormatException e) {
            showError("Please enter a valid amount");
        } catch (Exception e) {
            showError("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadDashboardData() {
        try {
            // Get balance summary
            Map<String, Double> balanceSummary = balanceController.getBalanceSummary(currentUser.getId());
            double totalOwed = balanceSummary.get("totalOwed");
            double totalOwedTo = balanceSummary.get("totalOwedTo");

            // Get expense stats
            Map<String, Object> expenseStats = expenseController.getExpenseStats(currentUser.getId(), "THIS_MONTH");
            double totalExpenses = (Double) expenseStats.get("total");
            double monthlySavings = totalOwedTo - totalOwed; // Net balance this month

            // Update stat cards
            String symbol = AppUtils.getCurrencySymbol(currentUser.getCurrencyPreference());
            updateStatCard("totalExpenses", symbol + " " + String.format("%.2f", totalExpenses));
            updateStatCard("youOwe", symbol + " " + String.format("%.2f", totalOwed));
            updateStatCard("owedToYou", symbol + " " + String.format("%.2f", totalOwedTo));
            updateStatCard("monthlySavings", symbol + " " + String.format("%.2f", monthlySavings));

            // Update recent activity
            List<String> activities = transactionController.getRecentActivity(currentUser.getId(), 5);
            updateRecentActivity(activities);

        } catch (Exception e) {
            System.err.println("Error loading dashboard data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateStatCard(String cardName, String value) {
        // Find and update stat card labels
        Component[] components = contentPanel.getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                updateStatCardRecursive((JPanel) comp, cardName, value);
            }
        }
    }

    private void updateStatCardRecursive(JPanel panel, String cardName, String value) {
        if (cardName.equals(panel.getName())) {
            for (Component child : panel.getComponents()) {
                if (child instanceof JLabel && "value".equals(child.getName())) {
                    ((JLabel) child).setText(value);
                    return;
                }
            }
        }

        for (Component comp : panel.getComponents()) {
            if (comp instanceof JPanel) {
                updateStatCardRecursive((JPanel) comp, cardName, value);
            }
        }
    }

    private void updateRecentActivity(List<String> activities) {
        if (recentActivityPanel == null)
            return;

        recentActivityPanel.removeAll();
        recentActivityPanel.setLayout(new BoxLayout(recentActivityPanel, BoxLayout.Y_AXIS));

        for (String activity : activities) {
            JPanel activityItem = new JPanel(new BorderLayout(10, 0));
            activityItem.setBackground(Color.WHITE);
            activityItem.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(240, 240, 240)),
                    BorderFactory.createEmptyBorder(12, 15, 12, 15)));
            activityItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

            JLabel icon = new JLabel("💰");
            icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
            activityItem.add(icon, BorderLayout.WEST);

            JLabel text = new JLabel(activity);
            text.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            text.setForeground(TEXT);
            activityItem.add(text, BorderLayout.CENTER);

            recentActivityPanel.add(activityItem);
        }

        if (activities.isEmpty()) {
            JLabel emptyLabel = new JLabel("No recent activity");
            emptyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            emptyLabel.setForeground(TEXT_LIGHT);
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            recentActivityPanel.add(Box.createVerticalStrut(20));
            recentActivityPanel.add(emptyLabel);
        }

        recentActivityPanel.revalidate();
        recentActivityPanel.repaint();
    }

    private void updateSummaryCard(String cardName, String amount) {
        Component[] components = ((JPanel) contentPanel.getComponent(0)).getComponents();
        for (Component comp : components) {
            if (comp instanceof RoundedPanel && cardName.equals(comp.getName())) {
                RoundedPanel card = (RoundedPanel) comp;
                for (Component child : card.getComponents()) {
                    if (child instanceof JLabel && "amount".equals(child.getName())) {
                        ((JLabel) child).setText(amount);
                    }
                }
            }
        }
    }

    private void updateRecentExpenses(List<Expense> expenses) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG);

        for (Expense expense : expenses) {
            RoundedPanel expenseCard = new RoundedPanel(Color.WHITE, 10);
            expenseCard.setMaximumSize(new Dimension(850, 80));
            expenseCard.setLayout(new BorderLayout(15, 0));
            expenseCard.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

            JLabel descLabel = new JLabel(expense.getDescription());
            descLabel.setFont(new Font("SF Pro Display", Font.BOLD, 16));
            expenseCard.add(descLabel, BorderLayout.WEST);

            JLabel amountLabel = new JLabel(expense.getCurrency() + " " + String.format("%.2f", expense.getAmount()));
            amountLabel.setFont(new Font("SF Pro Display", Font.BOLD, 18));
            amountLabel.setForeground(PRIMARY);
            expenseCard.add(amountLabel, BorderLayout.EAST);

            panel.add(expenseCard);
            panel.add(Box.createVerticalStrut(10));
        }

        Component[] components = ((JPanel) contentPanel.getComponent(0)).getComponents();
        for (Component comp : components) {
            if (comp instanceof JScrollPane && "recentExpenses".equals(comp.getName())) {
                ((JScrollPane) comp).setViewportView(panel);
            }
        }
    }

    private void loadBalancesData() {
        List<Balance> balances = balanceController.getUserBalances(currentUser.getId());

        // Update balance summary cards
        Map<String, Double> summary = balanceController.getBalanceSummary(currentUser.getId());
        updateBalanceSummary(summary);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG);

        if (balances.isEmpty()) {
            JLabel noBalanceLabel = new JLabel(
                    "<html><center>🎉<br/>You're all settled up!<br/><span style='font-size:12px; color: #9CA3AF;'>No pending balances</span></center></html>");
            noBalanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
            noBalanceLabel.setForeground(SUCCESS);
            noBalanceLabel.setHorizontalAlignment(SwingConstants.CENTER);
            panel.add(Box.createVerticalStrut(40));
            panel.add(noBalanceLabel);
        } else {
            for (Balance balance : balances) {
                RoundedPanel balanceCard = new RoundedPanel(Color.WHITE, 12);
                balanceCard.setMaximumSize(new Dimension(1050, 100));
                balanceCard.setLayout(new BorderLayout(20, 0));
                balanceCard.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

                // Add subtle shadow effect
                balanceCard.setBackground(Color.WHITE);

                // Left side - User info
                JPanel leftPanel = new JPanel(new BorderLayout(10, 5));
                leftPanel.setBackground(Color.WHITE);

                JLabel nameLabel = new JLabel(balance.getUserName());
                nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
                nameLabel.setForeground(TEXT);

                String statusText = balance.isOwedByCurrentUser()
                        ? "<html><span style='color: #EF4444;'>You owe</span></html>"
                        : "<html><span style='color: #10B981;'>Owes you</span></html>";
                JLabel statusLabel = new JLabel(statusText);
                statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

                leftPanel.add(nameLabel, BorderLayout.NORTH);
                leftPanel.add(statusLabel, BorderLayout.CENTER);

                // Center - Amount
                JLabel amountLabel = new JLabel(AppUtils.formatCurrency(balance.getCurrency(), balance.getAmount()));
                amountLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
                amountLabel.setForeground(balance.isOwedByCurrentUser() ? new Color(239, 68, 68) : PRIMARY);

                balanceCard.add(leftPanel, BorderLayout.WEST);
                balanceCard.add(amountLabel, BorderLayout.CENTER);

                // Right side - Action button
                if (balance.isOwedByCurrentUser()) {
                    ModernButton settleButton = ModernButton.createSuccessButton("Settle Up");
                    settleButton.setPreferredSize(new Dimension(120, 40));
                    settleButton.addActionListener(e -> handleSettle(balance));
                    balanceCard.add(settleButton, BorderLayout.EAST);
                } else {
                    JLabel remindLabel = new JLabel("💸");
                    remindLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
                    remindLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    remindLabel.setToolTipText("Send reminder");
                    balanceCard.add(remindLabel, BorderLayout.EAST);
                }

                panel.add(balanceCard);
                panel.add(Box.createVerticalStrut(12));
            }
        }

        // Find and update the balances list scroll pane
        updateBalancesListPanel(panel);
    }

    private void updateBalanceSummary(Map<String, Double> summary) {
        String symbol = AppUtils.getCurrencySymbol(currentUser.getCurrencyPreference());
        double totalBalance = summary.get("netBalance");
        double totalOwed = summary.get("totalOwed");
        double totalOwedTo = summary.get("totalOwedTo");

        // Update balance summary cards if they exist
        updateStatCard("balanceTotalOwed", symbol + " " + String.format("%.2f", totalOwed));
        updateStatCard("balanceTotalOwedTo", symbol + " " + String.format("%.2f", totalOwedTo));
        updateStatCard("balanceNet", symbol + " " + String.format("%.2f", totalBalance));
    }

    private void updateBalancesListPanel(JPanel panel) {
        Component[] components = findBalancesView().getComponents();
        for (Component comp : components) {
            if (comp instanceof JScrollPane && "balancesList".equals(comp.getName())) {
                ((JScrollPane) comp).setViewportView(panel);
                break;
            }
        }
    }

    private JPanel findBalancesView() {
        for (Component comp : contentPanel.getComponents()) {
            if (comp.getName() != null && comp.getName().equals("balancesView")) {
                return (JPanel) comp;
            }
        }
        return new JPanel(); // Return empty panel if not found
    }

    private void loadHistoryData() {
        loadHistoryData("All Time", "All Categories");
    }

    private void loadHistoryData(String period, String category) {
        List<Expense> expenses = expenseController.getFilteredExpenses(currentUser.getId(), period, category);

        // Update history stats
        Map<String, Object> stats = expenseController.getExpenseStats(currentUser.getId(), period);
        int totalCount = (Integer) stats.get("count");
        double totalAmount = (Double) stats.get("total");
        double avgPerDay = transactionController.getMonthlyAverageSpending(currentUser.getId());

        updateHistoryStats(totalCount, totalAmount, avgPerDay);

        // Update table
        Component[] components = findHistoryView().getComponents();
        for (Component comp : components) {
            if (comp instanceof JScrollPane) {
                JTable table = (JTable) ((JScrollPane) comp).getViewport().getView();
                DefaultTableModel model = (DefaultTableModel) table.getModel();
                model.setRowCount(0);

                for (Expense expense : expenses) {
                    String date = AppUtils.formatDate(expense.getDate());
                    User payer = userController.getUserById(expense.getPayerId());
                    String payerName = (payer != null && payer.getId() == currentUser.getId()) ? "You"
                            : (payer != null ? payer.getName() : "User#" + expense.getPayerId());

                    model.addRow(new Object[] {
                            date,
                            expense.getDescription(),
                            expense.getCategory(),
                            String.format("%.2f", expense.getAmount()),
                            expense.getCurrency(),
                            payerName
                    });
                }

                historyTableModel = model;
                break;
            }
        }
    }

    private void updateHistoryStats(int count, double total, double avgPerDay) {
        String symbol = AppUtils.getCurrencySymbol(currentUser.getCurrencyPreference());
        updateStatCard("historyCount", String.valueOf(count));
        updateStatCard("historyTotal", symbol + " " + String.format("%.2f", total));
        updateStatCard("historyAvg", symbol + " " + String.format("%.2f", avgPerDay));
    }

    private JPanel findHistoryView() {
        for (Component comp : contentPanel.getComponents()) {
            if (comp.getName() != null && comp.getName().equals("historyView")) {
                return (JPanel) comp;
            }
        }
        return new JPanel();
    }

    private void handleSettle(Balance balance) {
        String userName = balance.getUserName();
        double amount = Math.abs(balance.getAmount());
        String currency = balance.getCurrency();

        boolean confirm = ModernDialog.showConfirm(this,
                "Confirm Settlement",
                String.format(
                        "Settle payment with %s?\n\nAmount: %s\n\nThis will record the payment and update balances.",
                        userName, AppUtils.formatCurrency(currency, amount)));

        if (confirm) {
            int payerId = currentUser.getId();
            int receiverId = balance.getUserId();
            String notes = "Settled via Splitwise Dashboard";

            boolean success = balanceController.settleBalance(payerId, receiverId, amount, currency, notes);

            if (success) {
                ModernDialog.showSuccess(this, "Payment Recorded! 💰",
                        String.format("Successfully settled %s with %s.\nYour balances have been updated.",
                                AppUtils.formatCurrency(currency, amount), userName));

                // Refresh all data
                loadBalancesData();
                loadDashboardData();
                loadHistoryData();
            } else {
                ModernDialog.showError(this, "Settlement Failed",
                        "Failed to record the settlement. Please try again.");
            }
        }
    }

    private Component findComponentByName(Container container, String name) {
        for (Component comp : container.getComponents()) {
            if (name.equals(comp.getName())) {
                return comp;
            }
            if (comp instanceof Container) {
                Component found = findComponentByName((Container) comp, name);
                if (found != null)
                    return found;
            }
        }
        return null;
    }

    private void handleLogout() {
        boolean confirm = ModernDialog.showConfirm(this,
                "Confirm Logout",
                "Are you sure you want to logout?\nYou'll need to login again to access your account.");

        if (confirm) {
            new LoginFrame().setVisible(true);
            dispose();
        }
    }

    private void showError(String message) {
        ModernDialog.showError(this, "Error", message);
    }

    private void showSuccess(String message) {
        ModernDialog.showSuccess(this, "Success", message);
    }

    private void startEntranceAnimation() {
        cardScale = 0.95f;
        dashboardAnimationTimer = new Timer(20, e -> {
            cardScale += 0.01f;
            if (cardScale >= 1.0f) {
                cardScale = 1.0f;
                dashboardAnimationTimer.stop();
            }
            contentPanel.repaint();
        });
        dashboardAnimationTimer.start();
    }

    private void showNotifications() {
        ModernDialog.showInfo(this, "Notifications 🔔",
                "You're all caught up!\n\n" +
                        "• No pending settlements\n" +
                        "• All expenses synced\n" +
                        "• 0 new friend requests\n\n" +
                        "Check back later for updates!");
    }
}
