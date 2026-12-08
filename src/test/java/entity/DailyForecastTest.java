package entity;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DailyForecastTest {

    private static final LocalDate TOMORROW = LocalDate.of(2026, 12, 9);

    private static DailyForecast forecast(double min, double max, int rain, double wind) {
        return new DailyForecast(TOMORROW, min, max, WeatherCondition.CLOUDY, rain, wind);
    }

    @Test
    void testRainIsMentionedFirst() {
        assertEquals("Take an umbrella.", forecast(-1.0, 30.0, 60, 90.0).getAdvice());
    }

    @Test
    void testJustBelowTheRainThreshold() {
        assertEquals("Hot day - drink water.", forecast(20.0, 30.0, 59, 5.0).getAdvice());
    }

    @Test
    void testHotDay() {
        assertEquals("Hot day - drink water.", forecast(20.0, 28.0, 10, 5.0).getAdvice());
    }

    @Test
    void testFreezingNight() {
        assertEquals("Below freezing - watch for ice.", forecast(0.0, 3.0, 10, 5.0).getAdvice());
    }

    @Test
    void testWindyDay() {
        assertEquals("Windy - hold on to your hat.", forecast(5.0, 12.0, 10, 40.0).getAdvice());
    }

    @Test
    void testAnOrdinaryDay() {
        assertEquals("Nothing unusual - a good day to be outside.",
                forecast(5.0, 12.0, 10, 39.0).getAdvice());
    }

    @Test
    void testTheLowestCannotBeAboveTheHighest() {
        assertThrows(IllegalArgumentException.class,
                () -> new DailyForecast(TOMORROW, 10.0, 5.0, WeatherCondition.CLEAR, 0, 0.0));
    }
}
