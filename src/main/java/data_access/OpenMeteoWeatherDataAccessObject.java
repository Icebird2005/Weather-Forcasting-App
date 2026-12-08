package data_access;

import org.json.JSONException;
import org.json.JSONObject;

import entity.Location;
import entity.WeatherCondition;
import entity.WeatherSnapshot;
import use_case.RemoteServiceException;
import use_case.current_weather.CurrentWeatherDataAccessInterface;

/**
 * Gets the current weather from the Open-Meteo forecast API. No API key is
 * needed. See https://open-meteo.com/en/docs
 */
public class OpenMeteoWeatherDataAccessObject implements CurrentWeatherDataAccessInterface {

    private static final String BASE_URL = "https://api.open-meteo.com/v1/forecast";
    private static final String CURRENT_FIELDS = "temperature_2m,apparent_temperature,"
            + "relative_humidity_2m,weather_code,wind_speed_10m,is_day";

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

    /**
     * Builds the address of the request.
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
}
