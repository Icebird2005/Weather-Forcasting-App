package use_case.tomorrow_forecast;

import java.time.LocalDate;

/**
 * Tomorrow at the chosen city, as plain data.
 * <p>
 * No entity crosses this boundary: the numbers, the condition in words and the
 * advice are all the presenter needs.
 */
public class TomorrowForecastOutputData {

    private final LocalDate day;
    private final double minTemperature;
    private final double maxTemperature;
    private final int precipitationProbability;
    private final double windSpeed;
    private final String condition;
    private final String advice;

    /**
     * Creates the output data.
     * @param day the date
     * @param minTemperature the lowest temperature in degrees Celsius
     * @param maxTemperature the highest temperature in degrees Celsius
     * @param precipitationProbability the chance of rain or snow, in percent
     * @param windSpeed the highest wind speed in kilometres per hour
     * @param condition what the sky is doing, in words
     * @param advice the one sentence to show
     */
    public TomorrowForecastOutputData(LocalDate day, double minTemperature, double maxTemperature,
                                      int precipitationProbability, double windSpeed,
                                      String condition, String advice) {
        this.day = day;
        this.minTemperature = minTemperature;
        this.maxTemperature = maxTemperature;
        this.precipitationProbability = precipitationProbability;
        this.windSpeed = windSpeed;
        this.condition = condition;
        this.advice = advice;
    }

    public LocalDate getDay() {
        return this.day;
    }

    public double getMinTemperature() {
        return this.minTemperature;
    }

    public double getMaxTemperature() {
        return this.maxTemperature;
    }

    public int getPrecipitationProbability() {
        return this.precipitationProbability;
    }

    public double getWindSpeed() {
        return this.windSpeed;
    }

    public String getCondition() {
        return this.condition;
    }

    public String getAdvice() {
        return this.advice;
    }
}
