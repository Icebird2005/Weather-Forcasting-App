package use_case.tomorrow_forecast;

/**
 * Starts the tomorrow use case.
 */
public interface TomorrowForecastInputBoundary {

    /**
     * Gets the weather for tomorrow at the chosen city.
     * @param inputData the city the user picked
     */
    void execute(TomorrowForecastInputData inputData);
}
