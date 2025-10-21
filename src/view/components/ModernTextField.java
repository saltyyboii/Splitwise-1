package view.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Modern Apple-style text field
 */
public class ModernTextField extends JTextField {
    private String placeholder;
    private Color placeholderColor = new Color(150, 150, 150);
    private Color normalBorderColor = new Color(220, 220, 220);
    private Color focusBorderColor = new Color(65, 138, 242);
    private int cornerRadius = 10;

    public ModernTextField() {
        this("");
    }

    public ModernTextField(String placeholder) {
        super();
        this.placeholder = placeholder;
        setupTextField();
    }

    public ModernTextField(int columns) {
        super(columns);
        setupTextField();
    }

    private void setupTextField() {
        setFont(new Font("SF Pro Display", Font.PLAIN, 14));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(normalBorderColor, 2, true),
                new EmptyBorder(10, 15, 10, 15)));
        setBackground(Color.WHITE);
        setForeground(new Color(34, 34, 34));

        // Add focus listener for border color change
        addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(focusBorderColor, 2, true),
                        new EmptyBorder(10, 15, 10, 15)));
            }

            public void focusLost(java.awt.event.FocusEvent evt) {
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(normalBorderColor, 2, true),
                        new EmptyBorder(10, 15, 10, 15)));
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Draw placeholder when field is empty
        if (getText().isEmpty() && placeholder != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(placeholderColor);
            g2.setFont(getFont());

            Insets insets = getInsets();
            int x = insets.left;
            int y = (getHeight() - g2.getFontMetrics().getHeight()) / 2 + g2.getFontMetrics().getAscent();
            g2.drawString(placeholder, x, y);
            g2.dispose();
        }
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }

    public String getPlaceholder() {
        return placeholder;
    }
}
