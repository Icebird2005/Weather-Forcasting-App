package data_access;

import entity.Location;
import entity.WeatherCondition;
import entity.WeatherSnapshot;
import org.junit.jupiter.api.Test;

import use_case.RemoteServiceException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenMeteoWeatherDataAccessObjectTest {

    private static final Location TORONTO =
            new Location(6167865L, "Toronto", "Ontario", "Canada", 43.70011, -79.4163);

    private static final String ANSWER = "{\"latitude\":43.7,\"longitude\":-79.42,"
            + "\"current\":{\"time\":\"2026-12-08T04:00\",\"temperature_2m\":-1.4,"
            + "\"relative_humidity_2m\":78,\"apparent_temperature\":-5.0,"
            + "\"is_day\":0,\"weather_code\":71,\"wind_speed_10m\":14.4}}";

    @Test
    void testReadsTheCurrentWeather() throws RemoteServiceException {
        final OpenMeteoWeatherDataAccessObject dataAccess =
                new OpenMeteoWeatherDataAccessObject(new FakeHttpClient(ANSWER));

        final WeatherSnapshot snapshot = dataAccess.getCurrentWeather(TORONTO);

        assertEquals(-1.4, snapshot.getTemperature(), 0.001);
        assertEquals(-5.0, snapshot.getFeelsLike(), 0.001);
        assertEquals(78, snapshot.getHumidity());
        assertEquals(14.4, snapshot.getWindSpeed(), 0.001);
        assertEquals(WeatherCondition.SNOW, snapshot.getCondition());
        assertFalse(snapshot.isDay());
        assertEquals("Toronto - Ontario, Canada", snapshot.getLocation().displayName());
    }

    @Test
    void testAsksForTheRightAddress() throws RemoteServiceException {
        final FakeHttpClient client = new FakeHttpClient(ANSWER);

        new OpenMeteoWeatherDataAccessObject(client).getCurrentWeather(TORONTO);

        assertTrue(client.getRequestedUrl().contains("latitude=43.70011"));
        assertTrue(client.getRequestedUrl().contains("longitude=-79.4163"));
        assertTrue(client.getRequestedUrl().contains("weather_code"));
        assertTrue(client.getRequestedUrl().contains("timezone=auto"));
    }

    @Test
    void testBrokenAnswerIsReported() {
        final OpenMeteoWeatherDataAccessObject dataAccess =
                new OpenMeteoWeatherDataAccessObject(new FakeHttpClient("{\"current\":{}}"));

        assertThrows(RemoteServiceException.class, () -> dataAccess.getCurrentWeather(TORONTO));
    }
}
