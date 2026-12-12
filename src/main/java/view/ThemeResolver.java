package view;

import java.time.LocalTime;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Decides whether the window should be dark right now, from the chosen mode,
 * the clock, and what the operating system says.
 */
final class ThemeResolver {

    /** The hour at which the day starts (the window turns light). */
    static final int DAY_START_HOUR = 6;
    /** The hour at which the night starts (the window turns dark). */
    static final int NIGHT_START_HOUR = 18;

    private final Supplier<LocalTime> clock;

    ThemeResolver(Supplier<LocalTime> clock) {
        this.clock = clock;
    }

    ThemeResolver() {
        this(LocalTime::now);
    }

    /**
     * Tells whether a time of day belongs to the night.
     * @param time the time of day
     * @return true from 18:00 until 06:00
     */
    static boolean isNight(LocalTime time) {
        final int hour = time.getHour();
        return hour < DAY_START_HOUR || hour >= NIGHT_START_HOUR;
    }

    /**
     * Decides the look for a mode.
     * @param mode the chosen mode
     * @param system what the operating system reports, empty when it is unknown
     * @return true if the window should be dark
     */
    boolean isDark(ThemeMode mode, Optional<Boolean> system) {
        final boolean dark;
        switch (mode) {
            case LIGHT:
                dark = false;
                break;
            case DARK:
                dark = true;
                break;
            case SYSTEM:
                dark = system.orElseGet(() -> isNight(this.clock.get()));
                break;
            case TIME:
            default:
                dark = isNight(this.clock.get());
                break;
        }
        return dark;
    }
}
