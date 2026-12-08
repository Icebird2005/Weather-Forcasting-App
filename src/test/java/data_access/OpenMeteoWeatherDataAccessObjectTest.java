package data_access;

import java.time.LocalDate;

import entity.DailyForecast;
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

    private static final String DAILY_ANSWER = "{\"daily\":{\"time\":[\"2026-12-08\",\"2026-12-09\"],"
            + "\"weather_code\":[3,71],\"temperature_2m_max\":[2.5,-3.0],"
            + "\"temperature_2m_min\":[-2.0,-9.5],\"precipitation_probability_max\":[20,80],"
            + "\"wind_speed_10m_max\":[15.0,25.0]}}";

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
    void testAsksForTheRightCurrentAddress() throws RemoteServiceException {
        final FakeHttpClient client = new FakeHttpClient(ANSWER);

        new OpenMeteoWeatherDataAccessObject(client).getCurrentWeather(TORONTO);

        assertTrue(client.getRequestedUrl().contains("latitude=43.70011"));
        assertTrue(client.getRequestedUrl().contains("longitude=-79.4163"));
        assertTrue(client.getRequestedUrl().contains("weather_code"));
        assertTrue(client.getRequestedUrl().contains("timezone=auto"));
    }

    @Test
    void testBrokenCurrentAnswerIsReported() {
        final OpenMeteoWeatherDataAccessObject dataAccess =
                new OpenMeteoWeatherDataAccessObject(new FakeHttpClient("{\"current\":{}}"));

        assertThrows(RemoteServiceException.class, () -> dataAccess.getCurrentWeather(TORONTO));
    }

    @Test
    void testReadsTomorrow() throws RemoteServiceException {
        final OpenMeteoWeatherDataAccessObject dataAccess =
                new OpenMeteoWeatherDataAccessObject(new FakeHttpClient(DAILY_ANSWER));

        final DailyForecast forecast = dataAccess.getTomorrowForecast(TORONTO);

        assertEquals(LocalDate.of(2026, 12, 9), forecast.getDay());
        assertEquals(-9.5, forecast.getMinTemperature(), 0.001);
        assertEquals(-3.0, forecast.getMaxTemperature(), 0.001);
        assertEquals(WeatherCondition.SNOW, forecast.getCondition());
        assertEquals(80, forecast.getPrecipitationProbability());
        assertEquals(25.0, forecast.getWindSpeed(), 0.001);
    }

    @Test
    void testTheForecastAddressAsksForTwoDays() throws RemoteServiceException {
        final FakeHttpClient client = new FakeHttpClient(DAILY_ANSWER);

        new OpenMeteoWeatherDataAccessObject(client).getTomorrowForecast(TORONTO);

        assertTrue(client.getRequestedUrl().contains("forecast_days=2"));
        assertTrue(client.getRequestedUrl().contains("precipitation_probability_max"));
        assertTrue(client.getRequestedUrl().contains("timezone=auto"));
    }

    @Test
    void testOnlyOneDayIsReported() {
        final OpenMeteoWeatherDataAccessObject dataAccess = new OpenMeteoWeatherDataAccessObject(
                new FakeHttpClient("{\"daily\":{\"time\":[\"2026-12-08\"]}}"));

        assertThrows(RemoteServiceException.class, () -> dataAccess.getTomorrowForecast(TORONTO));
    }
}
