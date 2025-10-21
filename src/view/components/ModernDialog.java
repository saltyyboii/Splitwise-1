package view.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

/**
 * Modern, animated dialog with glass morphism and gradient effects
 * Replaces standard JOptionPane with beautiful custom popups
 */
public class ModernDialog extends JDialog {
    private static final Color PRIMARY_COLOR = new Color(99, 102, 241); // Indigo
    private static final Color SECONDARY_COLOR = new Color(236, 72, 153); // Pink
    private static final Color SUCCESS_COLOR = new Color(34, 197, 94); // Green
    private static final Color WARNING_COLOR = new Color(251, 146, 60); // Orange
    private static final Color ERROR_COLOR = new Color(239, 68, 68); // Red
    private static final Color TEXT_COLOR = new Color(30, 30, 30);

    private float scale = 0.7f; // For zoom-in animation
    private Timer animationTimer;
    private DialogType type;

    public enum DialogType {
        SUCCESS, ERROR, WARNING, INFO, CONFIRM
    }

    private ModernDialog(Frame parent, String title, String message, DialogType type) {
        super(parent, title, true);
        this.type = type;

        setUndecorated(true);
        setSize(450, 280);
        setLocationRelativeTo(parent);
        setBackground(new Color(0, 0, 0, 0));

        // Create content
        JPanel contentPanel = createContentPanel(title, message);
        setContentPane(contentPanel);

        // Start zoom-in animation
        startAnimation();
    }

    private JPanel createContentPanel(String title, String message) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int width = getWidth();
                int height = getHeight();

                // Apply scale transform for animation
                g2d.translate(width / 2.0, height / 2.0);
                g2d.scale(scale, scale);
                g2d.translate(-width / 2.0, -height / 2.0);

                // Semi-transparent background
                g2d.setColor(new Color(0, 0, 0, 100));
                g2d.fillRoundRect(5, 5, width - 10, height - 10, 25, 25);

                // Glass morphism card with gradient border
                GradientPaint borderGradient = new GradientPaint(0, 0, getDialogColor(),
                        width, height, getDialogColor().brighter());
                g2d.setPaint(borderGradient);
                g2d.setStroke(new BasicStroke(3));
                g2d.drawRoundRect(0, 0, width - 1, height - 1, 30, 30);

                // White background with slight transparency
                g2d.setColor(new Color(255, 255, 255, 250));
                g2d.fillRoundRect(0, 0, width - 1, height - 1, 30, 30);

