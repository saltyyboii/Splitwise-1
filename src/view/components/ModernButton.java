package view.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Modern Apple-style button with hover effects
 */
public class ModernButton extends JButton {
    private Color normalColor;
    private Color hoverColor;
    private Color pressedColor;
    private Color textColor;
    private int cornerRadius = 12;
    private boolean isHovered = false;
    private boolean isPressed = false;

    public ModernButton(String text) {
        this(text, new Color(65, 138, 242)); // Default primary color
    }

    public ModernButton(String text, Color bgColor) {
        super(text);
        this.normalColor = bgColor;
        this.hoverColor = bgColor.darker();
        this.pressedColor = bgColor.darker().darker();
        this.textColor = Color.WHITE;

        setupButton();
    }

    private void setupButton() {
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setForeground(textColor);
        setFont(new Font("SF Pro Display", Font.BOLD, 14));
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Add hover effects
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                isPressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                isPressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Determine color based on state
        Color currentColor = normalColor;
        if (isPressed) {
            currentColor = pressedColor;
        } else if (isHovered) {
            currentColor = hoverColor;
        }

        // Draw button background
        g2.setColor(currentColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);

        // Draw text
        g2.setColor(textColor);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int textX = (getWidth() - fm.stringWidth(getText())) / 2;
        int textY = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(getText(), textX, textY);

        g2.dispose();
    }

    public void setNormalColor(Color color) {
        this.normalColor = color;
        this.hoverColor = color.darker();
        this.pressedColor = color.darker().darker();
        repaint();
    }

    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }

    public static ModernButton createPrimaryButton(String text) {
        return new ModernButton(text, new Color(65, 138, 242));
    }

    public static ModernButton createSecondaryButton(String text) {
        ModernButton button = new ModernButton(text, new Color(214, 43, 112));
        return button;
    }

    public static ModernButton createSuccessButton(String text) {
        return new ModernButton(text, new Color(25, 206, 179));
    }

    public static ModernButton createGhostButton(String text) {
        ModernButton button = new ModernButton(text, new Color(240, 240, 240));
        button.textColor = new Color(34, 34, 34);
        button.setFont(new Font("SF Pro Display", Font.PLAIN, 14));
        return button;
    }
}
