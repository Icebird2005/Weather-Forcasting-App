package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Supplier;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * A rounded card panel with a soft drop shadow and optional gradient fill.
 */
class RoundedCardPanel extends JPanel {

    private static final int SHADOW_OFFSET = 4;

    private Supplier<Color> fillTop = WeatherTheme::cardBg;
    private Supplier<Color> fillBottom = WeatherTheme::cardBg;
    private Supplier<Color> borderColor = WeatherTheme::cardBorder;
    private int arc = WeatherTheme.CARD_ARC;
    private boolean showShadow = true;

    RoundedCardPanel() {
        this.setOpaque(false);
        this.setBorder(new EmptyBorder(SHADOW_OFFSET, SHADOW_OFFSET, SHADOW_OFFSET + 2, SHADOW_OFFSET));
    }

    void setSolidFill(Color color, Color border) {
        this.setSolidFill(() -> color, () -> border);
    }

    /**
     * Fills the card with colors that are asked for every time it is painted,
     * so the card follows the theme.
     */
    void setSolidFill(Supplier<Color> color, Supplier<Color> border) {
        this.fillTop = color;
        this.fillBottom = color;
        this.borderColor = border;
        this.repaint();
    }

    void setGradientFill(Color top, Color bottom, Color border) {
        this.fillTop = () -> top;
        this.fillBottom = () -> bottom;
        this.borderColor = () -> border;
        this.repaint();
    }

    void setArc(int arc) {
        this.arc = arc;
        this.repaint();
    }

    void setShowShadow(boolean showShadow) {
        this.showShadow = showShadow;
        if (!showShadow) {
            this.setBorder(new EmptyBorder(0, 0, 0, 0));
        }
        else {
            this.setBorder(new EmptyBorder(SHADOW_OFFSET, SHADOW_OFFSET, SHADOW_OFFSET + 2, SHADOW_OFFSET));
        }
        this.repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        final Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            WeatherTheme.applyQualityHints(g2);

            final int inset = this.showShadow ? SHADOW_OFFSET : 0;
            final int bottomExtra = this.showShadow ? 2 : 0;
            final double width = Math.max(1, this.getWidth() - inset * 2.0);
            final double height = Math.max(1, this.getHeight() - inset * 2.0 - bottomExtra);

            if (this.showShadow) {
                paintShadow(g2, inset, width, height);
            }

            final RoundRectangle2D shape = new RoundRectangle2D.Double(
                    inset, inset, width, height, this.arc, this.arc);

            final Color top = this.fillTop.get();
            final Color bottom = this.fillBottom.get();
            if (top.equals(bottom)) {
                g2.setColor(top);
            }
            else {
                g2.setPaint(new GradientPaint(
                        0f, (float) inset, top,
                        (float) width * 0.4f, (float) (inset + height), bottom));
            }
            g2.fill(shape);

            final Color border = this.borderColor.get();
            if (border != null) {
                g2.setColor(border);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(shape);
            }
        }
        finally {
            g2.dispose();
        }
        super.paintComponent(graphics);
    }

    private void paintShadow(Graphics2D g2, int inset, double width, double height) {
        final int[] alphas = {7, 11, 16};
        final Color shade = WeatherTheme.shadow();
        for (int i = 0; i < alphas.length; i++) {
            final int spread = alphas.length - 1 - i;
            g2.setColor(new Color(shade.getRed(), shade.getGreen(), shade.getBlue(),
                    WeatherTheme.isDark() ? alphas[i] * 3 : alphas[i]));
            g2.fill(new RoundRectangle2D.Double(
                    inset - spread,
                    inset + 2 + spread * 0.5,
                    width + spread * 2.0,
                    height + spread * 2.0,
                    this.arc + spread * 2.0,
                    this.arc + spread * 2.0));
        }
    }
}
