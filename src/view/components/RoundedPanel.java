package view.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Custom rounded panel with Apple-style design
 */
public class RoundedPanel extends JPanel {
    private Color backgroundColor;
    private int cornerRadius = 20;
    private boolean hasGradient = false;
    private Color gradientColor1;
    private Color gradientColor2;

    public RoundedPanel() {
        this(Color.WHITE);
    }

    public RoundedPanel(Color bgColor) {
        super();
        this.backgroundColor = bgColor;
        setOpaque(false);
    }

    public RoundedPanel(int cornerRadius) {
        this(Color.WHITE);
        this.cornerRadius = cornerRadius;
    }

    public RoundedPanel(Color bgColor, int cornerRadius) {
        this(bgColor);
        this.cornerRadius = cornerRadius;
    }

    public void setGradient(Color color1, Color color2) {
        this.gradientColor1 = color1;
        this.gradientColor2 = color2;
        this.hasGradient = true;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();

        // Enable anti-aliasing for smooth edges
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        // Draw shadow
        g2.setColor(new Color(0, 0, 0, 15));
        g2.fillRoundRect(2, 2, width - 4, height - 4, cornerRadius, cornerRadius);

        // Draw background with gradient or solid color
        if (hasGradient && gradientColor1 != null && gradientColor2 != null) {
            GradientPaint gradient = new GradientPaint(0, 0, gradientColor1, 0, height, gradientColor2);
            g2.setPaint(gradient);
        } else {
            g2.setColor(backgroundColor);
        }

        g2.fillRoundRect(0, 0, width - 4, height - 4, cornerRadius, cornerRadius);

        g2.dispose();
    }

    @Override
    public void setBackground(Color bg) {
        this.backgroundColor = bg;
        super.setBackground(bg);
    }

    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }
}