                g2d.dispose();
            }
        };

        panel.setOpaque(false);
        panel.setLayout(new BorderLayout(0, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // Icon and title panel
        JPanel headerPanel = new JPanel(new BorderLayout(15, 0));
        headerPanel.setOpaque(false);

        // Animated icon
        JLabel iconLabel = new JLabel(getDialogIcon());
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        headerPanel.add(iconLabel, BorderLayout.WEST);

        // Title with gradient
        JLabel titleLabel = new JLabel(title) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gradient = new GradientPaint(0, 0, getDialogColor(),
                        getWidth(), 0, getDialogColor().brighter());
                g2d.setPaint(gradient);
                g2d.setFont(getFont());

                FontMetrics fm = g2d.getFontMetrics();
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), 0, y);

                g2d.dispose();
            }
        };
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        panel.add(headerPanel, BorderLayout.NORTH);

        // Message with word wrap
        JTextArea messageArea = new JTextArea(message);
        messageArea.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        messageArea.setForeground(TEXT_COLOR);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setEditable(false);
        messageArea.setOpaque(false);
        messageArea.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        panel.add(messageArea, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        buttonPanel.setOpaque(false);

        JButton okButton = createModernButton("OK", getDialogColor());
        okButton.addActionListener(e -> {
            animateClose();
        });
        buttonPanel.add(okButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JButton createModernButton(String text, Color baseColor) {
        JButton button = new JButton(text) {
            private Color currentColor = baseColor;
            private Timer hoverTimer;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Gradient button background
                GradientPaint gradient = new GradientPaint(0, 0, currentColor,
                        getWidth(), getHeight(), currentColor.brighter());
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                // Glossy overlay
                GradientPaint glossy = new GradientPaint(0, 0, new Color(255, 255, 255, 80),
                        0, getHeight() / 2, new Color(255, 255, 255, 0));
                g2d.setPaint(glossy);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight() / 2, 15, 15);

                // Text
                g2d.setColor(Color.WHITE);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(getText(), x, y);

                g2d.dispose();
            }

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (hoverTimer != null)
                            hoverTimer.stop();
                        hoverTimer = new Timer(15, evt -> {
                            currentColor = blendColors(currentColor, SECONDARY_COLOR, 0.1f);
                            repaint();
                            if (colorsEqual(currentColor, SECONDARY_COLOR)) {
                                hoverTimer.stop();
                            }
                        });
                        hoverTimer.start();
                        setCursor(new Cursor(Cursor.HAND_CURSOR));
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        if (hoverTimer != null)
                            hoverTimer.stop();
                        hoverTimer = new Timer(15, evt -> {
                            currentColor = blendColors(currentColor, baseColor, 0.1f);
                            repaint();
                            if (colorsEqual(currentColor, baseColor)) {
                                hoverTimer.stop();
                            }
                        });
                        hoverTimer.start();
                        setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                    }
                });
            }
        };

        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setPreferredSize(new Dimension(100, 40));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private Color getDialogColor() {
        switch (type) {
            case SUCCESS:
                return SUCCESS_COLOR;
            case ERROR:
                return ERROR_COLOR;
            case WARNING:
                return WARNING_COLOR;
            case CONFIRM:
                return PRIMARY_COLOR;
            default:
                return PRIMARY_COLOR;
        }
    }

    private String getDialogIcon() {
        switch (type) {
            case SUCCESS:
                return "✓";
            case ERROR:
                return "✕";
            case WARNING:
                return "⚠";
            case CONFIRM:
                return "?";
            default:
                return "ℹ";
        }
    }

    private void startAnimation() {
        animationTimer = new Timer(16, e -> {
            scale += 0.03f;
            if (scale >= 1.0f) {
                scale = 1.0f;
                animationTimer.stop();
            }
            repaint();
        });
        animationTimer.start();
    }

    private void animateClose() {
        Timer closeTimer = new Timer(16, null);
        closeTimer.addActionListener(e -> {
            scale -= 0.05f;
            if (scale <= 0.0f) {
                closeTimer.stop();
                dispose();
            }
            repaint();
        });
        closeTimer.start();
    }

    private Color blendColors(Color c1, Color c2, float ratio) {
        float inverseRatio = 1.0f - ratio;
        return new Color(
                (int) (c1.getRed() * inverseRatio + c2.getRed() * ratio),
                (int) (c1.getGreen() * inverseRatio + c2.getGreen() * ratio),
                (int) (c1.getBlue() * inverseRatio + c2.getBlue() * ratio));
    }

    private boolean colorsEqual(Color c1, Color c2) {
        return Math.abs(c1.getRed() - c2.getRed()) < 5 &&
                Math.abs(c1.getGreen() - c2.getGreen()) < 5 &&
                Math.abs(c1.getBlue() - c2.getBlue()) < 5;
    }

    // Static convenience methods
    public static void showSuccess(Component parent, String title, String message) {
        Frame frame = (Frame) SwingUtilities.getWindowAncestor(parent);
        ModernDialog dialog = new ModernDialog(frame, title, message, DialogType.SUCCESS);
        dialog.setVisible(true);
    }

    public static void showError(Component parent, String title, String message) {
        Frame frame = (Frame) SwingUtilities.getWindowAncestor(parent);
        ModernDialog dialog = new ModernDialog(frame, title, message, DialogType.ERROR);
        dialog.setVisible(true);
    }

    public static void showWarning(Component parent, String title, String message) {
        Frame frame = (Frame) SwingUtilities.getWindowAncestor(parent);
        ModernDialog dialog = new ModernDialog(frame, title, message, DialogType.WARNING);
        dialog.setVisible(true);
    }

    public static void showInfo(Component parent, String title, String message) {
        Frame frame = (Frame) SwingUtilities.getWindowAncestor(parent);
        ModernDialog dialog = new ModernDialog(frame, title, message, DialogType.INFO);
        dialog.setVisible(true);
    }

    public static boolean showConfirm(Component parent, String title, String message) {
        Frame frame = (Frame) SwingUtilities.getWindowAncestor(parent);
        ConfirmDialog dialog = new ConfirmDialog(frame, title, message);
        dialog.setVisible(true);
        return dialog.isConfirmed();
    }

    // Confirm dialog with Yes/No buttons
    private static class ConfirmDialog extends JDialog {
        private boolean confirmed = false;
        private float scale = 0.7f;
        private Timer animationTimer;

        public ConfirmDialog(Frame parent, String title, String message) {
            super(parent, title, true);

            setUndecorated(true);
            setSize(450, 280);
            setLocationRelativeTo(parent);
            setBackground(new Color(0, 0, 0, 0));

            JPanel contentPanel = createContentPanel(title, message);
            setContentPane(contentPanel);

            startAnimation();
        }

        private JPanel createContentPanel(String title, String message) {
            JPanel panel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    int width = getWidth();
                    int height = getHeight();

                    g2d.translate(width / 2.0, height / 2.0);
                    g2d.scale(scale, scale);
                    g2d.translate(-width / 2.0, -height / 2.0);

                    g2d.setColor(new Color(0, 0, 0, 100));
                    g2d.fillRoundRect(5, 5, width - 10, height - 10, 25, 25);

                    GradientPaint borderGradient = new GradientPaint(0, 0, PRIMARY_COLOR,
                            width, height, PRIMARY_COLOR.brighter());
                    g2d.setPaint(borderGradient);
                    g2d.setStroke(new BasicStroke(3));
                    g2d.drawRoundRect(0, 0, width - 1, height - 1, 30, 30);

                    g2d.setColor(new Color(255, 255, 255, 250));
                    g2d.fillRoundRect(0, 0, width - 1, height - 1, 30, 30);

                    g2d.dispose();
                }
            };

            panel.setOpaque(false);
            panel.setLayout(new BorderLayout(0, 20));
            panel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

            // Header
            JPanel headerPanel = new JPanel(new BorderLayout(15, 0));
            headerPanel.setOpaque(false);

            JLabel iconLabel = new JLabel("?");
            iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
            headerPanel.add(iconLabel, BorderLayout.WEST);

            JLabel titleLabel = new JLabel(title) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    GradientPaint gradient = new GradientPaint(0, 0, PRIMARY_COLOR,
                            getWidth(), 0, PRIMARY_COLOR.brighter());
                    g2d.setPaint(gradient);
                    g2d.setFont(getFont());

                    FontMetrics fm = g2d.getFontMetrics();
                    int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                    g2d.drawString(getText(), 0, y);

                    g2d.dispose();
                }
            };
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
            headerPanel.add(titleLabel, BorderLayout.CENTER);

            panel.add(headerPanel, BorderLayout.NORTH);

            // Message
            JTextArea messageArea = new JTextArea(message);
            messageArea.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            messageArea.setForeground(TEXT_COLOR);
            messageArea.setLineWrap(true);
            messageArea.setWrapStyleWord(true);
            messageArea.setEditable(false);
            messageArea.setOpaque(false);
            messageArea.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

            panel.add(messageArea, BorderLayout.CENTER);

            // Buttons
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
            buttonPanel.setOpaque(false);

            JButton noButton = createModernButton("No", ERROR_COLOR);
            noButton.addActionListener(e -> {
                confirmed = false;
                animateClose();
            });
            buttonPanel.add(noButton);

            JButton yesButton = createModernButton("Yes", SUCCESS_COLOR);
            yesButton.addActionListener(e -> {
                confirmed = true;
                animateClose();
            });
            buttonPanel.add(yesButton);

            panel.add(buttonPanel, BorderLayout.SOUTH);

            return panel;
        }

        private JButton createModernButton(String text, Color baseColor) {
            JButton button = new JButton(text) {
                private Color currentColor = baseColor;
                private Timer hoverTimer;

                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    GradientPaint gradient = new GradientPaint(0, 0, currentColor,
                            getWidth(), getHeight(), currentColor.brighter());
                    g2d.setPaint(gradient);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                    GradientPaint glossy = new GradientPaint(0, 0, new Color(255, 255, 255, 80),
                            0, getHeight() / 2, new Color(255, 255, 255, 0));
                    g2d.setPaint(glossy);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight() / 2, 15, 15);

                    g2d.setColor(Color.WHITE);
                    g2d.setFont(getFont());
                    FontMetrics fm = g2d.getFontMetrics();
                    int x = (getWidth() - fm.stringWidth(getText())) / 2;
                    int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                    g2d.drawString(getText(), x, y);

                    g2d.dispose();
                }

                {
                    addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseEntered(MouseEvent e) {
                            if (hoverTimer != null)
                                hoverTimer.stop();
                            hoverTimer = new Timer(15, evt -> {
                                currentColor = blendColors(currentColor, SECONDARY_COLOR, 0.1f);
                                repaint();
                                if (colorsEqual(currentColor, SECONDARY_COLOR)) {
                                    hoverTimer.stop();
                                }
                            });
                            hoverTimer.start();
                            setCursor(new Cursor(Cursor.HAND_CURSOR));
                        }

                        @Override
                        public void mouseExited(MouseEvent e) {
                            if (hoverTimer != null)
                                hoverTimer.stop();
                            hoverTimer = new Timer(15, evt -> {
                                currentColor = blendColors(currentColor, baseColor, 0.1f);
                                repaint();
                                if (colorsEqual(currentColor, baseColor)) {
                                    hoverTimer.stop();
                                }
                            });
                            hoverTimer.start();
                            setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                        }
                    });
                }
            };

            button.setFont(new Font("Segoe UI", Font.BOLD, 14));
            button.setPreferredSize(new Dimension(100, 40));
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setContentAreaFilled(false);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));

            return button;
        }

        private void startAnimation() {
            animationTimer = new Timer(16, e -> {
                scale += 0.03f;
                if (scale >= 1.0f) {
                    scale = 1.0f;
                    animationTimer.stop();
                }
                repaint();
            });
            animationTimer.start();
        }

        private void animateClose() {
            Timer closeTimer = new Timer(16, null);
            closeTimer.addActionListener(e -> {
                scale -= 0.05f;
                if (scale <= 0.0f) {
                    closeTimer.stop();
                    dispose();
                }
                repaint();
            });
            closeTimer.start();
        }

        private Color blendColors(Color c1, Color c2, float ratio) {
            float inverseRatio = 1.0f - ratio;
            return new Color(
                    (int) (c1.getRed() * inverseRatio + c2.getRed() * ratio),
                    (int) (c1.getGreen() * inverseRatio + c2.getGreen() * ratio),
                    (int) (c1.getBlue() * inverseRatio + c2.getBlue() * ratio));
        }

        private boolean colorsEqual(Color c1, Color c2) {
            return Math.abs(c1.getRed() - c2.getRed()) < 5 &&
                    Math.abs(c1.getGreen() - c2.getGreen()) < 5 &&
                    Math.abs(c1.getBlue() - c2.getBlue()) < 5;
        }

        public boolean isConfirmed() {
            return confirmed;
        }
    }
}
