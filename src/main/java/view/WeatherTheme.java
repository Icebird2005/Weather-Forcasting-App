package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;

/**
 * Shared visual tokens (colors, fonts, and rendering helpers) for the Swing UI.
 */
final class WeatherTheme {

    static final int CARD_ARC = 22;
    static final int PILL_ARC = 14;
    static final int TILE_ARC = 14;
    static final int SHADOW_SIZE = 6;
    private static final double DARKEN = 0.72;

    static final Color WHITE_TRANSLUCENT_STRONG = new Color(255, 255, 255, 235);
    static final Color WHITE_TRANSLUCENT_MED = new Color(255, 255, 255, 200);
    static final Color WHITE_GLASS_FILL = new Color(255, 255, 255, 42);
    static final Color WHITE_GLASS_BORDER = new Color(255, 255, 255, 72);

    private static final String FONT_FAMILY = resolveFontFamily();

    private static final List<Runnable> LISTENERS = new CopyOnWriteArrayList<>();

    private static boolean dark;

    private WeatherTheme() {
        // Utility class.
    }

    /**
     * Tells whether the dark palette is the one in use.
     * @return true for the dark palette
     */
    static boolean isDark() {
        return dark;
    }

    /**
     * Switches between the light and the dark palette and tells every bound
     * component. Must be called on the Swing event thread.
     * @param night true for the dark palette
     * @return true if the palette changed
     */
    static boolean applyPalette(boolean night) {
        if (night == dark) {
            return false;
        }
        dark = night;
        for (Runnable listener : LISTENERS) {
            listener.run();
        }
        return true;
    }

    /**
     * Runs the updater now and again after every palette change. It is meant for
     * colors that a component only receives once, when it is built.
     * @param updater what to do to bring a component up to date with the palette
     */
    static void bind(Runnable updater) {
        updater.run();
        LISTENERS.add(updater);
    }

    static void bindForeground(Component component, Supplier<Color> color) {
        bind(() -> component.setForeground(color.get()));
    }

    static void bindBackground(Component component, Supplier<Color> color) {
        bind(() -> component.setBackground(color.get()));
    }

    static Color windowBgTop() {
        return ThemeColor.WINDOW_BG_TOP.get(dark);
    }

    static Color windowBgBottom() {
        return ThemeColor.WINDOW_BG_BOTTOM.get(dark);
    }

    static Color cardBg() {
        return ThemeColor.CARD_BG.get(dark);
    }

    static Color cardBorder() {
        return ThemeColor.CARD_BORDER.get(dark);
    }

    static Color tileBg() {
        return ThemeColor.TILE_BG.get(dark);
    }

    static Color tileBorder() {
        return ThemeColor.TILE_BORDER.get(dark);
    }

    static Color textPrimary() {
        return ThemeColor.TEXT_PRIMARY.get(dark);
    }

    static Color textSecondary() {
        return ThemeColor.TEXT_SECONDARY.get(dark);
    }

    static Color textMuted() {
        return ThemeColor.TEXT_MUTED.get(dark);
    }

    static Color textHint() {
        return ThemeColor.TEXT_HINT.get(dark);
    }

    static Color accent() {
        return ThemeColor.ACCENT.get(dark);
    }

    static Color accentHover() {
        return ThemeColor.ACCENT_HOVER.get(dark);
    }

    static Color accentPressed() {
        return ThemeColor.ACCENT_PRESSED.get(dark);
    }

    static Color accentSoft() {
        return ThemeColor.ACCENT_SOFT.get(dark);
    }

    static Color accentSoftBorder() {
        return ThemeColor.ACCENT_SOFT_BORDER.get(dark);
    }

    static Color buttonSecondaryBg() {
        return ThemeColor.BUTTON_SECONDARY_BG.get(dark);
    }

    static Color buttonSecondaryHover() {
        return ThemeColor.BUTTON_SECONDARY_HOVER.get(dark);
    }

    static Color buttonSecondaryPressed() {
        return ThemeColor.BUTTON_SECONDARY_PRESSED.get(dark);
    }

    static Color buttonSecondaryBorder() {
        return ThemeColor.BUTTON_SECONDARY_BORDER.get(dark);
    }

    static Color buttonDisabledBg() {
        return ThemeColor.BUTTON_DISABLED_BG.get(dark);
    }

    static Color buttonDisabledText() {
        return ThemeColor.BUTTON_DISABLED_TEXT.get(dark);
    }

    static Color errorText() {
        return ThemeColor.ERROR_TEXT.get(dark);
    }

    static Color errorBg() {
        return ThemeColor.ERROR_BG.get(dark);
    }

    static Color errorBorder() {
        return ThemeColor.ERROR_BORDER.get(dark);
    }

    static Color successText() {
        return ThemeColor.SUCCESS_TEXT.get(dark);
    }

    static Color successBg() {
        return ThemeColor.SUCCESS_BG.get(dark);
    }

    static Color warningText() {
        return ThemeColor.WARNING_TEXT.get(dark);
    }

    static Color warningBg() {
        return ThemeColor.WARNING_BG.get(dark);
    }

    static Color warningBorder() {
        return ThemeColor.WARNING_BORDER.get(dark);
    }

    static Color goodText() {
        return ThemeColor.GOOD_TEXT.get(dark);
    }

    static Color goodBg() {
        return ThemeColor.GOOD_BG.get(dark);
    }

    static Color goodBorder() {
        return ThemeColor.GOOD_BORDER.get(dark);
    }

    static Color shadow() {
        return ThemeColor.SHADOW.get(dark);
    }

    static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    static void applyQualityHints(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    static Color[] heroGradientForCondition(String conditionText) {
        final String key = conditionText == null ? "" : conditionText.trim().toLowerCase(Locale.ENGLISH);
        final Color[] colors;
        switch (key) {
            case "clear":
                colors = new Color[] {new Color(0x1D6CE0), new Color(0x4EA3F8)};
                break;
            case "partly cloudy":
                colors = new Color[] {new Color(0x2563EB), new Color(0x63A4F7)};
                break;
            case "cloudy":
                colors = new Color[] {new Color(0x475569), new Color(0x64748B)};
                break;
            case "fog":
                colors = new Color[] {new Color(0x4B596B), new Color(0x78889B)};
                break;
            case "drizzle":
                colors = new Color[] {new Color(0x285496), new Color(0x4E81C2)};
                break;
            case "rain":
                colors = new Color[] {new Color(0x1E3A8A), new Color(0x2F66D6)};
                break;
            case "snow":
                colors = new Color[] {new Color(0x0369A1), new Color(0x38BDF8)};
                break;
            case "thunderstorm":
                colors = new Color[] {new Color(0x1E1B4B), new Color(0x3730A3)};
                break;
            default:
                colors = new Color[] {new Color(0x2563EB), new Color(0x4F8EF7)};
                break;
        }
        return dark ? new Color[] {darken(colors[0]), darken(colors[1])} : colors;
    }

    private static Color darken(Color color) {
        return new Color((int) (color.getRed() * DARKEN), (int) (color.getGreen() * DARKEN),
                (int) (color.getBlue() * DARKEN));
    }

    private static String resolveFontFamily() {
        final String[] candidates = {"SF Pro Text", "SF Pro Display", "Helvetica Neue", "Segoe UI", "Inter"};
        try {
            final Set<String> available = new HashSet<>(Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
            for (String candidate : candidates) {
                if (available.contains(candidate)) {
                    return candidate;
                }
            }
        }
        catch (RuntimeException ignored) {
            // Fall back to SansSerif in restricted headless environments.
        }
        return Font.SANS_SERIF;
    }
}
