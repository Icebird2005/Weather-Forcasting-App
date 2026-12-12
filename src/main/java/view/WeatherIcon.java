package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Locale;
import java.util.function.Supplier;

import javax.swing.Icon;

/**
 * Resolution-independent vector icons drawn with Java2D.
 */
final class WeatherIcon implements Icon {

    enum Kind {
        CLEAR,
        PARTLY_CLOUDY,
        CLOUDY,
        FOG,
        DRIZZLE,
        RAIN,
        SNOW,
        THUNDERSTORM,
        EMPTY_WEATHER,
        SEARCH,
        PIN,
        THERMOMETER,
        DROPLET,
        WIND,
        UMBRELLA,
        ALERT,
        SPARKLE
    }

    private static final double VIEWBOX = 24.0;
    private static final int RAY_COUNT = 8;

    private final Kind kind;
    private final int size;
    private final Supplier<Color> tint;
    private final boolean onDark;

    private WeatherIcon(Kind kind, int size, Supplier<Color> tint, boolean onDark) {
        this.kind = kind;
        this.size = size;
        this.tint = tint;
        this.onDark = onDark;
    }

    static WeatherIcon forCondition(String conditionText, int size, boolean onDark) {
        final String key = conditionText == null ? "" : conditionText.trim().toLowerCase(Locale.ENGLISH);
        final Kind kind;
        switch (key) {
            case "clear":
                kind = Kind.CLEAR;
                break;
            case "partly cloudy":
                kind = Kind.PARTLY_CLOUDY;
                break;
            case "cloudy":
                kind = Kind.CLOUDY;
                break;
            case "fog":
                kind = Kind.FOG;
                break;
            case "drizzle":
                kind = Kind.DRIZZLE;
                break;
            case "rain":
                kind = Kind.RAIN;
                break;
            case "snow":
                kind = Kind.SNOW;
                break;
            case "thunderstorm":
                kind = Kind.THUNDERSTORM;
                break;
            default:
                kind = Kind.EMPTY_WEATHER;
                break;
        }
        return new WeatherIcon(kind, size, () -> Color.WHITE, onDark);
    }

    static WeatherIcon of(Kind kind, int size, Color tint) {
        return new WeatherIcon(kind, size, () -> tint, false);
    }

    /**
     * An icon whose color is asked for every time it is painted, so it follows the theme.
     */
    static WeatherIcon themed(Kind kind, int size, Supplier<Color> tint) {
        return new WeatherIcon(kind, size, tint, false);
    }

    @Override
    public int getIconWidth() {
        return this.size;
    }

