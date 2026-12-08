package use_case.tomorrow_forecast;

import entity.DailyForecast;

/**
 * Tomorrow at the chosen city.
 */
public class TomorrowForecastOutputData {

    private final DailyForecast forecast;

    /**
     * Creates the output data.
     * @param forecast tomorrow at the chosen city
     */
    public TomorrowForecastOutputData(DailyForecast forecast) {
        this.forecast = forecast;
    }

    public DailyForecast getForecast() {
        return this.forecast;
    }
}
