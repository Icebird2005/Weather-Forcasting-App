package entity;

import java.time.LocalDate;

/**
 * One day of weather at one place.
 * <p>
 * The advice at the end is a business rule, so it lives here next to the
 * numbers it is based on, and not in the view.
 */
public class DailyForecast {

    private static final int LIKELY_RAIN = 60;
    private static final double HOT = 28.0;
    private static final double FREEZING = 0.0;
    private static final double WINDY = 40.0;

    private final LocalDate day;
    private final double minTemperature;
    private final double maxTemperature;
    private final WeatherCondition condition;
    private final int precipitationProbability;
    private final double windSpeed;

    /**
     * Creates a daily forecast.
     * @param day the date
     * @param minTemperature the lowest temperature in degrees Celsius
     * @param maxTemperature the highest temperature in degrees Celsius
     * @param condition what the sky is doing
     * @param precipitationProbability the chance of rain or snow, in percent
     * @param windSpeed the highest wind speed in kilometres per hour
     * @throws IllegalArgumentException if the lowest temperature is above the highest
     */
    public DailyForecast(LocalDate day, double minTemperature, double maxTemperature,
                         WeatherCondition condition, int precipitationProbability,
                         double windSpeed) {
        if (minTemperature > maxTemperature) {
            throw new IllegalArgumentException(
                    "The lowest temperature cannot be above the highest: "
                            + minTemperature + " > " + maxTemperature);
        }
        this.day = day;
        this.minTemperature = minTemperature;
        this.maxTemperature = maxTemperature;
        this.condition = condition;
        this.precipitationProbability = precipitationProbability;
        this.windSpeed = windSpeed;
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

    public WeatherCondition getCondition() {
        return this.condition;
    }

    public int getPrecipitationProbability() {
        return this.precipitationProbability;
    }

    public double getWindSpeed() {
        return this.windSpeed;
    }

    /**
     * One short sentence about the day. The most important thing comes first,
     * and there is always an answer.
     * @return the advice for this day
     */
    public String getAdvice() {
        final String advice;
        if (this.precipitationProbability >= LIKELY_RAIN) {
            advice = "Take an umbrella.";
        }
        else if (this.maxTemperature >= HOT) {
            advice = "Hot day - drink water.";
        }
        else if (this.minTemperature <= FREEZING) {
            advice = "Below freezing - watch for ice.";
        }
        else if (this.windSpeed >= WINDY) {
            advice = "Windy - hold on to your hat.";
        }
        else {
            advice = "Nothing unusual - a good day to be outside.";
        }
        return advice;
    }
}