    @Override
    public int getIconHeight() {
        return this.size;
    }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        final Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            WeatherTheme.applyQualityHints(g2);
            g2.translate(x, y);
            g2.scale(this.size / VIEWBOX, this.size / VIEWBOX);
            drawKind(g2);
        }
        finally {
            g2.dispose();
        }
    }

    private void drawKind(Graphics2D g2) {
        switch (this.kind) {
            case CLEAR:
                drawSun(g2, 12.0, 12.0, 5.2, 8.2, 10.2);
                break;
            case PARTLY_CLOUDY:
                drawSun(g2, 8.8, 8.4, 3.6, 5.5, 6.8);
                drawCloud(g2, 5.2, 8.0, 1.0, false);
                break;
            case CLOUDY:
                drawCloud(g2, 4.5, 6.0, 1.05, false);
                drawCloud(g2, 2.5, 8.5, 1.12, false);
                break;
            case FOG:
                drawCloud(g2, 3.5, 4.5, 1.0, false);
                drawMistLines(g2);
                break;
            case DRIZZLE:
                drawCloud(g2, 3.5, 4.2, 1.0, false);
                drawRainDrops(g2, true);
                break;
            case RAIN:
                drawCloud(g2, 3.5, 4.2, 1.0, false);
                drawRainDrops(g2, false);
                break;
            case SNOW:
                drawCloud(g2, 3.5, 4.2, 1.0, false);
                drawSnowflakes(g2);
                break;
            case THUNDERSTORM:
                drawCloud(g2, 3.5, 3.8, 1.0, true);
                drawLightning(g2);
                break;
            case EMPTY_WEATHER:
                drawEmptyWeather(g2);
                break;
            case SEARCH:
                drawSearch(g2);
                break;
            case PIN:
                drawPin(g2);
                break;
            case THERMOMETER:
                drawThermometer(g2);
                break;
            case DROPLET:
                drawDroplet(g2);
                break;
            case WIND:
                drawWind(g2);
                break;
            case UMBRELLA:
                drawUmbrella(g2);
                break;
            case ALERT:
                drawAlert(g2);
                break;
            case SPARKLE:
            default:
                drawSparkle(g2);
                break;
        }
    }

    private void drawSun(Graphics2D g2, double cx, double cy, double coreRadius,
                         double rayInner, double rayOuter) {
        g2.setColor(new Color(251, 191, 36, 70));
        g2.fill(new Ellipse2D.Double(cx - coreRadius * 1.45, cy - coreRadius * 1.45,
                coreRadius * 2.9, coreRadius * 2.9));

        g2.setColor(new Color(0xFBBF24));
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < RAY_COUNT; i++) {
            final double angle = i * Math.PI / 4.0;
            final double x1 = cx + Math.cos(angle) * rayInner;
            final double y1 = cy + Math.sin(angle) * rayInner;
            final double x2 = cx + Math.cos(angle) * rayOuter;
            final double y2 = cy + Math.sin(angle) * rayOuter;
            g2.draw(new Line2D.Double(x1, y1, x2, y2));
        }

        g2.setPaint(new GradientPaint(
                (float) (cx - coreRadius), (float) (cy - coreRadius), new Color(0xFDE047),
                (float) (cx + coreRadius), (float) (cy + coreRadius), new Color(0xF59E0B)));
        g2.fill(new Ellipse2D.Double(cx - coreRadius, cy - coreRadius,
                coreRadius * 2.0, coreRadius * 2.0));
    }

    private void drawCloud(Graphics2D g2, double offsetX, double offsetY, double scale, boolean storm) {
        final Graphics2D cg = (Graphics2D) g2.create();
        try {
            cg.translate(offsetX, offsetY);
            cg.scale(scale, scale);

            final Area cloud = new Area(new Ellipse2D.Double(2.5, 2.0, 7.2, 7.2));
            cloud.add(new Area(new Ellipse2D.Double(6.2, 0.4, 6.2, 6.2)));
            cloud.add(new Area(new Ellipse2D.Double(9.5, 3.2, 5.5, 5.5)));
            cloud.add(new Area(new RoundRectangle2D.Double(2.5, 4.6, 12.5, 4.6, 4.4, 4.4)));

            final Color top = storm
                    ? new Color(0x94A3B8)
                    : (this.onDark ? Color.WHITE : new Color(0xF1F5F9));
            final Color bottom = storm
                    ? new Color(0x64748B)
                    : (this.onDark ? new Color(0xE2E8F0) : new Color(0xCBD5E1));

            cg.setPaint(new GradientPaint(0f, 0f, top, 0f, 9.5f, bottom));
            cg.fill(cloud);

            cg.setColor(this.onDark ? new Color(255, 255, 255, 90) : new Color(148, 163, 184, 90));
            cg.setStroke(new BasicStroke(0.6f));
            cg.draw(cloud);
        }
        finally {
            cg.dispose();
        }
    }

    private void drawMistLines(Graphics2D g2) {
        g2.setColor(this.onDark ? new Color(255, 255, 255, 210) : new Color(0x94A3B8));
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Double(4.5, 16.0, 19.5, 16.0));
        g2.draw(new Line2D.Double(6.5, 19.2, 17.5, 19.2));
    }

    private void drawRainDrops(Graphics2D g2, boolean light) {
        final Color dropColor = this.onDark ? new Color(0xBAE6FD) : new Color(0x3B82F6);
        g2.setColor(dropColor);
        g2.setStroke(new BasicStroke(light ? 1.35f : 1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        final double length = light ? 2.1 : 3.2;
        final double[] xs = {7.0, 11.4, 15.8};
        for (int i = 0; i < xs.length; i++) {
            final double yStart = i == 1 ? 16.4 : 15.2;
            g2.draw(new Line2D.Double(xs[i], yStart, xs[i] - 1.1, yStart + length));
        }
    }

    private void drawSnowflakes(Graphics2D g2) {
        g2.setColor(this.onDark ? new Color(0xE0F2FE) : new Color(0x38BDF8));
        final double[][] pts = {{7.2, 16.5}, {11.8, 18.6}, {16.2, 16.3}};
        for (double[] pt : pts) {
            g2.fill(new Ellipse2D.Double(pt[0] - 1.2, pt[1] - 1.2, 2.4, 2.4));
        }
    }

    private void drawLightning(Graphics2D g2) {
        final Path2D bolt = new Path2D.Double();
        bolt.moveTo(12.2, 13.0);
        bolt.lineTo(9.4, 17.5);
        bolt.lineTo(12.1, 17.5);
        bolt.lineTo(10.4, 21.8);
        bolt.lineTo(15.2, 16.2);
        bolt.lineTo(12.3, 16.2);
        bolt.closePath();

        g2.setPaint(new GradientPaint(10f, 13f, new Color(0xFDE047), 14f, 22f, new Color(0xF59E0B)));
        g2.fill(bolt);
    }

    private void drawEmptyWeather(Graphics2D g2) {
        drawSun(g2, 9.5, 9.2, 3.3, 4.9, 6.1);
        drawCloud(g2, 5.0, 8.6, 0.96, false);
    }

    private void drawSearch(Graphics2D g2) {
        g2.setColor(this.tint.get());
        g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Ellipse2D.Double(4.0, 4.0, 12.0, 12.0));
        g2.draw(new Line2D.Double(14.6, 14.6, 19.8, 19.8));
    }

    private void drawPin(Graphics2D g2) {
        final Path2D pin = new Path2D.Double();
        pin.moveTo(12.0, 21.0);
        pin.curveTo(12.0, 21.0, 5.5, 14.5, 5.5, 9.8);
        pin.curveTo(5.5, 6.1, 8.4, 3.2, 12.0, 3.2);
        pin.curveTo(15.6, 3.2, 18.5, 6.1, 18.5, 9.8);
        pin.curveTo(18.5, 14.5, 12.0, 21.0, 12.0, 21.0);
        pin.closePath();

        g2.setColor(this.tint.get());
        g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(pin);
        g2.fill(new Ellipse2D.Double(9.9, 7.6, 4.2, 4.2));
    }

    private void drawThermometer(Graphics2D g2) {
        g2.setColor(this.tint.get());
        g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new RoundRectangle2D.Double(9.5, 3.0, 5.0, 12.5, 5.0, 5.0));
        g2.draw(new Arc2D.Double(7.5, 13.0, 9.0, 8.0, 145, 250, Arc2D.OPEN));
        g2.fill(new Ellipse2D.Double(9.7, 15.0, 4.6, 4.6));
        g2.draw(new Line2D.Double(12.0, 8.5, 12.0, 16.0));
    }

    private void drawDroplet(Graphics2D g2) {
        final Path2D drop = new Path2D.Double();
        drop.moveTo(12.0, 3.4);
        drop.curveTo(12.0, 3.4, 6.0, 10.6, 6.0, 14.6);
        drop.curveTo(6.0, 18.0, 8.7, 20.6, 12.0, 20.6);
        drop.curveTo(15.3, 20.6, 18.0, 18.0, 18.0, 14.6);
        drop.curveTo(18.0, 10.6, 12.0, 3.4, 12.0, 3.4);
        drop.closePath();

        g2.setColor(this.tint.get());
        g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(drop);
    }

    private void drawWind(Graphics2D g2) {
        g2.setColor(this.tint.get());
        g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Double(3.5, 9.0, 15.5, 9.0));
        g2.draw(new Arc2D.Double(13.0, 5.0, 4.5, 4.0, 270, 210, Arc2D.OPEN));
        g2.draw(new Line2D.Double(3.5, 13.0, 18.5, 13.0));
        g2.draw(new Line2D.Double(5.5, 17.0, 13.5, 17.0));
        g2.draw(new Arc2D.Double(11.5, 17.0, 4.0, 3.4, 0, -180, Arc2D.OPEN));
    }

    private void drawUmbrella(Graphics2D g2) {
        g2.setColor(this.tint.get());
        g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Arc2D.Double(4.0, 4.2, 16.0, 13.0, 0, 180, Arc2D.CHORD));
        g2.draw(new Line2D.Double(12.0, 3.2, 12.0, 18.2));
        g2.draw(new Arc2D.Double(12.0, 16.5, 3.6, 3.6, 180, 180, Arc2D.OPEN));
    }

    private void drawAlert(Graphics2D g2) {
        g2.setColor(this.tint.get());
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Ellipse2D.Double(3.5, 3.5, 17.0, 17.0));
        g2.draw(new Line2D.Double(12.0, 8.0, 12.0, 13.0));
        g2.fill(new Ellipse2D.Double(11.0, 15.3, 2.0, 2.0));
    }

    private void drawSparkle(Graphics2D g2) {
        final Path2D star = new Path2D.Double();
        star.moveTo(12.0, 3.2);
        star.quadTo(12.8, 11.2, 20.8, 12.0);
        star.quadTo(12.8, 12.8, 12.0, 20.8);
        star.quadTo(11.2, 12.8, 3.2, 12.0);
        star.quadTo(11.2, 11.2, 12.0, 3.2);
        star.closePath();

        g2.setColor(this.tint.get());
        g2.fill(star);
    }
}
