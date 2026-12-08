package entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WeatherConditionTest {

    @Test
    void testClear() {
        assertEquals(WeatherCondition.CLEAR, WeatherCondition.fromCode(0));
    }

    @Test
    void testClouds() {
        assertEquals(WeatherCondition.PARTLY_CLOUDY, WeatherCondition.fromCode(1));
        assertEquals(WeatherCondition.PARTLY_CLOUDY, WeatherCondition.fromCode(2));
        assertEquals(WeatherCondition.CLOUDY, WeatherCondition.fromCode(3));
    }

    @Test
    void testFog() {
        assertEquals(WeatherCondition.FOG, WeatherCondition.fromCode(45));
        assertEquals(WeatherCondition.FOG, WeatherCondition.fromCode(48));
    }

    @Test
    void testDrizzle() {
        assertEquals(WeatherCondition.DRIZZLE, WeatherCondition.fromCode(51));
        assertEquals(WeatherCondition.DRIZZLE, WeatherCondition.fromCode(57));
    }

    @Test
    void testRain() {
        assertEquals(WeatherCondition.RAIN, WeatherCondition.fromCode(61));
        assertEquals(WeatherCondition.RAIN, WeatherCondition.fromCode(67));
        assertEquals(WeatherCondition.RAIN, WeatherCondition.fromCode(80));
    }

    @Test
    void testSnow() {
        assertEquals(WeatherCondition.SNOW, WeatherCondition.fromCode(71));
        assertEquals(WeatherCondition.SNOW, WeatherCondition.fromCode(86));
    }

    @Test
    void testThunderstorm() {
        assertEquals(WeatherCondition.THUNDERSTORM, WeatherCondition.fromCode(95));
        assertEquals(WeatherCondition.THUNDERSTORM, WeatherCondition.fromCode(99));
    }

    @Test
    void testUnknownCodeDoesNotThrow() {
        assertEquals(WeatherCondition.UNKNOWN, WeatherCondition.fromCode(4));
        assertEquals(WeatherCondition.UNKNOWN, WeatherCondition.fromCode(-1));
    }

    @Test
    void testLabelIsReadable() {
        assertEquals("Partly cloudy", WeatherCondition.PARTLY_CLOUDY.getLabel());
    }
}
