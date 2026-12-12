package view;

import java.awt.Color;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeatherThemeTest {

    @AfterEach
    void restoreLight() {
        WeatherTheme.applyPalette(false);
    }

    @Test
    void testColorsChangeWithPalette() {
        WeatherTheme.applyPalette(false);
        final Color light = WeatherTheme.cardBg();
        assertTrue(WeatherTheme.applyPalette(true));
        assertTrue(WeatherTheme.isDark());
        assertNotEquals(light, WeatherTheme.cardBg());
    }

    @Test
    void testSamePaletteIsNotAChange() {
        WeatherTheme.applyPalette(false);
        assertFalse(WeatherTheme.applyPalette(false));
    }

    @Test
    void testBoundUpdatersRunNowAndOnEveryChange() {
        WeatherTheme.applyPalette(false);
        final AtomicInteger runs = new AtomicInteger();
        WeatherTheme.bind(runs::incrementAndGet);
        assertEquals(1, runs.get());
        WeatherTheme.applyPalette(true);
        assertEquals(2, runs.get());
    }

    @Test
    void testToggleAppliesTheChosenModeToTheTheme() {
        final ThemeTogglePanel panel = new ThemeTogglePanel(
                new ThemeResolver(() -> java.time.LocalTime.of(23, 0)), () -> Optional.of(false));
        assertEquals(ThemeMode.SYSTEM, panel.getMode());
        assertFalse(WeatherTheme.isDark());
    }

    @Test
    void testPickingAModeFromTheMenuChangesTheTheme() {
        final ThemeTogglePanel panel = new ThemeTogglePanel(
                new ThemeResolver(() -> java.time.LocalTime.of(12, 0)), () -> Optional.of(false));
        panel.selectMode(ThemeMode.DARK);
        assertEquals(ThemeMode.DARK, panel.getMode());
        assertTrue(WeatherTheme.isDark());
        panel.selectMode(ThemeMode.LIGHT);
        assertFalse(WeatherTheme.isDark());
    }
}
