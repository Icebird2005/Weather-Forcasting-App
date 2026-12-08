package use_case.current_weather;

import use_case.CityData;

/**
 * The weather right now, as plain data.
 * <p>
 * No entity crosses this boundary: the condition travels as the words to show,
 * and the city as {@link CityData}.
 */
public class CurrentWeatherOutputData {

    private final CityData city;
    private final double temperature;
    private final double feelsLike;
    private final int humidity;
    private final double windSpeed;
    private final String condition;

    /**
     * Creates the output data.
     * @param city the city this is for
     * @param temperature the temperature in degrees Celsius
     * @param feelsLike the temperature it feels like, in degrees Celsius
     * @param humidity the humidity in percent
     * @param windSpeed the wind speed in kilometres per hour
     * @param condition what the sky is doing, in words
     */
    public CurrentWeatherOutputData(CityData city, double temperature, double feelsLike,
                                    int humidity, double windSpeed, String condition) {
        this.city = city;
        this.temperature = temperature;
        this.feelsLike = feelsLike;
        this.humidity = humidity;
        this.windSpeed = windSpeed;
        this.condition = condition;
    }

    public CityData getCity() {
        return this.city;
    }

    public double getTemperature() {
        return this.temperature;
    }

    public double getFeelsLike() {
        return this.feelsLike;
    }

    public int getHumidity() {
        return this.humidity;
    }

    public double getWindSpeed() {
        return this.windSpeed;
    }

    public String getCondition() {
        return this.condition;
    }
}
