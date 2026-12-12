package view;

import java.time.LocalTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ThemeResolverTest {

    private static ThemeResolver at(int hour, int minute) {
        return new ThemeResolver(() -> LocalTime.of(hour, minute));
    }

    @Test
    void testDayAndNightBoundaries() {
        assertTrue(ThemeResolver.isNight(LocalTime.of(0, 0)));
        assertTrue(ThemeResolver.isNight(LocalTime.of(5, 59)));
        assertFalse(ThemeResolver.isNight(LocalTime.of(6, 0)));
        assertFalse(ThemeResolver.isNight(LocalTime.of(17, 59)));
        assertTrue(ThemeResolver.isNight(LocalTime.of(18, 0)));
        assertTrue(ThemeResolver.isNight(LocalTime.of(23, 59)));
    }

    @Test
    void testFixedModesIgnoreClockAndSystem() {
        assertFalse(at(23, 0).isDark(ThemeMode.LIGHT, Optional.of(true)));
        assertTrue(at(12, 0).isDark(ThemeMode.DARK, Optional.of(false)));
    }

    @Test
    void testTimeModeFollowsClockOnly() {
        assertFalse(at(12, 0).isDark(ThemeMode.TIME, Optional.of(true)));
        assertTrue(at(22, 0).isDark(ThemeMode.TIME, Optional.of(false)));
    }

    @Test
    void testSystemModeFollowsSystem() {
        assertTrue(at(12, 0).isDark(ThemeMode.SYSTEM, Optional.of(true)));
        assertFalse(at(22, 0).isDark(ThemeMode.SYSTEM, Optional.of(false)));
    }

    @Test
    void testSystemModeFallsBackToClockWhenUnknown() {
        assertFalse(at(12, 0).isDark(ThemeMode.SYSTEM, Optional.empty()));
        assertTrue(at(22, 0).isDark(ThemeMode.SYSTEM, Optional.empty()));
    }

    @Test
    void testModesCycleAndWrapAround() {
        assertEquals(ThemeMode.TIME, ThemeMode.SYSTEM.next());
        assertEquals(ThemeMode.LIGHT, ThemeMode.TIME.next());
        assertEquals(ThemeMode.DARK, ThemeMode.LIGHT.next());
        assertEquals(ThemeMode.SYSTEM, ThemeMode.DARK.next());
    }
}
