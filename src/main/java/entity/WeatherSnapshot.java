package entity;

/**
 * The weather right now at one place.
 */
public class WeatherSnapshot {

    private final Location location;
    private final double temperature;
    private final double feelsLike;
    private final int humidity;
    private final double windSpeed;
    private final WeatherCondition condition;
    private final boolean day;

    /**
     * Creates a snapshot.
     * @param location the city this is for
     * @param temperature the temperature in degrees Celsius
     * @param feelsLike the temperature it feels like, in degrees Celsius
     * @param humidity the humidity in percent
     * @param windSpeed the wind speed in kilometres per hour
     * @param condition what the sky is doing
     * @param day true when it is daytime
     */
    public WeatherSnapshot(Location location, double temperature, double feelsLike,
                           int humidity, double windSpeed, WeatherCondition condition, boolean day) {
        this.location = location;
        this.temperature = temperature;
        this.feelsLike = feelsLike;
        this.humidity = humidity;
        this.windSpeed = windSpeed;
        this.condition = condition;
        this.day = day;
    }

    public Location getLocation() {
        return this.location;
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

    public WeatherCondition getCondition() {
        return this.condition;
    }

    public boolean isDay() {
        return this.day;
    }
}
