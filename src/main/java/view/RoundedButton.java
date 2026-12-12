package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

import javax.swing.ButtonModel;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

/**
 * A modern pill-style button with custom hover, pressed, and disabled states.
 */
class RoundedButton extends JButton {

    enum Variant {
        PRIMARY,
        SECONDARY
    }

    private static final int ARC = 12;
    private static final int PAD_V = 10;
    private static final int PAD_H = 18;

    private final Variant variant;
    private boolean hovered;

    RoundedButton(String text, Variant variant) {
        super(text);
        this.variant = variant;
        this.setFont(WeatherTheme.font(Font.BOLD, 13));
        this.setBorder(new EmptyBorder(PAD_V, PAD_H, PAD_V, PAD_H));
        this.setContentAreaFilled(false);
        this.setBorderPainted(false);
        this.setFocusPainted(false);
        this.setOpaque(false);
        this.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent event) {
                hovered = false;
                repaint();
            }
        });
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        this.setCursor(enabled
                ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                : Cursor.getDefaultCursor());
        this.repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        final Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            WeatherTheme.applyQualityHints(g2);

            final int width = this.getWidth();
            final int height = this.getHeight();
            final RoundRectangle2D pill = new RoundRectangle2D.Double(
                    0.5, 0.5, width - 1.0, height - 1.0, ARC, ARC);

            final Color bg = resolveBackground();
            final Color fg = resolveForeground();
            final Color border = resolveBorder();

            g2.setColor(bg);
            g2.fill(pill);

            if (border != null) {
                g2.setColor(border);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(pill);
            }

            g2.setFont(this.getFont());
            final FontMetrics fm = g2.getFontMetrics();
            final String text = this.getText();
            final int textX = (width - fm.stringWidth(text)) / 2;
            final int textY = (height - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(fg);
            g2.drawString(text, textX, textY);
        }
        finally {
            g2.dispose();
        }
    }

    private Color resolveBackground() {
        final ButtonModel model = this.getModel();
        if (!this.isEnabled()) {
            return this.variant == Variant.PRIMARY
                    ? WeatherTheme.buttonDisabledBg()
                    : WeatherTheme.buttonSecondaryBg();
        }
        if (this.variant == Variant.PRIMARY) {
            if (model.isPressed()) {
                return WeatherTheme.accentPressed();
            }
            if (this.hovered) {
                return WeatherTheme.accentHover();
            }
            return WeatherTheme.accent();
        }
        if (model.isPressed()) {
            return WeatherTheme.buttonSecondaryPressed();
        }
        if (this.hovered) {
            return WeatherTheme.buttonSecondaryHover();
        }
        return WeatherTheme.buttonSecondaryBg();
    }

    private Color resolveForeground() {
        if (!this.isEnabled()) {
            return WeatherTheme.buttonDisabledText();
        }
        return this.variant == Variant.PRIMARY ? Color.WHITE : WeatherTheme.textPrimary();
    }

    private Color resolveBorder() {
        if (this.variant == Variant.PRIMARY) {
            return null;
        }
        if (!this.isEnabled()) {
            return WeatherTheme.cardBorder();
        }
        return this.hovered ? WeatherTheme.textHint() : WeatherTheme.buttonSecondaryBorder();
    }
}
