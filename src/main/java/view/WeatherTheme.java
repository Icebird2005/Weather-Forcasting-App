package view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Shared visual tokens (colors, fonts, and rendering helpers) for the Swing UI.
 */
final class WeatherTheme {

    static final int CARD_ARC = 22;
    static final int PILL_ARC = 14;
    static final int TILE_ARC = 14;
    static final int SHADOW_SIZE = 6;

    static final Color WINDOW_BG_TOP = new Color(0xEEF4FC);
    static final Color WINDOW_BG_BOTTOM = new Color(0xDFEAFA);

    static final Color CARD_BG = Color.WHITE;
    static final Color CARD_BORDER = new Color(0xDCE5F2);
    static final Color TILE_BG = new Color(0xF6F9FD);
    static final Color TILE_BORDER = new Color(0xE2EAF5);

    static final Color TEXT_PRIMARY = new Color(0x0F172A);
    static final Color TEXT_SECONDARY = new Color(0x475569);
    static final Color TEXT_MUTED = new Color(0x64748B);
    static final Color TEXT_HINT = new Color(0x94A3B8);

    static final Color ACCENT = new Color(0x2563EB);
    static final Color ACCENT_HOVER = new Color(0x1D4ED8);
    static final Color ACCENT_PRESSED = new Color(0x1E40AF);
    static final Color ACCENT_SOFT = new Color(0xEFF6FF);
    static final Color ACCENT_SOFT_BORDER = new Color(0xBFDBFE);

    static final Color BUTTON_SECONDARY_BG = Color.WHITE;
    static final Color BUTTON_SECONDARY_HOVER = new Color(0xF8FAFC);
    static final Color BUTTON_SECONDARY_BORDER = new Color(0xCBD5E1);
    static final Color BUTTON_DISABLED_BG = new Color(0xE2E8F0);
    static final Color BUTTON_DISABLED_TEXT = new Color(0x94A3B8);

    static final Color ERROR_TEXT = new Color(0xB91C1C);
    static final Color ERROR_BG = new Color(0xFEF2F2);
    static final Color ERROR_BORDER = new Color(0xFECACA);

    static final Color SUCCESS_TEXT = new Color(0x15803D);
    static final Color SUCCESS_BG = new Color(0xF0FDF4);

    static final Color WARNING_TEXT = new Color(0x92400E);
    static final Color WARNING_BG = new Color(0xFFFBEB);
    static final Color WARNING_BORDER = new Color(0xFDE68A);

    static final Color GOOD_TEXT = new Color(0x065F46);
    static final Color GOOD_BG = new Color(0xECFDF5);
    static final Color GOOD_BORDER = new Color(0xA7F3D0);

    static final Color WHITE_TRANSLUCENT_STRONG = new Color(255, 255, 255, 235);
    static final Color WHITE_TRANSLUCENT_MED = new Color(255, 255, 255, 200);
    static final Color WHITE_GLASS_FILL = new Color(255, 255, 255, 42);
    static final Color WHITE_GLASS_BORDER = new Color(255, 255, 255, 72);

    private static final String FONT_FAMILY = resolveFontFamily();

    private WeatherTheme() {
        // Utility class.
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
        return colors;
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
