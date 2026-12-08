package data_access;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import org.json.JSONException;
import org.json.JSONObject;

import entity.DailyForecast;
import entity.Location;
import entity.WeatherCondition;
import entity.WeatherSnapshot;
import use_case.RemoteServiceException;
import use_case.current_weather.CurrentWeatherDataAccessInterface;
import use_case.tomorrow_forecast.TomorrowForecastDataAccessInterface;

/**
 * Gets the weather from the Open-Meteo forecast API. No API key is needed.
 * See https://open-meteo.com/en/docs
 * <p>
 * One class serves both weather use cases because it is the same API and the
 * same client. Each use case still depends on its own one method interface.
 */
public class OpenMeteoWeatherDataAccessObject
        implements CurrentWeatherDataAccessInterface, TomorrowForecastDataAccessInterface {

    private static final String BASE_URL = "https://api.open-meteo.com/v1/forecast";
    private static final String CURRENT_FIELDS = "temperature_2m,apparent_temperature,"
            + "relative_humidity_2m,weather_code,wind_speed_10m,is_day";
    private static final String DAILY_FIELDS = "weather_code,temperature_2m_max,temperature_2m_min,"
            + "precipitation_probability_max,wind_speed_10m_max";
    private static final int TOMORROW = 1;

    private final HttpClient httpClient;

    /**
     * Creates the data access object.
     * @param httpClient the client used to read the web page
     */
    public OpenMeteoWeatherDataAccessObject(HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    @Override
    public WeatherSnapshot getCurrentWeather(Location location) throws RemoteServiceException {
        final String json = this.httpClient.get(buildUrl(location));

        try {
            final JSONObject current = new JSONObject(json).getJSONObject("current");
            return new WeatherSnapshot(
                    location,
                    current.getDouble("temperature_2m"),
                    current.getDouble("apparent_temperature"),
                    current.getInt("relative_humidity_2m"),
                    current.getDouble("wind_speed_10m"),
                    WeatherCondition.fromCode(current.getInt("weather_code")),
                    current.getInt("is_day") == 1);
        }
        catch (JSONException problem) {
            throw new RemoteServiceException("Could not read the weather answer", problem);
        }
    }

    @Override
    public DailyForecast getTomorrowForecast(Location location) throws RemoteServiceException {
        final String json = this.httpClient.get(buildDailyUrl(location));

        try {
            final JSONObject daily = new JSONObject(json).getJSONObject("daily");
            return new DailyForecast(
                    LocalDate.parse(daily.getJSONArray("time").getString(TOMORROW)),
                    daily.getJSONArray("temperature_2m_min").getDouble(TOMORROW),
                    daily.getJSONArray("temperature_2m_max").getDouble(TOMORROW),
                    WeatherCondition.fromCode(daily.getJSONArray("weather_code").getInt(TOMORROW)),
                    daily.getJSONArray("precipitation_probability_max").getInt(TOMORROW),
                    daily.getJSONArray("wind_speed_10m_max").getDouble(TOMORROW));
        }
        catch (JSONException | DateTimeParseException problem) {
            throw new RemoteServiceException("Could not read the forecast answer", problem);
        }
    }

    /**
     * Builds the address of the current weather request.
     * @param location the city to ask about
     * @return the address to read
     */
    String buildUrl(Location location) {
        return BASE_URL
                + "?latitude=" + location.getLatitude()
                + "&longitude=" + location.getLongitude()
                + "&current=" + CURRENT_FIELDS
                + "&timezone=auto";
    }

    /**
     * Builds the address of the forecast request. Two days are asked for, so
     * the second one is always tomorrow in the city's own time zone.
     * @param location the city to ask about
     * @return the address to read
     */
    String buildDailyUrl(Location location) {
        return BASE_URL
                + "?latitude=" + location.getLatitude()
                + "&longitude=" + location.getLongitude()
                + "&daily=" + DAILY_FIELDS
                + "&forecast_days=2&timezone=auto";
    }
}
